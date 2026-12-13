package powers;


import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.ReducePowerAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.ArtifactPower;
import com.megacrit.cardcrawl.powers.LoseStrengthPower;
import com.megacrit.cardcrawl.powers.StrengthPower;


public class Durandal extends AbstractPower {

    public static final String POWER_ID = "roland:Durandal";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    public Durandal(AbstractCreature owner, int amount) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = amount;
        this.type = PowerType.BUFF;
        this.isTurnBased = true;

        if (this.amount >= 999) {
            this.amount = 999;
        }

        String path128 = "img/powers_Roland/Durandal128.png";
        String path48 = "img/powers_Roland/Durandal48.png";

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

    public int conversion() {
        if (amount <= 0) return 0;
        if (owner.hasPower("roland:Durandal_Restrictions_lifted") && amount >= 20)
            return amount < 40 ? amount / 2 : amount;
        return Math.min(5, Math.max(1, amount / 4));
    }

    @Override
    public void atStartOfTurn() {
        flash();
        boolean hasMostPainfulMemory = owner.hasPower(MostPainfulMemory.POWER_ID);
        int strengthGain = conversion();
        addToBot(new ApplyPowerAction(owner, owner, new StrengthPower(owner, strengthGain), strengthGain));
        addToBot(new ApplyPowerAction(owner, owner, new LoseStrengthPower(owner, strengthGain), strengthGain));

        // 如果有 MostPainfulMemory，不移除
        if (!hasMostPainfulMemory) {
            if (this.amount >= 4) {
                this.amount -= (this.amount / 2 + 1);
            } else if (this.amount >= 1 && this.amount < 2) {
                this.amount -= 1;
            } else if (this.amount >= 2 && this.amount < 4) {
                this.amount -= 2;
            } else {
                addToBot(new RemoveSpecificPowerAction(owner, owner, this));
            }

            if (this.amount <= 0) {
                addToBot(new RemoveSpecificPowerAction(owner, owner, this));
            }
        }
    }

    @Override
    public void updateDescription() {
        description = DESCRIPTIONS[0] + conversion() + DESCRIPTIONS[1];
    }
}
