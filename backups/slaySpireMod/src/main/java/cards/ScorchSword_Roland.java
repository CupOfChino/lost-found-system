package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;
import powers.Fire;

public class ScorchSword_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("ScorchSword_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "ScorchSword_Roland";
    public static final String IMG_PATH = "img/cards_Roland/ScorchSword_Roland.png";

    private static final int COST = 1;
    private static final int LAYER_AMOUNT = 7;
    private static final int UPGRADE_LAYER_AMOUNT = 2;

    public ScorchSword_Roland() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION,
                CardType.ATTACK,
                AbstractCardEnum.Roland_COLOR,
                AbstractCard.CardRarity.COMMON,
                CardTarget.ENEMY);
        this.baseDamage = 5;
        this.magicNumber = this.baseMagicNumber = LAYER_AMOUNT;
    }

    @Override
    public AbstractCard makeCopy() {
        return new ScorchSword_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            this.rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
            upgradeMagicNumber(UPGRADE_LAYER_AMOUNT);
            upgradeDamage(2);
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        this.addToBot(new DamageAction(m, new DamageInfo(p, this.damage, DamageInfo.DamageType.NORMAL)));

        // 给敌人添加Fire
        this.addToBot(new ApplyPowerAction(
                m,
                p,
                new Fire(m, p, this.magicNumber),
                this.magicNumber
        ));
    }
}
