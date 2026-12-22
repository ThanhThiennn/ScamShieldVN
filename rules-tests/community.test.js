import { test } from "node:test";
import assert from "node:assert/strict";
import { assertFails, assertSucceeds } from "@firebase/rules-unit-testing";
import { doc, collection, getDocs, getDoc, setDoc, deleteDoc, serverTimestamp, increment, writeBatch } from "firebase/firestore";
import { db } from "./support.js";

const key = "URL_" + "a".repeat(64);
const reason = "JOBS";
function report(store, user, target = key, category = reason, by = 1) {
  const batch = writeBatch(store);
  const vote = { reason: category, at: serverTimestamp() };
  batch.set(doc(store, "reportLimits", user), { target, ...vote });
  batch.set(doc(store, "targets", target, "votes", user), vote);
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
  await assertFails(getDoc(doc(alice,"targets", key, "votes", "bob")));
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
  await assertFails(setDoc(doc(eve,"targets",key,"votes","eve"), {reason, at:serverTimestamp()}));
});
test("phone and account votes stay separate, no writes outside the paired transaction", async () => {
  for (const [user,type] of [["casePhone","PHONE"],["caseBank","BANK_ACCOUNT"]]) {
    const store = db(user);
    const id = type + "_" + "e".repeat(64);
    await assertSucceeds(report(store,user,id,"PHISHING"));
    assert.equal((await getDoc(doc(store,"targets",id))).data().count,1);
    await assertFails(setDoc(doc(store,"targets",id,"votes",user),{reason:"OTHER",at:serverTimestamp()}));
    await assertFails(deleteDoc(doc(store,"targets",id)));
    await assertFails(deleteDoc(doc(store,"targets",id,"votes",user)));
    await assertFails(getDoc(doc(db("another"),"reportLimits",user)));
  }
});
