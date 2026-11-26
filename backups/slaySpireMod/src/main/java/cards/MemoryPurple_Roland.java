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
import powers.MemoryCount;

public class MemoryPurple_Roland extends CustomCard implements ResourceBonus.MemoryCard {
    @Override
    public int requiredStacks() {
        return 4;
    }


    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("MemoryPurple_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "MemoryPurple_Roland";
    public static final String IMG_PATH = "img/cards_Roland/MemoryPurple_Roland.png";

    public static final int BASEDAMAGE = 4;
    public static final int BASEMAGIC = 3;
    public static final int UPGRADE_MAGIC = 2;

    public MemoryPurple_Roland() {
        super(ID, NAME, IMG_PATH, 2, DESCRIPTION,
                CardType.ATTACK, AbstractCardEnum.Roland_COLOR,
                CardRarity.UNCOMMON, CardTarget.ENEMY);
        this.tags.add(CardsTagsEnum.Memory);
        this.baseMagicNumber = BASEMAGIC;
        this.magicNumber = this.baseMagicNumber;
        this.baseDamage = BASEDAMAGE;
        this.damage = this.baseDamage;
    }

    @Override
    public AbstractCard makeCopy() {
        return new MemoryPurple_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            this.upgradeMagicNumber(UPGRADE_MAGIC);
            this.upgradeDamage(4);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer abstractPlayer, AbstractMonster abstractMonster) {
        int MemoryCountStacks = 0;
        MemoryCount power = (MemoryCount) abstractPlayer.getPower("roland:MemoryCount");
        if (power != null) {
            MemoryCountStacks = power.amount;
        }

        addToBot(new ApplyPowerAction(abstractPlayer, abstractPlayer,
                new MemoryCount(abstractPlayer, 2), 2));

        int totalDamage = this.baseDamage + (this.magicNumber * MemoryCountStacks);

        addToBot(new DamageAction(abstractMonster,
                new DamageInfo(abstractPlayer, totalDamage, DamageInfo.DamageType.NORMAL),
                AbstractGameAction.AttackEffect.SLASH_HORIZONTAL));

        if (resourceBonusReady(abstractPlayer)) {
            addToBot(new ApplyPowerAction(abstractPlayer, abstractPlayer,
                    new MemoryCount(abstractPlayer, -requiredStacks()), -requiredStacks()));
            AbstractDungeon.actionManager.addToBottom((AbstractGameAction)new GainBlockAction((AbstractCreature)abstractPlayer, (AbstractCreature)abstractPlayer, power.amount));
        }
    }
}
