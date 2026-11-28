package cards.Algaria;

import patches.BlueResonance;
import actions.FinaleAction;
import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;

public class Finale_Algaria extends CustomCard implements BlueResonance.BonusDamage {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Finale_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/Finale_Algaria.png";
    private static final int COST = 2;

    private static final int BASEDAMAGE = 16;

    private static final int BASEMAGIC = 5;
    private static final int UPGRADE_MAGIC = 2;

    public static final String ID = "Finale_Algaria";
    public Finale_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.ATTACK, AbstractCardEnum.Algaria_COLOR, CardRarity.SPECIAL, CardTarget.ALL_ENEMY);
        this.damage = this.baseDamage = BASEDAMAGE;
        this.magicNumber = this.baseMagicNumber = BASEMAGIC;
    }

    @Override
    public AbstractCard makeCopy() {
        return new Finale_Algaria();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeDamage(4);
            upgradeMagicNumber(UPGRADE_MAGIC);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public int resonanceBonusDamage() {
        return 10;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        int hitDamage = damage + (BlueResonance.triggered(this) ? resonanceBonusDamage() : 0);
        AbstractDungeon.actionManager.addToBottom(new FinaleAction(p, hitDamage, this.magicNumber));
    }
}
