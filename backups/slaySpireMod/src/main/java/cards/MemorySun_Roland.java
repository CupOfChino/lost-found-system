package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.actions.watcher.PressEndTurnButtonAction;
import com.megacrit.cardcrawl.actions.watcher.SkipEnemiesTurnAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.WeakPower;
import roland.patches.AbstractCardEnum;
import patches.CardsTagsEnum;
import powers.Fire;
import powers.MemoryCount;

public class MemorySun_Roland extends CustomCard implements ResourceBonus.MemoryCard {
    @Override
    public int requiredStacks() {
        return 4;
    }

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("MemorySun_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "MemorySun_Roland";
    public static final String IMG_PATH = "img/cards_Roland/MemorySun_Roland.png";

    public static final int BASEDAMAGE = 7;
    public static final int UPGRADE_DAMAGE = 3;
    public static final int BASEMAGIC = 6;
    public static final int UPGRADE_MAGIC = 4;

    public MemorySun_Roland() {
        super(ID, NAME, IMG_PATH, 2, DESCRIPTION,
                CardType.ATTACK, AbstractCardEnum.Roland_COLOR,
                CardRarity.UNCOMMON, CardTarget.ENEMY);
        this.baseDamage = BASEDAMAGE;
        this.magicNumber = this.baseMagicNumber = BASEMAGIC;
        this.tags.add(CardsTagsEnum.Memory);
    }

    @Override
    public AbstractCard makeCopy() {
        return new MemorySun_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            this.upgradeDamage(UPGRADE_DAMAGE);
            this.upgradeMagicNumber(UPGRADE_MAGIC);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer abstractPlayer, AbstractMonster abstractMonster) {
        // 对目标敌人造成伤害
        addToBot(new DamageAction(abstractMonster, new DamageInfo(abstractPlayer, this.damage, this.damageTypeForTurn), AbstractGameAction.AttackEffect.FIRE));

        // 对所有敌人施加燃烧效果
        for (AbstractMonster m : AbstractDungeon.getCurrRoom().monsters.monsters) {
            if (!m.isDead && !m.isDying) {
                addToBot(new ApplyPowerAction(m, abstractPlayer, new Fire(m, abstractPlayer, this.magicNumber), this.magicNumber));
            }
        }

        addToBot(new ApplyPowerAction(abstractPlayer, abstractPlayer,
                new MemoryCount(abstractPlayer, 2), 2));

        // 对所有敌人施加两层虚弱效果
        if (resourceBonusReady(abstractPlayer)) {
            addToBot(new ApplyPowerAction(abstractPlayer, abstractPlayer,
                    new MemoryCount(abstractPlayer, -requiredStacks()), -requiredStacks()));

            for (AbstractMonster m : AbstractDungeon.getCurrRoom().monsters.monsters) {
                if (!m.isDead && !m.isDying) {
                    addToBot(new ApplyPowerAction(m, abstractPlayer, new WeakPower(m, 2, false), 2));
                    addToBot(new ApplyPowerAction(m, abstractPlayer, new Fire(m, abstractPlayer, this.magicNumber), this.magicNumber));
                }
            }
        }
    }
}