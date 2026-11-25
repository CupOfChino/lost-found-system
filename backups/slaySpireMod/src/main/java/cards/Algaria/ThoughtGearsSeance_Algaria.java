package cards.Algaria;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.vfx.combat.GrandFinalEffect;
import roland.patches.AbstractCardEnum;
import powers.Kick;
import powers.ThoughtGears;

public class ThoughtGearsSeance_Algaria extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("ThoughtGearsSeance_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/ThoughtGearsSeance_Algaria.png";
    private static final int COST = 1;
    public static final int BASE_MAGIC = 2;
    public static final int UPGRADE_MAGIC = 1;
    public static final int BASE_DAMAGE = 18;
    public static final int UPGRADE_DAMAGE = 8;
    public static final String ID = "ThoughtGearsSeance_Algaria";

    public ThoughtGearsSeance_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.ATTACK, AbstractCardEnum.Algaria_COLOR, CardRarity.RARE, CardTarget.ALL_ENEMY);
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
        this.damage = this.baseDamage = BASE_DAMAGE;
        this.isMultiDamage = true;
    }

    @Override
    public AbstractCard makeCopy() {
        return new ThoughtGearsSeance_Algaria();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeDamage(UPGRADE_DAMAGE);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public boolean canUse(AbstractPlayer p, AbstractMonster m) {
        boolean canUse = super.canUse(p, m);

        if (!canUse) {
            return false;
        }

        ThoughtGears power = (ThoughtGears) p.getPower(ThoughtGears.POWER_ID);
        int stacks = (power != null) ? power.amount : 0;

        if (stacks < 10) {
            String message;
            switch (Settings.language) {
                case ZHS:
                    message = "需要至少 10 层 [思想齿轮] 才能使用这张卡。";
                    break;
                case ENG:
                    message = "You need at least 10 Thought Gears to use this card.";
                    break;
                default:
                    message = "You need at least 10 Thought Gears to use this card.";
                    break;
            }
            this.cantUseMessage = message;
            return false;
        }

        return true;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        if (Settings.FAST_MODE) {
            addToBot(new VFXAction(new GrandFinalEffect(), 0.7F));
        } else {
            addToBot(new VFXAction(new GrandFinalEffect(), 1.0F));
        }

        addToBot(new DamageAllEnemiesAction(p, this.multiDamage, this.damageTypeForTurn, AbstractGameAction.AttackEffect.SLASH_HEAVY));

        for (AbstractMonster mo : AbstractDungeon.getCurrRoom().monsters.monsters) {
            addToBot(new ApplyPowerAction(mo, p, new Kick(mo, p, 1), 1));
        }

        ThoughtGears power = (ThoughtGears) p.getPower(ThoughtGears.POWER_ID);
        if (power != null && power.amount > 10) {
            addToBot(new ApplyPowerAction(p,p, new ThoughtGears(p,-10)));
        } else if (power != null && power.amount == 10) {
            addToBot(new RemoveSpecificPowerAction(p,p,ThoughtGears.POWER_ID));
        }
    }

    @Override
    public void triggerOnGlowCheck() {
        this.glowColor = AbstractCard.BLUE_BORDER_GLOW_COLOR.cpy();

        ThoughtGears power = (ThoughtGears) AbstractDungeon.player.getPower(ThoughtGears.POWER_ID);
        int stacks = (power != null) ? power.amount : 0;

        if (stacks >= 10) {
            this.glowColor = AbstractCard.GOLD_BORDER_GLOW_COLOR.cpy();
        }
    }
}
