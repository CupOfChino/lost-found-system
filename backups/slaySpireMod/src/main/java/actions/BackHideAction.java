package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.badlogic.gdx.math.MathUtils;

import java.awt.*;

public class BackHideAction extends AbstractGameAction {
    private final AbstractCreature target;
    private final float targetAlpha;  // 目标透明度
    private final float startAlpha;   // 起始透明度

    // 默认构造函数（恢复到完全可见）
    public BackHideAction(AbstractCreature target) {
        this(target, 1.0f, 0.5f); // 默认1秒恢复
    }

    // 完整参数构造函数
    public BackHideAction(AbstractCreature target, float targetAlpha, float duration) {
        this.target = target;
        this.duration = duration;
        this.startAlpha = target.tint.color.a; // 从当前透明度开始
        this.targetAlpha = targetAlpha;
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
            target.tint.color.a = targetAlpha;
            this.isDone = true;
            return;
        }

        float progress = 1f - (this.duration / this.startDuration);
        target.tint.color.a = MathUtils.lerp(startAlpha, targetAlpha, progress);
        this.tickDuration();
    }
}