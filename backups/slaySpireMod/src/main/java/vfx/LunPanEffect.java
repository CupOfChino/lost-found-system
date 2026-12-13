package vfx;

import com.megacrit.cardcrawl.core.AbstractCreature;

public class LunPanEffect extends FadingSpriteEffect {
    public LunPanEffect(AbstractCreature target) {
        super(target, "img/effects_Roland/LunPan_1.png", playerFacingLeft());
    }
}
