package cards.Algaria;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import roland.patches.AbstractCardEnum;
import powers.ContractFree;
import powers.WolfTime;

import java.util.ArrayList;

public class WolfTime_Algaira extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("WolfTime_Algaira");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/WolfTime_Algaira.png";
    private static final int COST = 3;
    public static final String ID = "WolfTime_Algaira";
    public WolfTime_Algaira() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.POWER, AbstractCardEnum.Algaria_COLOR, CardRarity.RARE, CardTarget.SELF);
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeBaseCost(2);
            initializeDescription();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new WolfTime_Algaira();
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        replaceCardsInGroup(p.hand);
        replaceCardsInGroup(p.drawPile);
        replaceCardsInGroup(p.discardPile);

        // 添加新卡牌到手牌
        for (int i = 0; i < 2; i++) {
            addToBot(new MakeTempCardInHandAction(new Kicks_Algaria()));
            addToBot(new MakeTempCardInHandAction(new Punch_Algaria()));
        }

        // 添加状态
        addToBot(new ApplyPowerAction(p, p, new WolfTime(p)));
    }
    private void replaceCardsInGroup(CardGroup group) {
        if (group == null || group.group == null || group.group.isEmpty()) return;

        ArrayList<AbstractCard> toReplace = new ArrayList<>();
        for (AbstractCard card : group.group) {
            if (card.hasTag(AbstractCard.CardTags.STARTER_STRIKE) ||
                    card.hasTag(AbstractCard.CardTags.STARTER_DEFEND)) {
                toReplace.add(card);
            }
        }

        for (AbstractCard card : toReplace) {
            group.removeCard(card);
            if (card.hasTag(AbstractCard.CardTags.STARTER_STRIKE)) {
                group.addToTop(new Punch_Algaria());
            } else if (card.hasTag(AbstractCard.CardTags.STARTER_DEFEND)) {
                group.addToTop(new Kicks_Algaria());
            }
        }
    }
}
