const fs=require('fs'),vm=require('vm'),assert=require('assert');
const noop=()=>{}; const gradient={addColorStop:noop};const strokes=[];let current=[];
const ctx=new Proxy({measureText:t=>({width:t.length*6}),createLinearGradient:()=>gradient,createRadialGradient:()=>gradient,beginPath:()=>{current=[]},moveTo:(x,y)=>current.push([x,y]),lineTo:(x,y)=>current.push([x,y]),stroke:()=>strokes.push(current)}, {get:(t,k)=>k in t?t[k]:noop});
const storage=new Map();const canvas={getContext:()=>ctx,getBoundingClientRect:()=>({width:390,height:720}),addEventListener:noop};
let timers=[];const box={console,Math,JSON,Date,Map,Set,Image:class{},Path2D:class{},ResizeObserver:class{observe(){}},window:{devicePixelRatio:1,addEventListener:noop,matchMedia:()=>({matches:false})},document:{getElementById:()=>canvas,addEventListener:noop},localStorage:{getItem:k=>storage.get(k)||null,setItem:(k,v)=>storage.set(k,v)},performance:{now:()=>0},requestAnimationFrame:noop,setInterval:noop,setTimeout:f=>timers.push(f)};
vm.createContext(box);vm.runInContext(fs.readFileSync(require('path').join(__dirname,'../assets/game/index.html'),'utf8').split('<script>')[1].split('</script>')[0],box);
const run=s=>vm.runInContext(s,box);
run("state.screen='game';state.currentCan={hp:100,opened:false};state.treeLevels={at1:1,ao1:1};setAutomation(false);autoTapTimer=10;autoOpenTimer=10;updateAutomation(5)");
assert.equal(run('state.currentCan.hp'),100);assert.equal(run('autoTapTimer+autoOpenTimer'),0);assert.equal(JSON.parse(storage.get('sardoinky_clone_v6')).automationEnabled,false);
run('state.automationEnabled=true;state.currentCan={opened:true};updateAutomation(.1);setAutomation(false);state.currentCan=null');timers.forEach(f=>f());assert.equal(run('state.currentCan'),null);
run('state.treeScrollY=-40;state.treeScrollX=0;drawTree()');const before=strokes.filter(p=>p.length===2).map(p=>p.map(x=>[...x]));strokes.length=0;run('state.treeScrollX=-100;drawTree()');const after=strokes.filter(p=>p.length===2);
assert.equal(before.length,after.length);assert(before.length>5);before.forEach((p,i)=>p.forEach((v,j)=>{assert.equal(after[i][j][0],v[0]-100);assert.equal(after[i][j][1],v[1])}));
run("state.currentCan={hp:100,opened:false};state.treeLevels={at1:1};setAutomation(true);updateAutomation(.9)");assert(run('state.currentCan.hp')<100);
run('setAutomation(false);load()');assert.equal(run('state.automationEnabled'),false);
console.log('PASS: auto-off freezes taps/opening; cancels deferred purchase; saves preference; enabling resumes; all tree endpoints follow horizontal scroll');

// Fish collection must always be initiated by the player.
run("state.screen='game';state.currentCan=null;state.reserve=null;state.money=1000000;state.collection={};state.discovered={};state.catchPile=[];state.treeLevels={};state.selectedTier=0;state.batchSize=1;buyCan(1);openCan(state.currentCan)");
// Random empty cans are valid; retry until there is an actual catch.
for(let i=0;i<30 && !run('state.currentCan.loot.fishId');i++)run('sellLoot();buyCan(1);openCan(state.currentCan)');
assert(run('waitingForCatch(state.currentCan)'));assert(run('state.currentCan.loot.firstDiscovery'));assert(run('specialCatch(state.currentCan)'));
assert.equal(run('state.catchPile.length'),0);
run('state.treeLevels={ao1:1};setAutomation(true);updateAutomation(5);updateEffects(1);drawDiscovery()');
assert(run('waitingForCatch(state.currentCan)'));assert.equal(run('state.catchPile.length'),0);
run('sellLoot(false)');assert(run('waitingForCatch(state.currentCan)'));assert.equal(run('state.catchPile.length'),0);
const fish=run('state.currentCan.loot.fishId');
run('sellLoot()');assert.equal(run('state.catchPile.length'),1);assert.equal(run('waitingForCatch(state.currentCan)'),false);assert.equal(run('specialCatch(state.currentCan)'),false);assert(run('state.currentCan !== null'));assert(run('catchDrops.has(state.currentCan.floorMark)'));
run('depositCatch(state.currentCan)');assert.equal(run('state.catchPile.length'),1);
run('sellLoot()');assert.equal(run('state.currentCan'),null);
// A previously discovered common fish does not get the new-species presentation.
run("state.currentCan={opened:true,loot:{fishId:'sardine_common',rarity:'common',firstDiscovery:false,golden:false}}");assert.equal(run('specialCatch(state.currentCan)'),false);
run("state.currentCan.loot.golden=true");assert(run('specialCatch(state.currentCan)'));
console.log('PASS: new catch presentation; auto waits for tap; first tap drops once; second sells; golden repeats get special presentation');
