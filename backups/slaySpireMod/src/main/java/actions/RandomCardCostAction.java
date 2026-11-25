package actions;

import basemod.cardmods.EtherealMod;
import basemod.cardmods.ExhaustMod;
import basemod.cardmods.RetainMod;
import basemod.helpers.CardModifierManager;
import cards.NotLies_Roland;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardBrieflyEffect;

import java.util.ArrayList;
import java.util.List;

public class RandomCardCostAction extends AbstractGameAction {

    @Override
    public void update() {
        List<AbstractCard> cardsToFlash = new ArrayList<>();
        List<AbstractCard> upgradeCandidates = new ArrayList<>();
        List<AbstractCard> cardsToRemove = new ArrayList<>();
        List<AbstractCard> cardsToAddTop = new ArrayList<>();

        for (AbstractCard c : AbstractDungeon.player.hand.group) {
            if (c.cardID.equals(NotLies_Roland.ID)) {
                continue;
            }

            if (MathUtils.randomBoolean(0.5f)) {
                upgradeCandidates.add(c);
            }
        }

        //处理这些候选卡牌的升级或替换
        for (AbstractCard c : upgradeCandidates) {
            if (c.upgraded) {
                // 已升级替换为未升级版本
                AbstractCard unUpgradedVersion = CardLibrary.getCard(c.cardID).makeCopy();

                while (unUpgradedVersion.upgraded) {
                    unUpgradedVersion = CardLibrary.getCard(c.cardID).makeCopy();
                }

                unUpgradedVersion.initializeDescription();
                cardsToRemove.add(c);
                cardsToAddTop.add(unUpgradedVersion);
                cardsToFlash.add(unUpgradedVersion);
            } else {
                // 未升级升级
                c.upgrade();
                c.initializeDescription();
            }
        }

        //统一执行升级/替换操作
        for (AbstractCard c : cardsToRemove) {
            AbstractDungeon.player.hand.removeCard(c);
        }

        for (AbstractCard c : cardsToAddTop) {
            AbstractDungeon.player.hand.addToTop(c);
        }

        cardsToRemove.clear();
        cardsToAddTop.clear();
        upgradeCandidates.clear();

        //对当前手牌进行费用随机化标签切换
        for (AbstractCard c : AbstractDungeon.player.hand.group) {
            if (c.cardID.equals(NotLies_Roland.ID)) {
                continue;
            }

            int newCost = AbstractDungeon.cardRandomRng.random(3);
            if (c.cost != newCost) {
                c.cost = newCost;
                c.costForTurn = c.cost;
                c.isCostModified = true;
            }

            if (MathUtils.randomBoolean(0.25f)) {
                int effect = AbstractDungeon.cardRandomRng.random(2);

                switch (effect) {
                    case 0:
                        if (c.exhaust = true) {
                            CardModifierManager.addModifier(c, new ExhaustMod());
                        } else {
                            CardModifierManager.removeModifiersById(c, ExhaustMod.ID, false);
                        }
                        break;
                    case 1:
                        if (c.isEthereal = true) {
                            CardModifierManager.addModifier(c, new EtherealMod());
                        } else {
                            CardModifierManager.removeModifiersById(c, EtherealMod.ID, false);
                        }
                        break;
                    case 2:
                        if (c.selfRetain = true) {
                            CardModifierManager.addModifier(c, new RetainMod());
                        } else {
                            CardModifierManager.removeModifiersById(c, RetainMod.ID, false);
                        }
                        break;
                }

                c.initializeDescription();
            }
        }

        this.isDone = true;
    }
}