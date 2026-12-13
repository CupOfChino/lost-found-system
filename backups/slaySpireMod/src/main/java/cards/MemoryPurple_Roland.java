package cards;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.echo.Echoes;
import roland.echo.Kind;

public class MemoryPurple_Roland extends EchoCard {
    public static final String ID = "MemoryPurple_Roland";

    public MemoryPurple_Roland() {
        super(ID, 2, CardType.ATTACK, CardRarity.RARE, CardTarget.ENEMY);
        damage = baseDamage = 10;
        isEthereal = true;
    }

    @Override public AbstractCard makeCopy() { return new MemoryPurple_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(4);
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        attack(p, m);
        Echoes.summon(Kind.VIOLET);
    }
}
