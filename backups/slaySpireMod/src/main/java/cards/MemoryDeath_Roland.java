package cards;

import basemod.abstracts.CustomCard;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.actions.utility.WaitAction;
import com.megacrit.cardcrawl.actions.watcher.PressEndTurnButtonAction;
import com.megacrit.cardcrawl.actions.watcher.SkipEnemiesTurnAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.WeakPower;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;
import com.megacrit.cardcrawl.vfx.combat.GrandFinalEffect;
import com.megacrit.cardcrawl.vfx.combat.WeightyImpactEffect;
import roland.patches.AbstractCardEnum;
import patches.CardsTagsEnum;
import powers.Death_power;
import powers.MemoryCount;

public class MemoryDeath_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("MemoryDeath_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "MemoryDeath_Roland";
    public static final String IMG_PATH = "img/cards_Roland/MemoryDeath_Roland.png";

    public MemoryDeath_Roland() {
        super(ID, NAME, IMG_PATH, 1, DESCRIPTION,
                CardType.ATTACK, AbstractCardEnum.Roland_COLOR,
                CardRarity.RARE, CardTarget.ENEMY);
        this.tags.add(CardsTagsEnum.Memory);
        this.exhaust = true;
        this.damage = this.baseDamage = 4;
    }

    @Override
    public AbstractCard makeCopy() {
        return new MemoryDeath_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            this.exhaust = false;
            this.shuffleBackIntoDrawPile = true;
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer abstractPlayer, AbstractMonster abstractMonster) {
        float chance = MathUtils.random();

        addToBot(new ApplyPowerAction(abstractPlayer, abstractPlayer, new MemoryCount(abstractPlayer, 1), 1));

        float mediumThreshold = abstractPlayer.hasPower(Death_power.POWER_ID) ? 0.96f : 0.29f;
        if (chance < 0.04f) {
            addToBot(new VFXAction(new vfx.DeathLimitEffect(abstractMonster), vfx.DeathLimitEffect.IMPACT));
            addToBot(new DamageAction(abstractMonster, new DamageInfo(abstractPlayer, 444, DamageInfo.DamageType.NORMAL),
                    AbstractGameAction.AttackEffect.NONE));
        } else if (chance < mediumThreshold) {
            addToBot(new VFXAction(new WeightyImpactEffect(abstractMonster.hb.cX, abstractMonster.hb.cY)));
            addToBot(new WaitAction(0.8f));
            addToBot(new DamageAction(abstractMonster, new DamageInfo(abstractPlayer, 44, DamageInfo.DamageType.NORMAL),
                    AbstractGameAction.AttackEffect.FIRE));
        } else {
            addToBot(new DamageAction(abstractMonster, new DamageInfo(abstractPlayer, damage, DamageInfo.DamageType.NORMAL),
                    AbstractGameAction.AttackEffect.SLASH_HORIZONTAL));
        }

    }
}
