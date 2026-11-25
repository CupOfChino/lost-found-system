package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;
import powers.Durandal;

public class Durandal_Breakthrough_Shackles_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Durandal_Breakthrough_Shackles_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "Durandal_Breakthrough_Shackles_Roland";
    public static final String IMG_PATH = "img/cards_Roland/Durandal_Breakthrough_Shackles_Roland.png";

    public static final int BASEMAGIC = 2;


    public Durandal_Breakthrough_Shackles_Roland() {
        super(ID, NAME, IMG_PATH, 1, DESCRIPTION, CardType.SKILL, AbstractCardEnum.Roland_COLOR, CardRarity.RARE, CardTarget.SELF);
        this.magicNumber = this.baseMagicNumber = BASEMAGIC;
        this.exhaust = true;
    }

    @Override
    public AbstractCard makeCopy() {
        return new Durandal_Breakthrough_Shackles_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            rawDescription = UPGRADE_DESCRIPTION;
            this.exhaust = false;
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        Durandal durandal = (Durandal) p.getPower(Durandal.POWER_ID);

        if (durandal != null) {
            int doubledAmount = durandal.amount * 2;

            // 设置新的层数（确保不超过上限）
            if (doubledAmount > 999) {
                doubledAmount = 999;
            }

            addToBot(new ApplyPowerAction(p, p, new Durandal(p, doubledAmount - durandal.amount), doubledAmount - durandal.amount));
        }
    }
}
