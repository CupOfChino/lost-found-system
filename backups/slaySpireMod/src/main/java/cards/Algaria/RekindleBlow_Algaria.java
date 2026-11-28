package cards.Algaria;

import patches.BlueResonance;
import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;
import powers.Fire;
import vfx.RekindleBlowEffect;

public class RekindleBlow_Algaria extends CustomCard implements BlueResonance.BonusDamage {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("RekindleBlow_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/RekindleBlow_Algaria.png";
    private static final int COST = 2;
    private static final int BASE_DAMAGE = 28;
    private static final int UPGRADE_DAMAGE = 8;

    public static final int BASE_MAGIC = 12;
    public static final int UPGRADE_MAGIC = 3;
    public static final String ID = "RekindleBlow_Algaria";

    public RekindleBlow_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.ATTACK, AbstractCardEnum.Algaria_COLOR, CardRarity.RARE, CardTarget.ENEMY);
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
        this.damage = this.baseDamage = BASE_DAMAGE;
        this.exhaust = true;
    }

    @Override
    public AbstractCard makeCopy() {
        return new RekindleBlow_Algaria();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeMagicNumber(UPGRADE_MAGIC);
            rawDescription = UPGRADE_DESCRIPTION;
            upgradeDamage(UPGRADE_DAMAGE);
            initializeDescription();
        }
    }

    @Override
    public int resonanceBonusDamage() {
        return 6;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        int hitDamage = damage + (BlueResonance.triggered(this) ? resonanceBonusDamage() : 0);
        AbstractDungeon.effectsQueue.add(new RekindleBlowEffect(m));
        addToBot(new DamageAction(m, new DamageInfo(p, hitDamage, damageTypeForTurn), AbstractGameAction.AttackEffect.SLASH_HORIZONTAL));
        addToBot(new AbstractGameAction() {
            @Override
            public void update() {
                if (m.isDying || m.currentHealth <= 0) {
                    for (AbstractMonster enemy : AbstractDungeon.getMonsters().monsters) {
                        if (!enemy.isDeadOrEscaped()) {
                            addToBot(new ApplyPowerAction(enemy, p, new Fire(enemy, p, magicNumber), magicNumber));
                        }
                    }
                    addToBot(new MakeTempCardInHandAction(new ScorchingAshes_Algaria()));
                } else {
                    addToBot(new MakeTempCardInHandAction(new FlameOfDespair_Algaria()));
                }
                isDone = true;
            }
        });
    }
}
