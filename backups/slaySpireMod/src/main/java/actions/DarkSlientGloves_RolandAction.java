package actions;

import basemod.BaseMod;
import cards.DarkSlientGloves_Roland;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.screens.CardRewardScreen;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndAddToDiscardEffect;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndAddToHandEffect;
import powers.DarkSlientCount;

import java.util.*;

public class DarkSlientGloves_RolandAction extends AbstractGameAction {

    private boolean retrieveCard = false;

    public DarkSlientGloves_RolandAction() {
        this.duration = Settings.ACTION_DUR_FAST;
        this.actionType = ActionType.CARD_MANIPULATION;
    }

    @Override
    public void update() {
        if (this.duration == Settings.ACTION_DUR_FAST) {
            ArrayList<AbstractCard> candidates = generateCustomCardChoices();

            AbstractDungeon.cardRewardScreen.customCombatOpen(
                    candidates,
                    CardRewardScreen.TEXT[1], // 默认标题
                    false // 是否强制返回某种类型卡片
            );

            tickDuration();
            return;
        }

        if (!retrieveCard) {
            if (AbstractDungeon.cardRewardScreen.discoveryCard != null) {
                AbstractCard selectedCard = AbstractDungeon.cardRewardScreen.discoveryCard.makeStatEquivalentCopy();
                if (selectedCard != null) {
                    selectedCard.setCostForTurn(0);

                    if (AbstractDungeon.player.hand.size() < BaseMod.MAX_HAND_SIZE) {
                        AbstractDungeon.effectList.add(new ShowCardAndAddToHandEffect(selectedCard));
                    } else {
                        // 手牌满了就加到弃牌堆
                        AbstractDungeon.effectList.add(new ShowCardAndAddToDiscardEffect(selectedCard));
                    }
                }

                AbstractDungeon.cardRewardScreen.discoveryCard = null;
                retrieveCard = true;
            }
        }

        tickDuration();
    }

    // 生成候选卡片
    private ArrayList<AbstractCard> generateCustomCardChoices() {
        // 获取玩家身上的 DarkSlientCount
        AbstractPlayer player = AbstractDungeon.player;
        boolean hasDarkSlientCount = false;

        for (AbstractPower p : player.powers) {
            if (p instanceof DarkSlientCount) {
                hasDarkSlientCount = true;
                break;
            }
        }

        //有懂一层不拿免费送，然后摸个轮盘重工、卡莉斯塔、逻辑工作室乱冲的吗
        HashSet<String> restrictedCards = new HashSet<>(Arrays.asList(
                "KaLiSiTa_Roland",
                "LunPan_Roland",
                "LuoJi_Roland",
                "Mo_Roland"
        ));

        // 获取未使用的卡
        List<String> unusedCardIds = new ArrayList<>();
        DarkSlientCount power = null;
        for (AbstractPower p : player.powers) {
            if (p instanceof DarkSlientCount) {
                power = (DarkSlientCount) p;
                break;
            }
        }

        if (power != null) {
            unusedCardIds = power.getUnusedCards();
        } else {
            unusedCardIds.addAll(Arrays.asList(DarkSlientGloves_Roland.DARK_SILENT_PAGES));
        }

        // 筛选出有效的卡牌
        ArrayList<AbstractCard> candidates = new ArrayList<>();

        // 先加入未使用的卡
        for (String cardId : unusedCardIds) {
            // 如果没有计数器且是受限卡，则跳过
            if (!hasDarkSlientCount && restrictedCards.contains(cardId)) {
                continue;
            }

            AbstractCard card = CardLibrary.getCard(cardId);
            if (card != null && !candidates.contains(card)) {
                candidates.add(card.makeCopy());
            }
        }

        // 如果未使用的卡不足3张，可以补充其他卡
        if (candidates.size() < 3) {
            List<String> allCardIds = Arrays.asList(DarkSlientGloves_Roland.DARK_SILENT_PAGES);
            for (String cardId : allCardIds) {
                if (!hasDarkSlientCount && restrictedCards.contains(cardId)) {
                    continue; // 如果没计数器跳过受限制的卡
                }

                if (!unusedCardIds.contains(cardId)) { // 已使用的卡
                    AbstractCard card = CardLibrary.getCard(cardId);
                    if (card != null && !candidates.contains(card)) {
                        candidates.add(card.makeCopy());
                        if (candidates.size() >= 3) break;
                    }
                }
            }
        }

        // 打乱顺序并限制最多 3 张
        Collections.shuffle(candidates);
        if (candidates.size() > 3) {
            candidates = new ArrayList<>(candidates.subList(0, 3));
        }

        return candidates;
    }
}