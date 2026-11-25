package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

public class CustomRemoveCardAction extends AbstractGameAction {
    private AbstractCard cardToRemove;

    public CustomRemoveCardAction(AbstractCard card) {
        this.cardToRemove = card;
    }

    @Override
    public void update() {
        if (cardToRemove != null) {
            // 从手牌中移除这张牌
            AbstractDungeon.player.hand.removeCard(cardToRemove);
            // 如果这张牌已经被打出，则从弃牌堆中移除
            AbstractDungeon.player.discardPile.removeCard(cardToRemove);
            // 如果这张牌在抽牌堆中，也尝试移除
            AbstractDungeon.player.drawPile.removeCard(cardToRemove);
        }
        isDone = true;
    }
}