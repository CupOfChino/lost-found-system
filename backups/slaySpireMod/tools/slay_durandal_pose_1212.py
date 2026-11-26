from pathlib import Path
from PIL import Image,ImageDraw
import numpy as np, json
base=Path('D:/HuaweiMoveData/Users/huawei/Desktop/做mod图片素材')
root=Path.cwd(); art=root/'src/main/resources/img'
area=base/'temp/Roland-1213'
src=Image.open(base/'roland/17.webp').convert('RGBA').crop((0,0,806,896))
atlas=art/'effects_Roland/Furioso'
x,y,w,h,_,_=json.loads((atlas/'timeline.json').read_text())['poses'][10]
masked=Image.open(atlas/'poses.png').convert('RGBA').crop((x,y,x+w,y+h))
# 用原画的发型轮廓、剑鞘和腿部定位两张同一动作；避开脸部和分离出的刀光。
actual=np.asarray(masked)[:,:,3]>140
best=(1e9,0,0,0)
for scale in np.arange(.293,.314,.0005):
 trial=src.resize((round(src.width*scale),round(src.height*scale)),Image.Resampling.BILINEAR)
 alpha=np.asarray(trial)[:,:,3]>140
 for ox in range(234,242):
  for oy in range(-11,0):
   Y,X=np.mgrid[112:256,242:343];by=Y-oy;bx=X-ox
   take=((Y<130)&(X<304))|((Y>169)&(X<339));err=np.mean((actual[Y,X]!=alpha[np.minimum(by,alpha.shape[0]-1),bx])[take])
   if err<best[0]:best=(err,scale,ox,oy)
err,scale,ox,oy=best; print('registration',best);assert err<.085
# 两个形态共用原画里的刃光和身体；从原作蒙面帧取头部（含发沿），不改剑与手的位置。
reg=masked.transform(src.size,Image.Transform.AFFINE,(scale,0,ox,0,scale,oy),Image.Resampling.BICUBIC)
head=Image.new('L',src.size);ImageDraw.Draw(head).polygon([(21,367),(222,367),(222,487),(189,537),(168,550),(118,554),(55,542),(16,498)],fill=255)
variants=[src,Image.composite(reg,src,head)]
dst=area/'sprites';dst.mkdir(parents=True,exist_ok=True)
out=[]
for i,v in enumerate(variants):
 pose=v.resize((484,538),Image.Resampling.LANCZOS);canvas=Image.new('RGBA',(720,538));canvas.paste(pose,(235,0))
 # 站姿默认向右，首斩素材默认向左。绕已对齐的脚点翻转整张画布。
 canvas=canvas.transpose(Image.Transpose.FLIP_LEFT_RIGHT);out.append(canvas)
 canvas.save(dst/('Roland-mask-attack.png' if i else 'Roland-attack.png'),optimize=True)
# 同一地面坐标上的站姿与攻击姿势，供后台目检。
preview=Image.new('RGB',(1000,355),(115,122,127));draw=ImageDraw.Draw(preview)
for i,tex in enumerate([Image.open(art/'char_Roland/Roland.png'),out[0],Image.open(art/'char_Roland/Roland_mask.png'),out[1]]):
 tex=tex.convert('RGBA');foot=32 if i%2 else 5
 f=.52;size=tuple(round(n*f) for n in tex.size);tex=tex.resize(size,Image.Resampling.LANCZOS);px=65 if i==0 else 262 if i==1 else 565 if i==2 else 763
 preview.paste(tex,(px-size[0]//2,310-round((size[1]-foot*f))),tex)
 draw.line((px-20,312,px+20,312),fill=(170,173,173))
preview.save(area/'pose-check.jpg')