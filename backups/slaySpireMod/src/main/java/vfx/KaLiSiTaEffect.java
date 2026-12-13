package vfx;

import com.megacrit.cardcrawl.core.AbstractCreature;

public class KaLiSiTaEffect extends FadingSpriteEffect {
    public KaLiSiTaEffect(AbstractCreature target) {
        super(target, "img/effects_Roland/KaLiSiTaAttack_1.png", playerFacingLeft());
    }
}
