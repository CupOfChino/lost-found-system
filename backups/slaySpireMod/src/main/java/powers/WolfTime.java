package powers;

import basemod.BaseMod;
import cards.Algaria.Beaten_Algaria;
import cards.Algaria.Overdrive_Algaria;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;

import java.util.Arrays;
import java.util.HashSet;

public class WolfTime extends AbstractPower {

    public static final String POWER_ID = "roland:WolfTime";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    private int count = 0;

    public WolfTime(AbstractCreature owner) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = 0;
        this.type = PowerType.BUFF;

        String path128 = "img/powers_Roland/WolfTime128.png";
        String path48 = "img/powers_Roland/WolfTime48.png";
        this.region128 = new TextureAtlas.AtlasRegion(new Texture(path128), 0, 0, 128, 128);
        this.region48 = new TextureAtlas.AtlasRegion(new Texture(path48), 0, 0, 48, 48);

        updateDescription();
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + this.count + DESCRIPTIONS[1];
    }

    public void incrementCount() {
        count += 1;
        this.amount = count;

        if (this.amount % 3 == 0) {
            AbstractCard overdrive = new Overdrive_Algaria();
            if (AbstractDungeon.player.hand.size() < BaseMod.MAX_HAND_SIZE) {
                AbstractDungeon.actionManager.addToBottom(
                        new MakeTempCardInHandAction(overdrive)
                );
            }
        }

        if (this.count >= 10) {
            AbstractCard beaten = new Beaten_Algaria();
            if (AbstractDungeon.player.hand.size() < BaseMod.MAX_HAND_SIZE) {
                AbstractDungeon.actionManager.addToBottom(
                        new MakeTempCardInHandAction(beaten)
                );
            }
            count = 0;
        }

        updateDescription();
    }
}