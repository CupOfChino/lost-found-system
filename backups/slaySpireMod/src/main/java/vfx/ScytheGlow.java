package vfx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.ImageMaster;

import java.util.Arrays;

/** 各姿势的取样点使用原画像素坐标。手掌、头发和大衣遮住的杆身在遮挡两侧分别绘制。 */
final class ScytheGlow {
    private static final class Section {
        final float start, end, width;
        final float[] pixels, projected;
        final int segments;

        Section(float start, float end, float width, float... pixels) {
            this.start = start;
            this.end = end;
            this.width = width;
            this.pixels = pixels;
            this.projected = new float[pixels.length];
            this.segments = 6 * (pixels.length / 2 - 1);
        }
    }

    // 每组第一段是主刃，音符从这里升起。各段共用一股从尾饰向刀尖行进的光。
    private final Section[] idle = {
        new Section(.60f,1f,1.32f, 354,465, 334,487, 301,505, 261,514, 220,509, 179,493, 148,464),
        new Section(0f,.12f,.78f, 180,119, 189,137, 199,154, 206,172),
        new Section(.39f,.60f,.84f, 305,353, 318,378, 332,391, 343,408, 348,426, 344,444, 354,465),
        new Section(.60f,.77f,1.02f, 354,465, 379,449, 391,432, 396,412, 389,385)
    };
    private final Section[] hit = {
        new Section(.60f,1f,1.32f, 124,96, 143,58, 174,40, 214,24, 256,21, 307,29, 355,54),
        new Section(0f,.26f,.78f, 392,429, 370,402, 345,372, 317,334, 291,302, 270,278),
        new Section(.30f,.60f,.84f, 252,254, 227,222, 203,192, 191,176, 169,161, 155,142, 151,117, 124,96),
        new Section(.60f,.77f,1.02f, 124,96, 118,118, 105,139, 100,158, 105,177, 117,190)
    };
    private final Section[] attack = {
        new Section(.60f,1f,1.32f, 633,382, 658,388, 681,403, 711,416, 716,394, 709,362, 691,334),
        new Section(0f,.21f,.78f, 365,262, 384,273, 408,283, 434,294, 458,301),
        new Section(.36f,.45f,.70f, 530,340, 544,346, 558,352),
        new Section(.50f,.60f,.82f, 586,364, 602,371, 618,378, 633,382),
        new Section(.76f,.98f,.85f, 711,416, 734,425, 751,424, 741,399, 731,370)
    };
    private static final float[] BAND = {-3.9f,-1.7f,-.58f,-.18f,.18f,.58f,1.7f,3.9f};
    private final float[] firstSlice = new float[BAND.length * 3], secondSlice = new float[BAND.length * 3];
    private final float[] quad = new float[20];
    // 按三张原画的凸侧外锋取点。三条路径都由刃根通向刃尖。
    private static final float[][] OUTER_EDGE = {
        {348,487, 336,502, 317,511, 288,517, 260,524, 239,522, 214,517, 188,510, 170,495, 150,467},
        {751,434, 750,421, 748,405, 744,389, 738,373, 730,358, 721,345, 710,335, 700,327, 689,319},
        {135,64, 152,45, 181,31, 214,18, 244,10, 274,13, 303,17, 328,28, 343,39, 355,52}
    };
    private float[] edgePixels = OUTER_EDGE[0];
    private final float[] edgeProjected = new float[OUTER_EDGE[0].length];
    private Section[] pose = idle;
    private final int[] emission = new int[3];
    private final float[] startX = new float[3], startY = new float[3];

    ScytheGlow() { clear(); }

    void clear() { Arrays.fill(emission, -1); }

    void selectPose(boolean attacking, boolean staggered) {
        pose = attacking ? attack : staggered ? hit : idle;
        edgePixels = OUTER_EDGE[attacking ? 1 : staggered ? 2 : 0];
    }

    /** 使用 SpriteBatch 同一条带的顶点和 UV，把刃线映射到当前呼吸、受击和翻转后的屏幕位置。 */
    void projectStrip(Texture texture, float[] quad, boolean blue, boolean red) {
        if (blue) {
            for (Section section : pose) projectPoints(texture, quad, section.pixels, section.projected);
        }
        if (red) projectPoints(texture, quad, edgePixels, edgeProjected);
    }

    private void projectPoints(Texture texture, float[] quad, float[] pixels, float[] projected) {
        float v0 = quad[4], v1 = quad[9];
        for (int i = 0; i < pixels.length; i += 2) {
            float v = pixels[i+1] / texture.getHeight();
            float t = (v - v0) / (v1 - v0);
            if (t < 0f || t > 1f) continue;
            float left = MathUtils.lerp(quad[0], quad[5], t);
            float right = MathUtils.lerp(quad[15], quad[10], t);
            float u = pixels[i] / texture.getWidth();
            projected[i] = MathUtils.lerp(left, right, quad[3] == 0f ? u : 1f-u);
            projected[i+1] = MathUtils.lerp(quad[1], quad[6], t);
        }
    }

    // Catmull-Rom 穿过每个取样点，避免光带在两个刃口拐点间切成直线。
    private static float point(float[] path, float progress, int axis) {
        int last = path.length / 2 - 1;
        float position = progress * last;
        int i = Math.min((int)position, last - 1);
        float t = position - i;
        float a = path[2 * Math.max(0, i-1) + axis], b = path[2*i + axis];
        float c = path[2*(i+1) + axis], d = path[2 * Math.min(last, i+2) + axis];
        return b + .5f*t*((c-a) + t*((2*a-5*b+4*c-d) + t*(3*b-3*c+d-a)));
    }

    private void fillSlice(float[] slice, Section section, float u, float head, float scale, float opacity) {
        float[] path = section.projected;
        float x = point(path, u, 0), y = point(path, u, 1);
        float lo = Math.max(0f,u-.005f), hi = Math.min(1f,u+.005f);
        float dx = point(path, hi,0)-point(path, lo,0), dy = point(path, hi,1)-point(path, lo,1);
        float length = Math.max(.001f,(float)Math.sqrt(dx*dx+dy*dy));
        float position = MathUtils.lerp(section.start, section.end, u);
        float behind = (head-position+1f)%1f;
        float tail = Math.max(0f,1f-behind/.46f);
        float crest = Math.max(tail*tail,Math.max(0f,1f-(1f-behind)/.075f));
        float taper = (float)Math.sqrt(Math.max(0f, MathUtils.sin(MathUtils.PI*u)));
        float width = scale * taper * section.width * (2.65f + 4.5f*crest);
        float clear = Color.toFloatBits(.025f,.29f,1f,0f);
        float halo = Color.toFloatBits(.035f,.34f,1f,opacity*(.18f+.24f*crest));
        float blue = Color.toFloatBits(.04f,.55f,1f,opacity*(.55f+.40f*crest));
        float core = Color.toFloatBits(.35f+.63f*crest,.86f+.13f*crest,1f,opacity*(.66f+.34f*crest));
        for (int i=0; i<BAND.length; i++) {
            float offset = BAND[i]*width/length;
            slice[3*i] = x-dy*offset;
            slice[3*i+1] = y+dx*offset;
            int depth = Math.min(i,BAND.length-1-i);
            slice[3*i+2] = depth==0 ? clear : depth==1 ? halo : depth==2 ? blue : core;
        }
    }

    private void vertex(int index, float[] slice, int column) {
        int k=column*3;
        quad[index]=slice[k]; quad[index+1]=slice[k+1]; quad[index+2]=slice[k+2];
        quad[index+3]=.5f; quad[index+4]=.5f;
    }

    void renderHotEdge(SpriteBatch sb, float opacity) {
        float t = CombatCueRenderer.time();
        float[] prev = firstSlice, next = secondSlice;
        int steps = 36;
        for (int i = 0; i <= steps; i++) {
            float u = (float)i / steps;
            float lo = Math.max(0f, u - .007f), hi = Math.min(1f, u + .007f);
            float dx = point(edgeProjected, hi, 0) - point(edgeProjected, lo, 0);
            float dy = point(edgeProjected, hi, 1) - point(edgeProjected, lo, 1);
            float length = Math.max(.001f, (float)Math.sqrt(dx*dx + dy*dy));
            float x = point(edgeProjected, u, 0), y = point(edgeProjected, u, 1);
            float pulse = .5f + .5f * MathUtils.cos(MathUtils.PI2 * (u - t * .81f));
            pulse *= pulse;
            pulse *= pulse;
            float taper = (float)Math.sqrt(Math.max(0f, MathUtils.sin(MathUtils.PI * u)));
            float width = Settings.scale * taper * (2.5f + 1.9f * pulse);
            float clear = Color.toFloatBits(.48f, .004f, .025f, 0f);
            float halo = Color.toFloatBits(.88f, .012f, .058f, opacity * (.32f + .22f * pulse));
            float red = Color.toFloatBits(1f, .025f, .074f, opacity * .98f);
            float core = Color.toFloatBits(1f, .095f + .54f * pulse, .13f + .38f * pulse, opacity);
            for (int j = 0; j < BAND.length; j++) {
                float offset = BAND[j] * width / length;
                next[j*3] = x - dy * offset;
                next[j*3+1] = y + dx * offset;
                int depth = Math.min(j, BAND.length-1-j);
                next[j*3+2] = depth == 0 ? clear : depth == 1 ? halo : depth == 2 ? red : core;
            }
            if (i > 0) drawSlice(sb, prev, next);
            float[] swap = prev; prev = next; next = swap;
        }
    }

    private void drawSlice(SpriteBatch sb, float[] prev, float[] next) {
        for (int j = 1; j < BAND.length; j++) {
            vertex(0,prev,j-1); vertex(5,prev,j);
            vertex(10,next,j); vertex(15,next,j-1);
            sb.draw(ImageMaster.WHITE_SQUARE_IMG,quad,0,20);
        }
    }

    void render(SpriteBatch sb, float facing, float alpha) {
        float scale = Settings.scale;
        float time = CombatCueRenderer.time() * CombatCueSettings.STAFF_SPEED;
        float opacity = Math.min(1f, alpha * CombatCueSettings.STAFF);
        CombatCueRenderer.transform(0f, 0f, 1f, 0f);
        float head = time * .94f % 1f;
        for (Section section : pose) {
            float[] prev = firstSlice, next = secondSlice;
            fillSlice(prev, section, 0f, head, scale, opacity);
            for (int i = 1; i <= section.segments; i++) {
                fillSlice(next, section, (float)i/section.segments, head, scale, opacity);
                // 相邻段共用同一截面，蓝晕向外透明，波头在刃口转弯时也连续。
                drawSlice(sb, prev, next);
                float[] swap=prev; prev=next; next=swap;
            }
        }

        for (int i = 0; i < emission.length; i++) {
            float phase = time * .84f + (i + .25f) / emission.length;
            int turn = (int)phase;
            float age = phase - turn;
            if (emission[i] != turn) {
                emission[i] = turn;
                float from = .18f + .28f * i + .10f * MathUtils.sin(turn * 2.4f + i);
                startX[i] = point(pose[0].projected, from, 0); startY[i] = point(pose[0].projected, from, 1);
            }
            float x = startX[i] + facing*scale*age*(11f + 12f*MathUtils.sin(age*5f + i*2f));
            float y = startY[i] + scale*age*(60f + 11f*i);
            float fade = Math.min(1f, age*9f) * Math.min(1f, (1f-age)*4f);
            CombatCueRenderer.musicNote(sb, x, y, scale*(.49f+.11f*age), opacity*fade, i==1);
        }
    }
}
