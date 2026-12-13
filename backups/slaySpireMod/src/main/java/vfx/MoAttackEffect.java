package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.BufferUtils;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

import java.nio.Buffer;
import java.nio.IntBuffer;

/** 墨工坊的裂隙只采样目标附近的战场。采样在 GPU 内完成，多个实例可顺序使用同一张工作纹理。 */
public class MoAttackEffect extends AbstractGameEffect {
    public static final float IMPACT = .34f;
    public static final float END = .90f;
    // 先按原有上下限适配体型，再统一放大裂隙、刀线及战场取景范围。
    private static final float MAGNIFICATION = 1.5f;
    private static final int TEXTURE_SIZE = 768;
    // 逆时针排列。相邻三角共用原画的一条切缝。
    private static final float[] X = {146, 106, 26, -90, -148, -119, -35, 78};
    private static final float[] Y = {15, 96, 120, 101, 32, -76, -115, -91};
    private static final float[] ANGLES = {13, -49, 68, -15, 38};
    private static final float[] STARTS = {.205f, .34f, .37f, .405f, .44f};
    private static Texture capture;
    private static final IntBuffer viewport = BufferUtils.newIntBuffer(16);
    private float x, y, scale;
    private float facing = 1f;
    private final float[] vertices = new float[20];
    private final Vector3 corner = new Vector3();
    private final Matrix4 screen = new Matrix4();
    private final float playbackRate = BattleAnimationTiming.playbackRate();
    private float pixelX, pixelY, stepXX, stepXY, stepYX, stepYY;
    private int copyX, copyY, copyWidth, copyHeight;

    public MoAttackEffect(AbstractMonster target) {
        this(target.hb.cX, target.hb.cY, targetScale(target));
    }

    public MoAttackEffect(AbstractMonster target, boolean mirrored) {
        this(target);
        facing = mirrored ? -1f : 1f;
    }

    private static float targetScale(AbstractMonster target) {
        return MAGNIFICATION * MathUtils.clamp(Math.max(target.hb.width/240f, target.hb.height/213f),
                .86f*Settings.scale, 1.55f*Settings.scale);
    }

    public MoAttackEffect(float targetX, float targetY) {
        this(targetX, targetY, MAGNIFICATION * Settings.scale);
    }

    private MoAttackEffect(float x, float y, float scale) {
        this.x=x; this.y=y; this.scale=scale;
        startingDuration=duration=END;
    }

    @Override public void update() {
        duration-=Gdx.graphics.getDeltaTime() * playbackRate;
        isDone=duration<=0f;
    }

    @Override public void render(SpriteBatch sb) {
        if (!isDone) renderAt(sb, END-duration);
    }

    public void renderAt(SpriteBatch sb, float t) {
        drawRift(sb, t, false);
    }

    void renderInFurioso(SpriteBatch sb, AbstractMonster target, float t) {
        x = target.hb.cX;
        y = target.hb.cY;
        scale = targetScale(target);
        drawRift(sb, t, true);
    }

    private void drawRift(SpriteBatch sb, float t, boolean cutWithPose) {
        if (t<0f || t>=END) return;
        float old=sb.getPackedColor();
        try {
            float open = MathUtils.clamp((t-IMPACT)/.062f,0f,1f);
            if (!cutWithPose) open *= MathUtils.clamp((.73f-t)/.22f,0f,1f);
            if (open>0f && captureBattlefield(sb)) fragments(sb,open);
            if (t<.32f) {
                float focus=(1f-t/.32f);
                for(int i=0;i<4;i++){
                    float angle=45f+90*i+16*focus;
                    float reach=12+89*focus*focus;
                    float cx=reach*MathUtils.cosDeg(angle),cy=reach*MathUtils.sinDeg(angle);
                    blade(sb,cx,cy,11+24*focus,angle,1.4f,1f-focus*.75f);
                }
            }
            for(int i=0;i<ANGLES.length;i++){
                float age=t-STARTS[i];
                if(age<0f || (!cutWithPose && age>.39f))continue;
                float extend=Math.min(1f,.065f+age/.065f);
                float opacity=cutWithPose ? 1f : Math.min(1f,(.39f-age)/.23f);
                float offsetX=(i%3-1)*16f,offsetY=(i%2==0?1:-1)*i*4.1f;
                float length=(i==0?418f:313f-i*8f)*extend;
                float width=i==0?10.5f:7.5f;
                if (!cutWithPose) width*=1f-.85f*age/.39f;
                blade(sb,offsetX,offsetY,length,ANGLES[i],width,opacity);
            }
            if(open>0f){
                for(int i=0;i<X.length;i++) {
                    float cx=X[i]*(.68f+open*.57f),cy=Y[i]*(.68f+open*.57f);
                    blade(sb,cx,cy,9+21*open,ANGLES[i%ANGLES.length]+i*18,1.7f*open,open*.82f);
                }
            }
        } finally { sb.setColor(old); }
    }

    // 局部横截面同时构成黑色切口、淡紫折射和很窄的白刃。
    private void blade(SpriteBatch sb,float cx,float cy,float length,float angle,float width,float alpha) {
        float dx=MathUtils.cosDeg(angle),dy=MathUtils.sinDeg(angle);
        bladeLayer(sb,cx,cy,length,dx,dy,width*2.35f,Color.toFloatBits(.16f,.12f,.24f,alpha*.31f));
        bladeLayer(sb,cx,cy,length,dx,dy,width,Color.toFloatBits(.026f,.018f,.046f,alpha*.98f));
        bladeLayer(sb,cx-dy*width*.48f,cy+dx*width*.48f,length*.98f,dx,dy,width*.44f,
                Color.toFloatBits(.71f,.65f,.87f,alpha));
        bladeLayer(sb,cx-dy*width*.54f,cy+dx*width*.54f,length*.99f,dx,dy,width*.20f,
                Color.toFloatBits(1f,.99f,1f,alpha));
    }

    private void bladeLayer(SpriteBatch sb,float cx,float cy,float length,float dx,float dy,float w,float color) {
        float rx=dx*length*.5f,ry=dy*length*.5f;
        vertex(0,cx-rx,cy-ry,color,.5f,.5f);
        vertex(5,cx-dy*w,cy+dx*w,color,.5f,.5f);
        vertex(10,cx+rx,cy+ry,color,.5f,.5f);
        vertex(15,cx+dy*w,cy-dx*w,color,.5f,.5f);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG,vertices,0,20);
    }

    private void vertex(int i,float localX,float localY,float color,float u,float v) {
        vertices[i]=x+localX*scale*facing; vertices[i+1]=y+localY*scale;
        vertices[i+2]=color; vertices[i+3]=u; vertices[i+4]=v;
    }

    private boolean captureBattlefield(SpriteBatch sb) {
        // 独立编译此类时也须使用 Java 8 的 Buffer.clear() 签名。
        ((Buffer) viewport).clear();
        Gdx.gl.glGetIntegerv(GL20.GL_VIEWPORT,viewport);
        int vx=viewport.get(0), vy=viewport.get(1), vw=viewport.get(2), vh=viewport.get(3);
        screen.set(sb.getProjectionMatrix()).mul(sb.getTransformMatrix());
        corner.set(x,y,0).prj(screen);
        pixelX=vx+(corner.x+1f)*vw*.5f; pixelY=vy+(corner.y+1f)*vh*.5f;
        // 正交战斗相机。按两条基向量处理缩放、旋转以及离屏预览的视口。
        float sx=scale*vw*.5f,sy=scale*vh*.5f;
        stepXX=screen.val[Matrix4.M00]*sx*facing; stepYX=screen.val[Matrix4.M01]*sx;
        stepXY=screen.val[Matrix4.M10]*sy*facing; stepYY=screen.val[Matrix4.M11]*sy;
        float halfW=Math.abs(stepXX)*150+Math.abs(stepYX)*122+2;
        float halfH=Math.abs(stepXY)*150+Math.abs(stepYY)*122+2;
        copyX=Math.max(vx,MathUtils.floor(pixelX-halfW));
        copyY=Math.max(vy,MathUtils.floor(pixelY-halfH));
        copyWidth=Math.min(vx+vw,MathUtils.ceil(pixelX+halfW))-copyX;
        copyHeight=Math.min(vy+vh,MathUtils.ceil(pixelY+halfH))-copyY;
        if(copyWidth<=0 || copyHeight<=0)return false;
        int needed=Math.max(TEXTURE_SIZE,Math.max(copyWidth,copyHeight));
        if(capture==null || capture.getWidth()<needed){
            sb.flush();
            if(capture!=null)capture.dispose();
            capture=new Texture(needed,needed,Pixmap.Format.RGBA8888);
            capture.setFilter(Texture.TextureFilter.Linear,Texture.TextureFilter.Linear);
        }
        sb.flush();
        capture.bind();
        Gdx.gl.glCopyTexSubImage2D(GL20.GL_TEXTURE_2D,0,0,0,copyX,copyY,copyWidth,copyHeight);
        return true;
    }

    private void sample(int i,float sourceX,float sourceY,float dx,float dy,float color) {
        float u=MathUtils.clamp(pixelX+stepXX*sourceX+stepYX*sourceY-copyX,.5f,copyWidth-.5f);
        float v=MathUtils.clamp(pixelY+stepXY*sourceX+stepYY*sourceY-copyY,.5f,copyHeight-.5f);
        vertex(i,sourceX+dx,sourceY+dy,color,u/capture.getWidth(),v/capture.getHeight());
    }

    private void fragments(SpriteBatch sb,float open) {
        float shadow=Color.toFloatBits(.023f,.015f,.040f,.94f*open);
        for(int i=0;i<X.length;i++){
            int next=(i+1)%X.length;
            vertex(0,0,0,shadow,.5f,.5f); vertex(5,X[i],Y[i],shadow,.5f,.5f);
            vertex(10,X[next],Y[next],shadow,.5f,.5f); vertex(15,0,0,shadow,.5f,.5f);
            sb.draw(ImageMaster.WHITE_SQUARE_IMG,vertices,0,20);
        }
        for(int i=0;i<X.length;i++){
            int next=(i+1)%X.length;
            float dx=(X[i]+X[next])*.074f*open;
            float dy=(Y[i]+Y[next])*.074f*open;
            // 切面短暂发亮，移开的中心留下真实的黑色负形。
            float color=Color.toFloatBits(1f-.08f*open,1f-.11f*open,1f,1f);
            sample(0,0,0,dx,dy,color);sample(5,X[i],Y[i],dx,dy,color);
            sample(10,X[next],Y[next],dx,dy,color);sample(15,0,0,dx,dy,color);
            sb.draw(capture,vertices,0,20);
        }
        sb.flush();
    }

    @Override public void dispose() { }
}
