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


public class MemoryWithHer extends AbstractPower {

    public static final String POWER_ID = "roland:MemoryWithHer";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    public MemoryWithHer(AbstractCreature owner, int amount) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = amount;
        this.type = PowerType.BUFF;
        this.isTurnBased = true;

        String path128 = "img/powers_Roland/MemoryWithHer128.png";
        String path48 = "img/powers_Roland/MemoryWithHer48.png";
        Texture normal128 = new Texture(path128);
        Texture normal48 = new Texture(path48);

        this.region128 = new TextureAtlas.AtlasRegion(normal128, 0, 0, normal128.getWidth(), normal128.getHeight());
        this.region48 = new TextureAtlas.AtlasRegion(normal48, 0, 0, normal48.getWidth(), normal48.getHeight());

        updateDescription();
    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
        if (card.type == AbstractCard.CardType.ATTACK) {
            // 如果打出的是攻击牌，则获得等同于层数的杜兰达尔
            addToBot(new ApplyPowerAction(owner, owner, new Durandal(owner, this.amount), this.amount));
        } else if (card.type == AbstractCard.CardType.SKILL) {
            // 如果打出的是技能牌，则抽等同于层数的卡
            addToBot(new DrawCardAction(owner, this.amount));
        } else if (card.type == AbstractCard.CardType.POWER) {
            // 如果打出的是能力牌，则恢复等同于层数的生命值
            addToBot(new HealAction(owner, owner, this.amount));
        }
    }

    @Override
    public void atEndOfTurn(boolean isPlayer) {
        if (isPlayer) {
            addToBot(new RemoveSpecificPowerAction(owner, owner, POWER_ID));
        }
    }

    @Override
    public void updateDescription() {
        this.description = String.format(DESCRIPTIONS[0], amount);
    }
}