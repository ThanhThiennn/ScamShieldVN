import { test } from "node:test";
import assert from "node:assert/strict";
import { assertFails, assertSucceeds } from "@firebase/rules-unit-testing";
import { collection, doc, getDocs, getDoc, setDoc, updateDoc, deleteDoc, query, limit, where, serverTimestamp, writeBatch } from "firebase/firestore";
import { db } from "./support.js";

const a = "sampleAlice", b = "sampleBob", c = "sampleEve";
const key = a + "~" + b;
const link = (user) => doc(db(user), "links", key);
const invite = () => ({members:[a,b], state:"pending", at:serverTimestamp()});
const inbox = (user, id) => doc(db(user), "inbox", b, "alerts", id);
function send(user, to = b, extra = {}) {
  const store = db(user);
  const batch = writeBatch(store);
  const ref = doc(collection(store, "inbox", to, "alerts"));
  batch.set(ref, {link:key, sender:user, read:false, at:serverTimestamp(), ...extra});
  batch.set(doc(store,"inbox",to,"limits",user), {event:ref.id, at:serverTimestamp()});
  return batch.commit().then(() => ref.id);
}
test("cannot invite as another, self, unverified, preaccepted or with personal fields", async () => {
  await assertFails(setDoc(link(c), invite()));
  await assertFails(setDoc(doc(db(a,false),"links",key),invite()));
  await assertFails(setDoc(doc(db(a),"links",a+"~"+a), {...invite(),members:[a,a]}));
  await assertFails(setDoc(link(a), {...invite(),state:"active"}));
  await assertFails(setDoc(link(a), {...invite(),email:"private"}));
});
test("only recipient accepts, pending grants no alerts, no reverse pair", async () => {
  await assertSucceeds(setDoc(link(a),invite()));
  await assertFails(setDoc(doc(db(b),"links",b+"~"+a), {...invite(),members:[b,a]}));
  await assertFails(getDoc(link(c)));
  await assertFails(deleteDoc(link(c)));
  await assertFails(updateDoc(link(a),{state:"active"}));
  await assertFails(updateDoc(link(c),{state:"active"}));
  await assertFails(updateDoc(link(b),{state:"active",members:[a,c]}));
  await assertFails(send(a));
  await assertFails(getDocs(collection(db(c),"links")));
  await assertSucceeds(getDocs(query(collection(db(b),"links"),where("members","array-contains",b),limit(25))));
  await assertSucceeds(updateDoc(link(b),{state:"active"}));
});
test("alert limited to active pair, no payload, no forged sender or spam", async () => {
  await assertFails(send(c));
  await assertFails(send(a,c));
  await assertFails(send(a,b,{text:"test"}));
  await assertFails(send(a,b,{sender:c}));
  const id = await assertSucceeds(send(a));
  await assertFails(send(a));
  await assertFails(getDoc(inbox(a,id)));
  await assertFails(getDoc(inbox(c,id)));
  assert.equal((await getDoc(inbox(b,id))).data().read,false);
  await assertFails(updateDoc(inbox(c,id),{read:true}));
  await assertFails(updateDoc(inbox(b,id),{read:true,sender:c}));
  await assertSucceeds(updateDoc(inbox(b,id),{read:true}));
  await assertFails(updateDoc(inbox(b,id),{read:false}));
});
test("unlink blocks alerts in reverse direction, either side can remove pending", async () => {
  await assertSucceeds(deleteDoc(link(a)));
  await assertFails(send(b,a));
  await assertSucceeds(setDoc(link(a),invite()));
  await assertSucceeds(deleteDoc(link(b)));
  await assertSucceeds(setDoc(link(a),invite()));
  await assertSucceeds(deleteDoc(link(a)));
});
test("private push bindings and claims are never client accessible", async () => {
  for (const path of ["pushRegistrations/"+a, "inbox/"+a+"/pushClaims/"+"E".repeat(20)]) {
    const ref = doc(db(a),path);
    await assertFails(getDoc(ref));
    await assertFails(setDoc(ref,{arbitrary:"value"}));
    await assertFails(deleteDoc(ref));
  }
});
test("no fabricated stamp, extra fields, cross user query or delete", async () => {
  const from = db(a);
  await assertFails(setDoc(doc(from,"inbox",b,"limits",a),{at:serverTimestamp(),event:"A".repeat(20)}));
  await assertFails(getDocs(collection(from,"inbox",b,"alerts")));
  const receiver = db(b);
  const events = await getDocs(query(collection(receiver,"inbox",b,"alerts"),limit(20)));
  assert.equal(events.size,1);
  await assertFails(deleteDoc(events.docs[0].ref));
  await assertFails(updateDoc(events.docs[0].ref,{text:"synthetic"}));
});
test("family queries must be bounded even for the owner", async () => {
  const alerts = collection(db(b),"inbox",b,"alerts");
  const links = query(collection(db(b),"links"),where("members","array-contains",b));
  await assertFails(getDocs(alerts));
  await assertFails(getDocs(query(alerts,limit(21))));
  await assertFails(getDocs(query(collection(db(c),"inbox",b,"alerts"),limit(20))));
  await assertFails(getDocs(links));
  await assertFails(getDocs(query(links,limit(26))));
  await assertSucceeds(getDocs(query(links,limit(25))));
});
test("unauthenticated users cannot query links, read alerts, or send invitations", async () => {
  const guest = db(null);
  await assertFails(getDocs(query(collection(guest,"links"),where("members","array-contains",a),limit(25))));
  await assertFails(getDocs(query(collection(guest,"inbox",b,"alerts"),limit(20))));
  await assertFails(setDoc(doc(guest,"links",key),invite()));
});

test("an alert cannot accompany unlink in the same atomic commit", async () => {
  const sender = "simultaneousUser", recipient = "simultaneousPeer";
  const id = sender + "~" + recipient;
  const client = db(sender);
  const relationship = doc(client, "links", id);
  await assertSucceeds(setDoc(relationship, {...invite(),members:[sender,recipient]}));
  await assertSucceeds(updateDoc(doc(db(recipient),"links",id),{state:"active"}));
  const batch = writeBatch(client);
  const event = doc(collection(client,"inbox",recipient,"alerts"));
  batch.delete(relationship);
  batch.set(event,{link:id, sender, read:false, at:serverTimestamp()});
  batch.set(doc(client,"inbox",recipient,"limits",sender),{event:event.id,at:serverTimestamp()});
  await assertFails(batch.commit());
  await assertSucceeds(deleteDoc(relationship));
  await assertFails(send(sender,recipient,{link:id}));
  await assertFails(send(recipient,sender,{link:id}));
});
