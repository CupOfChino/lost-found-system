package cards.optionCards;


import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;
import powers.BandInChiefOther;

public class ChooseBandInChiefOther extends CustomCard {
    public static final String ID = "ChooseBandInChiefOther";
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/BandInChief_Algaria.png";

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("ChooseBandInChiefOther");

    public ChooseBandInChiefOther() {
        super(ID, cardStrings.NAME, IMG_PATH, -2, cardStrings.DESCRIPTION, CardType.POWER, AbstractCardEnum.Algaria_COLOR, CardRarity.SPECIAL, AbstractCard.CardTarget.NONE);
    }

    public void use(AbstractPlayer p, AbstractMonster m) {}

    public void onChoseThisOption() {
        addToBot(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player,
                new BandInChiefOther(AbstractDungeon.player, 1), 1));
    }

    public void upgrade() {}

    public AbstractCard makeCopy() {
        return new ChooseBandInChiefOther();
    }
}
