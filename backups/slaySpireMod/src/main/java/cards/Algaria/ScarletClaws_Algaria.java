package cards.Algaria;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.evacipated.cardcrawl.mod.stslib.actions.common.DamageCallbackAction;
import com.megacrit.cardcrawl.actions.common.HealAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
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
    private static final int BASE_DAMAGE = 4;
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
        for (int i = 0; i < magicNumber; i++) {
            String art = "img/effects_Roland/Blood_Attack_" + (i % 2 + 1) + ".png";
            addToBot(new VFXAction(new Usually_AttackEffect(m, art), 0.25f));
            addToBot(new DamageCallbackAction(m, new DamageInfo(p, damage, damageTypeForTurn),
                    AbstractGameAction.AttackEffect.NONE, dealt -> {
                Blood blood = (Blood) p.getPower(Blood.POWER_ID);
                if (dealt > 0 && blood != null && blood.amount >= 10) {
                    addToTop(new HealAction(p, p, 2));
                }
                addToTop(new ApplyPowerAction(p, p, new Blood(p, 2), 2));
            }));
        }
    }
}
