package cards.Algaria;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;
import patches.CardsTagsEnum;

import static patches.BattleState.blueCheckTriggerCount;

public class ScytheOfResonance_Algaria extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("ScytheOfResonance_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/ScytheOfResonance_Algaria.png";
    private static final int COST = 1;
    private static final int BASEDAMAGE = 10;
    public static final int BASE_MAGIC = 2;
    public static final int UPGRADE_MAGIC = 1;
    public static final String ID = "ScytheOfResonance_Algaria";

    public ScytheOfResonance_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.ATTACK, AbstractCardEnum.Algaria_COLOR, CardRarity.UNCOMMON, CardTarget.ENEMY);
        this.tags.add(CardsTagsEnum.CannotTriggerBlueResonance);
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
        this.damage = this.baseDamage = BASEDAMAGE;
    }

    @Override
    public AbstractCard makeCopy() {
        return new ScytheOfResonance_Algaria();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeMagicNumber(UPGRADE_MAGIC);
            upgradeDamage(2);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        int totalDamage = this.damage + (blueCheckTriggerCount * this.magicNumber);

        AbstractDungeon.actionManager.addToBottom(new DamageAction(
                m,
                new DamageInfo(p, totalDamage, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.SLASH_HORIZONTAL
        ));
    }

    @Override
    public void applyPowers(){
        super.applyPowers();
        int count = blueCheckTriggerCount;
        this.rawDescription = upgraded ? UPGRADE_DESCRIPTION : DESCRIPTION;
        this.rawDescription += cardStrings.EXTENDED_DESCRIPTION[0] + count;
        this.rawDescription += cardStrings.EXTENDED_DESCRIPTION[1];
        this.rawDescription += cardStrings.EXTENDED_DESCRIPTION[2] + count*magicNumber;
        this.rawDescription += cardStrings.EXTENDED_DESCRIPTION[3];
        initializeDescription();
    }

}
