"use strict";
const {test} = require("node:test");
const assert = require("node:assert/strict");
const {validAlert,validRegistration,allowedUser,payload} = require("../policy");
const {randomUUID,createHash} = require("node:crypto");
const sender = "testSender", recipient = "testReceiver", id = "A".repeat(20);
const device = randomUUID();
const now = Date.now();
const at = {toMillis:()=>now};
const link = {members:[sender,recipient],state:"active",at};
const alert = {at,sender,read:false,link:link.members.join("~")};
const stamp = {at,event:id};
const auth = {uid:recipient,token:{email_verified:true,email:"qa@example.test"}};

test("bind only verified caller and allow no routing parameters", () => {
  const input = {action:"begin",device,token:"x".repeat(80)};
  assert.ok(allowedUser(auth));
  assert.ok(!allowedUser(null) && !allowedUser({...auth,token:{}}));
  assert.ok(validRegistration(input));
  assert.ok(!validRegistration({...input,uid:sender}));
  assert.ok(!validRegistration({...input,token:""}));
  assert.ok(!validRegistration({...input,body:"content"}));
  assert.deepEqual(payload(id,device), {kind:"family",event:id,device});
});
test("reject forged, read, stale, replayed, revoked and unlinked events", () => {
  const valid = (a=alert,l=link,s=stamp,t=now)=>validAlert(recipient,id,a,l,s,t);
  assert.ok(valid());
  for (const a of [{...alert,sender:recipient},{...alert,read:true},{...alert,text:"private"},
    {...alert,link:"wrong"},{...alert,sender:"someoneElse"}]) assert.equal(valid(a),false);
  assert.equal(valid(alert,{...link,state:"pending"}),false);
  assert.equal(valid(alert,{...link,at:{toMillis:()=>now+5}}),false);
  assert.equal(valid(alert,link,{...stamp,event:"old"}),false);
  assert.equal(valid(alert,link,stamp,now+300001),false);
});

test("emulator transactions, proof of receipt, replay and revocation", {
  skip: !/^127\.0\.0\.1:\d{1,5}$/.test(process.env.FIRESTORE_EMULATOR_HOST ?? "")
}, async t => {
  const {initializeApp,deleteApp} = require("firebase-admin/app");
  const {getFirestore,Timestamp} = require("firebase-admin/firestore");
  const app = initializeApp({projectId:"demo-scamshield-vn"});
  const db = getFirestore(app);
  t.after(async()=>{await db.terminate();await deleteApp(app)});
  const sent = [];
  const {register,deliver} = require("../handlers").handlers(db,async m=>sent.push(m));
  const call = data => register({auth,data:{device,...data}});
  await call({action:"begin",token:"t".repeat(64)});
  assert.equal(sent.length,1);
  await assert.rejects(call({action:"confirm",nonce:"0".repeat(48)}));
  await call({action:"confirm",nonce:sent[0].data.nonce});
  await assert.rejects(call({action:"confirm",nonce:sent[0].data.nonce}));
  const ref = db.doc("links/"+alert.link);
  const time = Timestamp.now();
  await ref.set({...link,at:time});
  async function create(event) {
    await db.doc("inbox/"+recipient+"/alerts/"+event).set({...alert,at:time});
    await db.doc("inbox/"+recipient+"/limits/"+sender).set({event,at:time});
  }
  await create(id);
  assert.equal(await deliver(recipient,id),1);
  assert.equal(await deliver(recipient,id),0);
  assert.deepEqual(sent[1].data,payload(id,device));
  const next = "B".repeat(20);
  await create(next);
  await ref.delete();
  assert.equal(await deliver(recipient,next),0);
  await call({action:"remove"});
  await ref.set({...link,at:time});
  assert.equal(await deliver(recipient,next),0);
  assert.equal(sent.length,2);
});

test("refuse malformed device identifiers and non-string principals", () => {
  assert.equal(validRegistration({action:"remove", device:"-".repeat(36)}),false);
  assert.equal(allowedUser({...auth,uid:[recipient]}),false);
});

test("concurrent redelivery claims once and preserves a new challenge on stale token errors", {
  skip: !/^127\.0\.0\.1:\d{1,5}$/.test(process.env.FIRESTORE_EMULATOR_HOST ?? "")
}, async t => {
  const {initializeApp,deleteApp} = require("firebase-admin/app");
  const {getFirestore,Timestamp} = require("firebase-admin/firestore");
  const app = initializeApp({projectId:"demo-scamshield-vn"}, "race");
  const db = getFirestore(app);
  t.after(async()=>{await db.terminate();await deleteApp(app)});
  const reg = db.doc("pushRegistrations/"+recipient);
  const time = Timestamp.now();
  const event = "R".repeat(20);
  const entry = {token:"t".repeat(64),until:Date.now()+120000};
  await db.doc("pushOwners/"+createHash("sha256").update(entry.token).digest("hex"))
    .set({uid:recipient,device,until:entry.until});
  await reg.set({entries:{[device]:entry,[randomUUID()]:{...entry,proof:"pending"},
    [randomUUID()]:{token:"bad",until:entry.until}}});
  await db.doc("links/"+alert.link).set({...link,at:time});
  await db.doc("inbox/"+recipient+"/alerts/"+event).set({...alert,at:time});
  await db.doc("inbox/"+recipient+"/limits/"+sender).set({event,at:time});
  let attempts = 0;
  const {deliver} = require("../handlers").handlers(db,async () => {
    attempts++;
    await reg.set({entries:{[device]:{...entry,proof:"p".repeat(48)}}});
    throw Object.assign(new Error("stale"),{code:"messaging/registration-token-not-registered"});
  });
  await Promise.all([deliver(recipient,event),deliver(recipient,event)]);
  assert.equal(attempts,1);
  assert.ok((await reg.get()).data().entries[device].proof);
});


test("device proof transfers token ownership without trusting a supplied UID", {
  skip: process.env.FIRESTORE_EMULATOR_HOST !== "127.0.0.1:8080"
}, async t => {
  const {initializeApp,deleteApp} = require("firebase-admin/app");
  const {getFirestore} = require("firebase-admin/firestore");
  const app = initializeApp({projectId:"demo-scamshield-vn"},"owners");
  const db = getFirestore(app);
  t.after(async()=>{await db.terminate();await deleteApp(app)});
  const token = randomUUID();
  const owner = db.doc("pushOwners/"+createHash("sha256").update(token).digest("hex"));
  let proof;
  const {register} = require("../handlers").handlers(db,async msg=>{proof=msg.data.nonce});
  const call = (uid,data)=>register({auth:{...auth,uid},data:{device,...data}});
  for (const uid of ["ownerAlpha","ownerBravo"]) {
    await call(uid,{action:"begin",token});
    if (uid==="ownerBravo") assert.equal((await owner.get()).get("uid"),"ownerAlpha");
    await call(uid,{action:"confirm",nonce:proof});
    assert.equal((await owner.get()).get("uid"),uid);
  }
  assert.deepEqual((await db.doc("pushRegistrations/ownerAlpha").get()).get("entries"),{});
  await call("ownerAlpha",{action:"remove"});
  assert.equal((await owner.get()).get("uid"),"ownerBravo");
  await call("ownerBravo",{action:"remove"});
  assert.equal((await owner.get()).exists,false);
});

test("one transient retry only while consent, unread state and ownership still hold", {
  skip: !/^127\.0\.0\.1:\d{1,5}$/.test(process.env.FIRESTORE_EMULATOR_HOST ?? "")
},async t=>{
  const {initializeApp,deleteApp}=require("firebase-admin/app");
  const {getFirestore,Timestamp}=require("firebase-admin/firestore");
  const app=initializeApp({projectId:"demo-scamshield-vn"},"retry");
  const db=getFirestore(app);
  t.after(async()=>{await db.terminate();await deleteApp(app);});
  const owner="retryReceiver";
  const members=[sender,owner], pair=members.join("~"), path="inbox/"+owner;
  const token=randomUUID(), until=Date.now()+120000;
  const binding=db.doc("pushOwners/"+createHash("sha256").update(token).digest("hex"));
  const registry=db.doc("pushRegistrations/"+owner);
  const relation=db.doc("links/"+pair);
  await registry.set({entries:{[device]:{token,until}}});
  for(const scenario of ["recovers","twice","unlinked","read","transferred","ambiguous","throttled"]) {
    const event=randomUUID().replaceAll("-","").slice(0,20);
    const row=db.doc(path+"/alerts/"+event);
    const at=Timestamp.now();
    await binding.set({uid:owner,device,until});
    await relation.set({members,state:"active",at});
    await row.set({sender,link:pair,read:false,at});
    await db.doc(path+"/limits/"+sender).set({event,at});
    let attempts=0, waits=0, interval=0;
    const {deliver}=require("../handlers").handlers(db,async()=>{
      attempts++;
      if(scenario==="recovers" && attempts===2) return;
      const error=Error("synthetic");
      error.code=scenario==="ambiguous"?"messaging/unknown-error":"messaging/server-unavailable";
      if(scenario==="throttled")error.httpResponse={headers:{"retry-after":"120"}};
      throw error;
    },async ms=>{
      waits++;interval=ms;
      if(scenario==="unlinked")await relation.delete();
      if(scenario==="read")await row.update({read:true});
      if(scenario==="transferred")await binding.update({uid:"anotherOwner"});
    });
    assert.equal(await deliver(owner,event),scenario==="recovers"?1:0,scenario);
    assert.equal(await deliver(owner,event),0);
    assert.equal(attempts,["recovers","twice"].includes(scenario)?2:1,scenario);
    assert.equal(waits,["ambiguous","throttled"].includes(scenario)?0:1);
    if(waits) assert.ok(interval>=10000 && interval<12000);
  }
});
