package cards;

import actions.Unquenchable_Roland_ChangeMusicScence_Action;
import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.actions.watcher.ChangeStanceAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;
import powers.Durandal;
import powers.MostPainfulMemory;


public class Unquenchable_Roland extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Unquenchable_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "Unquenchable_Roland";
    public static final String IMG_PATH = "img/cards_Roland/Unquenchable_Roland.png";
    public static final int BASE_MAGICNUM = 10;
    public static final int UPGRADE_MAGIC = 10;

    public Unquenchable_Roland() {
        super(ID, NAME, IMG_PATH, 1, DESCRIPTION, CardType.POWER, AbstractCardEnum.Roland_COLOR, CardRarity.SPECIAL, CardTarget.SELF);
        this.baseMagicNumber = BASE_MAGICNUM;
        this.magicNumber = this.baseMagicNumber;
        this.selfRetain = true;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(p, p, new Durandal(p, magicNumber), magicNumber));

        AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(p, p, new MostPainfulMemory(p, 1), 1));
        addToBot(new Unquenchable_Roland_ChangeMusicScence_Action());
        //
        // AbstractDungeon.actionManager.addToBottom(new AbstractGameAction() {
        //    @Override
        //    public void update() {
        //        AbstractDungeon.actionManager.addToTop(new ChangeStanceAction("Wrath"));
        //        isDone = true;
        //    }
        //});

    }

    @Override
    public AbstractCard makeCopy() {
        return new Unquenchable_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeMagicNumber(UPGRADE_MAGIC);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

}