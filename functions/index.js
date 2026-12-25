"use strict";
const {initializeApp} = require("firebase-admin/app");
const {getFirestore} = require("firebase-admin/firestore");
const {getMessaging} = require("firebase-admin/messaging");
const {onCall, HttpsError} = require("firebase-functions/v2/https");
const {onDocumentCreated} = require("firebase-functions/v2/firestore");
const {handlers} = require("./handlers");

initializeApp();
const options = {region:"asia-southeast1", maxInstances:3};
// Neither Firebase Emulator nor a demo project may deliver to the real FCM service.
function dispatch(message) {
  if (process.env.FUNCTIONS_EMULATOR === "true" || process.env.FIRESTORE_EMULATOR_HOST ||
      process.env.GCLOUD_PROJECT?.startsWith("demo-")) return Promise.resolve("emulated");
  if (process.env.GCLOUD_PROJECT !== "scamshieldvn-mmb") throw Error("Unexpected project");
  return getMessaging().send(message);
}
const {register,deliver} = handlers(getFirestore(), dispatch);

exports.familyDevice = onCall({...options,enforceAppCheck:true}, async request => {
  try { return await register(request); }
  catch (error) {
    if (error instanceof HttpsError) throw error;
    throw new HttpsError("internal", "Device registration failed");
  }
});
exports.familyPush = onDocumentCreated({
  ...options, document:"inbox/{recipient}/alerts/{event}", retry:false
}, async event => {
  await deliver(event.params.recipient, event.params.event);
});


// QA only. The demo emulator may check two documented fixtures and never makes an external request.
if (process.env.FUNCTIONS_EMULATOR === "true" && process.env.GCLOUD_PROJECT === "demo-scamshield-vn") {
  const {createLookup, digest, prefix} = require("./safe-browsing");
  const {allowedUser} = require("./policy");
  const hit = digest("qa.example.test/flag");
  const lookup = createLookup(async prefixes => ({
    cacheDuration:"60s",
    fullHashes:prefixes.includes(prefix(hit)) ?
      [{fullHash:hit.toString("base64"),fullHashDetails:[{threatType:"SOCIAL_ENGINEERING"}]}] : []
  }));
  exports.webRiskFixture = onCall(options, async request => {
    if (!allowedUser(request.auth)) throw new HttpsError("permission-denied","Verified account required");
    const path = request.data?.sample;
    if (!["flag","unlisted"].includes(path) || Object.keys(request.data).length !== 1)
      throw new HttpsError("invalid-argument","Synthetic sample required");
    return {mock:true, verdict:await lookup(request.auth,"https://qa.example.test/"+path)};
  });
}
