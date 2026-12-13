package roland.echo;

import cards.ResourceBonus;
import com.evacipated.cardcrawl.mod.stslib.actions.common.DamageCallbackAction;
import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.powers.WeakPower;
import java.util.*;
import patches.WheelInterrupt;
import powers.DarkSlientCount;
import static com.megacrit.cardcrawl.dungeons.AbstractDungeon.player;
import static roland.echo.Echoes.*;
import static roland.echo.Kind.*;

public final class Pages {
    private Pages() {}
    private static final String[] IDS = {"Durandal_Roland","OldMan_Roland","Mo_Roland","LangYa_Roland",
        "ALS_Roland","BeechTrees_Roland","LuoJi_Roland","KaLiSiTa_Roland","LunPan_Roland"};
    private static AbstractCard prototype(String id) { return CardLibrary.getCard(id); }
    static String art(String id) {
        return "img/echo/"+id.substring(0,id.indexOf('_'))+".png";
    }
    public static int cost(String id) { return Math.max(1,prototype(id).cost); }
    private static void grant(String id) {
        AbstractCard page=prototype(id).makeCopy();
        page.setCostForTurn(0);
        Echoes.give(page);
    }
    public static void give(boolean upgraded) {
        List<String> candidates=new ArrayList<>(Arrays.asList(IDS));
        if (!upgraded) { grant(candidates.get(AbstractDungeon.cardRandomRng.random(8))); return; }
        ArrayList<AbstractCard> buttons=new ArrayList<>();
        for (int i=0;i<3;i++) {
            String id=candidates.remove(AbstractDungeon.cardRandomRng.random(candidates.size()-1));
            AbstractCard card=prototype(id);
            String image=id.equals("Durandal_Roland")?"Durandal":id;
            String body=card.rawDescription.replace("!D!",String.valueOf(card.baseDamage))
                .replace("!M!",String.valueOf(card.baseMagicNumber)).replace("!B!",String.valueOf(card.baseBlock));
            buttons.add(new Choice(image,card.name,body,() -> grant(id)));
        }
        later(() -> Choice.open(buttons));
    }

    public static final class Plan {
        public final Unit unit;
        public final boolean joint, enhanced;
        public final ArrayList<String> pages=new ArrayList<>(2);
        public int spent;
        Plan(Unit u, boolean bond, AbstractCard card) {
            unit=u; joint=bond;
            enhanced=card instanceof ResourceBonus && ((ResourceBonus)card).resourceBonusReady(player);
        }
    }
    public static boolean linked(Echoes s) {
        Unit u=s==null?null:s.find(WHITE);
        return u!=null && u.bond>0 && s.whiteBond>0;
    }
    public static String title(String name) { return text("联合-","Unity-")+name; }

    // Only a committed play advances sequence. Hovering never advances the game RNG.
    public static Plan plan(Echoes s, AbstractCard c) {
        if (s==null || c==null || !DarkSlientCount.isWorkshopPage(c.cardID)) return null;
        Unit u=s.find(WHITE);
        if (u==null) return null;
        Plan result=new Plan(u,linked(s),c);
        if (result.joint) {
            int need=cost(c.cardID);
            if (need<=u.energy) { result.pages.add(c.cardID); result.spent=need; }
            return result;
        }
        Set<String> missing=new HashSet<>();
        for (String id:IDS) if (DarkSlientCount.isUnplayedPage(player,id)) missing.add(id);
        record(missing,c.cardID);
        Random rng=new Random(s.seed());
        for (int i=0;i<s.repeats;i++) {
            List<String> options=new ArrayList<>(), unplayed=new ArrayList<>();
            for (String id:IDS) if (cost(id)+result.spent<=u.energy) {
                options.add(id);
                if (missing.contains(id)) unplayed.add(id);
            }
            if (options.isEmpty()) break;
            List<String> pool=unplayed.isEmpty()?options:unplayed;
            String id=pool.get(rng.nextInt(pool.size()));
            result.pages.add(id);
            result.spent+=cost(id);
            record(missing,id);
        }
        return result;
    }
    private static void record(Set<String> missing,String id) {
        missing.remove(id);
        if (missing.isEmpty()) Collections.addAll(missing,IDS);
    }
    static void execute(Echoes s, Plan plan, AbstractMonster target) {
        if (plan.pages.isEmpty()) { EchoView.insufficient(plan.unit); return; }
        s.sequence++;
        plan.unit.energy-=plan.spent;
        if (plan.joint) {
            plan.unit.bond--;
            s.whiteBond--;
            s.changed();
            EchoView.linkFlash(plan.unit);
            return; // The actual attack hits are mirrored by EchoHooks. No second use or counter.
        }
        for (String id:plan.pages) {
            DarkSlientCount counter=(DarkSlientCount)player.getPower(DarkSlientCount.POWER_ID);
            if (counter!=null) counter.addPage(id);
            AbstractCard page=prototype(id).makeCopy();
            int hits=hits(page);
            for (int n=0;n<hits;n++) {
                later(() -> {
                    AbstractMonster m=target;
                    if (page.target==AbstractCard.CardTarget.ALL_ENEMY) {
                        all(enemy -> ordinary(plan.unit,page,enemy));
                        return;
                    }
                    if (!live(m)) m=AbstractDungeon.getMonsters().getRandomMonster(true);
                    if (live(m)) ordinary(plan.unit,page,m);
                });
            }
        }
    }
    static int hits(AbstractCard c) {
        switch(c.cardID) {
            case "LuoJi_Roland": case "LangYa_Roland": return c.magicNumber;
            case "OldMan_Roland": case "Mo_Roland": case "LunPan_Roland": return 1;
            default: return 2;
        }
    }
    private static void ordinary(Unit u, AbstractCard page, AbstractMonster m) {
        DamageInfo info=new DamageInfo(player,page.baseDamage,DamageInfo.DamageType.NORMAL);
        info.applyPowers(player,m);
        attack(u,m,info,page.cardID,false,false);
    }
    static void mirror(Plan plan,AbstractMonster m,DamageInfo original) {
        if (!live(m) || plan.pages.isEmpty() || !plan.joint) return;
        DamageInfo info=new DamageInfo(player,original.output,DamageInfo.DamageType.NORMAL);
        attack(plan.unit,m,info,plan.pages.get(0),plan.enhanced,true);
    }
    private static void attack(Unit u, AbstractMonster m, DamageInfo hit,String id,boolean enhanced,boolean joint) {
        u.playPage(id);
        EchoView.strike(u,m);
        int intent=id.equals("LunPan_Roland") ? WheelInterrupt.attackDamage(m) : -1;
        DamageCallbackAction action=new DamageCallbackAction(m,hit,AttackEffect.NONE, dealt -> {
            if (!live(m) || dealt<=0) return;
            if (id.equals("ALS_Roland")) {
                if (enhanced) queue(new ApplyPowerAction(m,player,new StrengthPower(m,-1),-1));
                queue(new ApplyPowerAction(m,player,new WeakPower(m,1,false),1));
            }
            if (intent>=0 && dealt>intent) WheelInterrupt.interrupt(m);
        });
        EchoHooks.detached(action);
    }
}
