package cards;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.echo.Echoes;

public class SmokeJet_Roland extends EchoCard {
    public static final String ID = "SmokeJet_Roland";

    public SmokeJet_Roland() {
        super(ID, 3, CardType.ATTACK, CardRarity.RARE, CardTarget.ENEMY);
        damage = baseDamage = 17;
    }

    @Override public AbstractCard makeCopy() { return new SmokeJet_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(8);
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        attack(p, m);
        Echoes.doubleSmoke(m);
    }
}
