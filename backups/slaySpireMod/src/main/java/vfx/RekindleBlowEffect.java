package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Interpolation;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

public class RekindleBlowEffect extends AbstractGameEffect {

    private final Texture img;
    private final float x, y;

    public RekindleBlowEffect(AbstractCreature target) {

        img = new Texture(Gdx.files.internal("img/effects_Roland/Algaria/RekindleBlow_Algaria.png"));
        this.duration = this.startingDuration = 0.5F;
        this.x = target.hb.cX - img.getWidth() / 2.0f; // 水平居中
        this.y = target.hb.cY - img.getHeight() / 2.0f; // 垂直居中
    }

    @Override
    public void update() {
        duration -= Gdx.graphics.getDeltaTime();
        if (duration <= 0.0f) {
            isDone = true;
            img.dispose();
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        sb.setColor(1.0f, 1.0f, 1.0f, this.duration / this.startingDuration);
        sb.draw(img, x, y, img.getWidth(), img.getHeight());
    }

    @Override
    public void dispose() {
        img.dispose(); // 释放资源
    }
}