package cards;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.echo.Echoes;

public class Cannibalism_Roland extends EchoCard {
    public static final String ID = "Cannibalism_Roland";

    public Cannibalism_Roland() {
        super(ID, 1, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF);
    }

    @Override public AbstractCard makeCopy() { return new Cannibalism_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBaseCost(0);
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        Echoes.doubleTurn();
    }
}
