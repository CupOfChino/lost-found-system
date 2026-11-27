package patches;

import basemod.ReflectionHacks;
import cards.ResourceBonus;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import javassist.CannotCompileException;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;
import com.evacipated.cardcrawl.modthespire.lib.SpireInstrumentPatch;
import powers.DarkSlientCount;
import powers.Blue;
import vfx.CombatCueRenderer;

public class CombatCuePatches {
    private static final int UNUSED_PAGE = 1;
    private static final int RESONANCE = 2;
    private static final int RESOURCE_SMOKE = 4;

    public static boolean inCombat() {
        return AbstractDungeon.player != null && AbstractDungeon.currMapNode != null
                && AbstractDungeon.getCurrRoom().phase == AbstractRoom.RoomPhase.COMBAT
                && !AbstractDungeon.isScreenUp;
    }

    private static boolean visibleHandCard(AbstractCard card) {
        return inCombat() && !Settings.hideCards && !card.isFlipped && !card.fadingOut
                && card.transparency > 0.05f && AbstractDungeon.player.hand.contains(card);
    }

    private static boolean canResonateAgainst(AbstractCard card, AbstractPlayer player, AbstractMonster enemy) {
        if (!BlueResonance.canTrigger(card, player, enemy)) return false;
        String oldMessage = card.cantUseMessage;
        try {
            return card.canUse(player, enemy);
        } finally {
            card.cantUseMessage = oldMessage;
        }
    }

    public static boolean showResonance(AbstractCard card, AbstractPlayer player, AbstractMonster aimed) {
        if (!player.hasPower(Blue.POWER_ID) && !card.hasTag(CardsTagsEnum.GrantsBlueResonance)) return false;
        if (card.target == AbstractCard.CardTarget.ALL || card.target == AbstractCard.CardTarget.ALL_ENEMY)
            return canResonateAgainst(card, player, null);
        if (card.target != AbstractCard.CardTarget.ENEMY && card.target != AbstractCard.CardTarget.SELF_AND_ENEMY)
            return false;
        if (aimed != null) return canResonateAgainst(card, player, aimed);
        for (AbstractMonster enemy : AbstractDungeon.getMonsters().monsters) {
            if (canResonateAgainst(card, player, enemy)) return true;
        }
        return false;
    }

    private static AbstractMonster aimedMonster(AbstractPlayer player, AbstractCard card) {
        if (player.hoveredCard == card && (player.inSingleTargetMode || player.isDraggingCard))
            return ReflectionHacks.getPrivate(player, AbstractPlayer.class, "hoveredMonster");
        return null;
    }

    public static boolean showWeaponNotes(AbstractPlayer player) {
        if (!inCombat() || player != AbstractDungeon.player || AbstractDungeon.getCurrRoom().isBattleOver
                || Settings.hideCards || player.endTurnQueued || AbstractDungeon.actionManager.turnHasEnded
                || player.isDead || player.isDying) return false;
        if (player.inSingleTargetMode || player.isDraggingCard) {
            AbstractCard card = player.hoveredCard;
            return card != null && player.hand.contains(card) && showResonance(card, player, aimedMonster(player, card));
        }
        for (AbstractCard card : player.hand.group) {
            if (showResonance(card, player, null)) return true;
        }
        return false;
    }

    // 只跳过人物图像。持有异色牌的角色也能使用拨片，血条和状态照常绘制。
    @SpirePatch(clz = AbstractPlayer.class, method = "render")
    public static class FuriosoActor {
        @SpireInstrumentPatch
        public static ExprEditor instrument() {
            return new ExprEditor() {
                @Override public void edit(MethodCall call) throws CannotCompileException {
                    if (call.getClassName().equals(AbstractPlayer.class.getName()) && call.getMethodName().equals("renderPlayerImage")) {
                        call.replace("{ if (!vfx.FuriosoSequence.hides($0)) $proceed($$); }");
                    }
                }
            };
        }
    }

    @SpirePatch(clz = AbstractCard.class, method = SpirePatch.CLASS)
    public static class DrawState {
        public static final com.evacipated.cardcrawl.modthespire.lib.SpireField<Integer> layers =
                new com.evacipated.cardcrawl.modthespire.lib.SpireField<>(() -> 0);
    }

    @SpirePatch(clz = AbstractCard.class, method = "renderGlow")
    public static class CardOutline {
        @SpirePrefixPatch
        public static void prefix(AbstractCard __instance, SpriteBatch sb) {
            DrawState.layers.set(__instance, 0);
            if (!visibleHandCard(__instance)) return;
            AbstractPlayer player = AbstractDungeon.player;
            AbstractMonster aimed = aimedMonster(player, __instance);
            boolean unused = DarkSlientCount.isUnplayedPage(player, __instance.cardID);
            boolean resonance = showResonance(__instance, player, aimed);
            boolean smoke = __instance instanceof ResourceBonus
                    && ((ResourceBonus) __instance).resourceBonusReady(player);
            DrawState.layers.set(__instance, (unused ? UNUSED_PAGE : 0) | (resonance ? RESONANCE : 0)
                    | (smoke ? RESOURCE_SMOKE : 0));
            if (smoke || resonance) CombatCueRenderer.outline(sb, __instance, smoke, resonance);
        }
    }

    @SpirePatch(clz = AbstractCard.class, method = "renderEnergy")
    public static class PageIcon {
        @SpirePostfixPatch
        public static void postfix(AbstractCard __instance, SpriteBatch sb) {
            int layers = DrawState.layers.get(__instance);
            if (layers == 0 || !visibleHandCard(__instance)) return;
            if ((layers & (RESOURCE_SMOKE | RESONANCE)) != 0)
                CombatCueRenderer.face(sb, __instance, (layers & RESOURCE_SMOKE) != 0, (layers & RESONANCE) != 0);
            if ((layers & UNUSED_PAGE) != 0) CombatCueRenderer.pageIcon(sb, __instance);
        }
    }
}
