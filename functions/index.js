"use strict";
const {initializeApp} = require("firebase-admin/app");
const {getFirestore} = require("firebase-admin/firestore");
const {getMessaging} = require("firebase-admin/messaging");
const {onCall, HttpsError} = require("firebase-functions/v2/https");
const {onDocumentCreated} = require("firebase-functions/v2/firestore");
const {handlers} = require("./handlers");

initializeApp();
const options = {region:"asia-southeast1", maxInstances:3};
const {register,deliver} = handlers(getFirestore(), message => getMessaging().send(message));

exports.familyDevice = onCall(options, async request => {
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
