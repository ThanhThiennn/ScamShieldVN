"use strict";
const {createHash} = require("node:crypto");
const {initializeApp, deleteApp} = require("firebase-admin/app");
const {getFirestore, Timestamp} = require("firebase-admin/firestore");

// Explicitly reviewed synthetic fixture. No caller-supplied data or production deployment path.
const canonical = "1|1|2|gemini-3.5-flash-lite|vi-VN|MESSAGE|SUSPICIOUS|OTP_REQUEST,PRESSURE";
const cacheKey = createHash("sha256").update(canonical).digest("hex");
const plan = Object.freeze({primary:"OTP_REQUEST", secondary:"PRESSURE", action:"OTP_REQUEST"});
const name = "ai_explanation_cache";
async function run(action) {
  if (!/^127\.0\.0\.1:\d{1,5}$/.test(process.env.FIRESTORE_EMULATOR_HOST || "") ||
      !["publish", "preview", "prune"].includes(action)) throw Error("Local Emulator and explicit action required");
  const app = initializeApp({projectId:"demo-scamshield-vn"});
  const db = getFirestore(app);
  try {
    const collection = db.collection(name);
    const now = Date.now();
    if (action === "publish") {
      await collection.doc(cacheKey).set({canonical, cacheKey, plan,
        createdAt:Timestamp.fromMillis(now), expiresAt:Timestamp.fromMillis(now+604800000)});
      console.log("Published one synthetic plan on emulator");
    } else {
      const expired = await collection.where("expiresAt","<=",Timestamp.fromMillis(now)).limit(50).get();
      console.log(action, expired.size);
      if (action === "prune" && expired.size) {
        const batch = db.batch();
        for (const row of expired.docs) batch.delete(row.ref,{lastUpdateTime:row.updateTime});
        await batch.commit();
      }
    }
  } finally {await db.terminate(); await deleteApp(app);}
}
if (require.main === module) run(process.argv[2]).catch(()=>{console.error("Cache operation failed");process.exitCode=1;});
module.exports = {run, canonical, cacheKey, plan};
