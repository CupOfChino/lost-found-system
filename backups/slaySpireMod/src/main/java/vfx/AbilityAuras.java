package vfx;

import characters.Algaria;
import characters.Roland;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import patches.CombatCuePatches;
import powers.BandInChiefOther;
import powers.BandInChiefSelf;
import powers.Revenge;
import powers.Burning_Heart;
import powers.DissonantHarmony;
import com.megacrit.cardcrawl.powers.AbstractPower;

import static vfx.CombatCueRenderer.*;

public final class AbilityAuras {
    private AbilityAuras() {}

    static boolean visible(AbstractPlayer p) {
        return p != null && p == AbstractDungeon.player && !p.isDead && !p.isDying
                && CombatCuePatches.inCombat() && !AbstractDungeon.getCurrRoom().isBattleOver;
    }

    public static boolean conducting(AbstractPlayer p) {
        return p instanceof Algaria && visible(p)
                && (p.hasPower(BandInChiefSelf.POWER_ID) || p.hasPower(BandInChiefOther.POWER_ID));
    }

    private static float staffY(float angle, float t) {
        return 157f - 55f * MathUtils.sin(angle) + 30f * MathUtils.cos(angle)
                + 6f * MathUtils.sin(2f * angle - t * 1.3f);
    }

    // 正面半圈压在腰前，后半圈被人物遮住；两侧的谱线端点和节拍连续。
    public static void score(SpriteBatch sb, AbstractPlayer p, float bodyY, float t, boolean front) {
        transform(p.drawX + p.animX, bodyY, Settings.scale, 0f);
        float start = front ? 0f : MathUtils.PI;
        float alpha = front ? .95f : .62f;
        float glow = blue(alpha * .20f), bright = ice(alpha * .86f);
        float ax = 153f * MathUtils.cos(start), ay = staffY(start, t);
        for (int segment = 1; segment <= 32; segment++) {
            float angle = start + segment * MathUtils.PI / 32f;
            float bx = 153f * MathUtils.cos(angle), by = staffY(angle, t);
            band(sb, ax, ay, 15f, bx, by, 15f, -1f, 1f, blue(alpha * .045f), blue(alpha * .14f));
            for (int line = -2; line <= 2; line++) {
                float offset = line * 6f;
                band(sb, ax, ay + offset, 2.3f, bx, by + offset, 2.3f, -1f, 1f, glow, glow);
                band(sb, ax, ay + offset, .85f, bx, by + offset, .85f, -1f, 1f, bright, bright);
            }
            ax = bx;
            ay = by;
        }
        for (int beat = 0; beat < 12; beat++) {
            float angle = (t * .95f + beat * MathUtils.PI2 / 12f) % MathUtils.PI2;
            if ((angle < MathUtils.PI) != front) continue;
            float px = 153f * MathUtils.cos(angle), py = staffY(angle, t);
            if (beat % 4 == 0) {
                stroke(sb, px, py - 12f, px, py + 13f, 1.2f, 1.2f, bright, bright);
            } else {
                musicNote(sb, px, py + ((beat * 5) % 7 - 3) * 3f,
                        (front ? .76f : .59f) + .06f * MathUtils.sin(angle), alpha, beat % 3 == 2);
            }
        }
    }

    public static void burningWings(SpriteBatch sb, AbstractPlayer player, float t, float x, float y) {
        if (!visible(player)) return;
        AbstractPower heart = player.getPower(Burning_Heart.POWER_ID);
        if (heart instanceof Burning_Heart) FlameAuras.wings(sb, player, (Burning_Heart)heart, t, x, y);
    }

    private static float dissonantY(float u, float t, int strip) {
        float phase = strip * 2.16f;
        return 151f + 35f * strip + 33f * MathUtils.sin(t * 2.8f + phase)
                + (u - .5f) * 139f * MathUtils.sin(t * 1.87f - phase)
                + 27f * MathUtils.sin(u * 6.2f - t * (2.4f + strip * .63f) + phase);
    }

    // 三片短谱分别折转、交叉，音符沿着各自忽快忽慢的谱线运动。
    public static void dissonance(SpriteBatch sb, AbstractPlayer p, float t, float x, float y) {
        if (!visible(p) || !p.hasPower(DissonantHarmony.POWER_ID)) return;
        transform(x, y, Settings.scale, 0f);
        float side = p.flipHorizontal ? -1f : 1f;
        for (int k = 0; k < 3; k++) {
            float start = 77f + k * 16f + 14f * MathUtils.sin(t * 2.1f + k * 2.2f);
            float span = 164f + 25f * MathUtils.cos(t * 2.5f - k);
            float ax = side * start, ay = dissonantY(0f, t, k);
            float halo = blue(.33f), line = k == 1 ? ice(.92f) : blue(.94f);
            for (int j = 1; j <= 20; j++) {
                float u = j / 20f, bx = side * (start + span * u), by = dissonantY(u, t, k);
                for (int staff = -1; staff <= 1; staff++) {
                    float offset = staff * 5f;
                    band(sb, ax, ay + offset, 2.6f, bx, by + offset, 2.6f, -1f, 1f, halo, halo);
                    band(sb, ax, ay + offset, .95f, bx, by + offset, .95f, -1f, 1f, line, line);
                }
                ax = bx;
                ay = by;
            }
            for (int n = 0; n < 3; n++) {
                float u = .5f + .43f * MathUtils.sin(t * (1.53f + k * .37f) + n * 2.7f + k);
                musicNote(sb, side * (start + span * u), dissonantY(u, t, k) + (n == 0 ? 5f : -5f),
                        .58f + .08f * k, .96f, n == 0);
            }
        }
    }

    private static boolean avenging(AbstractPlayer p) {
        return p instanceof Roland && visible(p) && p.hasPower(Revenge.POWER_ID);
    }

    public static void revengeSmoke(SpriteBatch sb, AbstractPlayer p) {
        if (!avenging(p)) return;
        float saved = sb.getPackedColor(), t = time();
        float behind = p.flipHorizontal ? 1f : -1f;
        transform(p.drawX + p.animX, p.drawY + p.animY, Settings.scale, 0f);
        float cx = behind * (81f + 8f * MathUtils.sin(t * .82f));
        float cy = 190f + 11f * MathUtils.sin(t * .73f);
        // 烟团贴着背部打旋。外围烟瓣分别向外脱落，浓淡随它们自己的寿命起伏。
        for (int i = 0; i < 9; i++) {
            float angle = i * MathUtils.PI2 / 9f + t * .38f;
            float x = cx + behind * 36f * MathUtils.cos(angle);
            float y = cy + 32f * MathUtils.sin(angle) + 7f * MathUtils.sin(t * 1.02f + i);
            cloud(sb, i, x, y, 155f + 22f * MathUtils.sin(angle), 114f + 16f * MathUtils.cos(angle),
                    18f * MathUtils.sin(t * .63f + i) + i * 37f, .65f);
        }
        for (int i = 0; i < 12; i++) {
            float age = (t * .25f + i / 12f) % 1f;
            float x = cx + behind * (104f * age + 23f * MathUtils.sin(i * 2.28f + age * 5f));
            float y = cy + age * (80f + 44f * MathUtils.sin(i * 1.37f))
                    + 24f * MathUtils.cos(age * 6f + i);
            cloud(sb, i, x, y, 124f + 45f * age, 82f + 49f * age,
                    i * 39f + age * 81f, .66f * MathUtils.sin(age * MathUtils.PI));
        }
        sb.setColor(saved);
    }

    // 在场景背景之后、敌人和意图之前绘制。两个高度的雾层反向漂移。
    public static void revengeFog(SpriteBatch sb) {
        if (!avenging(AbstractDungeon.player)) return;
        float saved = sb.getPackedColor(), t = time(), w = Settings.WIDTH, h = Settings.HEIGHT;
        transform(0f, 0f, 1f, 0f);
        for (int layer = 0; layer < 2; layer++) {
            for (int i = 0; i < 9; i++) {
                float phase = i * 2.39f + layer * 1.37f;
                float x = w * ((i - .3f + .46f * layer) / 8f
                        + .061f * MathUtils.sin(t * (layer == 0 ? .21f : -.14f) + phase));
                float y = h * ((layer == 0 ? .22f : .53f)
                        + .12f * MathUtils.sin(phase + t * .13f));
                cloud(sb, i + layer, x, y, w * (.39f + .07f * MathUtils.cos(phase)),
                        h * (layer == 0 ? .45f : .72f), 12f * MathUtils.sin(t * .18f + phase),
                        layer == 0 ? .49f : .27f);
            }
        }
        sb.setColor(saved);
    }
}
