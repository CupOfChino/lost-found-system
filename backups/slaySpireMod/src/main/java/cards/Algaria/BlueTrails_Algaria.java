package cards.Algaria;

import patches.BlueResonance;
import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;

public class BlueTrails_Algaria extends CustomCard implements BlueResonance.BonusDamage {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("BlueTrails_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/BlueTrails.png";
    private static final int COST = 3;
    private static final int ATTACK_DMG = 6;
    private static final int UPGRADE_PLUS_DMG = 1;

    public static final int BASE_MAGIC = 2;
    public static final int UPGRADE_MAGIC = 1;
    public static final String ID = "BlueTrails_Algaria";
    public BlueTrails_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.ATTACK, AbstractCardEnum.Algaria_COLOR, CardRarity.RARE, CardTarget.ENEMY);
        this.baseDamage = ATTACK_DMG;
        this.damage = this.baseDamage;
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
    }

    @Override
    public AbstractCard makeCopy() {
        return new BlueTrails_Algaria();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeDamage(UPGRADE_PLUS_DMG);
            upgradeMagicNumber(UPGRADE_MAGIC);
        }
    }

    @Override
    public int resonanceBonusDamage() {
        return 8;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        int hitDamage = damage + (BlueResonance.triggered(this) ? resonanceBonusDamage() : 0);
        for (int i = 0; i < this.magicNumber; i++){
            AbstractDungeon.actionManager.addToBottom(new DamageAction(
                    m,
                    new DamageInfo(p, hitDamage, this.damageTypeForTurn),
                    AbstractGameAction.AttackEffect.SLASH_HORIZONTAL
            ));
        }
    }


}
