package cards;

import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.echo.Echoes;

public class YardToYard_Roland extends EchoCard {
    public static final String ID = "YardToYard_Roland";

    public YardToYard_Roland() {
        super(ID, 1, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF);
        block = baseBlock = 5;
        exhaust = true;
    }

    @Override public AbstractCard makeCopy() { return new YardToYard_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(3);
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        block(p);
        addToBot(new DrawCardAction(p, 1));
        Echoes.choose(Echoes.Order.REPRISE);
    }
}
