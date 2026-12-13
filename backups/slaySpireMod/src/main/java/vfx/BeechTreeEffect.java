package vfx;

import com.megacrit.cardcrawl.core.AbstractCreature;

public class BeechTreeEffect extends FadingSpriteEffect {
    public BeechTreeEffect(AbstractCreature target) {
        super(target, "img/effects_Roland/BeechTree_2.png", playerFacingLeft());
    }
}
