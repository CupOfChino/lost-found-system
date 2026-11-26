package actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class SlashAction extends AbstractGameAction {

    private final AbstractMonster target;
    private final DamageInfo.DamageType damageType;
    private final String cardID; // 用于识别卡牌类型
    private final int damagePerHit; // 每次攻击造成的伤害

    public SlashAction(AbstractCreature source, AbstractMonster target, DamageInfo.DamageType damageType, String cardID, int damagePerHit) {
        this.source = source;
        this.target = target;
        this.damageType = damageType;
        this.cardID = cardID;
        this.damagePerHit = damagePerHit;
    }

    @Override
    public void update() {
        // 如果玩家不存在或卡组未初始化，直接结束
        if (AbstractDungeon.player == null || AbstractDungeon.player.masterDeck == null) {
            isDone = true;
            return;
        }

        AbstractPlayer player = AbstractDungeon.player;

        // 计算当前卡组中对应卡牌的数量
        int count = 0;
        for (AbstractCard c : player.masterDeck.group) {
            if (c.cardID.equals(cardID)) {
                count++;
            }
        }

        // 添加攻击动作（每张卡一次）
        for (int i = 0; i < count; i++) {
            addToTop(new DamageAction(target, new DamageInfo(player, damagePerHit, damageType)));
        }

        // 添加抽牌动作
        int draws = count / 2;
        if (draws > 0) {
            addToTop(new DrawCardAction(player, draws));
        }

        isDone = true;
    }
}