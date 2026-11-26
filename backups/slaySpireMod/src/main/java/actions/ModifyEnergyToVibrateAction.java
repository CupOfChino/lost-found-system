package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import powers.Vibrate;

public class ModifyEnergyToVibrateAction extends AbstractGameAction {
    private final AbstractMonster monster;

    public ModifyEnergyToVibrateAction(AbstractMonster monster) {
        this.monster = monster;
    }

    @Override
    public void update() {
        if (monster != null && !monster.isDeadOrEscaped()) {
            Vibrate vibrate = (Vibrate) monster.getPower(Vibrate.POWER_ID);
            if (vibrate != null) {
                vibrate.increaseStacks(vibrate.amount);
                int energy = vibrate.amount / 2;
                if (energy > 0) addToTop(new GainEnergyAction(energy));
            }
        }
        isDone = true;
    }
}
