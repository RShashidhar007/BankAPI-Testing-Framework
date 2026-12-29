const {spawnSync}=require('node:child_process');
const fs=require('node:fs');
const {setup,load}=require('./env.cjs');
const windows=process.platform==='win32';
const mvn=windows?'mvnw.cmd':'./mvnw';
function run(cmd,...args) {
  const result=spawnSync(cmd,args,{shell:windows && cmd.endsWith('.cmd'),stdio:'inherit'});
  if(result.error || result.status!==0) throw Error(cmd+' '+args.join(' ')+' failed');
}
async function ready(env) {
  for(let i=0;i<90;i++) {
    try {
      const r=await fetch(env.BASE_URL+'/actuator/health',{redirect:'error',signal:AbortSignal.timeout(3000)});
      if(r.ok && (await r.json()).status==='UP') {
        const doc=await fetch(env.BASE_URL+'/v3/api-docs',{redirect:'error',signal:AbortSignal.timeout(20000)});
        if((await doc.json()).paths['/api/v1/transactions/transfer']) {
          console.log('BankAPI ready at '+env.BASE_URL);
          return;
        }
      }
    } catch { /* container may still be starting */ }
    await new Promise(resolve=>setTimeout(resolve,3000));
  }
  throw Error('BankAPI readiness timeout. Inspect docker compose logs backend');
}
async function main(task) {
  if (task==='setup') {
    setup(); load();
    run('docker','compose','config','--quiet');
    run(windows?'npm.cmd':'npm','ci','--ignore-scripts','--no-audit','--no-fund');
    run(mvn,'-v');
    return;
  }
  if(task==='stop') return run('docker','compose','stop');
  if(task==='generate-reports') return run('node','scripts/reports.cjs');
  const env=load();
  if(task==='ready') return ready(env);
  if(task==='start') {
    run(mvn,'-B','-ntp','-pl','banking-backend','-DskipTests','package');
    run('docker','compose','up','--build','-d','backend');
    return ready(env);
  }
  if(task==='run-tests') {
    await ready(env);
    fs.mkdirSync('reports',{recursive:true});
    // Clean all modules before verification. A failed upstream module can prevent
    // Maven from reaching the database module's own clean phase.
    run(mvn,'-B','-ntp','clean');
    for (const file of ['newman.json','newman.html','summary.json']) {
      const previous='reports/'+file;
      if (fs.existsSync(previous)) fs.unlinkSync(previous);
    }
    const failures=[];
    const step=(label,cmd,...args)=>{
      try {run(cmd,...args);}catch(e){console.error(e.message); failures.push(label);}
    };
    step('Backend',mvn,'-B','-ntp','-pl','banking-backend','verify');
    step('Live suites',mvn,'-B','-ntp','-fae','-Plive','-pl','api-automation,database-testing','verify');
    step('Newman','node','scripts/newman.cjs');
    step('Reports','node','scripts/reports.cjs');
    if(failures.length) throw Error('Failed steps: '+failures.join(', '));
    return;
  }
  throw Error('Unknown task');
}
main(process.argv[2]).catch(e=>{ console.error(e.message);process.exitCode=1; });
