package powers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;


public class Mathematician extends AbstractPower {

    public static final String POWER_ID = "roland:Mathematician";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    public Mathematician(AbstractCreature owner) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = 1;
        this.type = PowerType.BUFF;

        String path128 = "img/powers_Roland/Mathematician128.png";
        String path48 = "img/powers_Roland/Mathematician48.png";
        this.region128 = new TextureAtlas.AtlasRegion(new Texture(path128), 0, 0, 128, 128);
        this.region48 = new TextureAtlas.AtlasRegion(new Texture(path48), 0, 0, 48, 48);

        updateDescription();
    }


    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + DESCRIPTIONS[1] + DESCRIPTIONS[2] + DESCRIPTIONS[3];
    }

    @Override
    public void onEnergyRecharge() {
        int energy = EnergyPanel.totalCount;
        for (AbstractMonster monster : AbstractDungeon.getMonsters().monsters) {
            if (monster.isDeadOrEscaped()) continue;
            Vibrate vibrate = (Vibrate) monster.getPower(Vibrate.POWER_ID);
            if (vibrate == null) {
                if (energy > 0) addToBot(new ApplyPowerAction(monster, owner, new Vibrate(monster, 1), 1));
            } else if (vibrate.amount < energy) {
                vibrate.increaseStacks(1);
            } else if (vibrate.amount > energy && vibrate.amount > 1) {
                vibrate.decreaseStacks(1);
            }
        }
    }
}
