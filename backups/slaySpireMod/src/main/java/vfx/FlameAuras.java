package vfx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import powers.Burning_Heart;

final class FlameAuras {
    private FlameAuras() {}

    // 锚在火舌的底端。三张原版火焰用不同摆幅，外焰和金色焰芯共用一个根。
    static void tongue(SpriteBatch sb, int seed, float x, float y, float w, float h,
                       float angle, float opacity) {
        TextureRegion flame = seed % 3 == 0 ? ImageMaster.FLAME_1
                : seed % 3 == 1 ? ImageMaster.FLAME_2 : ImageMaster.FLAME_3;
        sb.setColor(1f, .16f, .028f, .82f * opacity);
        sb.draw(flame, x - w * .52f, y, w * .52f, 0f, w, h, 1f, 1f, angle);
        float coreW = w * .67f;
        sb.setColor(1f, .65f, .065f, .96f * opacity);
        sb.draw(flame, x - coreW * .52f, y, coreW * .52f, 0f, coreW, h * .73f, 1f, 1f, angle);
    }

    // 以原画左侧火翼为 UV 网格。末端收在原角色手臂上方，保留翼尖外散的火屑。
    private static final float[] CUT_X = {0,45,90,135,180,225,270,315,360,405,450,480,505,535,565,585};
    private static final float[] CUT_BOTTOM = {560,560,550,550,545,535,530,525,517,486,405,308,306,304,303,298};
    private static final int ROWS = 12;
    private static final float[] COLUMN_A = new float[(ROWS + 1) * 5], COLUMN_B = new float[COLUMN_A.length];
    private static final float[] WING_MESH = new float[(CUT_X.length - 1) * ROWS * 20];
    private static Texture wingArt;

    static void wings(SpriteBatch sb, AbstractPlayer p, Burning_Heart power, float t, float x, float y) {
        float spread = MathUtils.clamp((t - power.wingsOpenedAt()) / .48f, 0f, 1f);
        if (spread <= 0f) return;
        if (wingArt == null) wingArt = ImageMaster.loadImage("img/effects_Roland/Algaria/Burning_Blow_Algaria_Effect.png");
        float open = 1f - (1f - spread) * (1f - spread);
        float s = Settings.scale, facing = p.flipHorizontal ? -1f : 1f;
        float rootX = x - facing * 10f * s, rootY = y + 184f * s;
        float[] prev = COLUMN_A, next = COLUMN_B;
        int cursor = 0;
        for (int col = 0; col < CUT_X.length; col++) {
            float px = CUT_X[col], reach = (585f - px) / 585f;
            float lift = reach * (11f * MathUtils.sin(t * 2.5f - reach * 1.9f) - (1f - open) * 48f);
            for (int row = 0; row <= ROWS; row++) {
                float py = CUT_BOTTOM[col] * row / ROWS;
                float ripple = reach * MathUtils.sin(t * 5.6f - reach * 6f + py * .009f);
                float edge = MathUtils.clamp((CUT_BOTTOM[col] - py) / 23f, 0f, 1f);
                int i = row * 5;
                next[i] = rootX + facing * s * ((px - 585f) * .25f * (.18f + .82f * open) + 1.7f * ripple);
                next[i+1] = rootY + s * ((285f - py) * .25f * (.48f + .52f * open) + lift + 2.4f * ripple);
                next[i+2] = Color.toFloatBits(1f, 1f, 1f, open * edge
                        * MathUtils.clamp((585f - px) / 18f, 0f, 1f) * p.tint.color.a);
                next[i+3] = px / wingArt.getWidth();
                next[i+4] = py / wingArt.getHeight();
            }
            if (col > 0) {
                for (int row = 0; row < ROWS; row++) {
                    int i = row * 5;
                    System.arraycopy(prev, i, WING_MESH, cursor, 5);
                    System.arraycopy(prev, i+5, WING_MESH, cursor+5, 5);
                    System.arraycopy(next, i+5, WING_MESH, cursor+10, 5);
                    System.arraycopy(next, i, WING_MESH, cursor+15, 5);
                    cursor += 20;
                }
            }
            float[] swap = prev; prev = next; next = swap;
        }
        sb.draw(wingArt, WING_MESH, 0, cursor);
        CombatCueRenderer.transform(rootX, rootY, s, 0f);
        for (int i = 0; i < 6; i++) {
            float age = (t * .51f + i / 6f) % 1f;
            float reach = .34f + i * .11f;
            float px = -facing * open * (137f * reach + age * 15f);
            float py = 49f * reach + 37f * age + 4f * MathUtils.sin(t + i);
            spark(sb, px, py, 1.55f, p.tint.color.a * open * MathUtils.sin(age * MathUtils.PI));
        }
    }

    static void hand(SpriteBatch sb, float x, float y, float facing, float opacity) {
        float t = CombatCueRenderer.time(), s = Settings.scale;
        float saved = sb.getPackedColor();
        for (int i = 0; i < 7; i++) {
            float phase = t * 7f + i * 2.13f;
            float offset = (i - 3f) * 2.3f;
            float height = (28f + (3f - Math.abs(i - 3f)) * 6f + 7f * MathUtils.sin(phase)) * s;
            tongue(sb, i, x + facing * offset * s, y - (3f + Math.abs(offset) * .22f) * s,
                    (14f + 3f * MathUtils.cos(phase)) * s, height,
                    facing * (-offset * 2.5f + 9f * MathUtils.sin(phase * .73f)), opacity);
        }
        CombatCueRenderer.transform(x, y, s, 0f);
        for (int i = 0; i < 4; i++) {
            float age = (t * .93f + i * .25f) % 1f;
            spark(sb, facing * (i - 1.5f) * 4f + 5f * MathUtils.sin(age * 5f + i),
                    12f + 50f * age, 1.8f, opacity * MathUtils.sin(age * MathUtils.PI));
        }
        sb.setColor(saved);
    }

    private static void spark(SpriteBatch sb, float x, float y, float size, float opacity) {
        float gold = Color.toFloatBits(1f, .8f, .24f, opacity);
        CombatCueRenderer.stroke(sb, x, y, x + 1f, y + size * 2.4f, size, 0f, gold, gold);
    }
}
