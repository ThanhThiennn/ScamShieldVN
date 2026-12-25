import {createHash} from "node:crypto";
import {test} from "node:test";
import assert from "node:assert/strict";
import {assertFails,assertSucceeds} from "@firebase/rules-unit-testing";
import {collection, doc, deleteDoc, getDocFromServer, getDocs, setDoc, updateDoc, Timestamp} from "firebase/firestore";
import {db,seedLocal,withClaims} from "./support.js";
import admin from "../functions/cache-admin.js";
const {cacheKey, plan, canonical} = admin;
const ref = store => doc(store, "ai_explanation_cache", cacheKey);
test("two verified clients read one admin-published plan",async()=>{
  await admin.run("publish");
  for (const id of ["localAlpha","localBravo"]) {
    const row = await assertSucceeds(getDocFromServer(ref(db(id))));
    assert.deepEqual(row.data().plan,plan);
    assert.equal(row.data().canonical,canonical);
  }
});
test("no anonymous or unverified reads, no listing or client writes",async()=>{
  for (const store of [db(null),db("unverified",false)]) await assertFails(getDocFromServer(ref(store)));
  const user = db("localAlpha");
  await assertFails(getDocs(collection(user,"ai_explanation_cache")));
  await assertFails(updateDoc(ref(user),{plan}));
  await assertFails(deleteDoc(ref(user)));
  await assertFails(setDoc(doc(user,"ai_explanation_cache","f".repeat(64)),{plan}));
});
test("provider and self-declared profile do not replace verified email", async () => {
  await admin.run("publish");
  for (const claims of [{email_verified:true,email:"  "},{email_verified:true,email:"broken"},{email_verified:true}, {email_verified:true,email:""},
    {email_verified:false, email:"fixture@example.test", provider:"google.com",role:"admin"}]) {
    const client = withClaims("localGuest",claims);
    await assertFails(getDocFromServer(ref(client)));
    await assertFails(setDoc(doc(client,"users","localGuest"),{email_verified:true}));
  }
  const user = db("localAlpha");
  const mapping = doc(user,"pushOwners","a".repeat(64));
  await assertFails(getDocFromServer(mapping));
  await assertFails(setDoc(mapping,{uid:"localAlpha"}));
});
test("server rejects expired, excessive, spoofed and malformed entries",async()=>{
  const now = Date.now();
  const good = {cacheKey,canonical,plan,createdAt:Timestamp.fromMillis(now),expiresAt:Timestamp.fromMillis(now+60000)};
  for (const change of [{expiresAt:Timestamp.fromMillis(now-1)}, {expiresAt:Timestamp.fromMillis(now+604800001)},
    {createdAt:now}, {creator:"synthetic"}, {canonical:canonical+"X"}, {plan:{...plan,action:"APK"}},
    {plan:{...plan, secondary:"OTP_REQUEST"}},{plan:"x".repeat(600)}]) {
    await seedLocal(store=>setDoc(ref(store),{...good,...change}));
    await assertFails(getDocFromServer(ref(db("localAlpha"))));
  }
});
test("preview does not delete and bounded cleanup removes only expired rows", async()=>{
  await seedLocal(store=>setDoc(ref(store),{expiresAt:Timestamp.fromMillis(100)}));
  await admin.run("preview");
  await seedLocal(async store=>assert.ok((await getDocFromServer(ref(store))).exists()));
  await admin.run("prune");
  await seedLocal(async store=>assert.ok(!(await getDocFromServer(ref(store))).exists()));
});

test("cache digest binds the rules version and approved codes, including compatibility reads",async()=>{
  const now=Date.now();
  for (const [version,suffix,allowed] of [["3","",true],["4","",true],["5","",false],
      ["4",",OTP_REQUEST",false],["4",",UNREVIEWED",false]]) {
    const text=canonical.replace("1|1|4|","1|1|"+version+"|")+suffix;
    const key=createHash("sha256").update(text).digest("hex");
    const entry=store=>doc(store,"ai_explanation_cache",key);
    await seedLocal(store=>setDoc(entry(store),{cacheKey:key,canonical:text,plan,
      createdAt:Timestamp.fromMillis(now),expiresAt:Timestamp.fromMillis(now+60000)}));
    const get=getDocFromServer(entry(db("localReader")));
    if (allowed) await assertSucceeds(get);
    else await assertFails(get);
  }
});

test("sign-out and account switch cannot reuse a writer's permissions",async()=>{
  const owner="ownerFirst";
  await seedLocal(store=>setDoc(doc(store,"reportLimits",owner),{at:Timestamp.now()}));
  await assertSucceeds(getDocFromServer(doc(db(owner),"reportLimits",owner)));
  for (const user of [db(null),db("ownerSecond")]) {
    const root=doc(user,"reportLimits",owner);
    await assertFails(getDocFromServer(root));
    await assertFails(deleteDoc(root));
    await assertFails(updateDoc(root,{at:Timestamp.now()}));
    for(const name of ["pushOwners","pushRegistrations"]) {
      const device=doc(user,name,owner);
      await assertFails(getDocFromServer(device));
      await assertFails(setDoc(device,{uid:owner}));
      await assertFails(deleteDoc(device));
    }
  }
});
