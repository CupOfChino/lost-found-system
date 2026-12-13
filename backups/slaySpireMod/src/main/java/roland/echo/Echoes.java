package roland.echo;

import cards.*;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.*;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardBrieflyEffect;
import java.util.*;
import java.util.function.Consumer;
import powers.*;
import vfx.BattleAnimationTiming;
import vfx.DeathLimitEffect;
import static com.megacrit.cardcrawl.dungeons.AbstractDungeon.player;
import static roland.echo.Kind.*;

/** Independent allies live outside MonsterGroup: targeting and enemy AoE cannot touch them. */
public final class Echoes extends AbstractPower {
    public static final String ID_KEY = "roland:Echoes";
    public enum Order { REPRISE, CONVERT, BIND }
    public enum Motion { ARRIVE, READY, ATTACK, GUARD, REPRISE, FADE }
    public static final class Unit {
        public final Kind kind;
        public int bond, energy, stance, extra, trigram = -1;
        public boolean chosen, once;
        public float x, y, scale, time;
        public Motion motion = Motion.ARRIVE;
        String pageId;
        public Unit(Kind kind) {
            this.kind = kind;
            energy = kind == WHITE ? 4 : 0;
        }
        public void play(Motion next) { motion = next; time = 0; pageId = null; }
        public void playPage(String id) { play(Motion.ATTACK); pageId = id; }
    }
    public final List<Unit> units = new ArrayList<>();
    public int repeats = 1, whiteBond, sequence, guard, trigrams;
    private long battleSeed;
    private Echoes() {
        owner = player;
        ID = ID_KEY;
        name = text("旧日残像","Echoes of the Past");
        type = PowerType.BUFF;
        loadRegion("afterImage");
        battleSeed = AbstractDungeon.cardRandomRng.random(0, Integer.MAX_VALUE-1);
        updateDescription();
    }
    public static Echoes current() {
        return player == null ? null : (Echoes)player.getPower(ID_KEY);
    }
    private static Echoes ensure() {
        Echoes state = current();
        if (state == null) {
            state = new Echoes();
            player.powers.add(state);
            Collections.sort(player.powers);
        }
        return state;
    }
    public static void beginBattle() { EchoView.clear(); }
    public static void endBattle() { EchoView.clear(); }
    public long seed() { return battleSeed + 1000003L*sequence; }
    public Unit find(Kind kind) {
        for (Unit u : units) if (u.kind == kind) return u;
        return null;
    }
    public int times(Kind kind) { return find(kind)==null ? 0 : repeats; }
    public int violet(int n) {
        Unit u = find(VIOLET);
        return u == null || u.stance != n ? 0 : repeats * (u.chosen ? 2 : 1);
    }
    static int count(AbstractCreature c, String id) {
        AbstractPower power = c.getPower(id);
        return power == null ? 0 : Math.max(power.amount,0);
    }
    int capacity() { return 1 + count(owner, RemnantsPast.POWER_ID); }
    @Override public void updateDescription() {
        amount = units.size();
        description = text("在场 ","In play ") + amount + "/" + capacity();
        if (whiteBond > 0) description += text(" NL 洁白之束 "," NL Ashen Bond ") + whiteBond;
        if (repeats > 1) description += text(" NL 常驻效果翻倍，回合结束时消散。"," NL Doubled. Dismiss at end of turn.");
        if (guard > 0) description += text(" NL 坤，受到伤害降低 "," NL Earth, reduce damage by ") + guard;
    }
    void changed() {
        updateDescription();
        AbstractDungeon.onModifyPower();
        player.hand.applyPowers();
    }

    static void queue(AbstractGameAction a) { AbstractDungeon.actionManager.addToBottom(a); }
    static void later(Runnable action) {
        queue(new AbstractGameAction() {
            @Override public void update() { isDone = true; action.run(); }
        });
    }
    static void apply(AbstractCreature to, AbstractPower power) {
        queue(new ApplyPowerAction(to,player,power,power.amount));
    }
    public static void buff(AbstractPower power) { apply(player,power); }
    static void block(int n) { queue(new GainBlockAction(player,n)); }
    static void draw(int n) { queue(new DrawCardAction(player,n)); }
    static void gain(int n) { queue(new GainEnergyAction(n)); }
    static void give(AbstractCard c) { queue(new MakeTempCardInHandAction(c,1)); }
    static boolean live(AbstractMonster m) { return m != null && !m.isDeadOrEscaped() && m.currentHealth>0; }
    static void all(Consumer<AbstractMonster> action) {
        for (AbstractMonster m : AbstractDungeon.getMonsters().monsters) if (live(m)) action.accept(m);
    }
    public static void burnAll(int amount) { all(m -> apply(m,new Fire(m,player,amount))); }
    private static void ignite(AbstractMonster m) {
        if (m.getPower(Fire.POWER_ID) instanceof Fire) {
            int hit = ((Fire)m.getPower(Fire.POWER_ID)).tickDamage();
            queue(new DamageAction(m,new DamageInfo(player,hit,DamageInfo.DamageType.THORNS),AttackEffect.FIRE));
        }
    }

    public static void summon(Kind kind) {
        EchoHooks.passive(() -> later(() -> {
            Echoes s = ensure();
            Unit existing = s.find(kind);
            if (existing != null) s.reprise(existing);
            else if (s.units.size() < s.capacity()) s.spawn(kind);
            else s.pick(text("替换为","Replace with ") + kind.name, u -> {
                s.dismiss(u);
                s.spawn(kind);
            });
        }));
    }
    private void spawn(Kind kind) {
        units.add(new Unit(kind));
        changed();
    }
    private void dismiss(Unit u) {
        if (u.kind == WHITE) whiteBond = 0;
        if (units.remove(u)) EchoView.fade(u);
    }
    private void pick(String label, Consumer<Unit> selected) {
        ArrayList<AbstractCard> options = new ArrayList<>();
        for (Unit u : units) {
            String body = label + " NL " + (label.equals(text("重现","Reprise")) ? u.kind.reprise : u.kind.passive);
            options.add(new Choice(u.kind.id,u.kind.name,body,() -> {
                if (units.contains(u)) selected.accept(u);
            }));
        }
        Choice.open(options);
    }
    public static void choose(Order order) {
        later(() -> {
            Echoes s = current();
            if (s == null) return;
            String label = order == Order.REPRISE ? text("重现","Reprise") :
                    order == Order.BIND ? text("漆黑之束","Black Bond") : text("转化","Convert");
            s.pick(label,u -> {
                if (order == Order.REPRISE) s.reprise(u);
                if (order == Order.CONVERT) {
                    s.dismiss(u);
                    buff(new Durandal(player,10));
                }
                if (order == Order.BIND) {
                    u.bond++;
                    u.play(Motion.REPRISE);
                    if (u.kind == WHITE) {
                        s.whiteBond = u.bond;
                        WhitePower_Roland response = new WhitePower_Roland();
                        AbstractDungeon.effectList.add(new ShowCardBrieflyEffect(response));
                        response.use(player,null);
                    }
                }
                s.changed();
            });
        });
    }

    private void reprise(Unit u) {
        u.play(Motion.REPRISE);
        switch (u.kind) {
            case FINN: give(new ToStrong_Roland()); break;
            case ZWEI: block(6); buff(new CounterAttack(player,6)); break;
            case DAWN: burnAll(4); block(8); break;
            case SHI: give(new Boundary_Roland()); break;
            case OLIVIER: for (int i=0;i<4;i++) trigram(i,1); break;
            case LIU: all(Echoes::ignite); break;
            case VIOLET:
                ArrayList<AbstractCard> options = new ArrayList<>();
                for (int i=0;i<4;i++) {
                    final int n=i;
                    options.add(new Choice(u.kind.id,stance(i),stanceDesc(i)+text(" NL 本回合翻倍。"," NL Doubled this turn."),() -> {
                        u.stance=n; u.chosen=true; changed();
                    }));
                }
                Choice.open(options); break;
            case BLUE: u.extra++; break;
            case WHITE: give(new Waltz_Roland()); break;
            case ORLANDO:
                Durandal power=(Durandal)player.getPower(Durandal.POWER_ID);
                if (power != null && power.conversion()>0) buff(new StrengthPower(player,power.conversion()));
                break;
        }
        changed();
    }
    private void trigram(int n, int times) {
        trigrams |= 1<<n;
        switch (n) {
            case 0: buff(new StrengthPower(player,2*times)); buff(new LoseStrengthPower(player,2*times)); break;
            case 1: guard += times; break;
            case 2: gain(times); break;
            case 3: draw(times); break;
        }
    }
    private void opening(int n) {
        Unit u = find(OLIVIER);
        if (u != null) {
            if (u.trigram<0) u.trigram=AbstractDungeon.cardRandomRng.random(3);
            trigram(u.trigram,n);
        }
        if (find(LIU)!=null) burnAll(3*n);
    }
    public static void doubleTurn() {
        later(() -> {
            Echoes s=ensure();
            if (s.repeats>1) return;
            s.repeats=2;
            s.opening(1);
            Unit f=s.find(FINN);
            if (f!=null && f.once) gain(1);
            s.changed();
        });
    }
    @Override public void atStartOfTurn() {
        guard=trigrams=0;
        for (Unit u : units) {
            u.once=u.chosen=false;
            u.extra=0; u.trigram=-1;
            if (u.kind==WHITE) u.energy=4;
            if (u.kind==VIOLET) u.stance=(u.stance+1)%4;
        }
        opening(1);
        changed();
    }
    @Override public void atEndOfTurn(boolean isPlayer) {
        if (!isPlayer) return;
        Unit z=find(ZWEI);
        if (z!=null) {
            z.play(Motion.GUARD);
            block(2*repeats);
            buff(new CounterAttack(player,repeats));
        }
        if (repeats>1) later(() -> {
            for (Unit u : new ArrayList<>(units)) dismiss(u);
            repeats=1;
            changed();
        });
    }
    @Override public float atDamageGive(float value, DamageInfo.DamageType type, AbstractCard c) {
        if (type!=DamageInfo.DamageType.NORMAL) return value;
        return (value+times(SHI)*(2*owner.currentHealth<owner.maxHealth ? 2 : 1))*(1+times(ORLANDO));
    }
    @Override public float atDamageReceive(float value, DamageInfo.DamageType type) {
        return type == DamageInfo.DamageType.NORMAL ? value*(1+times(ORLANDO)) : value;
    }
    @Override public float modifyBlock(float block, AbstractCard c) {
        return (block + times(DAWN))*(1f+.25f*violet(3));
    }
    @Override public int onAttacked(DamageInfo info, int damage) {
        if (info.type==DamageInfo.DamageType.NORMAL && !units.isEmpty())
            for (Unit u:units) u.play(Motion.GUARD);
        return Math.max(0,damage-guard);
    }
    @Override public int onLoseHp(int damage) {
        Unit u=find(ORLANDO);
        if (u!=null && damage>=player.currentHealth && damage>0 && !OrlandoSave.Run.used.get(player)) {
            OrlandoSave.Run.used.set(player,true);
            u.play(Motion.GUARD);
            flash();
            return 0;
        }
        return damage;
    }

    // Follow-up damage is a hit, not another card play.
    static void hit(Unit u, AbstractMonster m, int base) {
        if (!live(m)) return;
        DamageInfo info=new DamageInfo(player,base,DamageInfo.DamageType.NORMAL);
        info.applyPowers(player,m);
        strike(u,m,info);
    }
    static void strike(Unit u, AbstractMonster m, DamageInfo info) {
        later(() -> {
            if (live(m)) {
                u.play(Motion.ATTACK);
                EchoView.strike(u,m);
                AbstractDungeon.actionManager.addToTop(new DamageAction(m, info, AttackEffect.NONE));
            }
        });
    }
    public static void command(AbstractMonster m,int amount) {
        EchoHooks.passive(() -> commandAll(m,amount));
    }
    private static void commandAll(AbstractMonster m,int amount) {
        Echoes s=current();
        if (s==null) return;
        for (Unit u : s.units) {
            int base=amount;
            switch (u.kind) {
                case SHI: base=base*3/2; break;
                case ORLANDO: base*=2; break;
                case OLIVIER:
                    int a=s.tri(0,Geon.POWER_ID), b=s.tri(1,Gon.POWER_ID), c=s.tri(2,Gam.POWER_ID), d=s.tri(3,Ri.POWER_ID);
                    base+=2*a;
                    if (b>0) block(5*b);
                    if (c>0) gain(c);
                    if (d>0) draw(d);
                    break;
                default: break;
            }
            hit(u,m,base);
            switch (u.kind) {
                case FINN: block(2); break;
                case ZWEI: buff(new CounterAttack(player,1)); break;
                case DAWN: apply(m,new Fire(m,player,2)); break;
                case LIU: ignite(m); break;
                case VIOLET: draw(1); break;
                case BLUE: gain(1); break;
                case WHITE: buff(new Durandal(player,4)); break;
                default: break;
            }
        }
    }
    private int tri(int n,String id) { return count(player,id)+((trigrams>>n)&1); }
    public static void whiteWaltz() {
        EchoHooks.passive(Echoes::doWaltz);
    }
    private static void doWaltz() {
        Echoes s=current();
        Unit white=s==null ? null : s.find(WHITE);
        if (white==null) return;
        later(() -> { white.play(Motion.ATTACK); EchoView.waltz(white); });
        all(m -> hit(white,m,10));
        block(10);
    }

    // Called around AbstractCard.use, before UseCardAction moves the card to discard.
    void follow(AbstractCard c,AbstractMonster m,Pages.Plan plan) {
        if (c.type==AbstractCard.CardType.POWER) {
            Unit f=find(FINN);
            if (f!=null && !f.once) {
                f.once=true;
                f.play(Motion.REPRISE);
                gain(repeats);
            }
        }
        if (c.type!=AbstractCard.CardType.ATTACK) return;
        boolean group=c.target==AbstractCard.CardTarget.ALL_ENEMY || c.target==AbstractCard.CardTarget.ALL;
        Unit dawn=find(DAWN), blue=find(BLUE);
        if (dawn!=null) {
            if (group) burnAll(repeats);
            else if (live(m)) apply(m,new Fire(m,player,repeats));
        }
        if (blue!=null) {
            for (int i=0;i<repeats*(1+blue.extra);i++) {
                later(() -> blue.play(Motion.ATTACK));
                queue(new DamageAllEnemiesAction(player,DamageInfo.createDamageMatrix(3,true),DamageInfo.DamageType.THORNS,AttackEffect.SLASH_HORIZONTAL));
            }
        }
        for (Unit u:units) {
            if (u.bond<=0 || (u.kind==WHITE && plan!=null)) continue;
            AbstractMonster target=m;
            if (group) target=AbstractDungeon.getMonsters().getRandomMonster(true);
            if (!live(target)) continue;
            if (u.kind!=WHITE) u.bond--;
            hit(u,target,5);
        }
        if (plan!=null) Pages.execute(this,plan,m);
    }
    void onCardHit(AbstractMonster m, DamageInfo info) {
        if (info.output<=0 || info.type!=DamageInfo.DamageType.NORMAL || info.owner!=player) return;
        int n=violet(0);
        if (n>0) {
            int extra=Math.max(n,info.output*n/10);
            AbstractDungeon.actionManager.addToTop(new DamageAction(m,new DamageInfo(player,extra,DamageInfo.DamageType.THORNS),AttackEffect.SLASH_DIAGONAL));
        }
        n=violet(2);
        if (n>0 && !find(VIOLET).once) {
            find(VIOLET).once=true;
            apply(m,new WeakPower(m,n,false));
        }
    }
    public static void boundary(AbstractPlayer p,AbstractMonster m,AbstractCard card) {
        int played=AbstractDungeon.actionManager.cardsPlayedThisTurn.size();
        if (played>0 && AbstractDungeon.actionManager.cardsPlayedThisTurn.get(played-1)==card) played--;
        int roll=AbstractDungeon.cardRandomRng.random(99);
        int value=boundaryValue(roll,played,p.hasPower(Death_power.POWER_ID));
        int old=card.baseDamage;
        card.baseDamage=value;
        card.calculateCardDamage(m);
        DamageInfo damage=new DamageInfo(p,card.damage,card.damageTypeForTurn);
        card.baseDamage=old;
        if (value==444) queue(new VFXAction(new DeathLimitEffect(m),BattleAnimationTiming.duration(DeathLimitEffect.IMPACT)));
        queue(new DamageAction(m,damage,value==444 ? AttackEffect.NONE : value==44 ? AttackEffect.FIRE : AttackEffect.SLASH_HORIZONTAL));
    }
    public static int boundaryValue(int roll,int played,boolean badge) {
        int bonus=Math.min(35,Math.max(0,played));
        if (roll<4+bonus) return 444;
        if (roll<Math.min(100,(badge?96:29)+2*bonus)) return 44;
        return 4;
    }
    public static void spendSmoke(AbstractPlayer p,int cost,AbstractGameAction effect) {
        later(() -> {
            if (count(p,Smoke.POWER_ID)<cost) return;
            AbstractDungeon.actionManager.addToTop(effect);
            AbstractDungeon.actionManager.addToTop(new ReducePowerAction(p,p,Smoke.POWER_ID,cost));
        });
    }
    public static void doubleSmoke(AbstractMonster m) {
        later(() -> {
            int n=count(m,Smoke.POWER_ID);
            if (live(m) && n>0) AbstractDungeon.actionManager.addToTop(new ApplyPowerAction(m,player,new Smoke(m,n),n));
        });
    }
    public static void trail(AbstractPlayer p) {
        later(() -> {
            int total=count(p,Smoke.POWER_ID);
            for (AbstractMonster m:AbstractDungeon.getMonsters().monsters) if (live(m)) total+=count(m,Smoke.POWER_ID);
            Echoes s=current();
            if (s!=null) total=(int)s.modifyBlock(total,null);
            AbstractDungeon.actionManager.addToTop(new GainBlockAction(p,total));
        });
    }
}
