package vfx;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import powers.RemnantsPast;

public final class MemoryMist {
    private static final float DURATION = .88f;
    // 连打时保留最近几次独立的拨雾，限制遮盖密度。随本场的能力实例释放。
    private final float[] begins = new float[4];
    private int next, count;

    public void part() {
        begins[next] = CombatCueRenderer.time();
        next = (next + 1) % begins.length;
        count = Math.min(count + 1, begins.length);
    }

    public static void renderActive(SpriteBatch sb) {
        if (!AbilityAuras.visible(AbstractDungeon.player)) return;
        AbstractPower memory = AbstractDungeon.player.getPower(RemnantsPast.POWER_ID);
        if (memory instanceof RemnantsPast) ((RemnantsPast)memory).mist.render(sb, CombatCueRenderer.time());
    }

    void render(SpriteBatch sb, float now) {
        if (count == 0) return;
        float saved = sb.getPackedColor();
        float w = Settings.WIDTH, h = Settings.HEIGHT;
        CombatCueRenderer.transform(0f, 0f, 1f, 0f);
        for (int n = 0; n < count; n++) {
            int index = (next - 1 - n + begins.length) % begins.length;
            float age = (now - begins[index]) / DURATION;
            if (age < 0f || age >= 1f) {
                count = n;
                break;
            }
            float split = MathUtils.clamp((age - .21f) / .79f, 0f, 1f);
            float slide = 1f - (1f - split) * (1f - split);
            float opacity = Math.min(1f, age / .16f) * (1f - split * split) / (1f + n * .85f);
            for (int side = -1; side <= 1; side += 2) {
                for (int i = 0; i < 6; i++) {
                    float seed = index * 1.63f + i * 2.27f;
                    float x = w * (.50f + side * (.021f + i * .053f + slide * (.30f + .019f * i)));
                    float y = h * (.44f + .15f * MathUtils.sin(seed) + side * slide * .045f);
                    CombatCueRenderer.cloud(sb, i + index, x, y, w * (.37f - slide * .11f),
                            h * (.38f + .05f * MathUtils.cos(seed) - slide * .07f),
                            side * (12f * MathUtils.sin(seed) + slide * 36f), .70f * opacity);
                }
            }
        }
        sb.setColor(saved);
    }
}
