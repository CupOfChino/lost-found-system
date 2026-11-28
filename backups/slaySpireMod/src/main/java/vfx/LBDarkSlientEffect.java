package vfx;

import com.badlogic.gdx.graphics.Texture;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.helpers.ImageMaster;

public class LBDarkSlientEffect extends FadingSpriteEffect {
    private static Texture slash;

    public LBDarkSlientEffect(AbstractCreature target) {
        super(target, image());
    }

    private static Texture image() {
        if (slash == null) slash = ImageMaster.loadImage("img/effects_Roland/LBDarkSlient_1.png");
        return slash;
    }
}
