package cards;

import basemod.abstracts.CustomCard;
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
import powers.Fire;

public class HotAttack_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("HotAttack_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "HotAttack_Roland";
    public static final String IMG_PATH = "img/cards_Roland/HotAttack_Roland.png";

    private static final int COST = 1;
    private static final int DAMAGE = 3;
    private static final int BASE_FIRE = 5;
    private static final int BASE_THRESHOLD = 18;

    private static final int UPGRADE_DAMAGE = 1;
    private static final int UPGRADE_FIRE = 2;
    private static final int UPGRADE_THRESHOLD = 6;

    public HotAttack_Roland() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION,
                CardType.ATTACK,
                AbstractCardEnum.Roland_COLOR,
                CardRarity.COMMON,
                CardTarget.ENEMY);

        this.baseDamage = DAMAGE;
        this.baseMagicNumber = this.magicNumber = BASE_FIRE;
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeDamage(UPGRADE_DAMAGE);
            upgradeMagicNumber(UPGRADE_FIRE);
            this.rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        // 造成伤害
        addToBot(new DamageAction(m, new DamageInfo(p, this.damage, DamageInfo.DamageType.NORMAL)));

        // 添加燃烧
        addToBot(new ApplyPowerAction(
                m,
                p,
                new Fire(m, p, this.magicNumber),
                this.magicNumber
        ));

        // 判断是否满足层数条件
        addToBot(new AbstractGameAction() {
            @Override
            public void update() {
                // 获取敌人身上的燃烧层数
                AbstractPower firePower = m.getPower(Fire.POWER_ID);
                int fireAmount = (firePower != null) ? firePower.amount : 0;

                // 普通 >=30，升级后 >=24
                int threshold = upgraded ? 12 : 18;

                if (fireAmount >= threshold) {
                    p.gainEnergy(1);

                    AbstractDungeon.actionManager.addToTop(new DrawCardAction(1));
                }

                this.isDone = true;
            }
        });
    }

    @Override
    public AbstractCard makeCopy() {
        return new HotAttack_Roland();
    }
}