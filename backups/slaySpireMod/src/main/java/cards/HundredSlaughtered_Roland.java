package cards;

import actions.HundredSlaughteredAction;
import basemod.BaseMod;
import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.actions.utility.WaitAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ModHelper;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndObtainEffect;
import com.megacrit.cardcrawl.vfx.combat.WeightyImpactEffect;
import roland.patches.AbstractCardEnum;

public class HundredSlaughtered_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("HundredSlaughtered_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    public static final String ID = "HundredSlaughtered_Roland";
    public static final String IMG_PATH = "img/cards_Roland/HundredSlaughtered_Roland.png";

    private static final int BASE_DAMAGE = 32;
    private static final int UPGRADE_DAMAGE = 10;
    private static final int COST = 3;

    public HundredSlaughtered_Roland() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION,
                CardType.ATTACK,
                AbstractCardEnum.Roland_COLOR,
                CardRarity.RARE,
                CardTarget.ENEMY);

        this.baseDamage = BASE_DAMAGE;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        if (m != null)
            addToBot((AbstractGameAction)new VFXAction((AbstractGameEffect)new WeightyImpactEffect(m.hb.cX, m.hb.cY)));
        addToBot((AbstractGameAction)new WaitAction(0.4F));

        DamageInfo info = new DamageInfo(p, this.damage, this.damageTypeForTurn);
        addToBot(new DamageAction(m, info, AbstractGameAction.AttackEffect.SLASH_HORIZONTAL));

        // 添加斩杀检测 Action
        addToBot(new HundredSlaughteredAction(p, m, this));
        final HundredSlaughteredAction killAction = new HundredSlaughteredAction(p, m, this);

        addToBot(new AbstractGameAction() {
            public void update() {
                if (killAction.isKillSuccessful()) {
                    for (int i = 0; i < 5; i++)
                        addToBot((AbstractGameAction) new WaitAction(0.1F));
                    addToBot((AbstractGameAction) new DamageAction((AbstractCreature) m, new DamageInfo((AbstractCreature) p, HundredSlaughtered_Roland.this.damage, DamageInfo.DamageType.NORMAL)));
                    addToBot(new AbstractGameAction() {
                        public void update() {
                            AbstractDungeon.player.discardPile.moveToHand((AbstractCard) HundredSlaughtered_Roland.this);
                            this.isDone = true;
                        }
                    });
                    this.isDone = true;
                }
                else {
                    this.isDone = true;
                }
            }
        });
    }
    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeDamage(UPGRADE_DAMAGE);
            rawDescription = UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new HundredSlaughtered_Roland();
    }
}