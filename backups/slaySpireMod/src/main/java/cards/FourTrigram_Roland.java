package cards;

import basemod.abstracts.CustomCard;
import basemod.helpers.BaseModCardTags;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import roland.patches.AbstractCardEnum;
import powers.DarkSlientCount;

public class FourTrigram_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("FourTrigram_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "FourTrigram_Roland";
    public static final String IMG_PATH = "img/cards_Roland/FourTrigram_Roland.png";

    public static final int BASEDAMAGE = 12;
    public static final int UPGRADE_DAMAGE = 4;

    public FourTrigram_Roland() {
        super(ID, NAME, IMG_PATH, 2, DESCRIPTION,
                CardType.ATTACK,
                AbstractCardEnum.Roland_COLOR,
                CardRarity.RARE,
                CardTarget.ENEMY);
        this.damage = this.baseDamage = BASEDAMAGE;
    }

    @Override
    public AbstractCard makeCopy() {
        return new FourTrigram_Roland();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            this.upgradeDamage(UPGRADE_DAMAGE);
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        // 初始化变量
        int actualDamage = this.damage;
        int attackCount = 1;

        // 获取当前玩家的能力
        AbstractPower geon = p.getPower("roland:Geon");
        AbstractPower gon = p.getPower("roland:Gon");
        AbstractPower gam = p.getPower("roland:Gam");
        AbstractPower ri = p.getPower("roland:Ri");

        // 记录
        boolean hasGeon = (geon != null);
        boolean hasGon = (gon != null);
        boolean hasGam = (gam != null);
        boolean hasRi = (ri != null);

        if (hasGeon) {
            actualDamage += geon.amount * 2;
            attackCount++;
        }
        if (hasGon) {
            addToBot(new GainBlockAction(p, p, gon.amount * 5));
            attackCount++;
        }
        if (hasGam) {
            addToBot(new GainEnergyAction(gam.amount));
            attackCount++;
        }
        if (hasRi) {
            addToBot(new DrawCardAction(p, ri.amount));
            attackCount++;
        }

        for (int i = 0; i < attackCount; i++) {
            addToBot(new DamageAction(m, new DamageInfo(p, actualDamage, this.damageTypeForTurn)));
        }
    }

}
