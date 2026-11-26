package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.actions.watcher.PressEndTurnButtonAction;
import com.megacrit.cardcrawl.actions.watcher.SkipEnemiesTurnAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;
import patches.CardsTagsEnum;
import powers.MemoryCount;

public class MemoryOfPianist_Roland extends CustomCard implements ResourceBonus.MemoryCard {
    @Override
    public int requiredStacks() {
        return 8;
    }

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("MemoryOfPianist_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "MemoryOfPianist_Roland";
    public static final String IMG_PATH = "img/cards_Roland/MemoryOfPianist_Roland.png";

    public MemoryOfPianist_Roland() {
        super(ID, NAME, IMG_PATH, 2, DESCRIPTION, CardType.SKILL, AbstractCardEnum.Roland_COLOR, CardRarity.RARE, CardTarget.SELF);
        this.exhaust = true;
        this.tags.add(CardsTagsEnum.Memory);
        this.cardsToPreview = (AbstractCard) new Unquenchable_Roland();
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        AbstractCard unquenchable = new Unquenchable_Roland();
        addToBot(new MakeTempCardInHandAction(unquenchable));
        addToBot(new ApplyPowerAction(p, p,
                new MemoryCount(p, 4), 4));
        if (resourceBonusReady(p)) {
            addToBot(new ApplyPowerAction(p, p,
                    new MemoryCount(p, -requiredStacks()), -requiredStacks()));
            addToBot(new PressEndTurnButtonAction());
            addToBot(new SkipEnemiesTurnAction());
        }

    }

    @Override
    public AbstractCard makeCopy() {
        return new MemoryOfPianist_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeBaseCost(1);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }
}