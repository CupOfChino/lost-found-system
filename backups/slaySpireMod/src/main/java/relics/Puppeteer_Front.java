package relics;

import basemod.abstracts.CustomRelic;
import com.evacipated.cardcrawl.mod.stslib.relics.OnPlayerDeathRelic;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import powers.GolemLine;

public class Puppeteer_Front extends CustomRelic implements OnPlayerDeathRelic {
    public static final String ID = "Puppeteer_Front";
    private static final String IMG = "img/relics_Roland/Puppeteer_Front.png";
    private static final String IMG_OTL = "img/relics_Roland/outline/Puppeteer_Front.png";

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
        if (counter <= 0 || AbstractDungeon.currMapNode == null
                || AbstractDungeon.getCurrRoom().phase != com.megacrit.cardcrawl.rooms.AbstractRoom.RoomPhase.COMBAT
                || AbstractDungeon.getCurrRoom().isBattleOver) return true;
        onTrigger();
        return abstractPlayer.currentHealth <= 0;
    }

    @Override
    public void onTrigger() {
        flash();
        addToTop(new RelicAboveCreatureAction(AbstractDungeon.player, this));
        int healAmt = AbstractDungeon.player.maxHealth / 10;
        if (healAmt < 1) healAmt = 1;
        AbstractDungeon.player.heal(healAmt, true);

        AbstractDungeon.actionManager.addToBottom(
                new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player,
                        new GolemLine(AbstractDungeon.player, 3), 3)
        );

        setCounter(counter - 1);
    }

    @Override
    public void atBattleStart() {
        setCounter(MAX_USES_PER_COMBAT);
    }

    @Override
    public CustomRelic makeCopy() {
        return new Puppeteer_Front();
    }

    @Override
    public void onVictory() {
        setCounter(-1);
    }

}