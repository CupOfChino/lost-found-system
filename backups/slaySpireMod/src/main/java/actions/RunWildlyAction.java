package actions;

import actions.XCostActionBase;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;
import com.megacrit.cardcrawl.vfx.combat.CleaveEffect;
import com.megacrit.cardcrawl.vfx.combat.WhirlwindEffect;
import powers.Durandal;

public class RunWildlyAction extends XCostActionBase {

    private final int[] multiDamage;
    private final DamageInfo.DamageType damageType;
    private final int magicNumber;

    public RunWildlyAction(AbstractPlayer p, int[] multiDamage, DamageInfo.DamageType damageType,
                           boolean freeToPlayOnce, int energyOnUse, int magicNumber) {
        super(p, freeToPlayOnce, energyOnUse);
        this.multiDamage = multiDamage;
        this.damageType = damageType;
        this.magicNumber = magicNumber;
    }

    @Override
    public void update() {
        int effect = getEffectCount();
        if (effect <= 0) {
            isDone = true;
            return;
        }

        for (int i = 0; i < effect; i++) {
            if (i == 0) {
                addToBot(new AbstractGameAction() {
                    @Override
                    public void update() {
                        AbstractDungeon.effectsQueue.add(new WhirlwindEffect());
                        tickDuration();
                    }
                });
            }

            addToBot(new VFXAction(new CleaveEffect(), 0.0F));
            addToBot(new DamageAllEnemiesAction(p, multiDamage, damageType, AttackEffect.SLASH_HORIZONTAL));

            // 添加 Durandal 层数
            addToBot(new ApplyPowerAction(p, p, new Durandal(p, magicNumber), magicNumber));
        }

        spendEnergy(effect);
        isDone = true;
    }
}