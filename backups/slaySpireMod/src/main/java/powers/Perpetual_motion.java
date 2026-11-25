package powers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;

public class Perpetual_motion extends AbstractPower {

    public static final String POWER_ID = "roland:Perpetual_motion";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    public Perpetual_motion(AbstractCreature owner, int amount) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = amount;
        this.type = PowerType.BUFF;
        //this.isTurnBased = false;

        String path128 = "img/powers_Roland/Perpetual_motion128.png";
        String path48 = "img/powers_Roland/Perpetual_motion48.png";
        this.region128 = new TextureAtlas.AtlasRegion(new Texture(path128), 0, 0, 128, 128);
        this.region48 = new TextureAtlas.AtlasRegion(new Texture(path48), 0, 0, 48, 48);

        updateDescription();
    }

    @Override
    public void updateDescription() {
        description = DESCRIPTIONS[0] + this.amount + DESCRIPTIONS[1];
    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
        int energySpent = card.costForTurn;
        if (energySpent > 0) {
            int gainAmount = this.amount * energySpent;
            addToBot(new ApplyPowerAction(owner, owner, new ThoughtGears(owner, gainAmount), gainAmount));
        }
    }
}

