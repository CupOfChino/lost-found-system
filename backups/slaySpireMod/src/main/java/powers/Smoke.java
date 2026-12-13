package powers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.LoseStrengthPower;
import com.megacrit.cardcrawl.powers.StrengthPower;

public class Smoke extends AbstractPower {

    public static final int MAX_STACKS = 20;
    public static final String POWER_ID = "roland:Smoke";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    public boolean isDisappearanceActive = false;

    public Smoke(AbstractCreature owner, int amount) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = Math.min(amount, MAX_STACKS);
        this.type = PowerType.BUFF;

        String path128 = "img/powers_Roland/Smoke128.png";
        String path48 = "img/powers_Roland/Smoke48.png";
        this.region128 = new TextureAtlas.AtlasRegion(new Texture(path128), 0, 0, 128, 128);
        this.region48 = new TextureAtlas.AtlasRegion(new Texture(path48), 0, 0, 48, 48);

        updateDescription();
    }

    @Override
    public float atDamageReceive(float damage, DamageInfo.DamageType type) {
        if (isDisappearanceActive) {
            return damage;
        }
        if (type == DamageInfo.DamageType.NORMAL) {
            return damage * (1.0f + (this.amount * 0.05f)); // 增加受到的伤害
        }
        return damage;
    }

    @Override
    public float atDamageGive(float damage, DamageInfo.DamageType type) {
        if (isDisappearanceActive && type == DamageInfo.DamageType.NORMAL) {
            return damage * (1.0f + (this.amount * 0.05f));
        }
        return damage;
    }

    @Override
    public void onInitialApplication() {
        super.onInitialApplication();
        checkForStrengthPowers();
        checkDisappearPower();
    }

    @Override
    public void stackPower(int stackAmount) {
        super.stackPower(stackAmount);
        this.amount = Math.min(this.amount, MAX_STACKS);
        checkForStrengthPowers();
        checkDisappearPower();
    }

    private void checkForStrengthPowers() {
        if (this.amount >= 10) {
            addToBot(new ApplyPowerAction(owner, owner, new StrengthPower(owner, 1), 1));
            addToBot(new ApplyPowerAction(owner, owner, new LoseStrengthPower(owner, 1), 1));
        }
    }

    private void checkDisappearPower() {
        for (AbstractPower p : owner.powers) {
            if (p.ID.equals("roland:DisappearPower")) {
                isDisappearanceActive = true;
                break;
            }
        }
        updateDescription();
    }

    @Override
    public void atStartOfTurn() {
        if (!isDisappearanceActive) {
            flash();
            this.amount -= 1;

            if (this.amount >= 10) {
                addToBot(new ApplyPowerAction(owner, owner, new StrengthPower(owner, 1), 1));
                addToBot(new ApplyPowerAction(owner, owner, new LoseStrengthPower(owner, 1), 1));
            }

            if (this.amount <= 0) {
                addToBot(new RemoveSpecificPowerAction(owner, owner, POWER_ID));
            } else {
                updateDescription();
            }


        }
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + (int)(this.amount * 5) + DESCRIPTIONS[1];
    }
}