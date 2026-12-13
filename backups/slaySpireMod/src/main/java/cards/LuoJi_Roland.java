package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import roland.patches.AbstractCardEnum;
import powers.DarkSlientCount;
import powers.Durandal_Erupt;
import vfx.LuoJiAttackEffect;
import characters.Roland;
import vfx.RolandWeaponPose;

public class LuoJi_Roland extends CustomCard implements ResourceBonus.DurandalPage {
    @Override
    public int requiredStacks() {
        return 2;
    }


    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("LuoJi_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADED_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "LuoJi_Roland";
    public static final String IMG_PATH = "img/cards_Roland/LuoJi_Roland.png";


    public LuoJi_Roland() {
        super(ID, NAME, IMG_PATH, 2, DESCRIPTION,
                AbstractCard.CardType.ATTACK,
                AbstractCardEnum.Roland_COLOR,
                CardRarity.UNCOMMON,
                CardTarget.ALL_ENEMY); // 全体敌人

        this.isMultiDamage = true;
        this.baseDamage = 4;
        this.baseMagicNumber = 3;
        this.magicNumber = this.baseMagicNumber;
        this.damage = this.baseDamage;
        this.cardsToPreview = (AbstractCard) new Furious_Roland();
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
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
        power.addPage(this.cardID);

        if (resourceBonusReady(p)) {
            for (AbstractMonster monster : AbstractDungeon.getCurrRoom().monsters.monsters) {
                if (!monster.isDeadOrEscaped()) {
                    addToTop(new ApplyPowerAction(monster, p, new VulnerablePower(monster, 1, false), 1));
                }
            }

            // 如果只是因为 Erupt 触发的效果，则不减少 Durandal 层数
            if (!p.hasPower(Durandal_Erupt.POWER_ID)) {
                addToTop(durandalPayment(p));
            }
        }

        // 每发只有一个全体伤害动作；前置易伤已经结算，下一发会重新读取存活目标。
        for (int hit = 0; hit < magicNumber; hit++) {
            final RolandWeaponPose pose = hit == magicNumber - 1 ? RolandWeaponPose.RIFLE
                    : hit % 2 == 0 ? RolandWeaponPose.PISTOL_A : RolandWeaponPose.PISTOL_B;
            addToBot(new AbstractGameAction() {
                @Override public void update() {
                    if (!AbstractDungeon.getMonsters().areMonstersBasicallyDead()) {
                        if (p instanceof Roland) ((Roland) p).playWeaponAttack(pose);
                        calculateCardDamage(null);
                        for (AbstractMonster enemy : AbstractDungeon.getMonsters().monsters) {
                            if (!enemy.isDeadOrEscaped()) {
                                AbstractDungeon.effectList.add(new LuoJiAttackEffect(enemy));
                            }
                        }
                        addToTop(new DamageAllEnemiesAction(p, multiDamage, damageTypeForTurn, AttackEffect.NONE, true));
                    }
                    isDone = true;
                }
            });
        }
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            this.upgradeName();
            this.upgradeDamage(1);
            this.rawDescription = UPGRADED_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new LuoJi_Roland();
    }

}
