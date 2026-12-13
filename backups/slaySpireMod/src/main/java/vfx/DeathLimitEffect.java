package vfx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;
import com.badlogic.gdx.Gdx;

/** 原片每三帧取一帧。横斩在约 1.67 秒出现，字迹继续消散。 */
public class DeathLimitEffect extends AbstractGameEffect {
    public static final float IMPACT = 1.67f;
    private static final int FPS = 20;
    private static final int FRAME_COUNT = 72;
    private static final TextureRegion[] frames = new TextureRegion[FRAME_COUNT];
    private final float x, y;
    private final float playbackRate = BattleAnimationTiming.playbackRate();

    public DeathLimitEffect(AbstractCreature target) {
        duration = startingDuration = FRAME_COUNT / (float)FPS;
        float width = width();
        this.x = Math.max(width/2, Math.min(Settings.WIDTH-width/2, target.hb.cX));
        this.y = Math.max(width*0.25f, Math.min(Settings.HEIGHT-width*0.25f, target.hb.cY));
        if (frames[0] == null) {
            for (int sheet = 0; sheet < 3; sheet++) {
                Texture texture = ImageMaster.loadImage("img/effects_Roland/DeathLimit/death-limit-"+sheet+".png");
                texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                for (int i = 0; i < 24; i++)
                    frames[sheet*24+i] = new TextureRegion(texture, i%4*448, i/4*216, 448, 216);
            }
        }
    }

    private static float width() {
        return Math.min(CombatCueSettings.DEATH_WIDTH*Settings.scale, Settings.WIDTH*0.85f);
    }

    @Override public void update() {
        duration -= Gdx.graphics.getDeltaTime() * playbackRate;
        isDone = duration <= 0;
    }

    @Override public void render(SpriteBatch sb) {
        int frame = Math.min(FRAME_COUNT-1, Math.max(0,(int)((startingDuration-duration)*FPS)));
        float w=width(), h=w*216/448, old=sb.getPackedColor();
        sb.setColor(Color.WHITE); sb.draw(frames[frame],x-w/2,y-h/2,w,h); sb.setColor(old);
    }

    @Override public void dispose() {}
}
