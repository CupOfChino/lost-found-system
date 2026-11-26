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

import java.util.ArrayList;

public class Indomitable_Roland extends CustomCard {

    public static final String ID = "Indomitable_Roland";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/Indomitable_Roland.png";

    public Indomitable_Roland() {
        super(ID, NAME, IMG_PATH, 2, DESCRIPTION,
                CardType.ATTACK,
                AbstractCardEnum.Roland_COLOR,
                CardRarity.COMMON,
                CardTarget.ENEMY);

    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }
    private int damageFromMissingHp(AbstractPlayer player) {
        int missing = Math.max(0, player.maxHealth - player.currentHealth);
        return upgraded ? missing + missing / 2 : missing;
    }

    @Override
    public void applyPowers() {
        super.applyPowers();
        rawDescription = upgraded ? UPGRADE_DESCRIPTION : DESCRIPTION;
        if (AbstractDungeon.player != null) {
            rawDescription += cardStrings.EXTENDED_DESCRIPTION[0] + damageFromMissingHp(AbstractDungeon.player)
                    + cardStrings.EXTENDED_DESCRIPTION[1];
        }
        initializeDescription();
    }

    @Override
    public AbstractCard makeCopy() {
        return new Indomitable_Roland();
    }

    @Override
    public void use(AbstractPlayer abstractPlayer, AbstractMonster abstractMonster) {
        if (abstractPlayer == null || abstractMonster == null) return;

        DamageInfo info = new DamageInfo(abstractPlayer, damageFromMissingHp(abstractPlayer), damageTypeForTurn);
        addToBot(new DamageAction(abstractMonster, info, AbstractGameAction.AttackEffect.BLUNT_LIGHT));
    }

}