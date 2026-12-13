package cards;

import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import powers.*;
import roland.echo.Echoes;

public class MemoryWithHer_Roland extends EchoCard {
    public static final String ID = "MemoryWithHer_Roland";

    public MemoryWithHer_Roland() {
        super(ID, 0, CardType.SKILL, CardRarity.RARE, CardTarget.SELF);
        magicNumber = baseMagicNumber = 1;
        exhaust = true;
    }

    @Override public AbstractCard makeCopy() { return new MemoryWithHer_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(1);
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        Echoes.buff(new MemoryWithHer(p, magicNumber));
        addToBot(new GainEnergyAction(magicNumber));
        addToBot(new DrawCardAction(p, magicNumber));
    }
}
