package qa;
import basemod.*;
import basemod.interfaces.PostInitializeSubscriber;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.actions.*;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.*;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.monsters.*;
import com.megacrit.cardcrawl.monsters.exordium.Cultist;
import com.megacrit.cardcrawl.rooms.*;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;
import characters.*;
import powers.*;
import vfx.*;
import java.lang.reflect.*;
import java.util.*;
import roland.echo.*;
import com.megacrit.cardcrawl.cards.*;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;
@SpireInitializer public class EchoQA implements PostInitializeSubscriber {
 public static void initialize(){BaseMod.subscribe(new EchoQA());}
 AbstractPlayer p; AbstractMonster a,b; BattlePortraitMotion motion; SpriteBatch batch;
 int tests=0; void require(boolean ok,String msg){if(!ok){errors++;System.out.println("ASSERT_FAIL "+msg);return;}System.out.println("CHECK "+(++tests)+" "+msg);}
 void setup(AbstractPlayer player,boolean fast) throws Exception {
        Settings.FAST_MODE=fast; p=player;
        AbstractDungeon.currMapNode=new MapRoomNode(0,0);MonsterRoom room=new MonsterRoom();AbstractDungeon.currMapNode.setRoom(room);room.phase=AbstractRoom.RoomPhase.COMBAT;
        AbstractDungeon.actionManager=new GameActionManager();AbstractDungeon.player=p;AbstractDungeon.overlayMenu=new OverlayMenu(p);
        p.drawX=350;p.drawY=150;p.hb.move(350,300);p.maxHealth=p.currentHealth=100;p.currentBlock=0;
        a=new Cultist(100,0,false);b=new Cultist(450,0,false);
        for(AbstractMonster e:new AbstractMonster[]{a,b}){e.currentHealth=e.maxHealth=200;}
        room.monsters=new MonsterGroup(new AbstractMonster[]{a,b});a.init();a.createIntent();b.init();b.createIntent();
        CounterAttackEffect.resetForCombat();AbstractDungeon.effectsQueue.clear();
        Field f=(player instanceof Roland ? Roland.class : Algaria.class).getDeclaredField("portrait");f.setAccessible(true);motion=(BattlePortraitMotion)f.get(p);
        draw();
    }
    void draw(){batch.begin();try{p.render(batch);}finally{batch.end();}}

 void reset()throws Exception{ Echoes.endBattle();setup(new Roland("QA"),true);p.endTurnQueued=true;p.relics.clear();for(int i=0;i<14;i++)p.drawPile.addToBottom(new cards.Defend_Roland());a.currentHealth=b.currentHealth=a.maxHealth=b.maxHealth=1000;}
 int count(com.megacrit.cardcrawl.core.AbstractCreature c,String id){return c.hasPower(id)?c.getPower(id).amount:0;}
 void play(String name){play(name,8);}
 void play(String name,int energy){
    AbstractCard card=CardLibrary.getCopy(name.replace("+","")+"_Roland");
    if(name.endsWith("+"))card.upgrade();
    p.hand.addToHand(card);EnergyPanel.totalCount=energy;
    GameActionManager q=AbstractDungeon.actionManager;
    q.addCardQueueItem(new CardQueueItem(card,card.target==AbstractCard.CardTarget.ENEMY?a:null));
    drain();
    System.out.println("PLAY "+name+" hp="+a.currentHealth+" block="+p.currentBlock+" energy="+EnergyPanel.totalCount+" dur="+count(p,Durandal.POWER_ID));
 }
 void drain(){
    GameActionManager q=AbstractDungeon.actionManager;
    for(int i=0;i<1900;i++){
     motion.advance(1f/60); AbstractDungeon.effectList.clear(); AbstractDungeon.getCurrRoom().souls.update();q.update();
     if(q.cardQueue.isEmpty()&&q.currentAction==null&&q.actions.isEmpty())return;
    }
    throw new AssertionError("bad queue "+q.currentAction);
 }
 void render(){
    AbstractCard card=new cards.LuoJi_Roland();
    p.hand.addToHand(card);p.hoveredCard=card;card.current_x=650;card.current_y=220; card.drawScale=.8f;
    com.badlogic.gdx.graphics.glutils.FrameBuffer photo=new com.badlogic.gdx.graphics.glutils.FrameBuffer(com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888,960,540,false);
    photo.begin();batch.setProjectionMatrix(new com.badlogic.gdx.math.Matrix4().setToOrtho2D(0,0,960,540));
    Settings.hideCards=false;card.transparency=1f;
    for(int i=0;i<40;i++){
     Gdx.gl.glClearColor(.29f,.28f,.30f,1);Gdx.gl.glClear(com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT);
     batch.begin();try {p.render(batch); EchoView.meter(batch,96,90);card.render(batch);}finally {batch.end();}
    }
    com.badlogic.gdx.graphics.Pixmap pixels=new com.badlogic.gdx.graphics.Pixmap(960,540,com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
    pixels.getPixels().put(com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels(0,0,960,540,true));photo.end();photo.dispose();
    com.badlogic.gdx.graphics.PixmapIO.writePNG(Gdx.files.local("shot.png"),pixels);pixels.dispose();
    require(!card.name.startsWith("联合-")&&!card.name.startsWith("Unity-"),"render restores title");
    System.out.println("LINES "+card.cardID+" "+card.description.size());
    p.hoveredCard=null;p.hand.removeCard(card);
 }
 void sizes()throws Exception{
    reset();play("LookBackDarkSlient");play("DarkPower");
    Echoes s=Echoes.current();
    Echoes.Unit white=s.find(Kind.WHITE);
    white.play(Echoes.Motion.READY);
    Field h=Class.forName("roland.echo.EchoArt").getDeclaredField("HEIGHT");h.setAccessible(true);
    float height=h.getFloat(null);
    draw();
    require(Math.abs(height*white.scale-310*Settings.scale)<1,"same standing height as Roland");
    Echoes.Unit black=new Echoes.Unit(Kind.ORLANDO);
    black.play(Echoes.Motion.READY);s.units.add(black);
    AbstractCard page=new cards.LuoJi_Roland();
    p.hand.addToHand(page);p.hoveredCard=page;
    int w=960,hh=540;
    com.badlogic.gdx.graphics.glutils.FrameBuffer photo=new com.badlogic.gdx.graphics.glutils.FrameBuffer(com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888,w,hh,false);
    com.badlogic.gdx.math.Matrix4 old=batch.getProjectionMatrix().cpy();
    photo.begin();batch.setProjectionMatrix(new com.badlogic.gdx.math.Matrix4().setToOrtho2D(0,0,w,hh));
    Gdx.gl.glClearColor(.29f,.28f,.30f,1);Gdx.gl.glClear(com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT);
    batch.begin();try{p.render(batch);EchoView.meter(batch,96,90);}finally{batch.end();}
    capture(photo,w,hh,"echo-pair.png");
    Echoes.Unit yujin=new Echoes.Unit(Kind.SHI);
    yujin.play(Echoes.Motion.READY);s.units.set(1,yujin);
    photo=new com.badlogic.gdx.graphics.glutils.FrameBuffer(com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888,w,hh,false);
    photo.begin();
    Gdx.gl.glClearColor(.29f,.28f,.30f,1);Gdx.gl.glClear(com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT);
    batch.begin();try{p.render(batch);EchoView.meter(batch,96,90);}finally{batch.end();}
    capture(photo,w,hh,"echo-yujin.png");
    s.units.set(1,black);
    batch.setProjectionMatrix(old);
    require(white.x-black.x>150*Settings.scale && white.scale==Settings.scale && black.scale==Settings.scale,
        "two full-size allies and distinct status bars");
    p.flipHorizontal=true;p.drawX=Settings.WIDTH-350;draw();
    require(white.x>p.drawX && black.x-white.x>150*Settings.scale && black.x<Settings.WIDTH-75*black.scale,"mirrored formation");
    p.flipHorizontal=false;p.drawX=350;p.hoveredCard=null;
 }
 void gallery()throws Exception{
    reset();
    Method actor=EchoView.class.getDeclaredMethod("actor",SpriteBatch.class,Echoes.Unit.class,float.class);
    actor.setAccessible(true);
    Method label=EchoView.class.getDeclaredMethod("label",SpriteBatch.class,String.class,float.class,float.class,
        com.badlogic.gdx.graphics.Color.class,float.class,float.class);
    label.setAccessible(true);
    Field cache=EchoView.class.getDeclaredField("images");cache.setAccessible(true);
    int w=1920,h=1440;
    com.badlogic.gdx.graphics.glutils.FrameBuffer photo=new com.badlogic.gdx.graphics.glutils.FrameBuffer(com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888,w,h,false);
    com.badlogic.gdx.math.Matrix4 old=batch.getProjectionMatrix().cpy();
    photo.begin();
    batch.setProjectionMatrix(new com.badlogic.gdx.math.Matrix4().setToOrtho2D(0,0,w,h));
    Gdx.gl.glClearColor(.165f,.16f,.19f,1);Gdx.gl.glClear(com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT);
    com.badlogic.gdx.graphics.Color pale=new com.badlogic.gdx.graphics.Color(.98f,.86f,.66f,1f);
    com.badlogic.gdx.graphics.Color silver=new com.badlogic.gdx.graphics.Color(.82f,.85f,.92f,1f);
    Kind[] cast={Kind.WHITE,Kind.ORLANDO,Kind.FINN,Kind.ZWEI,Kind.DAWN,Kind.SHI,Kind.LIU,Kind.OLIVIER,Kind.BLUE,Kind.VIOLET,Kind.VIOLET,Kind.VIOLET,Kind.VIOLET,Kind.WHITE};
    Echoes.Motion[] poses={Echoes.Motion.READY,Echoes.Motion.ARRIVE,Echoes.Motion.ATTACK,Echoes.Motion.GUARD};
    String[] titles={"待机","移动","攻击","防御"};
    String[] pages={"LuoJi","ALS","LunPan","BeechTrees"};
    float[] points={223,408,623,855};
    Set<String> seen=new HashSet<>();
    for(int i=0;i<cast.length;i++){
        Echoes.Unit u=new Echoes.Unit(cast[i]);u.stance=i>=9 && i<=12 ? i-9:0;
        int x=i/7*960,y=1392-(1+i%7)*196;
        batch.begin();
        try{
            batch.setColor(.29f,.285f,.32f,1);
            batch.draw(com.megacrit.cardcrawl.helpers.ImageMaster.WHITE_SQUARE_IMG,x+9,y+4,942,186);
            String title=i==13?"协同书页":u.kind==Kind.VIOLET?Kind.stance(u.stance)+"架势":u.kind.name;
            label.invoke(null,batch,title,x+80f,y+98f,pale,1.1f,124f);
            for(int j=0;j<4;j++){
                if(i%7==0)label.invoke(null,batch,titles[j],x+points[j],1415f,silver,1.1f,130f);
                u.x=x+points[j];u.y=y+46;
                u.scale=i==13?.254f:.339f;
                if(i==5 && j==2){u.scale=.287f;u.y=y+61;}
                if(j==2 && (i==9 || i==12)){u.scale=.259f;u.y=y+54;}
                u.play(poses[j]);u.time=.19f;
                if(i==13){u.playPage(pages[j]+"_Roland");u.time=.19f;u.x-=21;u.y+=12;}
                else if(j==2)u.x-=81*u.scale;
                if(j==1 && i!=13){u.x+=4;u.time=.215f;}
                actor.invoke(null,batch,u,0f);
                if(i==13) label.invoke(null,batch,CardLibrary.getCard(pages[j]+"_Roland").name,x+points[j],y+20f,silver,.8f,144f);
            }
        }finally{batch.end();}
        if(i==2||i==5||i==1){
            u.play(Echoes.Motion.ATTACK);
            batch.begin();try{u.x=-2000;actor.invoke(null,batch,u,.04f);}finally{batch.end();}
        }
        for(Object key:((Map<?,?>)cache.get(null)).keySet())seen.add((String)key);
        EchoView.clear();
    }
    capture(photo,w,h,"echo-actions.png");
    w=1470;h=316;
    photo=new com.badlogic.gdx.graphics.glutils.FrameBuffer(com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888,w,h,false);
    photo.begin();batch.setProjectionMatrix(new com.badlogic.gdx.math.Matrix4().setToOrtho2D(0,0,w,h));
    Gdx.gl.glClearColor(.24f,.24f,.27f,1);Gdx.gl.glClear(com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT);
    Echoes.Unit yujin=new Echoes.Unit(Kind.SHI);
    Echoes.Motion[] motions={Echoes.Motion.READY,Echoes.Motion.ARRIVE,Echoes.Motion.GUARD,Echoes.Motion.ATTACK,
                             Echoes.Motion.ATTACK,Echoes.Motion.REPRISE,Echoes.Motion.REPRISE};
    String[] captions={"待机","移动","防御","起势","斩击","举刀","重现"};
    float[] ages={0,.215f,.2f,.08f,.19f,.08f,.21f};
    batch.begin();
    try{
        for(int j=0;j<motions.length;j++){
            yujin.play(motions[j]);yujin.scale=.46f;yujin.time=ages[j];yujin.y=114;
            yujin.x=105+210*j-(motions[j]==Echoes.Motion.ATTACK?36:0);
            actor.invoke(null,batch,yujin,0f);
            label.invoke(null,batch,captions[j],105f+210*j,288f,pale,1.12f,162f);
        }
    }finally{batch.end();}
    capture(photo,w,h,"yujin-actions.png");
    for(Object key:((Map<?,?>)cache.get(null)).keySet())seen.add((String)key);
    require(seen.stream().filter(k->k.startsWith("img/echo/sd/yujin/Yujin_")).count()==7 &&
        seen.stream().noneMatch(k->k.contains("shi_fixer/")),"seven Yujin poses replace generic Shi");
    require(seen.size()==61,"all 61 action sprites loaded");
    EchoView.clear();
    w=1480;h=740;
    photo=new com.badlogic.gdx.graphics.glutils.FrameBuffer(com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888,w,h,false);
    photo.begin();batch.setProjectionMatrix(new com.badlogic.gdx.math.Matrix4().setToOrtho2D(0,0,w,h));
    Gdx.gl.glClearColor(.19f,.18f,.21f,1);Gdx.gl.glClear(com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT);
    String[] names={"Pipe","Trail","HiddenBlade","SmokeJet","DeepBreath","Boundary","Waltz"};
    batch.begin();
    try{
       for(int i=0;i<names.length;i++){
          String id=names[i]+"_Roland";
          AbstractCard c=CardLibrary.getCopy(id);
          c.current_x=185+370*(i%4)+(i<4?0:185);c.current_y=i<4?552:188;
          c.drawScale=.76f/Settings.scale;c.transparency=1;c.render(batch);
          System.out.println("LINES "+c.cardID+" "+c.description.size());
          require(c.portrait!=null && c.portrait.getRegionWidth()==250 && c.portrait.getRegionHeight()==190
                  && Gdx.files.internal("img/cards_Roland/"+id+"_p.png").exists(),id+" portrait");
       }
    }finally{batch.end();}
    capture(photo,w,h,"echo-cards.png");
    batch.setProjectionMatrix(old);
 }
 void capture(com.badlogic.gdx.graphics.glutils.FrameBuffer photo,int w,int h,String file){
    com.badlogic.gdx.graphics.Pixmap pixels=new com.badlogic.gdx.graphics.Pixmap(w,h,com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
    pixels.getPixels().put(com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels(0,0,w,h,true));photo.end();photo.dispose();
    com.badlogic.gdx.graphics.PixmapIO.writePNG(Gdx.files.local(file),pixels);pixels.dispose();
 }
 static class SmokeBatch extends SpriteBatch {
    int puffs;
    boolean bodyDrawn,fogBeforeBody;
    final Field fog;
    SmokeBatch()throws Exception{
        fog=Class.forName("roland.echo.SmokeFog").getDeclaredField("mist");fog.setAccessible(true);
    }
    @Override public void draw(Texture tex,float[] vertices,int start,int length) {
        bodyDrawn=true;
        super.draw(tex,vertices,start,length);
    }
    @Override public void draw(Texture tex,float x,float y,float ox,float oy,float w,float h,float sx,float sy,
                               float angle,int u,int v,int sw,int sh,boolean fx,boolean fy){
        try {
            if(tex==fog.get(null)){
                puffs++;
                if(!bodyDrawn)fogBeforeBody=true;
            }
        }catch(IllegalAccessException e){throw new AssertionError(e);}
        super.draw(tex,x,y,ox,oy,w,h,sx,sy,angle,u,v,sw,sh,fx,fy);
    }
 }
 Field ink(String name)throws Exception{
    Field f=EchoMist.class.getDeclaredField(name);f.setAccessible(true);return f;
 }
 com.badlogic.gdx.graphics.glutils.FrameBuffer startPhoto(int w,int h){
    com.badlogic.gdx.graphics.glutils.FrameBuffer photo=new com.badlogic.gdx.graphics.glutils.FrameBuffer(com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888,w,h,false);
    photo.begin();batch.setProjectionMatrix(new com.badlogic.gdx.math.Matrix4().setToOrtho2D(0,0,w,h));
    Gdx.gl.glClearColor(.29f,.28f,.30f,1);Gdx.gl.glClear(com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT);
    return photo;
 }
 // 隔离测试可选录像。默认跳过，不依赖系统安装的编码器。
 void smokeClip(Smoke smoke,Method label)throws Exception{
    String encoder=System.getProperty("echoqa.ffmpeg");
    if(encoder==null)return;
    final int w=1024,h=360,fps=24;
    Process ff=new ProcessBuilder(encoder,"-v","error","-nostdin","-threads","1","-filter_threads","1",
        "-f","rawvideo","-pix_fmt","rgba","-s",w+"x"+h,"-framerate",Integer.toString(fps),"-i","pipe:0",
        "-an","-c:v","libx264","-pix_fmt","yuv420p","-preset","veryfast","-crf","16","-threads","1",
        "-movflags","+faststart","-y","smoke-motion.mp4").redirectError(ProcessBuilder.Redirect.INHERIT).start();
    com.badlogic.gdx.graphics.glutils.FrameBuffer photo=startPhoto(w,h);
    int[] levels={1,5,10,20};
    long start=System.nanoTime();
    try(java.io.OutputStream output=ff.getOutputStream()){
        for(int frame=0;frame<4*fps;frame++){
            long remaining=start+frame*1000000000L/fps-System.nanoTime();
            if(remaining>0)Thread.sleep(remaining/1000000L);
            Gdx.gl.glClear(com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT);
            motion.advance(1f/fps);
            for(int i=0;i<levels.length;i++){
                smoke.amount=levels[i];p.drawX=128+i*256;p.drawY=70;p.hb.move(p.drawX,p.drawY+p.hb.height/2);
                draw();
                batch.begin();try{label.invoke(null,batch,levels[i]+" 层",p.drawX,30f,com.badlogic.gdx.graphics.Color.WHITE,1.1f,155f);}finally{batch.end();}
            }
            output.write(com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels(0,0,w,h,true));
        }
    }finally{photo.end();photo.dispose();}
    if(ff.waitFor()!=0)throw new AssertionError("smoke video");
 }
 void smokeTests()throws Exception{
    for(boolean plus:new boolean[]{false,true}){
        reset();
        play(plus?"MemoryShao+":"MemoryShao");
        int fire=plus?10:6;
        require(count(a,Fire.POWER_ID)==fire && count(b,Fire.POWER_ID)==fire && Echoes.current().find(Kind.LIU)!=null,
                "Liu burns both enemies and summons "+fire);
        require(!scene.CustomScene.active() && !patches.MusicManager.isMusicAndBackgroundChanged(),"no scene or BGM change "+fire);
    }
    actions.ShaoScenceMusicAction oldAction=new actions.ShaoScenceMusicAction();
    oldAction.update();
    require(oldAction.isDone && !scene.CustomScene.active() && !patches.MusicManager.isMusicAndBackgroundChanged()
        && !actlikeit.dungeons.CustomDungeon.tempmusic.containsKey("MY_MUSIC_KEY2"),"Iron Lotus inactive including legacy action");
    reset();
    com.badlogic.gdx.math.Matrix4 old=batch.getProjectionMatrix().cpy();
    int w=960,h=540;
    p.drawX=480;p.drawY=130;p.hb.move(480,280);
    require(ink("texture").get(null)==null,"no ink before Furioso or a shadow");
    p.hand.addToHand(new cards.Furious_Roland());
    com.badlogic.gdx.graphics.glutils.FrameBuffer photo=startPhoto(w,h);
    draw();capture(photo,w,h,"furioso-ready.png");
    Object texture=ink("texture").get(null);
    require(texture!=null && ink("shown").getInt(null)==0,"Furioso uses first ink frame");
    Field tick=ink("lastTick");
    for(int i=1;i<=218;i++){
        tick.setLong(null,-2);
        draw();
        if(ink("texture").get(null)!=texture || ink("shown").getInt(null)!=((i/2)%109))
            throw new AssertionError("ink playback at "+i);
    }
    require(ink("source").get(null)==null && ink("loaded").getInt(null)==109,"109 frames at 30 fps, looped once on one texture");
    play("LookBackDarkSlient");Echoes s=Echoes.current();
    s.find(Kind.WHITE).play(Echoes.Motion.READY);
    Echoes.Unit black=new Echoes.Unit(Kind.SHI);black.play(Echoes.Motion.READY);s.units.add(black);
    p.drawX=430;p.drawY=115;p.hb.move(430,265);
    photo=startPhoto(w,h);
    draw();capture(photo,w,h,"furioso-party.png");
    require(ink("texture").get(null)==texture && ink("shown").getInt(null)==0,"same ink texture and frame across actors");
    reset();
    require(ink("texture").get(null)==null && ink("loaded").getInt(null)==0,"ink cache released between combats");
    SpriteBatch original=batch;
    SmokeBatch sample=new SmokeBatch();batch=sample;
    Method label=EchoView.class.getDeclaredMethod("label",SpriteBatch.class,String.class,float.class,float.class,
        com.badlogic.gdx.graphics.Color.class,float.class,float.class);
    label.setAccessible(true);
    w=1240;h=375;
    photo=startPhoto(w,h);
    int[] levels={0,1,5,10,20};
    Smoke smoke=new Smoke(p,35);
    require(smoke.amount==20,"smoke limited to 20");
    int last=-1;
    for(int i=0;i<levels.length;i++){
        if(i==1)p.powers.add(smoke);
        smoke.amount=levels[i];
        p.drawX=124+248*i;p.drawY=72;p.hb.move(p.drawX,p.drawY+p.hb.height/2);
        sample.puffs=0;sample.bodyDrawn=false;
        draw();
        require(sample.puffs>last && sample.puffs<=27 && (i!=0 || sample.puffs==0),"smoke "+levels[i]+" layers draws "+sample.puffs);
        last=sample.puffs;
        batch.begin();try{label.invoke(null,batch,levels[i]+" 层",p.drawX,32f,com.badlogic.gdx.graphics.Color.WHITE,1.1f,155f);}finally{batch.end();}
    }
    capture(photo,w,h,"smoke-levels.png");
    require(!sample.fogBeforeBody && sample.bodyDrawn,"every smoke curl follows the player sprite");
    smokeClip(smoke,label);
    smoke.amount=40;sample.puffs=0;draw();
    require(last==27 && sample.puffs==last,"foreground fog capped at 20 stacks");
    p.powers.remove(smoke);sample.puffs=0;draw();
    require(sample.puffs==0,"grey smoke removed with power");
    w=780;h=400;photo=startPhoto(w,h);
    com.badlogic.gdx.math.Matrix4 prev=CardCrawlGame.psb.getProjectionMatrix().cpy();
    CardCrawlGame.psb.setProjectionMatrix(sample.getProjectionMatrix());
    int i=0;
    for(AbstractMonster enemy:new AbstractMonster[]{a,b}){
        enemy.drawX=195+i*390;enemy.drawY=84;enemy.hb.move(enemy.drawX,enemy.drawY+enemy.hb.height/2);
        if(i==1)enemy.powers.add(new Smoke(enemy,20));
        sample.puffs=0;batch.begin();try{enemy.render(batch);}finally{batch.end();}
        require(sample.puffs==i*27,"independent monster smoke "+i);
        batch.begin();try{label.invoke(null,batch,(i*20)+" 层",enemy.drawX,32f,com.badlogic.gdx.graphics.Color.WHITE,1.1f,155f);}finally{batch.end();}
        i++;
    }
    capture(photo,w,h,"smoke-enemies.png");
    CardCrawlGame.psb.setProjectionMatrix(prev);
    setup(new Algaria("QA"),true);
    p.powers.add(new Smoke(p,20));
    sample.puffs=0;draw();
    require(sample.puffs==27,"Argalia shares smoke even without echoes");
    AbstractDungeon.getCurrRoom().isBattleOver=true;
    sample.puffs=0;draw();
    require(sample.puffs==0,"no grey smoke after combat");
    Echoes.endBattle();require(sample.fog.get(null)==null,"release shared smoke texture on battle end");
    sample.dispose();batch=original;batch.setProjectionMatrix(old);
 }
 void place(AbstractCreature c,float x,float floor){
    c.drawX=x;c.drawY=floor;c.hb.move(x,floor+c.hb.height/2);
 }
 static class CutProbe extends SpriteBatch {
    float left,span,thickness,gap;
    boolean sawCore;
    @Override public void draw(Texture tex,float x,float y,float width,float height){
        com.badlogic.gdx.graphics.Color c=getColor();
        if(tex==com.megacrit.cardcrawl.helpers.ImageMaster.WHITE_SQUARE_IMG && width>1100 && c.r<.02f && c.b<.09f)gap=height;
        if(tex==com.megacrit.cardcrawl.helpers.ImageMaster.WHITE_SQUARE_IMG && c.r>.94f && c.g>.99f && c.b>.99f){
            left=x;span=width;thickness=height*c.a;sawCore=true;
        }
        super.draw(tex,x,y,width,height);
    }
 }
 void cutDetails()throws Exception{
    reset();
    place(p,238,192);place(a,687,200);
    int w=1152,h=648;
    SpriteBatch normal=batch;
    CutProbe probe=new CutProbe();batch=probe;
    com.badlogic.gdx.math.Matrix4 prev=CardCrawlGame.psb.getProjectionMatrix().cpy();
    com.badlogic.gdx.graphics.glutils.FrameBuffer photo=startPhoto(w,h);
    CardCrawlGame.psb.setProjectionMatrix(batch.getProjectionMatrix());
    BlueDanceEffect dance=new BlueDanceEffect();
    float last=Float.MAX_VALUE;
    boolean full=true,thinner=true;
    int holdFrames=0;
    for(int i=0;i<=62;i++){
        probe.sawCore=false;probe.gap=0;
        batch.begin();
        try {dance.renderAt(batch,i/60f);}finally{batch.end();}
        if(Math.abs(probe.gap-20*Settings.scale)<.0001f)holdFrames++;
        full&=probe.sawCore && Math.abs(probe.left)<.1f && Math.abs(probe.span-w)<.1f;
        if(i>=37){
            thinner&=probe.thickness<=last+.001f;
            last=probe.thickness;
        }
    }
    require(holdFrames==18,"Dance holds full split for 18 frames at 60 fps, observed "+holdFrames);
    require(full,"Dance spans viewport from start through return");
    require(thinner && last<.1f,"Dance closes by thickness to subpixel");
    BlueDanceEffect.clear();
    Texture bg=new Texture(Gdx.files.internal("img/scence/Scence2_Roland.png"));
    bg.setFilter(Texture.TextureFilter.Linear,Texture.TextureFilter.Linear);
    MoAttackEffect mook=new MoAttackEffect(a,false);
    Field scale=MoAttackEffect.class.getDeclaredField("scale");scale.setAccessible(true);
    float expected=1.5f*Math.max(.86f*Settings.scale,Math.min(1.55f*Settings.scale,Math.max(a.hb.width/240f,a.hb.height/213f)));
    require(Math.abs(scale.getFloat(mook)-expected)<.0001f,"Mook single card 150 percent");
    String encoder=System.getProperty("echoqa.cuts");
    Process ff=null;java.io.OutputStream stream=null;
    if(encoder!=null){
        ff=new ProcessBuilder(encoder,"-v","error","-nostdin","-threads","1","-filter_threads","1","-f","rawvideo",
            "-pix_fmt","rgba","-s",w+"x"+h,"-framerate","60","-i","pipe:0","-an","-c:v","libx264","-pix_fmt","yuv420p",
            "-preset","veryfast","-crf","15","-threads","1","-movflags","+faststart","-y","mook-cut.mp4")
            .redirectError(ProcessBuilder.Redirect.INHERIT).start();
        stream=ff.getOutputStream();
    }
    try{
        for(int k=stream==null?30:-22;k<(stream==null?31:77);k++){
            batch.begin();
            try{
                batch.setColor(1,1,1,1);batch.draw(bg,0,0,w,h,106,0,1707,960,false,false);
                batch.setColor(.015f,.03f,.07f,.25f);batch.draw(com.megacrit.cardcrawl.helpers.ImageMaster.WHITE_SQUARE_IMG,0,0,w,h);
                batch.setColor(1,1,1,1);p.render(batch);a.render(batch);
                mook.renderAt(batch,k/60f);
            }finally{batch.end();}
            if(stream!=null)stream.write(com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels(0,0,w,h,true));
        }
        FuriosoSequence seq=new FuriosoSequence(p);
        AbstractDungeon.actionManager.currentAction=seq;seq.update();
        batch.begin();try{seq.renderAt(batch,2.46f);}finally{batch.end();}
        Field f=FuriosoSequence.class.getDeclaredField("mook");f.setAccessible(true);
        require(Math.abs(scale.getFloat(f.get(seq))-expected)<.0001f,"Mook in Furioso 150 percent");
    } finally {
        if(stream!=null)stream.close();
        photo.end();photo.dispose();bg.dispose();
        CardCrawlGame.psb.setProjectionMatrix(prev);batch=normal;probe.dispose();
        if(ff!=null&&ff.waitFor()!=0)throw new AssertionError("Mook video");
    }
 }
 void cutQA()throws Exception{
    for(boolean plus:new boolean[]{false,true}){
        setup(new Algaria("QA"),plus);p.relics.clear();
        AbstractCard dance=new cards.Algaria.BlueDance_Algaria();
        if(plus)dance.upgrade();
        a.powers.add(new Vibrate(a,6));
        dance.applyPowers();
        require(dance.damage==(plus?10:7),"Dance displayed damage "+dance.damage);
        dance.use(p,null);drain();
        require(a.currentHealth==200-dance.damage&&b.currentHealth==200-dance.damage,
                "Dance single hit on both "+dance.damage);
        require(count(a,Vibrate.POWER_ID)==dance.magicNumber && count(b,Vibrate.POWER_ID)==dance.magicNumber,
                "Dance reset and apply "+dance.magicNumber);
    }
    System.out.println("GL before previews "+Gdx.gl.glGetError());
    String encoder=System.getProperty("echoqa.cuts");
    for(boolean blue:new boolean[]{true,false}) {
        for(boolean fast:new boolean[]{false,true}) {
            boolean movie=!fast && encoder!=null;
            Echoes.endBattle();setup(blue?new Algaria("QA"):new Roland("QA"),fast);p.relics.clear();
            AbstractDungeon.effectList.clear();
            p.flipHorizontal=fast;place(p,fast?905:238,192);
            place(a,fast?415:687,200);place(b,fast?180:946,194);
            if(!blue)AbstractDungeon.getCurrRoom().monsters.monsters.remove(b);
            AbstractCard page=new cards.Furious_Roland();
            if(!blue)p.hand.addToHand(page);
            int w=1152,h=648,lead=movie?37:1,total=movie?(blue?123:271):fast?(blue?45:132):(blue?70:210);
            com.badlogic.gdx.math.Matrix4 original=batch.getProjectionMatrix().cpy(),prev=CardCrawlGame.psb.getProjectionMatrix().cpy();
            com.badlogic.gdx.graphics.glutils.FrameBuffer photo=startPhoto(w,h);
            CardCrawlGame.psb.setProjectionMatrix(batch.getProjectionMatrix());
            Texture bg=new Texture(Gdx.files.internal("img/scence/Scence2_Roland.png"));
            bg.setFilter(Texture.TextureFilter.Linear,Texture.TextureFilter.Linear);
            Texture shade=com.megacrit.cardcrawl.helpers.ImageMaster.WHITE_SQUARE_IMG;
            Process ff=null;java.io.OutputStream output=null;
            if(movie){
                ff=new ProcessBuilder(encoder,"-v","error","-nostdin","-threads","1","-filter_threads","1",
                    "-f","rawvideo","-pix_fmt","rgba","-s",w+"x"+h,"-framerate","60","-i","pipe:0",
                    "-an","-c:v","libx264","-pix_fmt","yuv420p","-preset","veryfast","-crf","15","-threads","1",
                    "-movflags","+faststart","-y",blue?"blue-dance.mp4":"furioso-cuts.mp4")
                    .redirectError(ProcessBuilder.Redirect.INHERIT).start();
                output=ff.getOutputStream();
            }
            Field tick=ink("lastTick");
            BlueDanceEffect dance=blue?new BlueDanceEffect():null;
            FuriosoSequence seq=blue?null:new FuriosoSequence(p);
            boolean sampled=false,hidden=false;
            int held=0;
            int glIssue=Gdx.gl.glGetError();
            if(glIssue!=0)System.out.println("PREPARE GL "+glIssue);
            try{
                for(int frame=0;frame<total;frame++){
                    int k=frame-lead;
                    tick.setLong(null,-2);
                    if(k==0) {
                        if(blue)p.useFastAttackAnimation();
                        else {p.hand.removeCard(page);AbstractDungeon.actionManager.currentAction=seq;}
                    }
                    if(k>=0) {
                        if(!blue && !seq.isDone){seq.update();hidden|=FuriosoSequence.hides(p);}
                        if(blue && k>0 && !dance.isDone)dance.update();
                        if(blue?!dance.isDone:!seq.isDone)held++;
                    }
                    motion.advance(1f/60f);
                    Gdx.gl.glClear(com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT);
                    batch.begin();
                    try{
                        batch.setColor(1,1,1,1);
                        batch.draw(bg,0,0,w,h,106,0,1707,960,false,false);
                        batch.setColor(.015f,.03f,.07f,.25f);batch.draw(shade,0,0,w,h);
                        batch.setColor(1,1,1,1);
                        p.render(batch);a.render(batch);if(blue)b.render(batch);
                        if(k>=0){
                            if(blue)dance.render(batch);
                            else if(!seq.isDone)for(AbstractGameEffect fx:AbstractDungeon.effectList)fx.render(batch);
                        }
                    }finally{batch.end();}
                    int error=Gdx.gl.glGetError();
                    if(error!=0){
                        System.out.println("GL at "+k+" "+(blue?"Dance":"Furioso")+" code "+error);
                        glIssue=error;
                    }
                    if(blue && k==8){
                        Field f=BlueDanceEffect.class.getDeclaredField("sampled");f.setAccessible(true);
                        sampled=f.getBoolean(dance);
                    }
                    if(movie)output.write(com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels(0,0,w,h,true));
                    if((blue && k==(fast?12:19))||(!blue && k==(fast?108:181))){
                        com.badlogic.gdx.graphics.Pixmap pixels=new com.badlogic.gdx.graphics.Pixmap(w,h,com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
                        pixels.getPixels().put(com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels(0,0,w,h,true));
                        com.badlogic.gdx.graphics.PixmapIO.writePNG(Gdx.files.local((blue?"blue-dance":"furioso-cuts")+(fast?"-mirror":"")+".png"),pixels);
                        pixels.dispose();
                    }
                }
                require(glIssue==0 && Gdx.gl.glGetError()==0,"GL clean for "+(blue?"Dance":"Furioso")+" fast="+fast);
                if(blue)require(sampled && dance.isDone && Math.abs(held-(fast?38:63))<=1,"Dance captures scene, returns "+held);
                else require(hidden && seq.isDone && !FuriosoSequence.hides(p) && Math.abs(held-(fast?121:202))<=1,
                        "Furioso handoff "+held);
            }finally{
                if(output!=null)output.close();
                photo.end();photo.dispose();bg.dispose();BlueDanceEffect.clear();
                CardCrawlGame.psb.setProjectionMatrix(prev);batch.setProjectionMatrix(original);
                if(ff!=null && ff.waitFor()!=0)throw new AssertionError("cut video");
            }
        }
    }
 }
 int errors=0;
 void cardSheet(String name,boolean plus,String...ids){
    int w=1440,h=((ids.length+3)/4)*460;
    com.badlogic.gdx.math.Matrix4 prev=batch.getProjectionMatrix().cpy();
    com.badlogic.gdx.graphics.glutils.FrameBuffer f=startPhoto(w,h);
    batch.begin();
    try {
        for (int i=0;i<ids.length;i++){
            String id=ids[i];
            AbstractCard c=CardLibrary.getCopy(id.contains("_")||id.startsWith("@")?id.replace("@",""):id+"_Roland");
            if(plus)c.upgrade();
            int y=h-230-460*(i/4);
            int shift=Math.max(0,y-690);
            if(i%4==0)batch.setProjectionMatrix(new com.badlogic.gdx.math.Matrix4().setToOrtho2D(0,-shift,w,h));
            c.current_x=180+360*(i%4);c.current_y=y-shift;
            c.drawScale=1f/Settings.scale;c.transparency=1;c.render(batch);
            System.out.println("PANEL "+id+(plus?"+":"")+" "+c.description.size()+" "+c.keywords);
        }
    }finally{batch.end();}
    capture(f,w,h,name+(plus?"-plus":"")+".png");
    batch.setProjectionMatrix(prev);
 }
 void cardSheets()throws Exception{
    reset();
    cardSheet("frames",false,"@Bash","Mo","@Shrug It Off","Trail","@Inflame","RemnantsPast","BlueDance_Algaria","HiddenBlade");
    for(boolean plus:new boolean[]{false,true}){
        cardSheet("remembrance",plus,"MemoryFinen","MemoryZwei","MemorySun","MemoryDeath","MemoryOlivier","MemoryShao","MemoryPurple","MemoryBlue","LookBackDarkSlient","MemoryOfPianist","RemnantsPast","MemoryWithHer");
        cardSheet("commands",plus,"YardToYard","Cannibalism","Transformation","DecisiveBattle","ToStrong","Boundary","Waltz","DarkPower","WhitePower","ProcessingOfDelegations","FinishWork","Rest");
        cardSheet("smoke-cards",plus,"Pipe","Trail","HiddenBlade","SmokeJet","DeepBreath","Disappear","ArmorDS","Mo");
    }
 }
 void popupSheet()throws Exception {
    int w=2100,h=940;
    com.badlogic.gdx.math.Matrix4 prev=batch.getProjectionMatrix().cpy();
    com.badlogic.gdx.graphics.glutils.FrameBuffer f=startPhoto(w,h);
    Class<?> popup=com.megacrit.cardcrawl.screens.SingleCardViewPopup.class;
    Field img=popup.getDeclaredField("portraitImg");img.setAccessible(true);
    String[] ids={"Mo_Roland","DeepBreath_Roland","RemnantsPast_Roland"};
    boolean projectionOk=true;
    for(int i=0;i<3;i++){
        com.megacrit.cardcrawl.screens.SingleCardViewPopup p=new com.megacrit.cardcrawl.screens.SingleCardViewPopup();
        AbstractCard c=CardLibrary.getCopy(ids[i]);
        c.transparency=1;
        p.open(c);
        Texture tex=(Texture)img.get(p);
        require(tex!=null && tex.getWidth()==500 && tex.getHeight()==380,ids[i]+" inspection art");
        float sw=w*Settings.scale,sh=h*Settings.scale;
        batch.setProjectionMatrix(new com.badlogic.gdx.math.Matrix4().setToOrtho2D(Settings.WIDTH*.5f-Settings.scale*(350+i*700),Settings.HEIGHT*.5f-sh*.5f,sw,sh));
        batch.begin();
        try{
            for(String method:new String[]{"renderCardBack","renderPortrait","renderFrame","renderCardBanner","renderCardTypeText","renderTitle","renderDescriptionCN","renderCost"}){
                float[] view=batch.getProjectionMatrix().getValues().clone();
                Method draw=popup.getDeclaredMethod(method,SpriteBatch.class);draw.setAccessible(true);draw.invoke(p,batch);
                projectionOk&=Arrays.equals(view,batch.getProjectionMatrix().getValues());
            }
        }finally{batch.end();p.close();}
    }
    require(projectionOk,"popup restores projection between illustration, caption and cost");
    capture(f,w,h,"inspection.png");batch.setProjectionMatrix(prev);
 }
 void cardChecks()throws Exception{
    popupSheet();
    boolean named=true,shortText=true,match=true;
    for(Kind kind:Kind.values()){
        AbstractCard card=CardLibrary.getCopy(kind.id);
        for(int j=0;j<2;j++){
            if(j==1)card.upgrade();
            named&=card.keywords.contains("roland:残像") && card.keywords.contains("roland:"+kind.name.toLowerCase(Locale.ROOT));
        }
    }
    require(named,"all ten Echo names and Echo tooltips before/after upgrade");
    String[] ids={"MemoryFinen","MemoryZwei","MemorySun","MemoryDeath","MemoryOlivier","MemoryShao","MemoryPurple","MemoryBlue","LookBackDarkSlient","MemoryOfPianist","RemnantsPast","YardToYard","Cannibalism","Transformation","DecisiveBattle","ToStrong","Boundary","Waltz","MemoryWithHer","ProcessingOfDelegations","FinishWork","ArmorDS","Rest","DarkPower","WhitePower","Pipe","Trail","HiddenBlade","SmokeJet","DeepBreath","Disappear","Mo"};
    for(String id:ids){
        AbstractCard c=CardLibrary.getCopy(id+"_Roland");
        for (int i=0;i<2;i++) {
            if(i==1)c.upgrade();
            if ("Mo".equals(id)) {
                // 墨工坊的触发条件跨两行，检查六行均按指定位置换行。
                String text=c.rawDescription.replace(" NL ","").replace(" ","");
                shortText&=c.description.size()==6 && c.rawDescription.split(" NL ").length==6
                        && text.contains("若上一张牌打出的是技能牌，抽1张牌并获得"+(i==0?"[E]":"[E][E]")+"。")
                        && text.endsWith("花费2层roland:杜兰达尔抽1张。");
            } else shortText&=c.description.size()<=5;
            match&=(c.exhaust==c.keywords.contains("消耗")) && (c.isEthereal==c.keywords.contains("虚无"));
            for(String word:new String[]{"格挡","力量","再生","无实体"})if(c.rawDescription.contains(" "+word+" "))match&=c.keywords.contains(word);
            for(String word:c.rawDescription.split(" "))if(word.startsWith("roland:") && !c.keywords.contains(word.toLowerCase(Locale.ROOT))){
                System.out.println("Missing keyword "+id+" "+word);
                match=false;
            }
        }
    }
    AbstractCard dance=CardLibrary.getCopy("BlueDance_Algaria");
    boolean danceText=dance.description.size()<=4 && dance.keywords.contains("roland:震颤");
    dance.upgrade();
    require(danceText && dance.description.size()<=4 && dance.keywords.contains("roland:震颤"),"Dance before/after upgrade");
    require(shortText,"both ranks of 31 cards fit in five lines and Mook uses six intentional lines");
    require(match,"native and custom keywords match text, Exhaust and Ethereal match flags");
    AbstractCard cmd=CardLibrary.getCopy("DecisiveBattle_Roland");
    cmd.damage=12;
    require(cmd.magicNumber==5,"command base independent of modified attack");
    cmd.upgrade();require(cmd.magicNumber==7 && cmd.baseDamage==7,"upgraded command base");
    AbstractCard mo=CardLibrary.getCopy("Mo_Roland"),blue=CardLibrary.getCopy("BlueDance_Algaria");
    require(mo.portrait.getRegionWidth()==250 && mo.portrait.getRegionHeight()==190 && blue.portrait.getRegionHeight()==190,"small frame geometry");
    require(mo.portrait.getTexture()==mo.makeCopy().portrait.getTexture(),"portrait texture shared by copies");
    require(BaseMod.getSkillBgTexture(mo.color)==BaseMod.getAttackBgTexture(mo.color) && BaseMod.getPowerBgPortraitTexture(mo.color).getWidth()==1024,"aligned Roland plates registered for both sizes");
 }
 void durandalRelic() throws Exception {
    reset();
    relics.Durandal_Relics relic=new relics.Durandal_Relics();
    p.relics.add(relic);
    p.drawPile.addToTop(new cards.Strike_Roland());
    AbstractDungeon.actionManager.addToBottom(new com.megacrit.cardcrawl.actions.common.DrawCardAction(p,5));
    drain();
    require(p.hand.size()==5 && p.hand.group.stream().anyMatch(c->c instanceof cards.Strike_Roland),
            "Durandal relic opening draw with attack");
    for(int i=0;i<3;i++){
        p.hand.applyPowers();
        for(AbstractCard card:p.hand.group)if(card.type==AbstractCard.CardType.ATTACK)card.calculateCardDamage(a);
    }
    require(count(p,Durandal.POWER_ID)==0,"Durandal previews never grant stacks");
    require(!relic.shouldPushMods(null,new cards.Strike_Roland(),Collections.emptyList()),
            "Durandal ignores StSLib preview without DamageInfo");
    require(!relic.shouldPushMods(new DamageInfo(p,20,DamageInfo.DamageType.HP_LOSS),new cards.Strike_Roland(),Collections.emptyList())
         && !relic.shouldPushMods(new DamageInfo(a,20),new cards.Strike_Roland(),Collections.emptyList())
         && !relic.shouldPushMods(new DamageInfo(p,20),new cards.Defend_Roland(),Collections.emptyList()),
            "Durandal excludes HP loss, enemy damage and skills");
    p.powers.add(new com.megacrit.cardcrawl.powers.StrengthPower(p,6));
    a.currentBlock=2;
    play("Strike");
    require(a.currentHealth==990 && count(p,Durandal.POWER_ID)==0,"Durandal exactly 10 unblocked gives no stack");
    a.currentBlock=1;
    play("Strike");
    require(a.currentHealth==979 && count(p,Durandal.POWER_ID)==1,"Durandal 11 unblocked gives one stack");
    a.currentBlock=20;
    play("Strike");
    require(a.currentHealth==979 && count(p,Durandal.POWER_ID)==1,"Durandal full block gives no stack");
    reset();
    p.relics.add(new relics.Durandal_Relics());
    p.powers.add(new com.megacrit.cardcrawl.powers.StrengthPower(p,8));
    play("LuoJi");
    require(a.currentHealth==964 && b.currentHealth==964 && count(p,Durandal.POWER_ID)==6,
            "Durandal counts each of three hits on two targets once");
 }
 void tests()throws Exception {
    durandalRelic();
    try { case0(); } catch(Throwable e){errors++;System.out.println("CASE_FAIL 0");e.printStackTrace(System.out);}
    try { case1(); } catch(Throwable e){errors++;System.out.println("CASE_FAIL 1");e.printStackTrace(System.out);}
    try { case2(); } catch(Throwable e){errors++;System.out.println("CASE_FAIL 2");e.printStackTrace(System.out);}
    try { case3(); } catch(Throwable e){errors++;System.out.println("CASE_FAIL 3");e.printStackTrace(System.out);}
    try { case4(); } catch(Throwable e){errors++;System.out.println("CASE_FAIL 4");e.printStackTrace(System.out);}
    try { case5(); } catch(Throwable e){errors++;System.out.println("CASE_FAIL 5");e.printStackTrace(System.out);}
    try { case6(); } catch(Throwable e){errors++;System.out.println("CASE_FAIL 6");e.printStackTrace(System.out);}
    try{case7();}catch(Throwable e){errors++;System.out.println("CASE_FAIL 7");e.printStackTrace(System.out);}
    try{case8();}catch(Throwable e){errors++;System.out.println("CASE_FAIL 8");e.printStackTrace(System.out);}
    try{case9();}catch(Throwable e){errors++;System.out.println("CASE_FAIL 9");e.printStackTrace(System.out);}
    sizes();
    gallery();
    System.out.println("GL after gallery "+Gdx.gl.glGetError());
    smokeTests();
    cutQA();
    cutDetails();
    cardSheets();
    cardChecks();
    if(errors!=0)throw new AssertionError("failed cases "+errors);
 }
 void case0()throws Exception {
    reset();play("LookBackDarkSlient"); Echoes s=Echoes.current(); Echoes.Unit white=s.find(Kind.WHITE);
    require(white.energy==4 && p.hand.size()==1 && p.hand.group.get(0).costForTurn==0,"free page and four energy");
    play("DarkPower");require(s.whiteBond==1 && white.bond==1,"automatic response");
    render();
    play("LuoJi");require(a.currentHealth==976 && b.currentHealth==976 && white.energy==2 && s.whiteBond==0 && white.bond==0,"joint 6 hits per target");
    require(count(p,DarkSlientCount.POWER_ID)==1,"single page count");
    play("DarkPower");play("LunPan");
    require(white.energy==2 && s.whiteBond==1 && white.bond==1 && a.currentHealth==944,"cannot afford, keeps both bonds");
    play("Strike");require(white.bond==1 && count(p,Durandal.POWER_ID)==0,"normal support has no command bonus");
    play("LuoJi");require(white.energy==0 && s.whiteBond==0,"last joint spends last energy");
    s.atStartOfTurn(); play("LookBackDarkSlient");
    require(s.units.size()==1 && p.hand.group.stream().anyMatch(c->c.cardID.equals("Waltz_Roland")),"same name reprises");
    play("Waltz");require(p.currentBlock==10 && count(p,Durandal.POWER_ID)==10,"waltz pair");
 }
 void case1()throws Exception {
    reset(); play("LookBackDarkSlient"); Echoes s=Echoes.current();Echoes.Unit white=s.find(Kind.WHITE);
    AbstractCard page=new cards.LuoJi_Roland();Pages.Plan plan=Pages.plan(s,page);
    require(!plan.pages.contains(page.cardID)&&plan.pages.equals(Pages.plan(s,page).pages)&&white.energy==4,"stable hover");
    play("LuoJi");require(white.energy==4-plan.spent&&!DarkSlientCount.isUnplayedPage(p,plan.pages.get(0))&&count(p,DarkSlientCount.POWER_ID)==2,"preview executed");
 }
 void case2()throws Exception {
    reset();play("ProcessingOfDelegations");play("ProcessingOfDelegations");
    require(count(a,Hunting.POWER_ID)==2 && a.currentHealth==983 && count(p,Durandal.POWER_ID)==1,"mark stacks after hit");
    play("LuoJi");require(count(p,Durandal.POWER_ID)==7 && a.currentHealth==965,"per-hit mark");
 }
 void case3()throws Exception {
    reset();play("Pipe+",1);play("HiddenBlade",1);
    require(count(p,Smoke.POWER_ID)==0 && count(p,Durandal.POWER_ID)==6,"three smoke fixed six");
    play("Trail");require(p.currentBlock==2,"trail includes its own smoke");
    play("DeepBreath");require(p.currentBlock==13 && count(p,Smoke.POWER_ID)==0,"breath spends smoke");
 }
 void case4()throws Exception {
    reset();play("FinishWork",1);play("FinishWork+",2);require(a.currentHealth==976,"finisher actual energy");
    play("RemnantsPast");play("MemoryFinen");play("MemoryZwei");Echoes s=Echoes.current();
    require(s.units.size()==2,"capacity");play("DecisiveBattle");require(count(p,CounterAttack.POWER_ID)==5 && p.currentBlock==6,"all echoes commanded");
    play("Cannibalism");s.atEndOfTurn(true);drain();require(s.units.isEmpty()&&s.repeats==1,"double and dismiss");
 }
 void case5()throws Exception {
    reset();play("MemoryOfPianist");play("Strike");require(a.currentHealth==988,"orlando outgoing");p.damage(new DamageInfo(a,999,DamageInfo.DamageType.HP_LOSS));
    require(p.currentHealth>0 && new OrlandoSave().onSave(),"lethal prevention");
 }
 void case6()throws Exception {
    reset();AbstractCard ordinary=new cards.Strike_Roland();
    String desc1=ordinary.description.stream().map(x->x.text).collect(java.util.stream.Collectors.joining(""));
    actions.RandomCardCostAction.toggle(ordinary,0); require(ordinary.exhaust,"exhaust add");
    String desc2=ordinary.description.stream().map(x->x.text).collect(java.util.stream.Collectors.joining(""));
    require(!desc1.equals(desc2),"rendered description updated");
    System.out.println("DESC "+desc1+" -> "+desc2);
    actions.RandomCardCostAction.toggle(ordinary,0); require(!ordinary.exhaust,"exhaust remove");
    AbstractCard nativeCard=new cards.DarkPower_Roland(); actions.RandomCardCostAction.toggle(nativeCard,0);require(nativeCard.exhaust,"native exhaust survives");
    for(Kind k:Kind.values()){Echoes.summon(k);drain();draw();}
    require(Echoes.current().units.size()==1,"all ten rendered and replaced");
 }
 void case7()throws Exception{
    reset();play("MemorySun");play("Defend");require(p.currentBlock==6,"dawn block");
    play("Strike");require(count(a,Fire.POWER_ID)==1,"burn target");
    play("MemoryDeath");int old=a.currentHealth;play("Strike");require(old-a.currentHealth==7,"shi damage");
    reset();play("MemoryPurple");old=a.currentHealth;play("Strike");require(old-a.currentHealth==7,"violet slash");
    Echoes.current().atStartOfTurn();play("ProcessingOfDelegations");require(count(a,Hunting.POWER_ID)==2,"pierce mark");
    reset();play("MemoryZwei");play("DarkPower");old=a.currentHealth;play("Strike");require(old-a.currentHealth==11&&count(p,CounterAttack.POWER_ID)==4,"base assist no order effect");
    reset();play("LookBackDarkSlient");play("ProcessingOfDelegations");play("DarkPower");play("LuoJi");require(count(p,Durandal.POWER_ID)==6,"all six hits give durandal");
    reset();play("LookBackDarkSlient");play("Cannibalism");play("LuoJi");require(Echoes.current().find(Kind.WHITE).energy>=0,"shared budget");
 }
 void case8()throws Exception{
    reset();play("LookBackDarkSlient");DarkSlientCount ct=new DarkSlientCount(p);p.powers.add(ct);
    for(String id:new String[]{"OldMan","Mo","Durandal","LangYa","ALS","LunPan","KaLiSiTa"})ct.addPage(id+"_Roland");drain();
    require(Pages.plan(Echoes.current(),new cards.LuoJi_Roland()).pages.get(0).equals("BeechTrees_Roland"),"predict ninth page");play("LuoJi");require(ct.getCount()==0 && p.hand.group.stream().anyMatch(c->c.cardID.equals("Furious_Roland")),"ninth page furioso");
    AbstractCard plain=new cards.Strike_Roland();actions.RandomCardCostAction.toggle(plain,1);actions.RandomCardCostAction.toggle(plain,2);
    require(plain.isEthereal && plain.selfRetain,"pinocchio flags");actions.RandomCardCostAction.toggle(plain,1);actions.RandomCardCostAction.toggle(plain,2);require(!plain.isEthereal&&!plain.selfRetain,"pinocchio cleanup");
 }
 void case9()throws Exception{
    int mid=0,hi=0;for(int i=0;i<100;i++){int n=Echoes.boundaryValue(i,12,false);if(n==44)mid++;if(n==444)hi++;}
    require(mid==37&&hi==16,"boundary 12 prior cards");
    reset(); play("MemoryFinen");play("RemnantsPast",3);require(EnergyPanel.totalCount==2,"finn energy on power");
    play("MemoryZwei");play("RemnantsPast",3);require(EnergyPanel.totalCount==1,"finn once");play("MemoryShao");
    require(count(a,Fire.POWER_ID)==6&&count(b,Fire.POWER_ID)==6,"all burn");
    Echoes.current().atStartOfTurn();drain();require(count(a,Fire.POWER_ID)==9,"liu start");
    reset();play("MemoryDeath");play("MemoryDeath");require(p.hand.group.stream().anyMatch(c->c.cardID.equals("Boundary_Roland")),"boundary in hand");
    reset(); play("MemoryOfPianist");p.powers.add(new Durandal(p,20));play("MemoryOfPianist");require(count(p,"Strength")==5 && count(p,Durandal.POWER_ID)==20,"permanent strength keeps durandal");
    p.currentHealth=75;DamageInfo incoming=new DamageInfo(a,4,DamageInfo.DamageType.NORMAL);
    incoming.applyPowers(a,p);require(incoming.output==8,"orlando incoming intent doubles");
    p.damage(incoming);require(p.currentHealth==67,"orlando damage taken");
    DamageInfo indirect=new DamageInfo(a,4,DamageInfo.DamageType.THORNS);
    indirect.applyPowers(a,p);require(indirect.output==4,"orlando excludes thorns");
    OrlandoSave save=new OrlandoSave();save.onLoad(true);require(save.onSave(),"death ward persists");require(Echoes.current().onLoseHp(1000)==1000,"cannot prevent twice");
    reset();play("Pipe");play("HiddenBlade");require(count(p,Smoke.POWER_ID)==2 && count(p,Durandal.POWER_ID)==0,"no partial smoke spend");
    a.powers.add(new Smoke(a,7));play("SmokeJet");require(count(a,Smoke.POWER_ID)==14,"double smoke");
    play("SmokeJet");require(count(a,Smoke.POWER_ID)==20,"smoke cap");
    reset();play("MemoryZwei");play("Transformation");require(count(p,Durandal.POWER_ID)==10&&Echoes.current().units.size()==0,"convert selected");
    reset();play("MemorySun");play("YardToYard");require(count(a,Fire.POWER_ID)==4 && p.currentBlock==14,"reprise selected");
 }
 @Override public void receivePostInitialize(){try{
    Field dt=Gdx.graphics.getClass().getDeclaredField("deltaTime");dt.setAccessible(true);dt.setFloat(Gdx.graphics,1f/60f);
    AbstractDungeon.aiRng=AbstractDungeon.monsterHpRng=AbstractDungeon.cardRandomRng=AbstractDungeon.miscRng=AbstractDungeon.shuffleRng=new com.megacrit.cardcrawl.random.Random(14L);
    batch=new SpriteBatch();
        Class<?> u=Class.forName("sun.misc.Unsafe");Field instance=u.getDeclaredField("theUnsafe");instance.setAccessible(true);
        CardCrawlGame.dungeon=(AbstractDungeon)u.getMethod("allocateInstance",Class.class).invoke(instance.get(null),com.megacrit.cardcrawl.dungeons.Exordium.class);
    System.out.println("GL at QA entry "+Gdx.gl.glGetError());
    tests(); System.out.println("ECHO_QA_OK "+tests+" "+System.getProperty("java.version"));
 }catch(Throwable e){System.out.println("ECHO_QA_FAIL");e.printStackTrace(System.out);}
 finally{System.out.flush();try{Thread.sleep(650);}catch(Exception e){} Gdx.app.exit();}}
}
