package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

public class Usually_AttackEffect extends AbstractGameEffect {
    private Texture img;
    private float x, y;
    private static final float DURATION = 0.5f; // 动画持续时间

    public Usually_AttackEffect(AbstractCreature target, String texturePath) {
        this.img = new Texture(Gdx.files.internal(texturePath));
        this.duration = this.startingDuration = DURATION;

        // 设置图像位置为目标怪物中心
        this.x = target.hb.cX - (img.getWidth() / 2.0F);
        this.y = target.hb.cY - (img.getHeight() / 2.0F);

        // 立即播放音效
        CardCrawlGame.sound.play("ATTACK_HEAVY", 1.0f);
    }

    @Override
    public void update() {
        this.duration -= Gdx.graphics.getDeltaTime();
        if (this.duration < 0) {
            this.isDone = true;
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        sb.setColor(1.0f, 1.0f, 1.0f, Math.max(this.duration / this.startingDuration, 0));
        sb.draw(img, x, y);
    }

    @Override
    public void dispose() {
        img.dispose(); // 释放资源
    }
}
