package cards.Algaria;

import patches.BlueResonance;
import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.WeakPower;
import roland.patches.AbstractCardEnum;

public class No_Fear_Regrets_Algaria extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("No_Fear_Regrets_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/No_Fear_Regrets_Algaria.png";
    private static final int COST = 1;
    private static final int BASE_DAMAGE = 5;
    private static final int UPGRADE_DAMAGE = 2;
    private static final int BASE_MAGIC = 3;
    private static final int UPGRADE_MAGIC = 2;

    public static final String ID = "No_Fear_Regrets_Algaria";

    public No_Fear_Regrets_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.ATTACK, AbstractCardEnum.Algaria_COLOR, CardRarity.COMMON, CardTarget.ENEMY);
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
        this.damage = this.baseDamage = BASE_DAMAGE;
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeMagicNumber(UPGRADE_MAGIC);
            upgradeDamage(UPGRADE_DAMAGE);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new No_Fear_Regrets_Algaria();
    }


    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        if (m == null) return;
        if (BlueResonance.triggered(this)) {
            addToTop(new ApplyPowerAction(m, p, new WeakPower(m, 1, false), 1));
        }
        AbstractPower weak = m.getPower(WeakPower.POWER_ID);
        int hitDamage = damage + (weak == null ? 0 : weak.amount * magicNumber);
        addToBot(new DamageAction(m, new DamageInfo(p, hitDamage, DamageInfo.DamageType.NORMAL)));
    }
}
