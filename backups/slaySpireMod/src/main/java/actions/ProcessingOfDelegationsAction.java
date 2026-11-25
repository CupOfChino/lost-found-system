package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.vfx.GainPennyEffect;
import com.megacrit.cardcrawl.vfx.combat.FlashAtkImgEffect;
import powers.Hunting;

public class ProcessingOfDelegationsAction extends AbstractGameAction {
    private AbstractPlayer player;
    private AbstractMonster target;
    private int damage;
    private int goldIncrease;

    public ProcessingOfDelegationsAction(AbstractPlayer player, AbstractMonster target, int damage, int goldIncrease) {
        this.player = player;
        this.target = target;
        this.damage = damage;
        this.goldIncrease = goldIncrease;
        this.actionType = ActionType.DAMAGE;
        this.duration = 0.1F; // 动作持续时间
    }

    @Override
    public void update() {
        if (this.duration == 0.1F && this.target != null && !this.target.isDeadOrEscaped()) {
            // 显示攻击特效
            AbstractDungeon.effectList.add(new FlashAtkImgEffect(this.target.hb.cX, this.target.hb.cY, AttackEffect.SLASH_HORIZONTAL));
            // 对目标造成伤害
            this.target.damage(new DamageInfo(player, this.damage, DamageInfo.DamageType.NORMAL));

            // 检查目标是否已经被此次攻击击杀并且拥有 Hunting 状态
            if ((this.target.currentHealth <= 0 || this.target.isDying) && this.target.hasPower(Hunting.POWER_ID)) {
                // 如果目标死亡，则增加金币
                player.gainGold(goldIncrease);
                for (int i = 0; i < goldIncrease; i++) {
                    AbstractDungeon.effectList.add(new GainPennyEffect(player, target.hb.cX, target.hb.cY, player.hb.cX, player.hb.cY, true));
                }
            }
        }
        this.isDone = true;
    }
}