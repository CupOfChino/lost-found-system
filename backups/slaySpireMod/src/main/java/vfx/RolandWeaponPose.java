package vfx;

import com.badlogic.gdx.graphics.Texture;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.helpers.ImageMaster;

/** 朝右的原画坐标。脚高从底边量，持械手从左上角量。位移负值用于开枪后坐。 */
public enum RolandWeaponPose {
    DURANDAL("Roland-attack", 360, 32, 288, 322, 8),
    DURANDAL_RETURN("DurandalReturn", 325, 325, 278, 207, 13),
    PISTOL_A("PistolA", 124, 9, 220, 127, -6),
    PISTOL_B("PistolB", 199, 10, 282, 134, -6),
    RIFLE("Rifle", 81, 11, 197, 183, -13),
    RANGA_SLASH("RangaSlash", 186, 3, 311, 92, 16),
    RANGA_TURN("RangaTurn", 105, 2, 150, 138, 12),
    RANGA_THRUST("RangaThrust", 356, 16, 478, 149, 21),
    ALLAS("Allas", 67, 2, 318, 107, 22),
    MOOK("Mook", 244, 13, 255, 183, 9),
    OLD_BOYS("OldBoys", 206, 22, 129, 90, 13),
    ZELKOVA_SWING("ZelkovaSwing", 217, 15, 309, 229, 15),
    ZELKOVA_DROP("ZelkovaDrop", 283, 175, 160, 158, 11),
    CRYSTAL("Crystal", 261, 114, 190, 131, 15),
    WHEELS("Wheels", 91, 66, 223, 400, 18);

    private final String file;
    private final Texture[] skins = new Texture[2];
    final int pivotX, foot, palmX, palmY, travel;

    RolandWeaponPose(String file, int pivotX, int foot, int palmX, int palmY, int travel) {
        this.file = file;
        this.pivotX = pivotX;
        this.foot = foot;
        this.palmX = palmX;
        this.palmY = palmY;
        this.travel = travel;
    }

    Texture texture(int skin) {
        if (skins[skin] == null) {
            String path = this == DURANDAL ? (skin == 0 ? "Roland-attack" : "Roland-mask-attack")
                    : "weapons/" + file + (skin == 0 ? "" : "-mask");
            skins[skin] = ImageMaster.loadImage("img/char_Roland/" + path + ".png");
        }
        return skins[skin];
    }

    public DamageInfo hit(AbstractPlayer owner, int damage, DamageInfo.DamageType type) {
        return hit(owner, damage, type, null);
    }

    public DamageInfo hit(AbstractPlayer owner, int damage, DamageInfo.DamageType type, WorkshopImpactEffect impact) {
        return new Hit(owner, damage, type, this, impact);
    }

    public static final class Hit extends DamageInfo {
        public final RolandWeaponPose pose;
        public final WorkshopImpactEffect impact;

        private Hit(AbstractPlayer owner, int damage, DamageType type, RolandWeaponPose pose, WorkshopImpactEffect impact) {
            super(owner, damage, type);
            this.pose = pose;
            this.impact = impact;
        }
    }
}
