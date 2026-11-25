package powers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.*;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.HealAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.powers.AbstractPower;

public class ThirstBlood extends AbstractPower {

    public static final String POWER_ID = "roland:ThirstBlood";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;
    private int count = 0;

    public ThirstBlood(AbstractCreature owner) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = 0;
        this.type = PowerType.BUFF;

        String path128 = "img/powers_Roland/ThirstBlood128.png";
        String path48 = "img/powers_Roland/ThirstBlood48.png";
        this.region128 = new TextureAtlas.AtlasRegion(new Texture(path128), 0, 0, 128, 128);
        this.region48 = new TextureAtlas.AtlasRegion(new Texture(path48), 0, 0, 48, 48);

        updateDescription();
    }

    @Override
    public void onInitialApplication() {
        super.onInitialApplication();
        updateDescription();
    }

    @Override
    public void atStartOfTurn() {
        if (count == 10) {
            flash();
            addToBot(new ApplyPowerAction(owner, owner, new StrengthPower(owner, 1), 1));
            //addToBot(new ApplyPowerAction(owner, owner, new LoseStrengthPower(owner, 1), 1));
        } else if (count <= 5) {
            flash();
            addToBot((AbstractGameAction)new ApplyPowerAction((AbstractCreature)owner, (AbstractCreature)owner, (AbstractPower)new StrengthPower((AbstractCreature)owner, -1), -1, true, AbstractGameAction.AttackEffect.NONE));
            //addToBot((AbstractGameAction)new ApplyPowerAction((AbstractCreature)owner, (AbstractCreature)owner, (AbstractPower)new GainStrengthPower((AbstractCreature)owner, 1), 1, true, AbstractGameAction.AttackEffect.NONE));
        }
        count = 0;
        this.amount = count;
        updateDescription();
    }


    @Override
    public void onAttack(DamageInfo info, int damageAmount, AbstractCreature target) {
        if (info.owner == this.owner && damageAmount > 0) {
            flash();
            count += 1;
            if (count > 10) {
                count = 10;
                this.amount = count;
                Blood bloodPower = (Blood) owner.getPower(Blood.POWER_ID);
                if (bloodPower != null) {
                    bloodPower.stackPower(1);
                    bloodPower.updateDescription();
                } else {
                    addToBot(new ApplyPowerAction(owner, owner, new Blood(owner, 1), 1));
                }
            } else {
                this.amount = count;

                Blood bloodPower = (Blood) owner.getPower(Blood.POWER_ID);
                if (bloodPower != null) {
                    bloodPower.stackPower(1);
                    bloodPower.updateDescription();
                } else {
                    addToBot(new ApplyPowerAction(owner, owner, new Blood(owner, 1), 1));
                }
                addToBot((AbstractGameAction)new HealAction((AbstractCreature)owner, (AbstractCreature)owner, 1));
                updateDescription();
            }
        }
    }

    @Override
    public void updateDescription() {
        if (amount == 10) {
            this.description = DESCRIPTIONS[0] + DESCRIPTIONS[1];
        } else if (amount <= 5) {
            this.description = DESCRIPTIONS[0] + DESCRIPTIONS[2];
        } else {
            this.description = DESCRIPTIONS[0] + DESCRIPTIONS[3];
        }
    }
}