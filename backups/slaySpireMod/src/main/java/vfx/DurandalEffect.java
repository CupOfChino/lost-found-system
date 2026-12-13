package vfx;

import com.megacrit.cardcrawl.core.AbstractCreature;

public class DurandalEffect extends FadingSpriteEffect {
    public DurandalEffect(AbstractCreature target, String texturePath) {
        super(target, texturePath, playerFacingLeft());
    }
}
