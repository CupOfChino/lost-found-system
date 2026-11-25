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
import com.megacrit.cardcrawl.powers.IntangiblePlayerPower;
import roland.patches.AbstractCardEnum;
import powers.Durandal;
import powers.Durandal_Restrictions_lifted;

public class Durandal_Restrictions_lifted_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Durandal_Restrictions_lifted_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "Durandal_Restrictions_lifted_Roland";
    public static final String IMG_PATH = "img/cards_Roland/Durandal_Restrictions_lifted_Roland.png";

    public static final int BASEMAGIC = 4;
    public static final int UPGRADE_MAGIC = 4;


    public Durandal_Restrictions_lifted_Roland() {
        super(ID, NAME, IMG_PATH, 3, DESCRIPTION, CardType.POWER, AbstractCardEnum.Roland_COLOR, CardRarity.RARE, CardTarget.SELF);
        this.magicNumber = this.baseMagicNumber = BASEMAGIC;
    }

    @Override
    public AbstractCard makeCopy() {
        return new Durandal_Restrictions_lifted_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeMagicNumber(UPGRADE_MAGIC);
            upgradeBaseCost(2);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot((AbstractGameAction)new ApplyPowerAction((AbstractCreature)p, (AbstractCreature)p, (AbstractPower)new Durandal((AbstractCreature)p, this.magicNumber), this.magicNumber));
        addToBot((AbstractGameAction)new ApplyPowerAction((AbstractCreature)p, (AbstractCreature)p, (AbstractPower)new Durandal_Restrictions_lifted((AbstractCreature)p)));
    }
}
