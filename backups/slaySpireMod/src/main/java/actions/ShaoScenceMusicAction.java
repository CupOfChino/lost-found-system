package actions;

import actlikeit.dungeons.CustomDungeon;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import demoMod.RolandMod;
import patches.MusicManager;
import scene.CustomScene;

public class ShaoScenceMusicAction extends AbstractGameAction {
    private boolean started = false;

    public ShaoScenceMusicAction() {
        this.duration = Settings.ACTION_DUR_FAST;
        this.actionType = ActionType.WAIT;
    }

    @Override
    public void update() {
        // 旧入口暂时直接结束，不切换音乐、环境声和战斗背景。
        isDone = true;
        /*
        if (!started && !MusicManager.isMusicAndBackgroundChanged()) {
            // 切换音乐
            CardCrawlGame.music.silenceBGM();
            AbstractDungeon.scene.fadeOutAmbiance();


            //CardCrawlGame.music.playTempBgmInstantly(RolandMod.MY_MUSIC_KEY, true);
            CustomDungeon.playTempMusicInstantly(RolandMod.MY_MUSIC_KEY2);

            // 切换背景
            MusicManager.getInstance();
            CustomScene.show("img/scence/Scence3_Roland.png");
            MusicManager.setMusicAndBackgroundChanged(true);
            started = true;
        }
        tickDuration();
        */
    }

}
