package relics;

import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import powers.ThoughtGears;

import static com.megacrit.cardcrawl.dungeons.AbstractDungeon.player;

public class GearGod_Front extends CustomRelic {
    public static final String ID = "GearGod_Front";
    private static final String IMG = "img/relics_Roland/GearGod_Front.png";
    private static final String IMG_OTL = "img/relics_Roland/outline/GearGod_Front.png";

    public GearGod_Front() {
        super(ID, ImageMaster.loadImage(IMG), ImageMaster.loadImage(IMG_OTL), RelicTier.UNCOMMON, LandingSound.CLINK);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public AbstractRelic makeCopy() {
        return new GearGod_Front();
    }

    @Override
    public void atBattleStart() {
        flash();
        addToBot(new ApplyPowerAction(player, player, new ThoughtGears(player, 10), 10));
    }

}
