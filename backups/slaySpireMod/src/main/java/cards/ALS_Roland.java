package cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.evacipated.cardcrawl.mod.stslib.actions.common.DamageCallbackAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.powers.WeakPower;
import roland.patches.AbstractCardEnum;
import powers.DarkSlientCount;
import vfx.DurandalEffect;

public class ALS_Roland extends CustomCard implements ResourceBonus.DurandalPage {
    @Override
    public int requiredStacks() {
        return 4;
    }


    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("ALS_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION; // 添加升级描述
    public static final String ID = "ALS_Roland";
    public static final String IMG_PATH = "img/cards_Roland/ALS_Roland.png";
    private static final int COST = 2;
    private static final int BASE_DAMAGE = 5;
    private static final int BASE_MAGIC_NUMBER = 1;
    private static final int UPGRADE_PLUS_DAMAGE = 2;

    public ALS_Roland() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, AbstractCard.CardType.ATTACK,
                AbstractCardEnum.Roland_COLOR, CardRarity.UNCOMMON, CardTarget.ENEMY);
        this.baseDamage = BASE_DAMAGE;
        this.baseMagicNumber = BASE_MAGIC_NUMBER;
        this.magicNumber = this.baseMagicNumber;
        this.damage = this.baseDamage;
        this.cardsToPreview = (AbstractCard) new Furious_Roland();
    }

    @Override
    public AbstractCard makeCopy() {
        return new ALS_Roland();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeDamage(UPGRADE_PLUS_DAMAGE);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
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

        boolean reduceStrength = activateDurandalBonus(p);
        if (m == null || m.isDeadOrEscaped()) return;
        for (int i = 0; i < 2; i++) {
            addToBot(new VFXAction(new DurandalEffect(m, "img/effects_Roland/ALS_Attack.png", "ALS_Attack"), 0.2f));
            addToBot(new DamageCallbackAction(m, new DamageInfo(p, damage, damageTypeForTurn),
                    AbstractGameAction.AttackEffect.NONE, dealt -> {
                if (dealt <= 0 || m.isDeadOrEscaped()) return;
                if (reduceStrength)
                    addToTop(new ApplyPowerAction(m, p, new StrengthPower(m, -1), -1));
                addToTop(new ApplyPowerAction(m, p, new WeakPower(m, 1, false), 1));
            }));
        }
    }
}
