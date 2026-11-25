package cards.Algaria;

import actions.FeedActionWithIngredients;
import basemod.abstracts.CustomCard;
import com.badlogic.gdx.graphics.Color;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.vfx.combat.BiteEffect;
import roland.patches.AbstractCardEnum;

public class CookingPreparation_4_Algaria extends CustomCard {

    private static final String ID = "CookingPreparation_4_Algaria";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    private static final String IMG_PATH = "img/cards_Roland/cards_Algaria/CookingPreparation_4_Algaria.png";
    private static final int BASE_DAMAGE = 12;
    private static final int UPGRADE_DAMAGE = 2;
    private static final int COST = 1;

    public CookingPreparation_4_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.ATTACK, AbstractCardEnum.Algaria_COLOR, CardRarity.SPECIAL, CardTarget.ENEMY);
        this.damage = this.baseDamage = BASE_DAMAGE;
        this.exhaust = true;

    }

    @Override
    public AbstractCard makeCopy() {
        return new CookingPreparation_4_Algaria();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeDamage(UPGRADE_DAMAGE);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new VFXAction(new BiteEffect(m.hb.cX, m.hb.cY - 40.0F * Settings.scale, Color.SCARLET.cpy()), 0.3F));
        AbstractDungeon.actionManager.addToBottom(
                new FeedActionWithIngredients(m, new DamageInfo(p, this.damage, this.damageTypeForTurn), this)
        );

        addToBot(new MakeTempCardInHandAction(new CookingPreparation_Algaria()));
    }
}

