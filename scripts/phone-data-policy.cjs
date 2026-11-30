const fs=require('node:fs');
const path=require('node:path');
const policyPath=path.join(__dirname,'..','DATA_PRESERVATION_POLICY.json');

/** Local tooling guard; project instructions also govern scripts that use ADB directly. */
function assertPreservingAdb(args,policy=JSON.parse(fs.readFileSync(policyPath,'utf8'))) {
  if(!policy.productionDataProtected)return;
  const pkg=policy.packageName;
  const exact=pkg.replace(/[.*+?^${}()|[\]\\]/g,'\\$&')+'(?![A-Za-z0-9_.])';
  const command=args.map(String).join(' ').replace(/["']/g,'');
  const uninstall=args[0]==='uninstall'&&args.includes(pkg);
  const packageReset=new RegExp('\\b(?:pm\\s+(?:clear|uninstall)|cmd\\s+package\\s+(?:clear|clear-data|uninstall))\\b.*?'+exact).test(command);
  const privateWrite=new RegExp('\\brun-as\\s+'+exact+'\\s+(?:rm|mv|cp|sh|bash|tee|dd|truncate)\\b').test(command);
  const downgrade=args[0]==='install'&&args.includes('-d');
  if(uninstall||packageReset||privateWrite||downgrade)throw Error('BLOCKED: production training data (including pump) is protected. See AGENTS.md and DATA_PRESERVATION_POLICY.json; prior wipe permission is superseded.');
}
module.exports={assertPreservingAdb};
