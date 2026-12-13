package roland.echo;

import basemod.ReflectionHacks;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.*;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;
import powers.CounterAttack;
import powers.DarkSlientCount;
import static com.megacrit.cardcrawl.dungeons.AbstractDungeon.*;
import static roland.echo.Kind.*;

/** Only mark actions coming from the played card. Never issue a second use-card event. */
public final class EchoHooks {
    public static final class Play {
        final Echoes state;
        final Pages.Plan plan;
        final AbstractCard card;
        Play(Echoes s,AbstractCard c) { state=s; plan=Pages.plan(s,c); card=c; }
    }
    private static Play active;
    private static boolean secondary;
    public static Play before(AbstractCard card) {
        Play previous=active;
        Echoes s=Echoes.current();
        active=(s==null || s.units.isEmpty() || card.dontTriggerOnUseCard) ? null : new Play(s,card);
        return previous;
    }
    public static void finish(Play previous, AbstractMonster target,boolean ok) {
        Play play=active;
        active=previous;
        if (ok && play!=null) play.state.follow(play.card,target,play.plan);
    }
    private static Play source() {
        if (active!=null) return active;
        AbstractGameAction a=actionManager==null?null:actionManager.currentAction;
        return a==null ? null : Tag.source.get(a);
    }
    static void detached(AbstractGameAction a) {
        boolean prior=secondary;
        secondary=true;
        try { actionManager.addToTop(a); } finally { secondary=prior; }
    }
    static void passive(Runnable r) {
        boolean prior=secondary;
        secondary=true;
        try { r.run(); } finally { secondary=prior; }
    }
    @SpirePatch(clz=AbstractGameAction.class, method=SpirePatch.CLASS)
    public static class Tag {
        public static final SpireField<Play> source=new SpireField<>(()->null);
    }
    @SpirePatch(clz=GameActionManager.class,method="addToTop")
    @SpirePatch(clz=GameActionManager.class,method="addToBottom")
    public static class Queue {
        @SpirePrefixPatch public static void prefix(GameActionManager __instance,AbstractGameAction action) {
            if (secondary || action==null) return;
            Play play=source();
            if (play==null) return;
            if (action instanceof ApplyPowerAction) {
                AbstractPower p=ReflectionHacks.getPrivate(action,ApplyPowerAction.class,"powerToApply");
                if (p==null || action.source!=player || p.amount==0) return;
                int plus=0;
                if (p instanceof CounterAttack && action.target==player && p.amount>0) plus=play.state.times(ZWEI);
                if (action.target instanceof AbstractMonster && (p.type==AbstractPower.PowerType.DEBUFF ||
                        ("Strength".equals(p.ID) && p.amount<0))) plus=play.state.violet(1);
                if (plus>0) {
                    int delta=Integer.signum(p.amount)*plus;
                    p.amount+=delta;
                    action.amount+=delta;
                    p.updateDescription();
                }
            } else Tag.source.set(action,play);
        }
    }
    @SpirePatch(clz=AbstractMonster.class,method="damage")
    public static class Hit {
        @SpirePostfixPatch public static void postfix(AbstractMonster __instance,DamageInfo info) {
            Play play=source();
            if (play==null || info.type!=DamageInfo.DamageType.NORMAL || info.owner!=player) return;
            secondary=true;
            try {
                play.state.onCardHit(__instance,info);
                if (play.plan!=null && play.plan.joint) Pages.mirror(play.plan,__instance,info);
            } finally { secondary=false; }
        }
    }
    @SpirePatch(clz=AbstractPlayer.class,method="render")
    public static class Companions {
        @SpirePrefixPatch public static void prefix(AbstractPlayer __instance,SpriteBatch sb) {
            if (__instance==player) EchoView.render(sb);
        }
        @SpirePostfixPatch public static void postfix(AbstractPlayer __instance,SpriteBatch sb) {
            if (__instance==player) {
                SmokeFog.render(sb,__instance);
                EchoView.overlay(sb);
            }
        }
    }
    @SpirePatch(clz=AbstractMonster.class,method="render")
    public static class MonsterSmoke {
        @SpirePostfixPatch public static void postfix(AbstractMonster __instance,SpriteBatch sb) {
            SmokeFog.render(sb,__instance);
        }
    }
    @SpirePatch(clz=EnergyPanel.class,method="render")
    public static class Meter {
        @SpirePostfixPatch public static void postfix(EnergyPanel __instance,SpriteBatch sb) {
            if (!__instance.isHidden) EchoView.meter(sb,__instance.current_x,__instance.current_y);
        }
    }
    @SpirePatch(clz=AbstractCard.class,method="renderTitle")
    public static class Title {
        @SpirePrefixPatch public static SpireReturn<Void> prefix(AbstractCard __instance,SpriteBatch sb) {
            if (player==null || player.hand==null || !player.hand.contains(__instance) ||
                !DarkSlientCount.isWorkshopPage(__instance.cardID) || !Pages.linked(Echoes.current()))
                return SpireReturn.Continue();
            EchoView.title(sb,__instance);
            return SpireReturn.Return(null);
        }
    }
}
