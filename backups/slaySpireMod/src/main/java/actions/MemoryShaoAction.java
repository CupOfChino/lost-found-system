package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import powers.Fire;

public class MemoryShaoAction extends AbstractGameAction {

    private final AbstractCreature source;
    private final int multiplier;

    public MemoryShaoAction(AbstractCreature source, int multiplier) {
        this.source = source;
        this.multiplier = multiplier;
    }

    @Override
    public void update() {
        for (AbstractMonster m : AbstractDungeon.getCurrRoom().monsters.monsters) {
            if (m == null || m.isDeadOrEscaped()) continue;

            AbstractPower firePower = m.getPower(Fire.POWER_ID);
            if (firePower != null) {
                int currentAmount = firePower.amount;
                int newAmount = currentAmount * multiplier;

                addToBot(new ApplyPowerAction(m, source, new Fire(m, source, newAmount), newAmount - currentAmount));
            }
        }

        isDone = true;
    }
}