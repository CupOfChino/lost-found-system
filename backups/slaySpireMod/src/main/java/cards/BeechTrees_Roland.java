package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import roland.patches.AbstractCardEnum;
import powers.CounterAttack;
import powers.DarkSlientCount;
import powers.Durandal;
import powers.Durandal_Erupt;
import vfx.BeechTreeEffect;

public class BeechTrees_Roland extends CustomCard {

    public static final String ID = "BeechTrees_Roland";
    private static final String IMG_PATH = "img/cards_Roland/BeechTrees_Roland.png";
    private static final int COST = 1;
    private static final int BASE_DAMAGE = 3;
    private static final int BASE_MAGIC_NUMBER = 7;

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

        for (int i = 0; i < 2; i++) {
            if (!m.isDeadOrEscaped()) {
                addToTop(new VFXAction(new BeechTreeEffect(m), 0.5F));
                addToTop(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn),
                        AbstractGameAction.AttackEffect.NONE));
            } else {
                break;
            }
        }

        // 添加反击层数
        addToTop(new ApplyPowerAction(p, p, new CounterAttack(p, this.magicNumber)));
        // 抽一张牌
        addToBot(new DrawCardAction(p, 1));

        Durandal durandal = (Durandal) p.getPower("roland:Durandal");
        Durandal_Erupt durandalErupt = null;

        // 查找 Durandal_Erupt 增益
        for (AbstractPower pow : p.powers) {
            if (pow.ID.equals(Durandal_Erupt.POWER_ID)) {
                durandalErupt = (Durandal_Erupt) pow;
                break;
            }
        }

        boolean triggerExtraEffect = false;

        if (durandalErupt != null) {
            // 如果存在 Durandal_Erupt 则直接触发额外效果且不消耗层数
            triggerExtraEffect = true;
        } else if (durandal != null && durandal.amount >= 2) {
            // 否则按照原来的逻辑判断
            triggerExtraEffect = true;
            addToBot(new ApplyPowerAction(p, p,
                    new Durandal(p, -2), -2));
        }

        if (triggerExtraEffect) {
            // 触发额外效果，例如增加能量
            addToBot((AbstractGameAction)new GainEnergyAction(1));
        }
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeMagicNumber(3);
            //upgradeDamage(1);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new BeechTrees_Roland();
    }
}
