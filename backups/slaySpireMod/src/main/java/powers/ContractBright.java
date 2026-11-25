package powers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.actions.common.LoseHPAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;

public class ContractBright extends AbstractPower {

    public static final String POWER_ID = "roland:ContractBright";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    private int startExtraEnergy = 0;

    public ContractBright(AbstractCreature owner) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.type = PowerType.BUFF;
        this.amount = 0;
        this.isTurnBased = true;

        String path128 = "img/powers_Roland/ContractBright128.png";
        String path48 = "img/powers_Roland/ContractBright48.png";
        this.region128 = new TextureAtlas.AtlasRegion(new Texture(path128), 0, 0, 128, 128);
        this.region48 = new TextureAtlas.AtlasRegion(new Texture(path48), 0, 0, 48, 48);

        updateDescription();
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + DESCRIPTIONS[1];
    }

    @Override
    public void atStartOfTurn() {
        int currentEnergy = EnergyPanel.totalCount;
        int extraEnergy = currentEnergy;
        addToBot((AbstractGameAction)new GainEnergyAction(extraEnergy));

        this.startExtraEnergy = extraEnergy;

        System.out.println("[ContractBright] 回合开始，能量翻倍，增加 " + extraEnergy + " 点");
    }

    public void onUseCard(AbstractCard card, UseCardAction action) {
        this.amount = EnergyPanel.totalCount;
    }

    /**
     * 回合结束时：若仍有能量未使用，扣除对应生命值
     */
    @Override
    public void atEndOfTurn(boolean isPlayer) {
        int remainingEnergy = EnergyPanel.totalCount;
        if (remainingEnergy > 0) {
            int damage = 5 * remainingEnergy;
            addToBot((AbstractGameAction)new LoseHPAction(this.owner, this.owner, damage));
            System.out.println("[ContractBright] 回合结束，剩余能量: " + remainingEnergy + "，损失生命值: " + damage);
        }

        this.startExtraEnergy = 0;
    }

    public AbstractPower makeCopy() {
        return new ContractBright(owner);
    }
}