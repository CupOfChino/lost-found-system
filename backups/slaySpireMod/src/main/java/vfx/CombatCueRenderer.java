package vfx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.ImageMaster;

/** 卡牌局部坐标使用原版未缩放的卡面尺寸。只在游戏绘制线程上使用。 */
public final class CombatCueRenderer {
    private static final long START = System.nanoTime();
    private static final float TAU = MathUtils.PI2;
    private static final float[] vertices = new float[20];
    private static Texture counterIcon;
    private static float originX, originY, scale, cos, sin;

    private CombatCueRenderer() {}

    private static float time() {
        return (System.nanoTime() - START) * 0.000000001f;
    }

    private static float wave(float phase) { return MathUtils.sin(phase); }
    private static float cycle(float phase) { return phase - (float)Math.floor(phase); }

    private static void transform(float x, float y, float size, float angle) {
        originX = x; originY = y; scale = size;
        cos = MathUtils.cosDeg(angle); sin = MathUtils.sinDeg(angle);
    }

    private static float x(float localX, float localY) { return originX + scale * (localX * cos - localY * sin); }
    private static float y(float localX, float localY) { return originY + scale * (localY * cos + localX * sin); }

    private static void vertex(int i, float px, float py, float color) {
        vertices[i] = x(px,py); vertices[i+1] = y(px,py); vertices[i+2] = color;
        vertices[i+3] = 0.5f; vertices[i+4] = 0.5f;
    }

    // 两端允许不同宽度与透明度，可画收尖的烟丝，也可画不随分辨率变粗的谱线。
    private static void stroke(SpriteBatch sb, float ax, float ay, float bx, float by,
                               float wa, float wb, float ca, float cb) {
        float dx=bx-ax, dy=by-ay;
        float length=(float)Math.sqrt(dx*dx+dy*dy);
        if (length < 0.001f) return;
        float nx=-dy/length, ny=dx/length;
        vertex(0, ax+nx*wa, ay+ny*wa, ca); vertex(5, ax-nx*wa, ay-ny*wa, ca);
        vertex(10, bx-nx*wb, by-ny*wb, cb); vertex(15, bx+nx*wb, by+ny*wb, cb);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG,vertices,0,20);
    }

    // 纵向截面让曲线相邻段共用同一条边，墨带转弯时也不会露出银色接缝。
    private static void band(SpriteBatch sb,float ax,float ay,float aw,float bx,float by,float bw,
                             float bottom,float top,float lowColor,float highColor) {
        vertex(0,ax,ay+aw*bottom,lowColor); vertex(5,ax,ay+aw*top,highColor);
        vertex(10,bx,by+bw*top,highColor); vertex(15,bx,by+bw*bottom,lowColor);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG,vertices,0,20);
    }

    private static void cloud(SpriteBatch sb, int index, float px, float py, float w, float h,
                              float spin, float alpha) {
        TextureRegion puff = index%3==0 ? ImageMaster.SMOKE_1 : index%3==1 ? ImageMaster.SMOKE_2 : ImageMaster.SMOKE_3;
        sb.setColor(0.025f,0.022f,0.045f,alpha);
        sb.draw(puff,x(px,py)-w*scale/2,y(px,py)-h*scale/2,w*scale/2,h*scale/2,
                w*scale,h*scale,1,1,spin+MathUtils.atan2(sin,cos)*MathUtils.radiansToDegrees);
    }

    private static float contour(float c, float s) {
        // 五次超椭圆，绕开卡角，避免音乐符号穿过正文。
        float a=Math.abs(c), b=Math.abs(s);
        return (float)Math.pow(a*a*a*a*a+b*b*b*b*b,-0.2);
    }

    public static void outline(SpriteBatch sb, AbstractCard card, boolean resourceReady, boolean resonance) {
        transform(card.current_x,card.current_y,card.drawScale*Settings.scale,card.angle);
        float t=time(), opacity=card.transparency, saved=sb.getPackedColor();
        if (resourceReady) {
            for (int i=0;i<24;i++) {
                float phase=cycle(t*0.41f+i*0.618f), theta=i*TAU/24 + 0.05f*wave(t+i);
                float c=MathUtils.cos(theta), s=wave(theta), r=contour(c,s);
                float px=c*(155+12*phase*CombatCueSettings.PAGE_REACH)*r, py=s*201*r+25*phase;
                cloud(sb,i,px,py,57+30*phase,54+39*phase,34*wave(i+t)+i*27,
                        Math.min(1f,CombatCueSettings.PAGE_SMOKE*opacity*(0.27f+0.52f*wave(MathUtils.PI*phase))));
            }
        }
        if (resonance) drawStaff(sb,t*CombatCueSettings.STAFF_SPEED,Math.min(1f,opacity*CombatCueSettings.STAFF));
        sb.setColor(saved);
    }

    private static float blue(float a) { return Color.toFloatBits(0.16f,0.64f,1f,a); }
    private static float ice(float a) { return Color.toFloatBits(0.56f,0.88f,1f,a); }
    private static float ink(float a) { return Color.toFloatBits(0.028f,0.022f,0.045f,a); }

    private static void drawStaff(SpriteBatch sb, float t, float opacity) {
        float width = 0.75f + CombatCueSettings.STAFF * 0.7f;
        for (int lane=-1;lane<=1;lane++) {
            float lastX=0,lastY=0,lastColor=0;
            for (int i=0;i<=88;i++) {
                float theta=i*TAU/88, c=MathUtils.cos(theta), s=wave(theta), r=contour(c,s);
                float drift=3*wave(3*theta-t*1.8f)+lane*6.2f;
                float px=c*(167+drift)*r, py=s*(222+drift)*r;
                float light=0.48f+0.42f*wave(2*theta-t*2.1f);
                float color=blue(opacity*light);
                if (i>0) stroke(sb,lastX,lastY,px,py,1.6f*width,1.6f*width,lastColor,color);
                lastX=px; lastY=py; lastColor=color;
            }
        }
        for (int i=0;i<9;i++) {
            float theta=i*TAU/9+t*0.30f, c=MathUtils.cos(theta), s=wave(theta), r=contour(c,s);
            float px=c*(170+4*wave(t+i))*r, py=s*(221+4*wave(t+i))*r;
            musicNote(sb,px,py,0.83f,opacity,i%3==0);
        }
    }

    /** 前景只扫过卡图和侧缘，费用、标题和正文保留读牌空间。 */
    public static void face(SpriteBatch sb, AbstractCard card, boolean resourceReady, boolean resonance) {
        if (CombatCueSettings.FACE <= 0) return;
        transform(card.current_x, card.current_y, card.drawScale*Settings.scale, card.angle);
        float t = time(), saved = sb.getPackedColor();
        float cover = CombatCueSettings.FACE;
        if (resourceReady && CombatCueSettings.PAGE_SMOKE > 0) {
            float alpha = Math.min(1f, card.transparency*CombatCueSettings.PAGE_SMOKE);
            for (int i=0;i<7;i++) {
                float u=cycle(t*0.46f+i*0.367f), side=i%2==0?-1:1;
                float fade=wave(MathUtils.PI*u);
                float px=side*(145-cover*(26+21*wave(5*u+i))*fade);
                float py=-94+235*u;
                cloud(sb,i,px,py,(46+42*fade)*cover,69+48*u,i*37+side*45*u,alpha*fade*0.89f);
            }
            inkCrests(sb,t,cover,alpha);
            // 油墨从卡图左下方掠向右上，烟尾拉开后碎成细点。
            float sweep=cycle(t*0.38f), envelope=wave(MathUtils.PI*sweep);
            for(int n=0;n<13;n++) {
                float u=cycle(sweep+n*0.016f);
                float px=-155+310*u;
                float py=18+61*u+20*wave(u*7+t)+5*wave(n*3.7f+t);
                cloud(sb,n,px,py,(39+3*n)*cover,16+n*1.25f,22+10*wave(n+t),
                        alpha*envelope*(0.68f-n*0.027f));
            }
            for (int i=0;i<5;i++) {
                float side=i%2==0?-1:1, phase=cycle(t*0.36f+i*0.213f);
                float lastX=0,lastY=0,lastW=0,lastColor=0;
                for (int j=0;j<=23;j++) {
                    float v=j/23f, u=phase*0.62f+v*0.38f, taper=wave(MathUtils.PI*v);
                    float px=side*(151-cover*(15+72*wave(MathUtils.PI*u))*wave(3.7f*u+i*0.83f));
                    float py=-120+262*u+14*wave(u*11+i);
                    float w=(6.5f+i%3)*taper;
                    float color=ink(alpha*0.85f*taper*wave(MathUtils.PI*phase));
                    if(j>0) stroke(sb,lastX,lastY,px,py,lastW,w,lastColor,color);
                    lastX=px;lastY=py;lastW=w;lastColor=color;
                }
            }
        }
        if (resonance && CombatCueSettings.STAFF>0) {
            t*=CombatCueSettings.STAFF_SPEED;
            float alpha=Math.min(1f,card.transparency*CombatCueSettings.STAFF);
            faceMusic(sb,t,cover,alpha);
        }
        sb.setColor(saved);
    }

    // 三笔飞墨错开半拍。亮边跟随笔锋，只在墨层迎光的一侧出现。
    private static void inkCrests(SpriteBatch sb,float t,float cover,float alpha) {
        float strength = 0.38f + 0.62f * CombatCueSettings.PAGE_SMOKE;
        for (int ribbon=0; ribbon<3; ribbon++) {
            float phase=cycle(t*0.43f+ribbon*0.32f);
            float enter=Math.min(1f,phase*6f), leave=Math.min(1f,(1f-phase)*5f);
            float opacity=alpha*enter*leave*Math.min(1f,cover*1.8f);
            float prevX=0,prevY=0,prevWidth=0;
            for(int j=0;j<=30;j++) {
                float v=j/30f;
                float px=-171+374*phase-126*(1-v);
                float u=(px+160)/320f;
                float py=50+(u-0.5f)*64+26*wave(u*5.3f-t*2.2f+ribbon*.74f)
                        +(ribbon-1)*25+12*wave(v*6+t+ribbon);
                float shape=wave(MathUtils.PI*v);
                float w=(6+16*shape+4*wave(13*v+ribbon))*shape*strength*Math.min(1.35f,cover);
                if(j>0 && px>-146 && prevX<146) {
                    float sheen=Color.toFloatBits(.72f,.76f,.84f,opacity*.83f);
                    float silver=Color.toFloatBits(.90f,.93f,.98f,opacity*.88f);
                    float core=ink(opacity*.97f);
                    band(sb,prevX,prevY,prevWidth,px,py,w,-1.3f,-1f,ink(0),sheen);
                    band(sb,prevX,prevY,prevWidth,px,py,w,-1f,1f,core,core);
                    band(sb,prevX,prevY,prevWidth,px,py,w,1f,1.08f,silver,sheen);
                    // 波峰的银灰反光随时间在墨里移动，笔触在尾部裂成飞白。
                    float tip=shape*(.5f+.5f*wave(9*v-5*t+ribbon));
                    float grey=Color.toFloatBits(.50f,.53f,.6f,opacity*tip*.75f);
                    band(sb,prevX,prevY,prevWidth,px,py,w,-.91f,-.22f,sheen,ink(0f));
                    band(sb,prevX,prevY,prevWidth,px,py,w,-.08f,.38f,ink(0f),grey);
                    band(sb,prevX,prevY,prevWidth,px,py,w,.38f,.53f,grey,ink(0f));
                    if(v>.62f) band(sb,prevX,prevY,prevWidth,px,py,w,-.23f,-.16f,silver,silver);
                }
                prevX=px;prevY=py;prevWidth=w;
            }
            for(int drop=0;drop<8;drop++){
                float u=cycle(phase-drop*.031f),px=-152+307*u;
                float arc=wave(MathUtils.PI*u);
                float py=48+68*(u-.5f)+26*wave(u*5.3f-t*2.2f+ribbon*.74f)
                        +(ribbon-1)*25+(drop%2==0?1:-1)*(12+drop*3)*arc;
                float len=(7+drop%4*3)*arc,wide=(1+drop%3)*arc;
                stroke(sb,px-len,py-3,px,py,0,wide,ink(0f),ink(opacity*.90f));
            }
        }
    }

    private static void faceMusic(SpriteBatch sb,float t,float cover,float alpha) {
        float width=(0.52f+0.48f*CombatCueSettings.STAFF)*Math.min(1.35f,cover);
        float opacity=alpha*Math.min(1f,cover*1.6f);
        for(int lane=-1;lane<=1;lane++) {
            float lx=0,ly=0,oldPeak=0;
            for(int j=0;j<=36;j++) {
                float u=j/36f, px=(2*u-1)*154;
                float py=faceStaffY(u,t,cover)+lane*9;
                float glint=0.5f+0.5f*wave(TAU*(u-t*0.46f));
                float peak=glint*glint;
                if(j>0) {
                    float glow=blue(opacity*(.36f+.32f*peak));
                    float core=Color.toFloatBits(.40f+.52f*peak,.87f+.12f*peak,1f,opacity);
                    float w0=(4+oldPeak)*width,w1=(4+peak)*width;
                    band(sb,lx,ly,w0,px,py,w1,-3.3f,-.86f,blue(0),glow);
                    band(sb,lx,ly,w0,px,py,w1,.86f,3.3f,glow,blue(0));
                    band(sb,lx,ly,w0,px,py,w1,-.86f,.86f,blue(opacity*.91f),ice(opacity*.91f));
                    band(sb,lx,ly,w0,px,py,w1,-.40f,.36f,core,core);
                }
                lx=px;ly=py;oldPeak=peak;
            }
        }
        for(int n=0;n<4;n++) {
            float u=cycle(t*.25f+n*.25f),px=(2*u-1)*151;
            float py=faceStaffY(u,t,cover)+6*wave(8*u+n);
            float fade=Math.min(1f,Math.min(u,1-u)*17);
            float size=(.90f+.19f*wave(TAU*u))*Math.min(1.24f,width);
            float bloom=(35+17*wave(TAU*u-t))*size;
            sb.setColor(.08f,.68f,1f,.86f*fade*opacity);
            sb.draw(ImageMaster.GLOW_SPARK,x(px,py)-bloom*scale,y(px,py)-bloom*scale,
                    2*bloom*scale,2*bloom*scale);
            musicNote(sb,px,py,size,opacity*fade,n%2==0);
        }
        for(int i=0;i<6;i++) {
            float u=cycle(t*.37f+i*.167f),x=(2*u-1)*150;
            float y=faceStaffY(u,t,cover)+(i%2==0?1:-1)*(17+5*(i%3));
            float flash=wave(MathUtils.PI*u)*(.5f+.5f*wave(3*t+i));
            float radius=(6+i%3*4)*flash*width, light=ice(opacity*flash);
            stroke(sb,x-radius*1.6f,y,x,y,0,2.1f*flash,light,light);
            stroke(sb,x,y,x+radius*1.6f,y,2.1f*flash,0,light,light);
            stroke(sb,x,y-radius,x,y,0,2.1f*flash,light,light);
            stroke(sb,x,y,x,y+radius,2.1f*flash,0,light,light);
        }
    }

    static void weaponNotes(SpriteBatch sb, float cx, float cy, float facing, float alpha, boolean front) {
        if (CombatCueSettings.STAFF <= 0f) return;
        transform(cx, cy, Settings.scale, 0f);
        float t = time() * CombatCueSettings.STAFF_SPEED;
        for (int i = 0; i < 6; i++) {
            float phase = t * 2.4f + i * TAU / 6f;
            float depth = wave(phase);
            if ((depth >= 0f) != front) continue;
            float px = facing * 82f * MathUtils.cos(phase);
            float py = -20f * depth + facing * px * .14f;
            float size = .68f + .20f * depth;
            float opacity = Math.min(1f, CombatCueSettings.STAFF * alpha) * (.77f + .21f * depth);
            float radius = 24f * size;
            sb.setColor(.08f, .50f, 1f, opacity * .78f);
            sb.draw(ImageMaster.GLOW_SPARK, x(px,py) - radius*scale, y(px,py) - radius*scale,
                    2f*radius*scale, 2f*radius*scale);
            musicNote(sb, px, py, size, opacity, i % 2 == 0);
        }
    }

    private static void musicNote(SpriteBatch sb,float px,float py,float size,float alpha,boolean doubleFlag) {
        float edge=Color.toFloatBits(.008f,.035f,.21f,alpha);
        float mid=Color.toFloatBits(.06f,.64f,1f,alpha);
        float white=Color.toFloatBits(.83f,.97f,1f,alpha);
        for(int layer=0;layer<2;layer++) {
            float w=(layer==0?4.1f:2.35f)*size;
            float color=layer==0?edge:white;
            stroke(sb,px+6*size,py,px+7*size,py+30*size,w,w,color,color);
            stroke(sb,px+7*size,py+30*size,px+17*size,py+23*size,w,w*1.4f,color,color);
            stroke(sb,px+17*size,py+23*size,px+15*size,py+14*size,w*1.4f,0,color,color);
            if(doubleFlag)stroke(sb,px+7*size,py+21*size,px+17*size,py+13*size,w,w*.5f,color,color);
        }
        oval(sb,px,py,11*size,7.6f*size,edge);
        oval(sb,px,py+size,8.8f*size,5.5f*size,mid);
        oval(sb,px+size,py+2*size,6*size,3.1f*size,white);
    }

    private static void oval(SpriteBatch sb,float px,float py,float rx,float ry,float color) {
        float prevX=rx, prevY=0;
        for(int i=1;i<=12;i++){
            float phase=TAU*i/12, nextX=rx*MathUtils.cos(phase), nextY=ry*wave(phase);
            vertex(0,px,py,color); vertex(5,px+prevX,py+prevY+prevX*0.28f,color);
            vertex(10,px+nextX,py+nextY+nextX*0.28f,color); vertex(15,px,py,color);
            sb.draw(ImageMaster.WHITE_SQUARE_IMG,vertices,0,20);
            prevX=nextX;prevY=nextY;
        }
    }

    private static float faceStaffY(float u,float time,float cover) {
        return 22+62*u+Math.min(1.4f,cover)*(29*wave(u*TAU-time*2.1f)+13*wave(2*TAU*u+time));
    }

    /** 银光由手套向刀尖拉长，细白核心、冷银碎线和星芒在一击内依次衰减。 */
    public static void glove(SpriteBatch sb,AbstractPlayer player,float progress) {
        if(CombatCueSettings.GLOVE<=0 || progress>=1) return;
        float handScale=player.hb.height/300f, side=player.flipHorizontal?-1:1;
        transform(player.hb.cX+side*38*handScale,player.hb.y+99*handScale,handScale,0);
        float envelope=Math.min(1,progress*12)*(1-progress);
        float span=side*CombatCueSettings.GLOVE*(34+158*Math.min(1,progress*3.2f));
        float white=Color.toFloatBits(1,1,1,envelope);
        float silver=Color.toFloatBits(0.73f,0.80f,0.90f,envelope*0.8f);
        for(int i=0;i<15;i++) {
            float lx=0,ly=0,lw=0,lc=0;
            for(int j=0;j<=20;j++) {
                float u=j/20f, shape=wave(MathUtils.PI*u);
                float strandReach=0.45f+0.55f*(0.5f+0.5f*wave(i*4.71f+1));
                float px=span*u*strandReach,py=4*u+shape*(i-7)*1.45f
                        +wave(30*u+i+progress*14)*shape*(1+i%4)+wave(u*64+i)*shape*1.5f;
                float w=(0.6f+i%4)*shape*envelope;
                float c=i%4==0?white:silver;
                if(j>0) stroke(sb,lx,ly,px,py,lw,w,lc,c);
                lx=px;ly=py;lw=w;lc=c;
            }
        }
        stroke(sb,0,0,span*0.56f,2,2.6f*envelope,0.9f,white,silver);
        stroke(sb,span*0.56f,2,span,3,0.9f,0,silver,white);
        for(int i=0;i<15;i++){
            float u=cycle(progress*1.8f+i*0.618f);
            float px=span*u,py=5*u+(i%2==0?1:-1)*(5+i%5)*wave(MathUtils.PI*u);
            stroke(sb,px,py,px+span*0.034f,py+1,0.2f,1.0f,silver,white);
        }
        for(int i=0;i<4;i++) {
            float at=i/4.3f, px=span*at,py=4*wave(i*2+progress*6);
            float radius=(i==0?21f:9f)*envelope;
            stroke(sb,px-radius,py,px,py,0,1.8f,silver,white);
            stroke(sb,px,py,px+radius,py,1.8f,0,white,silver);
            stroke(sb,px,py-radius,px,py,0,1.5f,silver,white);
            stroke(sb,px,py,px,py+radius,1.5f,0,white,silver);
        }
    }

    public static void pageIcon(SpriteBatch sb, AbstractCard card) {
        if (counterIcon==null) {
            counterIcon=ImageMaster.loadImage("img/effects_Roland/unused-page-cross.png");
            counterIcon.setFilter(Texture.TextureFilter.Linear,Texture.TextureFilter.Linear);
        }
        transform(card.current_x,card.current_y,card.drawScale*Settings.scale,card.angle);
        // 512 卡框内费用球的可见区域为 70 × 67。双剑与它同轴，上缘留 6 像素。
        float w=70*scale, h=67*scale, saved=sb.getPackedColor();
        sb.setColor(1,1,1,card.transparency);
        sb.draw(counterIcon,x(-133,119.5f)-w/2,y(-133,119.5f)-h/2,w/2,h/2,w,h,1,1,
                card.angle,0,0,counterIcon.getWidth(),counterIcon.getHeight(),false,false);
        sb.setColor(saved);
    }

    public static void aura(SpriteBatch sb, AbstractPlayer player, boolean foreground) {
        transform(player.hb.cX,player.hb.y,player.hb.height/300f,0);
        float t=time(), saved=sb.getPackedColor();
        if (!foreground) {
            // 地面烟团先翻高再收向脚踝，大形体始终压在角色身后。
            for (int i=0;i<34;i++) {
                float u=cycle(t*(0.20f+(i%5)*0.015f)+i*0.618f);
                float side=i%2==0?-1:1;
                float px=side*CombatCueSettings.AURA_REACH*((48+(i%9)*26)*(1-0.65f*u)+13*wave(9*u+i));
                float py=-5+u*(48+(i%6)*14)+12*wave(i+u*7);
                cloud(sb,i,px,py,89+54*wave(MathUtils.PI*u),52+59*u,i*37+side*u*65,
                        Math.min(1f,CombatCueSettings.AURA*(0.16f+0.53f*wave(MathUtils.PI*u))));
            }
            for (int i=0;i<21;i++) stream(sb,i,t,false);
            // 长短不一的碎烟斜刺向胸前，两侧的烟卷则从地面向上翻。
            for(int i=0;i<27;i++) {
                float u=cycle(t*(0.32f+(i%4)*0.047f)+i*0.618f), side=i%2==0?-1:1;
                float distance=1-u, reach=CombatCueSettings.AURA_REACH;
                float dx=side*(190+(i%7)*26)*reach, dy=-32+(i%11)*32;
                float xx=dx*distance, yy=112+dy*distance;
                float a=Math.min(1f,0.64f*CombatCueSettings.AURA*wave(MathUtils.PI*u));
                float tail=0.06f+0.07f*wave(i*5.2f)*wave(i*5.2f);
                stroke(sb,xx+dx*tail,yy+dy*tail,xx,yy,0,1.9f,ink(0),ink(a));
                stroke(sb,xx,yy,xx-dx*0.035f,yy-dy*0.035f,1.9f,0,ink(a),ink(0));
            }
        } else {
            // 前景只让细烟掠过脚面，脸和身体动作保持可见。
            for (int i=0;i<9;i++) stream(sb,i,t,true);
        }
        sb.setColor(saved);
    }

    private static void stream(SpriteBatch sb,int i,float t,boolean low) {
        float side=i%2==0?-1:1;
        float phase=cycle(t*(low?0.38f:0.24f)+i*0.618f);
        float reach=CombatCueSettings.AURA_REACH*(low?114+(i%4)*26:250+(i%7)*35);
        float high=low?8+(i%3)*13:20+(i%8)*55;
        float oldX=0,oldY=0,oldWidth=0,oldColor=0;
        for (int j=0;j<=16;j++) {
            float v=j/16f, u=0.57f*phase+0.42f*v, spread=1-u;
            float px=side*(12+spread*spread*reach);
            float flutter=wave(8*u+t*1.6f+i)*wave(MathUtils.PI*u);
            float py=low? 4+spread*high+10*flutter : 120+(high-120)*spread+flutter*(12+(i%3)*8);
            float shape=wave(MathUtils.PI*v);
            float width=(low?3.0f:4.0f+i%5)*shape*spread;
            float a=(low?0.76f:0.47f)*wave(MathUtils.PI*phase)*shape;
            float color=ink(Math.min(1f,Math.max(0,a*CombatCueSettings.AURA)));
            if (j>0) stroke(sb,oldX,oldY,px,py,oldWidth,width,oldColor,color);
            oldX=px; oldY=py; oldWidth=width; oldColor=color;
        }
    }
}
