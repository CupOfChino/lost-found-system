package cards.Algaria;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.WeakPower;
import roland.patches.AbstractCardEnum;
import powers.Fire;

public class Shackled_Algaria extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Shackled_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/Shackled_Algaria.png";
    private static final int COST = 1;
    public static final int BASE_MAGIC = 5;
    public static final int UPGRADE_MAGIC = 2;
    public static final String ID = "Shackled_Algaria";

    public Shackled_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.SKILL, AbstractCardEnum.Algaria_COLOR, CardRarity.UNCOMMON, CardTarget.ENEMY);
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
        this.exhaust = true;
    }

    @Override
    public AbstractCard makeCopy() {
        return new Shackled_Algaria();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeMagicNumber(-UPGRADE_MAGIC);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        if (m != null) {
            int weakAmount;
            AbstractPower firePower = m.getPower(Fire.POWER_ID);
            if (!upgraded) {
                if (firePower != null && firePower.amount >= 5) {
                    weakAmount = firePower.amount / 5 + 1;
                } else {
                    weakAmount = 1;
                }
                addToBot(new ApplyPowerAction(m, p, new WeakPower(m, weakAmount, false), weakAmount));
            } else {
                if (firePower != null && firePower.amount >= 3) {
                    weakAmount = firePower.amount / 3 + 1;
                } else {
                    weakAmount = 1;
                }
                addToBot(new ApplyPowerAction(m, p, new WeakPower(m, weakAmount, false), weakAmount));

            }


        }
    }
}
