package cards.Algaria;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;
import roland.patches.AbstractCardEnum;
import powers.CounterAttack;
import vfx.PlayerEffect;

import java.util.ArrayList;

public class DefendMagic_Algaria extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("DefendMagic_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/DefendMagic_Algaria.png";
    private static final int COST = 1;
    private static final int BASE_MAGIC = 7;
    private static final int UPGRADE_MAGIC = 3;
    public static final String ID = "DefendMagic_Algaria";
    public DefendMagic_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.SKILL, AbstractCardEnum.Algaria_COLOR, CardRarity.UNCOMMON, CardTarget.SELF);
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
    }

    @Override
    public AbstractCard makeCopy() {
        return new DefendMagic_Algaria();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeMagicNumber(UPGRADE_MAGIC);
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        boolean hasDebuff = false;
        for (AbstractPower power : p.powers) {
            if (power.type == AbstractPower.PowerType.DEBUFF) {
                hasDebuff = true;
                break;
            }
        }
        addToTop(new VFXAction(new PlayerEffect(p, "img/effects_Roland/DefendMagic_Use.png"), 0.3f));

        if (EnergyPanel.totalCount > 0 && hasDebuff) {
            p.energy.use(1);

            ArrayList<AbstractPower> debuffPowers = new ArrayList<>();
            for (AbstractPower power : p.powers) {
                if (power.type == AbstractPower.PowerType.DEBUFF) {
                    debuffPowers.add(power);
                }
            }

            if (!debuffPowers.isEmpty()) {
                AbstractPower debuffToRemove = debuffPowers.get(AbstractDungeon.cardRandomRng.random(debuffPowers.size() - 1));
                addToTop(new RemoveSpecificPowerAction(p, p, debuffToRemove));
            }
        }

        addToTop(new ApplyPowerAction(p, p, new CounterAttack(p, this.magicNumber)));
    }
}
