package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.BufferUtils;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;
import java.nio.Buffer;
import java.nio.IntBuffer;
import static vfx.SlashInk.*;

/** 澜·舞。横线始终贯穿视口。只在开裂时取一次战场，两岸沿同一条线反向滑动。 */
public final class BlueDanceEffect extends AbstractGameEffect {
    private static final float OPEN_AT=.105f, SPLIT_AT=.31f, HOLD=.30f, RETURN=.425f;
    private static final float CLOSE_AT=SPLIT_AT+HOLD, END=CLOSE_AT+RETURN;
    private static final int BLUE=0x468cff;
    private static Texture field;
    private static BlueDanceEffect active;
    private static final IntBuffer viewport=BufferUtils.newIntBuffer(16);
    private final Matrix4 matrix=new Matrix4();
    private final float[] vertices=new float[20];
    private final AbstractRoom room;
    private final float rate=BattleAnimationTiming.playbackRate();
    private final float line,side,playerX,guard;
    private boolean sampled;
    private int vw,vh;
    private float left,width,px,py,seam;

    public BlueDanceEffect() {
        room=AbstractDungeon.getCurrRoom();
        side=AbstractDungeon.player.flipHorizontal ? -1 : 1;
        playerX=AbstractDungeon.player.drawX;
        duration=startingDuration=END;
        float low=0, high=Settings.HEIGHT, sum=0, nearest=Float.MAX_VALUE;
        int count=0;
        for (AbstractMonster m:room.monsters.monsters) {
            if (m.isDeadOrEscaped() || m.halfDead) continue;
            float margin=m.hb.height*.14f;
            low=Math.max(low,m.hb.y+margin);
            high=Math.min(high,m.hb.y+m.hb.height-margin);
            float dx=(m.hb.cX-playerX)*side;
            if (dx>0) nearest=Math.min(nearest,dx-.5f*m.hb.width);
            sum+=m.hb.cY;count++;
        }
        // 保护范围连同攻击姿势最远端的蓝色落地墨迹，近身目标优先。
        guard=MathUtils.clamp(nearest-108*Settings.scale,0,356*Settings.scale);
        line=count==0?Settings.HEIGHT*.45f:low<=high?MathUtils.clamp(sum/count,low,high):(low+high)/2;
    }

    public static void clear() {
        if (active!=null) active.isDone=true;
        active=null;
        if (field!=null) field.dispose();
        field=null;
    }

    @Override public void update() {
        if (isDone) return;
        duration-=Gdx.graphics.getDeltaTime()*rate;
        if (duration<=0 || AbstractDungeon.currMapNode==null || AbstractDungeon.getCurrRoom()!=room) {
            isDone=true;
            if (active==this) active=null;
        }
    }

    @Override public void render(SpriteBatch b) {
        if (!isDone && !AbstractDungeon.isScreenUp && AbstractDungeon.currMapNode!=null && AbstractDungeon.getCurrRoom()==room)
            renderAt(b,END-duration);
    }
    @Override public void dispose() { if (active==this) active=null; }

    private boolean take(SpriteBatch b) {
        if (active!=null && active!=this) active.isDone=true;
        active=this;
        ((Buffer)viewport).clear();
        Gdx.gl.glGetIntegerv(GL20.GL_VIEWPORT,viewport);
        vw=viewport.get(2);vh=viewport.get(3);
        matrix.set(b.getProjectionMatrix()).mul(b.getTransformMatrix());
        px=matrix.val[Matrix4.M00]*vw*.5f;
        py=matrix.val[Matrix4.M11]*vh*.5f;
        if (px<=0 || py<=0 || vw<2 || vh<2) return false;
        left=-(1+matrix.val[Matrix4.M03])*vw*.5f/px;
        width=vw/px;
        seam=(1+matrix.val[Matrix4.M13])*vh*.5f+line*py;
        if (seam<=1 || seam>=vh-1) return false;
        b.flush();
        if (field==null || field.getWidth()!=vw || field.getHeight()!=vh) {
            if (field!=null) field.dispose();
            // 战场已经完成颜色混合，保留缓冲区的透明度会把原位置的角色再叠一次。
            field=new Texture(vw,vh,Pixmap.Format.RGB888);
            field.setFilter(Texture.TextureFilter.Linear,Texture.TextureFilter.Linear);
        }
        field.bind();
        Gdx.gl.glCopyTexSubImage2D(GL20.GL_TEXTURE_2D,0,0,0,viewport.get(0),viewport.get(1),vw,vh);
        return true;
    }

    // 整张画面沿切口一分为二。每一半刚性平移，纹理坐标不变，避免建筑和人物变形。
    private void point(int k,float u,float row,int sign,float open,float scale) {
        // 只在施术者身旁淡出取景，保留其挥镰和收势。
        float across=(left+width*u-playerX)*side;
        float mask=ease((across-guard)/(108*scale));
        float shift=sign*open;
        float sourceY=seam+row*((sign>0?vh:0)-seam);
        vertices[k]=left+width*u+side*shift*Math.min(76*scale,width*.058f);
        vertices[k+1]=line+(sourceY-seam)/py+shift*9*scale;
        vertices[k+2]=rgba(0xffffff,mask*ease(open/.065f));
        vertices[k+3]=u;
        vertices[k+4]=sourceY/vh;
    }
    private void banks(SpriteBatch b,float open,float scale) {
        if (open<=0 || !sampled || field==null || active!=this) return;
        b.setColor(.008f,.022f,.068f,ease(open/.12f));
        b.draw(ImageMaster.WHITE_SQUARE_IMG,left,line-10*scale*open,width,20*scale*open);
        // 背向施术者的一侧露出紧贴画面边缘的暗色负形。
        float gap=Math.min(76*scale,width*.058f)*open;
        b.draw(ImageMaster.WHITE_SQUARE_IMG,side>0?left+width-gap:left,line-seam/py,gap,seam/py);
        for (int sign=-1;sign<=1;sign+=2) {
            for(int i=0;i<24;i++) {
                float a=i/24f,z=(i+1)/24f;
                point(0,a,0,sign,open,scale);
                point(5,a,1,sign,open,scale);
                point(10,z,1,sign,open,scale);
                point(15,z,0,sign,open,scale);
                b.draw(field,vertices,0,20);
            }
        }
    }

    /** 线宽的爆发先于场景错位。无论是收束还是闪光，左右端点都不动。 */
    public void renderAt(SpriteBatch b,float t) {
        if (t<0 || t>=END || isDone) return;
        float s=Settings.scale;
        if (active!=this) sampled=take(b);
        float span=width>0 ? width : Settings.WIDTH;
        float mid=left+span/2;
        float old=b.getPackedColor();
        float burst=ease((t-.066f)/.056f);
        // 复原只压缩法线方向。到最后一个像素才用覆盖率抗锯齿，横向始终占满视口。
        float close=1-ease((t-CLOSE_AT)/RETURN);
        float open=out((t-OPEN_AT)/(SPLIT_AT-OPEN_AT))*close;
        float hot=burst*(1-out((t-.128f)/.27f));
        float size=(2.3f+burst*5+hot*27)*s*close;
        float pixel=py>0?1f/py:1f;
        float fade=unit(size/pixel);
        try {
            banks(b,open,s);
            if (fade<=0) return;
            // 恒长白刃，蓝色薄边和上下两道分离的折射线。
            for (int i=6;i>=1;i--) {
                float h=size*(1+i*.80f);
                b.setColor(.12f,.39f,1f,(.034f+.13f/i)*fade);
                b.draw(ImageMaster.WHITE_SQUARE_IMG,left,line-h/2,span,h);
            }
            for (int sign=-1;sign<=1;sign+=2) {
                float y=line+sign*size*.64f;
                float rim=2.5f*s*close;
                b.setColor(.53f,.84f,1f,fade*close);
                b.draw(ImageMaster.WHITE_SQUARE_IMG,left,y-rim/2,span,rim);
                for (int j=0;j<12;j++) {
                    float u=(j+.5f)/12f;
                    float offset=sign*(size*.84f+(4+j%4*3)*s*close);
                    float pos=left+span*u+side*sign*open*39*s;
                    stroke(b,pos-68*s,line+offset,pos+92*s,line+offset,(1+j%3)*s*close,ICE,burst*fade*.85f);
                }
            }
            b.setColor(.96f,1,1,fade);
            float core=Math.max(pixel,size);
            b.draw(ImageMaster.WHITE_SQUARE_IMG,left,line-core/2,span,core);
            float q=unit((t-.077f)/.265f);
            float glint=mid+side*(q-.5f)*span;
            flash(b,glint,line,206*s,0,MathUtils.sin(q*MathUtils.PI),ICE);
            for (int j=0;j<room.monsters.monsters.size();j++) {
                AbstractMonster m=room.monsters.monsters.get(j);
                if (m.halfDead || m.isDeadOrEscaped() || m.isEscaping) continue;
                float x=m.hb.cX;
                flash(b,x,line,(88+50*hot)*s,6*side,hot,ICE);
                flecks(b,x,line,s,(t-OPEN_AT)/.46f,0,11+j,14,ICE);
            }
        } finally { b.setColor(old); }
    }
}
