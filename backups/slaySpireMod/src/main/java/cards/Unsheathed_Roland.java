package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.actions.watcher.ChangeStanceAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;
import powers.Durandal;

public class Unsheathed_Roland extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Unsheathed_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "Unsheathed_Roland";
    public static final String IMG_PATH = "img/cards_Roland/Unsheathed_Roland.png";

    public static final int BASEDAMAGE = 5;
    public static final int UPGRADE_DAMAGE = 2;

    public Unsheathed_Roland() {
        super(ID, NAME, IMG_PATH, 0, DESCRIPTION, CardType.ATTACK, AbstractCardEnum.Roland_COLOR, CardRarity.COMMON, CardTarget.ENEMY);
        this.isInnate = true;
        this.baseDamage = BASEDAMAGE;
        this.damage = this.baseDamage;

        // 初始化时也检查一次发光状态
        this.triggerOnGlowCheck();
    }

    @Override
    public AbstractCard makeCopy() {
        return new Unsheathed_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            this.upgradeDamage(UPGRADE_DAMAGE);
        }
    }

    @Override
    public void use(AbstractPlayer abstractPlayer, AbstractMonster abstractMonster) {
        // 检查是否为本回合第一张使用的卡
        boolean isFirstCardThisTurn = abstractPlayer.hand.group.stream().noneMatch(c -> c instanceof Unsheathed_Roland && !c.equals(this));

        int finalDamage = this.damage;
        if (isFirstCardThisTurn) {
            finalDamage *= 2;
        }

        addToBot(new DamageAction(abstractMonster, new DamageInfo(abstractPlayer, finalDamage, this.damageTypeForTurn), AbstractGameAction.AttackEffect.SLASH_HORIZONTAL));

        int durandalAmount = isFirstCardThisTurn ? 2 : 1;
        addToBot(new ApplyPowerAction(abstractPlayer, abstractPlayer, new Durandal(abstractPlayer, durandalAmount), durandalAmount));
    }

    /**
     * 更新发光颜色
     */
    @Override
    public void triggerOnGlowCheck() {
        this.glowColor = AbstractCard.BLUE_BORDER_GLOW_COLOR.cpy();

        if (isFirstCardThisTurn()) {
            this.glowColor = AbstractCard.GOLD_BORDER_GLOW_COLOR.cpy();
        }
    }

    /**
     * 检查是否为本回合第一张使用的卡
     */
    private boolean isFirstCardThisTurn() {
        return AbstractDungeon.actionManager.cardsPlayedThisTurn.isEmpty();
    }

    /**
     * 卡牌被使用时触发（监听器）
     */
    public void onUseCard(AbstractCard usedCard, UseCardAction action) {
        AbstractDungeon.actionManager.addToBottom(new AbstractGameAction() {
            @Override
            public void update() {
                isDone = true;
                refreshOtherCards();
            }
        });
    }

    /**
     * 刷新所有 Unsheathed_Roland 卡牌的发光状态
     */
    private void refreshOtherCards() {
        AbstractPlayer p = AbstractDungeon.player;
        if (p == null || p.hand == null) return;

        for (AbstractCard card : p.hand.group) {
            if (card instanceof Unsheathed_Roland) {
                ((Unsheathed_Roland) card).triggerOnGlowCheck();
            }
        }

        p.hand.refreshHandLayout();
    }
}
