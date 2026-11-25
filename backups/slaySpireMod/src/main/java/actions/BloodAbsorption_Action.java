package actions;

import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.LoseHPAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.vfx.combat.FlyingOrbEffect;
import com.megacrit.cardcrawl.vfx.combat.LightningEffect;
import powers.Blood;

public class BloodAbsorption_Action extends AbstractGameAction {

    private final AbstractMonster target;
    private final int magicNumber;
    private final AbstractCreature source;

    public BloodAbsorption_Action(AbstractMonster target, int magicNumber, AbstractCreature source) {
        this.target = target;
        this.magicNumber = magicNumber;
        this.source = source;
        this.duration = 0.1f;
        this.actionType = ActionType.SPECIAL;
    }

    @Override
    public void update() {
        if (this.target == null || this.target.isDeadOrEscaped()) {
            isDone = true;
            return;
        }

        AbstractCreature p = AbstractDungeon.player;

        AbstractPower bloodPower = p.getPower("roland:Blood");

        if (bloodPower != null && bloodPower.amount >= 10) {
            int percent = magicNumber + (int)(bloodPower.amount / 10);

            AbstractDungeon.effectsQueue.add(new LightningEffect(target.hb.cX, target.hb.cY));
            CardCrawlGame.sound.playA("ORB_LIGHTNING_EVOKE", MathUtils.random(-0.1f, 0.1f));
            CardCrawlGame.sound.playA("ORB_LIGHTNING_PASSIVE", MathUtils.random(-0.1f, 0.1f));
            AbstractDungeon.effectsQueue.add(new FlyingOrbEffect(target.hb.cX, target.hb.cY));

            int damageAmount = percent;

            target.decreaseMaxHealth(damageAmount);

            AbstractDungeon.player.increaseMaxHp(damageAmount, true);

            AbstractDungeon.actionManager.addToBottom(
                    new DamageAction(target, new DamageInfo(source, damageAmount)));

            addToTop(new AbstractGameAction() {
                @Override
                public void update() {
                    p.heal(damageAmount, true);
                    isDone = true;
                }
            });

            addToTop(new RemoveSpecificPowerAction(p, p, bloodPower));

        } else {

            AbstractDungeon.effectsQueue.add(new LightningEffect(target.hb.cX, target.hb.cY));
            CardCrawlGame.sound.playA("ATTACK_IRON_IMPACT", MathUtils.random(-0.1f, 0.1f));

            int damageAmount = magicNumber;

            target.decreaseMaxHealth(damageAmount);
            AbstractDungeon.player.increaseMaxHp(damageAmount, true);

            AbstractDungeon.actionManager.addToBottom(
                    new DamageAction(target, new DamageInfo(source, damageAmount)));

            addToTop(new LoseHPAction(p, p, 8));

            Blood bloodPower1 = (Blood) p.getPower(Blood.POWER_ID);
            if (bloodPower1 != null) {
                bloodPower1.stackPower(8);
                bloodPower1.updateDescription();
            } else {
                addToBot(new ApplyPowerAction(p, p, new Blood(p, 16), 16));
            }
        }

        isDone = true;
    }
}