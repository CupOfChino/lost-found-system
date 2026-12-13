package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

/** 书页在实际命中时点亮刀锋或落地冲击。Furioso 用同一图集按自己的分镜采样。 */
public final class WorkshopImpactEffect extends AbstractGameEffect {
    public enum Clip {
        RISING(32), FALLING(32), WHEELS(20);

        private Texture sheet;
        private static final int CELL = 320, COLUMNS = 6, FPS = 40;
        private static final float PAD = 48f, SPAN = CELL + 2 * PAD;
        private final int frames;

        Clip(int frames) {
            this.frames = frames;
        }

        public void draw(SpriteBatch sb, AbstractMonster target, boolean left, float seconds) {
            draw(sb,target,left,seconds,1f);
        }

        void draw(SpriteBatch sb, AbstractMonster target, boolean left, float seconds,float alpha) {
            if (seconds < 0f || seconds >= frames / (float) FPS) return;
            if (sheet == null) {
                sheet = ImageMaster.loadImage("img/effects_Roland/WeaponStrikes/" + name() + ".png");
                sheet.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            }
            boolean ground = this == WHEELS;
            float size = 1.25f * MathUtils.clamp(target.hb.height * 1.70f, 355f * Settings.scale, 505f * Settings.scale);
            // 新增的透明边容纳比主弧更长的白刃。主弧与墨迹维持原来的世界尺寸。
            size *= SPAN / CELL;
            float pivotX = (PAD + (ground ? 173f : 251f)) / SPAN;
            float pivotY = 1f - (PAD + (ground ? 254f : 157f)) / SPAN;
            float x = target.hb.cX - (left ? 1f - pivotX : pivotX) * size;
            float y = (ground ? target.hb.y : target.hb.cY) - pivotY * size;
            int frame = Math.min(frames - 1, (int)(seconds * FPS + .00001f));
            float color = sb.getPackedColor();
            sb.setColor(1f, 1f, 1f, alpha);
            try {
                sb.draw(sheet, x, y, size, size, frame % COLUMNS * CELL, frame / COLUMNS * CELL, CELL, CELL, left, false);
            } finally {
                sb.setColor(color);
            }
        }
    }

    private final AbstractMonster target;
    private final Clip clip;
    private final boolean left;
    private final float playbackRate = BattleAnimationTiming.playbackRate();
    private double age;
    private boolean landed;

    public WorkshopImpactEffect(AbstractMonster target, Clip clip, boolean left) {
        this.target = target;
        this.clip = clip;
        this.left = left;
    }

    public void contact() {
        if (landed) return;
        landed = true;
        AbstractDungeon.effectList.add(this);
    }

    static void playContact(AbstractMonster target, Clip clip, boolean left, float elapsed) {
        WorkshopImpactEffect effect = new WorkshopImpactEffect(target, clip, left);
        effect.age = elapsed;
        effect.contact();
    }

    @Override public void update() {
        age += Gdx.graphics.getDeltaTime() * playbackRate;
        isDone = age >= clip.frames / (double) Clip.FPS;
    }

    @Override public void render(SpriteBatch sb) {
        if (landed && !isDone) clip.draw(sb, target, left, (float) age);
    }

    @Override public void dispose() { }
}
