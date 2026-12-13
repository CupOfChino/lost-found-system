package vfx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.helpers.ImageMaster;

/** 战斗坐标里的墨迹、银锋和辉光。仅供渲染线程调用，不推进任何游戏随机数。 */
final class SlashInk {
    private SlashInk() {}
    static final int BLACK=0x080911, STEEL=0x6c9bb8, ICE=0xc3edff, WHITE=0xfffffe;
    private static final float[] quad=new float[20];
    private static Texture light;

    static float unit(float x) { return MathUtils.clamp(x,0,1); }
    static float ease(float x) { x=unit(x); return x*x*(3-2*x); }
    static float out(float x) { x=1-unit(x); return 1-x*x*x; }
    static float rgba(int color,float a) {
        return Color.toFloatBits((color>>16)/255f,((color>>8)&255)/255f,(color&255)/255f,unit(a));
    }
    private static void put(int i,float x,float y,float c) {
        quad[i]=x; quad[i+1]=y; quad[i+2]=c; quad[i+3]=quad[i+4]=.5f;
    }
    private static void send(SpriteBatch b) { b.draw(ImageMaster.WHITE_SQUARE_IMG,quad,0,20); }

    static void glow(SpriteBatch b,float x,float y,float w,float h,float angle,int rgb,float a) {
        if (a<=.004f || w<=0 || h<=0) return;
        if (light==null) {
            Pixmap p=new Pixmap(96,96,Pixmap.Format.RGBA8888);
            try {
                for (int j=0;j<96;j++) for (int i=0;i<96;i++) {
                    float u=(i-47.5f)/48, v=(j-47.5f)/48;
                    float f=unit(1-(float)Math.sqrt(u*u+v*v));
                    p.drawPixel(i,j,0xffffff00|Math.round(255*f*f*f));
                }
                light=new Texture(p);
                light.setFilter(Texture.TextureFilter.Linear,Texture.TextureFilter.Linear);
            } finally { p.dispose(); }
        }
        float old=b.getPackedColor();
        b.setColor(rgba(rgb,a));
        b.draw(light,x-w/2,y-h/2,w/2,h/2,w,h,1,1,angle,0,0,96,96,false,false);
        b.setColor(old);
    }

    // 从起点到终点的梭形笔触。两尖都收在中心线上。
    static void stroke(SpriteBatch b,float x,float y,float xx,float yy,float thickness,int rgb,float a) {
        if (thickness<=0 || a<=.004f) return;
        float dx=xx-x,dy=yy-y;
        float len=(float)Math.sqrt(dx*dx+dy*dy);
        if (len<.01f) return;
        float nx=-dy*.5f*thickness/len,ny=dx*.5f*thickness/len;
        float cx=(xx+x)*.5f,cy=(yy+y)*.5f,c=rgba(rgb,a);
        put(0,x,y,c);put(5,cx+nx,cy+ny,c);put(10,xx,yy,c);put(15,cx-nx,cy-ny,c);send(b);
    }

    static void flash(SpriteBatch b,float x,float y,float r,float angle,float a,int tint) {
        if (a<=0) return;
        float dx=r*MathUtils.cosDeg(angle),dy=r*MathUtils.sinDeg(angle);
        glow(b,x,y,2.8f*r,1.9f*r,angle,tint,a*.93f);
        glow(b,x,y,2.7f*r,.52f*r,angle,WHITE,a);
        stroke(b,x-dx,y-dy,x+dx,y+dy,.065f*r,WHITE,a);
        stroke(b,x-.48f*dy,y+.48f*dx,x+.48f*dy,y-.48f*dx,.052f*r,WHITE,a);
    }

    // 穿过命中点的曲线。按弧线的法向量切出锥形带，刀根随时间追上刀尖。
    static void sweep(SpriteBatch b,float x,float y,float length,float angle,float bend,
                      float width,float start,float end,int rgb,float alpha) {
        if (end<=start || alpha<.006f || width<=0) return;
        float dx=MathUtils.cosDeg(angle),dy=MathUtils.sinDeg(angle);
        int n=32;
        float ax=0,ay=0,bx=0,by=0,last=0,fx=0,fy=0;
        float transparent=rgba(rgb,0);
        for (int i=0;i<=n;i++) {
            float f=i/(float)n, u=(start+f*(end-start))*2-1;
            float normal=4*bend*u/length;
            float edge=MathUtils.sin(f*MathUtils.PI);
            float r=.5f*width*edge*(.58f+.8f*f)/(float)Math.sqrt(1+normal*normal);
            float cx=x+dx*u*length*.5f-dy*bend*u*u, cy=y+dy*u*length*.5f+dx*bend*u*u;
            float nx=(-dy-dx*normal)*r, ny=(dx-dy*normal)*r;
            float fringe=Math.min(1.25f,width*.45f)*Math.min(1,edge*8)/(float)Math.sqrt(1+normal*normal);
            float ex=(-dy-dx*normal)*fringe,ey=(dx-dy*normal)*fringe;
            float color=rgba(rgb,alpha*(.30f+.70f*edge));
            if (i>0) {
                put(0,ax,ay,last);put(5,bx,by,last);
                put(10,cx+nx,cy+ny,color);put(15,cx-nx,cy-ny,color);send(b);
                // 尖塔的帧缓冲通常没有多重采样，额外一像素透明边避免斜向白刃爬锯齿。
                put(0,bx,by,last);put(5,bx+fx,by+fy,transparent);
                put(10,cx+nx+ex,cy+ny+ey,transparent);put(15,cx+nx,cy+ny,color);send(b);
                put(0,ax-fx,ay-fy,transparent);put(5,ax,ay,last);
                put(10,cx-nx,cy-ny,color);put(15,cx-nx-ex,cy-ny-ey,transparent);send(b);
            }
            fx=ex;fy=ey;
            ax=cx-nx; ay=cy-ny; bx=cx+nx; by=cy+ny; last=color;
        }
    }

    static void flecks(SpriteBatch b,float x,float y,float scale,float t,float angle,int seed,int count,int tint) {
        if (t<0 || t>=1) return;
        for (int j=0;j<count;j++) {
            float key=seed*17.3f+j*2.4f;
            float theta=angle+(j%2==0?180:0)+MathUtils.sin(key)*(16+9*(j%6));
            float v=unit(t*(1+.13f*(j%4)));
            float d=scale*(12+(72+88*(.5f+.5f*MathUtils.cos(key*1.77f)))*out(v));
            float trail=(1-v)*scale*(12+(j%6)*6);
            float ux=MathUtils.cosDeg(theta),uy=MathUtils.sinDeg(theta);
            float px=x+d*ux,py=y+d*uy-v*v*scale*28;
            stroke(b,px-ux*trail,py-uy*trail,px,py,(j%3==0?6:2.8f)*scale*(1-v),
                    j%3==0?BLACK:j%3==1?tint:WHITE,1-v*v);
        }
    }
}
