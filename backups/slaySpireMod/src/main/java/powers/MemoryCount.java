package powers;

import actions.RandomEffectAction;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;


public class MemoryCount extends AbstractPower {

    public static final String POWER_ID = "roland:MemoryCount";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    private static final String IMG_PATH_128 = "img/powers_Roland/MemoryCount128.png";
    private static final String IMG_PATH_48 = "img/powers_Roland/MemoryCount48.png";

    public MemoryCount(AbstractCreature owner, int amount) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = amount;
        this.type = PowerType.BUFF;
        this.isTurnBased = true;

        Texture normal128 = new Texture(IMG_PATH_128);
        Texture normal48 = new Texture(IMG_PATH_48);

        this.region128 = new TextureAtlas.AtlasRegion(normal128, 0, 0, normal128.getWidth(), normal128.getHeight());
        this.region48 = new TextureAtlas.AtlasRegion(normal48, 0, 0, normal48.getWidth(), normal48.getHeight());

        updateDescription();
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0];
    }

    public int getCount() {
        return this.amount;
    }

    public void reducePower(int reduceAmount) {
        if (reduceAmount <= 0) return;

        boolean hasRemnantsPast = false;
        for (AbstractPower power : owner.powers) {
            if (power instanceof RemnantsPast) {
                hasRemnantsPast = true;
                break;
            }
        }

        // 计算减少前的值和减少后的值
        int before = this.amount;
        this.amount -= reduceAmount;
        if (this.amount < 0) {
            this.amount = 0;
        }

        int after = this.amount;

        // 实际减少了多少点
        int actualReduction = before - after;

        if (hasRemnantsPast) {
            int triggers = actualReduction / 2;

            for (int i = 0; i < triggers; i++) {
                AbstractDungeon.actionManager.addToBottom(new RandomEffectAction(owner, 1));
            }
        }

        updateDescription();
    }
}