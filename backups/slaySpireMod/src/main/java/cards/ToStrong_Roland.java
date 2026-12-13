package cards;

import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class ToStrong_Roland extends EchoCard {
    public static final String ID = "ToStrong_Roland";

    public ToStrong_Roland() {
        super(ID, 0, CardType.SKILL, CardRarity.SPECIAL, CardTarget.SELF);
        exhaust = true;
    }

    @Override public AbstractCard makeCopy() { return new ToStrong_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new GainEnergyAction(1));
        addToBot(new DrawCardAction(p, 1));
    }
}
