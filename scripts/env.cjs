const fs = require('node:fs');
const {randomBytes} = require('node:crypto');
const path = require('node:path');
process.chdir(path.resolve(__dirname, '..'));

function setup() {
  if (fs.existsSync('.env')) return;
  const template = fs.readFileSync('.env.example','utf8');
  const generated = template.replace(/^(\w+)=$/gm, (_,key) =>
    key+'=Qa9'+randomBytes(key==='JWT_SECRET'?30:18).toString('hex'));
  fs.writeFileSync('.env',generated,{flag:'wx',mode:0o600});
}

function load() {
  const env = process.env;
  for (const line of fs.readFileSync('.env','utf8').split(/\r?\n/)) {
    const m = line.match(/^([A-Z_]+)=(.*)$/);
    if (m) env[m[1]] ??= m[2];
  }
  for (const key of ['DB_PASSWORD','ADMIN_PASSWORD','DEMO_PASSWORD','JWT_SECRET']) {
    if (!env[key]) throw Error('Set '+key+' in .env');
  }
  env.BASE_URL ??= 'http://127.0.0.1:'+env.API_PORT;
  if (!/^http:\/\/(127\.0\.0\.1|localhost):[0-9]+$/.test(env.BASE_URL))
    throw Error('Use a local BankQA URL');
  return env;
}
module.exports = {setup,load};
if (require.main === module) { setup(); load(); }
