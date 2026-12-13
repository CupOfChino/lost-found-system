package cards;

import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import powers.*;
import roland.echo.Echoes;

public class Pipe_Roland extends EchoCard {
    public static final String ID = "Pipe_Roland";

    public Pipe_Roland() {
        super(ID, 1, CardType.SKILL, CardRarity.COMMON, CardTarget.SELF);
        magicNumber = baseMagicNumber = 2;
    }

    @Override public AbstractCard makeCopy() { return new Pipe_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(1);
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new GainEnergyAction(1));
        Echoes.buff(new Smoke(p, magicNumber));
    }
}
