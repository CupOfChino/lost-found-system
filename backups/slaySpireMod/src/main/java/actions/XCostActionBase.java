package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;

public abstract class XCostActionBase extends AbstractGameAction {
    protected AbstractPlayer p;
    protected int energyOnUse;
    protected boolean freeToPlayOnce;

    public XCostActionBase(AbstractPlayer p, boolean freeToPlayOnce, int energyOnUse) {
        this.p = p;
        this.freeToPlayOnce = freeToPlayOnce;
        this.energyOnUse = energyOnUse;
        this.duration = Settings.ACTION_DUR_XFAST;
        this.actionType = ActionType.SPECIAL;
    }

    protected int getEffectCount() {
        int effect = energyOnUse != -1 ? energyOnUse : EnergyPanel.totalCount;
        if (p.hasRelic("Chemical X")) {
            effect += 2;
            p.getRelic("Chemical X").flash();
        }
        return effect;
    }

    protected void spendEnergy(int amount) {
        if (!freeToPlayOnce)
            p.energy.use(amount);
    }
}