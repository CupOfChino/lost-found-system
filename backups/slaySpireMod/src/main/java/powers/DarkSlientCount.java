package powers;

import actions.UpdateDarkSlientCountDescriptionAction;
import cards.Furious_Roland;
import com.badlogic.gdx.graphics.Texture;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;

import java.util.*;

public class DarkSlientCount extends AbstractPower {
    public static final String POWER_ID = "roland:DarkSlientCount";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    private Map<String, Integer> cardUsageMap = new HashMap<>();
    private int count = 0;

    private static final Map<String, Map<Settings.GameLanguage, String>> CARD_NAME_MAP = new HashMap<>();

    static {
        // Durandal_Roland
        Map<Settings.GameLanguage, String> DurandalMap = new HashMap<>();
        DurandalMap.put(Settings.GameLanguage.ZHS, "杜兰达尔");
        DurandalMap.put(Settings.GameLanguage.ENG, "Durandal");
        CARD_NAME_MAP.put("Durandal_Roland", DurandalMap);

        // OldMan_Roland
        Map<Settings.GameLanguage, String> OldManMap = new HashMap<>();
        OldManMap.put(Settings.GameLanguage.ZHS, "老男孩工坊");
        OldManMap.put(Settings.GameLanguage.ENG, "Old Boys Workshop");
        CARD_NAME_MAP.put("OldMan_Roland", OldManMap);

        // Mo_Roland
        Map<Settings.GameLanguage, String> MoMap = new HashMap<>();
        MoMap.put(Settings.GameLanguage.ZHS, "墨工坊");
        MoMap.put(Settings.GameLanguage.ENG, "Mook Workshop");
        CARD_NAME_MAP.put("Mo_Roland", MoMap);

        // LangYa_Roland
        Map<Settings.GameLanguage, String> LangYaMap = new HashMap<>();
        LangYaMap.put(Settings.GameLanguage.ZHS, "琅琊工坊");
        LangYaMap.put(Settings.GameLanguage.ENG, "Ranga Workshop");
        CARD_NAME_MAP.put("LangYa_Roland", LangYaMap);

        // ALS_Roland
        Map<Settings.GameLanguage, String> ALSMap = new HashMap<>();
        ALSMap.put(Settings.GameLanguage.ZHS, "阿拉斯工坊");
        ALSMap.put(Settings.GameLanguage.ENG, "Allas Workshop");
        CARD_NAME_MAP.put("ALS_Roland", ALSMap);

        // BeechTrees_Roland
        Map<Settings.GameLanguage, String> BeechTreesMap = new HashMap<>();
        BeechTreesMap.put(Settings.GameLanguage.ZHS, "榉树工坊");
        BeechTreesMap.put(Settings.GameLanguage.ENG, "Zelkova Workshop");
        CARD_NAME_MAP.put("BeechTrees_Roland", BeechTreesMap);

        // LuoJi_Roland
        Map<Settings.GameLanguage, String> LuoJiMap = new HashMap<>();
        LuoJiMap.put(Settings.GameLanguage.ZHS, "逻辑工作室");
        LuoJiMap.put(Settings.GameLanguage.ENG, "Atelier Logic");
        CARD_NAME_MAP.put("LuoJi_Roland", LuoJiMap);

        // KaLiSiTa_Roland
        Map<Settings.GameLanguage, String> KaLiSiTaMap = new HashMap<>();
        KaLiSiTaMap.put(Settings.GameLanguage.ZHS, "卡莉斯塔工作室");
        KaLiSiTaMap.put(Settings.GameLanguage.ENG, "Crystal Atelier");
        CARD_NAME_MAP.put("KaLiSiTa_Roland", KaLiSiTaMap);

        // LunPan_Roland
        Map<Settings.GameLanguage, String> LunPanMap = new HashMap<>();
        LunPanMap.put(Settings.GameLanguage.ZHS, "轮盘重工");
        LunPanMap.put(Settings.GameLanguage.ENG, "Wheels Industry");
        CARD_NAME_MAP.put("LunPan_Roland", LunPanMap);
    }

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

    public DarkSlientCount(AbstractCreature owner) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.type = PowerType.BUFF;
        this.isTurnBased = false;
        this.amount = this.count;
        updateDescription();

        Texture texture128 = new Texture("img/powers_Roland/DarkSlientCount128.png");
        Texture texture48 = new Texture("img/powers_Roland/DarkSlientCount48.png");
        this.region128 = new com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion(texture128, 0, 0, texture128.getWidth(), texture128.getHeight());
        this.region48 = new com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion(texture48, 0, 0, texture48.getWidth(), texture48.getHeight());

        for (String cardId : DARK_SILENT_PAGE_CARDS) {
            cardUsageMap.put(cardId, 0);
        }
    }

    public static boolean isWorkshopPage(String cardId) {
        return DARK_SILENT_PAGE_CARDS.contains(cardId);
    }

    public static boolean isUnplayedPage(AbstractCreature owner, String cardId) {
        if (!isWorkshopPage(cardId)) return false;
        DarkSlientCount counter = (DarkSlientCount) owner.getPower(POWER_ID);
        return counter == null || counter.cardUsageMap.get(cardId) == 0;
    }

    public ArrayList<String> getUnusedCards() {
        ArrayList<String> unusedCards = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : cardUsageMap.entrySet()) {
            if (entry.getValue() == 0) {
                unusedCards.add(entry.getKey());
            }
        }
        return unusedCards;
    }

    public void onUseCard(AbstractCard card, AbstractGameAction action) {
        if (card == null || !cardUsageMap.containsKey(card.cardID)) return;

        if (cardUsageMap.get(card.cardID) == 0) {
            cardUsageMap.put(card.cardID, 1);
            count++;
            this.amount = this.count;
            if (count == 9) {
                readyFurioso();
            }

            flash();
            updateDescription();
            AbstractDungeon.actionManager.addToBottom(new UpdateDarkSlientCountDescriptionAction(this));
        }
    }

    public void addPage(String cardId) {
        if (DARK_SILENT_PAGE_CARDS.contains(cardId) && cardUsageMap.get(cardId) == 0) {
            cardUsageMap.put(cardId, 1);
            count++;
            this.amount = this.count;
            if (count == 9) {
                readyFurioso();
            }
            updateDescription();
            AbstractDungeon.actionManager.addToBottom(new UpdateDarkSlientCountDescriptionAction(this));
        }
    }

    private void readyFurioso() {
        characters.Roland.wearMaskForCombat(owner);
        AbstractDungeon.actionManager.addToBottom(new MakeTempCardInHandAction(new Furious_Roland()));
        resetCounter();
    }

    private void resetCounter() {
        for (String cardId : DARK_SILENT_PAGE_CARDS) {
            cardUsageMap.put(cardId, 0);
        }
        count = 0;
        this.amount = 0;
    }

    @Override
    public void updateDescription() {
        ArrayList<String> unusedCards = getUnusedCards();
        StringBuilder descriptionBuilder = new StringBuilder();

        // 第一部分：已使用的数量
        descriptionBuilder.append(DESCRIPTIONS[0] + this.amount);
        descriptionBuilder.append(DESCRIPTIONS[1]);
        descriptionBuilder.append(DESCRIPTIONS[2]);

        if (!unusedCards.isEmpty()) {
            descriptionBuilder.append(DESCRIPTIONS[3]);

            for (String cardId : unusedCards) {
                String cardName = getCardNameById(cardId);
                descriptionBuilder.append(cardName).append(", ");
            }

            if (descriptionBuilder.length() > 2 && descriptionBuilder.substring(descriptionBuilder.length() - 2).equals(", ")) {
                descriptionBuilder.delete(descriptionBuilder.length() - 2, descriptionBuilder.length());
            }
        }

        // 更新描述
        this.description = descriptionBuilder.toString();
    }

    public int getCount() {
        return this.count;
    }

    private String getCardNameById(String cardId) {
        Map<Settings.GameLanguage, String> nameMap = CARD_NAME_MAP.get(cardId);
        if (nameMap == null) {
            return cardId;
        }

        // 获取当前语言，如果没有对应语言的翻译，默认返回英文
        return nameMap.getOrDefault(Settings.language, nameMap.get(Settings.GameLanguage.ENG));
    }
}
