package powers;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.evacipated.cardcrawl.mod.stslib.powers.interfaces.HealthBarRenderPower;
import com.evacipated.cardcrawl.mod.stslib.patches.core.AbstractCreature.TempHPField;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.powers.BufferPower;
import com.megacrit.cardcrawl.powers.IntangiblePower;
import com.megacrit.cardcrawl.powers.IntangiblePlayerPower;
import com.megacrit.cardcrawl.powers.InvinciblePower;
import com.megacrit.cardcrawl.relics.TungstenRod;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;


public class Fire extends AbstractPower implements HealthBarRenderPower {
    private static final Color BURN_ORANGE = new Color(1.0f, 0.51f, 0.10f, 1.0f);

    public static final String POWER_ID = "roland:Fire";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    private AbstractCreature source;

    private static final String IMG_PATH_128 = "img/powers_Roland/Fire128.png";
    private static final String IMG_PATH_48 = "img/powers_Roland/Fire48.png";

    public Fire(AbstractCreature owner, int amount) {
        this(owner, null, amount);
    }

    public Fire(AbstractCreature owner, AbstractCreature source, int amount) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.source = source;
        this.amount = amount;
        this.type = PowerType.DEBUFF;
        this.isTurnBased = true;

        if (this.amount >= 999) this.amount = 999;

        Texture normal128 = new Texture(IMG_PATH_128);
        Texture normal48 = new Texture(IMG_PATH_48);
        this.region128 = new TextureAtlas.AtlasRegion(normal128, 0, 0, normal128.getWidth(), normal128.getHeight());
        this.region48 = new TextureAtlas.AtlasRegion(normal48, 0, 0, normal48.getWidth(), normal48.getHeight());

        updateDescription();
    }


    @Override
    public void atEndOfTurn(boolean isPlayer) {
        DamageInfo info = new DamageInfo(source != null ? source : owner, tickDamage(), DamageInfo.DamageType.THORNS);
        addToBot(new DamageAction(owner, info));
        amount -= decay();
        if (amount == 0) {
            addToBot(new RemoveSpecificPowerAction(owner, owner, this));
        } else {
            updateDescription();
        }
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + tickDamage() + DESCRIPTIONS[1] + decay() + DESCRIPTIONS[2];
    }

    public int tickDamage() {
        AbstractPower heart = owner.getPower(Burning_Heart.POWER_ID);
        return Math.max(0, amount - (heart == null ? 0 : heart.amount * 20));
    }

    @Override
    public int getHealthBarAmount() {
        if (owner.currentHealth <= 0 || owner.hasPower(BufferPower.POWER_ID)) return 0;
        int hit = tickDamage();
        if (owner.hasPower(IntangiblePlayerPower.POWER_ID) || owner.hasPower(IntangiblePower.POWER_ID))
            hit = Math.min(hit, 1);
        hit = Math.max(0, hit - owner.currentBlock);
        AbstractPower invincible = owner.getPower(InvinciblePower.POWER_ID);
        if (invincible != null) hit = Math.min(hit, invincible.amount);
        if (owner instanceof AbstractPlayer && ((AbstractPlayer) owner).hasRelic(TungstenRod.ID)) hit--;
        return Math.max(0, Math.min(owner.currentHealth, hit - TempHPField.tempHp.get(owner)));
    }

    @Override
    public Color getColor() {
        return BURN_ORANGE;
    }

    private int decay() {
        // 旧规则在剩余一层时清除整个状态。
        return amount <= 2 ? amount : Math.max(1, amount / 3);
    }

    public AbstractCreature getSource() {
        return source;
    }
}
