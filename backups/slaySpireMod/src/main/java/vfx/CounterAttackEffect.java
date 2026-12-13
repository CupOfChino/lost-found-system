package vfx;

import characters.Algaria;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.core.Settings;
import com.badlogic.gdx.utils.TimeUtils;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

public class CounterAttackEffect extends AbstractGameEffect {
    public interface Animated {
        void useCounterAttackAnimation();
    }

    private static final long ANIMATION_INTERVAL_NS = 1_000_000_000L;
    private static long lastAnimationAt;

    public static void resetForCombat() {
        lastAnimationAt = 0L;
    }

    public static void playAttackAnimation(AbstractCreature owner) {
        AbstractPlayer player = AbstractDungeon.player;
        if (player == null || owner != player || player.isDead || player.isDying) return;
        long now = TimeUtils.nanoTime();
        if (lastAnimationAt != 0L && now - lastAnimationAt < ANIMATION_INTERVAL_NS) return;
        lastAnimationAt = now;
        if (player instanceof Animated) ((Animated) player).useCounterAttackAnimation();
        else player.useFastAttackAnimation();
    }

    private static final float REVEAL_TIME = .085f;
    private static TextureRegion blackSlash, blueCross;
    private final TextureRegion slash;
    private final AbstractCreature target;
    private final boolean blue, mirror;
    private final float playbackRate = BattleAnimationTiming.playbackRate();

    public CounterAttackEffect(AbstractCreature target) {
        this(AbstractDungeon.player, target);
    }

    public CounterAttackEffect(AbstractCreature owner, AbstractCreature target) {
        this.target = target;
        blue = owner instanceof Algaria;
        mirror = blue && owner.flipHorizontal;
        if (blue) {
            if (blueCross == null)
                blueCross = new TextureRegion(new Texture("img/effects_Roland/Counter-Kalista-Blue.png"));
            slash = blueCross;
        } else {
            if (blackSlash == null)
                blackSlash = new TextureRegion(new Texture("img/effects_Roland/CounterAttack_Effect.png"));
            slash = blackSlash;
        }
        duration = startingDuration = .5f;
    }

    @Override public void update() {
        duration -= Gdx.graphics.getDeltaTime() * playbackRate;
        isDone = duration <= 0f;
    }

    @Override public void render(SpriteBatch sb) {
        float t = MathUtils.clamp((startingDuration - duration) / REVEAL_TIME, 0f, 1f);
        float reveal = 1f - (1f - t) * (1f - t);
        float opacity = reveal * MathUtils.clamp(duration / .14f, 0f, 1f);
        float w = blue ? 415f * Settings.scale : slash.getRegionWidth();
        float h = w * slash.getRegionHeight() / slash.getRegionWidth();
        float scale = .68f + .32f * reveal;
        float cx = target.hb.cX, cy = target.hb.cY;
        // 原卡莉斯塔十字的交点在素材左上起 (393, 298)。
        float pivotX = w * (blue ? 393f / 800f : .5f);
        float pivotY = h * (blue ? 361f / 659f : .5f);
        float old = sb.getPackedColor();
        try {
            if (blue) {
                float entry = 12f * Settings.scale * (1f - reveal);
                cx += mirror ? entry : -entry;
            }
            sb.setColor(1f, 1f, 1f, opacity);
            sb.draw(slash, cx - pivotX, cy - pivotY, pivotX, pivotY,
                    w, h, mirror ? -scale : scale, scale, 0f);
        } finally {
            sb.setColor(old);
        }
    }

    @Override public void dispose() { }
}
