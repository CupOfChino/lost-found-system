package cards;

import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.*;
import roland.echo.Echoes;
import roland.echo.Kind;

public class MemoryBlue_Roland extends EchoCard {
    public static final String ID = "MemoryBlue_Roland";

    public MemoryBlue_Roland() {
        super(ID, 1, CardType.SKILL, CardRarity.RARE, CardTarget.ENEMY);
        magicNumber = baseMagicNumber = 1;
        exhaust = true;
    }

    @Override public AbstractCard makeCopy() { return new MemoryBlue_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(1);
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new ApplyPowerAction(m, p, new StrengthPower(m,-magicNumber),-magicNumber));
        if (!m.hasPower(ArtifactPower.POWER_ID)) addToBot(new ApplyPowerAction(m, p, new GainStrengthPower(m, magicNumber), magicNumber));
        Echoes.summon(Kind.BLUE);
    }
}
