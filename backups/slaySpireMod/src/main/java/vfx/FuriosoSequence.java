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
    private static Texture atlas;
    private static Texture[] attackSheets;
    private static Timeline timeline;
    private static final int HOME = -9;
    private static final class Timeline {
        float duration, shotDuration, mookEndTime;
        int mookPose;
        float[] shots;
        int edgePad;
        int[][] poses, outerPivots, edgeRects;
        float[][] reveals;
        Beat[] beats;
        String[] attackSheets;
        WeaponAttack[] attacks;
    }
    private static final class WeaponAttack {
        int contactX;
        int[][] frames;
        // 进度、朝前位移、向上位移、上扬角度，均以原姿势格的脚点为基准。
        float[][] foot;
    }
    private static final class Beat {
        float time, side, travel;
        int pose;
        boolean mirror;
    }
    private final AbstractPlayer actor;
    private AbstractRoom room;
    private AbstractMonster focus;
    private MoAttackEffect mook;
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
        clock += Math.min(.10f, Gdx.graphics.getDeltaTime()) * (Settings.FAST_MODE ? 2f : 1f);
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
                renderAt(sb, clock);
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
        float facing = flip ? -1f : 1f;
        float angle = 0f;
        WeaponAttack attack = timeline.attacks[beat.pose];
        if (attack != null && progress >= 0f) {
            float[][] keys = attack.foot;
            int k = 0;
            while (k + 2 < keys.length && progress > keys[k + 1][0]) k++;
            float[] a = keys[k], b = keys[k + 1];
            float u = MathUtils.clamp((progress - a[0]) / (b[0] - a[0]), 0f, 1f);
            x += facing * scale * MathUtils.lerp(a[1], b[1], u);
            y += scale * MathUtils.lerp(a[2], b[2], u);
            angle = facing * MathUtils.lerp(a[3], b[3], u);
        }
        int anchorX = flip ? rect[2] - rect[4] : rect[4];
        float left = x - anchorX * scale, bottom = y - rect[5] * scale;
        int[] pivot = timeline.outerPivots[beat.pose];
        float[] sweep = timeline.reveals[beat.pose];
        boolean drawStroke = attack == null && beat.pose != timeline.mookPose && progress >= 0f;
        if (attack != null && progress >= 0f) {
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
        sb.draw(atlas, left, bottom, anchorX * scale, rect[5] * scale,
                rect[2] * scale, rect[3] * scale, 1f, 1f, angle,
                rect[0], rect[1], rect[2], rect[3], flip, false);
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

    /** Sample the same timeline as combat after the first update has captured the stage. */
    public void renderAt(SpriteBatch sb, float seconds) {
        if (atlas == null || room == null || seconds < 0f || seconds >= timeline.duration) return;
        Beat[] beats = timeline.beats;
        int i = 0;
        while (i + 1 < beats.length && seconds >= beats[i + 1].time) i++;
        Beat beat = beats[i], previous = beats[Math.max(0, i - 1)];
        float t = beat.travel == 0f ? 1f : MathUtils.clamp((seconds - beat.time) / beat.travel, 0f, 1f);
        float eased = t * t * (3f - 2f * t);
        float x = MathUtils.lerp(xAt(previous), xAt(beat), eased);
        float y = MathUtils.lerp(yAt(previous), yAt(beat), eased);
        Color color = sb.getColor();
        float r = color.r, g = color.g, b = color.b, a = color.a;
        try {
            if (t < 1f && Math.abs(xAt(beat) - xAt(previous)) > 50f * Settings.scale) {
                for (int j = 2; j >= 1; j--) {
                    float back = Math.max(0f, eased - j * .17f);
                    sb.setColor(.50f, .52f, .57f, .22f / j);
                    pose(sb, beat, MathUtils.lerp(xAt(previous), xAt(beat), back),
                            MathUtils.lerp(yAt(previous), yAt(beat), back), -1f);
                }
            }
            sb.setColor(Color.WHITE);
            float end = i + 1 < beats.length ? beats[i + 1].time : timeline.duration;
            float progress = timeline.attacks[beat.pose] == null ? strokeProgress(beats, i, seconds)
                    : (seconds - beat.time) / (end - beat.time);
            pose(sb, beat, x, y, progress);
            if (beat.pose == timeline.mookPose) {
                // 相同拔刀姿势的连续位移共享进度。收刀切镜时立即还原战场。
                mook.renderInFurioso(sb, focus, progress * timeline.mookEndTime);
            }
            for (float shot : timeline.shots) {
                float age = seconds - shot;
                if (age >= 0f && age < timeline.shotDuration) {
                    LuoJiAttackEffect.drawImpact(sb, focus.hb.cX, focus.hb.cY, Settings.scale,
                            Math.min(1f, age / .022f));
                }
            }
        } finally {
            sb.setColor(r, g, b, a);
        }
    }
}
