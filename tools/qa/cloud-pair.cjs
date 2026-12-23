const {spawn,execFileSync}=require('node:child_process');
const fs=require('node:fs'), {randomUUID}=require('node:crypto');
// Host only. A deliberately opt-in run on the project's dedicated test AVD.
// The Firebase CLI account needs Auth fixture and Firestore cleanup permissions.
if(process.argv[2]!=='--isolated-cloud-pair'||!/^emulator-\d+$/.test(process.argv[3]||'')){
  console.error('Expected --isolated-cloud-pair emulator-SERIAL');process.exit(2);
}
const lib=process.env.APPDATA+'/npm/node_modules/firebase-tools/lib/';
const auth=require(lib+'auth'), {Client}=require(lib+'apiv2');
auth.setActiveAccount({},auth.getGlobalDefaultAccount());
const client=service => new Client({urlPrefix:'https://'+service+'.googleapis.com'});
const project='scamshieldvn-mmb', root='projects/'+project;
const accounts=client('identitytoolkit'), db=client('firestore');
const names = root+'/databases/(default)/documents';
const adb=['-s',process.argv[3]];
const run=(...args)=>execFileSync('adb',[...adb,...args],{encoding:'utf8',timeout:45000,windowsHide:true,stdio:['ignore','pipe','pipe']});
function requireSafe(ok,reason){if(!ok)throw new Error(reason)}
let stage='preflight';
const path='build/qa/active-pair.json';
async function lookup(email) {
  const r=await accounts.post('/v1/'+root+'/accounts:lookup',{email:[email]});
  const users=r.body.users||[];
  if(!users.length)return null;
  requireSafe(users.length===1 && users[0].email===email && /^[a-zA-Z0-9_-]{8,128}$/.test(users[0].localId),'identity');
  return users[0];
}
async function context() {
  const billing=await client('cloudbilling').get('/v1/'+root+'/billingInfo');
  const current=(await db.get('/v1/'+root+'/databases/(default)')).body;
  requireSafe(billing.body.billingEnabled===false && current.freeTier===true && current.name===root+'/databases/(default)' && current.locationId==='asia-southeast1','budget');
  const config=JSON.parse(fs.readFileSync('app/google-services.json'));
  requireSafe(config.project_info.project_id===project &&
    config.client.some(c=>c.client_info.android_client_info.package_name==='vn.scamshield') && run('emu','avd','name').split('\n')[0].trim()==='ScamShield_AppCheck_API_36','scope');
  for (const [pkg,apk] of [['vn.scamshield','ScamShieldVN-cloud-debug.apk'],['vn.scamshield.test','tests/cloud-androidTest.apk']]) {
    const installed=run('shell','pm','path',pkg).trim();
    requireSafe(/^package:\/data\/app\/(?:~~[\w=-]+\/)?vn\.scamshield(?:\.test)?-[\w=-]+\/base\.apk$/.test(installed),'installed app');
    const digest=require('node:crypto').createHash('sha256').update(fs.readFileSync('app/build/outputs/final-qa/'+apk)).digest('hex');
    requireSafe(run('shell','sha256sum',installed.slice(8)).split(' ')[0]===digest,'installed build');
  }
  const rules=client('firebaserules');
  const rel=(await rules.get('/v1/'+root+'/releases/cloud.firestore')).body;
  requireSafe(rel.rulesetName.startsWith(root+'/rulesets/') && rel.updateTime==='2026-12-22T07:08:41.616759Z','release');
  requireSafe(fs.readFileSync('firestore.rules','utf8')===(await rules.get('/v1/'+rel.rulesetName)).body.source.files[0].content,'release');
}
async function getDoc(key){
  try{return (await db.get('/v1/'+names+'/'+key)).body}
  catch(e){if(e.status===404 || e.context?.response?.statusCode===404)return null;throw e}
}
async function cleanup(ids) {
  const [a,b]=ids;
  if(!a||!b)return;
  const remove=[];
  const pair=a+'~'+b;
  const link=await getDoc('links/'+pair);
  if(link){
    requireSafe(link.fields.members.arrayValue.values.map(x=>x.stringValue).join('~')===pair,'link scope');
    remove.push(link);
  }
  const stamp=await getDoc('inbox/'+b+'/limits/'+a);
  if(stamp) {
    const id=stamp.fields.event.stringValue;
    requireSafe(/^[a-zA-Z0-9]{20}$/.test(id),'event scope');
    const event=await getDoc('inbox/'+b+'/alerts/'+id);
    requireSafe(event?.fields?.sender.stringValue===a && event.fields.link.stringValue===pair,'event owner');
    remove.push(event,stamp);
  }
  if(remove.length)await db.post('/v1/'+names+':commit',{writes:remove.map(row=>({delete:row.name,currentDocument:{updateTime:row.updateTime}}))});
  for(const row of remove)requireSafe(!await getDoc(row.name.slice(names.length+1)),'cleanup verification');
  console.log('QA own residual documents removed and checked',remove.length);
}
async function main(){
  await context();
  fs.mkdirSync('build/qa',{recursive:true});
  requireSafe(!fs.existsSync(path),'existing pending run');
  const nonce=randomUUID().replaceAll('-','');
  const addresses=['a','b'].map(x=>'ssqa-'+nonce+'-'+x+'@example.test');
  for(const email of addresses)requireSafe(!(await lookup(email)),'unexpected existing account');
  const started=Date.now();
  fs.writeFileSync(path,JSON.stringify({nonce,started}),{flag:'wx'});
  async function owned() {
    const users=await Promise.all(addresses.map(lookup));
    for(const user of users)if(user)requireSafe(Number(user.createdAt)>=started-90000 && Number(user.createdAt)<=Date.now()+90000,'time scope');
    return users;
  }
  let ok=false, provision=null;
  try{
    stage='instrumentation';
    const p=spawn('adb',[...adb,'shell','am','instrument','-w','-e','pairRun',nonce,'-e','class','vn.scamshield.CloudPairTest','vn.scamshield.test/androidx.test.runner.AndroidJUnitRunner'],{windowsHide:true,timeout:265000});
    let buffer='';
    const seen=new Set();
    p.stdout.on('data',chunk=>{
      buffer+=chunk.toString();
      for(const step of buffer.match(/QA_STEP_[A-Z_]+/g)||[]){
        if(!seen.has(step)){console.log(step);seen.add(step)}
      }
      if(buffer.includes('QA_STEP_REGISTERED')&&!provision){
        provision=(async()=>{
          stage='fixture verification';
          const users=await owned();
          requireSafe(users.every(u=>u&&!u.emailVerified),'only new accounts');
          for(const u of users)await accounts.post('/v1/'+root+'/accounts:update',{localId:u.localId,emailVerified:true});
          requireSafe((await owned()).every(u=>u.emailVerified),'verified');
          console.log('Admin fixture preparation OK');
          run('shell','run-as','vn.scamshield','touch','files/verified-'+nonce);
          stage='client workflow';
        })().catch(e=>{console.log('fixture setup failed',e.status||e.name);return false});
      }
    });
    p.stderr.on('data',()=>{});
    const code=await new Promise(resolve=>p.on('close',resolve));
    if(provision)await provision;
    ok=code===0 && buffer.includes('OK (1 test)') && seen.has('QA_STEP_LOGOUT_CLEARED');
    console.log('Cloud Android result',ok,buffer.match(/Cloud QA failed \([A-Za-z_]+\) at (?:\d+|null)/)?.[0]||'');
    if(!ok)console.log('error classes only',buffer.match(/\b[A-Za-z0-9_.]+(?:Exception|Error)\b/g)?.slice(0,5));
  } finally {
    stage='cleanup';
    const users=await owned();
    await cleanup(users.map(u=>u?.localId));
    for(const user of users)if(user)await accounts.post('/v1/'+root+'/accounts:delete',{localId:user.localId});
    requireSafe((await owned()).every(x=>!x),'remaining test users');
    console.log('QA accounts removed and checked',users.filter(Boolean).length);
    fs.renameSync(path,'build/qa/finished-'+nonce+'.json');
  }
  if(!ok){process.exitCode=1;return}
  stage='logout after restart';
  const after=run('shell','am','instrument','-w','-e','verifyPairLogout','true','-e','class','vn.scamshield.CloudLogoutTest','vn.scamshield.test/androidx.test.runner.AndroidJUnitRunner');
  requireSafe(after.includes('OK (1 test)'),'logout');
  console.log('Fresh process signed out OK');
}
main().catch(e=>{console.error('Cloud test stopped at',stage,e.status||e.name);process.exitCode=2});
