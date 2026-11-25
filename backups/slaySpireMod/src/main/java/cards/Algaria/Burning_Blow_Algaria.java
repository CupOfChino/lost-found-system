package cards.Algaria;

import patches.BlueResonance;
import basemod.abstracts.CustomCard;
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

public class Burning_Blow_Algaria extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Burning_Blow_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/Burning_Blow_Algaria.png";
    private static final int COST = 2;

    public static final String ID = "Burning_Blow_Algaria";

    private final int customDamage;

    public Burning_Blow_Algaria(int customDamage) {
        this(customDamage, false);
    }

    public Burning_Blow_Algaria(int customDamage, boolean upgraded) {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.ATTACK, AbstractCardEnum.Algaria_COLOR, CardRarity.SPECIAL, CardTarget.ENEMY);
        this.customDamage = customDamage;
        this.baseDamage = customDamage;
        this.damage = this.baseDamage;
        this.magicNumber = this.baseMagicNumber = 0;
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeBaseCost(1);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new Burning_Blow_Algaria(customDamage);
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        int stacks = magicNumber + (BlueResonance.triggered(this) ? 8 : 0);
        addToTop(new VFXAction(new Usually_AttackEffect(m, "img/effects_Roland/Algaria/Burning_Blow_Algaria_Effect.png"), 0.3f));
        addToBot(new DamageAction(m, new DamageInfo(p, this.damage, DamageInfo.DamageType.NORMAL)));
        if (BlueResonance.triggered(this)) {
            AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(m, p, new Fire(m, stacks), stacks));
        }
    }
}