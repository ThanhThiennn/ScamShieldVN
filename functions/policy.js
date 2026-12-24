"use strict";

const uidPattern = /^[A-Za-z0-9_-]{8,128}$/;
const eventPattern = /^[A-Za-z0-9]{20}$/;
const devicePattern = /^[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}$/;
const sameKeys = (data, keys) => data && Object.keys(data).sort().join(",") === keys;
const timestamp = value => typeof value?.toMillis === "function" ? value.toMillis() : NaN;

function allowedUser(auth) {
  return typeof auth?.uid === "string" && uidPattern.test(auth.uid) && auth.token?.email_verified === true &&
    typeof auth.token.email === "string" && /^[^\s@]+@[^\s@]+$/.test(auth.token.email);
}

function validRegistration(input) {
  if (!input || typeof input.device !== "string" || !devicePattern.test(input.device)) return false;
  switch (input.action) {
    case "begin": return sameKeys(input, "action,device,token") && typeof input.token === "string"
      && /^[a-zA-Z0-9_.:-]{32,4096}$/.test(input.token);
    case "confirm": return sameKeys(input, "action,device,nonce") && typeof input.nonce === "string"
      && /^[a-f0-9]{48}$/.test(input.nonce);
    case "remove": return sameKeys(input, "action,device");
    default: return false;
  }
}

function validAlert(recipient, id, alert, link, limit, now) {
  if (!uidPattern.test(recipient) || !eventPattern.test(id) ||
      !sameKeys(alert, "at,link,read,sender") || alert.read !== false ||
      typeof alert.sender !== "string" || !uidPattern.test(alert.sender) || recipient === alert.sender) return false;
  const at = timestamp(alert.at);
  const members = link?.members;
  return now >= at && now - at <= 300000 &&
    link?.state === "active" && timestamp(link.at) <= at &&
    Array.isArray(members) && members.length === 2 &&
    members.includes(recipient) && members.includes(alert.sender) && members.join("~") === alert.link &&
    limit?.event === id && timestamp(limit.at) === at;
}

function payload(id, device) {
  return {kind:"family", event:id, device};
}
module.exports = {devicePattern,allowedUser, validRegistration, validAlert, payload, uidPattern, eventPattern};
