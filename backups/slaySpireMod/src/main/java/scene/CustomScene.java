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
    }

    public static boolean active() {
        return background != null && room == AbstractDungeon.getCurrRoom();
    }

    @SpireInstrumentPatch
    public static ExprEditor instrument() {
        return new ExprEditor() {
            @Override
            public void edit(MethodCall call) throws CannotCompileException {
                if (AbstractScene.class.getName().equals(call.getClassName())
                        && "renderCombatRoomBg".equals(call.getMethodName())) {
                    call.replace("{ $proceed($$); scene.CustomScene.renderOverlay($1); }");
                }
            }
        };
    }

    public static void renderOverlay(SpriteBatch sb) {
        if (!active()) return;
        progress = Math.min(1f, progress + Gdx.graphics.getDeltaTime() / 1.5f);
        int revealed = Math.max(1, MathUtils.ceil(background.getWidth() * progress));
        float width = Settings.WIDTH * progress;
        sb.draw(background, Settings.WIDTH - width, 0, width, Settings.HEIGHT,
                background.getWidth() - revealed, 0, revealed, background.getHeight(), false, false);
    }
}
