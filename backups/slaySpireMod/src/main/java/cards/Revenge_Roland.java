package cards;

import actions.Revenge_Roland_Music;
import actions.Unquenchable_Roland_ChangeMusicScence_Action;
import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import roland.patches.AbstractCardEnum;
import patches.CardsTagsEnum;
import powers.DarkSlientCount;
import powers.Revenge;

public class Revenge_Roland extends CustomCard  {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Revenge_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "Revenge_Roland";
    public static final String IMG_PATH = "img/cards_Roland/Revenge_Roland.png";

    public Revenge_Roland() {
        super(ID, NAME, IMG_PATH, 3, DESCRIPTION, CardType.POWER, AbstractCardEnum.Roland_COLOR, CardRarity.RARE, CardTarget.SELF);
    }

    @Override
    public AbstractCard makeCopy() {
        return new Revenge_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeBaseCost(2);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer abstractPlayer, AbstractMonster abstractMonster) {
        addToBot(new ApplyPowerAction(abstractPlayer, abstractPlayer, new Revenge(abstractPlayer, 1)));
        addToBot(new Revenge_Roland_Music());
    }
}
