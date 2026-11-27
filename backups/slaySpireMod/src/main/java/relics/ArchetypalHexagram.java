package relics;

import actions.ArchetypalHexagramAction;
import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.relics.AbstractRelic;

import java.util.HashSet;

public class ArchetypalHexagram extends CustomRelic {
    public static final String ID = "ArchetypalHexagram";
    private static final String IMG = "img/relics_Roland/ArchetypalHexagram.png";
    private static final String IMG_OTL = "img/relics_Roland/outline/ArchetypalHexagram.png";

    // 用于记录已被选择的卡片ID
    private HashSet<String> selectedCards = new HashSet<>();

    public ArchetypalHexagram() {
        super(ID, ImageMaster.loadImage(IMG), ImageMaster.loadImage(IMG_OTL), RelicTier.BOSS, LandingSound.CLINK);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void atTurnStart() {
        if (selectedCards.size() >= 4) selectedCards.clear();
        flash();
        addToBot(new ArchetypalHexagramAction(selectedCards));
    }

    @Override
    public void atBattleStart() {
        selectedCards.clear();
    }

    @Override
    public void onVictory() {
        selectedCards.clear();
    }

    @Override
    public AbstractRelic makeCopy() {
        return new ArchetypalHexagram();
    }
}
