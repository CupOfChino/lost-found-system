package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import roland.patches.AbstractCardEnum;
import powers.CounterAttack;
import powers.DarkSlientCount;

public class OldMan_Roland extends CustomCard implements ResourceBonus.DurandalPage {
    @Override
    public int requiredStacks() {
        return 4;
    }

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("OldMan_Roland");

    public static final String NAME = cardStrings.NAME;

    public static final String DESCRIPTION = cardStrings.DESCRIPTION;

    public static final String IMG_PATH = "img/cards_Roland/OldMan_Roland.png";

    private static final String ID = "OldMan_Roland";

    public OldMan_Roland() {
        super(ID, NAME, IMG_PATH, 1, DESCRIPTION, AbstractCard.CardType.ATTACK,
                AbstractCardEnum.Roland_COLOR, CardRarity.UNCOMMON, CardTarget.ENEMY);
        this.baseDamage = 4;
        this.baseBlock = 2;
        this.cardsToPreview = (AbstractCard) new Furious_Roland();
    }

    @Override
    public AbstractCard makeCopy() {
        return new OldMan_Roland();
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        String currentCardID = this.cardID;

        // 检查是否已有 DarkSlientCount Power
        DarkSlientCount power = null;
        for (AbstractPower pow : p.powers) {
            if (pow instanceof DarkSlientCount) {
                power = (DarkSlientCount) pow;
                break;
            }
        }

        // 如果没有，则添加 Power
        if (power == null) {
            power = new DarkSlientCount(p);
            p.powers.add(power);
        }

        // 使用卡牌时记录这张书页
        power.addPage(currentCardID);

        // 主要伤害 + 格挡 + 抽牌
        addToTop(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn), AbstractGameAction.AttackEffect.SLASH_HORIZONTAL));
        AbstractDungeon.actionManager.addToBottom(new GainBlockAction(p, p, this.block));
        addToBot(new DrawCardAction(p, 1));

        if (activateDurandalBonus(p)) {
            addToBot(new GainEnergyAction(2));
        }
    }

    @Override
    public void upgrade() {
        if(!this.upgraded) {
            upgradeName();
            this.upgradeDamage(2);
            this.upgradeBlock(2);
        }
    }





}
