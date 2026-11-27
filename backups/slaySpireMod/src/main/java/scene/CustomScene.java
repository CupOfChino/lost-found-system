package scene;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.evacipated.cardcrawl.modthespire.lib.SpireInstrumentPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.scenes.AbstractScene;
import javassist.CannotCompileException;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;

/** 在当前房间的原背景上绘制书页演出，保留原版与自定义章节场景。 */
@SpirePatch(clz = AbstractDungeon.class, method = "render")
public class CustomScene {
    private static Texture background;
    private static AbstractRoom room;
    private static float progress;
    private static float driftTime;
    private static final float DRIFT_PERIOD = 14f;

    public static void show(String path) {
        Texture next = new Texture(path);
        clear();
        background = next;
        room = AbstractDungeon.getCurrRoom();
    }

    public static void clear() {
        if (background != null) background.dispose();
        background = null;
        room = null;
        progress = 0f;
        driftTime = 0f;
    }

    public static boolean active() {
        return AbstractDungeon.currMapNode != null && belongsTo(AbstractDungeon.getCurrRoom())
                && room.phase == AbstractRoom.RoomPhase.COMBAT;
    }

    public static boolean belongsTo(AbstractRoom candidate) {
        return background != null && room != null && room == candidate;
    }

    @SpireInstrumentPatch
    public static ExprEditor instrument() {
        return new ExprEditor() {
            @Override
            public void edit(MethodCall call) throws CannotCompileException {
                if (AbstractScene.class.getName().equals(call.getClassName())
                        && "renderCombatRoomBg".equals(call.getMethodName())) {
                    call.replace("{ $proceed($$); scene.CustomScene.renderOverlay($1); vfx.AbilityAuras.revengeFog($1); vfx.MemoryMist.renderActive($1); }");
                }
            }
        };
    }

    public static void renderOverlay(SpriteBatch sb) {
        if (!active()) return;
        float dt = Gdx.graphics.getDeltaTime();
        progress = Math.min(1f, progress + dt / 1.5f);
        driftTime = (driftTime + dt) % DRIFT_PERIOD;

        int textureWidth = background.getWidth(), textureHeight = background.getHeight();
        // 等比铺满后多留 3% 作为平移余量。只移动取样窗口，画面边缘始终有图。
        float fit = 1.03f * Math.max((float) Settings.WIDTH / textureWidth,
                (float) Settings.HEIGHT / textureHeight);
        int viewWidth = MathUtils.clamp(Math.round(Settings.WIDTH / fit), 1, textureWidth);
        int viewHeight = MathUtils.clamp(Math.round(Settings.HEIGHT / fit), 1, textureHeight);
        float wave = MathUtils.sin(MathUtils.PI2 * driftTime / DRIFT_PERIOD);
        int viewX = Math.round((textureWidth - viewWidth) * 0.5f)
                + Math.round(Math.min(textureWidth - viewWidth, viewWidth * 0.03f) * 0.5f * wave);
        viewX = MathUtils.clamp(viewX, 0, textureWidth - viewWidth);
        int revealed = MathUtils.clamp(Math.round(viewWidth * progress), 1, viewWidth);
        float width = Settings.WIDTH * progress;
        sb.draw(background, Settings.WIDTH - width, 0, width, Settings.HEIGHT,
                viewX + viewWidth - revealed, (textureHeight - viewHeight) / 2,
                revealed, viewHeight, false, false);
    }
}
