const fs=require('node:fs');
process.env.ALLURE_NO_ANALYTICS='1';
const {spawnSync}=require('node:child_process');
process.chdir(require('node:path').resolve(__dirname,'..'));
fs.mkdirSync('reports',{recursive:true});
const summary={suites:[],java:{total:0,passed:0,failed:0,skipped:0,seconds:0}};
const read=file=>fs.readFileSync(file,'utf8');
const results=[];
for(const mod of ['banking-backend','api-automation','database-testing']){
  const target=mod+'/target/';
  const dir=target+'surefire-reports/';
  if(fs.existsSync(dir)){
    for(const name of fs.readdirSync(dir).filter(n=>/^TEST-.*\.xml$/.test(n))){
      const xml=read(dir+name);
      const attrs=Object.fromEntries([...xml.match(/<testsuite\s[^>]*>/)[0].matchAll(/(\w+)="([^"]*)"/g)].map(m=>[m[1],m[2]]));
      const failed=Number(attrs.errors)+Number(attrs.failures);
      const suite={module:mod,name:attrs.name,total:+attrs.tests,passed:attrs.tests-failed-attrs.skipped,
        failed,skipped:+attrs.skipped,seconds:+attrs.time};
      summary.suites.push(suite);
      for(const k in summary.java)summary.java[k]+=suite[k];
    }
  }
  if(fs.existsSync(target+'allure-results'))results.push(target+'allure-results');
}
const jacoco='banking-backend/target/site/jacoco/jacoco.xml';
if(fs.existsSync(jacoco)){
  summary.coverage={};
  for(const [,name,missed,covered] of read(jacoco).split('</package>').pop().matchAll(/<counter type="(LINE|INSTRUCTION|BRANCH)" missed="(\d+)" covered="(\d+)"\/>/g)){
    const total=Number(missed)+Number(covered);
    summary.coverage[name]={covered:+covered,total,percent:Math.round(10000*covered/total)/100};
  }
}
if(fs.existsSync('reports/newman.json')){
  const {requests,errors,...stats}=JSON.parse(read('reports/newman.json'));
  summary.newman={...stats,requests:requests.length,errors:errors.length};
}
summary.java.seconds=Number(summary.java.seconds.toFixed(3));
fs.writeFileSync('reports/summary.json',JSON.stringify(summary,null,2)+'\n');
console.log(JSON.stringify(summary,null,2));
if(results.length){
  const run=spawnSync('java',['-Dlogback.configurationFile=scripts/report-logging.xml','-cp','node_modules/allure-commandline/dist/lib/*','io.qameta.allure.CommandLine',
    'generate',...results,'--clean','-o','reports/allure'],{stdio:'inherit'});
  if(run.status!==0)process.exitCode=1;
}
if(!summary.coverage?.LINE || !summary.newman || results.length!==2 || summary.suites.length<4){
  console.error('Missing results. Run the complete suite to refresh all reports.');
  process.exitCode=1;
}
