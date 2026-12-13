package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.google.gson.Gson;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

/** A blocking combat action. Only its own effect replaces the player's sprite. */
public final class FuriosoSequence extends AbstractGameAction {
    private static final String ROOT = "img/effects_Roland/Furioso/";
    private static Texture atlas, weaponInk;
    private static Texture[] attackSheets;
    private static Timeline timeline;
    private static final int HOME = -9;
    private static final class Timeline {
        float duration, mookEndTime;
        int mookPose;
        int edgePad;
        int[][] poses, outerPivots, edgeRects;
        float[][] reveals;
        Beat[] beats;
        String[] attackSheets;
        WeaponAttack[] attacks;
        WorkshopImpactEffect.Clip[] impactClips;
    }
    private static final class WeaponAttack {
        int contactX;
        int[][] frames;
    }
    private static final class Beat {
        float time, side, strike, angle, curve;
        int pose;
        boolean mirror;
    }
    private final AbstractPlayer actor;
    private AbstractRoom room;
    private AbstractMonster focus;
    private MoAttackEffect mook;
    private final FuriosoCuts cuts=new FuriosoCuts();
    private float clock, homeX, homeY, targetX, targetY, stride, scale, direction;

    public FuriosoSequence(AbstractPlayer actor) {
        this.actor = actor;
        this.actionType = ActionType.SPECIAL;
    }

    private boolean inCurrentCombat() {
        return actor != null && actor == AbstractDungeon.player && !actor.isDead && !actor.isDying
                && AbstractDungeon.currMapNode != null && AbstractDungeon.getCurrRoom() == room
                && room != null && room.phase == AbstractRoom.RoomPhase.COMBAT && !room.isBattleOver;
    }

    public static boolean hides(AbstractPlayer player) {
        if (AbstractDungeon.actionManager == null) return false;
        AbstractGameAction current = AbstractDungeon.actionManager.currentAction;
        if (!(current instanceof FuriosoSequence)) return false;
        FuriosoSequence action = (FuriosoSequence)current;
        return player == action.actor && !action.isDone && action.inCurrentCombat();
    }

    @Override
    public void update() {
        if (isDone) return;
        if (room == null) {
            room = AbstractDungeon.currMapNode == null ? null : AbstractDungeon.getCurrRoom();
            if (!inCurrentCombat() || !prepare()) {
                isDone = true;
                return;
            }
            AbstractDungeon.effectList.add(new Playback());
        }
        if (!inCurrentCombat() || ((focus.isDeadOrEscaped() || focus.halfDead) && !findFocus())) {
            isDone = true;
            return;
        }
        float speed = BattleAnimationTiming.playbackRate();
        clock += Math.min(.10f, Gdx.graphics.getDeltaTime()) * speed;
        isDone = clock >= timeline.duration;
    }

    private boolean prepare() {
        homeX = actor.hb.cX;
        homeY = actor.hb.y;
        scale = MathUtils.clamp(actor.hb.height / 252f, .7f * Settings.scale, 1.34f * Settings.scale);
        if (!findFocus()) return false;
        if (timeline == null) {
            timeline = new Gson().fromJson(Gdx.files.internal(ROOT + "timeline.json").readString("UTF-8"), Timeline.class);
        }
        if (atlas == null) atlas = ImageMaster.loadImage(ROOT + "poses.png");
        if (weaponInk == null) weaponInk = ImageMaster.loadImage(ROOT + "weapon-ink.png");
        if (attackSheets == null) {
            Texture[] sheets = new Texture[timeline.attackSheets.length];
            for (int i = 0; i < sheets.length; i++) {
                sheets[i] = ImageMaster.loadImage(ROOT + timeline.attackSheets[i]);
                sheets[i].setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            }
            attackSheets = sheets;
        }
        return atlas != null;
    }

    private boolean findFocus() {
        if (room.monsters == null) return false;
        for (AbstractMonster monster : room.monsters.monsters) {
            if (monster == null || monster.isDeadOrEscaped() || monster.halfDead) continue;
            focus = monster;
            mook = new MoAttackEffect(monster);
            targetX = focus.hb.cX;
            targetY = focus.hb.y;
            direction = targetX >= homeX ? 1f : -1f;
            stride = MathUtils.clamp(focus.hb.width * .48f + 46f * Settings.scale,
                    92f * Settings.scale, 175f * Settings.scale);
            return true;
        }
        return false;
    }

    private final class Playback extends AbstractGameEffect {
        @Override public void update() {
            isDone = FuriosoSequence.this.isDone || AbstractDungeon.actionManager == null
                    || AbstractDungeon.actionManager.currentAction != FuriosoSequence.this || !inCurrentCombat();
        }
        @Override public void render(SpriteBatch sb) {
            if (!isDone && AbstractDungeon.actionManager != null
                    && AbstractDungeon.actionManager.currentAction == FuriosoSequence.this && inCurrentCombat()) {
                renderActorAt(sb, clock);
            }
        }
        @Override public void dispose() { }
    }

    private float xAt(Beat beat) {
        if (beat.side == HOME) return homeX;
        WeaponAttack attack = timeline.attacks[beat.pose];
        float destination = targetX + direction * stride * beat.side;
        if (attack != null) {
            float facing = beat.mirror ? -direction : direction;
            destination = targetX - facing * (attack.contactX - timeline.poses[beat.pose][4]) * scale;
        }
        return MathUtils.clamp(destination,
                50f * Settings.scale, Settings.WIDTH - 50f * Settings.scale);
    }

    private float yAt(Beat beat) {
        return beat.side == HOME ? homeY : MathUtils.lerp(homeY, targetY, .75f);
    }

    private void pose(SpriteBatch sb, Beat beat, float x, float y, float progress) {
        int[] rect = timeline.poses[beat.pose];
        boolean flip = beat.mirror ^ (direction < 0f);
        WeaponAttack attack = timeline.attacks[beat.pose];
        int anchorX = flip ? rect[2] - rect[4] : rect[4];
        float left = x - anchorX * scale, bottom = y - rect[5] * scale;
        int[] pivot = timeline.outerPivots[beat.pose];
        float[] sweep = timeline.reveals[beat.pose];
        boolean sharedImpact = timeline.impactClips[beat.pose] != null;
        // 开场三枪只在靶点画命中，跳过姿势图集配套的枪口笔触。
        boolean drawStroke = beat.pose > 1 && !sharedImpact && attack == null && beat.pose != timeline.mookPose && progress >= 0f;
        if (!sharedImpact && attack != null && progress >= 0f) {
            int frame = Math.min(attack.frames.length - 1, (int)(progress * attack.frames.length));
            int[] f = attack.frames[frame];
            // 帧坐标以未翻面的姿势左上角为原点，翻面时整块墨迹跟随脚点。
            float inkX = left + (flip ? rect[2] - f[5] - f[3] : f[5]) * scale;
            float inkY = bottom + (rect[3] - f[6] - f[4]) * scale;
            sb.draw(attackSheets[f[0]], inkX, inkY, f[3] * scale, f[4] * scale,
                    f[1], f[2], f[3], f[4], flip, false);
        } else if (drawStroke) {
            FuriosoStrokes.draw(sb, timeline.edgeRects[beat.pose], pivot, sweep, progress,
                    left, bottom, scale, flip, timeline.edgePad);
        }
        sb.draw(atlas, left, bottom, rect[2]*scale, rect[3]*scale,
                rect[0], rect[1], rect[2], rect[3], flip, false);
        // 原画贴刃的墨迹和人物共用脚点及仰角；轮盘在接近触地时带出墨迹。
        if (sharedImpact && progress >= 0f &&
                (timeline.impactClips[beat.pose] != WorkshopImpactEffect.Clip.WHEELS || progress >= .35f)) {
            sb.draw(weaponInk, left, bottom, rect[2]*scale, rect[3]*scale,
                    rect[0], rect[1], rect[2], rect[3], flip, false);
        }
        if (drawStroke) {
            FuriosoStrokes.draw(sb, rect, pivot, sweep, progress, left, bottom, scale, flip, 0);
        }
    }

    private static boolean sameStroke(Beat a, Beat b) { return a.pose == b.pose && a.mirror == b.mirror; }

    private static float strokeProgress(Beat[] beats, int index, float seconds) {
        int first = index, next = index + 1;
        while (first > 0 && sameStroke(beats[index], beats[first - 1])) first--;
        while (next < beats.length && sameStroke(beats[index], beats[next])) next++;
        float end = next == beats.length ? timeline.duration : beats[next].time;
        return (seconds - beats[first].time) / (end - beats[first].time);
    }

    /** 预览与实战只走这一份分镜。每道余光拥有独立的起点和寿命。 */
    public void renderAt(SpriteBatch sb, float seconds) {
        if (room!=null && focus!=null && timeline!=null) renderActorAt(sb,seconds);
    }

    private void renderActorAt(SpriteBatch sb, float seconds) {
        if (atlas==null || room==null || seconds<0f || seconds>=timeline.duration) return;
        Beat[] beats=timeline.beats;
        int i=0;
        while (i+1<beats.length && seconds>=beats[i+1].time) i++;
        Beat beat=beats[i];
        float age=seconds-beat.time, x=xAt(beat), y=yAt(beat);
        float end=i+1<beats.length?beats[i+1].time:timeline.duration;
        float progress=timeline.attacks[beat.pose]==null?strokeProgress(beats,i,seconds):age/(end-beat.time);
        float old=sb.getPackedColor();
        try {
            cuts.begin(sb,focus,scale,direction);
            if (i>0) {
                Beat prev=beats[i-1];
                float dx=x-xAt(prev);
                if (age<.085f && Math.abs(dx)>65*scale) {
                    // 人物不插值。只有离开位置的淡墨和沿途的细线保留上一个方向。
                    sb.setColor(.08f,.09f,.12f,.34f*(1-SlashInk.out(age/.085f)));
                    pose(sb,prev,xAt(prev),yAt(prev),-1);
                    cuts.blink(xAt(prev),yAt(prev),x,y,age);
                }
            }
            cuts.accent(i,seconds-beat.strike);
            sb.setColor(Color.WHITE);
            pose(sb,beat,x,y,progress);
            if(beat.pose==timeline.mookPose) mook.renderInFurioso(sb,focus,progress*timeline.mookEndTime);
            for(int j=Math.max(0,i-3);j<=i;j++) {
                Beat hit=beats[j];
                float elapsed=seconds-hit.strike;
                if (elapsed<0f) continue;
                WorkshopImpactEffect.Clip clip=timeline.impactClips[hit.pose];
                if (clip!=null) {
                    // 大招中的白光压到本拍内，常规单卡的播放速度和持续时间不变。
                    float life=j==beats.length-1?.36f:hit.pose==6?.27f:.164f;
                    float k=elapsed/life;
                    if (k<1) clip.draw(sb,focus,xAt(hit)>focus.hb.cX,
                            k*(hit.pose==6?.49f:.78f),(hit.pose==6||j==beats.length-1?1f:.41f)
                                    *(1-SlashInk.ease((k-.42f)/.58f)));
                }
                if (j<3) cuts.shot(j,elapsed);
                else cuts.hit(j,hit.pose,hit.angle,hit.curve,elapsed);
            }
        } finally { sb.setColor(old); }
    }
}
