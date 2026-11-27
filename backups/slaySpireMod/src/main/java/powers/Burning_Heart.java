package powers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;

import com.megacrit.cardcrawl.cards.DamageInfo;

public class Burning_Heart extends AbstractPower {

    public static final String POWER_ID = "roland:Burning_Heart";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;


    private float wingsOpenedAt;

    @Override
    public void onInitialApplication() {
        wingsOpenedAt = vfx.CombatCueRenderer.time();
    }

    public float wingsOpenedAt() {
        return wingsOpenedAt;
    }

    public Burning_Heart(AbstractCreature owner, int amount) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = amount;
        this.type = PowerType.BUFF;

        String path128 = "img/powers_Roland/Burning_Heart128.png";
        String path48 = "img/powers_Roland/Burning_Heart48.png";
        this.region128 = new TextureAtlas.AtlasRegion(new Texture(path128), 0, 0, 128, 128);
        this.region48 = new TextureAtlas.AtlasRegion(new Texture(path48), 0, 0, 48, 48);

        updateDescription();
    }


    @Override
    public float atDamageGive(float damage, DamageInfo.DamageType type) {
        AbstractPower burn = owner.getPower(Fire.POWER_ID);
        return burn == null ? damage : damage * (1.0f + burn.amount * 0.01f);
    }

    @Override
    public void updateDescription() {

        description = DESCRIPTIONS[0] + (amount * 20) + DESCRIPTIONS[1]
                + amount + DESCRIPTIONS[2] + 1 + DESCRIPTIONS[3];
    }

    @Override
    public void onApplyPower(AbstractPower power, AbstractCreature target, AbstractCreature source) {
        if (source == owner && target != owner && target instanceof AbstractMonster && power instanceof Fire) {
            addToTop(new ApplyPowerAction(owner, source, new Fire(owner, source, this.amount), this.amount));
        }
    }


}
