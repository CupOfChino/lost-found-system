package cards.Algaria;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;
import powers.CounterAttack;

public class OpeningCeremony_Algria extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("OpeningCeremony_Algria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/OpeningCeremony_Algria.png";
    private static final int COST = 2;
    private static final int BASE_BLOCK = 10;
    private static final int UPGRADE_BLOCK = 4;
    private static final int BASE_MAGIC = 10;
    private static final int UPGRADE_MAGIC = 4;
    public static final String ID = "OpeningCeremony_Algria";

    public OpeningCeremony_Algria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.SKILL, AbstractCardEnum.Algaria_COLOR, CardRarity.RARE, CardTarget.SELF);
        this.block = this.baseBlock = BASE_BLOCK;
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
        this.isInnate = true;
    }

    @Override
    public AbstractCard makeCopy() {
        return new OpeningCeremony_Algria();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeBlock(UPGRADE_BLOCK);
            upgradeMagicNumber(UPGRADE_MAGIC);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        for (AbstractCard c : p.hand.group) {
            if (c.cost > 0 && !c.freeToPlayOnce) {
                c.setCostForTurn(c.cost - 1);
                System.out.println("[OnSiteRetrofits] 卡牌 [" + c.name + "] 费用减 1，当前费用: " + c.costForTurn);
            }
        }
        AbstractDungeon.actionManager.addToBottom((AbstractGameAction)new GainBlockAction((AbstractCreature)p, (AbstractCreature)p, this.block));
        addToTop(new ApplyPowerAction(p, p, new CounterAttack(p, this.magicNumber)));
    }
}
