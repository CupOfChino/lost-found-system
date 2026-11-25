package cards.Algaria;

import patches.BlueResonance;
import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;
import patches.CardsTagsEnum;
import powers.Blue;
import powers.Vibrate;

public class Resonating_Algaria extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Resonating_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/Resonating_Algaria.png";
    private static final int COST = 0;
    public static final int BASE_MAGIC = 1;
    public static final int UPGRADE_MAGIC = 1;
    public static final String ID = "Resonating_Algaria";

    public Resonating_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.SKILL, AbstractCardEnum.Algaria_COLOR, CardRarity.BASIC, CardTarget.ENEMY);
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
        this.block = this.baseBlock = 6;
        this.isInnate = true;
        this.tags.add(CardsTagsEnum.GrantsBlueResonance);
    }

    @Override
    public AbstractCard makeCopy() {
        return new Resonating_Algaria();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeMagicNumber(UPGRADE_MAGIC);
            rawDescription = UPGRADE_DESCRIPTION;
            upgradeBlock(3);
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        if (!p.hasPower(Blue.POWER_ID)) {
            addToBot(new ApplyPowerAction(p, p, new Blue(p), 1));
        }

        if (BlueResonance.triggered(this)) {
            AbstractDungeon.actionManager.addToBottom(new GainEnergyAction(1));
            AbstractDungeon.actionManager.addToBottom(new GainBlockAction(p, p, block));
        }
        if (m.hasPower(Vibrate.POWER_ID)) {
            Vibrate vibrate = (Vibrate)m.getPower(Vibrate.POWER_ID);
            vibrate.increaseStacks(magicNumber);
        } else {
            AbstractDungeon.actionManager.addToBottom(
                    new ApplyPowerAction(m, p, new Vibrate(m, magicNumber), magicNumber,true)
            );
        }
    }
}
