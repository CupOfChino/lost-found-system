package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;
import powers.FinishWork;

public class FinishWork_Roland extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("FinishWork_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "FinishWork_Roland";
    public static final String IMG_PATH = "img/cards_Roland/FinishWork_Roland.png";

    public FinishWork_Roland() {
        super(ID, NAME, IMG_PATH, 1, DESCRIPTION,
                CardType.SKILL,
                AbstractCardEnum.Roland_COLOR,
                CardRarity.UNCOMMON,
                CardTarget.SELF);

    }

    @Override
    public AbstractCard makeCopy() {
        //复制卡牌时触发
        return new FinishWork_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new ApplyPowerAction(p, p, new FinishWork(p, 1), 1));
        if (upgraded) {
            addToBot(new DrawCardAction(p, 1));
        }
    }
}

