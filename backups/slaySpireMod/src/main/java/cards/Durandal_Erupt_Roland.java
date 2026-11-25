package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import roland.patches.AbstractCardEnum;
import powers.Durandal;
import powers.Durandal_Erupt;

public class Durandal_Erupt_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Durandal_Erupt_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "Durandal_Erupt_Roland";
    public static final String IMG_PATH = "img/cards_Roland/Durandal_Erupt_Roland.png";

    public static final int BASEMAGIC = 1;
    public static final int UPGRADE_MAGIC = 1;


    public Durandal_Erupt_Roland() {
        super(ID, NAME, IMG_PATH, 2, DESCRIPTION, CardType.SKILL, AbstractCardEnum.Roland_COLOR, CardRarity.RARE, CardTarget.SELF);
        this.magicNumber = this.baseMagicNumber = BASEMAGIC;
    }

    @Override
    public AbstractCard makeCopy() {
        return new Durandal_Erupt_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeMagicNumber(UPGRADE_MAGIC);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot((AbstractGameAction)new ApplyPowerAction((AbstractCreature)p, (AbstractCreature)p, (AbstractPower)new Durandal_Erupt((AbstractCreature)p, this.magicNumber), this.magicNumber));
    }
}
