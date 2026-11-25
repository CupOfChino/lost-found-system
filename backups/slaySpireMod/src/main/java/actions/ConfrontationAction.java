package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import powers.Durandal;

public class ConfrontationAction extends XCostActionBase {

    private final int blockAmount;

    public ConfrontationAction(AbstractPlayer p, int blockAmount, boolean freeToPlayOnce, int energyOnUse) {
        super(p, freeToPlayOnce, energyOnUse);
        this.blockAmount = blockAmount;
    }

    @Override
    public void update() {
        int effect = getEffectCount();
        if (effect <= 0) {
            isDone = true;
            return;
        }

        for (int i = 0; i < effect; i++) {
            addToBot(new GainBlockAction(p, p, blockAmount));
            addToBot(new ApplyPowerAction(p, p, new Durandal(p, 1), 1));
        }

        spendEnergy(effect);
        isDone = true;
    }
}