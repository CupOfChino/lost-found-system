package actions;

import cards.Algaria.CookingPreparation_4_Algaria;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.vfx.combat.FlashAtkImgEffect;
import powers.Ingredients;

public class FeedActionWithIngredients extends AbstractGameAction {
    private DamageInfo info;
    private CookingPreparation_4_Algaria ownerCard;

    public FeedActionWithIngredients(AbstractCreature target, DamageInfo info, CookingPreparation_4_Algaria ownerCard) {
        this.info = info;
        this.target = target;
        this.ownerCard = ownerCard;
        setValues(target, info);
        this.actionType = ActionType.DAMAGE;
        this.duration = 0.1F;
    }

    @Override
    public void update() {
        if (this.duration == 0.1F && target != null) {
            AbstractDungeon.effectList.add(new FlashAtkImgEffect(target.hb.cX, target.hb.cY, AttackEffect.NONE));
            target.damage(info);

            if ((target.isDying || target.currentHealth <= 0) && !target.halfDead && !(target.hasPower("Minion"))) {

                AbstractPower ingredientsPower = target.getPower(Ingredients.POWER_ID);
                int stacks = (ingredientsPower != null) ? ingredientsPower.amount : 0;

                if (stacks > 0) {
                    AbstractDungeon.player.increaseMaxHp(stacks * 3, true);
                }
            }
            if (AbstractDungeon.getCurrRoom().monsters.areMonstersBasicallyDead()) {
                AbstractDungeon.actionManager.clearPostCombatActions();
            }
        }

        tickDuration();
    }
}