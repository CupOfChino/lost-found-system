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
        super(ID, NAME, IMG_PATH, 3, DESCRIPTION,
                CardType.ATTACK,
                AbstractCardEnum.Roland_COLOR,
                CardRarity.COMMON,
                CardTarget.ENEMY);

    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeBaseCost(2);
        }
    }
    @Override
    public void applyPowers(){
        super.applyPowers();
        int count = 0;
        count = (AbstractDungeon.player.maxHealth - AbstractDungeon.player.currentHealth)*2;
        this.rawDescription = cardStrings.DESCRIPTION;
        this.rawDescription += cardStrings.EXTENDED_DESCRIPTION[0] + count;
        this.rawDescription += cardStrings.EXTENDED_DESCRIPTION[1];
        initializeDescription();
    }

    @Override
    public AbstractCard makeCopy() {
        return new Indomitable_Roland();
    }

    @Override
    public void use(AbstractPlayer abstractPlayer, AbstractMonster abstractMonster) {
        if (abstractPlayer == null || abstractMonster == null) return;

        // 计算已损失的生命值
        int lostHealth = abstractPlayer.maxHealth - abstractPlayer.currentHealth;

        // 双倍伤害
        int damageAmount = lostHealth * 2;

        // 创建伤害信息
        DamageInfo info = new DamageInfo(abstractPlayer, damageAmount, this.damageTypeForTurn);

        addToBot(new DamageAction(abstractMonster, info, AbstractGameAction.AttackEffect.BLUNT_LIGHT));
    }

}