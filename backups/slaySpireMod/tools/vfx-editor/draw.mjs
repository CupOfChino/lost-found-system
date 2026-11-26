import {cards} from './model.mjs';
import {drawFurioso} from './furioso.mjs';
import {drawMook} from './mook.mjs';

const tau=Math.PI*2;
const frac=n=>n-Math.floor(n);
const clamp=n=>Math.max(0,Math.min(1,n));
const blurPuff=document.createElement('canvas');
blurPuff.width=blurPuff.height=96;
const puff=blurPuff.getContext('2d');
for(let i=0;i<9;i++){
  const x=48+Math.cos(i*2.3)*(i%3)*7, y=48+Math.sin(i*2.3)*(i%3)*7;
  const shade=puff.createRadialGradient(x,y,0,x,y,27);
  shade.addColorStop(0,'rgba(7,6,13,.70)');shade.addColorStop(.5,'rgba(12,9,18,.33)');shade.addColorStop(1,'rgba(8,6,14,0)');
  puff.fillStyle=shade;puff.fillRect(0,0,96,96);
}
function cloud(c,x,y,w,h,angle,alpha){
  c.save();c.translate(x,y);c.rotate(angle);c.globalAlpha=clamp(alpha);c.drawImage(blurPuff,-w/2,-h/2,w,h);c.restore();
}
function edge(theta,rx,ry){
  const x=Math.cos(theta),y=Math.sin(theta),r=(Math.abs(x)**5+Math.abs(y)**5)**(-.2);
  return [x*rx*r,y*ry*r];
}
function segment(c,x1,y1,x2,y2,width,color){
  c.beginPath();c.moveTo(x1,y1);c.lineTo(x2,y2);c.strokeStyle=color;c.lineWidth=width;c.stroke();
}
// 游戏用四边形顶点颜色在纵向渐变。画布一次合成同一条带的所有像素，避免逐段抗锯齿留下接缝。
const stripCanvas=document.createElement('canvas');
stripCanvas.width=320;stripCanvas.height=320;
const stripContext=stripCanvas.getContext('2d');
const stripImage=stripContext.createImageData(stripCanvas.width,stripCanvas.height);
const stripCenterX=160,stripCenterY=205;

function paintSection(column,center,width,bottom,top,low,high){
  const y0=center-top*width+stripCenterY,y1=center-bottom*width+stripCenterY;
  if(y1<=y0)return;
  const start=Math.max(0,Math.floor(y0)),end=Math.min(stripCanvas.height,Math.ceil(y1));
  const pixels=stripImage.data;
  for(let y=start;y<end;y++){
    const f=clamp((y+.5-y0)/(y1-y0)),coverage=Math.min(y1,y+1)-Math.max(y0,y);
    const alpha=(high[3]+f*(low[3]-high[3]))*coverage;
    if(alpha<=0)continue;
    const dest=(y*stripCanvas.width+column)*4;
    const kept=pixels[dest+3]/255*(1-alpha),out=alpha+kept;
    for(let k=0;k<3;k++)pixels[dest+k]=((high[k]+f*(low[k]-high[k]))*alpha+pixels[dest+k]*kept)/out;
    pixels[dest+3]=out*255;
  }
}

function paintStrip(points,left,right,section){
  let j=1;
  const start=Math.max(-stripCenterX,Math.ceil(left),Math.ceil(points[0].x));
  const end=Math.min(stripCenterX,right,points[points.length-1].x);
  for(let x=start;x<end;x++){
    while(j+1<points.length&&points[j].x<x+.5)j++;
    const a=points[j-1],b=points[j],f=clamp((x+.5-a.x)/(b.x-a.x));
    section(x+stripCenterX,a.y+f*(b.y-a.y),a.w+f*(b.w-a.w),a.v+f*(b.v-a.v));
  }
}
function drawStrip(c){
  stripContext.putImageData(stripImage,0,0);
  c.drawImage(stripCanvas,-stripCenterX,-stripCenterY);
}
function pageSmoke(c,t,p,front){
  const strength=p.pageSmokeIntensity,cover=p.cardFaceCoverage;
  if(!strength)return;
  if(!front){
    for(let i=0;i<24;i++){
      const u=frac(t*.41+i*.618),angle=i*tau/24+.05*Math.sin(t+i);
      const [x,y]=edge(angle,155+12*u*p.pageSmokeReach,201);
      cloud(c,x,-y-25*u,57+30*u,54+39*u,-(34*Math.sin(i+t)+i*27)*Math.PI/180,
        strength*(.27+.52*Math.sin(Math.PI*u)));
    }
    return;
  }
  if(!cover)return;
  const alpha=clamp(strength),weight=.38+.62*strength;
  for(let i=0;i<7;i++){
    const u=frac(t*.46+i*.367),side=i%2===0?-1:1,fade=Math.sin(Math.PI*u);
    cloud(c,side*(145-cover*(26+21*Math.sin(5*u+i))*fade),94-235*u,(46+42*fade)*cover,69+48*u,
      -(i*37+side*45*u)*Math.PI/180,alpha*fade*.89);
  }
  const sweep=frac(t*.38);
  for(let n=0;n<13;n++){
    const u=frac(sweep+n*.016);
    cloud(c,-155+310*u,-18-61*u-20*Math.sin(u*7+t)-5*Math.sin(n*3.7+t),
      (39+3*n)*cover,16+n*1.25,-(22+10*Math.sin(n+t))*Math.PI/180,alpha*Math.sin(Math.PI*sweep)*(.68-n*.027));
  }
  for(let i=0;i<5;i++){
    const phase=frac(t*.36+i*.213),side=i%2===0?-1:1;
    let prev;
    for(let j=0;j<=23;j++){
      const v=j/23,u=phase*.62+v*.38,taper=Math.sin(Math.PI*v);
      const point=[side*(151-cover*(15+72*Math.sin(Math.PI*u))*Math.sin(3.7*u+i*.83)),120-262*u-14*Math.sin(u*11+i)];
      if(prev) segment(c,...prev,...point,Math.max(.05,2*(6.5+i%3)*taper),'rgba(7,6,12,'+alpha*.92*taper*Math.sin(Math.PI*phase)+')');
      prev=point;
    }
  }
  for(let i=0;i<3;i++){
    const phase=frac(t*.43+i*.32);
    const opacity=alpha*Math.min(1,phase*6)*Math.min(1,(1-phase)*5)*Math.min(1,cover*1.8);
    const points=[];
    for(let j=0;j<=30;j++){
      const v=j/30,x=-171+374*phase-126*(1-v),u=(x+160)/320,shape=Math.sin(Math.PI*v);
      const y=-(50+(u-.5)*64+26*Math.sin(u*5.3-t*2.2+i*.74)+(i-1)*25+12*Math.sin(v*6+t+i));
      const w=(6+16*shape+4*Math.sin(13*v+i))*shape*weight*Math.min(1.35,cover);
      points.push({x,y,w,v});
    }
    const clear=[7,6,12,0],core=[7,6,12,opacity*.97],sheen=[184,194,214,opacity*.83],silver=[230,237,250,opacity*.88];
    stripImage.data.fill(0);
    paintStrip(points,-146,146,(x,y,w,v)=>{
      const grey=[128,135,153,opacity*Math.sin(Math.PI*v)*(.5+.5*Math.sin(9*v-5*t+i))*.75];
      paintSection(x,y,w,-1.3,-1,clear,sheen);
      paintSection(x,y,w,-1,1,core,core);
      paintSection(x,y,w,1,1.08,silver,sheen);
      paintSection(x,y,w,-.91,-.22,sheen,clear);
      paintSection(x,y,w,-.08,.38,clear,grey);
      paintSection(x,y,w,.38,.53,grey,clear);
      if(v>.62)paintSection(x,y,w,-.23,-.16,silver,silver);
    });
    drawStrip(c);
    for(let j=0;j<8;j++){
      const u=frac(phase-j*.031),x=-152+307*u,arc=Math.sin(Math.PI*u);
      const y=-(48+68*(u-.5)+26*Math.sin(u*5.3-t*2.2+i*.74)+(i-1)*25+(j%2===0?1:-1)*(12+j*3)*arc);
      segment(c,x-(7+j%4*3)*arc,y+3,x,y,Math.max(.02,(1+j%3)*arc),'rgba(7,6,12,'+opacity*.9+')');
    }
  }
}
function musicalNote(c,x,y,opacity,size,doubleFlag){
  if(opacity<=0||size<=0)return;
  c.save();c.translate(x,y);c.scale(size,size);c.globalAlpha=clamp(opacity);
  for(const [width,color] of [[8.2,'#020938'],[4.7,'#d4f7ff']]){
    segment(c,6,0,7,-30,width,color);segment(c,7,-30,17,-23,width,color);segment(c,17,-23,15,-14,width*.8,color);
    if(doubleFlag)segment(c,7,-21,17,-13,width*.8,color);
  }
  for(const [dx,dy,rx,ry,color] of [[0,0,11,7.6,'#020938'],[0,-1,8.8,5.5,'#0fa3ff'],[1,-2,6,3.1,'#d4f7ff']]){
    c.fillStyle=color;c.beginPath();c.ellipse(dx,dy,rx,ry,-.28,0,tau);c.fill();
  }
  c.restore();
}
function spark(c,x,y,r,alpha){
  if(r<=0)return;
  c.save();c.translate(x,y);c.globalAlpha=clamp(alpha);c.fillStyle='#dcfbff';
  c.shadowColor='#4ed9ff';c.shadowBlur=6;
  c.beginPath();c.moveTo(0,-r);c.lineTo(r*.23,-r*.21);c.lineTo(r*.94,0);c.lineTo(r*.20,r*.20);
  c.lineTo(0,r);c.lineTo(-r*.22,r*.20);c.lineTo(-r*.94,0);c.lineTo(-r*.21,-r*.21);c.closePath();c.fill();c.restore();
}
function staff(c,t,p,front){
  const speed=t*p.staffSpeed,strength=clamp(p.staffIntensity),cover=p.cardFaceCoverage;
  if(!strength||(front&&!cover))return;
  if(front){
    const width=(.52+.48*p.staffIntensity)*Math.min(1.35,cover),opacity=strength*Math.min(1,cover*1.6);
    const staffY=u=>-(22+62*u+Math.min(1.4,cover)*(29*Math.sin(u*tau-speed*2.1)+13*Math.sin(2*tau*u+speed)));
    const clear=[41,163,255,0],blue=[41,163,255,opacity*.91],ice=[143,224,255,opacity*.91];
    stripImage.data.fill(0);
    for(let lane=-1;lane<=1;lane++){
      const points=[];
      for(let j=0;j<=36;j++){
        const u=j/36,peak=(.5+.5*Math.sin(tau*(u-speed*.46)))**2;
        points.push({x:(2*u-1)*154,y:staffY(u)-lane*9,w:(4+peak)*width,v:peak});
      }
      paintStrip(points,-154,154,(x,y,w,peak)=>{
        const glow=[41,163,255,opacity*(.36+.32*peak)],core=[102+133*peak,222+30*peak,255,opacity];
        paintSection(x,y,w,-3.3,-.86,clear,glow);
        paintSection(x,y,w,.86,3.3,glow,clear);
        paintSection(x,y,w,-.86,.86,blue,ice);
        paintSection(x,y,w,-.40,.36,core,core);
      });
    }
    drawStrip(c);
    for(let i=0;i<4;i++){
      const u=frac(speed*.25+i*.25),fade=Math.min(1,Math.min(u,1-u)*17);
      const size=(.90+.19*Math.sin(tau*u))*Math.min(1.24,width);
      const x=(2*u-1)*151,y=staffY(u)-6*Math.sin(u*8+i),radius=(35+17*Math.sin(tau*u-speed))*size;
      const glow=c.createRadialGradient(x,y,0,x,y,radius);
      glow.addColorStop(0,'rgba(20,174,255,'+.86*fade*opacity+')');
      glow.addColorStop(.42,'rgba(20,174,255,'+.40*fade*opacity+')');
      glow.addColorStop(1,'rgba(20,174,255,0)');
      c.fillStyle=glow;c.fillRect(x-radius,y-radius,radius*2,radius*2);
      musicalNote(c,x,y,opacity*fade,size,i%2===0);
    }
    for(let i=0;i<6;i++){
      const u=frac(speed*.37+i*.167),y=staffY(u)-(i%2===0?1:-1)*(17+5*(i%3));
      const flash=Math.sin(Math.PI*u)*(.5+.5*Math.sin(3*speed+i));
      spark(c,(2*u-1)*150,y,(6+i%3*4)*flash*width,opacity*flash);
    }
    return;
  }
  const width=.75+p.staffIntensity*.7;
  for(let lane=-1;lane<=1;lane++){
    let prev;
    for(let j=0;j<=88;j++){
      const a=j*tau/88,shift=3*Math.sin(a*3-speed*1.8)+lane*6.2,[x,y]=edge(a,167+shift,222+shift);
      const point=[x,-y];
      if(prev)segment(c,...prev,...point,3.2*width,'rgba(41,163,255,'+strength*(.48+.42*Math.sin(2*a-speed*2.1))+')');
      prev=point;
    }
  }
  for(let i=0;i<9;i++){
    const a=i*tau/9+speed*.3,drift=4*Math.sin(speed+i),[x,y]=edge(a,170+drift,221+drift);
    musicalNote(c,x,-y,strength,.83,i%3===0);
  }
}

function card(c,images,key,art,t,p,page){
  const smoke=art==='mook'&&page.ready;
  const blue=key==='staff';c.save();c.translate(480,250);c.scale(.88,.88);
  if(blue)staff(c,t,p,false);else if(smoke)pageSmoke(c,t,p,false);
  c.drawImage(images[blue?'blueFrame':'frame'],-256,-256,512,512);
  c.drawImage(images[art],-124,-125,248,189);
  c.fillStyle=blue?'#172937':'#212226';c.fillRect(-135,-173,270,39);
  c.fillStyle='#f9f4e5';c.font='bold 22px "Microsoft YaHei",sans-serif';c.textAlign='center';c.fillText(cards[art][0],0,-146);
  c.drawImage(images[blue?'blueOrb':'orb'],-256,-256,512,512);
  c.fillStyle='#fff';c.strokeStyle='#16191f';c.lineWidth=4;c.font='bold 26px Georgia';c.strokeText(cards[art][1],-131,-185);c.fillText(cards[art][1],-131,-185);
  c.fillStyle='#efede5';c.font='16px "Microsoft YaHei",sans-serif';c.fillText('攻击',0,83);
  c.font='14px "Microsoft YaHei",sans-serif';
  const lines=cards[art][2];
  lines.forEach((line,i)=>c.fillText(line,0,143+(i-(lines.length-1)/2)*20,250));
  if(blue)staff(c,t,p,true);
  else {if(smoke)pageSmoke(c,t,p,true);if(page.unused)c.drawImage(images.counter,-168,-153,70,67);}
  c.restore();
}
function aura(c,images,t,p){
  c.save();c.translate(480,420);c.scale(1,-1);
  for(let i=0;i<34;i++){
    const phase=frac(t*(.20+i%5*.015)+i*.618),side=i%2===0?-1:1;
    cloud(c,side*p.auraReach*((48+i%9*26)*(1-.65*phase)+13*Math.sin(9*phase+i)),
      -5+phase*(48+i%6*14)+12*Math.sin(i+phase*7),89+54*Math.sin(Math.PI*phase),52+59*phase,i+phase,
      p.auraIntensity*(.16+.53*Math.sin(Math.PI*phase)));
  }
  for(const front of [false,true]){
    if(front){c.save();c.scale(1,-1);c.drawImage(images.roland,-164,-314,329,320);c.restore();}
    for(let i=0;i<(front?9:21);i++){
      const side=i%2===0?-1:1,phase=frac(t*(front?.38:.24)+i*.618);
      const reach=p.auraReach*(front?114+i%4*26:250+i%7*35),high=front?8+i%3*13:20+i%8*55;
      let prev;
      for(let j=0;j<=16;j++){
        const v=j/16,u=.57*phase+.42*v,s=1-u,flutter=Math.sin(8*u+t*1.6+i)*Math.sin(Math.PI*u);
        const point=[side*(12+s*s*reach),front?4+s*high+10*flutter:120+(high-120)*s+flutter*(12+i%3*8)];
        if(prev) segment(c,...prev,...point,Math.max(.2,(front?6:8+i%5)*Math.sin(Math.PI*v)*s),
          'rgba(8,6,13,'+clamp((front?.76:.47)*Math.sin(Math.PI*phase)*Math.sin(Math.PI*v)*p.auraIntensity)+')');
        prev=point;
      }
    }
  }
  c.restore();
}
function glove(c,images,t,p){
  c.drawImage(images.bareRoland,480-160,106,320,320);
  const progress=clamp(t/.72),envelope=Math.min(1,progress*12)*(1-progress);
  const span=(34+158*Math.min(1,progress*3.2))*p.gloveReach;
  if(!envelope||!span)return;
  c.save();c.translate(518,321);c.scale(1,-1);
  const white='rgba(255,255,255,'+envelope+')',silver='rgba(186,204,230,'+envelope*.8+')';
  for(let i=0;i<15;i++){
    let prev;
    for(let j=0;j<=20;j++){
      const u=j/20,shape=Math.sin(Math.PI*u),reach=.45+.55*(.5+.5*Math.sin(i*4.71+1));
      const point=[span*u*reach,4*u+shape*(i-7)*1.45+Math.sin(30*u+i+progress*14)*shape*(1+i%4)+Math.sin(u*64+i)*shape*1.5];
      if(prev)segment(c,...prev,...point,Math.max(.05,2*(.6+i%4)*shape*envelope),i%4===0?white:silver);
      prev=point;
    }
    const u=frac(progress*1.8+i*.618),x=span*u,y=5*u+(i%2===0?1:-1)*(5+i%5)*Math.sin(Math.PI*u);
    segment(c,x,y,x+span*.034,y+1,1,silver);
  }
  segment(c,0,0,span*.56,2,2.6*envelope,white);segment(c,span*.56,2,span,3,.9,silver);
  for(let i=0;i<4;i++){
    const x=span*i/4.3,y=4*Math.sin(i*2+progress*6),r=(i===0?21:9)*envelope;
    segment(c,x-r,y,x+r,y,1.8,white);segment(c,x,y-r,x,y+r,1.5,white);
  }
  c.restore();
}

export function render(canvas,images,key,art,frame,fps,p,bg,storyboard,page={unused:true,ready:true}){
  const c=canvas.getContext('2d');
  c.save();c.lineCap='round';
  c.fillStyle='#2a3036';c.fillRect(0,0,canvas.width,canvas.height);
  if(bg==='scene'){c.drawImage(images.scene,106,0,1707,960,0,0,canvas.width,canvas.height);c.fillStyle='rgba(20,22,28,.16)';c.fillRect(0,0,960,540);}
  else{c.fillStyle=bg==='light'?'#afb5b8':'#2a3036';c.fillRect(0,0,960,540);}
  const t=frame/fps;
  if(key==='page'||key==='staff')card(c,images,key,art,t,p,page);
  else if(key==='aura')aura(c,images,t,p);
  else if(key==='glove')glove(c,images,t,p);
  else if(key==='furioso')drawFurioso(c,images,storyboard,t);
  else if(key==='mook')drawMook(c,images,t);
  else{
    const local=frame%24,w=p.deathWidth,h=w*216/448;
    c.drawImage(images['death'+Math.floor(frame/24)],local%4*448,Math.floor(local/4)*216,448,216,480-w/2,270-h/2,w,h);
  }
  c.restore();
}
