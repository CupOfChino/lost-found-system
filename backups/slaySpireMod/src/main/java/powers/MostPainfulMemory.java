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
import com.megacrit.cardcrawl.powers.StrengthPower;

public class MostPainfulMemory extends AbstractPower {

    public static final String POWER_ID = "roland:MostPainfulMemory";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    public MostPainfulMemory(AbstractCreature owner, int amount) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = amount;
        this.type = PowerType.BUFF;
        this.isTurnBased = true;

        String path128 = "img/powers_Roland/MostPainfulMemory128.png";
        String path48 = "img/powers_Roland/MostPainfulMemory48.png";
        this.region128 = new TextureAtlas.AtlasRegion(new Texture(path128), 0, 0, 128, 128);
        this.region48 = new TextureAtlas.AtlasRegion(new Texture(path48), 0, 0, 48, 48);

        updateDescription();
    }

    @Override
    public void atStartOfTurn() {
        // 获取 Durandal Power
        Durandal durandal = (Durandal) AbstractDungeon.player.getPower(Durandal.POWER_ID);

        if (durandal != null) {
            // Durandal 层数 +2
            durandal.amount += 2;
            durandal.flash();
        } else {
            addToBot(new ApplyPowerAction(owner, owner, new Durandal(owner, 2), 2));
        }
    }

    @Override
    public void atEndOfTurn(boolean isPlayer) {
        // 获取 Durandal Power
        Durandal durandal = (Durandal) AbstractDungeon.player.getPower(Durandal.POWER_ID);

        if (durandal != null && durandal.amount > 0) {
            if (durandal.amount / 2 >= 40) {
                AbstractDungeon.actionManager.addToBottom(
                        new DamageAllEnemiesAction(
                                AbstractDungeon.player,
                                20 ,
                                DamageInfo.DamageType.THORNS,
                                AbstractGameAction.AttackEffect.FIRE)
                );
            } else {
                AbstractDungeon.actionManager.addToBottom(
                        new DamageAllEnemiesAction(
                                AbstractDungeon.player,
                                durandal.amount / 2 ,
                                DamageInfo.DamageType.THORNS,
                                AbstractGameAction.AttackEffect.FIRE)
                );
            }
        }
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0];
    }

    public AbstractPower makeCopy() {
        return new MostPainfulMemory(owner, amount);
    }
}