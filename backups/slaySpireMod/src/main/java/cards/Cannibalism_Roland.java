package cards;

import basemod.abstracts.CustomCard;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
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
import com.megacrit.cardcrawl.powers.WeakPower;
import roland.patches.AbstractCardEnum;
import patches.CardsTagsEnum;
import powers.Durandal;
import powers.MemoryCount;

public class Cannibalism_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Cannibalism_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "Cannibalism_Roland";
    public static final String IMG_PATH = "img/cards_Roland/Cannibalism_Roland.png";

    private static final int BASE_DAMAGE = 10;
    private static final int UPGRADE_DAMAGE = 4;

    private static final int BASE_MAGIC = 2;

    private static final int UPGRADE_MAGIC = 1;


    public Cannibalism_Roland() {
        super(ID, NAME, IMG_PATH, 1, DESCRIPTION,
                CardType.ATTACK, AbstractCardEnum.Roland_COLOR,
                CardRarity.SPECIAL, CardTarget.ENEMY);
        this.baseDamage = BASE_DAMAGE;
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
    }

    @Override
    public void use(AbstractPlayer abstractPlayer, AbstractMonster abstractMonster) {

        addToBot(new DamageAction(abstractMonster, new DamageInfo(abstractPlayer, this.damage, this.damageTypeForTurn), AbstractGameAction.AttackEffect.SLASH_HORIZONTAL));

        addToBot(new DiscardAction(abstractPlayer, abstractPlayer, abstractPlayer.hand.size(), false));

        int discardedCardsCount = abstractPlayer.hand.size();
        if (discardedCardsCount > 0) {
            addToBot(new ApplyPowerAction(abstractPlayer, abstractPlayer, new MemoryCount(abstractPlayer, discardedCardsCount * magicNumber), discardedCardsCount * magicNumber));
        }

        MemoryCount memoryCount = (MemoryCount) abstractPlayer.getPower("roland:MemoryCount");
        if (memoryCount != null && memoryCount.amount >= this.magicNumber*2) {
            int num = this.magicNumber*2;
            addToBot(new ApplyPowerAction(abstractPlayer, abstractPlayer,
                    new MemoryCount(abstractPlayer, -num), -num));
            addToBot(new DrawCardAction(abstractPlayer, this.magicNumber));
        }

    }

    @Override
    public AbstractCard makeCopy() {
        return new Cannibalism_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            this.upgradeDamage(UPGRADE_DAMAGE);
            this.upgradeMagicNumber(UPGRADE_MAGIC);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

}