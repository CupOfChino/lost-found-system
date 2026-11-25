package cards;

import actions.RandomCopyAndPlayCardAction;
import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;

public class BESH_Roland extends CustomCard {
    public static final String ID = "BESH_Roland";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/BESH_Roland.png";

    private static final int BASEMAGIC = 1;

    private static final int UPGRADE_MAGIC = 1;

    public BESH_Roland() {
        super(ID, NAME, IMG_PATH, 1, DESCRIPTION,
                CardType.SKILL,
                AbstractCardEnum.Roland_COLOR,
                CardRarity.UNCOMMON,
                CardTarget.SELF);

        this.baseMagicNumber = this.magicNumber = BASEMAGIC;
        this.cardsToPreview = (AbstractCard) new Furious_Roland();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            //upgradeBaseCost(0);
            this.upgradeMagicNumber(UPGRADE_MAGIC);
            initializeDescription();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new BESH_Roland();
    }

    @Override
    public void use(AbstractPlayer abstractPlayer, AbstractMonster abstractMonster) {
        addToBot(new RandomCopyAndPlayCardAction(abstractPlayer, 1));
        if (upgraded) {
            addToBot(new RandomCopyAndPlayCardAction(abstractPlayer, 1));
        }
    }
}
