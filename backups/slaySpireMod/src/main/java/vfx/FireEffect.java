package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

public class FireEffect extends AbstractGameEffect {
    private Texture img;
    private float x, y; // 特效位置
    private float scale; // 初始缩放比例

    public FireEffect(float x, float y, float initialScale) {
        this.img = new Texture("img/powers_Roland/Fire128.png");
        this.x = x;
        this.y = y;
        this.scale = initialScale;
        this.duration = this.startingDuration = 1f; // 特效持续时间
    }

    @Override
    public void update() {
        if (this.scale < 3.0f) { // 最大放大到3倍
            this.scale += Gdx.graphics.getDeltaTime() * 2; // 根据帧率调整缩放速度
        } else {
            this.isDone = true; // 完成后标记为完成
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        TextureRegion region = new TextureRegion(img);

        sb.draw(region,
                x, y,
                img.getWidth() / 2.0f, img.getHeight() / 2.0f,
                img.getWidth(), img.getHeight(),
                scale, scale,
                0);
    }

    @Override
    public void dispose() {
        img.dispose();
    }
}