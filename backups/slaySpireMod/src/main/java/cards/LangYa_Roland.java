package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import vfx.RolandWeaponPose;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import roland.patches.AbstractCardEnum;
import powers.DarkSlientCount;
import vfx.DurandalEffect;

public class LangYa_Roland extends CustomCard implements ResourceBonus.DurandalPage {
    @Override
    public int requiredStacks() {
        return 4;
    }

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
        this.baseDamage = 3;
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

        int hitDamage = this.damage + (activateDurandalBonus(p) ? this.magicNumber : 0);

        // 添加多段攻击特效和伤害
        for (int i = 0; i < magicNumber; i++) {
            if (!m.isDeadOrEscaped()) {
                RolandWeaponPose pose = i % 3 == 0 ? RolandWeaponPose.RANGA_SLASH
                        : i % 3 == 1 ? RolandWeaponPose.RANGA_TURN : RolandWeaponPose.RANGA_THRUST;
                String path = "img/effects_Roland/LangYa_Attack_" + (i % 3 + 1) + ".png";
                addToBot(new VFXAction(new DurandalEffect(m, path), 0.2f));
                addToBot(new DamageAction(m, pose.hit(p, hitDamage, this.damageTypeForTurn)));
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
