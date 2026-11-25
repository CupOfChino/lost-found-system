package powers;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ReducePowerAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;

public class DarkSlient extends AbstractPower {
    public static final String POWER_ID = "roland:DarkSlient";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings("roland:DarkSlient");
    public static final String NAME = powerStrings.NAME;
    public static final  String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;
    private boolean justApplied = false;

    public DarkSlient(AbstractCreature owner, int amount) {
        this.name = NAME;
        this.ID = "roland:DarkSlient";
        this.owner = owner;
        updateDescription();
        this.type = PowerType.BUFF;
        String path128 = "img/powers_Roland/DarkSlient128.png";
        String path48 = "img/powers_Roland/DarkSlient48.png";
        this.region128 = new TextureAtlas.AtlasRegion(ImageMaster.loadImage(path128), 0, 0, 128, 128);
        this.region48 = new TextureAtlas.AtlasRegion(ImageMaster.loadImage(path48), 0, 0, 48, 48);
        updateDescription();
    }


    public void onUseCard(AbstractCard card, UseCardAction action) {
        if (card.type == AbstractCard.CardType.ATTACK)
            addToBot((AbstractGameAction)new RemoveSpecificPowerAction(this.owner, this.owner, "roland:DarkSlient"));
    }

    public void updateDescription() {
        this.description = DESCRIPTIONS[0];
    }

    public float atDamageGive(float damage, DamageInfo.DamageType type) {
        if (type == DamageInfo.DamageType.NORMAL) {
            return  damage * 1.25F;
        }
        return damage;
    }
}
