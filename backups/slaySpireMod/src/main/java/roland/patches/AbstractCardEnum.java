package roland.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpireEnum;
import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * 备注: 创建一个标签，将角色的卡牌颜色标记为Roland_COLOR
 */
public class AbstractCardEnum {
    @SpireEnum
    public static AbstractCard.CardColor Roland_COLOR;

    @SpireEnum
    public static AbstractCard.CardColor Algaria_COLOR;
}