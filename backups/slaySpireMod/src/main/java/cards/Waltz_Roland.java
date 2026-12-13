package cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import powers.*;
import roland.echo.Echoes;

public class Waltz_Roland extends EchoCard {
    public static final String ID = "Waltz_Roland";

    public Waltz_Roland() {
        super(ID, 0, CardType.ATTACK, CardRarity.SPECIAL, CardTarget.ALL_ENEMY);
        damage = baseDamage = 10;
        isMultiDamage = true;
        exhaust = true;
    }

    @Override public AbstractCard makeCopy() { return new Waltz_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DamageAllEnemiesAction(p, multiDamage, damageTypeForTurn, AbstractGameAction.AttackEffect.SLASH_HORIZONTAL));
        Echoes.buff(new Durandal(p, 10));
        Echoes.whiteWaltz();
    }
}
