package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import powers.DarkSlientCount;

public class UpdateDarkSlientCountDescriptionAction extends AbstractGameAction {
    private final DarkSlientCount power;

    public UpdateDarkSlientCountDescriptionAction(DarkSlientCount power) {
        this.power = power;
    }

    @Override
    public void update() {
        power.updateDescription();
        isDone = true;
    }
}