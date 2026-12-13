package cards;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.echo.Echoes;
import roland.echo.Kind;

public class MemoryShao_Roland extends EchoCard {
    public static final String ID = "MemoryShao_Roland";

    public MemoryShao_Roland() {
        super(ID, 2, CardType.SKILL, CardRarity.RARE, CardTarget.ALL_ENEMY);
        magicNumber = baseMagicNumber = 6;
    }

    @Override public AbstractCard makeCopy() { return new MemoryShao_Roland(); }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(4);
        refreshText();
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        // 暂停《铁莲》和专属背景。恢复时一并启用旧动作与乐曲注册。
        // addToBot(new actions.ShaoScenceMusicAction());
        Echoes.burnAll(magicNumber);
        Echoes.summon(Kind.LIU);
    }
}
