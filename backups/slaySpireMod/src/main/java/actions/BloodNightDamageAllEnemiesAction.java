package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.HealAction;
import com.megacrit.cardcrawl.actions.utility.WaitAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;
import com.megacrit.cardcrawl.vfx.combat.BiteEffect;
import com.megacrit.cardcrawl.vfx.combat.FlashAtkImgEffect;
import com.megacrit.cardcrawl.vfx.combat.FlyingOrbEffect;
import powers.Blood;

import static com.megacrit.cardcrawl.dungeons.AbstractDungeon.player;

public class BloodNightDamageAllEnemiesAction extends AbstractGameAction {
    private int baseDamage;
    private DamageInfo.DamageType damageType;
    private boolean playedMusic = false;

    public BloodNightDamageAllEnemiesAction(AbstractCreature source, int baseDamage) {
        this.duration = Settings.ACTION_DUR_FAST;
        this.actionType = ActionType.DAMAGE;
        this.source = source;
        this.baseDamage = baseDamage;
        this.damageType = DamageInfo.DamageType.THORNS;
    }

    @Override
    public void update() {
        if (this.duration == Settings.ACTION_DUR_FAST) {

            for (int i = 0; i < AbstractDungeon.getMonsters().monsters.size(); i++) {
                AbstractMonster m = AbstractDungeon.getMonsters().monsters.get(i);
                if (!m.isDying && !m.isEscaping && m.currentHealth > 0) {
                    if (playedMusic) {
                        addToBot((AbstractGameAction)new VFXAction((AbstractGameEffect)new BiteEffect(m.hb.cX, m.hb.cY - 40.0F * Settings.scale, Settings.GOLD_COLOR.cpy()), 0.1F));
                    } else {
                        playedMusic = true;
                        addToBot((AbstractGameAction)new VFXAction((AbstractGameEffect)new BiteEffect(m.hb.cX, m.hb.cY - 40.0F * Settings.scale, Settings.GOLD_COLOR.cpy()), 0.3F));
                    }
                }
            }
        }

        tickDuration();

        if (this.isDone) {
            int healAmount = 0;

            for (AbstractMonster m : AbstractDungeon.getMonsters().monsters) {
                if (!m.isDying && !m.isEscaping && m.currentHealth > 0) {
                    int actualDamage = Math.min(m.currentBlock > 0 ? baseDamage - m.currentBlock : baseDamage, m.currentHealth);

                    m.damage(new DamageInfo(source, actualDamage, damageType));


                    if (m.lastDamageTaken > 0) {
                        healAmount += m.lastDamageTaken;

                        for (int j = 0; j < m.lastDamageTaken / 2 && j < 10; j++) {
                            AbstractDungeon.effectList.add(new FlyingOrbEffect(m.hb.cX, m.hb.cY));
                        }
                    }
                }
            }

            if (healAmount > 0) {
                if (!Settings.FAST_MODE) {
                    AbstractDungeon.actionManager.addToBottom(new WaitAction(0.3f));
                }
                AbstractDungeon.actionManager.addToBottom(new HealAction(source, source, healAmount));
                addToBot(new ApplyPowerAction(player, player, new Blood(player, healAmount), healAmount));
            }

            AbstractDungeon.actionManager.addToTop(new WaitAction(0.1f));
        }
    }
}