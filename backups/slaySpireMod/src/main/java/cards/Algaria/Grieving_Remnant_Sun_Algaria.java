package cards.Algaria;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;
import patches.BattleState;
import powers.Fire;

import static patches.BattleState.blueCheckTriggerCount;

public class Grieving_Remnant_Sun_Algaria extends CustomCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Grieving_Remnant_Sun_Algaria");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String IMG_PATH = "img/cards_Roland/cards_Algaria/Grieving_Remnant_Sun_Algaria.png";
    private static final int COST = 1;
    private static final int BASE_MAGIC = 2;
    private static final int UPGRADE_MAGIC = 1;

    public static final String ID = "Grieving_Remnant_Sun_Algaria";

    public Grieving_Remnant_Sun_Algaria() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.SKILL, AbstractCardEnum.Algaria_COLOR, CardRarity.RARE, CardTarget.ALL_ENEMY);
        this.magicNumber = this.baseMagicNumber = BASE_MAGIC;
        this.exhaust = true;
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeMagicNumber(UPGRADE_MAGIC);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new Grieving_Remnant_Sun_Algaria();
    }


    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        int burn = BattleState.blueCheckTriggerCount * magicNumber;
        if (burn <= 0) return;
        int total = 0;
        for (AbstractMonster enemy : AbstractDungeon.getMonsters().monsters) {
            if (!enemy.isDeadOrEscaped()) {
                addToBot(new ApplyPowerAction(enemy, p, new Fire(enemy, p, burn), burn));
                total += burn;
            }
        }
        if (total > 0) addToBot(new MakeTempCardInHandAction(new Burning_Blow_Algaria(total), true));
    }

    public boolean canUse(AbstractPlayer p, AbstractMonster m) {
        boolean canUse = super.canUse(p, m);
        if (!canUse)
            return false;

        for (AbstractCard c : p.hand.group) {
            if (c.type == CardType.SKILL && c != this && !ID.equals(c.cardID)) {
                canUse = false;
                if (Settings.language == Settings.GameLanguage.ZHS) {
                    this.cantUseMessage = "我手牌里还有其他技能牌!";
                } else {
                    this.cantUseMessage = "Other Skill cards in my hand!";
                }

                break;
            }
        }

        return canUse;
    }


    @Override
    public void applyPowers(){
        super.applyPowers();
        int count = blueCheckTriggerCount;
        this.rawDescription = cardStrings.DESCRIPTION;
        this.rawDescription += cardStrings.EXTENDED_DESCRIPTION[0] + count;
        this.rawDescription += cardStrings.EXTENDED_DESCRIPTION[1];
        this.rawDescription += cardStrings.EXTENDED_DESCRIPTION[2] + count * magicNumber;
        this.rawDescription += cardStrings.EXTENDED_DESCRIPTION[3];
        initializeDescription();
    }
}