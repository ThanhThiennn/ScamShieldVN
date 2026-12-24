import { test } from "node:test";
import assert from "node:assert/strict";
import { assertFails, assertSucceeds } from "@firebase/rules-unit-testing";
import { doc, query, limit, orderBy, startAfter, documentId, collection, getDocs, getDoc, setDoc, deleteDoc, serverTimestamp, increment, writeBatch } from "firebase/firestore";
import { db, seedLocal } from "./support.js";

const key = "URL_" + "a".repeat(64);
const reason = "JOBS";
function report(store, user, target = key, category = reason, by = 1) {
  const batch = writeBatch(store);
  const vote = { reason: category, at: serverTimestamp() };
  batch.set(doc(store, "reportLimits", user), { target, ...vote });
  batch.set(doc(store, "reportLimits", user, "votes", target), vote);
  batch.set(doc(store, "targets", target), {count: increment(by)}, {merge:true});
  batch.set(doc(store, "trends", category), {count: increment(1)}, {merge:true});
  return batch.commit();
}
test("guest and unverified cannot read or submit", async () => {
  for (const store of [db(null), db("unverified", false)]) {
    await assertFails(getDoc(doc(store, "targets", key)));
    await assertFails(report(store, "unverified"));
  }
});
test("two distinct votes update both counters exactly once", async () => {
  for (const user of ["alice", "bob"]) await assertSucceeds(report(db(user), user));
  for (const [type, id] of [["targets",key],["trends",reason]])
    assert.equal((await getDoc(doc(db("alice"), type, id))).data().count, 2);
});
test("duplicate, cooldown and private voter identity", async () => {
  const alice = db("alice");
  await assertFails(report(alice, "alice"));
  await assertFails(report(alice, "alice", "PHONE_" + "b".repeat(64)));
  await assertFails(getDoc(doc(alice,"reportLimits", "bob", "votes", key)));
  await assertFails(getDocs(collection(alice, "targets")));
  await assertFails(deleteDoc(doc(alice,"reportLimits","alice")));
});
test("no spoofed owner, invalid fields, partial write or manipulated counts", async () => {
  const eve = db("eve");
  await assertFails(report(eve, "victim"));
  await assertFails(report(eve, "eve", "raw"));
  await assertFails(report(eve, "eve", key, "FAKE"));
  await assertFails(report(eve, "eve", key, reason, 500));
  await assertFails(setDoc(doc(eve,"targets",key), {count: 3}));
  await assertFails(setDoc(doc(eve,"trends",reason), {count: 3}));
  await assertFails(setDoc(doc(eve,"reportLimits", "eve", "votes", key), {reason, at:serverTimestamp()}));
});
test("phone and account votes stay separate, no writes outside the paired transaction", async () => {
  for (const [user,type] of [["casePhone","PHONE"],["caseBank","BANK_ACCOUNT"]]) {
    const store = db(user);
    const id = type + "_" + "e".repeat(64);
    await assertSucceeds(report(store,user,id,"PHISHING"));
    assert.equal((await getDoc(doc(store,"targets",id))).data().count,1);
    await assertFails(setDoc(doc(store,"reportLimits", user, "votes", id),{reason:"OTHER",at:serverTimestamp()}));
    await assertFails(deleteDoc(doc(store,"targets",id)));
    await assertFails(deleteDoc(doc(store,"reportLimits", user, "votes", id)));
    await assertFails(getDoc(doc(db("another"),"reportLimits",user)));
  }
});
test("private report pages require owner and a limit of at most ten", async () => {
  const votes = user => collection(db(user), "reportLimits","alice","votes");
  const page = await assertSucceeds(getDocs(query(votes("alice"),limit(10))));
  assert.equal(page.size, 1);
  await assertFails(getDocs(votes("alice")));
  await assertFails(getDocs(query(votes("alice"),limit(11))));
  await assertFails(getDocs(query(votes("bob"),limit(10))));
  await assertFails(getDocs(query(votes(null),limit(10))));
  await assertFails(setDoc(doc(db("alice"),"targets",key,"votes","alice"),{reason,at:serverTimestamp()}));
});
test("cursor handles equal timestamps across private pages", async () => {
  const path = "reportLimits/pagedUser/votes";
  await seedLocal(async store => {
    const batch = writeBatch(store);
    for (let i = 0; i < 12; i++) {
      batch.set(doc(store, path, "URL_" + i.toString(16).padStart(64,"0")), {reason,at:serverTimestamp()});
    }
    await batch.commit();
  });
  const base = query(collection(db("pagedUser"),path),orderBy("at","desc"),orderBy(documentId(),"desc"),limit(10));
  const first = (await assertSucceeds(getDocs(base))).docs;
  assert.equal(first.length,10);
  const last = first.at(-1);
  const second = (await assertSucceeds(getDocs(query(base,startAfter(last.data().at,last.id))))).docs;
  assert.equal(second.length,2);
  assert.equal(new Set([...first,...second].map(d=>d.id)).size,12);
});
test("concurrent submits by the same owner create exactly one vote", async () => {
  const user = "concurrentReporter";
  const target = "PHONE_" + "c".repeat(64);
  const attempts = await Promise.allSettled([1, 2].map(() => report(db(user), user, target, "INVESTMENT")));
  assert.equal(attempts.filter(x => x.status === "fulfilled").length, 1);
  assert.equal(attempts.find(x => x.status === "rejected").reason.code, "permission-denied");
  for (const [collection, id] of [["targets", target], ["trends", "INVESTMENT"]]) {
    assert.equal((await getDoc(doc(db(user), collection, id))).data().count, 1);
  }
});

test("unpaired or malformed counters never grant write access", async () => {
  const user = "counterCheck";
  const client = db(user);
  await assertFails(report(client, user, key, reason, 0));
  await assertFails(report(client, user, key, reason, 1.5));
  await assertFails(setDoc(doc(client, "trends", reason), {count: increment(1)}));
  await assertFails(setDoc(doc(client, "other", "value"), {count: 1}));
  await assertFails(getDoc(doc(client, "other", "value")));
});

test("concurrent duplicate and independent votes preserve both counters", async()=>{
  const id = "URL_"+"9".repeat(64);
  const write = uid => report(db(uid),uid,id,"INVESTMENT");
  const results = await Promise.allSettled([write("writerOne"), write("writerOne"), write("writerTwo")]);
  assert.equal(results.filter(row=>row.status==="fulfilled").length,2);
  assert.equal((await getDoc(doc(db("readerOne"),"targets",id))).data().count,2);
});
test("reject overlength keys and forged counter types",async()=>{
  const user = db("writerLong");
  await assertFails(report(user,"writerLong","URL_"+"a".repeat(65)));
  await assertFails(setDoc(doc(user,"targets",key),{count:"3"}));
  await assertFails(setDoc(doc(user,"pushRegistrations","writerLong"),{entries:{}}));
});
