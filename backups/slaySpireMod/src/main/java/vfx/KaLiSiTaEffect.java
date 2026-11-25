package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

public class KaLiSiTaEffect extends AbstractGameEffect {
    private Texture img;
    private float x, y;
    private static final float DURATION = 0.5f; // 持续时间

    public KaLiSiTaEffect(AbstractCreature target) {
        this.img = new Texture(Gdx.files.internal("img/effects_Roland/KaLiSiTaAttack_1.png"));
        this.duration = this.startingDuration = DURATION;

        // 设置图像位置为目标怪物的位置
        this.x = target.hb.cX - (img.getWidth() / 2.0F);
        this.y = target.hb.cY - (img.getHeight() / 2.0F);

        CardCrawlGame.sound.playA("KaLiSiTa_Attack", 0.8f); // 攻击音效
    }

    @Override
    public void update() {
        if (this.duration == this.startingDuration) {
            // 可以在这里初始化其他效果或设置
        }
        this.duration -= Gdx.graphics.getDeltaTime();
        if (this.duration < 0) {
            this.isDone = true;
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        sb.setColor(1.0f, 1.0f, 1.0f, Math.max(this.duration / this.startingDuration, 0)); // 根据剩余时间调整透明度
        sb.draw(img, x, y);
    }

    @Override
    public void dispose() {
        img.dispose(); // 释放资源
    }
}