package vfx;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

/** 站姿以脚掌落点为原点。只改变绘制坐标，碰撞框、目标位置和原生染色沿用游戏状态。 */
public final class BattlePortraitMotion {
    private static final int STRIPS = 18;
    private static final float HIT_TIME = .34f, BLOCK_TIME = .16f;
    private final float period;
    private final int foot;
    private final float[] vertices = new float[20];
    private final String[] hitPaths;
    private final Texture[] hits;
    private float clock, remaining, attackRemaining;
    private boolean stagger;

    public BattlePortraitMotion(float period, int foot, String... hitPaths) {
        this.period = period;
        this.foot = foot;
        this.hitPaths = hitPaths;
        this.hits = new Texture[hitPaths.length];
    }

    public void reset() { attackRemaining = remaining = clock = 0f; }

    public void startAttack() {
        attackRemaining = Settings.FAST_MODE ? .15f : .22f;
    }

    public boolean isAttacking() {
        return attackRemaining > 0f;
    }

    public void advance(float seconds) {
        attackRemaining = Math.max(0f, attackRemaining - seconds);
        float dt = Math.min(.1f, seconds);
        clock = (clock + dt) % period;
        remaining = Math.max(0f, remaining - dt);
    }

    public void onDamage(AbstractPlayer player, DamageInfo info, int oldHealth, int oldBlock) {
        if (info.owner == player || info.type == DamageInfo.DamageType.HP_LOSS || player.isDead || player.isDying) return;
        if (player.currentHealth < oldHealth) {
            stagger = true;
            remaining = HIT_TIME;
        } else if (oldBlock > player.currentBlock && !(stagger && remaining > 0f)) {
            stagger = false;
            remaining = BLOCK_TIME;
        }
    }

    public void render(SpriteBatch sb, AbstractPlayer p, int skin) {
        render(sb, p, skin, null, foot);
    }

    public void render(SpriteBatch sb, AbstractPlayer p, int skin, Texture attackPose, int attackFoot) {
        render(sb, p, skin, attackPose, attackFoot, false);
    }

    public void render(SpriteBatch sb, AbstractPlayer p, int skin, Texture attackPose, int attackFoot, boolean weaponNotes) {
        AbstractRoom room = AbstractDungeon.currMapNode == null ? null : AbstractDungeon.getCurrRoom();
        boolean active = room != null && room.phase == AbstractRoom.RoomPhase.COMBAT && !room.isBattleOver;
        float duration = stagger ? HIT_TIME : BLOCK_TIME;
        float age = duration - remaining;
        boolean hit = active && remaining > 0f;
        // 前两帧快速后撤，随后卸力回正。连续命中会从新的接触点重新收力。
        float recoil = hit ? Math.min(1f, age / .036f) * (remaining / duration) : 0f;
        boolean attacking = active && !hit && attackPose != null;
        Texture pose = attacking ? attackPose : p.img;
        int ground = attacking ? attackFoot : foot;
        if (hit && stagger && remaining > .065f) {
            if (hits[skin] == null) hits[skin] = ImageMaster.loadImage(hitPaths[skin]);
            pose = hits[skin];
        }
        float breath = active && !attacking ? MathUtils.sin(clock * MathUtils.PI2 / period) * (1f - recoil) : 0f;
        float sign = p.flipHorizontal ? -1f : 1f;
        float old = sb.getPackedColor();
        float color = p.tint.color.toFloatBits();
        float prevLeft=0f, prevRight=0f, prevY=0f, prevV=0f;
        float scale = Settings.scale;
        // 各姿势的镰刃中心，以足底为原点；环绕的后半圈先于人物绘制。
        float weaponX = 0f, weaponY = 0f;
        if (weaponNotes) {
            boolean hitPose = pose != p.img && !attacking;
            float bladeX = attacking ? 257f : hitPose ? -38f : 33f;
            float bladeY = attacking ? 35f : hitPose ? 374f : -51f;
            if (p.flipVertical) bladeY = pose.getHeight() - 2 * ground - bladeY;
            float upperBlade = MathUtils.clamp(bladeY / 285f, 0f, 1f);
            float bend = upperBlade * (2f - upperBlade);
            weaponX = p.drawX + p.animX + scale * sign * (bladeX * (1f + breath * .048f * upperBlade * (1f - upperBlade))
                    + (breath * .85f - recoil * (stagger ? 19f : 6.5f)) * upperBlade);
            weaponY = p.drawY + p.animY + scale * (5f + bladeY + (breath * 3.8f - recoil * 6f) * bend);
            CombatCueRenderer.weaponNotes(sb, weaponX, weaponY, sign, p.tint.color.a, false);
        }
        for (int i=0; i<=STRIPS; i++) {
            float level = (float)i / STRIPS;
            float height = pose.getHeight() * level - ground;
            float upper = MathUtils.clamp(height / 285f, 0f, 1f);
            float chest = upper * (2f - upper);
            float mid = 4f * upper * (1f - upper);
            float half = pose.getWidth() * .5f * (1f + breath * .012f * mid);
            float lean = (breath * .85f - recoil * (stagger ? 19f : 6.5f)) * upper * sign;
            float centre = p.drawX + p.animX + scale * lean;
            float left = centre - scale * half, right = centre + scale * half;
            float y = p.drawY + p.animY + scale * (5f + height + breath * (3.8f*chest) - recoil * 6f*chest);
            float v = p.flipVertical ? level : 1f-level;
            if (i > 0) {
                float u0 = p.flipHorizontal ? 1f : 0f, u1 = 1f - u0;
                vertex(0, prevLeft, prevY, color, u0, prevV);
                vertex(5, left, y, color, u0, v);
                vertex(10, right, y, color, u1, v);
                vertex(15, prevRight, prevY, color, u1, prevV);
                sb.draw(pose, vertices, 0, 20);
            }
            prevLeft=left; prevRight=right; prevY=y; prevV=v;
        }
        if (weaponNotes) CombatCueRenderer.weaponNotes(sb, weaponX, weaponY, sign, p.tint.color.a, true);
        sb.setColor(old);
    }

    private void vertex(int i, float x, float y, float color, float u, float v) {
        vertices[i]=x; vertices[i+1]=y; vertices[i+2]=color; vertices[i+3]=u; vertices[i+4]=v;
    }
}
