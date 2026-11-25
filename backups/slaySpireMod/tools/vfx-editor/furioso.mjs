// 固定舞台使用游戏世界像素。角色缩放由碰撞框决定；枪击和所有角色共同经过最后的镜头变换。
import {drawMookCut} from './mook.mjs';

const home={x:190,y:383},target={x:580,y:392,width:156,height:220};
const scale=.73,stride=108,attackY=home.y+(target.y-home.y)*.75;
const mookScale=Math.max(.86,Math.min(1.55,Math.max(target.width/240,target.height/213)));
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
    c.drawImage(images.attackSheets[sheet],x,y,fw,fh,fx-ax,fy+ay-h,fw,fh);
    c.rotate(-angle*Math.PI/180);
    c.drawImage(images.furiosoPoses,sx,sy,w,h,-ax,ay-h,w,h);
    c.restore();return;
  }
  c.translate(-ax,ay-h);
  const pivot=board.outerPivots[beat.pose],reveal=board.reveals[beat.pose];
  const showTrail=progress!==null&&beat.pose!==board.mookPose;
  if(showTrail)trail(c,images.furiosoEdge,board.edgeRects[beat.pose],pivot,reveal,progress,board.edgePad);
  c.drawImage(images.furiosoPoses,sx,sy,w,h,0,0,w,h);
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

  const index=currentBeat(board,seconds),beat=board.beats[index],previous=board.beats[Math.max(0,index-1)];
  const from=position(board,previous),to=position(board,beat);
  const u=beat.travel?unit((seconds-beat.time)/beat.travel):1;
  const eased=u*u*(3-2*u);
  const at=v=>({x:mix(from.x,to.x,v),y:mix(from.y,to.y,v)});
  if(u<1&&Math.abs(to.x-from.x)>50){
    for(let j=2;j>=1;j--)pose(c,images,board,beat,at(Math.max(0,eased-j*.17)),.22/j,null);
  }
  const next=board.beats[index+1]?.time??board.duration;
  const progress=board.attacks?.[beat.pose]?unit((seconds-beat.time)/(next-beat.time)):swingProgress(board,index,seconds);
  pose(c,images,board,beat,at(eased),1,progress);
  if(beat.pose===board.mookPose)drawMookCut(c,target.x,target.y-target.height/2,mookScale,progress*board.mookEndTime,true);

  const gun=images.workshopShot;
  for(const start of board.shots){
    const age=seconds-start;
    if(age<0||age>=board.shotDuration)continue;
    c.globalAlpha=Math.min(1,age/.022);
    c.drawImage(gun,target.x-gun.width/2,target.y-target.height/2-gun.height/2);
  }
  c.restore();
}

