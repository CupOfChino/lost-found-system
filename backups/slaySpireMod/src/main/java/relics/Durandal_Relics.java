package relics;

import com.evacipated.cardcrawl.mod.stslib.damagemods.AbstractDamageModifier;
import com.evacipated.cardcrawl.mod.stslib.relics.DamageModApplyingRelic;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import java.util.Collections;
import java.util.List;
import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import powers.Durandal;


public class Durandal_Relics extends CustomRelic implements DamageModApplyingRelic {
    public static final String ID = "Durandal_Relics";
    private static final String IMG = "img/relics_Roland/Durandal.png";
    private static final String IMG_OTL = "img/relics_Roland/outline/Durandal.png";


    public Durandal_Relics() {
        super(ID, ImageMaster.loadImage(IMG), ImageMaster.loadImage(IMG_OTL), RelicTier.UNCOMMON, LandingSound.CLINK);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public AbstractRelic makeCopy() {
        return new Durandal_Relics();
    }

    @Override
    public boolean shouldPushMods(DamageInfo info, Object source, List<AbstractDamageModifier> mods) {
        // StSLib 在刷新手牌和瞄准预览时传入空的 DamageInfo，只在实际伤害结算时绑定。
        if (info == null) return false;
        return source instanceof AbstractCard && ((AbstractCard) source).type == AbstractCard.CardType.ATTACK
                && info.owner == AbstractDungeon.player && info.type != DamageInfo.DamageType.HP_LOSS;
    }

    @Override
    public List<AbstractDamageModifier> modsToPush(DamageInfo info, Object source, List<AbstractDamageModifier> mods) {
        return Collections.singletonList(new ThresholdHit());
    }

    private class ThresholdHit extends AbstractDamageModifier {
        @Override
        public void onLastDamageTakenUpdate(DamageInfo info, int hpLost, int overkill, AbstractCreature target) {
            if (!(target instanceof AbstractMonster) || hpLost + overkill <= 10) return;
            Durandal_Relics.this.flash();
            addToBot(new ApplyPowerAction(info.owner, info.owner, new Durandal(info.owner, 1), 1));
        }

        @Override
        public AbstractDamageModifier makeCopy() { return new ThresholdHit(); }
    }

}
