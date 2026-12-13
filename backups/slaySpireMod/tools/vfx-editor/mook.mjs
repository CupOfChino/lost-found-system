// 固定的编辑器舞台；分片轮廓、错位和五次拔刀的时序对应 MoAttackEffect。
const cx=621,cy=262,scale=1.13;
const ring=[[146,15],[106,96],[26,120],[-90,101],[-148,32],[-119,-76],[-35,-115],[78,-91]];
const angles=[13,-49,68,-15,38],starts=[.205,.34,.37,.405,.44];
const limit=value=>Math.max(0,Math.min(1,value));

const capture=document.createElement('canvas');
const sample=capture.getContext('2d');

function sliceTarget(c,opening){
  const m=c.getTransform();
  // 采样的是已画好的屏幕像素，必须计入 Furioso 的镜头位移、缩放以及世界 Y 轴翻转。
  const halfWidth=150*Math.abs(m.a)+122*Math.abs(m.c),halfHeight=150*Math.abs(m.b)+122*Math.abs(m.d);
  const left=Math.max(0,Math.floor(m.e-halfWidth)-2),top=Math.max(0,Math.floor(m.f-halfHeight)-2);
  const width=Math.min(c.canvas.width,Math.ceil(m.e+halfWidth)+2)-left;
  const height=Math.min(c.canvas.height,Math.ceil(m.f+halfHeight)+2)-top;
  if(width<=0||height<=0)return;
  if(capture.width!==width)capture.width=width;
  if(capture.height!==height)capture.height=height;
  sample.clearRect(0,0,width,height);
  sample.drawImage(c.canvas,left,top,width,height,0,0,width,height);
  sample.save();sample.globalCompositeOperation='multiply';
  sample.fillStyle='rgba(235,227,255,'+opening+')';sample.fillRect(0,0,capture.width,capture.height);sample.restore();

  c.beginPath();ring.forEach(([x,y],i)=>{if(i)c.lineTo(x,y);else c.moveTo(x,y);});
  c.closePath();c.fillStyle='rgba(6,4,10,'+(.94*opening)+')';c.fill();
  for(let i=0;i<ring.length;i++){
    const [ax,ay]=ring[i],[bx,by]=ring[(i+1)%ring.length];
    const dx=(ax+bx)*.074*opening,dy=(ay+by)*.074*opening;
    c.save();c.translate(dx,dy);c.beginPath();c.moveTo(0,0);
    c.lineTo(ax,ay);c.lineTo(bx,by);c.closePath();c.clip();
    c.setTransform(1,0,0,1,m.a*dx+m.c*dy,m.b*dx+m.d*dy);
    c.drawImage(capture,left,top);c.restore();
  }
}

function blade(c,x,y,length,angle,width,alpha){
  c.save();c.translate(x,y);c.rotate(angle*Math.PI/180);c.globalAlpha=limit(alpha);
  function layer(half,offset,factor,color){
    const end=length*factor*.5;
    c.fillStyle=color;c.beginPath();c.moveTo(-end,offset);c.lineTo(0,offset+half);
    c.lineTo(end,offset);c.lineTo(0,offset-half);c.closePath();c.fill();
  }
  layer(width*2.35,0,1,'rgba(41,31,61,.31)');
  layer(width,0,1,'rgba(7,5,12,.98)');
  layer(width*.44,width*.48,.98,'rgb(181,166,222)');
  layer(width*.20,width*.54,.99,'rgb(255,252,255)');
  c.restore();
}

export function drawMook(c,images,time){
  c.drawImage(images.bareRoland,125,169,235,235);
  c.save();c.translate(cx,402);c.scale(-.72,.72);c.drawImage(images.mookTarget,-256,-435);c.restore();
  drawMookCut(c,cx,cy,scale,time,false);
}

export function drawMookCut(c,cx,cy,scale,time,hold){
  if(time<0||(!hold&&time>=.90))return;
  const opening=limit((time-.34)/.062)*(hold?1:limit((.73-time)/.22));
  // 单卡和连击的裂隙、飞片与取景共用游戏里的 1.5 倍倍率。
  const size=scale*1.5;
  c.save();c.translate(cx,cy);c.scale(size,-size);
  if(opening>0)sliceTarget(c,opening);
  if(time<.32){
    const focus=1-time/.32,reach=12+89*focus*focus;
    for(let i=0;i<4;i++){
      const a=45+i*90+16*focus,radians=a*Math.PI/180;
      blade(c,reach*Math.cos(radians),reach*Math.sin(radians),11+24*focus,a,1.4,1-focus*.75);
    }
  }
  for(let i=0;i<angles.length;i++){
    const age=time-starts[i];
    if(age<0||(!hold&&age>.39))continue;
    const extend=Math.min(1,.065+age/.065),fade=hold?1:Math.min(1,(.39-age)/.23);
    const length=(i===0?418:313-i*8)*extend,width=(i===0?10.5:7.5)*(hold?1:1-.85*age/.39);
    blade(c,(i%3-1)*16,(i%2===0?1:-1)*i*4.1,length,angles[i],width,fade);
  }
  if(opening>0){
    ring.forEach(([x,y],i)=>blade(c,x*(.68+opening*.57),y*(.68+opening*.57),9+21*opening,
      angles[i%angles.length]+i*18,1.7*opening,opening*.82));
  }
  c.restore();
}

