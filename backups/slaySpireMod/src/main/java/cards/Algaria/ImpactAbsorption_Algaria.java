package cards.Algaria;

import patches.BlueResonance;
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
import com.megacrit.cardcrawl.powers.BufferPower;
import roland.patches.AbstractCardEnum;
import powers.Vibrate;

public class ImpactAbsorption_Algaria extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("ImpactAbsorption_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/ImpactAbsorption_Algaria.png";
    private static final int COST = 2;
    private static final int BASE_MAGIC = 2;
    private static final int UPGRADE_MAGIC = 1;
    public static final String ID = "ImpactAbsorption_Algaria";
    public ImpactAbsorption_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.POWER, AbstractCardEnum.Algaria_COLOR, CardRarity.UNCOMMON, CardTarget.ENEMY);
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
    }

    @Override
    public AbstractCard makeCopy() {
        return new ImpactAbsorption_Algaria();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeMagicNumber(-UPGRADE_MAGIC);
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        if (BlueResonance.triggered(this)) {
            if (m != null && !m.isDeadOrEscaped() && m.hasPower(Vibrate.POWER_ID)) {
                Vibrate vibrate = (Vibrate) m.getPower(Vibrate.POWER_ID);
                if (vibrate.amount > 0) {
                    vibrate.decreaseStacks(magicNumber);
                }
            }
            addToBot((AbstractGameAction)new ApplyPowerAction((AbstractCreature)p, (AbstractCreature)p, (AbstractPower)new BufferPower((AbstractCreature)p, 2), 2));
        } else {
            addToBot((AbstractGameAction)new ApplyPowerAction((AbstractCreature)p, (AbstractCreature)p, (AbstractPower)new BufferPower((AbstractCreature)p, 1), 1));
        }
    }
}
