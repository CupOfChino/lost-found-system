package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

import java.util.HashMap;
import java.util.Map;

/** 单张命中或防御图在触发位置淡出。相同素材在整个游戏中共用一张贴图。 */
abstract class FadingSpriteEffect extends AbstractGameEffect {
    private static final Map<String, Texture> textures = new HashMap<>();
    private final Texture image;
    private final float x, y;
    private boolean mirror;

    FadingSpriteEffect(AbstractCreature target, String path) {
        this(target, textures.computeIfAbsent(path, Texture::new));
    }

    FadingSpriteEffect(AbstractCreature target, String path, boolean mirror) {
        this(target, path);
        this.mirror = mirror;
    }

    static boolean playerFacingLeft() {
        return com.megacrit.cardcrawl.dungeons.AbstractDungeon.player != null
                && com.megacrit.cardcrawl.dungeons.AbstractDungeon.player.flipHorizontal;
    }

    FadingSpriteEffect(AbstractCreature target, Texture image) {
        this.image = image;
        x = target.hb.cX - image.getWidth() / 2f;
        y = target.hb.cY - image.getHeight() / 2f;
        duration = startingDuration = BattleAnimationTiming.duration(.50f);
    }

    @Override public void update() {
        duration -= Gdx.graphics.getDeltaTime();
        isDone = duration <= 0f;
    }

    @Override public void render(SpriteBatch sb) {
        float previous = sb.getPackedColor();
        sb.setColor(1f, 1f, 1f, Math.max(0f, duration / startingDuration));
        sb.draw(image, mirror ? x + image.getWidth() : x, y,
                mirror ? -image.getWidth() : image.getWidth(), image.getHeight());
        sb.setColor(previous);
    }

    @Override public void dispose() { }
}
