package powers;

import actions.CounterAttackAction;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.ReducePowerAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import vfx.CounterAttackEffect;

public class CounterAttack extends AbstractPower {

    public static final String POWER_ID = "roland:CounterAttack";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    public CounterAttack(AbstractCreature owner, int amount) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = amount;
        this.type = PowerType.BUFF;
        this.isTurnBased = false;

        // 加载图标
        String path128 = "img/powers_Roland/CounterAttack128.png";
        String path48 = "img/powers_Roland/CounterAttack48.png";
        this.region128 = new TextureAtlas.AtlasRegion(ImageMaster.loadImage(path128), 0, 0, 128, 128);
        this.region48 = new TextureAtlas.AtlasRegion(ImageMaster.loadImage(path48), 0, 0, 48, 48);

        updateDescription();
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + this.amount + DESCRIPTIONS[1];
    }

    /**
     * 每当受到攻击时调用，每次单段伤害都会触发一次反击
     */
    @Override
    public int onAttacked(DamageInfo info, int damageAmount) {
        if (info.type != DamageInfo.DamageType.THORNS
                && info.type != DamageInfo.DamageType.HP_LOSS
                && info.owner != null
                && info.owner != this.owner) {

            flash(); // 闪屏

            AbstractCreature attacker = info.owner;
            if (attacker == null || attacker.isDeadOrEscaped()) {
                return damageAmount;
            }

            int counterDamage = this.amount;
            if (counterDamage > 0) CounterAttackEffect.playAttackAnimation(owner);

            if (owner.hasPower("roland:Revenge")) {
                counterDamage = MathUtils.floor(this.amount * 1.5f); // 向下取整
            }

            // 添加反击动作
            addToTop(new CounterAttackAction(owner, attacker, counterDamage));
            AbstractDungeon.effectsQueue.add(new CounterAttackEffect(owner, attacker));
            // 消耗部分层数
            if (this.amount > 0) {
                if (this.amount >= damageAmount) {
                    this.amount -= damageAmount;
                    return 0;
                } else {
                    int remainingDamage = damageAmount - this.amount;
                    this.amount = 0;
                    addToBot(new RemoveSpecificPowerAction(owner, owner, POWER_ID));
                    return remainingDamage;
                }
            }
        }

        return damageAmount;
    }

    @Override
    public void atStartOfTurn() {
        if (!owner.hasPower("roland:Revenge")) {
            addToBot(new RemoveSpecificPowerAction(owner, owner, POWER_ID));
        }
    }
}