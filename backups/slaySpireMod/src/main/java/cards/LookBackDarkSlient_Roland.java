package cards;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.echo.Echoes;
import roland.echo.Kind;
import roland.echo.Pages;

public class LookBackDarkSlient_Roland extends EchoCard {
    public static final String ID = "LookBackDarkSlient_Roland";

    public LookBackDarkSlient_Roland() {
        super(ID, 3, CardType.SKILL, CardRarity.RARE, CardTarget.SELF);
        exhaust = true;
    }

    @Override public AbstractCard makeCopy() { return new LookBackDarkSlient_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        Pages.give(upgraded);
        Echoes.summon(Kind.WHITE);
    }
}
