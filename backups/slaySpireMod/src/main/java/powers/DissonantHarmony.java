package powers;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;

public class DissonantHarmony extends AbstractPower {
    public static final String POWER_ID = "roland:DissonantHarmony";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    public DissonantHarmony(AbstractCreature owner, int amount) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = amount;
        this.type = PowerType.BUFF;
        this.isTurnBased = true;

        if (this.amount >= 999) {
            this.amount = 999;
        }

        String path128 = "img/powers_Roland/DissonantHarmony128.png";
        String path48 = "img/powers_Roland/DissonantHarmony48.png";

        this.region128 = new TextureAtlas.AtlasRegion(ImageMaster.loadImage(path128), 0, 0, 128, 128);
        this.region48 = new TextureAtlas.AtlasRegion(ImageMaster.loadImage(path48), 0, 0, 48, 48);


        updateDescription();
    }

    public void updateDescription() {
        int desc_num = this.amount;
        this.description = DESCRIPTIONS[0] + desc_num + DESCRIPTIONS[1];
    }


}