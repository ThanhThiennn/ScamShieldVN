"use strict";

// Not exported from the Functions deployment. Local evaluation only.
const http = require("node:http");
const {createLookup, googleTransport} = require("./safe-browsing");

function createServer({authorize,transport}) {
  const lookup = createLookup(transport);
  let windowEnd=0, requests=0;
  return http.createServer({maxHeaderSize:16384,requestTimeout:8000,headersTimeout:5000},async(req,res)=>{
    const send=(status,verdict)=>{
      if (!res.destroyed) res.writeHead(status,{"Content-Type":"application/json","Cache-Control":"no-store"})
        .end(JSON.stringify({verdict}));
    };
    if (req.method!=="POST" || req.url!=="/v1/check" || req.headers.origin ||
        req.headers.host!=="127.0.0.1:"+req.socket.localPort ||
        req.headers["content-type"]!=="application/json") return send(400,"INVALID");
    if (Date.now()>=windowEnd) { requests=0; windowEnd=Date.now()+60000; }
    if (++requests>90) return send(429,"LIMIT");
    const authorization=req.headers.authorization, attestation=req.headers["x-firebase-appcheck"];
    if (!authorization?.startsWith("Bearer ") || !attestation) return send(401,"DENIED");
    const cancelled=new AbortController();
    res.on("close",()=>cancelled.abort());
    let auth;
    try {
      auth=await authorize(authorization.slice(7),attestation);
    } catch { return send(403,"DENIED"); }
    try {
      const pieces=[];
      let size=0;
      for await (const data of req) {
        size+=data.length;
        if (size>8192) return send(413,"INVALID");
        pieces.push(data);
      }
      const input=JSON.parse(Buffer.concat(pieces).toString("utf8"));
      if (Object.keys(input).sort().join(",")!=="consent,url" || input.consent!==true)
        return send(400,"INVALID");
      const result=await lookup(auth,input.url,cancelled.signal);
      const status={MATCH:200,NO_MATCH:200,INVALID:400,DENIED:403,LIMIT:429,TIMEOUT:504};
      send(status[result]||503,result);
    } catch { send(400,"INVALID"); }
  });
}

if (require.main===module) {
  const {initializeApp}=require("firebase-admin/app");
  const {getAuth}=require("firebase-admin/auth");
  const {getAppCheck}=require("firebase-admin/app-check");
  const {SAFE_BROWSING_KEY:key, SCAMSHIELD_ANDROID_APP_ID:expected}=process.env;
  if (!key || !expected || process.env.FIREBASE_AUTH_EMULATOR_HOST || process.env.FUNCTIONS_EMULATOR ||
      process.env.SCAMAUDIT_NONCOMMERCIAL!=="confirmed") {
    throw Error("Local trusted configuration required");
  }
  const app=initializeApp({projectId:"scamshieldvn-mmb"});
  const server=createServer({
    authorize:async (id,check)=>{
      const proof=await getAppCheck(app).verifyToken(check);
      if (proof.appId!==expected) throw Error("Wrong application");
      const token=await getAuth(app).verifyIdToken(id,true);
      return {uid:token.uid,token};
    },
    transport:googleTransport(key)
  });
  server.listen(8787,"127.0.0.1");
}
module.exports={createServer};
