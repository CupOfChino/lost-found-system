package powers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import patches.CardsTagsEnum;

import java.util.HashSet;
import java.util.Set;

public class RemnantsPast extends AbstractPower {

    public static final String POWER_ID = "roland:RemnantsPast";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    public final vfx.MemoryMist mist = new vfx.MemoryMist();

    // 定义一个静态集合来存储所有带有 roland:记忆 标签的卡牌 ID
    private static final Set<String> MEMORY_CARDS = new HashSet<>();

    static {

        MEMORY_CARDS.add("MemoryWithHer_Roland");
        MEMORY_CARDS.add("LookBackDarkSlient_Roland");
        MEMORY_CARDS.add("MemoryOfPianist_Roland");
        MEMORY_CARDS.add("MemoryFinen_Roland");
        MEMORY_CARDS.add("MemoryZwei_Roland");
        MEMORY_CARDS.add("MemorySun_Roland");
        MEMORY_CARDS.add("MemoryShao_Roland");
        MEMORY_CARDS.add("MemoryDeath_Roland");
        MEMORY_CARDS.add("MemoryOlivier_Roland");
        MEMORY_CARDS.add("MemoryPurple_Roland");
        MEMORY_CARDS.add("MemoryBlue_Roland");
    }

    public RemnantsPast(AbstractCreature owner, int amount) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = amount;
        this.type = PowerType.BUFF;

        String path128 = "img/powers_Roland/RemnantsPast128.png";
        String path48 = "img/powers_Roland/RemnantsPast48.png";
        this.region128 = new TextureAtlas.AtlasRegion(new Texture(path128), 0, 0, 128, 128);
        this.region48 = new TextureAtlas.AtlasRegion(new Texture(path48), 0, 0, 48, 48);

        updateDescription();
    }

    @Override
    public void onAfterUseCard(AbstractCard card, UseCardAction action) {
        if (owner == AbstractDungeon.player && card.type == AbstractCard.CardType.SKILL) mist.part();
        if (isMemoryCard(card)) {
            flash();  // 视觉反馈
            addToBot(new DrawCardAction(owner, this.amount));  // 抽牌
        }
    }

    private static boolean isMemoryCard(AbstractCard card) {
        return MEMORY_CARDS.contains(card.cardID);
    }
    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + amount + DESCRIPTIONS[1];
    }
}