package powers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class BandInChiefOther extends AbstractPower {

    public static final String POWER_ID = "roland:BandInChiefOther";
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    // 定义一个静态集合来存储所有触发此效果的卡牌 ID
    private static final Set<String> TRIGGER_CARD_IDS = new HashSet<>(Arrays.asList(
            "BloodAbsorption_Algaria",
            "ThirstBlood_Algaria",
            "BlackDragonHand",
            "UnsignedContract_Algaria",
            "BurstOfWill_Algaria",
            "ScorchingAshes_Algaria",
            "FlameOfDespair_Algaria",
            "RekindleBlow_Algaria",
            "ThoughtGearsSpeed_Algaria",
            "ThoughtGearsRevelation_Algaria",
            "ThoughtGearsMissionary_Algaria",
            "ThoughtGearsBrainwash_Algaria",
            "ThoughtGearsStrangulation_Algaria",
            "ThoughtGearsSeance_Algaria",
            "CookingPreparation_Algaria",
            "CookingPreparation_1_Algaria",
            "CookingPreparation_2_Algaria",
            "CookingPreparation_3_Algaria",
            "CookingPreparation_4_Algaria",
            "BremenBand_Algaria",
            "PeakEnsemble_Algaira",
            "OpeningCeremony_Algria",
            "HappyTogether_Algaria",
            "MyFriends_Algaria",
            "GolemLine_Algaria",
            "OffensiveMagic_Algaria",
            "DefendMagic_Algaria",
            "Punch_Algaria",
            "Kicks_Algaria",
            "WolfTime_Algaira",
            "Overdrive_Algaria",
            "Beaten_Algaria",
            "ScarletClaws_Algaria",
            "LoudSounds_Algaria",
            "Anger_Branding_Algaria",
            "Stepped_forward_Algaria",
            "Scorching_Shield_Algaria",
            "Blazing_Sword_Algaria",
            "Grieving_Remnant_Sun_Algaria",
            "Burning_Blow_Algaria",
            "Shackled_Algaria",
            "No_Fear_Regrets_Algaria",
            "ThoughtGearsPerpetual_motion_Algaria",
            "Steam_Eruption_Algaria",
            "Burning_Heart_Algaria"

    ));

    public BandInChiefOther(AbstractCreature owner, int amount) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = amount;
        this.type = PowerType.BUFF;

        String path128 = "img/powers_Roland/BandInChief128.png";
        String path48 = "img/powers_Roland/BandInChief48.png";
        this.region128 = new TextureAtlas.AtlasRegion(new Texture(path128), 0, 0, 128, 128);
        this.region48 = new TextureAtlas.AtlasRegion(new Texture(path48), 0, 0, 48, 48);

        updateDescription();
    }

    @Override
    public void onAfterUseCard(AbstractCard card, UseCardAction action) {
        if (isTriggerCard(card)) {
            flash();  // 视觉反馈
            addToBot(new DrawCardAction(owner, this.amount));  // 抽牌
        }
    }

    private static boolean isTriggerCard(AbstractCard card) {
        return TRIGGER_CARD_IDS.contains(card.cardID);
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0] + this.amount + DESCRIPTIONS[1];
    }
}