package cards.optionCards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.DexterityPower;
import roland.patches.AbstractCardEnum;
import powers.Contracts_Strength;

public class StrengthContracts_Algaria extends CustomCard {
    public static final String ID = "StrengthContracts_Algaria";
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/StrengthContracts_Algaria.png";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("StrengthContracts_Algaria");

    public StrengthContracts_Algaria() {
        super(ID, cardStrings.NAME, IMG_PATH, -2, cardStrings.DESCRIPTION, AbstractCard.CardType.POWER, AbstractCardEnum.Algaria_COLOR, AbstractCard.CardRarity.SPECIAL, AbstractCard.CardTarget.NONE);
        this.baseMagicNumber = 1;
        this.magicNumber = this.baseMagicNumber;
    }

    public void use(AbstractPlayer p, AbstractMonster m) {
        onChoseThisOption();
    }

    public void onChoseThisOption() {
        AbstractPlayer p = AbstractDungeon.player;
        addToBot((AbstractGameAction)new ApplyPowerAction((AbstractCreature)p, (AbstractCreature)p, (AbstractPower)new Contracts_Strength(p)));
        addToBot((AbstractGameAction)new ApplyPowerAction((AbstractCreature)p, (AbstractCreature)p, (AbstractPower)new DexterityPower((AbstractCreature)p, 2), 2));
    }

    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeMagicNumber(1);
        }
    }

    public AbstractCard makeCopy() {
        return new StrengthContracts_Algaria();
    }
}