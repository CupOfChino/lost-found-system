package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

public class DurandalEffect extends AbstractGameEffect {
    private Texture img;
    private float x, y;
    private static final float DURATION = 0.5f; // 动画持续时间
    private String soundKey; // 用于存储音效键值

    public DurandalEffect(AbstractCreature target, String texturePath, String soundKey) {
        this.img = new Texture(Gdx.files.internal(texturePath));
        this.duration = this.startingDuration = DURATION;
        this.soundKey = soundKey; // 初始化音效键值

        // 设置图像位置为目标怪物中心
        this.x = target.hb.cX - (img.getWidth() / 2.0F);
        this.y = target.hb.cY - (img.getHeight() / 2.0F);

        // 立即播放音效
        CardCrawlGame.sound.play(soundKey, 1.0f);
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