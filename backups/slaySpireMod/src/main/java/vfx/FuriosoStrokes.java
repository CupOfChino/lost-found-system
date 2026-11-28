package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.megacrit.cardcrawl.helpers.ImageMaster;

/** 同一笔墨在刀身上和刀锋外各扫过一次。坐标取自原图，翻面时随人物一起翻转。 */
final class FuriosoStrokes {
    private static Texture ink, attachedEdge;
    private static ShaderProgram reveal;

    static void draw(SpriteBatch sb, int[] rect, int[] pivot, float[] stroke, float progress,
                     float left, float bottom, float scale, boolean flip, int pad) {
        if (pivot == null || stroke == null || progress <= 0f || progress >= 1f) return;
        if (ink == null) {
            ink = ImageMaster.loadImage("img/effects_Roland/Furioso/outer.png");
            attachedEdge = ImageMaster.loadImage("img/effects_Roland/Furioso/outer-edge.png");
            attachedEdge.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            ink.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            reveal = new ShaderProgram(Gdx.files.internal("effects/furioso-reveal.vert"),
                    Gdx.files.internal("effects/furioso-reveal.frag"));
            if (!reveal.isCompiled()) {
                Gdx.app.log("Roland", "Furioso will draw the original strokes: " + reveal.getLog());
            }
        }
        // 拓边图逐笔围绕原有墨迹加厚，留白用来容纳笔边，刀锋轨迹不变。
        Texture texture = pad > 0 ? attachedEdge : ink;
        ShaderProgram previous = sb.getShader();
        boolean useReveal = reveal.isCompiled();
        try {
            if (useReveal) {
                sb.setShader(reveal);
                reveal.setUniformf("u_size", texture.getWidth(), texture.getHeight());
                reveal.setUniformf("u_pivot", rect[0] + pivot[0] + pad, rect[1] + pivot[1] + pad);
                reveal.setUniformf("u_stroke", stroke[0], stroke[1], stroke[2], stroke[3]);
                reveal.setUniformf("u_progress", progress);
            }
            sb.draw(texture, left - pad * scale, bottom - pad * scale,
                    rect[2] * scale, rect[3] * scale,
                    rect[0], rect[1], rect[2], rect[3], flip, false);
        } finally {
            if (useReveal) sb.setShader(previous);
        }
    }

    private FuriosoStrokes() {}
}
