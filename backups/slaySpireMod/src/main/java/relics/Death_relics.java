package relics;

import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import cards.MemoryDeath_Roland;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndObtainEffect;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.core.Settings;
import powers.Death_power;

public class Death_relics extends CustomRelic {
    public static final String ID = "Death_relics";
    private static final String IMG = "img/relics_Roland/Death_relics.png";
    private static final String IMG_OTL = "img/relics_Roland/outline/Death_relics.png";

    public Death_relics() {
        super(ID, ImageMaster.loadImage(IMG), ImageMaster.loadImage(IMG_OTL), RelicTier.UNCOMMON, LandingSound.CLINK);
        this.counter = 0;
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }


    @Override
    public void onEquip() {
        flash();
        AbstractDungeon.effectList.add(new ShowCardAndObtainEffect(
                new MemoryDeath_Roland(), Settings.WIDTH * .5f, Settings.HEIGHT * .5f));
    }


    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
        if (card.type == AbstractCard.CardType.ATTACK || card.type == AbstractCard.CardType.SKILL) {
            this.counter++;

            if (this.counter >= 4) {
                flash();
                addToBot(new ApplyPowerAction(
                        AbstractDungeon.player,
                        AbstractDungeon.player,
                        new Death_power(AbstractDungeon.player, 1),
                        1
                ));
                this.counter = 0;
            }
        }
    }

    @Override
    public void atBattleStart() {
        counter = 0;
    }

    @Override
    public void onVictory() {
        this.counter = 0;
    }

    @Override
    public AbstractRelic makeCopy() {
        return new Death_relics();
    }




}
