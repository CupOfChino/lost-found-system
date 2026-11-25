package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;

import java.util.function.Supplier;

//写的差不多了才记起来可以专门写一个这个类:(

public class DamageThresholdTriggerAction extends AbstractGameAction {

    private final AbstractCard sourceCard;
    private final int threshold;
    private final Supplier<AbstractGameAction> actionSupplier;

    public DamageThresholdTriggerAction(AbstractCard sourceCard, int threshold, Supplier<AbstractGameAction> actionSupplier) {
        this.sourceCard = sourceCard;
        this.threshold = threshold;
        this.actionSupplier = actionSupplier;
        this.actionType = ActionType.WAIT;
    }

    @Override
    public void update() {
        // 判断是否是攻击卡牌，并且造成过伤害
        if (sourceCard != null && sourceCard.type == AbstractCard.CardType.ATTACK && sourceCard.damage > 0) {
            if (sourceCard.damage >= threshold) {
                // 条件满足，添加指定的 Action
                AbstractGameAction action = actionSupplier.get();
                if (action != null) {
                    addToTop(action);
                }
            }
        }
        isDone = true;
    }
}