package cards;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.echo.Echoes;

public class Boundary_Roland extends EchoCard {
    public static final String ID = "Boundary_Roland";

    public Boundary_Roland() {
        super(ID, 0, CardType.ATTACK, CardRarity.SPECIAL, CardTarget.ENEMY);
        damage = baseDamage = 4;
        exhaust = true;
    }

    @Override public AbstractCard makeCopy() { return new Boundary_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        Echoes.boundary(p, m, this);
    }
}
