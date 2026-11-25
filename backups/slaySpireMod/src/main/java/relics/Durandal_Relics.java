package relics;

import actions.DamageThresholdTriggerAction;
import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import powers.Durandal;


public class Durandal_Relics extends CustomRelic {
    public static final String ID = "Durandal_Relics";
    private static final String IMG = "img/relics_Roland/Durandal.png";
    private static final String IMG_OTL = "img/relics_Roland/outline/Durandal.png";


    public Durandal_Relics() {
        super(ID, ImageMaster.loadImage(IMG), ImageMaster.loadImage(IMG_OTL), RelicTier.UNCOMMON, LandingSound.CLINK);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public AbstractRelic makeCopy() {
        return new Durandal_Relics();
    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
        if (card.type == AbstractCard.CardType.ATTACK) {
            addToBot(new DamageThresholdTriggerAction(card, 10, () -> {
                return new ApplyPowerAction(
                        AbstractDungeon.player,
                        AbstractDungeon.player,
                        new Durandal(AbstractDungeon.player,1),
                        1
                );
            }));
        }
    }
}
