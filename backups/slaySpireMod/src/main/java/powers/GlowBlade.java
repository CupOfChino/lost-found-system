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
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.ArtifactPower;
import com.megacrit.cardcrawl.powers.LoseStrengthPower;
import com.megacrit.cardcrawl.powers.StrengthPower;

public class GlowBlade extends AbstractPower {

    public static final String POWER_ID = "roland:GlowBlade";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    private static final String IMG_PATH_128 = "img/powers_Roland/GlowBlade128.png";
    private static final String IMG_PATH_48 = "img/powers_Roland/GlowBlade48.png";

    public GlowBlade(AbstractCreature owner, int amount) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = amount;
        this.type = AbstractPower.PowerType.BUFF;
        this.isTurnBased = true;

        if (this.amount >= 999) {
            this.amount = 999;
        }

        // 设置图标
        Texture normal128 = new Texture(IMG_PATH_128);
        Texture normal48 = new Texture(IMG_PATH_48);

        this.region128 = new TextureAtlas.AtlasRegion(normal128, 0, 0, normal128.getWidth(), normal128.getHeight());
        this.region48 = new TextureAtlas.AtlasRegion(normal48, 0, 0, normal48.getWidth(), normal48.getHeight());

        updateDescription();
    }

    @Override
    public void onAttack(DamageInfo info, int damageAmount, AbstractCreature target) {
        // 确保伤害是有效并且目标不是 null 或已死亡/逃脱
        if (damageAmount > 0 && target != null && !target.isDeadOrEscaped()
                && info.owner == owner && info.type != DamageInfo.DamageType.THORNS) {

            // 获取当前层数
            int fireAmount = this.amount;

            // 对造成伤害的目标添加 Fire 状态
            addToBot(new ApplyPowerAction(
                    target,
                    owner,
                    new Fire(target, owner, fireAmount),
                    fireAmount
            ));
        }
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + this.amount + DESCRIPTIONS[1];
    }
}