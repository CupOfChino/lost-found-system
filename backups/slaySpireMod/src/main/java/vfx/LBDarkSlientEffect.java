package vfx;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

public class LBDarkSlientEffect extends AbstractGameEffect {
    private float x;
    private float y;

    public LBDarkSlientEffect(AbstractCreature target) {
        this.duration = 0.5F; // 动画持续时间
        this.startingDuration = 0.5F;

        // 获取目标位置
        this.x = target.hb.cX - (float) ImageMaster.loadImage("img/effects_Roland/LBDarkSlient_1.png").getWidth() / 2.0F;
        this.y = target.hb.cY - (float) ImageMaster.loadImage("img/effects_Roland/LBDarkSlient_1.png").getHeight() / 2.0F;
    }

    @Override
    public void update() {
        super.update();
        if (this.isDone) return;
    }

    @Override
    public void render(SpriteBatch sb) {
        sb.setColor(1.0F, 1.0F, 1.0F, this.duration / this.startingDuration); // 淡出效果
        sb.draw(ImageMaster.loadImage("img/effects_Roland/LBDarkSlient_1.png"),
                this.x,
                this.y);
    }

    @Override
    public void dispose() {
        // 不需要释放资源
    }
}