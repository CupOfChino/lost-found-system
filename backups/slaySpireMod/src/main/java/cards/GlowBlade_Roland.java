package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;
import powers.GlowBlade;

public class GlowBlade_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("GlowBlade_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "GlowBlade_Roland";
    public static final String IMG_PATH = "img/cards_Roland/GlowBlade_Roland.png";

    private static final int COST = 2;
    private static final int LAYER_AMOUNT = 2;
    //private static final int UPGRADE_LAYER_AMOUNT = 2;

    public GlowBlade_Roland() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION,
                CardType.POWER,
                AbstractCardEnum.Roland_COLOR,
                CardRarity.UNCOMMON,
                CardTarget.SELF);

        this.magicNumber = this.baseMagicNumber = LAYER_AMOUNT;
    }

    @Override
    public AbstractCard makeCopy() {
        return new GlowBlade_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeBaseCost(1);
            this.rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        this.addToBot(new ApplyPowerAction(p, p, new GlowBlade(p, this.magicNumber), this.magicNumber));
    }
}