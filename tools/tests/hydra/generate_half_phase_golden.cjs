// Derive the new oracle from the delivered HTML game without editing that game.
const fs=require('node:fs'),vm=require('node:vm'),zlib=require('node:zlib'),crypto=require('node:crypto');
const input=process.argv[2];if(!input)throw Error('Pass the original HTML engine.js');
let code=fs.readFileSync(input,'utf8');const sourceSha256=crypto.createHash('sha256').update(code).digest('hex');
const replace=(a,b)=>{if(code.split(a).length!==2)throw Error('Oracle source changed: '+a);code=code.replace(a,b)};
replace('const branch=this.node(H,this.roots.map(n=>this.clone(n)))','const half=n=>this.node(n.hp/2,n.children.map(half),n.maxHP/2);const branch=this.node(H/2,this.roots.map(half))');
replace('this.phaseHP+=2*H','this.phaseHP+=H');
replace('graftHP=H','graftHP=H/2');
replace('Number.isSafeInteger(n.hp)','Number.isFinite(n.hp)');
replace('Number.isSafeInteger(n.maxHP)','Number.isFinite(n.maxHP)');
const context={};vm.createContext(context);vm.runInContext(code,context);const {Game}=context.HydraGameEngine;
const shape=n=>n.hp+'['+n.children.map(shape).join(',')+']';let output='',steps=0;
for(let seed=1;seed<=30;seed++){
 let rng=seed;const random=()=>{rng=(Math.imul(rng,1664525)+1013904223)>>>0;return rng/4294967296};
 const game=new Game();output+='reset\n';
 for(let step=0;step<10000;step++){
  const leaves=game.records().filter(r=>!r.node.children.length);if(!leaves.length||game.lost)break;
  const index=Math.floor(random()*leaves.length);game.attack(leaves[index].node.id);
  // The Java implementation preflights and animates overflow; dedicated cases test that.
  if(game.lost)break;
  output+=index+'\t'+game.roots.map(shape).join(',')+'\t'+game.cuts+'\t'+game.phase+'\n';steps++;
 }
}
fs.writeFileSync(__dirname+'/golden-half-phase.tsv.gz',zlib.gzipSync(output));
fs.writeFileSync(__dirname+'/golden-half-phase.json',JSON.stringify({sourceSha256,games:30,steps,changes:['new neck H/2','copied forest H/2','allow fractional phase HP'],overflow:'tested separately before allocation'},null,2)+'\n');
console.log({games:30,steps,sourceSha256});
