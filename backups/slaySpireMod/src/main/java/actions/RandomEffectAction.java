package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

public class RandomEffectAction extends AbstractGameAction {
    private static final int BLOCK_AMOUNT = 2;

    public RandomEffectAction(AbstractCreature target, int amount) {
        this.target = target;
        this.amount = amount;
        this.actionType = ActionType.SPECIAL;
        this.duration = 0.25F;
    }

    @Override
    public void update() {
        if (this.duration == this.startDuration) {
            addToTop(new GainBlockAction(this.target, BLOCK_AMOUNT));
            //int randomChoice = AbstractDungeon.cardRandomRng.random(2); // 0, 1, 或 2
            //            switch (randomChoice) {
            //                case 0:
            //                    //addToTop(new GainEnergyAction(1));
            //                    break;
            //                case 1:
            //                    //addToTop(new DrawCardAction(this.target, 1));
            //                    break;
            //                case 2:
            //                    addToTop(new GainBlockAction(this.target, BLOCK_AMOUNT));
            //                    break;
            //            }

            isDone = true;
        }

        tickDuration();
    }
}