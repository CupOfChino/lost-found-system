package relics;

import actions.ArchetypalHexagramAction;
import actions.DarkSlientGloves_RolandAction;
import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.PenNibPower;
import com.megacrit.cardcrawl.powers.watcher.VigorPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import powers.DarkSlient;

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
        if (selectedCards.size() < 4) { // 如果还有未选择的卡牌，则触发发现逻辑
            addToBot(new ArchetypalHexagramAction(selectedCards));
        } else {
            // 重置选择状态，开始新的轮回
            selectedCards.clear();
        }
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
