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
import powers.Durandal_Erupt;
import powers.MemoryCount;
import vfx.LoJiRolandEffect;
import vfx.LuoJiAttackEffect;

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

        // 添加自定义动画效果和伤害逻辑
        addToBot(new AbstractGameAction() {
            @Override
            public void update() {
                calculateCardDamage(null);
                java.util.List<AbstractMonster> enemies = AbstractDungeon.getCurrRoom().monsters.monsters;
                for (int hit = 0; hit < magicNumber; hit++) {
                    for (int i = 0; i < enemies.size(); i++) {
                        AbstractMonster enemy = enemies.get(i);
                        if (!enemy.isDeadOrEscaped()) {
                            DamageInfo shot = new DamageInfo(p, multiDamage[i], damageTypeForTurn);
                            addToTop(new DamageAction(enemy, shot));
                            addToTop(new VFXAction(new LuoJiAttackEffect(enemy), 0.1F));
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
