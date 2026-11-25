package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class CheckForKillAction extends AbstractGameAction {
    private AbstractMonster target;

    public CheckForKillAction(AbstractMonster target) {
        this.target = target;
    }

    @Override
    public void update() {
        if (target.currentHealth <= 0 && !target.halfDead && !(target.hasPower("Minion"))) {
            AbstractDungeon.player.increaseMaxHp(4, true);
        }
        isDone = true;
    }
}