package roland.echo;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.*;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import java.util.*;
import static com.megacrit.cardcrawl.dungeons.AbstractDungeon.player;
import static roland.echo.Echoes.*;
import static roland.echo.Kind.*;

/** A bounded per-combat texture cache. No GL allocation while inspecting a card twice. */
public final class EchoView {
    private static final Map<String,Texture> images=new HashMap<>();
    private static final List<Unit> fading=new ArrayList<>();
    private static final List<Pulse> effects=new ArrayList<>();
    private static final Color SILVER=new Color(.83f,.89f,.96f,1);
    private static final Color GOLD=new Color(1f,.82f,.48f,1);
    private static final Color RED=new Color(1f,.41f,.37f,1);
    private static float time, shortOnEnergy, linkedAt, waltz;
    private static Texture image(String path) {
        Texture t=images.get(path);
        if (t==null) {
            t=new Texture(Gdx.files.internal(path));
            t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            images.put(path,t);
        }
        return t;
    }
    private static Texture art(String key) { return image("img/echo/"+key+".png"); }
    public static void clear() {
        for (Texture texture:images.values()) texture.dispose();
        images.clear();
        EchoMist.clear();
        SmokeFog.clear();
        fading.clear();
        effects.clear();
        time=shortOnEnergy=waltz=0; linkedAt=-1;
    }
    static void fade(Unit u) { u.play(Motion.FADE); fading.add(u); }
    static void insufficient(Unit u) { shortOnEnergy=.65f; }
    static void linkFlash(Unit u) { linkedAt=time; u.play(Motion.REPRISE); }
    static void waltz(Unit u) { waltz=.75f; }
    private static final class Pulse {
        final Unit from; final AbstractCreature to; float age;
        Pulse(Unit from,AbstractCreature to) { this.from=from; this.to=to; }
    }
    public static void mark(AbstractCreature target) { effects.add(new Pulse(null,target)); }
    static void strike(Unit u, AbstractMonster m) { effects.add(new Pulse(u,m)); }
    private static void rect(SpriteBatch b,float x,float y,float w,float h,float shade,float alpha) {
        b.setColor(shade,shade,shade,alpha);
        b.draw(ImageMaster.WHITE_SQUARE_IMG,x,y,w,h);
    }
    private static void line(SpriteBatch b,float x,float y,float x2,float y2,float w,float shade,float alpha) {
        float dx=x2-x,dy=y2-y;
        b.setColor(shade,shade,shade,alpha);
        b.draw(ImageMaster.WHITE_SQUARE_IMG,x,y,0,0,(float)Math.sqrt(dx*dx+dy*dy),w,1,1,
                MathUtils.atan2(dy,dx)*MathUtils.radiansToDegrees,0,0,1,1,false,false);
    }
    private static void fog(SpriteBatch b,float x,float y,float radius,boolean white,float alpha,int i) {
        float shade=white?1f:0f;
        TextureRegion r=i%3==0?ImageMaster.SMOKE_1:i%3==1?ImageMaster.SMOKE_2:ImageMaster.SMOKE_3;
        b.setColor(shade,shade,shade,alpha);
        b.draw(r,x-radius,y-radius,radius,radius,2*radius,2*radius,1,1,time*27+i*81);
    }
    private static final GlyphLayout measure=new GlyphLayout();
    private static float fit(BitmapFont font, String title, float preferred, float width) {
        measure.setText(font,title);
        return Math.min(preferred,width*font.getData().scaleX/Math.max(1f,measure.width));
    }
    private static void label(SpriteBatch b,String title,float x,float y,Color color,float size,float width) {
        b.setColor(Color.WHITE);
        BitmapFont font=FontHelper.cardTitleFont;
        float oldX=font.getData().scaleX, oldY=font.getData().scaleY;
        try {
            font.getData().setScale(fit(font,title,size,width));
            FontHelper.renderFontCentered(b,font,title,x,y,color);
        } finally { font.getData().setScale(oldX,oldY); }
    }
    static void title(SpriteBatch b, AbstractCard card) {
        BitmapFont font=FontHelper.cardTitleFont;
        float oldX=font.getData().scaleX, oldY=font.getData().scaleY;
        float f=Settings.scale*card.drawScale;
        String name=Pages.title(card.name);
        Color ink=(card.upgraded ? Settings.GREEN_TEXT_COLOR : Settings.CREAM_COLOR).cpy();
        ink.a=card.transparency;
        try {
            font.getData().setScale(fit(font,name,.90f*card.drawScale,197*f));
            FontHelper.renderRotatedText(b,font,name,card.current_x,card.current_y,10*f,175*f,card.angle,true,ink);
        } finally { font.getData().setScale(oldX,oldY); }
    }
    static void render(SpriteBatch b) {
        if (!patches.CombatCuePatches.inCombat() || AbstractDungeon.getCurrRoom().isBattleOver ||
            vfx.FuriosoSequence.hides(player)) return;
        // 罗兰背后的大幅墨焰先铺底，避免它遮住安洁莉卡和其他残像。
        if (player instanceof characters.Roland && !player.isDead && !player.isDying
                && ((characters.Roland)player).hasFuriosoInHand()) {
            vfx.CombatCueRenderer.aura(b,player,false);
        }
        Echoes state=current();
        if (state==null && effects.isEmpty() && fading.isEmpty()) return;
        float dt=Math.min(.05f,Gdx.graphics.getDeltaTime()), s=Settings.scale;
        time+=dt;
        shortOnEnergy-=dt; waltz-=dt;
        Color old=b.getColor().cpy();
        try {
            if (state!=null) {
                int n=state.units.size(), i=0;
                float flip=player.flipHorizontal?-1:1;
                float room=(flip>0?player.drawX:Settings.WIDTH-player.drawX)/s;
                int cols=Math.min(n,MathUtils.clamp((int)((room-112)/164),2,4));
                int rows=cols==0?0:(n+cols-1)/cols;
                float first=cols==1?220:182;
                float gap=MathUtils.clamp((room-first-120)/Math.max(1,cols-1),158,200);
                float fit=cols==0?1:Math.min(1,room/(first+(cols-1)*gap+90));
                // Keep the usual one or two allies at full height. Fit overflow rows under the HUD.
                if (rows>1) {
                    float available=(Settings.HEIGHT-player.drawY)/s-285;
                    fit=Math.min(fit,Math.max(.4f,available/(EchoArt.HEIGHT+92+264*(rows-1))));
                }
                for (Unit u:state.units) {
                    u.scale=s*fit;
                    int col=i%cols, row=i/cols;
                    float pos=player.drawX-flip*(first+col*gap)*u.scale;
                    u.x=MathUtils.clamp(pos,80*u.scale,Settings.WIDTH-80*u.scale);
                    u.y=player.drawY+(56+(col&1)*56+row*264)*u.scale;
                    if (u.kind!=WHITE) {
                        if (u.bond>0) tether(b,u,s);
                        actor(b,u,dt);
                    }
                    i++;
                }
                // 不改变队形和结算顺序。白色残像最后画，黑烟不会蹿到白裙前面。
                Unit white=state.find(WHITE);
                if (white!=null) {
                    if (white.bond>0 || time-linkedAt<.42f) tether(b,white,s);
                    actor(b,white,dt);
                }
            }
            for (Iterator<Unit> it=fading.iterator();it.hasNext();) {
                Unit u=it.next(); actor(b,u,dt);
                if (u.time>=.48f) it.remove();
            }
            for (Iterator<Pulse> it=effects.iterator(); it.hasNext();) {
                Pulse e=it.next(); e.age+=dt;
                if (e.age>.36f || e.to.hb==null) { it.remove(); continue; }
                float x=e.to.hb.cX,y=e.to.hb.cY,r=e.age/.36f;
                if (e.from==null) {
                    float size=(114+56*(1-r)*(1-r))*s;
                    b.setColor(1,1,1,1-r*r);
                    b.draw(art("mark"),x-size/2,y-size/2,size,size);
                } else {
                    boolean white=e.from.kind==WHITE;
                    float sign=white?-1:1;
                    float len=100*s*(1+r);
                    float t=x-len*sign, h=y-len*.68f;
                    line(b,t,h,x+len*sign,y+len*.68f,10*s*(1-r),white?.08f:1,.6f*(1-r));
                    line(b,t,h,x+len*sign,y+len*.68f,5*s*(1-r),white?1:.02f,1-r*r);
                    for (int i=0;i<6;i++) fog(b,x+sign*(i-3)*r*61*s,y+(i-3)*r*44*s,40*s,white,.5f*(1-r),i);
                }
            }
        } finally { b.setColor(old); }
    }
    static void overlay(SpriteBatch b) {
        if (!patches.CombatCuePatches.inCombat() || AbstractDungeon.getCurrRoom().isBattleOver ||
                vfx.FuriosoSequence.hides(player)) return;
        Echoes state=current();
        if (state==null) return;
        float old=b.getPackedColor();
        for (Unit u:state.units) status(b,u,state);
        Unit white=state.find(WHITE);
        if (white!=null) preview(b,state,white);
        b.setColor(old);
    }
    private static void tether(SpriteBatch b,Unit u,float s) {
        float x=player.drawX,y=player.drawY+125*s;
        for (int i=1;i<=24;i++) {
            float t=i/24f;
            float xx=MathUtils.lerp(player.drawX,u.x,t), yy=MathUtils.lerp(player.drawY+125*s,u.y+.46f*EchoArt.HEIGHT*u.scale,t);
            yy+=MathUtils.sin(t*MathUtils.PI)*s*(-18+8*MathUtils.sin(time*4+t*10));
            boolean white=u.kind==WHITE && t<.52f;
            float shade=white?1f:0f;
            line(b,x,y,xx,yy,s*5,1-shade,.45f);
            line(b,x,y,xx,yy,s*3,shade,.93f);
            fog(b,xx,yy,16*s,white,.48f,i);
            x=xx; y=yy;
        }
        if (u.kind==WHITE && time-linkedAt<.42f) {
            float t=(time-linkedAt)/.42f;
            fog(b,x+(player.drawX-x)*t,y+55*s*t,42*s,true,1-t,0);
        }
    }
    // World-space opacity follows the body, not the bounds of the weapon's trail.
    private static final float[] silhouette=new float[20];
    private static void sprite(SpriteBatch b, Texture tex,float left,float bottom,float w,float h,
                               float foot,float height,boolean flip,float tint,float opacity,boolean bright) {
        float u=flip?1:0;
        for (int i=0;i<4;i++) {
            boolean right=i>=2, top=i==1 || i==2;
            int p=i*5;
            float y=bottom+(top?h:0);
            float level=(y-foot)/height;
            float a=opacity*(bright ? MathUtils.clamp(.31f+.39f*level,.22f,.74f)
                    : MathUtils.clamp(.42f+.46f*level,.30f,.91f));
            silhouette[p]=left+(right?w:0);
            silhouette[p+1]=y;
            silhouette[p+2]=Color.toFloatBits(tint,tint,tint,a);
            silhouette[p+3]=right?1-u:u;
            silhouette[p+4]=top?0:1;
        }
        b.draw(tex,silhouette,0,20);
    }
    private static void actor(SpriteBatch b,Unit u,float dt) {
        u.time+=dt;
        boolean bright=u.kind==WHITE;
        float shade=bright?1f:0f;
        float t=Math.min(1,u.time/.42f), s=u.scale, x=u.x,y=u.y;
        float alpha=u.motion==Motion.ARRIVE?t:u.motion==Motion.FADE?1-t:1;
        float bounce=MathUtils.sin(t*MathUtils.PI);
        if (t>=1 && u.motion!=Motion.FADE && u.motion!=Motion.READY) u.play(Motion.READY);
        float dir=player.flipHorizontal?-1:1;
        boolean attack=u.motion==Motion.ATTACK;
        if (attack) {
            float step=t<.36f ? MathUtils.sin(t/.36f*MathUtils.PI*.5f)
                    : t<.55f ? 1 : (1+MathUtils.cos((t-.55f)/.45f*MathUtils.PI))*.5f;
            x+=dir*s*81*step;
            y+=s*7*bounce;
        }
        if (u.motion==Motion.ARRIVE) x-=dir*s*41*(1-t)*(1-t);
        if (u.motion==Motion.GUARD) x-=dir*14*s*bounce;
        if (u.motion==Motion.REPRISE) y+=26*s*bounce;
        y+=MathUtils.sin(time*2.8f+u.kind.ordinal())*3*s;
        float height=EchoArt.HEIGHT*s;
        boolean flip=dir>0;
        if (bright) {
            for (int i=0;i<15;i++) {
                float q=(i*.37f+time*.73f)%1;
                float px=x+height*.30f*MathUtils.cos(i*9+q);
                fog(b,px,y+q*height*.93f,(.20f+q*.13f)*height,true,.22f*alpha*(1-q*.8f),i);
            }
        }
        else EchoMist.draw(b,x,y,1.55f*height,1.36f*height,flip,false,.32f,.80f*alpha);
        EchoArt frame=EchoArt.frame(u,t);
        Texture tex=image(frame.path);
        int sw=tex.getWidth(), sh=tex.getHeight();
        float k=s*frame.scale, w=sw*k, h=sh*k;
        float left=x-(flip?sw-frame.footX:frame.footX)*k;
        float bottom=y-(sh-frame.footY)*k;
        if (attack && t<.60f) for(int j=1;j<=3;j++) {
            b.setColor(shade,shade,shade,.09f*alpha*(1-t/.60f));
            b.draw(tex,left-dir*j*16*s*bounce,bottom,0,0,w,h,1,1,0,0,0,sw,sh,flip,false);
        }
        // 黑雾中的服装和人物一起压暗，出招的瞬间稍微提亮刀光。
        float tint=bright ? 1f : .11f+(attack?.06f*bounce:0);
        float shimmer=.96f+.04f*MathUtils.sin(time*2.8f+u.kind.ordinal());
        sprite(b,tex,left,bottom,w,h,y,height,flip,tint,alpha*shimmer,bright);
        if (bright) {
            for (int i=0;i<9;i++) {
                float q=(i*.71f+time*.95f)%1;
                fog(b,x+height*.32f*MathUtils.sin(i+q*1.5f),y+q*height*.24f,height*.19f,true,.29f*alpha*(1-q),i);
            }
        }
        else EchoMist.draw(b,x,y,1.55f*height,1.36f*height,flip,true,.32f,alpha);
    }
    private static void status(SpriteBatch b, Unit u,Echoes s) {
        float f=u.scale,w=150*f,x=u.x,y=u.y-14*f;
        rect(b,x-w/2,y-16*f,w,32*f,.035f,.84f);
        rect(b,x-w/2,y-16*f,w,1.5f*f,.9f,.78f);
        String name=u.kind==VIOLET?stance(u.stance)+(u.chosen?" ×2":""):u.kind.name;
        if (u.bond>0) name+=" ×"+u.bond;
        label(b,name,x,y,u.bond>0?GOLD:SILVER,.78f*f/Settings.scale,w-10*f);
        if (Math.abs(InputHelper.mX-x)>w/2 || InputHelper.mY<y-16*f || InputHelper.mY>u.y+EchoArt.HEIGHT*f || player.isDraggingCard) return;
        String body=u.kind.tip;
        if (u.kind==VIOLET) body+=" NL "+stanceDesc(u.stance);
        if (u.kind==ORLANDO) body+=" NL "+(OrlandoSave.Run.used.get(player)?text("免死已用","Death ward spent"):text("免死可用","Death ward ready"));
        if (u.kind==WHITE) body+=" NL "+text("剩余能量 ","Energy ")+u.energy+"/4";
        if (u.bond>0) body+=" NL "+text("漆黑之束 ","Black Bond ")+u.bond;
        if (s.repeats>1) body+=" NL "+text("常驻效果 ×2","Passives x2");
        TipHelper.renderGenericTip(x+86*f,Math.min(Settings.HEIGHT-120*Settings.scale,u.y+(EchoArt.HEIGHT+75)*f),u.kind.name,body);
    }
    private static Pages.Plan peek(Echoes s) {
        if (s==null || player.hoveredCard==null || !player.hand.contains(player.hoveredCard) || Settings.hideCards) return null;
        return Pages.plan(s,player.hoveredCard);
    }
    private static void preview(SpriteBatch b,Echoes s, Unit u) {
        Pages.Plan p=peek(s);
        float f=Settings.scale;
        float py=Math.min(u.y+EchoArt.HEIGHT*u.scale+102*f,Settings.HEIGHT-178*f);
        if (waltz>0) { tile(b,u.x,py,art("Roland3Phase_CrossAtk"),text("纯白圆舞曲","White Waltz"),true); return; }
        if (p==null || p.pages.isEmpty()) return;
        int n=p.pages.size();
        for (int i=0;i<n;i++) {
            String id=p.pages.get(i);
            AbstractCard c=p.joint ? player.hoveredCard : CardLibrary.getCard(id);
            String label=p.joint?Pages.title(c.name):c.name;
            Texture tex=id.equals("Durandal_Roland")?image("img/cards_Roland/Durandal.png"):image(Pages.art(id));
            float half=(76+(n-1)*77.5f)*f;
            float px=MathUtils.clamp(u.x,half+8*f,Settings.WIDTH-half-8*f)+(i-(n-1)*.5f)*155*f;
            tile(b,px,py,tex,label,p.joint);
            rect(b,px-72*f,py+34*f,30*f,30*f,.02f,.92f);
            label(b,Integer.toString(Pages.cost(id)),px-57*f,py+49*f,GOLD,.75f,26*f);
        }
    }
    private static void tile(SpriteBatch b,float x,float y,Texture tex,String name,boolean bond) {
        float f=Settings.scale;
        rect(b,x-76*f,y-71*f,152*f,142*f,1,.93f);
        rect(b,x-73*f,y-68*f,146*f,136*f,.015f,1);
        b.setColor(Color.WHITE);
        b.draw(tex,x-70*f,y-38*f,140*f,104*f);
        label(b,name,x,y-52*f,bond?GOLD:SILVER,.7f,140*f);
    }
    public static void meter(SpriteBatch b,float x,float y) {
        if (!patches.CombatCuePatches.inCombat() || AbstractDungeon.getCurrRoom().isBattleOver) return;
        Echoes s=current();
        Unit u=s==null ? null : s.find(WHITE);
        if (u==null) return;
        Pages.Plan p=peek(s);
        boolean low=shortOnEnergy>0 || p!=null && p.pages.isEmpty();
        Color old=b.getColor().cpy();
        float f=Settings.scale;
        y+=128*f;
        x=Math.max(92*f,x);
        rect(b,x-77*f,y-30*f,154*f,66*f,.035f,.88f);
        label(b,text("安洁莉卡 ","Angelica ")+u.energy+"/4",x,y+15*f,SILVER,.78f,143*f);
        for(int i=0;i<4;i++) {
            float xx=x+(i-1.5f)*32*f;
            boolean preview=p!=null && i>=u.energy-p.spent;
            float a=preview?.62f+.3f*MathUtils.cos(time*8):.94f;
            if (i<u.energy) fog(b,xx,y-12*f,26*f,true,a*.57f,i);
            rect(b,xx-13*f,y-18*f,26*f,10*f,i<u.energy?1:.29f,a);
        }
        if (low) label(b,text("能量不足","Not enough Energy"),x,y+53*f,RED,.72f,151*f);
        b.setColor(old);
    }
}
