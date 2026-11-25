package powers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.utility.SFXAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import com.megacrit.cardcrawl.powers.WeakPower;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;
import com.megacrit.cardcrawl.vfx.combat.ShockWaveEffect;

import static com.megacrit.cardcrawl.dungeons.AbstractDungeon.player;

public class wawu extends AbstractPower {

    public static final String POWER_ID = "roland:wawu";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    private static final String IMG_PATH_128 = "img/powers_Roland/wawu128.png";
    private static final String IMG_PATH_48 = "img/powers_Roland/wawu48.png";

    public wawu(AbstractCreature owner) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = 0;
        this.type = AbstractPower.PowerType.BUFF;
        this.isTurnBased = true;


        Texture normal128 = new Texture(IMG_PATH_128);
        Texture normal48 = new Texture(IMG_PATH_48);

        this.region128 = new TextureAtlas.AtlasRegion(normal128, 0, 0, normal128.getWidth(), normal128.getHeight());
        this.region48 = new TextureAtlas.AtlasRegion(normal48, 0, 0, normal48.getWidth(), normal48.getHeight());

        updateDescription();
    }

    @Override
    public void updateDescription() {
        if (this.amount == 1) {
            this.description = DESCRIPTIONS[1];
        } else {
            this.description = DESCRIPTIONS[0];
        }
    }

    @Override
    public void atStartOfTurn() {
        flash();
        if (this.amount == 0) {
            addToBot((AbstractGameAction)new SFXAction("ATTACK_PIERCING_WAIL"));
            addToBot((AbstractGameAction)new VFXAction((AbstractCreature)player, (AbstractGameEffect)new ShockWaveEffect(player.hb.cX, player.hb.cY, Settings.GREEN_TEXT_COLOR, ShockWaveEffect.ShockWaveType.CHAOTIC), 0.3F));
            for (AbstractMonster mo : (AbstractDungeon.getCurrRoom()).monsters.monsters) {
                addToBot((AbstractGameAction) new ApplyPowerAction((AbstractCreature) mo, (AbstractCreature) AbstractDungeon.player, (AbstractPower) new VulnerablePower((AbstractCreature) mo, 1, false), 1, true));
            }
            this.amount = 1;
        } else {
            this.amount = 0;
        }
        updateDescription();
    }
}
