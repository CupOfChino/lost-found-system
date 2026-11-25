package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import powers.Vibrate;

public class FinaleAction extends AbstractGameAction {
    private AbstractPlayer player;
    private int damage;
    private int magicNumber;

    public FinaleAction(AbstractPlayer player, int damage, int magicNumber) {
        this.player = player;
        this.damage = damage;
        this.magicNumber = magicNumber;
    }

    @Override
    public void update() {
        for (AbstractMonster m : AbstractDungeon.getCurrRoom().monsters.monsters) {
            if (!m.isDeadOrEscaped()) {
                int vibrateAmount = 0;
                if (m.hasPower(Vibrate.POWER_ID)) {
                    vibrateAmount = ((Vibrate) m.getPower(Vibrate.POWER_ID)).amount;
                }
                int totalDamage = damage + (vibrateAmount * magicNumber);

                AbstractDungeon.actionManager.addToBottom(new DamageAction(
                        m,
                        new DamageInfo(player, totalDamage, DamageInfo.DamageType.NORMAL),
                        AttackEffect.SLASH_HORIZONTAL
                ));
            }
        }

        for (AbstractMonster m : AbstractDungeon.getCurrRoom().monsters.monsters) {
            if (!m.isDeadOrEscaped() && m.hasPower(Vibrate.POWER_ID)) {
                AbstractDungeon.actionManager.addToBottom(
                        new RemoveSpecificPowerAction(m, m, Vibrate.POWER_ID)
                );
            }
        }

        isDone = true;
    }
}