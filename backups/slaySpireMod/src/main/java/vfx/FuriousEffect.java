package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

public class FuriousEffect extends AbstractGameEffect {
    private Texture[] frames;
    private int currentFrame = 0;
    private float durationPerFrame;
    private float timer = 0.0F;
    private float x, y;

    public FuriousEffect(float x, float y, float totalDuration) {
        this.frames = new Texture[39];
        for (int i = 0; i < frames.length; i++) {
            String frameName = "img/effects_Roland/Furious/Furious" + String.format("%02d", i) + ".png";
            frames[i] = ImageMaster.loadImage(frameName);
        }

        // 设置每帧显示的时间，假设总持续时间为1秒
        this.durationPerFrame = totalDuration / frames.length;
        this.x = x - (frames[0].getWidth() * Settings.scale) / 2.0F;
        this.y = y - (frames[0].getHeight() * Settings.scale) / 2.0F;
    }

    @Override
    public void update() {
        timer += Gdx.graphics.getDeltaTime();
        if (timer >= durationPerFrame) {
            timer -= durationPerFrame;
            currentFrame++;
            if (currentFrame >= frames.length) {
                isDone = true;
            }
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        if (currentFrame < frames.length) {
            sb.draw(frames[currentFrame], x, y, frames[currentFrame].getWidth() * Settings.scale, frames[currentFrame].getHeight() * Settings.scale);
        }
    }

    @Override
    public void dispose() {
        for (Texture texture : frames) {
            if (texture != null) {
                texture.dispose();
            }
        }
    }
}