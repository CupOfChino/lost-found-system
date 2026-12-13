package cards;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.echo.Echoes;

public class DecisiveBattle_Roland extends EchoCard {
    public static final String ID = "DecisiveBattle_Roland";

    public DecisiveBattle_Roland() {
        super(ID, 1, CardType.ATTACK, CardRarity.COMMON, CardTarget.ENEMY);
        damage = baseDamage = 5;
        magicNumber = baseMagicNumber = baseDamage; // 协攻使用基础值，各残像另算加成。
    }

    @Override public AbstractCard makeCopy() { return new DecisiveBattle_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(2);
        upgradeMagicNumber(2);
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        attack(p, m);
        Echoes.command(m, baseDamage);
    }
}
