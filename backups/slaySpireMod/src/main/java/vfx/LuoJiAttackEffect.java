package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

public class LuoJiAttackEffect extends AbstractGameEffect {
    private static Texture impact;
    private final float x, y;

    public LuoJiAttackEffect(AbstractCreature target) {
        x = target.hb.cX;
        y = target.hb.cY;
        duration = startingDuration = 0.5f;
    }

    @Override public void update() {
        duration -= Gdx.graphics.getDeltaTime();
        isDone = duration <= 0f;
    }

    public static void drawImpact(SpriteBatch sb, float x, float y, float scale, float opacity) {
        if (impact == null) impact = ImageMaster.loadImage("img/effects_Roland/LuoJi_attack.png");
        float old = sb.getPackedColor();
        float w = impact.getWidth() * scale, h = impact.getHeight() * scale;
        sb.setColor(1f, 1f, 1f, opacity);
        sb.draw(impact, x - w / 2f, y - h / 2f, w, h);
        sb.setColor(old);
    }

    @Override public void render(SpriteBatch sb) {
        drawImpact(sb, x, y, 1f, Math.max(0f, duration / startingDuration));
    }

    @Override public void dispose() { }
}
