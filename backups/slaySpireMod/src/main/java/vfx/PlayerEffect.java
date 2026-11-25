package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

public class PlayerEffect extends AbstractGameEffect {
    private Texture img;
    private float x, y;
    private static final float DURATION = 0.5f;

    public PlayerEffect(AbstractCreature player, String texturePath) {
        this.img = new Texture(Gdx.files.internal(texturePath));
        this.duration = this.startingDuration = DURATION;

        this.x = player.hb.cX - img.getWidth() / 2.0f;
        this.y = player.hb.cY - img.getHeight() / 2.0f;

        //CardCrawlGame.sound.play("ATTACK_HEAVY", 1.0f);
    }

    @Override
    public void update() {
        this.duration -= Gdx.graphics.getDeltaTime();
        if (this.duration < 0.0f) {
            this.isDone = true;
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        sb.setColor(1.0f, 1.0f, 1.0f, Math.max(this.duration / this.startingDuration, 0.0f));
        sb.draw(img, x, y);
    }

    @Override
    public void dispose() {
        if (img != null) {
            img.dispose();
            img = null;
        }
    }
}