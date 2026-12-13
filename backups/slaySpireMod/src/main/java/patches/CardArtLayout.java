package patches;

import basemod.BaseMod;
import basemod.ReflectionHacks;
import basemod.abstracts.CustomCard;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import com.evacipated.cardcrawl.modthespire.lib.*;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.screens.SingleCardViewPopup;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.AbstractCard.CardType;
import com.megacrit.cardcrawl.core.Settings;
import roland.patches.AbstractCardEnum;

/** Layout in the card's own coordinates, before the game rotates or scales the entire card. */
public final class CardArtLayout {
    private CardArtLayout() {}

    // 原版中文以卡牌中心上方为起点。只在绘制长文案时缩放，并保持说明框中心不动。
    public static void fitRules(AbstractCard card) {
        if (card.description.size()<5 || !(card instanceof CustomCard)
                || Settings.language!=Settings.GameLanguage.ZHS
                || !owns((CustomCard)card,((CustomCard)card).textureImg)) return;
        float ratio=card.description.size()==5 ? .88f : .78f;
        float dy=(108f*(1-ratio)+3f)*card.drawScale*Settings.scale;
        card.current_x+=MathUtils.sinDeg(card.angle)*dy;
        card.current_y-=MathUtils.cosDeg(card.angle)*dy;
        card.drawScale*=ratio;
    }

    private static boolean owns(CustomCard c, String path) {
        return (c.color == AbstractCardEnum.Roland_COLOR || c.color == AbstractCardEnum.Algaria_COLOR)
                && path != null && path.startsWith("img/cards_Roland/") && path.endsWith(".png")
                && (c.type == CardType.ATTACK || c.type == CardType.SKILL || c.type == CardType.POWER);
    }

    @SpirePatch(clz=CustomCard.class, method="loadCardImage", paramtypez={String.class})
    public static class Face {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(CustomCard __instance, String img) {
            if (!owns(__instance,img)) return SpireReturn.Continue();
            // A choice button can reuse an attack's illustration in a skill frame.
            String key=img+"#roland:"+__instance.type;
            Texture tex=CustomCard.imgMap.get(key);
            if (tex==null) {
                if (!Gdx.files.internal(img).exists()) return SpireReturn.Continue();
                tex=portrait(img,__instance.type,1);
                CustomCard.imgMap.put(key,tex);
            }
            __instance.portrait=new AtlasRegion(tex,0,0,250,190);
            return SpireReturn.Return(null);
        }
    }

    @SpirePatch(clz=CustomCard.class, method="getPortraitImage", paramtypez={})
    public static class Popup {
        @SpirePrefixPatch
        public static SpireReturn<Texture> prefix(CustomCard __instance) {
            String img=__instance.textureImg;
            if (!owns(__instance,img)) return SpireReturn.Continue();
            String large=img.substring(0,img.length()-4)+"_p.png";
            // The popup owns this texture and releases it when it closes.
            if (!Gdx.files.internal(large).exists()) large=img;
            return SpireReturn.Return(portrait(large,__instance.type,2));
        }
    }

    // 单卡查看使用独立的大字体和固定锚点。只调整本模组中文说明的投影，
    // 再还原给费用、卡框与悬停提示。无需改变共享字体的字号或图标位置。
    @SpirePatch(clz=SingleCardViewPopup.class, method="renderDescriptionCN")
    public static class PopupText {
        private static final Matrix4 before=new Matrix4(), fitted=new Matrix4();
        private static boolean active;

        @SpirePrefixPatch
        public static void prefix(SingleCardViewPopup __instance, SpriteBatch sb) {
            if (Settings.language!=Settings.GameLanguage.ZHS) return;
            AbstractCard card=ReflectionHacks.getPrivate(__instance,SingleCardViewPopup.class,"card");
            if (!(card instanceof CustomCard) || !owns((CustomCard)card,((CustomCard)card).textureImg)) return;
            int lines=card.description.size();
            if (lines<4) return;
            float ratio=lines==4 ? .95f : lines==5 ? .86f : .76f;
            float x=Settings.WIDTH*.5f, y=Settings.HEIGHT*.5f-200f*Settings.scale;
            before.set(sb.getProjectionMatrix());
            fitted.set(before).translate(x+8*Settings.scale,y-18*Settings.scale,0)
                    .scale(ratio,ratio,1).translate(-x,-y,0);
            sb.setProjectionMatrix(fitted);
            active=true;
        }

        @SpirePostfixPatch
        public static void postfix(SingleCardViewPopup __instance, SpriteBatch sb) {
            if (active) {
                sb.setProjectionMatrix(before);
                active=false;
            }
        }
    }

    private static Texture upload(Pixmap map) {
        Texture tex=new Texture(map);
        tex.setFilter(Texture.TextureFilter.Linear,Texture.TextureFilter.Linear);
        return tex;
    }

    private static Texture portrait(String file,CardType type,int scale) {
        int w=250*scale,h=190*scale;
        Pixmap src=new Pixmap(Gdx.files.internal(file));
        Pixmap dest=new Pixmap(w,h,Pixmap.Format.RGBA8888);
        Pixmap.Blending old=Pixmap.getBlending();
        try {
            Pixmap.setBlending(Pixmap.Blending.None);
            int sw=src.getWidth(),sh=src.getHeight();
            int cw=Math.min(sw,Math.round(sh*250f/190)),ch=Math.min(sh,Math.round(sw*190f/250));
            dest.drawPixmap(src,(sw-cw)/2,(sh-ch)/2,cw,ch,0,0,w,h);
            // Work in 512 units. Small and inspected portraits have different vertical anchors.
            int top=scale==1?89:93;
            dest.setColor(0);
            for (int i=0;i<w;i++) {
                double x=Math.abs((i+.5)/scale-125);
                double lo=top,hi;
                if (type==CardType.POWER) {
                    double ry=108.5*Math.sqrt(1-x*x/(130*130));
                    double center=scale==1?169:167;
                    lo=center-ry;
                    hi=center+ry;
                } else if (type==CardType.ATTACK) {
                    hi=285-.32*x-(scale==1?0:1.5);
                } else {
                    double corner=Math.max(0,x-106);
                    hi=275-.028*corner*corner-(scale==1?0:1);
                }
                int from=(int)Math.round((lo-top)*scale);
                int to=(int)Math.round((hi-top)*scale);
                if (from>0) dest.drawLine(i,0,i,from-1);
                if (to<h) dest.drawLine(i,to,i,h-1);
            }
            return upload(dest);
        } finally {
            Pixmap.setBlending(old);
            dest.dispose();
            src.dispose();
        }
    }

    // All three Roland backgrounds use the same print. Align the inner panel first,
    // then fit the unequal black borders outside it. Leave the game's drop shadow alone.
    private static Texture plate(String file,int s) {
        Pixmap src=new Pixmap(Gdx.files.internal(file));
        Pixmap dst=new Pixmap(512*s,512*s,Pixmap.Format.RGBA8888);
        Pixmap.Blending old=Pixmap.getBlending();
        try {
            Pixmap.setBlending(Pixmap.Blending.None);
            dst.drawPixmap(src,111*s,46*s,17*s,416*s,107*s,47*s,16*s,418*s);
            dst.drawPixmap(src,128*s,46*s,266*s,416*s,123*s,47*s,266*s,418*s);
            dst.drawPixmap(src,394*s,46*s,11*s,416*s,389*s,47*s,16*s,418*s);
            // Keep the printed crossed blades under the type ribbon, out of the rules text.
            dst.drawPixmap(src,238*s,305*s,46*s,17*s,233*s,289*s,46*s,17*s);
            return upload(dst);
        } finally {
            Pixmap.setBlending(old);
            dst.dispose();
            src.dispose();
        }
    }

    public static void register(String normal,String large) {
        Texture small=plate(normal,1),zoom=plate(large,2);
        BaseMod.saveAttackBgTexture(AbstractCardEnum.Roland_COLOR,small);
        BaseMod.saveSkillBgTexture(AbstractCardEnum.Roland_COLOR,small);
        BaseMod.savePowerBgTexture(AbstractCardEnum.Roland_COLOR,small);
        BaseMod.saveAttackBgPortraitTexture(AbstractCardEnum.Roland_COLOR,zoom);
        BaseMod.saveSkillBgPortraitTexture(AbstractCardEnum.Roland_COLOR,zoom);
        BaseMod.savePowerBgPortraitTexture(AbstractCardEnum.Roland_COLOR,zoom);
    }
}
