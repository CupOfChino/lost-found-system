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
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.WeakPower;
import roland.patches.AbstractCardEnum;
import patches.CardsTagsEnum;
import powers.MemoryCount;

public class MemoryOlivier_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("MemoryOlivier_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "MemoryOlivier_Roland";
    public static final String IMG_PATH = "img/cards_Roland/MemoryOlivier_Roland.png";

    public static final int BASE_MAGIC = 2;
    public static final int UPGRADE_MAGIC = 1;

    public MemoryOlivier_Roland() {
        super(ID, NAME, IMG_PATH, 1, DESCRIPTION,
                CardType.SKILL, AbstractCardEnum.Roland_COLOR,
                CardRarity.UNCOMMON, CardTarget.SELF);
        this.tags.add(CardsTagsEnum.Memory);
        this.exhaust = true;
        this.cardsToPreview = (AbstractCard)new Cannibalism_Roland();
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
    }

    @Override
    public AbstractCard makeCopy() {
        return new MemoryOlivier_Roland();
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

        AbstractCard cannibalismCard = new Cannibalism_Roland();

        MemoryCount memoryCount = (MemoryCount) abstractPlayer.getPower("roland:MemoryCount");
        addToBot(new ApplyPowerAction(abstractPlayer, abstractPlayer,
                new MemoryCount(abstractPlayer, this.magicNumber), this.magicNumber));

        if (this.upgraded) {
            cannibalismCard.upgrade();
        }

        addToBot(new MakeTempCardInHandAction(cannibalismCard));
        addToBot(new DrawCardAction(abstractPlayer, this.magicNumber));
    }
}
