package actions;
import characters.Algaria;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

public class CounterAttackAction extends AbstractGameAction {

    private final AbstractCreature source;
    private final AbstractCreature target;
    private final int damageAmount;

    public CounterAttackAction(AbstractCreature source, AbstractCreature target, int damageAmount) {
        this.source = source;
        this.target = target;
        this.damageAmount = damageAmount;

        this.actionType = ActionType.DAMAGE;
        this.duration = Settings.ACTION_DUR_XFAST;
    }

    @Override
    public void update() {
        if (target.isDeadOrEscaped()) {
            isDone = true;
            return;
        }

        DamageInfo counterDamageInfo = new DamageInfo(source, damageAmount, DamageInfo.DamageType.THORNS);

        AbstractDungeon.actionManager.addToTop(
                new DamageAction(target, counterDamageInfo, source instanceof Algaria ? AttackEffect.NONE : AttackEffect.SLASH_HORIZONTAL)
        );

        isDone = true;
    }
}