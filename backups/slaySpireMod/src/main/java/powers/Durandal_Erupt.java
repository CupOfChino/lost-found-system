package powers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;

import java.util.Arrays;
import java.util.HashSet;

public class Durandal_Erupt extends AbstractPower {

    public static final String POWER_ID = "roland:Durandal_Erupt";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    // 定义一组需要监听的卡牌ID
    private static final HashSet<String> DARK_SILENT_PAGE_CARDS = new HashSet<>(Arrays.asList(
            "Durandal_Roland",
            "OldMan_Roland",
            "Mo_Roland",
            "LangYa_Roland",
            "ALS_Roland",
            "BeechTrees_Roland",
            "LuoJi_Roland",
            "KaLiSiTa_Roland",
            "LunPan_Roland"
    ));

    public Durandal_Erupt(AbstractCreature owner, int amount) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = amount;
        this.type = PowerType.BUFF;
        this.isTurnBased = true;

        String path128 = "img/powers_Roland/Durandal_Erupt128.png";
        String path48 = "img/powers_Roland/Durandal_Erupt48.png";

        try {
            Texture img128 = ImageMaster.loadImage(path128);
            TextureAtlas.AtlasRegion region128 = new TextureAtlas.AtlasRegion(img128, 0, 0, 128, 128);
            this.region128 = region128;
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            Texture img48 = ImageMaster.loadImage(path48);
            TextureAtlas.AtlasRegion region48 = new TextureAtlas.AtlasRegion(img48, 0, 0, 48, 48);
            this.region48 = region48;
        } catch (Exception e) {
            e.printStackTrace();
        }

        updateDescription();
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + this.amount + DESCRIPTIONS[1] + DESCRIPTIONS[2];
    }

    @Override
    public void atEndOfTurn(boolean isPlayer) {
        if (isPlayer && this.amount > 0) {
            this.flash();
            this.amount -= 1;
            if (this.amount <= 0) {
                addToBot(new RemoveSpecificPowerAction(this.owner, this.owner, POWER_ID));
            }
        }
    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
        super.onUseCard(card, action);

        if (DARK_SILENT_PAGE_CARDS.contains(card.cardID)) {
            this.flash();
        }
    }
}