package cards;

import actions.LookBackDarkSlientAction;
import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import roland.patches.AbstractCardEnum;
import patches.CardsTagsEnum;
import powers.CounterAttack;
import powers.Durandal;
import powers.MemoryCount;
import vfx.LBDarkSlientEffect;

public class LookBackDarkSlient_Roland extends CustomCard {

    public static final String ID = "LookBackDarkSlient_Roland";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/LookBackDarkSlient_Roland.png";

    private static final int COST = 1;
    private static final int DAMAGE = 9;

    public LookBackDarkSlient_Roland() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION,
                CardType.ATTACK,
                AbstractCardEnum.Roland_COLOR,
                CardRarity.SPECIAL,
                CardTarget.ENEMY);

        this.baseDamage = DAMAGE;
        this.selfRetain = true; // 使用后保留在手牌
        this.shuffleBackIntoDrawPile = true; // 使用后自动放回抽牌堆
        this.baseMagicNumber = this.magicNumber = 1;
        this.damage = this.baseDamage;
        this.tags.add(CardsTagsEnum.Memory);
    }

    public void use(AbstractPlayer p, AbstractMonster m) {
        int damageAmount = this.damage;
        addToBot(new LookBackDarkSlientAction(this, m, new DamageInfo(p, damageAmount, DamageInfo.DamageType.NORMAL), AbstractGameAction.AttackEffect.SLASH_VERTICAL, this.upgraded));
    }

    public void applyPowers() {
        super.applyPowers();
        int count = 0;
        for (AbstractCard c : AbstractDungeon.actionManager.cardsPlayedThisCombat) {
            if (ID.equals(c.cardID))
                count++;
        }
        this.rawDescription = upgraded ? cardStrings.UPGRADE_DESCRIPTION : DESCRIPTION;
        this.rawDescription += cardStrings.EXTENDED_DESCRIPTION[0] + count;
        this.rawDescription += cardStrings.EXTENDED_DESCRIPTION[1];
        initializeDescription();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            this.upgradeMagicNumber(1);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new LookBackDarkSlient_Roland();
    }
}