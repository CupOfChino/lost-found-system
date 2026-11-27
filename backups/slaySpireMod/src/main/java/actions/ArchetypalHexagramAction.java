package actions;

import basemod.BaseMod;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.screens.CardRewardScreen;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndAddToDiscardEffect;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndAddToHandEffect;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;

public class ArchetypalHexagramAction extends AbstractGameAction {

    private boolean opened;
    private final HashSet<String> selectedCards;

    public ArchetypalHexagramAction(HashSet<String> selectedCards) {
        this.selectedCards = selectedCards;
        this.duration = Settings.ACTION_DUR_FAST;
        this.actionType = ActionType.CARD_MANIPULATION;
    }

    @Override
    public void update() {
        if (!opened) {
            opened = true;
            AbstractDungeon.cardRewardScreen.discoveryCard = null;
            AbstractDungeon.cardRewardScreen.customCombatOpen(generateCustomCardChoices(), CardRewardScreen.TEXT[1], false);
            return;
        }
        AbstractCard choice = AbstractDungeon.cardRewardScreen.discoveryCard;
        if (choice != null) {
            AbstractCard card = choice.makeStatEquivalentCopy();
            card.setCostForTurn(0);
            if (AbstractDungeon.player.hand.size() < BaseMod.MAX_HAND_SIZE) {
                AbstractDungeon.effectList.add(new ShowCardAndAddToHandEffect(card));
            } else {
                AbstractDungeon.effectList.add(new ShowCardAndAddToDiscardEffect(card));
            }
            selectedCards.add(card.cardID);
            AbstractDungeon.cardRewardScreen.discoveryCard = null;
        }
        isDone = true;
    }

    // 生成候选卡片
    private ArrayList<AbstractCard> generateCustomCardChoices() {
        ArrayList<AbstractCard> candidates = new ArrayList<>();
        String[] cardIds = {"Geon_Roland", "Gon_Roland", "Gam_Roland", "Ri_Roland"};

        for (String cardId : cardIds) {
            if (!selectedCards.contains(cardId)) { // 只添加尚未被选择的卡牌
                AbstractCard card = CardLibrary.getCard(cardId);
                if (card != null) {
                    candidates.add(card.makeCopy());
                }
            }
        }

        Collections.shuffle(candidates);
        return candidates;
    }
}