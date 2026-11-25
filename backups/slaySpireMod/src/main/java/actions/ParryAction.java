package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import powers.CounterAttack;
import powers.Durandal;
import powers.Vibrate;

public class ParryAction extends XCostActionBase {

    private final int magicNumber;

    public ParryAction(AbstractPlayer p, int magicNumber, boolean freeToPlayOnce, int energyOnUse) {
        super(p, freeToPlayOnce, energyOnUse);
        this.magicNumber = magicNumber;
    }

    @Override
    public void update() {
        int effect = getEffectCount();
        if (effect <= 0) {
            isDone = true;
            return;
        }

        for (int i = 0; i < effect; i++) {
            addToBot(new ApplyPowerAction(p, p, new CounterAttack(p, magicNumber), magicNumber));
            for (AbstractMonster mo : (AbstractDungeon.getCurrRoom()).monsters.monsters)
                addToBot((AbstractGameAction)new ApplyPowerAction((AbstractCreature)mo, (AbstractCreature)p, (AbstractPower)new Vibrate((AbstractCreature)mo, 1), 1, true, AbstractGameAction.AttackEffect.NONE));

        }

        spendEnergy(effect);
        isDone = true;
    }
}