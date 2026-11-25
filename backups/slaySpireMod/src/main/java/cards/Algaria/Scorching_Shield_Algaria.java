package cards.Algaria;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import roland.patches.AbstractCardEnum;
import powers.Fire;
import vfx.PlayerEffect;

public class Scorching_Shield_Algaria extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Scorching_Shield_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/Scorching_Shield_Algaria.png";
    private static final int COST = 2;
    private static final int BASE_MAGIC = 1;
    private static final int UPGRADE_MAGIC = 1;


    public static final String ID = "Scorching_Shield_Algaria";
    public Scorching_Shield_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.SKILL, AbstractCardEnum.Algaria_COLOR, CardRarity.UNCOMMON, CardTarget.SELF);

        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
    }

    @Override
    public AbstractCard makeCopy() {
        return new Scorching_Shield_Algaria();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeMagicNumber(UPGRADE_MAGIC);
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        int totalFireStacks = 0;

        AbstractPower firePower = p.getPower(Fire.POWER_ID);
        if (firePower != null) {
            totalFireStacks += firePower.amount;
        }
        addToTop(new VFXAction(new PlayerEffect(p, "img/effects_Roland/Algaria/Scorching_Shield_Algaria_Effect.png"), 0.3f));

        for (AbstractMonster monster : AbstractDungeon.getCurrRoom().monsters.monsters) {
            if (!monster.isDeadOrEscaped()) {
                AbstractPower firePowerOnMonster = monster.getPower(Fire.POWER_ID);
                if (firePowerOnMonster != null) {
                    totalFireStacks += firePowerOnMonster.amount;
                }
            }
        }

        if (totalFireStacks > 0) {
            totalFireStacks = totalFireStacks * magicNumber;
            addToBot(new GainBlockAction(p, p, totalFireStacks));
        }
    }
}
