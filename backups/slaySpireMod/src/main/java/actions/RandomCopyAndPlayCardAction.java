package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardQueueItem;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import powers.DarkSlientCount;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;

public class RandomCopyAndPlayCardAction extends AbstractGameAction {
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

    public RandomCopyAndPlayCardAction(AbstractCreature target, int amount) {
        this.target = target;
        this.amount = amount;
    }

    @Override
    public void update() {
        DarkSlientCount darkSlientCount = null;
        for (AbstractPower power : AbstractDungeon.player.powers) {
            if (power instanceof DarkSlientCount && power.ID.equals("roland:DarkSlientCount")) {
                darkSlientCount = (DarkSlientCount) power;
                break;
            }
        }

        if (darkSlientCount != null) {
            ArrayList<String> unusedCards = darkSlientCount.getUnusedCards();
            if (!unusedCards.isEmpty()) {
                String randomCardId = unusedCards.get(AbstractDungeon.cardRandomRng.random(unusedCards.size() - 1));

                //
                //AbstractCard copyForDiscard = CardLibrary.getCopy(randomCardId);
                //AbstractDungeon.player.discardPile.addToTop(copyForDiscard);

                AbstractCard cardToPlay = CardLibrary.getCopy(randomCardId);
                cardToPlay.freeToPlayOnce = true;

                // 设置卡牌初始位置
                cardToPlay.current_x = Settings.WIDTH / 2F;
                cardToPlay.current_y = Settings.HEIGHT / 10F;
                cardToPlay.target_x = Settings.WIDTH / 2F - 300F * Settings.scale;
                cardToPlay.target_y = Settings.HEIGHT / 2F;

                // 获取敌人目标
                AbstractMonster m = null;
                for (AbstractMonster monster : AbstractDungeon.getCurrRoom().monsters.monsters) {
                    if (!monster.isDead && !monster.isDying) {
                        m = monster;
                        break;
                    }
                }

                // 计算伤害
                if (m != null) {
                    cardToPlay.calculateCardDamage(m);
                }

                // 添加到 limbo 和卡牌队列
                AbstractDungeon.player.limbo.addToBottom(cardToPlay);
                CardQueueItem item = new CardQueueItem(cardToPlay, m, 0, true, true);
                AbstractDungeon.actionManager.addCardQueueItem(item, true);

                // 尝试从 limbo 中移除刚打出的卡牌（基于 cardID 匹配）
                boolean removed = false;
                for (Iterator<AbstractCard> iter = AbstractDungeon.player.limbo.group.iterator(); iter.hasNext();) {
                    AbstractCard c = iter.next();
                    if (c.cardID.equals(cardToPlay.cardID)) {
                        iter.remove();
                        removed = true;
                        break;
                    }
                }

                if (!removed) {
                    System.out.println("未能从 limbo 中移除卡牌: " + cardToPlay.cardID);
                }
            }
        } else {
            // 如果没有计数器，则先添加
            AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player, new DarkSlientCount(AbstractDungeon.player)));

            String randomCardId = DARK_SILENT_PAGE_CARDS.toArray(new String[0])[AbstractDungeon.cardRandomRng.random(DARK_SILENT_PAGE_CARDS.size() - 1)];

            //AbstractCard copyForDiscard = CardLibrary.getCopy(randomCardId);
            //AbstractDungeon.player.discardPile.addToTop(copyForDiscard);


            AbstractCard cardToPlay = CardLibrary.getCopy(randomCardId);
            cardToPlay.freeToPlayOnce = true;

            cardToPlay.current_x = Settings.WIDTH / 2F;
            cardToPlay.current_y = Settings.HEIGHT / 10F;
            cardToPlay.target_x = Settings.WIDTH / 2F - 300F * Settings.scale;
            cardToPlay.target_y = Settings.HEIGHT / 2F;

            AbstractMonster m = null;
            for (AbstractMonster monster : AbstractDungeon.getCurrRoom().monsters.monsters) {
                if (!monster.isDead && !monster.isDying) {
                    m = monster;
                    break;
                }
            }

            if (m != null) {
                cardToPlay.calculateCardDamage(m);
            }

            AbstractDungeon.player.limbo.addToBottom(cardToPlay);

            CardQueueItem item = new CardQueueItem(cardToPlay, m, 0, true, true);
            AbstractDungeon.actionManager.addCardQueueItem(item, true);

            boolean removed = false;
            for (Iterator<AbstractCard> iter = AbstractDungeon.player.limbo.group.iterator(); iter.hasNext();) {
                AbstractCard c = iter.next();
                if (c.cardID.equals(cardToPlay.cardID)) {
                    iter.remove();
                    removed = true;
                    break;
                }
            }

            if (!removed) {
                System.out.println("未能从 limbo 中移除卡牌: " + cardToPlay.cardID);
            }
        }

        isDone = true;
    }
}