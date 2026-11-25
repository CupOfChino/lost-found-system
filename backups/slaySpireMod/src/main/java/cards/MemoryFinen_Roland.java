package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import roland.patches.AbstractCardEnum;
import patches.CardsTagsEnum;
import powers.DarkSlientCount;
import powers.Durandal;
import powers.MemoryCount;

public class MemoryFinen_Roland extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("MemoryFinen_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "MemoryFinen_Roland";
    public static final String IMG_PATH = "img/cards_Roland/MemoryFinen_Roland.png";
    public static final int BASE_BLOCK = 5;
    public static final int BASE_MAGIC = 5;
    public static final int UPGRADE_MAGIC = -1;

    public MemoryFinen_Roland() {
        super(ID, NAME, IMG_PATH, 1, DESCRIPTION, CardType.SKILL, AbstractCardEnum.Roland_COLOR, CardRarity.COMMON, CardTarget.SELF);
        this.exhaust = true;
        this.baseBlock = BASE_BLOCK;
        this.tags.add(CardsTagsEnum.Memory);
        this.cardsToPreview = (AbstractCard) new ToStrong_Roland();
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
    }

    @Override
    public AbstractCard makeCopy() {
        return new MemoryFinen_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            this.upgradeMagicNumber(UPGRADE_MAGIC);
            this.exhaust = false;
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        AbstractDungeon.actionManager.addToBottom((AbstractGameAction)new GainBlockAction((AbstractCreature)p, (AbstractCreature)p, this.block));

        addToBot(new ApplyPowerAction(p, p, new MemoryCount(p, 2), 2));

        MemoryCount memoryCount = (MemoryCount) p.getPower("roland:MemoryCount");

        if (memoryCount != null && memoryCount.amount >= this.magicNumber) {
            addToBot(new ApplyPowerAction(p, p,
                    new MemoryCount(p, -this.magicNumber), -this.magicNumber));

            AbstractCard toStrong_Roland = new ToStrong_Roland();
            addToBot(new MakeTempCardInHandAction(toStrong_Roland));
        }

    }
}
