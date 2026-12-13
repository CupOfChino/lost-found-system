package cards;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.echo.Echoes;
import roland.echo.Kind;

public class MemorySun_Roland extends EchoCard {
    public static final String ID = "MemorySun_Roland";

    public MemorySun_Roland() {
        super(ID, 1, CardType.ATTACK, CardRarity.UNCOMMON, CardTarget.ENEMY);
        damage = baseDamage = 5;
    }

    @Override public AbstractCard makeCopy() { return new MemorySun_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        attack(p, m);
        Echoes.summon(Kind.DAWN);
    }
}
