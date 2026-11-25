package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.badlogic.gdx.math.MathUtils;

public class HideAction extends AbstractGameAction {
    private final AbstractCreature target;
    private final float startAlpha;

    public HideAction(AbstractCreature target) {
        this(target, 0.5f); // 默认使用0.5秒持续时间
    }

    public HideAction(AbstractCreature target, float duration) {
        this.target = target;
        this.duration = duration;
        this.startAlpha = target.tint.color.a;
        this.actionType = ActionType.SPECIAL;
    }

    @Override
    public void update() {
        if (target == null || target.isDeadOrEscaped()) {
            this.isDone = true;
            return;
        }

        // 处理立即完成的情况
        if (this.duration <= 0f) {
            target.tint.color.a = 0.0f;
            this.isDone = true;
            return;
        }

        float progress = 1f - (this.duration / this.startDuration);
        target.tint.color.a = MathUtils.lerp(startAlpha, 0.0f, progress);
        this.tickDuration();
    }

}