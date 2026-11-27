package powers;

import characters.Algaria;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;

public class PsionicResonance extends AbstractPower {

    public static final String POWER_ID = "roland:PsionicResonance";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    public PsionicResonance(AbstractCreature owner, int amount) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = amount;
        this.type = PowerType.BUFF;

        String path128 = "img/powers_Roland/PsionicResonance128.png";
        String path48 = "img/powers_Roland/PsionicResonance48.png";
        this.region128 = new TextureAtlas.AtlasRegion(new Texture(path128), 0, 0, 128, 128);
        this.region48 = new TextureAtlas.AtlasRegion(new Texture(path48), 0, 0, 48, 48);

        updateDescription();
    }


    @Override
    public void onInitialApplication() {
        if (owner instanceof Algaria) ((Algaria) owner).awakenScythe();
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + this.amount + DESCRIPTIONS[1];
    }
}
