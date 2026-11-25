package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import powers.Vibrate;

import java.util.Collections;

public class ReduceVibrateAndDrawAction extends AbstractGameAction {
    private AbstractMonster monster;
    private AbstractPlayer player;

    public ReduceVibrateAndDrawAction(AbstractMonster monster, AbstractPlayer player) {
        this.monster = monster;
        this.player = player;
    }

    @Override
    public void update() {
        if (monster == null || monster.isDeadOrEscaped()) {
            isDone = true;
            return;
        }

        if (!monster.hasPower(Vibrate.POWER_ID)) {
            AbstractPower vibrate = new Vibrate(monster, 2);
            monster.powers.add(vibrate);
            Collections.sort(monster.powers);
            vibrate.flash(); // 视觉提示
            System.out.println("[ReduceVibrateAndDrawAction] 目标没有 Vibrate，添加了 2 层");
        }
        else {
            Vibrate vibrate = (Vibrate) monster.getPower(Vibrate.POWER_ID);
            int originalAmount = vibrate.amount;
            int newAmount = originalAmount / 2;
            int amountReduced = originalAmount - newAmount;

            vibrate.amount = newAmount;
            vibrate.updateDescription();
            if (vibrate.amount <= 0) {
                addToBot(new RemoveSpecificPowerAction(monster, monster, Vibrate.POWER_ID));
            } else {
                vibrate.flash();
            }

            System.out.println("[ReduceVibrateAndDrawAction] 减少了 " + amountReduced + " 层 Vibrate");

            if (amountReduced > 0) {
                addToBot(new DrawCardAction(player, amountReduced));
            }
        }

        isDone = true;
    }
}