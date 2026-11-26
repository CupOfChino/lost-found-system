package cards;

import actions.MemoryShaoAction;
import actions.ShaoScenceMusicAction;
import actions.Unquenchable_Roland_ChangeMusicScence_Action;
import basemod.abstracts.CustomCard;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.actions.watcher.PressEndTurnButtonAction;
import com.megacrit.cardcrawl.actions.watcher.SkipEnemiesTurnAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.cards.status.Burn;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.WeakPower;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;
import com.megacrit.cardcrawl.vfx.combat.ScreenOnFireEffect;
import roland.patches.AbstractCardEnum;
import patches.CardsTagsEnum;
import powers.Fire;
import powers.MemoryCount;

public class MemoryShao_Roland extends CustomCard implements ResourceBonus.MemoryCard {
    @Override
    public int requiredStacks() {
        return 8;
    }


    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("MemoryShao_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "MemoryShao_Roland";
    public static final String IMG_PATH = "img/cards_Roland/MemoryShao_Roland.png";

    public static final int BASEMAGIC = 16;

    public MemoryShao_Roland() {
        super(ID, NAME, IMG_PATH, 3, DESCRIPTION,
                CardType.SKILL, AbstractCardEnum.Roland_COLOR,
                CardRarity.RARE, CardTarget.ALL_ENEMY);
        this.magicNumber = this.baseMagicNumber = BASEMAGIC;
        this.exhaust = true;
    }

    @Override
    public void use(AbstractPlayer abstractPlayer, AbstractMonster abstractMonster) {
        AbstractDungeon.actionManager.addToBottom(
                new VFXAction(abstractPlayer, new ScreenOnFireEffect(), 1.0F)
        );


        if(!upgraded) {
            addToBot(new MemoryShaoAction(abstractPlayer, 2));
        } else {
            addToBot(new MemoryShaoAction(abstractPlayer, 3));
        }


        for (AbstractMonster m : AbstractDungeon.getCurrRoom().monsters.monsters) {
            if (!m.isDead && !m.isDying) {
                addToBot(new ApplyPowerAction(m, abstractPlayer, new Fire(m, abstractPlayer, this.magicNumber), this.magicNumber));
            }
        }

        if (resourceBonusReady(abstractPlayer)) {
            addToBot(new ApplyPowerAction(abstractPlayer, abstractPlayer,
                    new MemoryCount(abstractPlayer, -requiredStacks()), -requiredStacks()));

            if(!upgraded) {
                addToBot(new MemoryShaoAction(abstractPlayer, 2));
            } else {
                addToBot(new MemoryShaoAction(abstractPlayer, 3));
            }
        }

        addToBot(new ShaoScenceMusicAction());

    }

    @Override
    public AbstractCard makeCopy() {
        return new MemoryShao_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            this.upgradeMagicNumber(6);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }
}