package cards.Algaria;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import com.megacrit.cardcrawl.powers.WeakPower;
import roland.patches.AbstractCardEnum;

public class PeakEnsemble_Algaira extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("PeakEnsemble_Algaira");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/PeakEnsemble_Algaira.png";
    private static final int COST = 2;
    private static final int BASE_DAMAGE = 14;
    private static final int UPGRADE_DAMAGE = 6;

    public static final int BASE_MAGIC = 1;
    public static final int UPGRADE_MAGIC = 1;
    public static final String ID = "PeakEnsemble_Algaira";

    public PeakEnsemble_Algaira() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.ATTACK, AbstractCardEnum.Algaria_COLOR, CardRarity.UNCOMMON, CardTarget.ENEMY);
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
        this.damage = this.baseDamage = BASE_DAMAGE;
        this.exhaust = true;
    }

    @Override
    public AbstractCard makeCopy() {
        return new PeakEnsemble_Algaira();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            rawDescription = UPGRADE_DESCRIPTION;
            upgradeDamage(UPGRADE_DAMAGE);
            upgradeMagicNumber(UPGRADE_MAGIC);
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        int bonusDamage = 0;
        AbstractPower hohei = p.getPower("roland:hohei");
        AbstractPower wawu = p.getPower("roland:wawu");
        AbstractPower guou = p.getPower("roland:guou");
        int hoheiStacks = (hohei != null) ? hohei.amount : 0;
        int wawuStacks = (wawu != null) ? wawu.amount : 0;
        int guouStacks = (guou != null) ? guou.amount : 0;
        int count = 0;
        if (hoheiStacks > 0) { bonusDamage += 3; count++; }
        if (wawuStacks > 0) { bonusDamage += 3; count++; }
        if (guouStacks > 0) { bonusDamage += 3; count++; }
        int finalDamage = this.damage + bonusDamage;
        DamageInfo damageInfo = new DamageInfo(p, finalDamage, this.damageTypeForTurn);
        AbstractDungeon.actionManager.addToBottom(new DamageAction(
                m,
                damageInfo,
                AbstractGameAction.AttackEffect.SLASH_HEAVY
        ));
        int end_num = this.magicNumber + count;
        if (hoheiStacks > 0) {
            AbstractDungeon.actionManager.addToBottom(
                    new ApplyPowerAction(m, p, new WeakPower(m, end_num, false), end_num)
            );
        }
        if (wawuStacks > 0) {
            AbstractDungeon.actionManager.addToBottom(
                    new ApplyPowerAction(m, p, new VulnerablePower(m, end_num, false), end_num)
            );
        }
        if (guouStacks > 0) {
            AbstractDungeon.actionManager.addToBottom(
                    new ApplyPowerAction(p, p, new StrengthPower(p, end_num), end_num)
            );
        }
    }
}
