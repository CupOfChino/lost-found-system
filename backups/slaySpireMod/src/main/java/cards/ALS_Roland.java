package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.utility.WaitAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.powers.WeakPower;
import roland.patches.AbstractCardEnum;
import powers.DarkSlientCount;
import powers.Durandal;
import powers.Durandal_Erupt;
import powers.MemoryCount;
import vfx.DurandalEffect;

public class ALS_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("ALS_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION; // 添加升级描述
    public static final String ID = "ALS_Roland";
    public static final String IMG_PATH = "img/cards_Roland/ALS_Roland.png";
    private static final int COST = 2;
    private static final int BASE_DAMAGE = 4;
    private static final int BASE_MAGIC_NUMBER = 1;
    private static final int UPGRADE_MAGIC = 1;
    private static final int UPGRADE_PLUS_DAMAGE = 1;

    public ALS_Roland() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, AbstractCard.CardType.ATTACK,
                AbstractCardEnum.Roland_COLOR, CardRarity.UNCOMMON, CardTarget.ENEMY);
        this.baseDamage = BASE_DAMAGE;
        this.baseMagicNumber = BASE_MAGIC_NUMBER;
        this.magicNumber = this.baseMagicNumber;
        this.damage = this.baseDamage;
        this.cardsToPreview = (AbstractCard) new Furious_Roland();
    }

    @Override
    public AbstractCard makeCopy() {
        return new ALS_Roland();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeDamage(UPGRADE_PLUS_DAMAGE);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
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

        Durandal durandal = (Durandal) p.getPower("roland:Durandal");
        Durandal_Erupt durandalErupt = null;

        for (AbstractPower pow : p.powers) {
            if (pow.ID.equals(Durandal_Erupt.POWER_ID)) {
                durandalErupt = (Durandal_Erupt) pow;
                break;
            }
        }

        boolean triggerExtraEffect = false;

        if (durandalErupt != null) {
            triggerExtraEffect = true;
        } else if (durandal != null && durandal.amount >= 4) {
            // 否则按照原来的逻辑判断
            triggerExtraEffect = true;
            addToBot(new ApplyPowerAction(p, p, new Durandal(p, -4), -4));
        }

        if (m != null && !m.isDeadOrEscaped()) {
            for(int i = 0; i < 2; i++) {
                addToTop(new VFXAction(new DurandalEffect(m, "img/effects_Roland/ALS_Attack.png", "ALS_Attack"), 0.2f));
                addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn)));
                handlePostAttackEffects(m, p);

                if (triggerExtraEffect) {
                    handlePostAttackEffects(m, p);
                }
            }
        }
    }

    /**
     * 处理攻击后的效果：如果攻击未被格挡，则减少目标的力量并可能施加虚弱
     */
    private void handlePostAttackEffects(AbstractMonster m, AbstractPlayer p) {
        addToBot(new AbstractGameAction() {
            @Override
            public void update() {
                isDone = true;
                if (m.lastDamageTaken > 0) {
                    // 减少敌人的力量
                    addToTop(new ApplyPowerAction(m, p, new StrengthPower(m, -1), -1));

                    // 如果卡片已升级，施加一层虚弱
                    if (upgraded) {
                        addToTop(new ApplyPowerAction(m, p, new WeakPower(m, 1, false), 1));
                    }
                }
            }
        });
    }
}
