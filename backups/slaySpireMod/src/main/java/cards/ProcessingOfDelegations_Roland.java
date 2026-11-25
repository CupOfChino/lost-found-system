package cards;

import actions.ProcessingOfDelegationsAction;
import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.vfx.GainPennyEffect;
import roland.patches.AbstractCardEnum;
import powers.DarkSlientCount;
import powers.Hunting;

public class ProcessingOfDelegations_Roland extends CustomCard {

    public static final String ID = "ProcessingOfDelegations_Roland";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String IMG_PATH = "img/cards_Roland/ProcessingOfDelegations_Roland.png";

    private static final int DAMAGE = 10;
    private static final int UPGRADE_DAMAGE = 5;

    public ProcessingOfDelegations_Roland() {
        super(ID, NAME, IMG_PATH, 1, DESCRIPTION,
                AbstractCard.CardType.ATTACK, AbstractCardEnum.Roland_COLOR,
                CardRarity.UNCOMMON, CardTarget.ENEMY);

        this.baseDamage = DAMAGE;
    }

    @Override
    public AbstractCard makeCopy() {
        return new ProcessingOfDelegations_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            this.upgradeName();
            this.upgradeDamage(UPGRADE_DAMAGE);
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        // 给目标添加 Hunting 状态
        AbstractDungeon.actionManager.addToBottom(
                new ApplyPowerAction(m, p, new Hunting(m), 1)
        );

        AbstractDungeon.actionManager.addToBottom(new ProcessingOfDelegationsAction(p, m, this.damage, 20));
    }
}
