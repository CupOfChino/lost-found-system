package cards.Algaria;

import patches.BlueResonance;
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
import roland.patches.AbstractCardEnum;
import powers.Fire;
import vfx.Usually_AttackEffect;

public class Blazing_Sword_Algaria extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Blazing_Sword_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/Blazing_Sword_Algaria.png";
    private static final int COST = 1;
    private static final int BASE_MAGIC = 2;
    private static final int UPGRADE_MAGIC = 1;
    private static final int BASE_DAMAGE = 2;
    private static final int UPGRADE_DAMAGE = 1;
    public static final String ID = "Blazing_Sword_Algaria";
    public Blazing_Sword_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.ATTACK, AbstractCardEnum.Algaria_COLOR, CardRarity.UNCOMMON, CardTarget.ENEMY);
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
        this.damage = this.baseDamage = BASE_DAMAGE;
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeMagicNumber(UPGRADE_MAGIC);
            upgradeDamage(UPGRADE_DAMAGE);
            initializeDescription();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new Blazing_Sword_Algaria();
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        int stacks = magicNumber + (BlueResonance.triggered(this) ? 1 : 0);
        for (int i = 0; i < 3; i++) {
            if (i == 0) {
                addToTop(new VFXAction(new Usually_AttackEffect(m, "img/effects_Roland/Algaria/Blazing_Sword_Algaria_Effect_1.png"), 0.2f));
            } else if (i == 1) {
                addToTop(new VFXAction(new Usually_AttackEffect(m, "img/effects_Roland/Algaria/Blazing_Sword_Algaria_Effect_2.png"), 0.2f));
            } else if (i == 2) {
                addToTop(new VFXAction(new Usually_AttackEffect(m, "img/effects_Roland/Algaria/Blazing_Sword_Algaria_Effect_3.png"), 0.2f));
            }
            addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn), AbstractGameAction.AttackEffect.SLASH_VERTICAL));

            AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(m, p, new Fire(m, stacks), stacks));
        }
    }
}
