package relics;

import basemod.abstracts.CustomRelic;
import cards.DarkSlientGloves_Roland;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.helpers.PowerTip;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import powers.DarkSlient;

public class DarkSlientGloves extends CustomRelic {
    public static final String ID = "DarkSlientGloves";
    private static final String IMG = "img/relics_Roland/DarkSlientGloves.png";
    private static final String IMG_OTL = "img/relics_Roland/outline/DarkSlientGloves.png";

    public DarkSlientGloves() {
        super(ID, ImageMaster.loadImage(IMG), ImageMaster.loadImage(IMG_OTL), RelicTier.STARTER, LandingSound.CLINK);
        this.counter = 0;
        this.tips.clear();
        this.tips.add(new PowerTip(this.name, this.description)); // 刷新提示
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0] + DESCRIPTIONS[1];
    }

    @Override
    public void atBattleStart() {
        this.counter = 0;
        AbstractCard card = new DarkSlientGloves_Roland();
        AbstractDungeon.actionManager.addToBottom(new MakeTempCardInHandAction(card, true));
        flash();
    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
        if (card.type == AbstractCard.CardType.ATTACK) {
            this.counter = (this.counter + 1) % 3;

            if (this.counter == 0 && AbstractDungeon.player instanceof characters.Roland) {
                AbstractDungeon.topLevelEffects.add(new vfx.GloveLightEffect(AbstractDungeon.player));
            }
            if (this.counter == 2) {
                flash();
                addToBot(new ApplyPowerAction(
                        AbstractDungeon.player,
                        AbstractDungeon.player,
                        new DarkSlient(AbstractDungeon.player, 1),
                        1
                ));
            }
        }
    }

    //@Override
    //public void atTurnStart() {
        //int energyToConsume = AbstractDungeon.miscRng.random(1, 2);
        //addToBot((AbstractGameAction)new GainEnergyAction(-energyToConsume));
       // addToBot(new DarkSlientGloves_RolandAction());
        //flash();
    //}


    @Override
    public void onVictory() {
        this.counter = 0;
    }

    @Override
    public AbstractRelic makeCopy() {
        return new DarkSlientGloves();
    }
}