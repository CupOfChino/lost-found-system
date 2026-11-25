package cards.Algaria;

import patches.BlueResonance;
import actions.ReduceVibrateAndDrawAction;
import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;

public class RhythmSwitching_Algaria extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("RhythmSwitching_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/RhythmSwitching_Algaria.png";
    private static final int COST = 1;
    private static final int BASE_MAGIC = 2;
    private static final int UPGRDE_MAGIC = 1;

    public static final String ID = "RhythmSwitching_Algaria";
    public RhythmSwitching_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.SKILL, AbstractCardEnum.Algaria_COLOR, CardRarity.UNCOMMON, CardTarget.ENEMY);
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
        this.exhaust = true;
    }

    @Override
    public AbstractCard makeCopy() {
        return new RhythmSwitching_Algaria();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            rawDescription = UPGRADE_DESCRIPTION;
            upgradeMagicNumber(UPGRDE_MAGIC);
            this.exhaust = false;
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        if (BlueResonance.triggered(this)) {
            addToBot(new DrawCardAction(p, this.magicNumber));
        }
        addToBot(new ReduceVibrateAndDrawAction(m, p));
    }
}
