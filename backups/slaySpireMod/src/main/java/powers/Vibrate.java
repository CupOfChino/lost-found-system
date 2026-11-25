package powers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;

public class Vibrate extends AbstractPower {

    public static final String POWER_ID = "roland:Vibrate";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;


    public Vibrate(AbstractCreature owner, int amount) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = Math.min(amount, 7);
        this.type = PowerType.BUFF;

        String path128 = "img/powers_Roland/Vibrate128.png";
        String path48 = "img/powers_Roland/Vibrate48.png";
        this.region128 = new TextureAtlas.AtlasRegion(new Texture(path128), 0, 0, 128, 128);
        this.region48 = new TextureAtlas.AtlasRegion(new Texture(path48), 0, 0, 48, 48);

        updateDescription();
    }

    @Override
    public void atStartOfTurn() {
        if (this.amount < 1) {
            addToBot(new RemoveSpecificPowerAction(owner, owner, POWER_ID));
        }
    }


    @Override
    public void stackPower(int stackAmount) {
        super.stackPower(stackAmount);
        this.amount = Math.min(this.amount, 7);
    }

    public void increaseStacks(int stackAmount) {
        this.amount += stackAmount;
        this.amount = Math.min(this.amount, 7);
        flash();
        updateDescription();
    }

    public void decreaseStacks(int stackAmount) {

        this.amount -= stackAmount;
        this.amount = Math.max(this.amount, 0);
        flash();
        if (this.amount <= 0) {
            addToBot(new RemoveSpecificPowerAction(owner, owner, POWER_ID)); // 如果层数小于等于0，则移除该状态
        } else {
            updateDescription();
        }

    }



    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0];
    }
}