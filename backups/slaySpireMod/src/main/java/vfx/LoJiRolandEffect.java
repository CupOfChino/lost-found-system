package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

public class LoJiRolandEffect extends AbstractGameEffect {
    private static final Texture[] frames = new Texture[2];
    private int currentFrame = 0;
    private float durationPerFrame;
    private float timer = 0.0F;

    private float x, y;

    public LoJiRolandEffect(float x, float y, float duration) {
        this.durationPerFrame = duration / 2;
        if (frames[0] == null) frames[0] = ImageMaster.loadImage("img/effects_Roland/LuoJi_1.png");
        if (frames[1] == null) frames[1] = ImageMaster.loadImage("img/effects_Roland/LuoJi_2.png");
        this.renderBehind = false;
        this.startingDuration = duration;
        this.duration = duration;
        this.x = x - (float)frames[0].getWidth() / 2.0F;
        this.y = y - (float)frames[0].getHeight() / 2.0F;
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
        duration -= Gdx.graphics.getDeltaTime();
    }

    @Override
    public void render(SpriteBatch sb) {
        if (currentFrame < frames.length) {
            sb.draw(frames[currentFrame], x, y);
        }
    }

    @Override
    public void dispose() { }
}