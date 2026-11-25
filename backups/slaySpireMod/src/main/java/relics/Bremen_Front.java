package relics;

import basemod.abstracts.CustomRelic;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.vfx.ThoughtBubble;
import powers.guou;
import powers.hohei;
import powers.wawu;

import java.util.ArrayList;

import static actions.Recycle_RolandAction.TEXT;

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
        super.atBattleStart();
        ArrayList<AbstractPower> powerOptions = new ArrayList<>();
        powerOptions.add(new wawu(AbstractDungeon.player));
        powerOptions.add(new guou(AbstractDungeon.player));
        powerOptions.add(new hohei(AbstractDungeon.player));

        int randomIndex = MathUtils.random(0, powerOptions.size() - 1);
        AbstractPower selectedPower = powerOptions.get(randomIndex);

        AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player, selectedPower, 1));
    }


}
