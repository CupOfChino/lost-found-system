package relics;

import actions.ArchetypalHexagramAction;
import actions.CustomRemoveCardAction;
import actions.DarkSlientGloves_RolandAction;
import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.actions.utility.SFXAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.PenNibPower;
import com.megacrit.cardcrawl.powers.watcher.VigorPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;


import com.megacrit.cardcrawl.vfx.combat.CleaveEffect;
import powers.DarkSlient;

import java.util.HashSet;

public class Mo extends CustomRelic {
    public static final String ID = "Mo";
    private static final String IMG = "img/relics_Roland/Mo.png";
    private static final String IMG_OTL = "img/relics_Roland/outline/Mo.png";

    public Mo() {
        super(ID, ImageMaster.loadImage(IMG), ImageMaster.loadImage(IMG_OTL), RelicTier.COMMON, LandingSound.CLINK);
    }

    @Override
    public void onEquip() {
        AbstractCard card = CardLibrary.getCard("Mo_Roland");
        if (card != null) {
            card = card.makeCopy();
            AbstractDungeon.player.masterDeck.addToTop(card);
            flash();
        }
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