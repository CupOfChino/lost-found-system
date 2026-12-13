// 固定舞台使用游戏世界像素。角色缩放由碰撞框决定；枪击和所有角色共同经过最后的镜头变换。
import {drawMookCut} from './mook.mjs';

const home={x:190,y:383},target={x:580,y:392,width:156,height:220};
const scale=.73,stride=108,attackY=home.y+(target.y-home.y)*.75;
const mookScale=Math.max(.86,Math.min(1.55,Math.max(target.width/240,target.height/213)));
const impactSize=1.25*Math.min(505,Math.max(355,target.height*1.70));
const impactSpan=416, impactPad=48;
const impactFrames={RISING:32,FALLING:32,WHEELS:20};
export function previewDuration(board){return board.duration;}
const mix=(a,b,u)=>a+(b-a)*u;
const unit=x=>Math.max(0,Math.min(1,x));
const cameras=new WeakMap();

export function currentBeat(board,seconds){
  let i=0;
  while(i+1<board.beats.length&&seconds>=board.beats[i+1].time)i++;
  return i;
}
export function attackFrame(attack,progress){
  return Math.min(attack.frames.length-1,Math.floor(unit(progress)*attack.frames.length));
}

function position(board,beat){
  if(beat.side===-9)return home;
  const attack=board.attacks?.[beat.pose];
  const x=Number.isFinite(attack?.contactX)
    ?target.x-(attack.contactX-board.poses[beat.pose][4])*scale*(beat.mirror?-1:1)
    :target.x+stride*beat.side;
  return {x:Math.max(50,Math.min(910,x)),y:attackY};
}

function footAt(keys,q){
  if(!keys?.length)return [0,0,0];
  let i=0;
  while(i+1<keys.length&&q>=keys[i+1][0])i++;
  const a=keys[i],b=keys[Math.min(i+1,keys.length-1)];
  const t=a===b?0:unit((q-a[0])/(b[0]-a[0]));
  return [mix(a[1],b[1],t),mix(a[2],b[2],t),mix(a[3]||0,b[3]||0,t)];
}

function swingProgress(board,index,seconds){
  const beat=board.beats[index];
  const same=b=>b.pose===beat.pose&&b.mirror===beat.mirror;
  let first=index,next=index+1;
  while(first>0&&same(board.beats[first-1]))first--;
  while(next<board.beats.length&&same(board.beats[next]))next++;
  const start=board.beats[first].time,end=next<board.beats.length?board.beats[next].time:board.duration;
  return unit((seconds-start)/(end-start));
}

function trail(c,image,rect,pivot,reveal,progress,pad){
  if(!pivot||!reveal||progress<=0)return;
  const [sx,sy,w,h]=rect,[px,py]=pivot,[mode,start,sweep,range]=reveal;
  const u=unit(progress/.28),head=1-(1-u)*(1-u);
  const radians=Math.PI/180;
  const radius=Math.hypot(Math.max(Math.abs(px+pad),Math.abs(w-pad-px)),
    Math.max(Math.abs(py+pad),Math.abs(h-pad-py)))+2;
  const smooth=v=>{const u=unit(v);return u*u*(3-2*u);};
  c.save();
  c.globalAlpha*=smooth(progress/.065);
  // 揭示坐标锚定原格。贴边图的新留白只移动采样起点，不改变弧心、刀尖或脚点的位置。
  if(head<1){
    c.beginPath();
    if(mode===0){
      const dx=Math.cos(start*radians),dy=Math.sin(start*radians);
      const ax=px-radius*dx,ay=py-radius*dy,bx=px+head*range*dx,by=py+head*range*dy;
      c.moveTo(ax-dy*radius,ay+dx*radius);c.lineTo(bx-dy*radius,by+dx*radius);
      c.lineTo(bx+dy*radius,by-dx*radius);c.lineTo(ax+dy*radius,ay-dx*radius);
    }else if(mode===1){
      const a=start*radians,b=(start+head*sweep)*radians;
      c.moveTo(px,py);c.arc(px,py,radius,a,b,sweep<0);
    }else if(mode===2){
      c.arc(px,py,head*range,0,2*Math.PI);
    }
    c.closePath();c.clip('evenodd');
  }
  c.drawImage(image,sx,sy,w,h,-pad,-pad,w,h);c.restore();
}

function pose(c,images,board,beat,point,alpha,progress){
  const [sx,sy,w,h,ax,ay]=board.poses[beat.pose];
  c.save();c.translate(point.x,point.y);c.scale(beat.mirror?-scale:scale,scale);c.globalAlpha=alpha;
  const attack=board.attacks?.[beat.pose];
  if(attack&&progress!==null){
    const [dx,up,angle]=footAt(attack.foot,progress);
    c.translate(dx,-up);
    const frame=attack.frames[attackFrame(attack,progress)];
    const [sheet,x,y,fw,fh,fx,fy]=frame;
    if(!board.impactClips[beat.pose])c.drawImage(images.attackSheets[sheet],x,y,fw,fh,fx-ax,fy+ay-h,fw,fh);
    c.rotate(-angle*Math.PI/180);
    c.drawImage(images.furiosoPoses,sx,sy,w,h,-ax,ay-h,w,h);
    if(board.impactClips[beat.pose]==='WHEELS'&&progress>=.35)c.drawImage(images.weaponInk,sx,sy,w,h,-ax,ay-h,w,h);
    c.restore();return;
  }
  c.translate(-ax,ay-h);
  const pivot=board.outerPivots[beat.pose],reveal=board.reveals[beat.pose];
  const showTrail=progress!==null&&beat.pose>1&&beat.pose!==board.mookPose&&!board.impactClips[beat.pose];
  if(showTrail)trail(c,images.furiosoEdge,board.edgeRects[beat.pose],pivot,reveal,progress,board.edgePad);
  c.drawImage(images.furiosoPoses,sx,sy,w,h,0,0,w,h);
  if(progress!==null&&board.impactClips[beat.pose])c.drawImage(images.weaponInk,sx,sy,w,h,0,0,w,h);
  if(showTrail)trail(c,images.furiosoOuter,board.poses[beat.pose],pivot,reveal,progress,0);
  c.restore();
}

function outerBounds(image,poses){
  const surface=document.createElement('canvas');
  surface.width=image.width;surface.height=image.height;
  const context=surface.getContext('2d',{willReadFrequently:true});
  context.drawImage(image,0,0);
  return poses.map(([sx,sy,w,h])=>{
    const pixels=context.getImageData(sx,sy,w,h).data;
    let left=w,right=-1,top=h,bottom=-1;
    for(let y=0;y<h;y++)for(let x=0;x<w;x++){
      if(pixels[(y*w+x)*4+3]===0)continue;
      left=Math.min(x,left);right=Math.max(x,right);top=Math.min(y,top);bottom=Math.max(y,bottom);
    }
    return right<0?null:[left,top,right+1,bottom+1];
  });
}

// 整段固定同一机位以便逐帧比较。按外锋实际可见像素取景，透明图格的空边不参与缩放。
function fitCamera(images,board){
  const visible=outerBounds(images.furiosoEdge,board.edgeRects);
  const bounds={left:18,right:942,top:18,bottom:522};
  function include(x,y){
    bounds.left=Math.min(bounds.left,x);bounds.right=Math.max(bounds.right,x);
    bounds.top=Math.min(bounds.top,y);bounds.bottom=Math.max(bounds.bottom,y);
  }
  const shot=images.workshopShot,centerY=target.y-target.height/2;
  include(target.x-shot.width/2,centerY-shot.height/2);include(target.x+shot.width/2,centerY+shot.height/2);
  // 连斩从目标两边交替出手，给放大的刃光和地面冲击都留足取景范围。
  include(target.x-impactSize*(251+impactPad)/320,centerY-impactSize*(157+impactPad)/320);
  include(target.x+impactSize*(251+impactPad)/320,Math.max(centerY+impactSize*(163+impactPad)/320,target.y+impactSize*(66+impactPad)/320));
  board.beats.forEach((beat,i)=>{
    const [, ,w,h,ax,ay]=board.poses[beat.pose];
    const from=position(board,board.beats[Math.max(0,i-1)]),to=position(board,beat),sign=beat.mirror?-1:1;
    const attack=board.attacks?.[beat.pose];
    if(attack){
      const duration=(board.beats[i+1]?.time??board.duration)-beat.time;
      const samples=attack.frames.flatMap((_,j)=>[j/attack.frames.length,(j+.999)/attack.frames.length]);
      for(const q of [...samples,...(attack.foot||[]).map(k=>k[0])]){
        const t=beat.travel?unit(q*duration/beat.travel):1,ease=t*t*(3-2*t);
        const [dx,up,angle]=footAt(attack.foot,q),radians=-angle*Math.PI/180;
        const x=mix(from.x,to.x,ease)+sign*scale*dx,y=mix(from.y,to.y,ease)-scale*up;
        for(const tx of [-ax,w-ax])for(const ty of [ay-h,ay]){
          include(x+sign*scale*(tx*Math.cos(radians)-ty*Math.sin(radians)),y+scale*(tx*Math.sin(radians)+ty*Math.cos(radians)));
        }
        const [, , ,fw,fh,fx,fy]=attack.frames[attackFrame(attack,q)];
        include(x+sign*scale*(fx-ax),y+scale*(fy+ay-h));
        include(x+sign*scale*(fx+fw-ax),y+scale*(fy+fh+ay-h));
      }
      return;
    }
    const rects=[[0,0,w,h]],pivot=board.outerPivots[beat.pose],outer=visible[beat.pose];
    if(beat.pose!==board.mookPose&&pivot&&outer)rects.push(outer.map(coordinate=>coordinate-board.edgePad));
    for(const at of [to,from]){
      for(const [left,top,right,bottom] of rects){
        const sign=beat.mirror?-scale:scale;
        include(at.x+sign*(left-ax),at.y+scale*(top+ay-h));
        include(at.x+sign*(right-ax),at.y+scale*(bottom+ay-h));
      }
    }
  });
  const zoom=Math.min(1,924/(bounds.right-bounds.left),504/(bounds.bottom-bounds.top));
  return {zoom,x:480-zoom*(bounds.left+bounds.right)/2,y:270-zoom*(bounds.top+bounds.bottom)/2};
}

export function drawFurioso(c,images,board,seconds){
  let camera=cameras.get(board);
  if(!camera){camera=fitCamera(images,board);cameras.set(board,camera);}
  c.save();c.translate(camera.x,camera.y);c.scale(camera.zoom,camera.zoom);
  c.save();c.translate(target.x,target.y);c.scale(-scale,scale);
  c.drawImage(images.mookTarget,-256,-435);c.restore();

  if(seconds<board.duration)drawActor(c,images,board,seconds);
  else c.drawImage(images.roland,home.x-images.roland.width*scale/2,home.y-(images.roland.height-5)*scale,
    images.roland.width*scale,images.roland.height*scale);
  // 与实战相同的命中起点和收光时限，常规书页图集保持原速。
  for(const beat of board.beats){
    const clip=board.impactClips[beat.pose];
    if(!clip)continue;
    const last=beat===board.beats.at(-1);
    const life=last?.36:clip==='WHEELS'?.27:.164,k=(seconds-beat.strike)/life;
    if(k<0||k>=1)continue;
    const frame=Math.min(impactFrames[clip]-1,Math.floor(k*(clip==='WHEELS'?.49:.78)*40+.00001));
    const ground=clip==='WHEELS',size=impactSize*impactSpan/320;
    c.save();c.translate(target.x,ground?target.y:target.y-target.height/2);
    c.globalAlpha=(ground||last?1:.41)*(1-smooth((k-.42)/.58));
    if(position(board,beat).x>target.x)c.scale(-1,1);
    c.drawImage(images[clip],frame%6*320,Math.floor(frame/6)*320,320,320,
      -(impactPad+(ground?173:251))*size/impactSpan,-(impactPad+(ground?254:157))*size/impactSpan,size,size);
    c.restore();
  }
  c.restore();
}

function scratch(c,x,y,u,v,width,color,alpha){
  if(alpha<=0||width<=0)return;
  const angle=Math.atan2(v-y,u-x),r=width/2,dx=r*Math.sin(angle),dy=r*Math.cos(angle);
  c.save();c.fillStyle=color;c.globalAlpha*=alpha;
  c.beginPath();c.moveTo(x,y);c.lineTo((x+u)/2+dx,(y+v)/2-dy);
  c.lineTo(u,v);c.lineTo((x+u)/2-dx,(y+v)/2+dy);c.fill();c.restore();
}

const smooth=t=>unit(t)**2*(3-2*unit(t));
const out=t=>1-(1-unit(t))**3;
function contact(c,x,y,w,angle,a,seed){
  if(a<=0)return;
  c.save();c.translate(x,y);c.rotate(-angle*Math.PI/180);
  c.globalAlpha*=a;
  const light=c.createRadialGradient(0,0,0,0,0,w);
  light.addColorStop(0,'white');light.addColorStop(.25,'#a8def66e');light.addColorStop(1,'#83d0ff00');
  c.fillStyle=light;c.fillRect(-w,-w,2*w,2*w);
  scratch(c,-w,0,w,0,w*.065,'white',1);scratch(c,0,-w*.48,0,w*.48,w*.052,'white',1);
  for(let i=0;i<13;i++){
    const theta=i*2.4+seed,dist=w*(1.3-a)*(.45+(i%5)*.32);
    const dx=Math.cos(theta),dy=Math.sin(theta);
    scratch(c,dx*dist,dy*dist,dx*(dist+w*.3),dy*(dist+w*.3),scale*(i%3?2:5),i%3?'#d6f6ff':'#080911',1);
  }
  c.restore();
}

function arc(c,x,y,length,angle,bend,width,t){
  const head=.53+.47*out(t*4.2),tail=.79*smooth((t-.18)/.88);
  c.save();c.translate(x,y);c.rotate(-angle*Math.PI/180);
  for(const [size,dy,color] of [[1.55,0,'#080911'],[.68,0,'#6c9bb8'],[.32,0,'#fff'],[.065,-.73,'#c3edff'],[.08,.73,'#c3edff']]){
    c.fillStyle=color;c.beginPath();
    for(const side of [-1,1])for(let k=0;k<=20;k++){
      const q=side<0?k/20:1-k/20,u=2*mix(tail,head,q)-1;
      const m=4*bend*u/length,r=side*width*size*.5*Math.sin(q*Math.PI)*(.58+.8*q)/Math.sqrt(1+m*m);
      c.lineTo(length*u/2+m*r,dy*width-bend*u*u+r);
    }
    c.fill();
  }
  c.restore();
}

function drawActor(c,images,board,seconds){
  const index=currentBeat(board,seconds),beat=board.beats[index],previous=board.beats[Math.max(0,index-1)];
  const from=position(board,previous),to=position(board,beat),age=seconds-beat.time;
  if(age<.085 && Math.abs(to.x-from.x)>65*scale){
    pose(c,images,board,previous,from,.25*(1-out(age/.085)),null);
    for(let j=0;j<5;j++){
      const y=(49+27*j)*scale;
      scratch(c,from.x,from.y-y,to.x,to.y-y+8,scale*(12-2*j),'#080911',.74*(1-smooth(age/.085)));
      scratch(c,from.x,from.y-y+2,to.x,to.y-y+10,scale*1.4,'#c3edff',.8*(1-smooth(age/.085)));
    }
  }
  const next=board.beats[index+1]?.time??board.duration;
  const progress=board.attacks?.[beat.pose]?unit(age/(next-beat.time)):swingProgress(board,index,seconds);
  pose(c,images,board,beat,to,1,progress);
  const x=target.x,y=target.y-target.height/2;
  if(beat.pose===board.mookPose)drawMookCut(c,x,y,mookScale,progress*board.mookEndTime,true);
  for(let j=Math.max(0,index-3);j<=index;j++){
    const hit=board.beats[j],elapsed=seconds-hit.strike;
    if(elapsed<0||hit.pose===board.mookPose)continue;
    if(j<3){
      if(elapsed>=.145)continue;
      const a=1-smooth(elapsed/.137),gun=images.workshopShot;
      const tx=x+scale*(j-1)*26,ty=y-scale*(j===0?19:j===1?-21:1);
      c.save();c.translate(tx,ty);c.rotate((1-j)*21*Math.PI/180);
      const k=(.17+.39*out(elapsed/.052))*scale*(j===2?1.2:1);
      c.scale(k,k);c.globalAlpha=.91*a;c.drawImage(gun,-348,-205);c.restore();
      contact(c,tx,ty,scale*100,(j-1)*25,a,j);continue;
    }
    const last=j===board.beats.length-1,ground=hit.pose===6,thrust=hit.pose===2||hit.pose===3;
    const life=last?.36:ground?.266:thrust?.129:.181,t=elapsed/life;
    if(t>=1)continue;
    const size=scale*(last?1.48:ground?1.2:thrust?.84:1),a=1-smooth((t-.14)/.86);
    const cy=ground?target.y-15*scale:y+(thrust?(hit.pose===2?11:-10)*scale:0);
    c.save();c.globalAlpha=a;
    if(ground){
      for(const sign of [-1,1])scratch(c,x,cy,x+sign*scale*(24+247*out(t*2.8)),cy-4*scale,8*scale,'white',a);
    }else{
      const width=(thrust?18:33)*size*(1-.59*t);
      arc(c,x,cy,(thrust?482:432)*size,hit.angle,hit.curve*scale,width,t);
      if(hit.pose===7)arc(c,x,cy+24*scale,360*scale,hit.angle+19,-hit.curve*scale*.66,width*.84,t);
    }
    contact(c,x,cy,(63+72*out(t*3))*size,hit.angle,1-smooth(t*1.82),j);
    c.restore();
  }
}
