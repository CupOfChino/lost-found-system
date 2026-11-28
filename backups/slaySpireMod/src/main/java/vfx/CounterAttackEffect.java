package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

public class CounterAttackEffect extends AbstractGameEffect {
    private static Texture img;
    private final AbstractCreature target;

    public CounterAttackEffect(AbstractCreature target) {
        this.target = target;
        if (img == null) img = new Texture("img/effects_Roland/CounterAttack_Effect.png");
        this.duration = this.startingDuration = 0.5f;
    }

    @Override
    public void update() {
        this.duration -= Gdx.graphics.getDeltaTime();
        if (this.duration <= 0.0F) {
            this.isDone = true;
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        // 居中绘制
        float x = target.hb.cX - (img.getWidth() / 2.0F);
        float y = target.hb.cY - (img.getHeight() / 2.0F);
        sb.draw(img, x, y);
    }

    @Override
    public void dispose() { }
}