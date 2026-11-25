package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.InstantKillAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.ArtifactPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import com.megacrit.cardcrawl.powers.WeakPower;
import com.megacrit.cardcrawl.vfx.combat.SmokeBombEffect;
import roland.patches.AbstractCardEnum;

import java.util.ArrayList;

public class DarkMask_Roland extends CustomCard {

    public static final String ID = "DarkMask_Roland";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/DarkMask_Roland.png";

    public static final int BASE_MAGIC = 1;
    public static final int UPGRADE_MAGIC = 1;


    public DarkMask_Roland() {
        super(ID, NAME, IMG_PATH, 1, DESCRIPTION,
                CardType.SKILL, AbstractCardEnum.Roland_COLOR,
                CardRarity.RARE, CardTarget.SELF);
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
        this.exhaust = true;
    }

    @Override
    public AbstractCard makeCopy() {
        return new DarkMask_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            this.upgradeMagicNumber(UPGRADE_MAGIC);
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        characters.Roland.wearMaskForCombat(p);
        // 清除所有负面状态
        ArrayList<AbstractPower> debuffs = new ArrayList<>();
        for (AbstractPower power : p.powers) {
            if (power.type == AbstractPower.PowerType.DEBUFF) {
                debuffs.add(power);
            }
        }
        for (AbstractPower debuff : debuffs) {
            addToBot(new RemoveSpecificPowerAction(p, p, debuff));
        }

        addToBot(new ApplyPowerAction(p, p, new ArtifactPower(p, this.magicNumber)));

        addToBot(new VFXAction(new SmokeBombEffect(p.hb.cX, p.hb.cY)));
    }
}
