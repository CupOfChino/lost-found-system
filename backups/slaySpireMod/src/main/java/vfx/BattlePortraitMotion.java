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
    private static final float ATTACK_TIME = .50f, HIT_TIME = .50f, BLOCK_TIME = .16f;
    private static final float RECOIL_RAMP = .036f, HIT_RECOVERY = .065f;
    private final float period;
    private final int foot, floorHeight;
    private final boolean mirrorHitPose;
    private final float[] vertices = new float[20];
    private final String[] hitPaths;
    private final Texture[] hits;
    private float clock, remaining, reactionDuration, attackRemaining, attackDuration;
    private boolean stagger, counterAttack;
    private ScytheGlow scytheGlow;

    public BattlePortraitMotion(float period, int foot, int floorHeight, boolean mirrorHitPose, String... hitPaths) {
        this.period = period;
        this.foot = foot;
        this.floorHeight = floorHeight;
        this.mirrorHitPose = mirrorHitPose;
        this.hitPaths = hitPaths;
        this.hits = new Texture[hitPaths.length];
    }

    public float footY(AbstractPlayer player) {
        return player.drawY + player.animY + floorHeight * Settings.scale;
    }

    public void reset() {
        attackRemaining = remaining = clock = 0f;
        counterAttack = false;
        if (scytheGlow != null) scytheGlow.clear();
    }

    public void startAttack() {
        attackRemaining = attackDuration = BattleAnimationTiming.duration(ATTACK_TIME);
        counterAttack = false;
    }

    public void startCounterAttack() {
        startAttack();
        remaining = 0f;
        counterAttack = true;
    }

    public boolean isCounterAttacking() {
        return counterAttack && isAttacking();
    }

    public boolean isAttacking() {
        return attackRemaining > 0f;
    }

    /** 身体附着点沿用绘制人物时的受击、攻击和待机优先级。 */
    public float poseOffset(float attack, float hurt) {
        if (remaining > 0f) return showsHurtPose() ? hurt : 0f;
        return isAttacking() ? attack : 0f;
    }

    private boolean showsHurtPose() {
        return stagger && remaining > reactionDuration * (HIT_RECOVERY / HIT_TIME);
    }

    public void advance(float seconds) {
        attackRemaining = Math.max(0f, attackRemaining - seconds);
        clock = (clock + Math.min(.1f, seconds)) % period;
        remaining = Math.max(0f, remaining - seconds);
    }

    public void onDamage(AbstractPlayer player, DamageInfo info, int oldHealth, int oldBlock) {
        // 同一段伤害随后还会通知受击动作，先让本次反击挥完。
        if (isCounterAttacking()) return;
        if (info.owner == player || info.type == DamageInfo.DamageType.HP_LOSS || player.isDead || player.isDying) return;
        if (player.currentHealth < oldHealth) {
            startReaction(true, HIT_TIME);
        } else if (oldBlock > player.currentBlock && !(stagger && remaining > 0f)) {
            startReaction(false, BLOCK_TIME);
        }
    }

    private void startReaction(boolean stagger, float duration) {
        this.stagger = stagger;
        reactionDuration = remaining = BattleAnimationTiming.duration(duration);
    }

    public void render(SpriteBatch sb, AbstractPlayer p, int skin) {
        render(sb, p, skin, null, foot, false);
    }

    public void renderWeapon(SpriteBatch sb, AbstractPlayer p, int skin, RolandWeaponPose weapon) {
        render(sb, p, skin, weapon == null ? null : weapon.texture(skin),
                weapon == null ? foot : weapon.foot, false, weapon);
    }

    public void render(SpriteBatch sb, AbstractPlayer p, int skin, Texture attackPose, int attackFoot, boolean weaponNotes) {
        render(sb, p, skin, attackPose, attackFoot, weaponNotes, null);
    }

    private void render(SpriteBatch sb, AbstractPlayer p, int skin, Texture attackPose, int attackFoot,
                        boolean weaponNotes, RolandWeaponPose weapon) {
        AbstractRoom room = AbstractDungeon.currMapNode == null ? null : AbstractDungeon.getCurrRoom();
        boolean active = room != null && room.phase == AbstractRoom.RoomPhase.COMBAT && !room.isBattleOver;
        boolean hit = active && remaining > 0f;
        float recoil = 0f;
        if (hit) {
            // 命中后迅速后撤，两档速度用同一比例卸力和回正。
            float rest = remaining / reactionDuration;
            float age = (1f - rest) * (stagger ? HIT_TIME : BLOCK_TIME);
            recoil = Math.min(1f, age / RECOIL_RAMP) * rest;
        }
        boolean attacking = active && !hit && attackPose != null;
        Texture pose = attacking ? attackPose : p.img;
        boolean weaponStrike = attacking && weapon != null;
        int ground = attacking ? attackFoot : foot;
        boolean hitPose = hit && showsHurtPose();
        if (hitPose) {
            if (hits[skin] == null) hits[skin] = ImageMaster.loadImage(hitPaths[skin]);
            pose = hits[skin];
        }
        float breath = 0f;
        if (!attacking && !p.isDead && !p.isDying) {
            float amplitude = hit ? 1f - recoil : 2f;
            breath = MathUtils.sin(clock * MathUtils.PI2 / period) * amplitude;
        }
        // 只纠正受击原图的朝向。后仰和位移仍按角色此时面向的方向计算。
        boolean flipPose = p.flipHorizontal ^ (hitPose && mirrorHitPose);
        float sign = p.flipHorizontal ? -1f : 1f;
        float old = sb.getPackedColor();
        float color = p.tint.color.toFloatBits();
        float prevLeft=0f, prevRight=0f, prevY=0f, prevV=0f;
        float scale = Settings.scale;
        float floor = footY(p);
        boolean showGlow = weaponNotes && active && CombatCueSettings.STAFF > 0f;
        boolean branded = (p instanceof characters.Roland || p instanceof characters.Algaria)
                && AbilityAuras.visible(p) && p.hasPower(powers.GlowBlade.POWER_ID);
        boolean hotEdge = branded && p instanceof characters.Algaria;
        boolean fieryHand = branded && p instanceof characters.Roland;
        // 持剑手在原画上的像素位置，随同一条带的呼吸、受击和翻面一起投影。
        float palmU = (weaponStrike ? weapon.palmX : hitPose ? 96f : skin == 0 ? 128f : 133f) / pose.getWidth();
        float palmV = (weaponStrike ? weapon.palmY : hitPose ? 123f : 219f) / pose.getHeight();
        // 脚点随角色翻面。枪口朝前时身体向后坐，近战则向攻击方向前踏并收回。
        float origin = 0f;
        if (weaponStrike) {
            float elapsed = 1f - attackRemaining / attackDuration;
            float impulse = Math.min(elapsed / .23f, (1f - elapsed) / .77f);
            origin = (.5f * pose.getWidth() - weapon.pivotX + impulse * weapon.travel) * sign;
        }
        float palmX = 0f, palmY = 0f;
        if (showGlow || hotEdge) {
            if (scytheGlow == null) scytheGlow = new ScytheGlow();
            scytheGlow.selectPose(attacking, hitPose);
        } else if (scytheGlow != null) {
            scytheGlow.clear();
        }
        for (int i=0; i<=STRIPS; i++) {
            float level = (float)i / STRIPS;
            float height = pose.getHeight() * level - ground;
            float upper = MathUtils.clamp(height / 285f, 0f, 1f);
            float chest = upper * (2f - upper);
            float mid = 4f * upper * (1f - upper);
            float half = pose.getWidth() * .5f * (1f + breath * .012f * mid);
            float lean = (breath * .85f - recoil * (stagger ? 19f : 6.5f)) * upper * sign;
            float centre = p.drawX + p.animX + scale * (lean + origin);
            float left = centre - scale * half, right = centre + scale * half;
            float y = floor + scale * (height + breath * (3.8f*chest) - recoil * 6f*chest);
            float v = p.flipVertical ? level : 1f-level;
            if (i > 0) {
                float u0 = flipPose ? 1f : 0f, u1 = 1f - u0;
                vertex(0, prevLeft, prevY, color, u0, prevV);
                vertex(5, left, y, color, u0, v);
                vertex(10, right, y, color, u1, v);
                vertex(15, prevRight, prevY, color, u1, prevV);
                sb.draw(pose, vertices, 0, 20);
                if (showGlow || hotEdge) scytheGlow.projectStrip(pose, vertices, showGlow, hotEdge);
                if (fieryHand) {
                    float part = (palmV - prevV) / (v - prevV);
                    if (part >= 0f && part <= 1f) {
                        float handLeft = MathUtils.lerp(prevLeft, left, part);
                        float handRight = MathUtils.lerp(prevRight, right, part);
                        palmX = MathUtils.lerp(handLeft, handRight, flipPose ? 1f - palmU : palmU);
                        palmY = MathUtils.lerp(prevY, y, part);
                    }
                }
            }
            prevLeft=left; prevRight=right; prevY=y; prevV=v;
        }
        if (showGlow) scytheGlow.render(sb, sign, p.tint.color.a);
        if (hotEdge) scytheGlow.renderHotEdge(sb, p.tint.color.a);
        if (fieryHand) FlameAuras.hand(sb, palmX, palmY, sign, p.tint.color.a);
        sb.setColor(old);
    }

    private void vertex(int i, float x, float y, float color, float u, float v) {
        vertices[i]=x; vertices[i+1]=y; vertices[i+2]=color; vertices[i+3]=u; vertices[i+4]=v;
    }
}
