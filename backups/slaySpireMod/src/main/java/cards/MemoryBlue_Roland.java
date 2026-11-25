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
import com.megacrit.cardcrawl.powers.LoseStrengthPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.powers.WeakPower;
import roland.patches.AbstractCardEnum;
import patches.CardsTagsEnum;
import powers.Durandal;
import powers.MemoryCount;

public class MemoryBlue_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("MemoryBlue_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "MemoryBlue_Roland";
    public static final String IMG_PATH = "img/cards_Roland/MemoryBlue_Roland.png";

    public static final int BASEMAGIC = 5;
    public static final int UPGRADE_MAGIC = -1;

    public MemoryBlue_Roland() {
        super(ID, NAME, IMG_PATH, 1, DESCRIPTION,
                CardType.SKILL, AbstractCardEnum.Roland_COLOR,
                CardRarity.UNCOMMON, CardTarget.ENEMY);
        this.tags.add(CardsTagsEnum.Memory);
        this.baseMagicNumber = BASEMAGIC;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public AbstractCard makeCopy() {
        return new MemoryBlue_Roland();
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
    public void use(AbstractPlayer abstractPlayer, AbstractMonster abstractMonster) {
        MemoryCount memoryCount = (MemoryCount) abstractPlayer.getPower("roland:MemoryCount");
        addToBot(new ApplyPowerAction(abstractPlayer, abstractPlayer,
                new MemoryCount(abstractPlayer, 2), 2));

        addToBot(new ApplyPowerAction(abstractMonster, abstractPlayer,
                new StrengthPower(abstractMonster, -2), -2));

        if (memoryCount != null && memoryCount.amount >= this.magicNumber) {
            addToBot(new ApplyPowerAction(abstractPlayer, abstractPlayer,
                    new MemoryCount(abstractPlayer, -this.magicNumber), -this.magicNumber));
            addToBot((AbstractGameAction)new DrawCardAction((AbstractCreature)abstractPlayer, 2));
        }
    }
}
