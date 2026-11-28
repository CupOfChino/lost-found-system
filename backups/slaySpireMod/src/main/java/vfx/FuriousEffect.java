package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;

public class FuriousEffect extends AbstractGameEffect {
    private static final Texture[] frames = new Texture[39];
    // 旧版大图预载后共用。被切房直接移除的演出不会被此集合持有。
    private static final Set<FuriousEffect> playing = Collections.newSetFromMap(new WeakHashMap<>());
    private final float durationPerFrame;
    private final float x, y;
    private int currentFrame;
    private float timer;

    public FuriousEffect(float x, float y, float totalDuration) {
        for (int i = 0; i < frames.length; i++) {
            if (frames[i] == null) {
                frames[i] = ImageMaster.loadImage(String.format(Locale.ROOT,
                        "img/effects_Roland/Furious/Furious%02d.png", i));
            }
        }
        playing.add(this);
        durationPerFrame = totalDuration / frames.length;
        this.x = x - frames[0].getWidth() * Settings.scale / 2f;
        this.y = y - frames[0].getHeight() * Settings.scale / 2f;
    }

    @Override public void update() {
        timer += Gdx.graphics.getDeltaTime();
        if (timer >= durationPerFrame) {
            timer -= durationPerFrame;
            if (++currentFrame >= frames.length) dispose();
        }
    }

    @Override public void render(SpriteBatch sb) {
        if (isDone) return;
        Texture frame = frames[currentFrame];
        sb.draw(frame, x, y, frame.getWidth() * Settings.scale, frame.getHeight() * Settings.scale);
    }

    @Override public void dispose() {
        isDone = true;
        if (!playing.remove(this) || !playing.isEmpty()) return;
        for (int i = 0; i < frames.length; i++) {
            frames[i].dispose();
            frames[i] = null;
        }
    }
}
