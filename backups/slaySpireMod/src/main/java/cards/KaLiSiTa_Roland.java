package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import roland.patches.AbstractCardEnum;
import powers.CounterAttack;
import powers.DarkSlientCount;
import powers.Durandal;
import powers.Durandal_Erupt;
import vfx.KaLiSiTaEffect;

public class KaLiSiTa_Roland extends CustomCard{

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("KaLiSiTa_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADED_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "KaLiSiTa_Roland";
    public static final String IMG_PATH = "img/cards_Roland/KaLiSiTa_Roland.png";
    private static final int COST = 3;
    private static final int BASE_DAMAGE = 9;
    private static final int BASE_MAGIC_NUMBER = 11;

    public KaLiSiTa_Roland() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, AbstractCard.CardType.ATTACK,
                AbstractCardEnum.Roland_COLOR, AbstractCard.CardRarity.UNCOMMON, AbstractCard.CardTarget.ENEMY);
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC_NUMBER;
        this.damage = this.baseDamage = BASE_DAMAGE;
        this.cardsToPreview = (AbstractCard) new Furious_Roland();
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
                // 添加特效
                addToTop(new VFXAction(new KaLiSiTaEffect(m), 0.25f));

                // 执行伤害动作
                addToTop(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn)));
            } else {
                break;
            }
        }

        // 添加基础反击层数
        addToTop(new ApplyPowerAction(p, p, new CounterAttack(p, this.magicNumber)));

        // 检查是否有 Durandal_Erupt
        boolean hasErupt = false;
        for (AbstractPower pow : p.powers) {
            if (pow.ID.equals(Durandal_Erupt.POWER_ID)) {
                hasErupt = true;
                break;
            }
        }

        if (hasErupt) {
            // 如果有 Durandal_Erupt，直接触发额外效果，不判断 Durandal 层数
            addToTop(new ApplyPowerAction(p, p, new CounterAttack(p, 8)));
        } else {
            // 否则按原逻辑判断 Durandal 层数
            Durandal durandal = (Durandal) p.getPower("roland:Durandal");
            if (durandal != null && durandal.amount >= 3) {
                addToBot(new ApplyPowerAction(p, p, new Durandal(p, -3), -3));
                addToTop(new ApplyPowerAction(p, p, new CounterAttack(p, 8)));
            }
        }
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeMagicNumber(5);
            upgradeDamage(2);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new KaLiSiTa_Roland();
    }
}
