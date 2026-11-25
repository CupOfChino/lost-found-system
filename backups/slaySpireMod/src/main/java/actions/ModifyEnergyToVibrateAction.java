package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;
import powers.Vibrate;

public class ModifyEnergyToVibrateAction extends AbstractGameAction {
    private AbstractMonster monster;
    private AbstractPlayer player;
    private boolean upgraded;

    public ModifyEnergyToVibrateAction(AbstractMonster monster, AbstractPlayer player, boolean upgraded) {
        this.monster = monster;
        this.player = player;
        this.upgraded = upgraded;
        this.duration = Settings.ACTION_DUR_FAST;
    }

    @Override
    public void update() {
        if (monster == null || monster.isDeadOrEscaped()) {
            isDone = true;
            return;
        }

        int boostValue = upgraded ? 2 : 1;

        if (monster.hasPower(Vibrate.POWER_ID)) {
            Vibrate vibrate = (Vibrate) monster.getPower(Vibrate.POWER_ID);
            int originalAmount = vibrate.amount;
            int doubledAmount = Math.min(originalAmount * 2, 7);

            vibrate.amount = doubledAmount;
            vibrate.updateDescription();
            vibrate.flash();

            System.out.println("[ModifyEnergyToVibrate] 原层数: " + originalAmount + ", 新层数: " + doubledAmount);

            int targetEnergy = doubledAmount + boostValue;
            int currentEnergy = EnergyPanel.totalCount;
            int delta = targetEnergy - currentEnergy;

            System.out.println("[ModifyEnergyToVibrate] 当前能量: " + currentEnergy + ", 目标能量: " + targetEnergy + ", 差值: " + delta);

            if (delta != 0) {
                AbstractDungeon.actionManager.addToTop(new GainEnergyAction(delta));
            }
        } else {
            System.out.println("[ModifyEnergyToVibrate] 目标没有 Vibrate，不触发");
        }

        isDone = true;
    }
}