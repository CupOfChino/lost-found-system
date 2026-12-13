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

    @Override public void update() {
        isDone = true;
        if (target == null || target.isDeadOrEscaped()) return;
        roland.echo.EchoView.mark(target);
        AbstractDungeon.effectList.add(new FlashAtkImgEffect(target.hb.cX, target.hb.cY, AttackEffect.SLASH_DIAGONAL));
        target.damage(new DamageInfo(player, damage, DamageInfo.DamageType.NORMAL));
        if (target.currentHealth <= 0 || target.isDying) {
            player.gainGold(goldIncrease);
            for (int i = 0; i < goldIncrease; i++)
                AbstractDungeon.effectList.add(new GainPennyEffect(player, target.hb.cX, target.hb.cY, player.hb.cX, player.hb.cY, true));
        } else {
            addToTop(new com.megacrit.cardcrawl.actions.common.ApplyPowerAction(target, player, new Hunting(target), 1));
        }
    }
}
