package cards;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import powers.*;
import roland.echo.Echoes;

public class RemnantsPast_Roland extends EchoCard {
    public static final String ID = "RemnantsPast_Roland";

    public RemnantsPast_Roland() {
        super(ID, 2, CardType.POWER, CardRarity.RARE, CardTarget.SELF);
        isEthereal = true;
    }

    @Override public AbstractCard makeCopy() { return new RemnantsPast_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        isEthereal = false;
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        Echoes.buff(new RemnantsPast(p, 1));
    }
}
