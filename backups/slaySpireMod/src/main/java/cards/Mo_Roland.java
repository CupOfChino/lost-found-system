package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import roland.patches.AbstractCardEnum;
import powers.CounterAttack;
import powers.DarkSlientCount;
import powers.Durandal;
import vfx.MoAttackEffect;

import java.awt.*;
import java.util.List;

public class Mo_Roland extends CustomCard {

    public static final String ID = "Mo_Roland";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;

    private static final String IMG_PATH = "img/cards_Roland/Mo_Roland.png";

    private static final int COST = 2;
    private static final int DAMAGE = 11;
    private static final int MAGIC_NUMBER = 2;
    private static final int UPGRADE_DAMAGE = 4;
    private static final int UPGRADE_MAGIC = 1;

    public Mo_Roland() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION,
                AbstractCard.CardType.ATTACK, AbstractCardEnum.Roland_COLOR,
                CardRarity.UNCOMMON, CardTarget.ENEMY);

        this.baseDamage = DAMAGE;
        this.baseMagicNumber = MAGIC_NUMBER;
        this.magicNumber = this.baseMagicNumber;
        this.cardsToPreview = new Furious_Roland();

        // 初始化时也检查一次发光状态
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

        // 先排伤害，再把短暂的裂隙前摇插到它前面，命中时同时切开目标。
        addToTop(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn), AbstractGameAction.AttackEffect.NONE));
        if (m != null && !m.isDeadOrEscaped()) {
            addToTop(new VFXAction(new MoAttackEffect(m), MoAttackEffect.IMPACT));
        }

        // 如果满足条件，则触发附加效果
        if (previousCardWasSkill(2)) {
            addToBot(new GainEnergyAction(this.magicNumber));
            addToBot(new DrawCardAction(p, 1));
        }

        Durandal durandal = (Durandal) p.getPower("roland:Durandal");

        if (durandal != null && durandal.amount >= 2) {
            addToBot(new ApplyPowerAction(p, p, new Durandal(p, -2), -2));
            addToTop(new ApplyPowerAction(p, p, new CounterAttack(p, 5)));
        }
    }

    /**
     * 检查上一张是否是技能牌
     */
    private boolean previousCardWasSkill(int offset) {
        List<AbstractCard> played = AbstractDungeon.actionManager.cardsPlayedThisTurn;
        return played.size() >= offset && played.get(played.size() - offset).type == CardType.SKILL;
    }

    /**
     * 更新发光颜色
     */
    @Override
    public void triggerOnGlowCheck() {
        this.glowColor = AbstractCard.BLUE_BORDER_GLOW_COLOR.cpy();

        if (AbstractDungeon.actionManager != null && previousCardWasSkill(1)) {
            this.glowColor = AbstractCard.GOLD_BORDER_GLOW_COLOR.cpy();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new Mo_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            this.upgradeName();
            this.upgradeDamage(UPGRADE_DAMAGE);
            this.upgradeMagicNumber(UPGRADE_MAGIC);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }
}