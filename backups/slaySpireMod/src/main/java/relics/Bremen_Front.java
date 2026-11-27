package relics;

import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import powers.guou;
import powers.hohei;
import powers.wawu;



public class Bremen_Front extends CustomRelic {
    public static final String ID = "Bremen_Front";
    private static final String IMG = "img/relics_Roland/Bremen_Front.png";
    private static final String IMG_OTL = "img/relics_Roland/outline/Bremen_Front.png";


    public Bremen_Front() {
        super(ID, ImageMaster.loadImage(IMG), ImageMaster.loadImage(IMG_OTL), RelicTier.UNCOMMON, LandingSound.CLINK);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public AbstractRelic makeCopy() {
        return new Bremen_Front();
    }

    @Override
    public void atBattleStart() {
        flash();
        int roll = AbstractDungeon.miscRng.random(2);
        AbstractPower power;
        if (roll == 0) power = new wawu(AbstractDungeon.player);
        else if (roll == 1) power = new guou(AbstractDungeon.player);
        else power = new hohei(AbstractDungeon.player);
        addToBot(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player, power, 1));
    }


}
