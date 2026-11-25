package cards;

import actions.HundredSlaughteredAction;
import basemod.BaseMod;
import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.actions.utility.WaitAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ModHelper;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndObtainEffect;
import roland.patches.AbstractCardEnum;
import powers.Lies;

public class NotLies_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("NotLies_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "NotLies_Roland";
    public static final String IMG_PATH = "img/cards_Roland/Lies_Roland.png";

    public NotLies_Roland() {
        super(ID, NAME, IMG_PATH, 0, DESCRIPTION,
                CardType.POWER,
                AbstractCardEnum.Roland_COLOR,
                CardRarity.SPECIAL,
                CardTarget.SELF);
        this.selfRetain = true; // 添加保留词条

    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new NotLies_Roland();
    }

    @Override
    public void use(AbstractPlayer abstractPlayer, AbstractMonster abstractMonster) {
        // 移除 Lies 能力
        for (AbstractPower power : abstractPlayer.powers) {
            if (power instanceof Lies && power.ID.equals("roland:Lies")) {
                addToBot(new RemoveSpecificPowerAction(abstractPlayer, abstractPlayer, power));
                break;
            }
        }
    }

}
