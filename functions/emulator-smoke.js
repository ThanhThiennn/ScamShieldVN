// Invoke only inside Firebase emulators:exec. Never accept a caller-supplied host or Firebase project.
"use strict";
const {initializeApp, deleteApp} = require("firebase-admin/app");
const {getFirestore, Timestamp} = require("firebase-admin/firestore");
const {randomBytes} = require("node:crypto");
const assert = require("node:assert/strict");

async function smoke() {
  assert.equal(process.versions.node.split(".")[0],"22");
  console.log("Runtime", process.version);
  const projectId = "demo-scamshield-vn";
  assert.equal(process.env.FIRESTORE_EMULATOR_HOST, "127.0.0.1:8080");
  const app = initializeApp({projectId});
  const store = getFirestore(app);
  try {
    const response = await fetch("http://127.0.0.1:5001/" + projectId + "/asia-southeast1/familyDevice", {
      method:"POST", headers:{"Content-Type":"application/json"},
      body:JSON.stringify({data:{action:"remove"}}), redirect:"error", signal:AbortSignal.timeout(45000)
    });
    assert.ok([401,403].includes(response.status));
    console.log("PASS callable rejects missing authorization");
    const sender="fixtureSender", recipient="fixtureReceiver";
    const inbox=store.collection("inbox").doc(recipient);
    const event=randomBytes(10).toString("hex");
    const link=sender+"~"+recipient, at=Timestamp.now();
    const batch=store.batch();
    batch.set(store.doc("links/"+link),{members:[sender,recipient],state:"active",at});
    batch.set(inbox.collection("limits").doc(sender),{at,event});
    batch.set(inbox.collection("alerts").doc(event),{at,link,sender,read:false});
    await batch.commit();
    for (let i=0;i<40;i++) {
      const row=await inbox.collection("pushClaims").doc(event).get();
      if (row.exists && row.get("at").isEqual(at)) {
        console.log("PASS Firestore emulator invoked onDocumentCreated and wrote claim");
        // Independently exercise the same trigger path after the recipient has marked an alert read.
        const readEvent=randomBytes(10).toString("hex"), control=randomBytes(10).toString("hex");
        const when=Timestamp.now(), revoked=store.batch();
        for (const [key,read] of [[readEvent,true],[control,false]]) {
          const other=read ? "readSender" : "liveSender";
          const pair=other+"~"+recipient;
          revoked.set(store.doc("links/"+pair),{members:[other,recipient],state:"active",at:when});
          revoked.set(inbox.collection("limits").doc(other),{at:when,event:key});
          revoked.set(inbox.collection("alerts").doc(key),{at:when,link:pair,sender:other,read});
        }
        await revoked.commit();
        const claims=inbox.collection("pushClaims");
        for (let n=0;n<30;n++) {
          if ((await claims.doc(control).get()).exists) break;
          await new Promise(resolve=>setTimeout(resolve,1000));
        }
        assert.ok((await claims.doc(control).get()).exists);
        await new Promise(resolve=>setTimeout(resolve,1500));
        assert.equal((await claims.doc(readEvent).get()).exists,false);
        console.log("PASS no claim observed for already-read alert with positive control");
        return;
      }
      await new Promise(resolve=>setTimeout(resolve,1000));
    }
    throw Error("No valid claim");
  } finally { await store.terminate();await deleteApp(app); }
}
smoke().catch(error=>{console.error("FAIL functions smoke",error.name);process.exitCode=1;});
