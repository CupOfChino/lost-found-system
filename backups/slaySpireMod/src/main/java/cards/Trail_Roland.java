package cards;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import powers.*;
import roland.echo.Echoes;

public class Trail_Roland extends EchoCard {
    public static final String ID = "Trail_Roland";

    public Trail_Roland() {
        super(ID, 2, CardType.SKILL, CardRarity.COMMON, CardTarget.SELF);
        magicNumber = baseMagicNumber = 2;
    }

    @Override public AbstractCard makeCopy() { return new Trail_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(2);
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        Echoes.buff(new Smoke(p, magicNumber));
        Echoes.trail(p);
    }
}
