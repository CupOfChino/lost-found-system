package cards;

import basemod.abstracts.CustomCard;
import basemod.helpers.BaseModCardTags;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import roland.patches.AbstractCardEnum;
import powers.DarkSlientCount;
import powers.Fire;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.badlogic.gdx.math.MathUtils.random;

public class FireDance_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("FireDance_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "FireDance_Roland";
    public static final String IMG_PATH = "img/cards_Roland/FireDance_Roland.png";
    public static final int BASEDAMAGE = 1;
    public static final int BASEMAGIC = 3;
    public static final int UPGRADE_MAGIC = 3;

    public FireDance_Roland() {
        super(ID, NAME, IMG_PATH, 1, DESCRIPTION,
                CardType.ATTACK,
                AbstractCardEnum.Roland_COLOR,
                CardRarity.UNCOMMON,
                CardTarget.ALL_ENEMY);
        this.magicNumber = this.baseMagicNumber = BASEMAGIC;
        this.damage = this.baseDamage = BASEDAMAGE;
    }

    @Override
    public AbstractCard makeCopy() {
        return new FireDance_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeMagicNumber(UPGRADE_MAGIC);
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        ArrayList<AbstractMonster> monsters = AbstractDungeon.getMonsters().monsters;

        for (int i = 0; i < this.magicNumber; i++) {
            // 获取所有活着的敌人
            List<AbstractMonster> aliveMonsters = monsters.stream()
                    .filter(mon -> !mon.isDeadOrEscaped())
                    .collect(Collectors.toList());

            if (aliveMonsters.isEmpty()) break;

            // 随机选一个活着的敌人
            AbstractMonster target = aliveMonsters.get(random(aliveMonsters.size() - 1));

            // 造成伤害
            addToBot(new DamageAction(
                    target,
                    new DamageInfo(p, this.damage, this.damageTypeForTurn),
                    AbstractGameAction.AttackEffect.FIRE
            ));

            // 添加烧伤 DoT（来源为玩家）
            addToBot(new ApplyPowerAction(
                    target,
                    p,
                    new Fire(target, p, 1), //
                    1
            ));
        }
    }
}