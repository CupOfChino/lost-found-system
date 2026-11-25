package cards.Algaria;

import basemod.abstracts.CustomCard;
import cards.optionCards.*;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.watcher.ChooseOneAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;

import java.util.ArrayList;

public class MyFriends_Algaria extends CustomCard {

    private static final String ID = "MyFriends_Algaria";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    private static final String IMG_PATH = "img/cards_Roland/cards_Algaria/MyFriends_Algaria.png";
    private static final int COST = 1;

    public MyFriends_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.SKILL, AbstractCardEnum.Algaria_COLOR, CardRarity.UNCOMMON, CardTarget.SELF);
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        ArrayList<AbstractCard> choices = new ArrayList<>();

        choices.add(new SharpSir_Algaria());
        choices.add(new MissMermaid_Algaria());
        addToBot((AbstractGameAction)new ChooseOneAction(choices));
    }

    @Override
    public AbstractCard makeCopy() {
        return new MyFriends_Algaria();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgraded = true;
            name = NAME;
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
            this.isEthereal = false;
        }
    }
}
