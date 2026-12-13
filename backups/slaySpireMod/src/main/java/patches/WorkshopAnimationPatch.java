package patches;

import characters.Roland;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import vfx.RolandWeaponPose;

/** 单体动作真正命中时播该段。逻辑工作室的群攻由齐射动作自己播一次。 */
@SpirePatch(clz = AbstractMonster.class, method = "damage")
public class WorkshopAnimationPatch {
    @SpirePrefixPatch
    public static void prefix(AbstractMonster __instance, DamageInfo info) {
        if (info instanceof RolandWeaponPose.Hit && !__instance.isDeadOrEscaped()) {
            RolandWeaponPose.Hit hit = (RolandWeaponPose.Hit) info;
            if (hit.impact != null) hit.impact.contact();
            if (info.owner instanceof Roland) ((Roland) info.owner).playWeaponAttack(hit.pose);
        }
    }
}
