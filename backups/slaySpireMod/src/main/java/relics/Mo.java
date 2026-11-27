package relics;

import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.actions.utility.SFXAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import cards.Mo_Roland;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndObtainEffect;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.relics.AbstractRelic;


import com.megacrit.cardcrawl.vfx.combat.CleaveEffect;


public class Mo extends CustomRelic {
    public static final String ID = "Mo";
    private static final String IMG = "img/relics_Roland/Mo.png";
    private static final String IMG_OTL = "img/relics_Roland/outline/Mo.png";

    public Mo() {
        super(ID, ImageMaster.loadImage(IMG), ImageMaster.loadImage(IMG_OTL), RelicTier.COMMON, LandingSound.CLINK);
    }

    @Override
    public void onEquip() {
        flash();
        AbstractDungeon.effectList.add(new ShowCardAndObtainEffect(
                new Mo_Roland(), Settings.WIDTH * .5f, Settings.HEIGHT * .5f));
    }

    @Override
    public void atBattleStart() {

    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
        // 如果使用的卡是攻击牌
        if (card.type == AbstractCard.CardType.ATTACK) {
            flash();

            addToBot(new SFXAction("ATTACK_HEAVY"));
            if (Settings.FAST_MODE) {
                addToBot(new VFXAction(new CleaveEffect()));
            } else {
                addToBot(new VFXAction(new CleaveEffect(), 0.2F));
            }

            addToBot(new DamageAllEnemiesAction(AbstractDungeon.player,
                    DamageInfo.createDamageMatrix(1, true), DamageInfo.DamageType.THORNS, AbstractGameAction.AttackEffect.NONE));
        }
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0] + DESCRIPTIONS[1];
    }

    @Override
    public AbstractRelic makeCopy() {
        return new Mo();
    }
}