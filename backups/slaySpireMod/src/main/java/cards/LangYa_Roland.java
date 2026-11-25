package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import roland.patches.AbstractCardEnum;
import powers.DarkSlientCount;
import powers.Durandal;
import powers.Durandal_Erupt;
import vfx.DurandalEffect;

public class LangYa_Roland extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("LangYa_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String ID = "LangYa_Roland";
    public static final String IMG_PATH = "img/cards_Roland/LangYa_Roland.png";
    private static final int UPGRADE_MAGIC = 1;

    private static final int BASEMAGIC = 2;
    //private static final int UPMAGIC = 2;


    public LangYa_Roland() {
        super(ID, NAME, IMG_PATH, 1, DESCRIPTION, AbstractCard.CardType.ATTACK,
                AbstractCardEnum.Roland_COLOR, CardRarity.COMMON, CardTarget.ENEMY);
        this.baseDamage = 4;
        this.baseMagicNumber = BASEMAGIC;
        this.magicNumber = this.baseMagicNumber;
        this.damage = this.baseDamage;
        this.cardsToPreview = (AbstractCard) new Furious_Roland();
    }

    @Override
    public AbstractCard makeCopy() {
        return new LangYa_Roland();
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

        boolean triggered = false;

        // 检查是否有 Durandal_Erupt
        for (AbstractPower pow : p.powers) {
            if (pow.ID.equals(Durandal_Erupt.POWER_ID)) {
                // 有 Erupt，直接触发效果，不判断 Durandal
                this.damage += this.magicNumber;
                triggered = true;
                pow.flash(); // 可选：闪烁一下提示
                break;
            }
        }

        // 如果没有触发过，并且有 Durandal 且层数足够
        if (!triggered) {
            Durandal durandal = (Durandal) p.getPower("roland:Durandal");
            if (durandal != null && durandal.amount >= 3) {
                addToBot(new ApplyPowerAction(p, p, new Durandal(p, -3), -3));
                this.damage += this.magicNumber;
            }
        }

        // 添加多段攻击特效和伤害
        for (int i = 0; i < magicNumber; i++) {
            if (!m.isDeadOrEscaped()) {
                String path = "img/effects_Roland/LangYa_Attack_" + (i % 3 + 1) + ".png";
                addToTop(new VFXAction(new DurandalEffect(m, path, "LangYa_Attack"), 0.2f));
                addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn)));
            } else {
                break;
            }
        }
    }

    @Override
    public void upgrade() {
        if(!this.upgraded) {
            upgradeName();
            this.upgradeMagicNumber(1);
        }
    }

}
