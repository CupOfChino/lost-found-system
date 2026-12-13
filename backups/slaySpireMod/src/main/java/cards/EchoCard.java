package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;

/** Keep each legacy card ID and concrete type so that saved decks still load. */
public abstract class EchoCard extends CustomCard {
    protected EchoCard(String id, int cost, CardType type, CardRarity rarity, CardTarget target) {
        super(id, CardCrawlGame.languagePack.getCardStrings(id).NAME,
                "img/cards_Roland/" + id + ".png", cost, CardCrawlGame.languagePack.getCardStrings(id).DESCRIPTION,
                type, AbstractCardEnum.Roland_COLOR, rarity, target);
    }
    protected void attack(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DamageAction(m, new DamageInfo(p, damage, damageTypeForTurn), AbstractGameAction.AttackEffect.SLASH_DIAGONAL));
    }
    protected void block(AbstractPlayer p) { addToBot(new GainBlockAction(p, block)); }
    protected void refreshText() {
        String next = CardCrawlGame.languagePack.getCardStrings(cardID).UPGRADE_DESCRIPTION;
        if (next != null && !next.isEmpty()) rawDescription = next;
        initializeDescription();
    }
}
