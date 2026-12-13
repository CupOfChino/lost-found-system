package roland.echo;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import powers.Smoke;
import static com.megacrit.cardcrawl.dungeons.AbstractDungeon.player;

/** 复用旧版残像的黑雾纹理和卷动轨迹。烟气全部在持有者的身体前面绘制。 */
final class SmokeFog {
    private SmokeFog() {}
    private static Texture mist;

    static void clear() {
        if (mist!=null) {
            mist.dispose();
            mist=null;
        }
    }

    private static float sample(int x,int y) {
        int n=x*374761393+y*668265263;
        n=(n^(n>>>13))*1274126177;
        return ((n^(n>>>16)) & 65535)/65535f;
    }

    private static float noise(float x,float y) {
        int ix=MathUtils.floor(x), iy=MathUtils.floor(y);
        float u=x-ix, v=y-iy;
        u=u*u*(3-2*u);
        v=v*v*(3-2*v);
        return MathUtils.lerp(MathUtils.lerp(sample(ix,iy),sample(ix+1,iy),u),
                MathUtils.lerp(sample(ix,iy+1),sample(ix+1,iy+1),u),v);
    }

    // 中心浓、外缘卷曲。只在首次出现烟气时计算，后续帧只改变位置和透明度。
    private static Texture texture() {
        if (mist!=null) return mist;
        final int size=128;
        Pixmap map=new Pixmap(size,size,Pixmap.Format.RGBA8888);
        try {
            for(int j=0;j<size;j++) for(int i=0;i<size;i++) {
                float x=(i+.5f)*2/size-1, y=(j+.5f)*2/size-1;
                float r=x*x+y*y;
                if (r>=1) continue;
                float a=4*x+2.8f*noise(2*x+9,2*y);
                float b=3*y+2.2f*noise(2*x,2*y+6);
                float roll=.60f*noise(a,b)+.26f*noise(2.4f*a,2.4f*b)+.14f*noise(6*a,6*b);
                float density=MathUtils.clamp(1.2f-1.95f*r+2.6f*(roll-.5f),0f,1f);
                float alpha=density*density*(3-2*density)*(1-r);
                map.drawPixel(i,j,0xffffff00|Math.round(255*alpha));
            }
            mist=new Texture(map);
            mist.setFilter(Texture.TextureFilter.Linear,Texture.TextureFilter.Linear);
            return mist;
        } finally { map.dispose(); }
    }

    static void render(SpriteBatch batch,AbstractCreature c) {
        if (!patches.CombatCuePatches.inCombat() || AbstractDungeon.getCurrRoom().isBattleOver ||
                c.hb==null || c.isDeadOrEscaped() || c.halfDead || c.isDying || c.isEscaping ||
                (c==player && vfx.FuriosoSequence.hides(player))) return;
        AbstractPower smoke=c.getPower(Smoke.POWER_ID);
        if (smoke==null || smoke.amount<=0) return;
        float density=(float)Math.sqrt(Math.min(1f,smoke.amount/(float)Smoke.MAX_STACKS));
        float h=MathUtils.clamp(c.hb.height,110*Settings.scale,420*Settings.scale);
        float phase=c==player ? .346f : .865f;
        float time=vfx.CombatCueRenderer.time();
        float old=batch.getPackedColor();
        // 两组都在角色之后绘制。高处向两边散开，脚边横卷。
        for (int i=0;i<2;i++)
            draw(batch,c.drawX+c.animX,c.drawY+c.animY,h,time,phase,density,i==1);
        batch.setColor(old);
    }

    private static void draw(SpriteBatch batch,float x,float y,float height,
                             float time,float phase,float density,boolean low) {
        Texture tex=texture();
        int count=low?9:18;
        float visible=1+(count-1)*density;
        for(int i=0;i<count && i<visible;i++) {
            float seed=i*.618034f+phase;
            float age=(seed+time*(.29f+.023f*(i%4)))%1f;
            float side=(i&1)==0 ? 1 : -1;
            // 高低、横移和寿命分别取相位，避免左右两列烟柱同步升起。
            float curl=MathUtils.sin(6*age+1.73f*i+phase);
            float lane=MathUtils.sin(2.83f*i+phase*5+age*1.9f);
            float rise=low ? .23f : .86f+.25f*MathUtils.sin(2.16f*i+phase*7);
            float drift=.09f*age*MathUtils.sin(time*1.3f+phase*4+age*4);
            float cx=x+height*(low ? .28f*MathUtils.sin(9*seed+age*3)
                    : (.16f+.12f*age)*lane+.105f*curl+drift);
            float cy=y+height*(.015f+age*rise);
            float w=height*(low?.39f:.58f)*(1+.23f*curl);
            float h=height*(low?.24f:.46f)*(1+.22f*MathUtils.cos(6*age+i));
            float fade=MathUtils.sin(MathUtils.PI*age);
            float alpha=low?.67f*fade:.86f*fade*(1-.30f*age);
            // 灰白雾越过衣服时仍应看得到轮廓和脸部。
            float edge=Math.min(1f,visible-i);
            float opacity=.48f*density*edge*(low ? 1f : 1-MathUtils.clamp((age*rise-.53f)*3,0f,.90f));
            batch.setColor(.73f,.75f,.77f,opacity*alpha);
            batch.draw(tex,cx-w/2,cy-h/2,w/2,h/2,w,h,1,1,side*(102*age+i*47),
                    0,0,tex.getWidth(),tex.getHeight(),side<0,false);
        }
    }
}
