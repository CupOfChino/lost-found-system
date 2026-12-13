package cards;

import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.echo.Echoes;

public class DeepBreath_Roland extends EchoCard {
    public static final String ID = "DeepBreath_Roland";

    public DeepBreath_Roland() {
        super(ID, 2, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF);
        block = baseBlock = 11;
    }

    @Override public AbstractCard makeCopy() { return new DeepBreath_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(4);
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        block(p);
        Echoes.spendSmoke(p, 2, new DrawCardAction(p, 2));
    }
}
