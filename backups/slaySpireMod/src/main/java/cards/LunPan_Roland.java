package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.evacipated.cardcrawl.mod.stslib.actions.common.DamageCallbackAction;
import com.megacrit.cardcrawl.actions.utility.ShakeScreenAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ScreenShake;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import roland.patches.AbstractCardEnum;
import powers.DarkSlientCount;
import powers.Durandal;
import powers.Durandal_Erupt;
import powers.Kick;
import vfx.LunPanEffect;

public class LunPan_Roland extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("LunPan_Roland");

    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/LunPan_Roland.png";

    private static final String ID = "LunPan_Roland";
    private static final int COST = 4;
    private static final int BASE_DAMAGE = 32;

    // 只撤销本牌施加的折扣。其他效果可以直接写入 costForTurn。
    private int ownDiscountedCost = -1;

    public LunPan_Roland() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION,
                AbstractCard.CardType.ATTACK,
                AbstractCardEnum.Roland_COLOR,
                CardRarity.UNCOMMON,
                AbstractCard.CardTarget.ENEMY);

        this.damage = this.baseDamage = BASE_DAMAGE;
        this.cardsToPreview = (AbstractCard) new Furious_Roland();
    }

    @Override
    public void applyPowers() {
        super.applyPowers();
        updateCostBasedOnDurandal();
    }

    @Override
    public void calculateCardDamage(AbstractMonster mo) {
        super.calculateCardDamage(mo);
        updateCostBasedOnDurandal();
    }

    private void updateCostBasedOnDurandal() {
        AbstractPlayer player = AbstractDungeon.player;
        if (player == null || cost < 0 || costForTurn < 0) return;

        boolean ours = hasOwnDiscount();
        if (!ours) ownDiscountedCost = -1;
        if (!ours && (costForTurn != cost || isCostModifiedForTurn)) return;

        AbstractPower durandal = player.getPower(Durandal.POWER_ID);
        boolean discount = player.hasPower(Durandal_Erupt.POWER_ID)
                || (durandal != null && durandal.amount > 8);
        if (discount && cost > 0) {
            ownDiscountedCost = cost - 1;
            costForTurn = ownDiscountedCost;
            isCostModifiedForTurn = true;
        } else if (ours) {
            costForTurn = cost;
            isCostModifiedForTurn = false;
            ownDiscountedCost = -1;
        }
    }

    private boolean hasOwnDiscount() {
        return ownDiscountedCost >= 0 && isCostModifiedForTurn
                && costForTurn == ownDiscountedCost && cost == ownDiscountedCost + 1;
    }

    @Override
    public void setCostForTurn(int newCost) {
        ownDiscountedCost = -1;
        super.setCostForTurn(newCost);
    }

    @Override
    public AbstractCard makeStatEquivalentCopy() {
        LunPan_Roland copy = (LunPan_Roland) super.makeStatEquivalentCopy();
        copy.ownDiscountedCost = ownDiscountedCost;
        return copy;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        String currentCardID = this.cardID;

        DarkSlientCount power = null;
        for (AbstractPower pow : p.powers) {
            if (pow instanceof DarkSlientCount) {
                power = (DarkSlientCount) pow;
                break;
            }
        }
        if (power == null) {
            power = new DarkSlientCount(p);
            p.powers.add(power);
        }
        power.addPage(currentCardID);

        // 视觉特效
        AbstractDungeon.actionManager.addToBottom(new VFXAction(new LunPanEffect(m), 0.25F));
        AbstractDungeon.actionManager.addToBottom(
                new ShakeScreenAction(0.25F, ScreenShake.ShakeDur.SHORT, ScreenShake.ShakeIntensity.MED));

        int intentDamage = m.getIntentDmg();
        DamageInfo hit = new DamageInfo(p, damage, damageTypeForTurn);
        addToBot(new DamageCallbackAction(m, hit, AbstractGameAction.AttackEffect.NONE, dealt -> {
            if (intentDamage >= 0 && dealt > intentDamage && !m.isDeadOrEscaped()) {
                addToTop(new ApplyPowerAction(m, p, new Kick(m, p, 1), 1));
            }
        }));
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            if (hasOwnDiscount()) {
                costForTurn = cost;
                isCostModifiedForTurn = false;
            }
            ownDiscountedCost = -1;
            upgradeBaseCost(COST - 1);
            updateCostBasedOnDurandal();
            initializeDescription();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new LunPan_Roland();
    }

}