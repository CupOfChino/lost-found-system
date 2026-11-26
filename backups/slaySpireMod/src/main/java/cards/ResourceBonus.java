package cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import powers.Durandal;
import powers.Durandal_Erupt;
import powers.MemoryCount;

/** 手牌提示和打牌结算共用的资源门槛。查询不会排入动作或改变层数。 */
public interface ResourceBonus {
    int requiredStacks();
    boolean resourceBonusReady(AbstractPlayer player);

    interface DurandalPage extends ResourceBonus {
        @Override
        default boolean resourceBonusReady(AbstractPlayer player) {
            AbstractPower stacks = player.getPower(Durandal.POWER_ID);
            return player.hasPower(Durandal_Erupt.POWER_ID)
                    || (stacks != null && stacks.amount >= requiredStacks());
        }

        default ApplyPowerAction durandalPayment(AbstractPlayer player) {
            int cost = requiredStacks();
            return new ApplyPowerAction(player, player, new Durandal(player, -cost), -cost);
        }

        default boolean activateDurandalBonus(AbstractPlayer player) {
            if (!resourceBonusReady(player)) return false;
            if (!player.hasPower(Durandal_Erupt.POWER_ID))
                AbstractDungeon.actionManager.addToBottom(durandalPayment(player));
            return true;
        }
    }

    interface MemoryCard extends ResourceBonus {
        @Override
        default boolean resourceBonusReady(AbstractPlayer player) {
            AbstractPower stacks = player.getPower(MemoryCount.POWER_ID);
            return stacks != null && stacks.amount >= requiredStacks();
        }
    }
}
