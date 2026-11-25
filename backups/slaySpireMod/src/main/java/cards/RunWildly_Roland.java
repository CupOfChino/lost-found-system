package cards;

import actions.RunWildlyAction;
import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;
import roland.patches.AbstractCardEnum;
import powers.Durandal;

public class RunWildly_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("RunWildly_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "RunWildly_Roland";
    public static final String IMG_PATH = "img/cards_Roland/RunWildly_Roland.png";

    private static final int BASE_DAMAGE = 5;
    private static final int BASE_MAGIC = 1;
    private static final int UPGRADE_DAMAGE = 3;

    public RunWildly_Roland() {
        super(ID, NAME, IMG_PATH, -1, DESCRIPTION, CardType.ATTACK, AbstractCardEnum.Roland_COLOR, CardRarity.UNCOMMON, CardTarget.ALL_ENEMY);
        this.baseDamage = BASE_DAMAGE;
        this.baseMagicNumber = BASE_MAGIC;
        this.magicNumber = this.baseMagicNumber;
        this.isMultiDamage = true;
    }

    @Override
    public AbstractCard makeCopy() {
        return new RunWildly_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            this.upgradeDamage(UPGRADE_DAMAGE);
            this.upgradeMagicNumber(1);
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        int effect = EnergyPanel.totalCount;
        if (this.upgraded) {
            effect += 1;
        }

        addToBot(new RunWildlyAction(p, this.multiDamage, this.damageTypeForTurn,
                this.freeToPlayOnce, this.energyOnUse, this.magicNumber));
    }

    @Override
    public void calculateCardDamage(AbstractMonster mo) {
        super.calculateCardDamage(mo);
        this.multiDamage = new int[AbstractDungeon.getMonsters().monsters.size()];
        for (int i = 0; i < this.multiDamage.length; i++) {
            this.multiDamage[i] = this.damage;
        }
    }
}