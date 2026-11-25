from pathlib import Path
import argparse, json
from PIL import Image, ImageDraw, ImageFilter
import numpy as np
import math, random
parser=argparse.ArgumentParser(description='从 Furioso 原图和贴边图重建琅琊、轮盘的动作帧')
parser.add_argument('source', type=Path, help='游戏资源里的 Furioso 目录')
parser.add_argument('output', type=Path, help='D 盘临时目录下的输出目录')
args=parser.parse_args()
fx=args.source
out=args.output
out.mkdir(parents=True,exist_ok=True)
t=json.loads((fx/'timeline.json').read_text(encoding='utf8'))
original=Image.open(fx/'outer.png').convert('RGBA');edge=Image.open(fx/'outer-edge.png').convert('RGBA')
def curve(x,keys):
 for (u,a),(v,b) in zip(keys,keys[1:]):
  if x<=v:return a+(b-a)*min(1,max(0,(x-u)/(v-u)))
 return keys[-1][1]
def sat(v):return min(1,max(0,v))
def ease(v):return 1-(1-sat(v))**3
def strike(q,start,peak,end):
 # 入场仍逐帧展开，最后一个可见帧保留墨色，下一帧直接撤走。
 return sat((q-start)/(peak-start)) if q<end else 0
def source(i):
 x,y,w,h,*_=t['poses'][i];ex,ey,ew,eh=t['edgeRects'][i];pad=t['edgePad']
 ink=edge.crop((ex,ey,ex+ew,ey+eh));ink.alpha_composite(original.crop((x,y,x+w,y+h)),(pad,pad))
 return ink
# 所有坐标以原姿势格左上角为原点。
X0,Y0=-70,-100
W,H=920,510
def blank():return Image.new('RGBA',(W,H))
def warp(im,ax,ay,sx,sy,dx=0,dy=0,alpha=1):
 if min(sx,sy)<.005 or alpha<=0:return blank()
 pad=t['edgePad']
 m=(1/sx,0,(X0-ax-dx)/sx+ax+pad,0,1/sy,(Y0-ay-dy)/sy+ay+pad)
 layer=im.transform((W,H),Image.Transform.AFFINE,m,Image.Resampling.BILINEAR)
 if alpha<1:layer.putalpha(layer.getchannel('A').point(lambda a:round(a*alpha)))
 return layer
class Lines:
 def __init__(self):self.im=Image.new('RGBA',(W*2,H*2));self.pen=ImageDraw.Draw(self.im)
 def poly(self,points,c):
  if c[3]>0:self.pen.polygon([(round((x-X0)*2),round((y-Y0)*2)) for x,y in points],fill=c)
 def layer(self):return self.im.resize((W,H),Image.Resampling.LANCZOS)
def c(rgb,a):return (*rgb,round(255*sat(a)))
white=(243,246,252);silver=(174,182,196);dark=(15,16,22)
def stab(i,q,ink):
 px,py=t['outerPivots'][i];w=t['poses'][i][2];reach=w-px-5
 length=.06+.94*ease((q-.045)/.24)
 if q>=.84:return blank()
 thick=curve(q,[(0,.05),(.14,.11),(.26,.43),(.40,.92),(.56,.95)])
 opacity=strike(q,0,.14,.84)
 tip=px+reach*length
 im=warp(ink,px,py,length,thick,alpha=opacity);l=Lines()
 # 银芯先刺出，上下侧锋分别晚几帧出。
 a=strike(q,.02,.13,.58); width=3.4 if i==2 else 4.2
 l.poly([(px-10,py),(px+reach*.23*length,py-width),(tip+9,py),(px+reach*.36*length,py+width*.65)],c(white,a))
 for k,(lag,spread) in enumerate([(.20,-1),(.29,1)]):
  u=ease((q-lag)/.22);v=strike(q,lag,lag+.12,.84)
  if v>0:
   start=px+reach*(.09 if k==0 else .21)
   y=py+spread*(7+8*u);end=start+reach*(.66 if k==0 else .50)*u
   l.poly([(start,y+spread*5),(start+35*u,y-1),(end,y-spread*6),(start+31*u,y+2)],c(silver,v*.88))
 # 交击银闪锚在枪尖穿过敌人的位置。
 cx=365 if i==2 else 326
 flash=strike(q,.15,.24,.42)
 if flash:
  for sx,sy in [(1,-.7),(-1,.7),(.28,1),(-.28,-1)]:
   l.poly([(cx-2,py-1),(cx+sx*31*flash,py+sy*20*flash),(cx+2,py+2)],c(white,flash))
 im.alpha_composite(l.layer());return im
slamFoot=[[0,-12,0,13],[.17,-15,8,28],[.28,-6,13,38],[.42,3,0,0],[.52,3,0,0],[.72,0,3,2],[1,0,0,0]]
def slam(q,ink):
 # 原画在 y=292 处触地。触地后才绘制爆屑和贴地冲击。
 groundX,groundY=394,292; footX,footY=66,295
 im=blank();l=Lines()
 swing=strike(q,.19,.27,.44)
 if swing:
  # 用游戏中相同的脚点和旋转角跟随刀尖画落刃。
  tipX,tipY=480,288
  def pt(angle,r=1):
   a=math.radians(angle);vx=(tipX-footX)*r;vy=(tipY-footY)*r
   return (footX+vx*math.cos(a)+vy*math.sin(a),footY-vx*math.sin(a)+vy*math.cos(a))
  a=curve(q,[(k[0],k[3]) for k in slamFoot]);head=max(-1,a);tail=min(41,head+21)
  for offset,m,clr,alpha in [(0,1,dark,.88),(1,.982,silver,.77),(0,.973,white,.93)]:
   arc=[pt(tail+(head-tail)*j/15+offset,m) for j in range(16)]
   inner=[pt(tail+(head-tail)*j/15+offset,m-(.009+.026*math.sin(j/15*math.pi))) for j in reversed(range(16))]
   l.poly(arc+inner,c(clr,swing*alpha))
 im.alpha_composite(l.layer())
 if q<.42 or q>=.93:return im
 h=sat((q-.42)/.58)
 ext=.16+.84*ease(h/.44)
 plume=curve(h,[(0,.10),(.10,.26),(.23,.87),(.38,1.0)])
 # 贴地冲击先出，空中碎屑后起；原图分层使用渐变蒙版。
 pad=t['edgePad'];sy=np.arange(ink.height)[:,None]-pad
 ground=np.clip((sy-233)/44,0,1)
 for mask,stretch,vert,up,alpha in [(ground,ext,.55+.45*ease(h/.32),0,strike(h,-.03,.10,1)),(1-ground,.28+.72*ease((h-.028)/.38),plume,-12*max(0,h-.28),strike(h,.015,.15,1))]:
  piece=ink.copy();piece.putalpha(Image.fromarray((np.asarray(ink.getchannel('A'))*mask).astype('uint8')))
  im.alpha_composite(warp(piece,groundX,groundY,stretch,vert,dy=up,alpha=alpha))
 l=Lines();f=strike(h,-.03,.09,.29);r=28*ease(h/.22)
 l.poly([(groundX-r,groundY-1),(groundX-4,groundY-5),(groundX+3,groundY-r*.92),(groundX+7,groundY-4),(groundX+r+6,groundY),(groundX+3,groundY+3)],c(white,f))
 for side,reach in [(-1,225),(1,126)]:
  u=ease(h/.41);x=groundX+side*reach*u;tail=groundX+side*reach*.44*ease((h-.18)/.34)
  l.poly([(tail,groundY+2),(x-side*25,groundY-3),(x,groundY-7),(x-side*17,groundY+1),(tail,groundY+3)],c(silver,strike(h,.015,.14,.79)))
 rng=random.Random(511)
 for j in range(13):
  vx=rng.uniform(-133,125);vy=rng.uniform(30,132);lag=rng.uniform(.03,.15)
  u=sat((h-lag)/(1-lag));alpha=strike(u,0,.12,.94)
  x=groundX+vx*u;y=groundY-vy*3*u*(1-u)
  l.poly([(x,y),(x-2,y+5),(x-vx*.047,y+8)],c(white if j%3==0 else dark,alpha))
 im.alpha_composite(l.layer());return im
feet={2:[[0,-13,0,0],[.13,-11,0,0],[.32,13,2,0],[.51,17,2,0],[.78,4,0,0],[1,0,0,0]],3:[[0,-5,0,0],[.28,19,2,0],[.48,25,1,0],[.73,9,0,0],[1,0,0,0]],6:slamFoot}
specs={2:(16,365),3:(16,326),6:(28,394)}
sheets=[];rectangles=[];attacks=[None]*len(t['poses'])
for i,(n,cx) in specs.items():
 ink=source(i)
 attack={'contactX':cx,'foot':feet[i],'frames':[None]*n};attacks[i]=attack
 for f in range(n):
  q=f/(n-1); im=slam(q,ink) if i==6 else stab(i,q,ink)
  box=im.getchannel('A').getbbox() or (0,0,1,1)
  tile=im.crop(box);rectangles.append((tile,i,f,box[0]+X0,box[1]+Y0))
# 留白避免双线性过滤采样到邻格。
rows=[];limit=1632
packed={}
for tile,i,f,dx,dy in sorted(rectangles,key=lambda it:-it[0].height):
 w,h=tile.size
 key=(w,h,tile.tobytes())
 if key in packed:
  sheet,x,y=packed[key]
  attacks[i]['frames'][f]=[sheet,x,y,w,h,dx,dy]
  continue
 found=None
 for sheet,slots in enumerate(rows):
  for slot in slots:
   if slot[0]+w+2<=limit and h<=slot[2]:
    found=(sheet,slot);break
  if found:break
 if found is None:
  if not rows or rows[-1][-1][1]+rows[-1][-1][2]+h+5>limit:rows.append([])
  slots=rows[-1];y=slots[-1][1]+slots[-1][2]+3 if slots else 2
  slot=[2,y,h];slots.append(slot);found=(len(rows)-1,slot)
 sheet,slot=found
 while len(sheets)<=sheet:sheets.append(Image.new('RGBA',(limit,limit)))
 x,y=slot[:2];slot[0]+=w+3;sheets[sheet].paste(tile,(x,y))
 packed[key]=(sheet,x,y)
 attacks[i]['frames'][f]=[sheet,x,y,w,h,dx,dy]
names=[]
for k,(im,slots) in enumerate(zip(sheets,rows)):
 name=f'strikes-{k}.png';names.append(name)
 im.crop((0,0,max(row[0] for row in slots),slots[-1][1]+slots[-1][2]+2)).save(out/name,compress_level=8)
t.update(attackSheets=names,attacks=attacks)

(out/'timeline.json').write_text(json.dumps(t,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
