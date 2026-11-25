package relics;

import basemod.abstracts.CustomRelic;
import com.evacipated.cardcrawl.mod.stslib.relics.OnPlayerDeathRelic;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import powers.GolemLine;

public class Puppeteer_Front extends CustomRelic implements OnPlayerDeathRelic {
    public static final String ID = "Puppeteer_Front";
    private static final String IMG = "img/relics_Roland/Puppeteer_Front.png";
    private static final String IMG_OTL = "img/relics_Roland/outline/Puppeteer_Front.png";

    private int usesThisCombat = 0;
    private static final int MAX_USES_PER_COMBAT = 2;

    public Puppeteer_Front() {
        super(ID, ImageMaster.loadImage(IMG), ImageMaster.loadImage(IMG_OTL), RelicTier.UNCOMMON, LandingSound.CLINK);
        this.counter = -1;
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0] + DESCRIPTIONS[1];
    }

    @Override
    public boolean onPlayerDeath(AbstractPlayer abstractPlayer, DamageInfo damageInfo) {
        if (usesThisCombat < MAX_USES_PER_COMBAT && AbstractDungeon.player.currentHealth <= damageInfo.output) {
            onTrigger();
            return false;
        }
        return true;
    }

    @Override
    public void onTrigger() {
        flash();
        addToTop(new RelicAboveCreatureAction(AbstractDungeon.player, this));
        int healAmt = AbstractDungeon.player.maxHealth / 10;
        if (healAmt < 1) healAmt = 1;
        AbstractDungeon.player.heal(healAmt, true);

        for (AbstractPower power : AbstractDungeon.player.powers) {
            if (power.ID.equals("Artifact")) {
                AbstractDungeon.actionManager.addToBottom(
                        new RemoveSpecificPowerAction(AbstractDungeon.player, AbstractDungeon.player, power)
                );
            }
        }

        AbstractDungeon.actionManager.addToBottom(
                new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player,
                        new GolemLine(AbstractDungeon.player, 3), 3)
        );

        usesThisCombat++;
        setCounter(MAX_USES_PER_COMBAT - usesThisCombat);
    }

    @Override
    public void atBattleStart() {
        usesThisCombat = 0;
        setCounter(MAX_USES_PER_COMBAT);
    }

    @Override
    public CustomRelic makeCopy() {
        return new Puppeteer_Front();
    }

    public void usedUp() {
        // 遗物被完全使用后的额外逻辑
    }

    public void setCounter(int setCounter) {
        this.counter = setCounter;
    }
}