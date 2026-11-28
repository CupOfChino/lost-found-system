package patches;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.actions.utility.SFXAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.CorruptionPower;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;
import com.megacrit.cardcrawl.vfx.combat.CleaveEffect;
import powers.*;

/** 每次实际出牌只判定一次。卡牌只读取结果来处理自己的额外效果。 */
public final class BlueResonance {
    public static final int HIT_BONUS = 2;

    public interface BonusDamage {
        int resonanceBonusDamage();
    }

    private static Play current;

    private BlueResonance() {}

    public static final class Play {
        final AbstractCard card;
        final boolean triggered;

        Play(AbstractCard card, boolean triggered) {
            this.card = card;
            this.triggered = triggered;
        }
    }

    public static boolean triggered(AbstractCard card) {
        return current != null && current.triggered && current.card == card;
    }

    static AbstractCard damageSource(AbstractGameAction action) {
        if (current != null) return current.triggered ? current.card : null;
        return action == null ? null : BlueResonancePatch.ActionSource.card.get(action);
    }

    public static Play begin(AbstractCard card, AbstractPlayer player, AbstractMonster target) {
        Play previous = current;
        current = new Play(card, canTrigger(card, player, target));
        return previous;
    }

    public static void restore(Play previous) {
        current = previous;
    }

    /** 供手牌预览与实际出牌共用；只读取状态。 */
    public static boolean canTrigger(AbstractCard card, AbstractPlayer player, AbstractMonster target) {
        return !card.dontTriggerOnUseCard && !card.hasTag(CardsTagsEnum.CannotTriggerBlueResonance)
                && (player.hasPower(Blue.POWER_ID) || card.hasTag(CardsTagsEnum.GrantsBlueResonance))
                && qualifies(card, player, target);
    }

    private static boolean qualifies(AbstractCard card, AbstractPlayer player, AbstractMonster target) {
        boolean group = card.target == AbstractCard.CardTarget.ALL_ENEMY || card.target == AbstractCard.CardTarget.ALL;
        boolean single = card.target == AbstractCard.CardTarget.ENEMY || card.target == AbstractCard.CardTarget.SELF_AND_ENEMY;
        if (!group && !single) return false;
        AbstractPower lingering = player.getPower(LingeringSounds.POWER_ID);
        boolean forced = lingering != null && lingering.amount > 0;
        int energy = EnergyPanel.totalCount;
        if (player.hasPower(Mathematician.POWER_ID) && !card.freeToPlay() && !card.isInAutoplay
                && !(card.type == AbstractCard.CardType.SKILL && player.hasPower(CorruptionPower.POWER_ID))) {
            int spent = card.cost == -1 ? energy : Math.max(0, card.costForTurn);
            energy = Math.max(0, energy - spent);
        }
        int tolerance = player.hasPower(ResonanceRegulation.POWER_ID) ? 2 : 1;
        boolean highStacks = player.hasPower(EnergyPower.POWER_ID);
        if (group) {
            for (AbstractMonster monster : AbstractDungeon.getMonsters().monsters) {
                if (matches(monster, energy, tolerance, highStacks, forced)) return true;
            }
            return false;
        }
        return matches(target, energy, tolerance, highStacks, forced);
    }

    private static boolean matches(AbstractMonster target, int energy, int tolerance, boolean highStacks, boolean forced) {
        if (target == null || target.isDeadOrEscaped()) return false;
        if (forced) return true;
        AbstractPower vibrate = target.getPower(Vibrate.POWER_ID);
        return vibrate != null && vibrate.amount > 0 && (Math.abs(energy - vibrate.amount) <= tolerance
                || (highStacks && vibrate.amount >= 4));
    }

    public static void consumeCharge(AbstractPlayer player) {
        AbstractPower power = player.getPower(LingeringSounds.POWER_ID);
        if (power == null || power.amount <= 0) return;
        power.flashWithoutSound();
        power.amount--;
        if (power.amount == 0) {
            AbstractDungeon.actionManager.addToTop(new RemoveSpecificPowerAction(player, player, power));
        } else {
            power.updateDescription();
        }
    }

    public static void reward(AbstractPlayer player) {
        CardCrawlGame.sound.play("CARD_EXHAUST");
        AbstractPower blue = player.getPower(Blue.POWER_ID);
        if (blue != null) blue.flash();
        AbstractPower resonance = player.getPower(PsionicResonance.POWER_ID);
        int triggers = resonance == null ? 1 : 1 + resonance.amount;
        BattleState.blueCheckTriggerCount += triggers;
        if (resonance != null) {
            for (int i = 0; i < triggers; i++) {
                AbstractDungeon.actionManager.addToBottom(new SFXAction("ATTACK_HEAVY"));
                AbstractDungeon.actionManager.addToBottom(new VFXAction(new CleaveEffect(), Settings.FAST_MODE ? 0f : 0.05f));
                AbstractDungeon.actionManager.addToBottom(new DamageAllEnemiesAction(player,
                        DamageInfo.createDamageMatrix(1, true), DamageInfo.DamageType.THORNS, AbstractGameAction.AttackEffect.NONE));
            }
        }
        AbstractPower harmony = player.getPower(DissonantHarmony.POWER_ID);
        AbstractPower conductor = player.getPower(BandInChiefSelf.POWER_ID);
        if (harmony != null) AbstractDungeon.actionManager.addToBottom(new GainBlockAction(player, harmony.amount));
        if (conductor != null) AbstractDungeon.actionManager.addToBottom(new GainBlockAction(player, 2 * conductor.amount));
    }
}
