package actions;


import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.UIStrings;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;
import powers.Durandal;

public class Recycle_RolandAction extends AbstractGameAction {
    private static final UIStrings uiStrings = CardCrawlGame.languagePack.getUIString("RecycleAction");

    public static final String[] TEXT = uiStrings.TEXT;

    private AbstractPlayer p = AbstractDungeon.player;

    public void update() {
        if (this.duration == Settings.ACTION_DUR_FAST) {
            if (this.p.hand.isEmpty()) {
                this.isDone = true;
                return;
            }

            if (this.p.hand.size() == 1) {
                // 处理只有一张卡的情况
                AbstractCard c = this.p.hand.getBottomCard();
                if (c.costForTurn == -1) {
                    addToTop(new GainEnergyAction(EnergyPanel.getCurrentEnergy()));
                } else if (c.costForTurn > 0) {
                    addToTop(new GainEnergyAction(c.costForTurn));
                }
                addToTop(new ApplyPowerAction(p, p, new Durandal(p, c.costForTurn), c.costForTurn));
                this.p.hand.moveToExhaustPile(c);
                tickDuration();
                this.isDone = true;
                return;
            }

            // 直接写死提示语
            AbstractDungeon.handCardSelectScreen.open("Choose a card to recycle.", 1, false);
            return;
        }

        if (!AbstractDungeon.handCardSelectScreen.wereCardsRetrieved) {
            for (AbstractCard c : AbstractDungeon.handCardSelectScreen.selectedCards.group) {
                if (c.costForTurn == -1) {
                    addToTop(new GainEnergyAction(EnergyPanel.getCurrentEnergy()));
                } else if (c.costForTurn > 0) {
                    addToTop(new GainEnergyAction(c.costForTurn));
                }
                addToTop(new ApplyPowerAction(p, p, new Durandal(p, c.costForTurn), c.costForTurn));
                this.p.hand.moveToExhaustPile(c);
            }

            AbstractDungeon.handCardSelectScreen.wereCardsRetrieved = true;
            AbstractDungeon.handCardSelectScreen.selectedCards.clear();
        }

        tickDuration();
        this.isDone = true;
    }
}

