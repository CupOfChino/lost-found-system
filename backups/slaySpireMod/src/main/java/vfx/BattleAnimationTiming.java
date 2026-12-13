package vfx;

import com.megacrit.cardcrawl.core.Settings;

/** 把演出时间轴上的秒数换算为当前游戏模式的播放时间。 */
public final class BattleAnimationTiming {
    private static final float FAST_DURATION_RATIO = .60f;

    private BattleAnimationTiming() { }

    public static float duration(float normalSeconds) {
        return Settings.FAST_MODE ? normalSeconds * FAST_DURATION_RATIO : normalSeconds;
    }

    public static float playbackRate() {
        return 1f / duration(1f);
    }
}
