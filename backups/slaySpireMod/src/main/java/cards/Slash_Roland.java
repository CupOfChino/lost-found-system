package cards;

import actions.MoveToHandAction;
import actions.Recycle_RolandAction;
import actions.SlashAction;
import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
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
import com.megacrit.cardcrawl.powers.WeakPower;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;
import roland.patches.AbstractCardEnum;

public class Slash_Roland extends CustomCard {

    public static final String ID = "Slash_Roland";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/Slash_Roland.png";
    private static final int BASE_COST = 6;
    private static final int BASE_DAMAGE = 6;
    private static final int UPGRADE_DAMAGE = 2;

    // 自定义的基础费用字段
    private int baseCost;

    public Slash_Roland() {
        super(ID, NAME, IMG_PATH, BASE_COST, DESCRIPTION,
                CardType.ATTACK, AbstractCardEnum.Roland_COLOR,
                CardRarity.COMMON, CardTarget.ENEMY);
        this.damage = this.baseDamage = BASE_DAMAGE;
        this.cost = BASE_COST; // 初始化费用
        this.baseCost = BASE_COST; // 初始化基础费用
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new SlashAction(p, m, this.damageTypeForTurn, this.cardID, this.damage));
    }

    @Override
    public void applyPowers() {
        updateCost();
        super.applyPowers();
    }

    @Override
    public void calculateCardDamage(AbstractMonster mo) {
        updateCost();
        super.calculateCardDamage(mo);
    }

    @Override
    public void triggerWhenDrawn() {
        addToBot(new MoveToHandAction(this));

        super.triggerWhenDrawn();
    }

    // 更新费用的方法
    public void updateCost() {
        if (AbstractDungeon.player == null || AbstractDungeon.player.masterDeck == null) {
            this.cost = this.baseCost;
            this.costForTurn = this.cost;
            this.isCostModified = false;
            return;
        }

        int count = getAmountInDeck();

        int newCost = Math.max(0, this.baseCost - count);
        boolean costChanged = newCost != this.cost;

        this.cost = newCost;
        this.costForTurn = newCost;
        this.isCostModified = (this.cost != this.baseCost);

        if (costChanged && this.cost > 0 && this.cost <= this.baseCost) {
            this.isCostModifiedForTurn = true;
        }
    }

    // 获取卡组中同名卡牌数量
    private int getAmountInDeck() {
        if (AbstractDungeon.player == null || AbstractDungeon.player.masterDeck == null) {
            return 0;
        }
        return (int) AbstractDungeon.player.masterDeck.group.stream()
                .filter(c -> c.cardID.equals(this.cardID))
                .count();
    }

    @Override
    public AbstractCard makeCopy() {
        return new Slash_Roland();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeDamage(UPGRADE_DAMAGE);
        }
    }
}