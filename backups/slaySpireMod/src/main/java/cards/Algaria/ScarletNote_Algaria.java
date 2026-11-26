package cards.Algaria;

import patches.BlueResonance;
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
import roland.patches.AbstractCardEnum;
import powers.CounterAttack;
import powers.Vibrate;

public class ScarletNote_Algaria extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("ScarletNote_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/ScarletNote_Algaria.png";
    private static final int COST = 1;
    private static final int BASE_MAGIC = 3;
    private static final int BASE_DAMAGE = 5;
    private static final int UPGRADE_DAMGE = 2;
    private static final int UPGRADE_MAGIC = 1;

    public static final String ID = "ScarletNote_Algaria";
    public ScarletNote_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.ATTACK, AbstractCardEnum.Algaria_COLOR, CardRarity.COMMON, CardTarget.ENEMY);
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
        this.damage = this.baseDamage = BASE_DAMAGE;
    }

    @Override
    public AbstractCard makeCopy() {
        return new ScarletNote_Algaria();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            rawDescription = UPGRADE_DESCRIPTION;
            upgradeMagicNumber(UPGRADE_MAGIC);
            upgradeDamage(UPGRADE_DAMGE);
            this.exhaust = false;
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        int stacks = magicNumber + (BlueResonance.triggered(this) ? 2 : 0);
        if (BlueResonance.triggered(this)) {
            if (m.hasPower(Vibrate.POWER_ID)) {
                Vibrate vibrate = (Vibrate) m.getPower(Vibrate.POWER_ID);
                vibrate.increaseStacks(1);
            } else {
                AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(m, p, new Vibrate(m, 1), 1));
            }
        }
        AbstractDungeon.actionManager.addToBottom(new DamageAction(
                m,
                new DamageInfo(p, this.damage, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.SLASH_HORIZONTAL
        ));
        addToTop(new ApplyPowerAction(p, p, new CounterAttack(p, stacks)));
    }

}
