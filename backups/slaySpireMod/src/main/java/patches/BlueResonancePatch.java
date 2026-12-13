package patches;

import com.evacipated.cardcrawl.mod.stslib.damagemods.DamageModifierManager;
import com.evacipated.cardcrawl.modthespire.lib.*;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.IntangiblePlayerPower;
import javassist.CannotCompileException;
import javassist.CtBehavior;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;

public class BlueResonancePatch {
    @SpirePatch(clz = AbstractPlayer.class, method = "useCard")
    public static class CardUse {
        @SpireInstrumentPatch
        public static ExprEditor instrument() {
            return new ExprEditor() {
                @Override
                public void edit(MethodCall call) throws CannotCompileException {
                    if (call.getClassName().equals(AbstractCard.class.getName()) && call.getMethodName().equals("use")) {
                        call.replace("{ patches.BlueResonance.Play previous = patches.BlueResonance.begin($0, $1, $2);"
                                + " boolean hit = patches.BlueResonance.triggered($0);"
                                + " roland.echo.EchoHooks.Play echo = roland.echo.EchoHooks.before($0); boolean completed = false;"
                                + " try { if (hit) patches.BlueResonance.consumeCharge($1); $proceed($$); completed = true; }"
                                + " finally { patches.BlueResonance.restore(previous); roland.echo.EchoHooks.finish(echo, $2, completed); }"
                                + " if (hit) patches.BlueResonance.reward($1); }");
                    }
                }
            };
        }
    }

    @SpirePatch(clz = AbstractGameAction.class, method = SpirePatch.CLASS)
    public static class ActionSource {
        public static final SpireField<AbstractCard> card = new SpireField<>(() -> null);
    }

    @SpirePatch(clz = GameActionManager.class, method = "addToTop")
    @SpirePatch(clz = GameActionManager.class, method = "addToBottom")
    public static class QueuedAction {
        @SpirePrefixPatch
        public static void prefix(GameActionManager __instance, AbstractGameAction action) {
            if (action instanceof ApplyPowerAction) return;
            AbstractCard source = BlueResonance.damageSource(__instance.currentAction);
            if (source != null) ActionSource.card.set(action, source);
        }
    }

    @SpirePatch(clz = AbstractMonster.class, method = "damage")
    public static class CardDamage {
        @SpireInsertPatch(locator = AfterIntangible.class, localvars = {"damageAmount"})
        public static void insert(AbstractMonster __instance, DamageInfo info, @ByRef int[] damageAmount) {
            if (info.owner == null || info.owner != AbstractDungeon.player || info.type == DamageInfo.DamageType.HP_LOSS) return;
            AbstractCard source = BlueResonance.damageSource(AbstractDungeon.actionManager.currentAction);
            // StSLib 区分卡牌本身的命中与遗物、反击等旁支伤害。
            if (source == null || DamageModifierManager.getInstigator(info) != source) return;
            damageAmount[0] = __instance.hasPower(IntangiblePlayerPower.POWER_ID) ? 1 : damageAmount[0] + BlueResonance.HIT_BONUS;
        }
    }

    public static class AfterIntangible extends SpireInsertLocator {
        @Override
        public int[] Locate(CtBehavior method) throws Exception {
            return LineFinder.findInOrder(method, new Matcher.FieldAccessMatcher(AbstractMonster.class, "isDying"));
        }
    }
}
