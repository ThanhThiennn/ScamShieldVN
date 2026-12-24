"use strict";

// Local, non-commercial backend. The caller supplies a verified Firebase context, never a destination or API key.
const {createHash} = require("node:crypto");
const {isIP} = require("node:net");
const {getDomain} = require("tldts");
const {allowedUser} = require("./policy");
const ENDPOINT = "https://safebrowsing.googleapis.com/v5/hashes:search";
const types = new Set(["MALWARE","SOCIAL_ENGINEERING","UNWANTED_SOFTWARE","POTENTIALLY_HARMFUL_APPLICATION"]);
function requireValid(ok) { if (!ok) throw new Error("Invalid lookup"); }
function unescapeBytes(value) {
  let text = Buffer.from(value,"utf8").toString("latin1");
  for (let i=0; i<32; i++) {
    const next = text.replace(/%([a-f\d]{2})/gi,(_,n)=>String.fromCharCode(parseInt(n,16)));
    if (text===next) return next;
    text=next;
  }
  throw new Error("Encoding depth");
}
function escapeBytes(value) {
  return value.replace(/[\x00-\x20\x7f-\xff#%]/g,c=>"%"+c.charCodeAt(0).toString(16).padStart(2,"0").toUpperCase());
}
function expressions(input) {
  requireValid(typeof input==="string" && input.length>0 && input.length<=4096);
  const raw = input.trim().replace(/[\t\r\n]/g,"").split("#",1)[0];
  const parts = /^https?:\/\/([^/?#]+)(.*)$/i.exec(raw);
  requireValid(parts && !raw.includes("\\"));
  const hostPort = new TextDecoder("utf-8",{fatal:true}).decode(Buffer.from(unescapeBytes(parts[1]),"latin1"));
  requireValid(!/[@\\/?#%\s\x00-\x1f]/.test(hostPort));
  const cleaned = hostPort.replace(/^\.+/,"").replace(/\.+(?=:|$)/g,"").replace(/\.{2,}/g,".");
  let host = new URL("https://"+cleaned+"/").hostname.toLowerCase();
  const mapped = /^\[(?:::ffff|64:ff9b:):([a-f\d]+):([a-f\d]+)\]$/.exec(host);
  if (mapped) host=mapped.slice(1).flatMap(h=>[parseInt(h,16)>>8,parseInt(h,16)&255]).join(".");
  requireValid(host.length && host.length<=253);
  const hosts = new Set([host]);
  if (!isIP(host) && !host.startsWith("[")) {
    requireValid(/^[a-z0-9.-]+$/.test(host) && host.includes("."));
    const base=getDomain(host,{allowPrivateDomains:true});
    if (base) {
      const labels=host.split("."), count=base.split(".").length;
      for (let n=count; n<=labels.length && n<count+4; n++) hosts.add(labels.slice(-n).join("."));
    }
  }
  const suffix = unescapeBytes(parts[2]);
  const q = suffix.indexOf("?");
  const path = (q<0 ? suffix : suffix.slice(0,q)) || "/";
  requireValid(path.startsWith("/") && !path.includes("\\"));
  const stack=[];
  for (const item of path.slice(1).split("/")) {
    if (item==="..") stack.pop();
    else if (item!==".") stack.push(item);
  }
  const trail = /\/\.{1,2}$/.test(path) ? "/" : "";
  const full = escapeBytes(("/"+stack.join("/")+trail).replace(/\/{2,}/g,"/"));
  const paths = new Set([full]);
  if (q>=0) paths.add(full+escapeBytes(suffix.slice(q)));
  let slash=0;
  for (let i=0; i<4 && slash>=0; i++) {
    paths.add(full.slice(0,slash+1));
    slash=full.indexOf("/",slash+1);
  }
  return [...hosts].flatMap(h=>[...paths].map(p=>h+p));
}

const digest = value=>createHash("sha256").update(value).digest();
const prefix = hash=>hash.subarray(0,4).toString("base64");
function googleTransport(apiKey) {
  requireValid(typeof apiKey==="string" && apiKey.length>0);
  return async (prefixes,signal)=>{
    const url=new URL(ENDPOINT);
    for (const p of prefixes) url.searchParams.append("hashPrefixes",p);
    const res=await fetch(url,{signal,redirect:"error",headers:{"X-Goog-Api-Key":apiKey}});
    if (!res.ok) {
      const header = res.headers.get("retry-after");
      await res.body?.cancel().catch(()=>{});
      const retryMs = header && /^\d+$/.test(header) ? Number(header)*1000 : Date.parse(header)-Date.now();
      throw Object.assign(new Error("Provider unavailable"),{status:res.status,retryMs});
    }
    const chunks=[];
    let size=0;
    for await (const part of res.body) {
      size+=part.length;
      requireValid(size<=262144);
      chunks.push(part);
    }
    return JSON.parse(Buffer.concat(chunks).toString("utf8"));
  };
}

function createLookup(transport,{clock=Date.now,timeout=4000}={}) {
  const cache=new Map(), users=new Map();
  let total=0, reset=0, active=0, blockedUntil=0;
  return async function lookup(auth, input, signal) {
    if (!allowedUser(auth)) return "DENIED";
    const now=clock();
    if (now>=reset) {total=0;users.clear();reset=now+60000;}
    const count=users.get(auth.uid)||0;
    if (count>=6 || total>=60 || active>=4) return "LIMIT";
    users.set(auth.uid,count+1);
    total++;
    let hashes;
    try { hashes=expressions(input).map(digest); } catch { return "INVALID"; }
    if (signal?.aborted) return "CANCELLED";
    for (const [key,item] of cache) if (item.until<=now) cache.delete(key);
    const keys=[...new Set(hashes.map(prefix))];
    const missing=keys.filter(k=>!cache.has(k));
    const answers=new Map(keys.map(k=>[k,cache.get(k)?.matches]));
    const validThrough=Math.min(...keys.map(k=>cache.get(k)?.until??Infinity));
    if (missing.length) {
      if (!transport) return "UNAVAILABLE";
      if (now<blockedUntil) return "LIMIT";
      const deadline=AbortSignal.timeout(timeout);
      active++;
      try {
        const control=signal?AbortSignal.any([signal,deadline]):deadline;
        const reply=await transport(missing,control);
        control.throwIfAborted();
        requireValid(typeof reply?.cacheDuration==="string" && /^\d+(?:\.\d{1,9})?s$/.test(reply.cacheDuration));
        const duration=Math.floor(Number(reply.cacheDuration.slice(0,-1))*1000);
        requireValid(Number.isSafeInteger(duration+clock()) &&
          (reply.fullHashes===undefined || Array.isArray(reply.fullHashes)));
        const groups=new Map(missing.map(p=>[p,new Set()]));
        for (const row of reply.fullHashes??[]) {
          requireValid(typeof row?.fullHash==="string" && Array.isArray(row.fullHashDetails) &&
            row.fullHashDetails.length>0 && row.fullHashDetails.every(d=>
              typeof d?.threatType==="string" && d.threatType.length>0 &&
              (d.attributes===undefined || Array.isArray(d.attributes) && d.attributes.every(a=>typeof a==="string"))));
          const bytes=Buffer.from(row.fullHash,"base64"), group=groups.get(prefix(bytes));
          requireValid(bytes.length===32 && bytes.toString("base64")===row.fullHash && group && Array.isArray(row.fullHashDetails));
          // This is a top-level navigation. Skip canaries, frames and unknown attributes.
          if (row.fullHashDetails.some(d=>types.has(d.threatType) &&
            (d.attributes===undefined || (Array.isArray(d.attributes) && !d.attributes.length)))) group.add(row.fullHash);
        }
        const until=clock()+duration;
        for (const [p,matches] of groups) {
          answers.set(p,matches);
          if (cache.size>=4096) cache.delete(cache.keys().next().value);
          cache.set(p,{until,matches});
        }
      } catch (error) {
        if (signal?.aborted) return "CANCELLED";
        if (error?.status===429) {
          const wait=Number.isSafeInteger(error.retryMs) && error.retryMs>0 ? error.retryMs : 60000;
          blockedUntil=Math.max(blockedUntil,clock()+wait);
          return "LIMIT";
        }
        if (error?.name==="TimeoutError" || deadline.aborted) return "TIMEOUT";
        return "UNAVAILABLE";
      } finally {active--;}
    }
    // Do not combine a fresh response with a previously cached prefix that expired mid-request.
    if (clock()>=validThrough) return "UNAVAILABLE";
    return hashes.some(hash=>answers.get(prefix(hash)).has(hash.toString("base64"))) ? "MATCH" : "NO_MATCH";
  };
}
module.exports={createLookup,expressions,googleTransport,digest,prefix};
