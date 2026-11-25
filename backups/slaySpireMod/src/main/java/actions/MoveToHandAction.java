package actions;


import cards.Slash_Roland;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

public class MoveToHandAction extends AbstractGameAction {
    private final AbstractCard card;

    public MoveToHandAction(AbstractCard card) {
        this.card = card;
    }

    @Override
    public void update() {
        // 更新费用
        if (card instanceof Slash_Roland) {
            ((Slash_Roland) card).updateCost();
        }

        // 结束动作
        isDone = true;
    }
}