package vfx;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** 游戏与本地预览编辑器使用同一份参数。 */
public final class CombatCueSettings {
    private static final Properties values = new Properties();
    static {
        try (InputStream source = CombatCueSettings.class.getResourceAsStream("/effects/combat-cues.properties")) {
            if (source != null) values.load(source);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read combat-cues.properties", e);
        }
    }
    static final float PAGE_SMOKE = read("pageSmokeIntensity",1,0,2);
    static final float PAGE_REACH = read("pageSmokeReach",1,0,2);
    static final float STAFF = read("staffIntensity",1,0,2);
    static final float STAFF_SPEED = read("staffSpeed",1,0,2);
    static final float FACE = read("cardFaceCoverage",1,0,2);
    static final float AURA = read("auraIntensity",1,0,2);
    static final float AURA_REACH = read("auraReach",1,0,2);
    static final float GLOVE = read("gloveReach",1,0,2);
    static final float DEATH_WIDTH = read("deathWidth",650,320,960);

    private CombatCueSettings() {}

    private static float read(String name, float fallback, float low, float high) {
        try {
            float n = Float.parseFloat(values.getProperty(name, Float.toString(fallback)));
            return Float.isFinite(n) ? Math.max(low, Math.min(high, n)) : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
