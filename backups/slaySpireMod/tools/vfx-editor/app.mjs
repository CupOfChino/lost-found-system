import {assets, cards, cues, parameters, mookStages} from './model.mjs';
import {render} from './draw.mjs';
import {currentBeat,attackFrame,previewDuration} from './furioso.mjs';

const $=id=>document.getElementById(id);
const canvas=document.querySelector('canvas');
const images={};
let key='page', frame=0, playing=true, steps=0, previousTime=0;
let values=null, baseline=null, revision='', busy=false;
let storyboard=null;
const choice={page:'mook',staff:'largo'};
const cue=()=>cues[key];
const beats=()=>key==='furioso'?storyboard.beats:key==='mook'?mookStages:[];
const weaponNames={2:'琅琊 · 第一刺',3:'琅琊 · 追刺',6:'轮盘 · 下砸'};
const dirty=()=>values && Object.keys(parameters).some(k=>values[k]!==baseline[k]);

function message(text,error=false){$('status').textContent=text;$('status').classList.toggle('error',error);}
function syncSave(){ $('save').disabled=busy||!dirty();$('reload').disabled=busy; }
// 首次选择就绪演出时再读压缩帧。滑动时间轴时只解码当前目标，释放上一张位图。
let inkFrames,inkPending=false,inkIndex=-1;
async function readyFrame(index){
  if(inkPending)return;
  inkPending=true;
  try{
    if(!inkFrames){
      const res=await fetch('/api/ready-mask');
      if(!res.ok)throw new Error('找不到准备墨焰。');
      const bytes=await res.arrayBuffer(),view=new DataView(bytes),frames=[];
      let p=0;
      while(p<bytes.byteLength){
        const n=view.getUint32(p,true);p+=4;
        if(!n || n>bytes.byteLength-p)throw new Error('准备墨焰帧长度错误。');
        frames.push(new Uint8Array(bytes,p,n));p+=n;
      }
      if(frames.length!==cues.aura.frames)throw new Error('准备墨焰帧数不符。');
      inkFrames=frames;
    }
    const bitmap=await createImageBitmap(new Blob([inkFrames[index]],{type:'image/png'}));
    images.ink?.close();
    images.ink=bitmap;inkIndex=index;
  }catch(e){
    if(key==='aura'){setPlaying(false);message(e.message,true);}
    return;
  }finally{inkPending=false;}
  if(key==='aura')draw();
}
function draw(){
  if(!values)return;
  $('capture').disabled=key==='aura'&&frame!==inkIndex;
  if($('capture').disabled){readyFrame(frame);return;}
  render(canvas,images,key,choice[key],frame,cue().fps,values,$('background').value,storyboard,
    {unused:$('record').value==='unused',ready:$('resource').value==='ready'});
  $('timeline').value=frame;
  $('position').textContent=frame+' / '+(cue().frames-1);
  $('time').textContent=(frame/cue().fps).toFixed(2)+' 秒';
  if(key==='furioso'){
    const seconds=frame/cue().fps,index=currentBeat(storyboard,seconds);
    $('beat').selectedIndex=index;
    $('time').textContent+=' / '+previewDuration(storyboard).toFixed(2)+' 秒 · '+(seconds>=storyboard.duration?'收刀余光':'分镜 '+(index+1)+' / '+storyboard.beats.length);
    const beat=storyboard.beats[index],attack=storyboard.attacks?.[beat.pose];
    if(attack){
      const end=storyboard.beats[index+1]?.time??storyboard.duration;
      const idx=attackFrame(attack,(seconds-beat.time)/(end-beat.time));
      $('time').textContent+=' · 素材帧 '+(idx+1)+' / '+attack.frames.length;
    }
    storyboard.shots.forEach((start,i)=>{
      if(seconds>=start&&seconds<start+storyboard.shotDuration)$('time').textContent+=' · 第 '+(i+1)+' 枪';
    });
  }else if(key==='mook'){
    const index=mookStages.findLastIndex(beat=>frame/cue().fps>=beat.time);
    $('beat').selectedIndex=index;
    $('time').textContent+=' · '+mookStages[index].name;
  }
}
function setPlaying(run){
  playing=run;steps=0;previousTime=0;
  $('play').textContent=playing?'暂停':'播放';
}
function setFrame(next){
  frame=Math.max(0,Math.min(cue().frames-1,next));
  setPlaying(false);draw();
}
function tick(now){
  if(previousTime && playing && !document.hidden){
    steps+=(now-previousTime)/1000*cue().fps*Number($('speed').value);
    if(steps>=1 && !(key==='aura' && inkPending)){const advance=Math.floor(steps);steps-=advance;frame=(frame+advance)%cue().frames;draw();}
  }
  previousTime=now;requestAnimationFrame(tick);
}
function setValue(name,val){
  values[name]=val;
  syncSave();
  message(dirty()?'有尚未保存的参数。':'参数与游戏配置一致。');
  draw();
}
function controls(){
  $('controls').replaceChildren();
  for(const key of cue().params){
    const [name,min,max,step]=parameters[key];
    const box=document.createElement('div'),line=document.createElement('div'),label=document.createElement('label');
    box.className='parameter';const slider=document.createElement('input'),num=document.createElement('input');
    slider.type='range';num.type='number';
    for(const el of [slider,num]){el.min=min;el.max=max;el.step=step;el.value=values[key];}
    slider.id='p-'+key;num.id='n-'+key;label.htmlFor=slider.id;label.textContent=name;num.setAttribute('aria-label',name+'数值');
    slider.oninput=()=>{num.value=slider.value;setValue(key,Number(slider.value));};
    num.oninput=()=>{const v=num.valueAsNumber;if(Number.isFinite(v)&&num.validity.valid){slider.value=num.value;setValue(key,v);}};
    num.onblur=()=>{num.value=values[key];};
    line.append(label,num);box.append(line,slider);$('controls').append(box);
  }
}
function selectCue(id){
  if(!values)return;
  key=id;frame=0;steps=0;previousTime=0;
  for(const btn of $('cue-list').children)btn.setAttribute('aria-current',String(btn.dataset.key===key));
  $('actor').textContent=cue().actor;
  $('title').textContent=cue().name;$('timeline').max=cue().frames-1;
  $('fps').textContent=cue().fps+' 帧/秒';
  $('preview-note').textContent={
    death:'游戏原图集 · 第 0–71 帧 · 约 1.67 秒横斩命中。',
    furioso:'人物直接切位，刀光按分镜的命中点展开。编辑器以阿尔加利亚为靶，墨屑和高光以游戏内录像为准。',
    mook:'第 17 帧（0.34 秒）命中。用阿尔加利亚立绘作受击目标，连同身后的场景一起切片。游戏中按实际敌人的位置和大小取景。',
    aura:'Furioso 在手时显示。里恩的准备墨焰共 109 帧，背烟与脚前墨焰同步循环。'
  }[key]||'使用模组原素材的画布预览。粒子与混合效果以游戏内渲染为准。';
  const list=beats();
  $('control-title').textContent=list.length?'分镜':'参数';
  $('beat-label').hidden=!list.length;
  $('beat').replaceChildren();
  list.forEach((beat,i)=>{
    const weapon=key==='furioso'&&(beat.pose===storyboard.mookPose?'墨工坊 · 次元斩':storyboard.attacks?.[beat.pose]&&weaponNames[beat.pose]);
    $('beat').add(new Option(beat.time.toFixed(2)+' 秒 · '+(beat.name||weapon||'姿势 '+(beat.pose+1)),i));
  });
  $('reset').hidden=!cue().params.length;
  $('record-label').hidden=key!=='page';$('resource-label').hidden=key!=='page';
  $('card-label').hidden=!(key in choice);$('card').replaceChildren();
  if(key in choice){
    for(const art of (key==='page'?['durandal','mook']:['largo','note']))$('card').add(new Option(cards[art][0],art));
    $('card').value=choice[key];
  }
  controls();draw();
}

async function config(options){
  const res=await fetch('/api/config',options);const data=await res.json();
  if(!res.ok)throw new Error(data.error||'读取游戏配置失败');return data;
}
function accept(data){
  revision=data.revision;baseline={...data.values};values={...data.values};controls();syncSave();draw();
}
$('play').onclick=()=>setPlaying(!playing);
$('prev').onclick=()=>setFrame(frame-1);$('next').onclick=()=>setFrame(frame+1);
$('timeline').oninput=e=>setFrame(Number(e.target.value));
$('card').onchange=e=>{choice[key]=e.target.value;draw();};
$('background').onchange=draw;
$('record').onchange=draw;$('resource').onchange=draw;
$('beat').onchange=e=>setFrame(Math.ceil(beats()[e.target.selectedIndex].time*cue().fps));
$('reset').onclick=()=>{for(const name of cue().params)values[name]=parameters[name][4];controls();syncSave();draw();message(dirty()?'已还原本项默认值，保存后写入游戏参数。':'参数与游戏配置一致。');};
$('save').onclick=async()=>{
  busy=true;syncSave();
  const snapshot={...values};
  try{
    const result=await config({method:'PUT',headers:{'Content-Type':'application/json'},body:JSON.stringify({revision,values:snapshot})});
    revision=result.revision;baseline={...result.values};
    message(dirty()?'已保存提交时的参数，仍有新改动。':'已写入游戏源码配置。重新打包并加载模组后生效。');
  }catch(e){message(e.message,true);}finally{busy=false;syncSave();}
};
$('reload').onclick=async()=>{
  if(dirty() && !window.confirm('丢弃未保存的参数并从游戏配置重新读取？'))return;
  busy=true;syncSave();
  try{accept(await config());message('已重新读取游戏参数。');}catch(e){message(e.message,true);}finally{busy=false;syncSave();}
};
$('capture').onclick=()=>{
  const filename=cue().name+'-帧'+frame+'.png';
  canvas.toBlob(blob=>{
  if(!blob)return;
  const url=URL.createObjectURL(blob),a=document.createElement('a');a.href=url;a.download=filename;a.click();
  setTimeout(()=>URL.revokeObjectURL(url),30000);
  });
};
document.addEventListener('keydown',e=>{
  if(!values||e.ctrlKey||e.metaKey||e.altKey||/^(INPUT|SELECT|TEXTAREA|BUTTON)$/.test(e.target.tagName))return;
  if(e.code==='Space'){e.preventDefault();setPlaying(!playing);}
  if(e.key==='ArrowLeft'){e.preventDefault();setFrame(frame-1);}
  if(e.key==='ArrowRight'){e.preventDefault();setFrame(frame+1);}
});
document.addEventListener('visibilitychange',()=>{previousTime=0;});
window.addEventListener('beforeunload',e=>{if(dirty()){e.preventDefault();e.returnValue='';}});
async function start(){
  const stage=document.querySelector('main'),commands=document.querySelector('.commands');
  stage.inert=commands.inert=true;
  for(const [name,v] of Object.entries(cues)){
    const btn=document.createElement('button'),im=new Image(),label=document.createElement('span'),actor=document.createElement('small');
    btn.type='button';btn.className='cue';btn.dataset.key=name;im.src='/asset/'+v.image;im.alt='';
    label.textContent=v.name;actor.textContent=v.actor;label.append(actor);btn.append(im,label);btn.onclick=()=>selectCue(name);$('cue-list').append(btn);
  }
  const [data,board]=await Promise.all([config(),fetch('/api/furioso').then(async res=>{
    if(!res.ok)throw new Error('Furioso 分镜无法读取');
    return res.json();
  }),Promise.all(Object.keys(assets).map(async name=>{
    const image=new Image();image.src='/asset/'+name;
    try{await image.decode();}catch{throw new Error('素材无法读取：'+assets[name]);}
    images[name]=image;
  }))]);
  images.attackSheets=await Promise.all((board.attackSheets||[]).map(async(file,i)=>{
    const sheet=new Image();sheet.src='/asset/furioso-attack/'+i;
    try{await sheet.decode();}catch{throw new Error('动作图集无法读取：'+file);}
    return sheet;
  }));
  storyboard=board;cues.furioso.frames=Math.ceil(previewDuration(board)*cues.furioso.fps);
  revision=data.revision;values={...data.values};baseline={...values};
  const query=new URLSearchParams(location.search);
  selectCue(Object.hasOwn(cues,query.get('cue'))?query.get('cue'):'page');
  if(query.has('frame')&&Number.isInteger(Number(query.get('frame'))))setFrame(Number(query.get('frame')));
  syncSave();stage.inert=commands.inert=false;message('已读取游戏参数。');requestAnimationFrame(tick);
}
start().catch(e=>message(e.message,true));
