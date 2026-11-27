package vfx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.ImageMaster;

import java.util.Arrays;

/** 坐标从各张 PNG 左上角量起，沿着原画镰刃从根部排至尖端。 */
final class ScytheGlow {
    private static final float[] IDLE   = {354,465, 334,487, 301,505, 261,514, 220,509, 179,493, 148,464};
    private static final float[] HIT    = {124,96, 143,58, 174,40, 214,24, 256,21, 307,29, 355,54};
    private static final float[] ATTACK = {633,382, 658,388, 681,403, 711,416, 716,394, 709,362, 691,334};
    private static final int SEGMENTS = 36;
    private static final float[] BAND = {-3.9f,-1.7f,-.58f,-.18f,.18f,.58f,1.7f,3.9f};
    private final float[] firstSlice = new float[BAND.length * 3], secondSlice = new float[BAND.length * 3];
    private final float[] quad = new float[20];
    private final float[] path = new float[IDLE.length];
    private float[] pixels = IDLE;
    private final int[] emission = new int[3];
    private final float[] startX = new float[3], startY = new float[3];

    ScytheGlow() { clear(); }

    void clear() { Arrays.fill(emission, -1); }

    void selectBlade(boolean attacking, boolean staggered) {
        pixels = attacking ? ATTACK : staggered ? HIT : IDLE;
    }

    /** 使用 SpriteBatch 同一条带的顶点和 UV，把刃线映射到当前呼吸、受击和翻转后的屏幕位置。 */
    void projectStrip(Texture texture, float[] quad) {
        float v0 = quad[4], v1 = quad[9];
        for (int i = 0; i < pixels.length; i += 2) {
            float v = pixels[i+1] / texture.getHeight();
            float t = (v - v0) / (v1 - v0);
            if (t < 0f || t > 1f) continue;
            float left = MathUtils.lerp(quad[0], quad[5], t);
            float right = MathUtils.lerp(quad[15], quad[10], t);
            float u = pixels[i] / texture.getWidth();
            path[i] = MathUtils.lerp(left, right, quad[3] == 0f ? u : 1f-u);
            path[i+1] = MathUtils.lerp(quad[1], quad[6], t);
        }
    }

    // Catmull-Rom 穿过每个取样点，避免光带在两个刃口拐点间切成直线。
    private float point(float progress, int axis) {
        int last = path.length / 2 - 1;
        float position = progress * last;
        int i = Math.min((int)position, last - 1);
        float t = position - i;
        float a = path[2 * Math.max(0, i-1) + axis], b = path[2*i + axis];
        float c = path[2*(i+1) + axis], d = path[2 * Math.min(last, i+2) + axis];
        return b + .5f*t*((c-a) + t*((2*a-5*b+4*c-d) + t*(3*b-3*c+d-a)));
    }

    private void fillSlice(float[] slice, float u, float head, float scale, float opacity) {
        float x = point(u, 0), y = point(u, 1);
        float lo = Math.max(0f,u-.005f), hi = Math.min(1f,u+.005f);
        float dx = point(hi,0)-point(lo,0), dy = point(hi,1)-point(lo,1);
        float length = Math.max(.001f,(float)Math.sqrt(dx*dx+dy*dy));
        float behind = (head-u+1f)%1f;
        float tail = Math.max(0f,1f-behind/.46f);
        float crest = Math.max(tail*tail,Math.max(0f,1f-(1f-behind)/.075f));
        float taper = (float)Math.sqrt(Math.max(0f, MathUtils.sin(MathUtils.PI*u)));
        float width = scale * taper * (2.1f + 4.5f*crest);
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

    void render(SpriteBatch sb, float facing, float alpha) {
        float scale = Settings.scale;
        float time = CombatCueRenderer.time() * CombatCueSettings.STAFF_SPEED;
        float opacity = Math.min(1f, alpha * CombatCueSettings.STAFF);
        CombatCueRenderer.transform(0f, 0f, 1f, 0f);
        float head = time * .94f % 1f;
        float[] prev = firstSlice, next = secondSlice;
        fillSlice(prev, 0f, head, scale, opacity);
        for (int i = 1; i <= SEGMENTS; i++) {
            fillSlice(next, (float)i/SEGMENTS, head, scale, opacity);
            // 相邻段共用同一截面，蓝晕向外透明，波头在刃口转弯时也连续。
            for (int j = 1; j < BAND.length; j++) {
                vertex(0,prev,j-1); vertex(5,prev,j);
                vertex(10,next,j); vertex(15,next,j-1);
                sb.draw(ImageMaster.WHITE_SQUARE_IMG,quad,0,20);
            }
            float[] swap=prev; prev=next; next=swap;
        }

        for (int i = 0; i < emission.length; i++) {
            float phase = time * .84f + (i + .25f) / emission.length;
            int turn = (int)phase;
            float age = phase - turn;
            if (emission[i] != turn) {
                emission[i] = turn;
                float from = .18f + .28f * i + .10f * MathUtils.sin(turn * 2.4f + i);
                startX[i] = point(from, 0); startY[i] = point(from, 1);
            }
            float x = startX[i] + facing*scale*age*(11f + 12f*MathUtils.sin(age*5f + i*2f));
            float y = startY[i] + scale*age*(60f + 11f*i);
            float fade = Math.min(1f, age*9f) * Math.min(1f, (1f-age)*4f);
            CombatCueRenderer.musicNote(sb, x, y, scale*(.49f+.11f*age), opacity*fade, i==1);
        }
    }
}
