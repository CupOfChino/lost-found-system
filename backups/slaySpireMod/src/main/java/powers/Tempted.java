package powers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static com.megacrit.cardcrawl.dungeons.AbstractDungeon.player;

public class Tempted extends AbstractPower {

    public static final String POWER_ID = "roland:Tempted";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    public Tempted(AbstractCreature owner) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = 1;
        this.type = PowerType.BUFF;
        this.isTurnBased = true;

        String path128 = "img/powers_Roland/BeTempted128.png";
        String path48 = "img/powers_Roland/BeTempted48.png";
        this.region128 = new TextureAtlas.AtlasRegion(new Texture(path128), 0, 0, 128, 128);
        this.region48 = new TextureAtlas.AtlasRegion(new Texture(path48), 0, 0, 48, 48);

        updateDescription();
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0];
    }

    public int onAttack(DamageInfo info, int damageAmount) {

        if (info.owner instanceof AbstractMonster) {
            AbstractMonster attacker = (AbstractMonster) info.owner;

            if (attacker.hasPower(BeTempted.POWER_ID)) {
                AbstractGameAction currentAction = AbstractDungeon.actionManager.currentAction;

                if (currentAction instanceof DamageAction) {
                    try {
                        Field infoField = DamageAction.class.getDeclaredField("info");
                        infoField.setAccessible(true);
                        DamageInfo damageInfo = (DamageInfo) infoField.get(currentAction);

                        if (damageInfo != null) {
                            damageInfo.output = 0;
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                List<AbstractMonster> validTargets = new ArrayList<>();
                for (AbstractMonster m : AbstractDungeon.getMonsters().monsters) {
                    if (!m.equals(attacker) && !m.equals(player) && !m.isDeadOrEscaped()) {
                        validTargets.add(m);
                    }
                }

                if (!validTargets.isEmpty()) {
                    AbstractMonster newTarget = validTargets.get(AbstractDungeon.cardRandomRng.random(validTargets.size() - 1));
                    AbstractDungeon.actionManager.addToBottom(
                            new DamageAction(newTarget,
                                    new DamageInfo(attacker, damageAmount, info.type),
                                    AbstractGameAction.AttackEffect.SLASH_HORIZONTAL)
                    );
                }

                AbstractDungeon.actionManager.addToBottom(
                        new RemoveSpecificPowerAction(attacker, attacker, BeTempted.POWER_ID));
                AbstractDungeon.actionManager.addToBottom(
                        new RemoveSpecificPowerAction(player, player, Tempted.POWER_ID));

            }
        }

        return damageAmount;
    }
}
