package powers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;

public class ResonanceRegulation extends AbstractPower {

    public static final String POWER_ID = "roland:ResonanceRegulation";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;
    private boolean triggered = false;

    public ResonanceRegulation(AbstractCreature owner) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = 1;
        this.type = PowerType.BUFF;

        String path128 = "img/powers_Roland/ResonanceRegulation128.png";
        String path48 = "img/powers_Roland/ResonanceRegulation48.png";
        this.region128 = new TextureAtlas.AtlasRegion(new Texture(path128), 0, 0, 128, 128);
        this.region48 = new TextureAtlas.AtlasRegion(new Texture(path48), 0, 0, 48, 48);

        updateDescription();
    }

    @Override
    public void atEndOfTurn(boolean isPlayer) {
        super.atEndOfTurn(isPlayer);
        if (isPlayer) {
            addToBot(new RemoveSpecificPowerAction(owner, owner, POWER_ID));
        }

    }


    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0];
    }
}
