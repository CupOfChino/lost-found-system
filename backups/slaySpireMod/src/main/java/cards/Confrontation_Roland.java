package cards;

import actions.ConfrontationAction;
import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;
import roland.patches.AbstractCardEnum;
import powers.Durandal;

public class Confrontation_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Confrontation_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "Confrontation_Roland";
    public static final String IMG_PATH = "img/cards_Roland/Confrontation_Roland.png";

    public static final int BASEBLOCK = 7;
    public static final int UPGRADE_BLOCK = 2;

    public Confrontation_Roland() {
        super(ID, NAME, IMG_PATH, -1, DESCRIPTION, CardType.SKILL, AbstractCardEnum.Roland_COLOR, CardRarity.UNCOMMON, CardTarget.SELF);
        this.baseBlock = BASEBLOCK;
        this.block = this.baseBlock;
    }

    @Override
    public AbstractCard makeCopy() {
        return new Confrontation_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            this.upgradeBlock(UPGRADE_BLOCK);
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new ConfrontationAction(p, this.block, this.freeToPlayOnce, this.energyOnUse));
    }



}
