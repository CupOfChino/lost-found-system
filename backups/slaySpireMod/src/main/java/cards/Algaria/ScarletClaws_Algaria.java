package cards.Algaria;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.HealAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;
import powers.Blood;
import vfx.Usually_AttackEffect;

public class ScarletClaws_Algaria extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("ScarletClaws_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/ScarletClaws_Algaria.png";
    private static final int COST = 1;
    private static final int BASE_DAMAGE = 5;
    private static final int UPGRADE_DAMAGE = 2;
    private static final int BASE_MAGIC = 2;

    public static final String ID = "ScarletClaws_Algaria";
    public ScarletClaws_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.ATTACK, AbstractCardEnum.Algaria_COLOR, CardRarity.UNCOMMON, CardTarget.ENEMY);
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
        this.damage = this.baseDamage = BASE_DAMAGE;
    }

    @Override
    public AbstractCard makeCopy() {
        return new ScarletClaws_Algaria();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            rawDescription = UPGRADE_DESCRIPTION;
            upgradeDamage(UPGRADE_DAMAGE);
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        Blood bloodPower = (Blood) p.getPower(Blood.POWER_ID);
        for (int i = 0; i < this.magicNumber; i++) {
            if (i == 0) {
                addToTop(new VFXAction(new Usually_AttackEffect(m, "img/effects_Roland/Blood_Attack_1.png"), 0.25f));
            } else if(i == 1) {
                addToTop(new VFXAction(new Usually_AttackEffect(m, "img/effects_Roland/Blood_Attack_2.png"), 0.25f));
            }
            addToTop(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn),
                    AbstractGameAction.AttackEffect.NONE));
            addToBot((AbstractGameAction)new HealAction((AbstractCreature)p, (AbstractCreature)p, 2));
            if (bloodPower != null) {
                bloodPower.stackPower(2);
                bloodPower.updateDescription();
            } else {
                addToBot(new ApplyPowerAction(p, p, new Blood(p, 2), 2));
            }
        }
    }
}
