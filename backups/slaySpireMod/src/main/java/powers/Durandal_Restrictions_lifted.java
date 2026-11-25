package powers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;

public class Durandal_Restrictions_lifted extends AbstractPower {

    public static final String POWER_ID = "roland:Durandal_Restrictions_lifted";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    public Durandal_Restrictions_lifted(AbstractCreature owner) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = amount;
        this.type = PowerType.BUFF;
        this.isTurnBased = true;

        String path128 = "img/powers_Roland/Durandal_Restrictions_lifted128.png";
        String path48 = "img/powers_Roland/Durandal_Restrictions_lifted48.png";

        try {
            Texture img128 = ImageMaster.loadImage(path128);
            TextureAtlas.AtlasRegion region128 = new TextureAtlas.AtlasRegion(img128, 0, 0, 128, 128);
            this.region128 = region128;
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            Texture img48 = ImageMaster.loadImage(path48);
            TextureAtlas.AtlasRegion region48 = new TextureAtlas.AtlasRegion(img48, 0, 0, 48, 48);
            this.region48 = region48;
        } catch (Exception e) {
            e.printStackTrace();
        }

        updateDescription();
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + DESCRIPTIONS[1] + DESCRIPTIONS[2] + DESCRIPTIONS[3] + DESCRIPTIONS[4];
    }
}
