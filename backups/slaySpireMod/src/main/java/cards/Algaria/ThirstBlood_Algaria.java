package cards.Algaria;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;
import powers.Blood;
import powers.ThirstBlood;
import powers.WolfTime;

public class ThirstBlood_Algaria extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("ThirstBlood_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/ThirstBlood_Algaria.png";
    private static final int COST = 3;
    public static final String ID = "ThirstBlood_Algaria";

    public ThirstBlood_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.POWER, AbstractCardEnum.Algaria_COLOR, CardRarity.RARE, CardTarget.SELF);
    }

    @Override
    public AbstractCard makeCopy() {
        return new ThirstBlood_Algaria();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeBaseCost(2);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new ApplyPowerAction(p, p, new ThirstBlood(p)));
        addToBot(new ApplyPowerAction(p,p,new Blood(p,10)));
    }
}
