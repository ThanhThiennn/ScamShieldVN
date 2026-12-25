"use strict";
const {randomBytes,createHash} = require("node:crypto");
const {allowedUser, validRegistration, validAlert, payload, devicePattern, uidPattern, eventPattern} = require("./policy");
const {HttpsError} = require("firebase-functions/v2/https");

const maxAge = 30 * 86400000;

// Only the Admin SDK can read these documents. Never use an alert field as a token.
function handlers(db, send, wait = ms => new Promise(resolve => setTimeout(resolve, ms))) {
  const devices = uid => db.collection("pushRegistrations").doc(uid);

  const ownerOf = token => db.collection("pushOwners").doc(createHash("sha256").update(token).digest("hex"));

  async function register(request) {
    if (!allowedUser(request.auth)) throw new HttpsError("permission-denied", "Verify account");
    if (!validRegistration(request.data)) throw new HttpsError("invalid-argument", "Invalid registration");
    const {action, device, token, nonce} = request.data;
    const ref = devices(request.auth.uid);
    const proof = randomBytes(24).toString("hex");
    await db.runTransaction(async tx => {
      const current = (await tx.get(ref)).data() || {};
      const now = Date.now();
      const entries = Object.fromEntries(Object.entries(current.entries || {})
        .filter(([, entry]) => entry.until > now));
      const previous = current.entries?.[device];
      if (action !== "confirm" && previous?.token && !previous.proof) {
        const owner = ownerOf(previous.token);
        const binding = (await tx.get(owner)).data();
        if (binding?.uid === request.auth.uid && binding.device === device) tx.delete(owner);
      }
      if (action === "remove") {
        delete entries[device];
      } else if (action === "begin") {
        if (current.last > now - 30000 || (!entries[device] && Object.keys(entries).length >= 5))
          throw new HttpsError("resource-exhausted", "Try again later");
        current.last = now;
        entries[device] = {token, proof, until:now + 300000};
      } else {
        const pending = entries[device];
        if (!pending || pending.proof !== nonce) throw new HttpsError("permission-denied", "Expired challenge");
        // Transfer only after proof of delivery to this installation.
        const owner = ownerOf(pending.token);
        const prior = (await tx.get(owner)).data();
        if (prior && prior.uid !== request.auth.uid) {
          const oldRef = devices(prior.uid);
          const old = (await tx.get(oldRef)).data();
          if (old?.entries?.[prior.device]?.token === pending.token) {
            delete old.entries[prior.device];
            tx.set(oldRef, old);
          }
        }
        tx.set(owner, {uid:request.auth.uid,device,until:now + maxAge});
        for (const [key, entry] of Object.entries(entries)) {
          if (pending.token === entry.token) delete entries[key];
        }
        entries[device] = {token:pending.token, until:now + maxAge};
      }
      tx.set(ref, {last:current.last || 0, entries});
    });
    if (action === "begin") {
      // Proof goes only to the device. It is never returned by the callable.
      await send({token, data:{kind:"confirm",device,nonce:proof}, android:{ttl:300000}});
    }
    return {ok:true};
  }

  // A retry is allowed only after an explicit rejection. Never retry an ambiguous send timeout.
  async function canRetry(recipient, id, device, entry) {
    const box = db.collection("inbox").doc(recipient);
    return db.runTransaction(async tx => {
      const alert = (await tx.get(box.collection("alerts").doc(id))).data();
      if (typeof alert?.sender !== "string" || !uidPattern.test(alert.sender) ||
          ![recipient+"~"+alert.sender,alert.sender+"~"+recipient].includes(alert.link)) return false;
      const [link,limit,registry,owner,claim] = await tx.getAll(
        db.collection("links").doc(alert.link), box.collection("limits").doc(alert.sender),
        devices(recipient), ownerOf(entry.token), box.collection("pushClaims").doc(id));
      const current=registry.data()?.entries?.[device], assigned=owner.data(), now=Date.now();
      return claim.exists && current?.token===entry.token && current.until===entry.until &&
        current.until>now && !Object.hasOwn(current,"proof") && assigned?.uid===recipient &&
        assigned.device===device && assigned.until===entry.until &&
        validAlert(recipient,id,alert,link.data(),limit.data(),now);
    });
  }

  async function deliver(recipient, id) {
    if (typeof recipient !== "string" || typeof id !== "string" ||
        !uidPattern.test(recipient) || !eventPattern.test(id)) return 0;
    const box = db.collection("inbox").doc(recipient);
    const alertRef = box.collection("alerts").doc(id);
    const claim = box.collection("pushClaims").doc(id);
    const registry = devices(recipient);
    const selected = await db.runTransaction(async tx => {
      if ((await tx.get(claim)).exists) return [];
      const alert = (await tx.get(alertRef)).data();
      if (!alert || !uidPattern.test(alert.sender) ||
          ![recipient+"~"+alert.sender,alert.sender+"~"+recipient].includes(alert.link)) return [];
      const [link, limit, registered] = await tx.getAll(db.collection("links").doc(alert.link),
        box.collection("limits").doc(alert.sender), registry);
      const now = Date.now();
      if (!validAlert(recipient, id, alert, link.data(), limit.data(), now)) return [];
      const list = Object.entries(registered.data()?.entries || {})
        .filter(([device, d]) => devicePattern.test(device) && d && !Object.hasOwn(d, "proof") &&
          Number.isSafeInteger(d.until) && d.until > now && d.until <= now + maxAge &&
          validRegistration({action:"begin",device,token:d.token})).slice(0,5);
      const owners = list.length ? await tx.getAll(...list.map(([,d])=>ownerOf(d.token))) : [];
      const owned = list.filter(([device,d],i)=>{
        const owner = owners[i].data();
        return owner?.uid === recipient && owner.device === device && owner.until === d.until;
      });
      // At most once, even if the Firestore trigger is redelivered.
      tx.create(claim, {at:alert.at});
      return owned;
    });
    const results = await Promise.all(selected.map(async ([device, entry]) => {
      try {
        const message={token:entry.token, data:payload(id, device), android:{priority:"high",ttl:300000}};
        try {
          await send(message);
        } catch (error) {
          if (error?.code !== "messaging/server-unavailable") throw error;
          const header = error.httpResponse?.headers?.["retry-after"];
          const delay = header == null ? 10000 : /^\d+$/.test(header)
            ? Number(header)*1000 : Date.parse(header)-Date.now();
          // Stay within this handler's lifetime. Use the inbox if a longer wait is required.
          if (!Number.isFinite(delay) || delay>20000) return 0;
          await wait(Math.max(10000,delay)+Math.floor(Math.random()*2000));
          if (!await canRetry(recipient,id,device,entry)) return 0;
          await send(message);
        }
        return 1;
      } catch (error) {
        if (error?.code === "messaging/registration-token-not-registered") {
          await db.runTransaction(async tx => {
            const state = (await tx.get(registry)).data();
            const current = state?.entries?.[device];
            // Do not remove a new challenge or a re-confirmed registration after a late send error.
            if (current && !Object.hasOwn(current, "proof") &&
                current.token === entry.token && current.until === entry.until) {
              const owner = ownerOf(entry.token);
              const assigned = (await tx.get(owner)).data();
              if (assigned?.uid === recipient && assigned.device === device && assigned.until === entry.until)
                tx.delete(owner);
              delete state.entries[device];
              tx.set(registry, state);
            }
          });
        }
        return 0;
      }
    }));
    return results.reduce((sum, n) => sum + n, 0);
  }
  return {register, deliver};
}
module.exports = {handlers};
