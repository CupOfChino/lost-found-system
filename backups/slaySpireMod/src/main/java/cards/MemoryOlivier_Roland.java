package cards;

import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.echo.Echoes;
import roland.echo.Kind;

public class MemoryOlivier_Roland extends EchoCard {
    public static final String ID = "MemoryOlivier_Roland";

    public MemoryOlivier_Roland() {
        super(ID, 1, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF);
        magicNumber = baseMagicNumber = 1;
        exhaust = true;
    }

    @Override public AbstractCard makeCopy() { return new MemoryOlivier_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(1);
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DrawCardAction(p, magicNumber));
        Echoes.summon(Kind.OLIVIER);
    }
}
