package cards;

import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import powers.*;
import roland.echo.Echoes;

public class HiddenBlade_Roland extends EchoCard {
    public static final String ID = "HiddenBlade_Roland";

    public HiddenBlade_Roland() {
        super(ID, 1, CardType.ATTACK, CardRarity.COMMON, CardTarget.ENEMY);
        damage = baseDamage = 7;
    }

    @Override public AbstractCard makeCopy() { return new HiddenBlade_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        attack(p, m);
        Echoes.spendSmoke(p, 3, new ApplyPowerAction(p, p, new Durandal(p, 6), 6));
    }
}
