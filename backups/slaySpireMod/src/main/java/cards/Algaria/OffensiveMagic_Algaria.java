package cards.Algaria;

import patches.BlueResonance;
import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.evacipated.cardcrawl.mod.stslib.actions.common.DamageCallbackAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import powers.Ingredients;
import powers.Vibrate;
import com.megacrit.cardcrawl.powers.ArtifactPower;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import roland.patches.AbstractCardEnum;
import vfx.Usually_AttackEffect;

import java.util.ArrayList;

public class OffensiveMagic_Algaria extends CustomCard implements BlueResonance.BonusDamage {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("OffensiveMagic_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/OffensiveMagic_Algaria.png";
    private static final int COST = 1;
    private static final int BASE_DAMAGE = 5;
    private static final int UPGRADE_DAMAGE = 2;


    public static final String ID = "OffensiveMagic_Algaria";
    public OffensiveMagic_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.ATTACK, AbstractCardEnum.Algaria_COLOR, CardRarity.RARE, CardTarget.ENEMY);
        this.damage = this.baseDamage = BASE_DAMAGE;
    }

    @Override
    public AbstractCard makeCopy() {
        return new OffensiveMagic_Algaria();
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
    public int resonanceBonusDamage() {
        return 2;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToTop(new VFXAction(new Usually_AttackEffect(m, "img/effects_Roland/OffensiveMagic_Attack.png"), 0.25f));

        DamageInfo hit = new DamageInfo(p, damage + (BlueResonance.triggered(this) ? resonanceBonusDamage() : 0), damageTypeForTurn);
        addToBot(new DamageCallbackAction(m, hit, AbstractGameAction.AttackEffect.NONE, dealt -> {
            if (dealt < 15 || m.isDeadOrEscaped()) return;
            ArrayList<AbstractPower> removable = new ArrayList<>();
            for (AbstractPower power : m.powers) {
                if (power.type == AbstractPower.PowerType.BUFF && !ArtifactPower.POWER_ID.equals(power.ID)
                        && !Vibrate.POWER_ID.equals(power.ID) && !Ingredients.POWER_ID.equals(power.ID)) {
                    removable.add(power);
                }
            }
            if (!removable.isEmpty()) {
                AbstractPower chosen = removable.get(AbstractDungeon.cardRandomRng.random(removable.size() - 1));
                addToTop(new RemoveSpecificPowerAction(m, p, chosen));
            }
        }));
    }
}
