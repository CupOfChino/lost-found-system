package cards;

import com.megacrit.cardcrawl.actions.common.ReducePowerAction;

import com.megacrit.cardcrawl.actions.AbstractGameAction;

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
import powers.Durandal;
import powers.MemoryCount;

public class DecisiveBattle_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("DecisiveBattle_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "DecisiveBattle_Roland";
    public static final String IMG_PATH = "img/cards_Roland/DecisiveBattle_Roland.png";
    public static final int BASE_DAMAGE = 7;
    public static final int UPGRADE_DAMAGE = 3;

    public static final int BASEMAGIC = 1;
    public static final int UPGRADE_MAGIC = 1;


    public DecisiveBattle_Roland() {
        super(ID, NAME, IMG_PATH, 1, DESCRIPTION, CardType.ATTACK, AbstractCardEnum.Roland_COLOR, CardRarity.UNCOMMON, CardTarget.ENEMY);
        this.magicNumber = this.baseMagicNumber = BASEMAGIC;
        this.damage = this.baseDamage = BASE_DAMAGE;
    }

    @Override
    public AbstractCard makeCopy() {
        return new DecisiveBattle_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            rawDescription = UPGRADE_DESCRIPTION;
            upgradeDamage(UPGRADE_DAMAGE);
            upgradeMagicNumber(UPGRADE_MAGIC);
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DamageAction(m, new DamageInfo(p, damage, DamageInfo.DamageType.NORMAL)));
        addToBot(new ApplyPowerAction(p, p, new MemoryCount(p, 6), 6));
        addToBot(new AbstractGameAction() {
            @Override
            public void update() {
                MemoryCount memory = (MemoryCount) p.getPower(MemoryCount.POWER_ID);
                if (memory != null && memory.amount > 0) {
                    int consumed = (memory.amount + 1) / 2;
                    int gain = upgraded ? consumed : consumed / 2;
                    if (gain > 0) addToTop(new ApplyPowerAction(p, p, new Durandal(p, gain), gain));
                    addToTop(new ReducePowerAction(p, p, memory, consumed));
                }
                isDone = true;
            }
        });
    }
}
