package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.InstantKillAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import com.megacrit.cardcrawl.powers.WeakPower;
import vfx.FuriosoSequence;
import roland.patches.AbstractCardEnum;
import powers.CounterAttack;

import java.util.ArrayList;

public class Furious_Roland extends CustomCard {

    public static final String ID = "Furious_Roland";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/Furious_Roland.png";

    private static final int DAMAGE = 81;
    private static final int MAGIC = 5; // 虚弱/易伤层数
    private static final int COST = 0;

    public Furious_Roland() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION,
                CardType.ATTACK, AbstractCardEnum.Roland_COLOR,
                CardRarity.SPECIAL, CardTarget.ALL_ENEMY);

        this.baseDamage = DAMAGE;
        this.damage = this.baseDamage;
        this.baseMagicNumber = this.magicNumber = MAGIC;
        this.selfRetain = true; // 添加保留词条
        this.exhaust = true; // 消耗
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        characters.Roland.wearMaskForCombat(p);
        addToBot(new FuriosoSequence(p));
        ArrayList<AbstractMonster> monsters = AbstractDungeon.getMonsters().monsters;

        for (AbstractMonster monster : monsters) {
            if (!monster.isDeadOrEscaped()) {
                boolean isBoss = monster.type == AbstractMonster.EnemyType.BOSS;

                addToBot(new ApplyPowerAction(monster, p, new WeakPower(monster, magicNumber, false), magicNumber));
                addToBot(new ApplyPowerAction(monster, p, new VulnerablePower(monster, magicNumber, false), magicNumber));
                if (!isBoss) {
                    AbstractDungeon.actionManager.addToBottom(new InstantKillAction(monster));
                } else {
                    AbstractDungeon.actionManager.addToBottom(
                            new DamageAction(monster, new DamageInfo(p, this.damage, DamageInfo.DamageType.THORNS))
                    );
                }
            }
        }

        AbstractDungeon.actionManager.addToBottom(
                new ApplyPowerAction(p, p, new CounterAttack(p, 81), 81)
        );
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new Furious_Roland();
    }

}