package cards;

import basemod.abstracts.CustomCard;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.actions.watcher.PressEndTurnButtonAction;
import com.megacrit.cardcrawl.actions.watcher.SkipEnemiesTurnAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.WeakPower;
import roland.patches.AbstractCardEnum;
import patches.CardsTagsEnum;
import powers.MemoryCount;

public class Transformation_Roland extends CustomCard implements ResourceBonus.MemoryCard {
    @Override
    public int requiredStacks() {
        return upgraded ? 6 : 3;
    }

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Transformation_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "Transformation_Roland";
    public static final String IMG_PATH = "img/cards_Roland/Transformation_Roland.png";

    public static final int BASEMAGIC = 3;
    public static final int UPGRADE_MAGIC = 3;

    public Transformation_Roland() {
        super(ID, NAME, IMG_PATH, 0, DESCRIPTION,
                CardType.SKILL, AbstractCardEnum.Roland_COLOR,
                CardRarity.COMMON, CardTarget.SELF);
        this.baseMagicNumber = BASEMAGIC;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public AbstractCard makeCopy() {
        return new Transformation_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            this.upgradeMagicNumber(UPGRADE_MAGIC);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }


    @Override
    public void use(AbstractPlayer player, AbstractMonster monster) {
        if (resourceBonusReady(player)) {
            int cost = requiredStacks();
            addToBot(new ApplyPowerAction(player, player, new MemoryCount(player, -cost), -cost));
            addToBot(new GainEnergyAction(upgraded ? 2 : 1));
            addToBot(new DrawCardAction(player, 1));
        } else {
            addToBot(new ApplyPowerAction(player, player, new MemoryCount(player, 6), 6));
            addToBot(new GainEnergyAction(-1));
        }
    }
}
