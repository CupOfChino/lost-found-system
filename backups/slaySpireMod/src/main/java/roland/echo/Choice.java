package roland.echo;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.watcher.ChooseOneAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import java.util.ArrayList;
import roland.patches.AbstractCardEnum;

/** Ephemeral buttons only. The selected unit is captured by identity, never by slot. */
final class Choice extends CustomCard {
    private final String art;
    private final Runnable select;
    Choice(String art, String title, String body, Runnable action) {
        super("roland:echoOption:"+art+title, title, "img/cards_Roland/"+art+".png", -2, body,
              CardType.SKILL, AbstractCardEnum.Roland_COLOR, CardRarity.SPECIAL, CardTarget.NONE);
        this.art = art;
        select = action;
    }
    @Override public void upgrade() { }
    @Override public void use(AbstractPlayer p, AbstractMonster m) { onChoseThisOption(); }
    @Override public void onChoseThisOption() { select.run(); }
    @Override public AbstractCard makeCopy() { return new Choice(art, name, rawDescription, select); }

    static void open(ArrayList<AbstractCard> options) {
        if (options.size() == 1) options.get(0).onChoseThisOption();
        else if (!options.isEmpty()) AbstractDungeon.actionManager.addToTop(new ChooseOneAction(options));
    }
}
