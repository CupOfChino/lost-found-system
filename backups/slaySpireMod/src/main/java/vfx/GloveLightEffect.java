package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

public class GloveLightEffect extends AbstractGameEffect {
    private final AbstractPlayer player;

    public GloveLightEffect(AbstractPlayer player) {
        this.player = player;
        duration = startingDuration = 0.72f;
    }

    @Override public void update() {
        duration -= Gdx.graphics.getDeltaTime();
        isDone = duration <= 0;
    }

    @Override public void render(SpriteBatch sb) {
        CombatCueRenderer.glove(sb,player,Math.min(1f,1f-duration/startingDuration));
    }

    @Override public void dispose() {}
}
