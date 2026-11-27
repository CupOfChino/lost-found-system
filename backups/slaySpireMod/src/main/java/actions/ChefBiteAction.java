package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.MinionPower;
import com.megacrit.cardcrawl.vfx.combat.FlashAtkImgEffect;
import java.util.ArrayList;

/** 一次全体啃咬。每次命中当场检查斩杀，包括结束战斗的最后一击。 */
public class ChefBiteAction extends AbstractGameAction {
    public ChefBiteAction() {
        actionType = ActionType.DAMAGE;
    }

    @Override
    public void update() {
        AbstractPlayer player = AbstractDungeon.player;
        ArrayList<AbstractMonster> enemies = new ArrayList<>(AbstractDungeon.getMonsters().monsters);
        int[] damage = DamageInfo.createDamageMatrix(1, true);
        for (AbstractPower power : player.powers) power.onDamageAllEnemies(damage);
        for (int i = 0; i < enemies.size(); i++) {
            AbstractMonster enemy = enemies.get(i);
            if (enemy.isDeadOrEscaped() || enemy.halfDead || enemy.currentHealth <= 0) continue;
            boolean canFeed = !enemy.hasPower(MinionPower.POWER_ID);
            AbstractDungeon.effectList.add(new FlashAtkImgEffect(enemy.hb.cX, enemy.hb.cY, AttackEffect.BLUNT_LIGHT));
            enemy.damage(new DamageInfo(player, damage[i], DamageInfo.DamageType.THORNS));
            if (canFeed && !enemy.halfDead && enemy.currentHealth <= 0 && enemy.lastDamageTaken > 0) {
                player.increaseMaxHp(4, true);
            }
        }
        isDone = true;
    }
}
