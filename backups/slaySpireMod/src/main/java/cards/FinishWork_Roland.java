package cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;

public class FinishWork_Roland extends EchoCard {
    public static final String ID = "FinishWork_Roland";

    public FinishWork_Roland() {
        super(ID, 1, CardType.ATTACK, CardRarity.UNCOMMON, CardTarget.ENEMY);
        damage = baseDamage = 7;
    }

    @Override public AbstractCard makeCopy() { return new FinishWork_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        int spent = (freeToPlay() || isInAutoplay) ? 0 : Math.max(0, costForTurn);
        int amount = EnergyPanel.totalCount <= spent ? damage*2 : damage;
        addToBot(new DamageAction(m, new DamageInfo(p, amount, damageTypeForTurn), AbstractGameAction.AttackEffect.SLASH_HEAVY));
    }
}
