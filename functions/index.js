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
