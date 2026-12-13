package cards;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.echo.Echoes;
import roland.echo.Kind;

public class MemoryDeath_Roland extends EchoCard {
    public static final String ID = "MemoryDeath_Roland";

    public MemoryDeath_Roland() {
        super(ID, 1, CardType.ATTACK, CardRarity.RARE, CardTarget.ENEMY);
        damage = baseDamage = 4;
        magicNumber = baseMagicNumber = 2;
    }

    @Override public AbstractCard makeCopy() { return new MemoryDeath_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(1);
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        for (int i=0; i<magicNumber; i++) attack(p, m);
        Echoes.summon(Kind.SHI);
    }
}
