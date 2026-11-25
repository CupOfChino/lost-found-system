package cards;

import actions.BackHideAction;
import actions.HideAction;
import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import roland.patches.AbstractCardEnum;
import powers.DarkSlientCount;
import powers.Durandal;
import powers.Durandal_Erupt;
import powers.MemoryCount;
import vfx.LoJiRolandEffect;
import vfx.LuoJiAttackEffect;

public class LuoJi_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("LuoJi_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADED_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "LuoJi_Roland";
    public static final String IMG_PATH = "img/cards_Roland/LuoJi_Roland.png";

    // 升级增加的段数
    private static final int UPGRADE_MAGIC = 1;

    public LuoJi_Roland() {
        super(ID, NAME, IMG_PATH, 2, DESCRIPTION,
                AbstractCard.CardType.ATTACK,
                AbstractCardEnum.Roland_COLOR,
                CardRarity.UNCOMMON,
                CardTarget.ALL_ENEMY); // 全体敌人

        this.baseDamage = 7;
        this.baseMagicNumber = 2;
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

        boolean hasErupt = false;

        // 检查是否有 Durandal_Erupt
        for (AbstractPower pow : p.powers) {
            if (pow.ID.equals(Durandal_Erupt.POWER_ID)) {
                hasErupt = true;
                break;
            }
        }

        if (hasErupt || (p.getPower("roland:Durandal") != null && ((Durandal) p.getPower("roland:Durandal")).amount >= 2)) {
            // 如果有 Erupt 或者 Durandal 数量足够，则施加脆弱状态
            for (AbstractMonster monster : AbstractDungeon.getCurrRoom().monsters.monsters) {
                if (!monster.isDeadOrEscaped()) {
                    addToTop(new ApplyPowerAction(monster, p, new VulnerablePower(monster, 1, false), 1));
                }
            }

            // 如果只是因为 Erupt 触发的效果，则不减少 Durandal 层数
            if (!hasErupt) {
                addToTop(new ApplyPowerAction(p, p, new Durandal(p, -2), -2));
            }
        }

        // 添加自定义动画效果和伤害逻辑
        addToBot(new AbstractGameAction() {
            @Override
            public void update() {
                for (int i = 0; i < magicNumber; i++) {
                    for (AbstractMonster monster : AbstractDungeon.getCurrRoom().monsters.monsters) {
                        if (!monster.isDeadOrEscaped()) {
                            DamageInfo info = new DamageInfo(p, damage, damageTypeForTurn);
                            info.applyPowers(p, monster);

                            addToTop(new VFXAction(new LuoJiAttackEffect(monster), 0.1F));
                            addToTop(new DamageAction(monster, info));
                        }
                    }
                }
                isDone = true;
            }
        });
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            this.upgradeName();
            this.upgradeMagicNumber(UPGRADE_MAGIC);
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
