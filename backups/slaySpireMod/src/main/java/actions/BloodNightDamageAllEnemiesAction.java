package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.vfx.combat.BiteEffect;
import com.megacrit.cardcrawl.vfx.combat.FlyingOrbEffect;
import powers.Blood;

import static com.megacrit.cardcrawl.dungeons.AbstractDungeon.player;

public class BloodNightDamageAllEnemiesAction extends AbstractGameAction {
    private final int baseDamage;
    private boolean showedBites;

    public BloodNightDamageAllEnemiesAction(AbstractCreature source, int baseDamage) {
        this.duration = Settings.FAST_MODE ? .1f : .3f;
        this.actionType = ActionType.DAMAGE;
        this.source = source;
        this.baseDamage = baseDamage;
    }

    @Override
    public void update() {
        if (!showedBites) {
            showedBites = true;
            for (AbstractMonster enemy : AbstractDungeon.getMonsters().monsters) {
                if (!enemy.isDeadOrEscaped() && !enemy.halfDead && enemy.currentHealth > 0) {
                    AbstractDungeon.effectList.add(new BiteEffect(enemy.hb.cX, enemy.hb.cY - 40f * Settings.scale,
                            Settings.GOLD_COLOR.cpy()));
                }
            }
        }
        tickDuration();
        if (!isDone) return;
        int drained = 0;
        for (AbstractMonster enemy : AbstractDungeon.getMonsters().monsters) {
            if (enemy.isDeadOrEscaped() || enemy.halfDead || enemy.currentHealth <= 0) continue;
            int hpBefore = enemy.currentHealth;
            enemy.damage(new DamageInfo(source, baseDamage, DamageInfo.DamageType.THORNS));
            int lost = Math.max(0, hpBefore - Math.max(0, enemy.currentHealth));
            drained += lost;
            for (int i = 0; i < Math.min(10, lost / 2); i++) {
                AbstractDungeon.effectList.add(new FlyingOrbEffect(enemy.hb.cX, enemy.hb.cY));
            }
        }
        if (drained > 0) {
            source.heal(drained);
            addToBot(new ApplyPowerAction(player, player, new Blood(player, drained), drained));
        }
    }
}
