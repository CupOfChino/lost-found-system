package vfx;

import com.megacrit.cardcrawl.core.AbstractCreature;

public class PlayerEffect extends FadingSpriteEffect {
    public PlayerEffect(AbstractCreature player, String texturePath) {
        super(player, texturePath);
    }
}
