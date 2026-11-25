package roland.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpireEnum;
import com.megacrit.cardcrawl.helpers.CardLibrary;
/**
 * 备注: 将角色定义的卡牌颜色Roland_COLOR注册到CardLibrary
 */
public class LibraryTypeEnum {
    @SpireEnum
    public static CardLibrary.LibraryType Roland_COLOR;

    @SpireEnum
    public static CardLibrary.LibraryType Algaria_COLOR;
}