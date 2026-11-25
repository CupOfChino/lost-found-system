package patches;

import com.evacipated.cardcrawl.modthespire.lib.SpireInsertPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

public class ReSetBattleState {

    @SpirePatch(
            clz = AbstractDungeon.class,
            method = "update"
    )
    public static class ResetOnBattleEnd {
        @SpirePostfixPatch
        public static void resetCounter(AbstractDungeon __instance) {
            AbstractRoom room = AbstractDungeon.getCurrRoom();

            if (room != null && (room.phase == AbstractRoom.RoomPhase.COMPLETE || room.phase == AbstractRoom.RoomPhase.INCOMPLETE) && BattleState.blueCheckTriggerCount != 0) {
                BattleState.blueCheckTriggerCount = 0;
                System.out.println("[ReSetBattleState] 战斗结束，重置 blueCheckTriggerCount 至: " + BattleState.blueCheckTriggerCount);
            }
        }
    }
}