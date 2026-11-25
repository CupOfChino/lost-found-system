package patches;

import com.evacipated.cardcrawl.modthespire.lib.*;
import com.megacrit.cardcrawl.events.AbstractEvent;
import com.megacrit.cardcrawl.events.shrines.GremlinWheelGame;
import com.megacrit.cardcrawl.map.MapRoomNode;
import javassist.CtBehavior;

import java.util.ArrayList;

@SpirePatch(
        cls = "com.megacrit.cardcrawl.helpers.EventHelper",
        method = "getEvent",
        paramtypez = {String.class}
)
public class ReplaceMatchGamePatch {

    @SpirePrefixPatch
    public static SpireReturn<AbstractEvent> Prefix(String key) {
        if ("Match and Keep!".equals(key)) {
            System.out.println("🔄 替换 'Match and Keep!' 为 'Wheel of Change'");
            return SpireReturn.Return(new GremlinWheelGame());
        }
        return SpireReturn.Continue();
    }
}