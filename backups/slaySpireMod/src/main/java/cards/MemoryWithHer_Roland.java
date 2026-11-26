package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;
import patches.CardsTagsEnum;
import powers.MemoryWithHer;


public class MemoryWithHer_Roland extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("MemoryWithHer_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADED_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "MemoryWithHer_Roland";
    public static final String IMG_PATH = "img/cards_Roland/MemoryWithHer_Roland.png";
    public static final int BASEMAGIC = 1;

    public static final int UPGRADE_MAGIC = 1;

    public MemoryWithHer_Roland() {
        super(ID, NAME, IMG_PATH, 0, DESCRIPTION,
                CardType.SKILL,
                AbstractCardEnum.Roland_COLOR,
                CardRarity.RARE,
                CardTarget.SELF);

        this.magicNumber = this.baseMagicNumber = BASEMAGIC;
        this.exhaust = true;
        this.tags.add(CardsTagsEnum.Memory);
        this.cardsToPreview = (AbstractCard) new LookBackDarkSlient_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            this.upgradeName();
            this.upgradeMagicNumber(UPGRADE_MAGIC);
            rawDescription = UPGRADED_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new MemoryWithHer_Roland();
    }

    @Override
    public void use(AbstractPlayer abstractPlayer, AbstractMonster abstractMonster) {
        //
        addToBot(new ApplyPowerAction(abstractPlayer, abstractPlayer,
                new MemoryWithHer(abstractPlayer, this.magicNumber), this.magicNumber));

        // 恢复能量
        addToBot(new GainEnergyAction(this.magicNumber));

        // 抽牌
        addToBot(new DrawCardAction(abstractPlayer, this.magicNumber));

        // 创建 LookBackDarkSlient_Roland 并加入手牌
        LookBackDarkSlient_Roland lookBack = new LookBackDarkSlient_Roland();
        if (this.upgraded) {
            lookBack.upgrade(); // 如果当前卡牌升级了，也升级 LookBackDarkSlient_Roland
        }
        addToBot(new MakeTempCardInHandAction(lookBack, true));
    }
}
