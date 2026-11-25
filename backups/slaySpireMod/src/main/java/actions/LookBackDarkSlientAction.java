package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.vfx.combat.InflameEffect;
import powers.MemoryCount;

public class LookBackDarkSlientAction extends AbstractGameAction {
    private DamageInfo info;
    private AbstractCard card;
    private boolean upgraded;

    public LookBackDarkSlientAction(AbstractCard card, AbstractCreature target, DamageInfo info, AttackEffect effect, boolean upgraded) {
        this.info = info;
        this.card = card;
        this.target = target;
        this.attackEffect = effect;
        this.upgraded = upgraded;
        this.actionType = ActionType.DAMAGE;
    }

    @Override
    public void update() {
        if (this.target != null && this.target.currentHealth > 0) {
            // 添加视觉效果
            addToTop(new VFXAction(AbstractDungeon.player, new InflameEffect(AbstractDungeon.player), 0.01F));

            int damageTimes = calculateDamageTimes();

            for (int i = 0; i < damageTimes; i++) {
                // 应用伤害
                addToBot(new DamageAction(this.target, this.info, this.attackEffect));
                // 应用附加效果（如MemoryCount）
                addToBot(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player, new MemoryCount(AbstractDungeon.player, 1), 1));
            }
        }

        this.isDone = true;
    }

    private int calculateDamageTimes() {
        int count = 0;
        for (AbstractCard c : AbstractDungeon.actionManager.cardsPlayedThisCombat) {
            if (c != null && c.cardID.equals(card.cardID)) {
                count++;
            }
        }

        count += 1; // 至少一次

        if (upgraded) {
            count += 1;
        }

        return count;
    }
}