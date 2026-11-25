package powers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;

public class ThoughtGears extends AbstractPower {

    public static final String POWER_ID = "roland:ThoughtGears";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    public boolean isDisappearanceActive = false;

    public ThoughtGears(AbstractCreature owner, int amount) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = Math.min(amount, 30);
        this.type = PowerType.BUFF;

        String path128 = "img/powers_Roland/ThoughtGears128.png";
        String path48 = "img/powers_Roland/ThoughtGears48.png";
        this.region128 = new TextureAtlas.AtlasRegion(new Texture(path128), 0, 0, 128, 128);
        this.region48 = new TextureAtlas.AtlasRegion(new Texture(path48), 0, 0, 48, 48);

        updateDescription();
    }

    @Override
    public void stackPower(int stackAmount) {
        super.stackPower(stackAmount);
        this.amount = Math.max(0, Math.min(this.amount, 30));
    }

    @Override
    public float atDamageGive(float damage, DamageInfo.DamageType type) {
        return damage * (1 + this.amount * 0.015f);
    }

    @Override
    public float atDamageReceive(float damage, DamageInfo.DamageType type) {
        return damage * (1 - this.amount * 0.015f);
    }

    @Override
    public void updateDescription() {
        String percent = java.math.BigDecimal.valueOf(this.amount * 15L, 1).stripTrailingZeros().toPlainString();
        description = DESCRIPTIONS[0] + percent + DESCRIPTIONS[1] + percent + DESCRIPTIONS[2];
    }


}
