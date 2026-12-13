package cards;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import powers.*;
import roland.echo.Echoes;
import roland.echo.Kind;

public class MemoryZwei_Roland extends EchoCard {
    public static final String ID = "MemoryZwei_Roland";

    public MemoryZwei_Roland() {
        super(ID, 2, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF);
        magicNumber = baseMagicNumber = 4;
    }

    @Override public AbstractCard makeCopy() { return new MemoryZwei_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(2);
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        Echoes.buff(new CounterAttack(p, magicNumber));
        Echoes.summon(Kind.ZWEI);
    }
}
