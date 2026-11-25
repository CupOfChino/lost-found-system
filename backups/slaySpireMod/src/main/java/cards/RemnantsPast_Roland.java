package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;
import powers.RemnantsPast;
import powers.Resonance;
import powers.Revenge;

public class RemnantsPast_Roland extends CustomCard {

    public static final String ID = "RemnantsPast_Roland";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/RemnantsPast_Roland.png";

    //private static final int BASEMAGIC = 1;

    public RemnantsPast_Roland() {
        super(ID, NAME, IMG_PATH, 2, DESCRIPTION,
                CardType.POWER,
                AbstractCardEnum.Roland_COLOR,
                CardRarity.UNCOMMON,
                CardTarget.SELF);

        //this.baseMagicNumber = this.magicNumber = BASEMAGIC;
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeBaseCost(1);
            initializeDescription();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new RemnantsPast_Roland();
    }

    @Override
    public void use(AbstractPlayer abstractPlayer, AbstractMonster abstractMonster) {
        addToBot(new ApplyPowerAction(abstractPlayer, abstractPlayer, new RemnantsPast(abstractPlayer, 1)));
    }
}
