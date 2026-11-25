package powers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.LoseHPAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;

public class ContractFree extends AbstractPower {

    public static final String POWER_ID = "roland:ContractFree";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    private int selectedCost;

    public ContractFree(AbstractCreature owner) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.type = PowerType.BUFF;
        this.amount = 0;
        this.isTurnBased = true;

        String path128 = "img/powers_Roland/ContractFree128.png";
        String path48 = "img/powers_Roland/ContractFree48.png";
        this.region128 = new TextureAtlas.AtlasRegion(new Texture(path128), 0, 0, 128, 128);
        this.region48 = new TextureAtlas.AtlasRegion(new Texture(path48), 0, 0, 48, 48);

        updateDescription();
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + this.amount + DESCRIPTIONS[1] + DESCRIPTIONS[2];
    }

    @Override
    public void atStartOfTurn() {
        java.util.Random rng = new java.util.Random();
        this.selectedCost = rng.nextInt(3) + 1;
        this.amount = this.selectedCost;
        flash();
        updateDescription();
    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
        if (card.costForTurn == this.selectedCost) {
            return;
        }
        if (card.cost == this.selectedCost) {
            card.setCostForTurn(0);
        } else if (card.cost > 0) {
            addToBot((AbstractGameAction)new LoseHPAction(this.owner, this.owner, 6));
        }
    }

    @Override
    public void onInitialApplication() {
        super.onInitialApplication();
        for (AbstractCard c : AbstractDungeon.player.hand.group) {
            if (c.cost == this.selectedCost) {
                c.setCostForTurn(0);
            }
        }
    }

    @Override
    public void onDrawOrDiscard() {
        for (AbstractCard c : AbstractDungeon.player.hand.group) {
            if (c.cost == this.selectedCost) {
                c.setCostForTurn(0);
            } else if (c.cost != 0) {

                c.freeToPlayOnce = false;
            }
        }
    }

    public AbstractPower makeCopy() {
        return new ContractFree(owner);
    }
}