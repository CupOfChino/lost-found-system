package cards;

import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.echo.Echoes;

public class DarkPower_Roland extends EchoCard {
    public static final String ID = "DarkPower_Roland";

    public DarkPower_Roland() {
        super(ID, 1, CardType.SKILL, CardRarity.COMMON, CardTarget.SELF);
        exhaust = true;
    }

    @Override public AbstractCard makeCopy() { return new DarkPower_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBaseCost(0);
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new LoseHPAction(p, p, 3));
        addToBot(new DrawCardAction(p, 3));
        Echoes.choose(Echoes.Order.BIND);
    }
}
