package relics;

import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.helpers.PowerTip;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import patches.BattleState;
import powers.Blue;

public class Headdress extends CustomRelic {
    public static final String ID = "Headdress";
    private static final String IMG = "img/relics_Roland/Headdress.png";
    private static final String IMG_OTL = "img/relics_Roland/outline/Headdress.png";

    public Headdress() {
        super(ID, ImageMaster.loadImage(IMG), ImageMaster.loadImage(IMG_OTL), RelicTier.STARTER, LandingSound.CLINK);
        this.tips.clear();
        this.tips.add(new PowerTip(this.name, this.description)); // 刷新提示
    }

    @Override
    public void setCounter(int ignored) {
        super.setCounter(-1); // 旧存档可能保留了已废弃的显示数字。
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0] + DESCRIPTIONS[1];
    }

    @Override
    public void atBattleStart() {
        addToBot(new ApplyPowerAction(
                AbstractDungeon.player,
                AbstractDungeon.player,
                new Blue(AbstractDungeon.player),
                1
        ));
        addToBot(new GainEnergyAction(1));
        BattleState.blueCheckTriggerCount = 0;
    }

    @Override
    public void onVictory() {
        BattleState.blueCheckTriggerCount = 0;
        System.out.println("[CustomPlayer] 战斗胜利，重置 blueCheckTriggerCount 至: " + BattleState.blueCheckTriggerCount);

    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {

    }


    @Override
    public AbstractRelic makeCopy() {
        return new Headdress();
    }
}