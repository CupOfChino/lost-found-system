package patches;

import basemod.BaseMod;
import basemod.interfaces.StartGameSubscriber;
import basemod.interfaces.PostBattleSubscriber;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import scene.CustomScene;

public class MusicManager implements PostBattleSubscriber, StartGameSubscriber {
    private static MusicManager instance;

    private static boolean musicAndBackgroundChanged = false;


    public static boolean isMusicAndBackgroundChanged() {
        return musicAndBackgroundChanged;
    }

    public static void setMusicAndBackgroundChanged(boolean changed) {
        musicAndBackgroundChanged = changed;
    }

    public static MusicManager getInstance() {
        if (instance == null) {
            instance = new MusicManager();
        }
        return instance;
    }

    public static void resetMusicAndBackgroundChange() {
        musicAndBackgroundChanged = false;
    }

    private MusicManager() {
        BaseMod.subscribe(this);
    }

    @Override
    public void receivePostBattle(AbstractRoom room) {
        if (CustomScene.belongsTo(room)) {
            CardCrawlGame.music.silenceTempBgmInstantly();
            AbstractDungeon.scene.fadeInAmbiance();
        }
        CustomScene.clear();
        resetMusicAndBackgroundChange();
    }

    @Override
    public void receiveStartGame() {
        CustomScene.clear();
        resetMusicAndBackgroundChange();
    }
}
