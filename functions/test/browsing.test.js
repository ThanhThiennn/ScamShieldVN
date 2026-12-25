"use strict";
const {test}=require("node:test");
const assert=require("node:assert/strict");
const {expressions,createLookup,digest,prefix}=require("../safe-browsing");
const user={uid:"testerOne",token:{email_verified:true,email:"tester@example.test"}};
const page="https://a.example.test/offer";
const target=digest("a.example.test/offer");
const match=(hash=target,attributes=[])=>({cacheDuration:"1.5s",fullHashes:[{
  fullHash:hash.toString("base64"),fullHashDetails:[{threatType:"SOCIAL_ENGINEERING",attributes}]
}]});
test("v5 host and path expressions, no userinfo or non-web schemes",()=>{
  assert.deepEqual(expressions("http://a.b.com/1/2.html?param=1").sort(),
    ["a.b.com","b.com"].flatMap(h=>["/1/2.html?param=1","/1/2.html","/","/1/"].map(p=>h+p)).sort());
  assert.equal(expressions("https://a.b.c.d.e.f.com/1/2/3/4/a?x").length,30);
  assert.ok(!expressions("https://a.b.co.uk/").includes("co.uk/"));
  for (const v of ["file:///tmp","https://a:b@example.test","http://a%40b.com/","data:text/plain,x"])
    assert.throws(()=>expressions(v));
});
test("IDN, IPv4, IPv6, recursive decoding and query",()=>{
  assert.ok(expressions("https://..BÜCHER..example./a/b/../%2523//x?y=//#z").includes("xn--bcher-kva.example/a/%23/x?y=//"));
  for (const host of ["127.1","0x7f000001","[::ffff:127.0.0.1]","[64:ff9b::7f00:1]"])
    assert.deepEqual(expressions("https://"+host),["127.0.0.1/"]);
});
test("only prefixes leave the backend, cache hits and misses expire",async()=>{
  let now=1,calls=0;
  const lookup=createLookup(async prefixes=>{
    calls++;
    assert.ok(prefixes.every(p=>Buffer.from(p,"base64").length===4));
    assert.ok(prefixes.includes(prefix(target)));
    return calls===1 ? match() : {cacheDuration:"2s"};
  },{clock:()=>now});
  assert.equal(await lookup(user,page),"MATCH");
  now=1500; assert.equal(await lookup(user,page),"MATCH");
  now=1501; assert.equal(await lookup(user,page),"NO_MATCH");
  now=3500; assert.equal(await lookup(user,page),"NO_MATCH");
  assert.equal(calls,2);
});
test("prefix collision, unknown and frame-only attributes are not a top-level match",async()=>{
  const changed=Buffer.from(target);changed[31]^=1;
  for (const value of [match(changed),match(target,["FRAME_ONLY"]),match(target,["CANARY"]),match(target,["UNKNOWN"])])
    assert.equal(await createLookup(async()=>value)(user,page),"NO_MATCH");
});
test("denied, quota, cancellation, malformed and failed replies never populate cache",async()=>{
  const lookup=createLookup(async()=>{throw Object.assign(Error(),{status:429})});
  assert.equal(await lookup(null,page),"DENIED");
  assert.equal(await lookup(user,page,AbortSignal.abort()),"CANCELLED");
  assert.equal(await lookup(user,page),"LIMIT");
  let calls=0;
  const bad=createLookup(async()=>++calls===1?{}:match());
  assert.equal(await bad(user,page),"UNAVAILABLE");
  assert.equal(await bad(user,page),"MATCH");
  for (let i=0;i<4;i++) await bad(user,page);
  assert.equal(await bad(user,page),"LIMIT");
  assert.equal(await createLookup(null)(user,page),"UNAVAILABLE");
});
test("deadline interrupts transport",async()=>{
  const lookup=createLookup((_,signal)=>new Promise((resolve,reject)=>{
    const timer=setTimeout(()=>resolve(match()),200);
    signal.addEventListener("abort",()=>{clearTimeout(timer);reject(signal.reason)},{once:true});
  }),{timeout:5});
  assert.equal(await lookup(user,page),"TIMEOUT");
});

test("loopback route checks authorization, attestation and consent before lookup", async t=>{
  const {createServer}=require("../local-browsing");
  let calls=0;
  const server=createServer({
    authorize:async (id,app)=>{
      if (id!=="fixture" || app!=="fixture") throw Error("denied");
      return user;
    },
    transport:async()=>{calls++;return match();}
  });
  await new Promise(resolve=>server.listen(0,"127.0.0.1",resolve));
  t.after(()=>server.close());
  const headers={"Content-Type":"application/json","Authorization":"Bearer fixture","X-Firebase-AppCheck":"fixture"};
  const post=(data,extra={})=>fetch("http://127.0.0.1:"+server.address().port+"/v1/check",{
    method:"POST",headers:{...headers,...extra},body:JSON.stringify(data)
  });
  const good={consent:true,url:page};
  assert.equal((await post(good,{Authorization:""})).status,401);
  assert.equal((await post(good,{"X-Firebase-AppCheck":"other"})).status,403);
  assert.equal((await post({...good,consent:false})).status,400);
  assert.equal((await post({...good,uid:"other"})).status,400);
  assert.equal(calls,0);
  assert.equal((await (await post(good)).json()).verdict,"MATCH");
  assert.equal(calls,1);
});

test("published v5 examples are normalized without visiting the target",()=>{
  assert.ok(expressions("http://a.b.c/1/2.html?param=1#ignored").includes("a.b.c/1/2.html?param=1"));
  assert.ok(expressions("http://host.example/%25%32%35").includes("host.example/%25"));
  assert.equal(expressions("http://3279880203/blah")[0],"195.127.0.11/blah");
  assert.ok(expressions("http://a.b.c/1/2/../3//4").includes("a.b.c/1/3/4"));
});

test("invalid provider data cannot become a cached no-match",async()=>{
  for(const reply of [{cacheDuration:"5s",fullHashes:null}, ...[[],[{}],[{threatType:"MALWARE",attributes:42}]]
      .map(fullHashDetails=>({cacheDuration:"5s",fullHashes:[{fullHash:target.toString("base64"),fullHashDetails}]}))]){
    let calls=0;
    const check=createLookup(async()=>++calls===1?reply:match());
    assert.equal(await check(user,page),"UNAVAILABLE");
    assert.equal(await check(user,page),"MATCH");
    assert.equal(calls,2);
  }
});

test("429 cools down the provider across callers and expires without caching an error",async()=>{
  let calls=0,now=100;
  const check=createLookup(async()=>{
    if (++calls===1) throw Object.assign(Error(),{status:429,retryMs:120000});
    return match();
  },{clock:()=>now});
  assert.equal(await check(user,page),"LIMIT");
  now+=61000;
  assert.equal(await check({...user,uid:"testerTwo"},page),"LIMIT");
  assert.equal(calls,1);
  now+=59000;
  assert.equal(await check(user,page),"MATCH");
});

test("a prefix expiring during a second lookup cannot clear a URL",async()=>{
  let now=0;
  const check=createLookup(async()=>{now+=1500;return {cacheDuration:"1s"}},{clock:()=>now});
  assert.equal(await check(user,page),"NO_MATCH");
  assert.equal(await check(user,page+"/other"),"UNAVAILABLE");
});
