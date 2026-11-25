package actions;

import basemod.BaseMod;
import cards.HundredSlaughtered_Roland;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ScreenShake;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndAddToHandEffect;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndObtainEffect;

public class HundredSlaughteredAction extends AbstractGameAction {
    private final AbstractPlayer p;
    private final AbstractMonster target;
    private final HundredSlaughtered_Roland card;

    public HundredSlaughteredAction(AbstractPlayer p, AbstractMonster target, HundredSlaughtered_Roland card) {
        this.p = p;
        this.target = target;
        this.card = card;
        this.actionType = ActionType.SPECIAL;
        this.duration = Settings.ACTION_DUR_FAST;
    }

    @Override
    public void update() {
        if (this.target != null && (this.target.isDying || this.target.currentHealth <= 0)) {
            CardCrawlGame.screenShake.shake(ScreenShake.ShakeIntensity.MED, ScreenShake.ShakeDur.SHORT, false);

            addToTop(new GainBlockAction(p, p, this.target.maxHealth));
            addToTop(new GainEnergyAction(2));

            this.card.cost = Math.max(0, this.card.cost - 1);
            this.card.costForTurn = this.card.cost;
            this.card.isCostModified = true;
            this.card.initializeDescription();

            if (p.discardPile.contains(this.card)) {
                p.discardPile.removeCard(this.card);
                AbstractDungeon.effectList.add(new ShowCardAndAddToHandEffect(this.card));
            }
        }

        isDone = true;
    }

    public boolean isKillSuccessful() {
        return this.target != null && (this.target.isDying || this.target.currentHealth <= 0);
    }
}