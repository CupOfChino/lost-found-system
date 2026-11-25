package cards.Algaria;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.utility.WaitAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;
import powers.Fire;

public class ScorchingAshes_Algaria extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("ScorchingAshes_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/ScorchingAshes_Algaria.png";
    private static final int COST = 2;

    public static final String ID = "ScorchingAshes_Algaria";
    public ScorchingAshes_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.ATTACK, AbstractCardEnum.Algaria_COLOR, CardRarity.SPECIAL, CardTarget.ALL_ENEMY);
        this.exhaust = true;
    }

    @Override
    public AbstractCard makeCopy() {
        return new ScorchingAshes_Algaria();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            rawDescription = UPGRADE_DESCRIPTION;
            upgradeBaseCost(1);
            this.exhaust = true;
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        for (AbstractMonster monster : AbstractDungeon.getMonsters().monsters) {
            if (!monster.isDeadOrEscaped()) {
                addToBot(new ApplyPowerAction(monster, p, new Fire(monster, p, 6), 6));
            }
        }

        // 延迟处理
        addToBot(new WaitAction(0.1f));

        addToBot(new AbstractGameAction() {
            @Override
            public void update() {
                int totalFireStacks = 0;

                for (AbstractMonster monster : AbstractDungeon.getMonsters().monsters) {
                    if (!monster.isDeadOrEscaped()) {
                        Fire firePower = (Fire) monster.getPower(Fire.POWER_ID);
                        if (firePower != null) {
                            totalFireStacks += firePower.amount;
                        }
                    }
                }

                for (AbstractMonster monster : AbstractDungeon.getMonsters().monsters) {
                    if (!monster.isDeadOrEscaped()) {
                        DamageInfo info = new DamageInfo(p, totalFireStacks, DamageInfo.DamageType.THORNS);
                        addToTop(new DamageAction(monster, info, AttackEffect.FIRE));
                    }
                }

                this.isDone = true;
            }
        });
    }
}
