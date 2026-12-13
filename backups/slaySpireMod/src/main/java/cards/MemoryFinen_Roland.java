package cards;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.echo.Echoes;
import roland.echo.Kind;

public class MemoryFinen_Roland extends EchoCard {
    public static final String ID = "MemoryFinen_Roland";

    public MemoryFinen_Roland() {
        super(ID, 1, CardType.SKILL, CardRarity.COMMON, CardTarget.SELF);
        block = baseBlock = 4;
        exhaust = true;
    }

    @Override public AbstractCard makeCopy() { return new MemoryFinen_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(3);
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        block(p);
        Echoes.summon(Kind.FINN);
    }
}
