const env = require('./env.cjs').load();
const fs = require('node:fs');
const newman = require('newman');
const environment = require('../postman/Docker.postman_environment.json');
const values = {baseUrl:env.BASE_URL,adminPassword:env.ADMIN_PASSWORD};
environment.values.forEach(v=>v.value=values[v.key]);
fs.mkdirSync('reports',{recursive:true});

// Export only allowlisted assertion metadata. Raw Newman summaries contain credentials.
newman.run({
  collection:require('../postman/BankAPI.postman_collection.json'),environment,
  iterationData:require('../postman/bank-data.json'),ignoreRedirects:true,
  timeoutRequest:20000,reporters:[]
},(error,summary)=>{
  if (error) { console.error("Newman startup failed",error.name); process.exitCode=1; return; }
  const run=summary.run;
  const requests=run.executions.map(e=>({
    name:e.item.name,method:e.request.method,path:e.request.url.getPath(),
    status:e.response?.code,ms:e.response?.responseTime,
    checks:(e.assertions||[]).map(a=>({name:a.assertion,passed:!a.error,reason:a.error?.name}))
  }));
  const errors=run.failures.map(f=>({request:f.source?.name,reason:f.error?.name,check:f.error?.test}));
  const tests=requests.flatMap(r=>r.checks);
  const results={durationMs:run.timings.completed-run.timings.started,total:tests.length,
    passed:tests.filter(t=>t.passed).length,failed:tests.filter(t=>!t.passed).length,
    skipped:run.stats.assertions.pending||0,errors,requests};
  const escape=value=>String(value).replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;');
  const rows=requests.map(r=>'<tr><td>'+escape(r.name)+'</td><td>'+escape(r.method+' '+r.path)+'</td><td>'+r.status+'</td><td>'+r.ms+'</td><td>'+
    r.checks.map(c=>escape(c.name)+' '+(c.passed?'PASS':'FAIL '+escape(c.reason))).join('<br>')+'</td></tr>').join('');
  const title=results.passed+'/'+results.total+' checks passed in '+results.durationMs+' ms';
  fs.writeFileSync('reports/newman.json',JSON.stringify(results,null,2));
  fs.writeFileSync('reports/newman.html','<!doctype html><meta charset=utf-8><title>BankAPI Newman</title><style>body{font:16px system-ui;margin:4% 8%;color:#173957}table{width:100%;border-collapse:collapse}th,td{padding:12px;text-align:left;border-bottom:1px solid #c8d5db}th{background:#d8f4f3}tr:nth-child(even){background:#f1f6fa}</style><h1>BankAPI Newman</h1><p>'+title+'</p><table><tr><th>Scenario<th>Request<th>Status<th>ms<th>Assertions</tr>'+rows+'</table><pre>'+escape(JSON.stringify(errors,null,2))+'</pre>');
  console.log(requests.length+' requests, '+title);
  if(errors.length || !tests.length || requests.length!==require('../postman/BankAPI.postman_collection.json').item.flatMap(f=>f.item).length || requests.some(r=>!r.checks.length)) {
    console.error(errors);process.exitCode=1;
  }
});
