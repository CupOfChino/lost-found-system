package cards.Algaria;

import patches.BlueResonance;
import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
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
import powers.Vibrate;

public class DeadlyMelody_Algaria extends CustomCard implements BlueResonance.BonusDamage {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("DeadlyMelody_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/DeadlyMelody_Algaria.png";
    private static final int COST = 2;
    private static final int ATTACK_DMG = 12;
    private static final int UPGRADE_PLUS_DMG = 4;

    private static final int BASE_MAGIC = 1;
    private static final int UPGRADE_MAGIC = 1;
    public static final String ID = "DeadlyMelody_Algaria";
    public DeadlyMelody_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.ATTACK, AbstractCardEnum.Algaria_COLOR, CardRarity.UNCOMMON, CardTarget.ENEMY);
        this.baseDamage = ATTACK_DMG;
        this.damage = this.baseDamage;
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
    }

    @Override
    public AbstractCard makeCopy() {
        return new DeadlyMelody_Algaria();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeDamage(UPGRADE_PLUS_DMG);
            upgradeMagicNumber(UPGRADE_MAGIC);
            initializeDescription();
        }
    }

    @Override
    public int resonanceBonusDamage() {
        return 8;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        int hitDamage = damage + (BlueResonance.triggered(this) ? resonanceBonusDamage() : 0);
        if (BlueResonance.triggered(this)) {
            if (!m.isDeadOrEscaped()) {
                addToTop((AbstractGameAction) new ApplyPowerAction((AbstractCreature) m, (AbstractCreature) p, (AbstractPower) new VulnerablePower((AbstractCreature) m, magicNumber, false), magicNumber, true, AbstractGameAction.AttackEffect.NONE));
            }
        }
        AbstractDungeon.actionManager.addToBottom(new DamageAction(
                m,
                new DamageInfo(p, hitDamage, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.SLASH_HORIZONTAL
        ));
        if (m != null && !m.isDeadOrEscaped() && m.hasPower(Vibrate.POWER_ID)) {
            Vibrate vibrate = (Vibrate) m.getPower(Vibrate.POWER_ID);
            if (vibrate.amount > 0) {
                vibrate.decreaseStacks(magicNumber);
            }
        }
    }

}
