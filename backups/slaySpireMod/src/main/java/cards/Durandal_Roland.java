package cards;

import basemod.abstracts.CustomCard;
import basemod.helpers.BaseModCardTags;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.utility.WaitAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import vfx.RolandWeaponPose;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import roland.patches.AbstractCardEnum;
import powers.DarkSlientCount;
import powers.Durandal;
import vfx.WorkshopImpactEffect;

public class Durandal_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Durandal_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String ID = "Durandal_Roland";

    private static final String IMG_PATH = "img/cards_Roland/Durandal.png";

    // 和原先的挥刀起手保持同一打点，快速模式只缩短两刀之间的停顿。
    private static final class SwingWindup extends AbstractGameAction {
        SwingWindup() {
            duration = 0.2f;
            actionType = ActionType.WAIT;
        }

        @Override public void update() {
            tickDuration();
        }
    }

    public Durandal_Roland() {
        super(ID, NAME, IMG_PATH, 2, DESCRIPTION, AbstractCard.CardType.ATTACK,
                AbstractCardEnum.Roland_COLOR, CardRarity.BASIC, CardTarget.ENEMY);
        this.baseDamage = 5;
        this.baseMagicNumber = 3;
        this.magicNumber = this.baseMagicNumber;
        this.cardsToPreview = (AbstractCard) new Furious_Roland();
    }

    @Override
    public AbstractCard makeCopy() {
        return new Durandal_Roland();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeDamage(2);
            this.upgradeMagicNumber(3);
        }
    }



    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        String currentCardID = this.cardID;

        DarkSlientCount power = null;
        for (AbstractPower pow : p.powers) {
            if (pow instanceof DarkSlientCount) {
                power = (DarkSlientCount) pow;
                break;
            }
        }

        if (power == null) {
            power = new DarkSlientCount(p);
            p.powers.add(power);
        }

        power.addPage(currentCardID);

        if (m != null && !m.isDead) {

            // 第一次攻击 + 特效 1
            WorkshopImpactEffect rising = new WorkshopImpactEffect(m, WorkshopImpactEffect.Clip.RISING, p.flipHorizontal);
            addToBot(new SwingWindup());
            addToBot(new DamageAction(m, RolandWeaponPose.DURANDAL.hit(p, damage, damageTypeForTurn, rising), AbstractGameAction.AttackEffect.NONE));
            addToBot(new AbstractGameAction() {
                @Override
                public void update() {
                    isDone = true;
                    if (m.lastDamageTaken > 0) {
                        AbstractDungeon.actionManager.addToBottom(
                                new ApplyPowerAction(p, p, new Durandal(p, magicNumber), magicNumber)
                        );
                    }
                }
            });

            // 小延迟，避免特效重叠
            addToBot(new WaitAction(0.15f));

            // 第二次攻击 + 特效 2
            WorkshopImpactEffect falling = new WorkshopImpactEffect(m, WorkshopImpactEffect.Clip.FALLING, p.flipHorizontal);
            addToBot(new SwingWindup());
            addToBot(new DamageAction(m, RolandWeaponPose.DURANDAL_RETURN.hit(p, damage, damageTypeForTurn, falling), AbstractGameAction.AttackEffect.NONE));
            addToBot(new AbstractGameAction() {
                @Override
                public void update() {
                    isDone = true;
                    if (m.lastDamageTaken > 0) {
                        AbstractDungeon.actionManager.addToBottom(
                                new ApplyPowerAction(p, p, new Durandal(p, magicNumber), magicNumber)
                        );
                    }
                }
            });
        }
    }
}
