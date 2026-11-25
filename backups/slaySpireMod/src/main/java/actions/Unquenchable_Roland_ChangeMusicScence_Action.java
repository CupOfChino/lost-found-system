package actions;

import actlikeit.dungeons.CustomDungeon;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import demoMod.RolandMod;
import patches.MusicManager;
import scene.CustomScene;

public class Unquenchable_Roland_ChangeMusicScence_Action extends AbstractGameAction {
    private boolean started = false;

    public Unquenchable_Roland_ChangeMusicScence_Action() {
        this.duration = Settings.ACTION_DUR_FAST;
        this.actionType = ActionType.WAIT;
    }

    @Override
    public void update() {
        if (!started) {
            // 切换音乐
            CardCrawlGame.music.silenceBGM();
            AbstractDungeon.scene.fadeOutAmbiance();


            //CardCrawlGame.music.playTempBgmInstantly(RolandMod.MY_MUSIC_KEY, true);
            CustomDungeon.playTempMusicInstantly(RolandMod.MY_MUSIC_KEY);

            // 切换背景
            MusicManager.getInstance();
            CustomScene.show("img/scence/Scence1_Roland.png");

            started = true;
        }
        tickDuration();
    }
}