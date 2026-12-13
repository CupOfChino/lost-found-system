package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import vfx.RolandWeaponPose;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import roland.patches.AbstractCardEnum;
import powers.CounterAttack;
import powers.DarkSlientCount;
import vfx.BeechTreeEffect;

public class BeechTrees_Roland extends CustomCard implements ResourceBonus.DurandalPage {
    @Override
    public int requiredStacks() {
        return 3;
    }


    public static final String ID = "BeechTrees_Roland";
    private static final String IMG_PATH = "img/cards_Roland/BeechTrees_Roland.png";
    private static final int COST = 1;
    private static final int BASE_DAMAGE = 3;
    private static final int BASE_MAGIC_NUMBER = 4;

    public BeechTrees_Roland() {
        super(ID, getNAME(), IMG_PATH, COST, getDESCRIPTION(), AbstractCard.CardType.ATTACK,
                AbstractCardEnum.Roland_COLOR, CardRarity.COMMON, CardTarget.ENEMY);
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC_NUMBER;
        this.damage = this.baseDamage = BASE_DAMAGE;
        this.cardsToPreview = (AbstractCard) new Furious_Roland();
    }

    private static String getNAME() {
        return CardCrawlGame.languagePack.getCardStrings(ID).NAME;
    }

    private static String getDESCRIPTION() {
        return CardCrawlGame.languagePack.getCardStrings(ID).DESCRIPTION;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        String currentCardID = this.cardID;

        // 检查是否已有 DarkSlientCount Power
        DarkSlientCount power = null;
        for (AbstractPower pow : p.powers) {
            if (pow instanceof DarkSlientCount) {
                power = (DarkSlientCount) pow;
                break;
            }
        }

        // 如果没有，则添加 Power
        if (power == null) {
            power = new DarkSlientCount(p);
            p.powers.add(power);
        }

        // 使用卡牌时记录这张书页
        power.addPage(currentCardID);

        // addToTop 后入先出，先排第二段。
        for (int i = 1; i >= 0; i--) {
            if (!m.isDeadOrEscaped()) {
                RolandWeaponPose pose = i == 0 ? RolandWeaponPose.ZELKOVA_SWING : RolandWeaponPose.ZELKOVA_DROP;
                addToTop(new VFXAction(new BeechTreeEffect(m), 0.5F));
                addToTop(new DamageAction(m, pose.hit(p, this.damage, this.damageTypeForTurn),
                        AbstractGameAction.AttackEffect.NONE));
            } else {
                break;
            }
        }

        // 抽一张牌
        addToBot(new DrawCardAction(p, 1));

        if (activateDurandalBonus(p)) {
            addToBot(new ApplyPowerAction(p, p, new CounterAttack(p, this.magicNumber)));
        }
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeDamage(1);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new BeechTrees_Roland();
    }
}
