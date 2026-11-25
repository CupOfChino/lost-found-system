package cards.Algaria;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import roland.patches.AbstractCardEnum;
import powers.Smoke;
import powers.ThoughtGears;

public class Steam_Eruption_Algaria extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Steam_Eruption_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/Steam_Eruption_Algaria.png";
    private static final int COST = 1;
    public static final int BASE_MAGIC = 3;
    public static final int UPGRADE_MAGIC = 2;
    public static final String ID = "Steam_Eruption_Algaria";

    public Steam_Eruption_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.SKILL, AbstractCardEnum.Algaria_COLOR, CardRarity.UNCOMMON, CardTarget.ALL_ENEMY);
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
    }

    @Override
    public AbstractCard makeCopy() {
        return new Steam_Eruption_Algaria();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeMagicNumber(UPGRADE_MAGIC);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        int thoughtGearsAmount = 0;
        for (AbstractPower power : p.powers) {
            if (power.ID.equals("roland:ThoughtGears")) {
                thoughtGearsAmount = power.amount;
                break;
            }
        }

        int smokeAmountOnSelf = magicNumber - (thoughtGearsAmount / 5);

        addToBot(new ApplyPowerAction(p, p, new Smoke(p, Math.max(smokeAmountOnSelf, 0)), Math.max(smokeAmountOnSelf, 0)));

        for (AbstractMonster monster : AbstractDungeon.getCurrRoom().monsters.monsters) {
            if (!monster.isDeadOrEscaped()) {
                addToBot(new ApplyPowerAction(monster, p, new Smoke(monster, magicNumber), magicNumber));
            }
        }

        //addToBot(new ApplyPowerAction(p, p, new ThoughtGears(p, magicNumber), magicNumber));
    }
}
