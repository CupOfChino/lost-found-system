package cards.Algaria;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.WeakPower;
import roland.patches.AbstractCardEnum;
import powers.CounterAttack;
import powers.Kick;

public class Beaten_Algaria extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Beaten_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/Beaten_Algaria.png";
    private static final int COST = 1;
    private static final int BASE_MAGIC = 2;
    private static final int UPGRADE_MAGIC = 1;
    private static final int BASE_DAMAGE = 20;
    private static final int UPGRADE_DAMAGE = 8;
    public static final String ID = "Beaten_Algaria";
    public Beaten_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.ATTACK, AbstractCardEnum.Algaria_COLOR, CardRarity.SPECIAL, CardTarget.ENEMY);
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
        this.damage = this.baseDamage = BASE_DAMAGE;
        this.exhaust = true;
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeMagicNumber(1);
            upgradeDamage(UPGRADE_DAMAGE);
            initializeDescription();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new Beaten_Algaria();
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        DamageInfo damageInfo = new DamageInfo(p, this.damage, DamageInfo.DamageType.NORMAL);

        DamageAction damageAction = new DamageAction(m, damageInfo, AbstractGameAction.AttackEffect.SLASH_HORIZONTAL);
        addToBot(damageAction);

        addToBot(new AbstractGameAction() {
            @Override
            public void update() {
                if (damageAction.isDone) {
                    int actualDamage = damageInfo.output;
                    if (actualDamage > 0) {
                        AbstractPower counterAttackPower = new CounterAttack(p, actualDamage);
                        addToTop(new ApplyPowerAction(p, p, counterAttackPower));
                    }

                    isDone = true;
                }
            }
        });
        addToBot(new ApplyPowerAction(m, p, new WeakPower(m, this.magicNumber, false), this.magicNumber));
    }
}
