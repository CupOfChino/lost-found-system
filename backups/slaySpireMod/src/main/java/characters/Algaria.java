package characters;

import basemod.abstracts.CustomPlayer;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.cards.DamageInfo;
import vfx.BattlePortraitMotion;
import vfx.CounterAttackEffect;
import vfx.AbilityAuras;
import vfx.CombatCueRenderer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.EnergyManager;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.cutscenes.CutscenePanel;
import com.megacrit.cardcrawl.helpers.CardHelper;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.screens.CharSelectInfo;
import com.megacrit.cardcrawl.unlock.UnlockTracker;
import roland.patches.AbstractCardEnum;
import roland.patches.ThmodClassEnum;

import java.util.ArrayList;

public class Algaria extends CustomPlayer implements CounterAttackEffect.Animated {
    private static final int ENERGY_PER_TURN = 3;
    //以下图片依次作用为[篝火休息处的角色背影2，篝火休息处的角色背影1，角色死亡后倒下的图片，角色平常站立时的图片]
    private static final String Algaria_SHOULDER_2 = "img/char_Roland/Algaria/shoulder2.png";
    private static final String Algaria_SHOULDER_1 = "img/char_Roland/Algaria/shoulder1.png";
    private static final String Algaria_CORPSE = "img/char_Roland/Algaria/Algaria_fallen.png";
    private static final String Algaria_STAND = "img/char_Roland/Algaria/Algaria-idle.png";
    //各种素材，不是很懂
    private static final String[] ORB_TEXTURES = new String[] { "img/UI_Roland/EPanel/1layer5.png", "img/UI_Roland/EPanel/1layer4.png", "img/UI_Roland/EPanel/1layer3.png", "img/UI_Roland/EPanel/1layer2.png", "img/UI_Roland/EPanel/1layer1.png", "img/UI_Roland/EPanel/1layer0.png", "img/UI_Roland/EPanel/1layer5d.png", "img/UI_Roland/EPanel/1layer4d.png", "img/UI_Roland/EPanel/1layer3d.png", "img/UI_Roland/EPanel/1layer2d.png", "img/UI_Roland/EPanel/1layer1d.png" };
    private static final String ORB_VFX = "img/UI_Roland/energyBlueVFX1.png";
    private static final float[] LAYER_SPEED = new float[] { -40.0F, -32.0F, 20.0F, -20.0F, 0.0F, -10.0F, -8.0F, 5.0F, -5.0F, 0.0F };


    private static final int STARTING_HP = 70;
    private static final int MAX_HP = 70;
    private static final int STARTING_GOLD = 99;
    private static final int HAND_SIZE = 0;
    private static final int ASCENSION_MAX_HP_LOSS = 5;
    //颜色
    public static final Color SILVER = CardHelper.getColor(101, 150, 238);


    // 待机图高 556，靴底为第 434 行，镰刃最低点为第 529 行（从 0 起）。
    private static final int FOOT = 556 - 435;
    private static final int SCYTHE_MARGIN = 556 - 530;
    private final BattlePortraitMotion portrait = new BattlePortraitMotion(3.32f, FOOT, SCYTHE_MARGIN, false,
            "img/char_Roland/Algaria/Algaria-hit.png");
    private static final String SLASH_PATH = "img/char_Roland/Algaria/Algaria-attack.png";
    private static Texture slashPose;
    private final Texture idle;
    private boolean resonatingScythe;


    public Algaria(String name) {
        super(name, ThmodClassEnum.Algaria_CLASS, ORB_TEXTURES, ORB_VFX, LAYER_SPEED, null, null);
        this.dialogX = this.drawX + 0.0F * Settings.scale;
        this.dialogY = this.drawY + 220.0F * Settings.scale;

        this.currentHealth = STARTING_HP;
        this.maxHealth = MAX_HP;

        initializeClass(Algaria_STAND, Algaria_SHOULDER_2, Algaria_SHOULDER_1, Algaria_CORPSE,
                getLoadout(),
                0.0F, 5.0F, 240.0F, 300.0F,
                new EnergyManager(ENERGY_PER_TURN));
        idle = img;
    }





    @Override
    public void preBattlePrep() {
        resonatingScythe = false;
        portrait.reset();
        super.preBattlePrep();
    }

    public void awakenScythe() {
        resonatingScythe = true;
    }

    public boolean hasResonatingScythe() {
        return resonatingScythe;
    }

    public boolean usesStandingPortrait() {
        return img == idle;
    }

    @Override
    public void renderPlayerImage(SpriteBatch sb) {
        boolean score = AbilityAuras.conducting(this);
        float beat = CombatCueRenderer.time();
        float bodyY = portrait.footY(this) - 5f * Settings.scale;
        float torsoX = drawX + animX, torsoY = bodyY;
        if (usesStandingPortrait()) {
            torsoX += (flipHorizontal ? -1f : 1f) * Settings.scale * portrait.poseOffset(66f, 22f);
            torsoY += Settings.scale * portrait.poseOffset(-30f, -20f);
        }
        AbilityAuras.burningWings(sb, this, beat, torsoX, torsoY);
        if (score) AbilityAuras.score(sb, this, bodyY, beat, false);
        if (usesStandingPortrait()) {
            if (portrait.isAttacking() && slashPose == null) slashPose = ImageMaster.loadImage(SLASH_PATH);
            portrait.render(sb, this, 0, portrait.isAttacking() ? slashPose : null, FOOT,
                    patches.CombatCuePatches.showWeaponNotes(this));
        } else {
            super.renderPlayerImage(sb);
        }
        if (score) AbilityAuras.score(sb, this, bodyY, beat, true);
        AbilityAuras.dissonance(sb, this, beat, torsoX, torsoY);
    }

    @Override
    public void useCounterAttackAnimation() {
        if (usesStandingPortrait()) portrait.startCounterAttack();
        else super.useFastAttackAnimation();
    }

    @Override
    public void useFastAttackAnimation() {
        if (usesStandingPortrait()) portrait.startAttack();
        else super.useFastAttackAnimation();
    }

    @Override
    public void update() {
        super.update();
        portrait.advance(Gdx.graphics.getDeltaTime());
    }

    @Override
    public void damage(DamageInfo info) {
        int hp = currentHealth, block = currentBlock;
        super.damage(info);
        portrait.onDamage(this, info, hp, block);
    }

    @Override
    public ArrayList<String> getStartingDeck() {
        ArrayList<String> retVal = new ArrayList<>();
        retVal.add("Algaria_Strike");
        retVal.add("Algaria_Strike");
        retVal.add("Algaria_Strike");
        retVal.add("Algaria_Strike");
        retVal.add("Algaria_Strike");
        retVal.add("Algaria_Defend");
        retVal.add("Algaria_Defend");
        retVal.add("Algaria_Defend");
        retVal.add("Algaria_Defend");
        retVal.add("Resonating_Algaria");
        retVal.add("BandInChief_Algaria");
        return retVal;
    }

    @Override
    public ArrayList<String> getStartingRelics() {
        ArrayList<String> retVal = new ArrayList<>();
        retVal.add("Headdress");
        UnlockTracker.markRelicAsSeen("Headdress");
        return retVal;
    }

    @Override
    public CharSelectInfo getLoadout() {
        String title = "";
        String flavor = "";
        if (Settings.language == Settings.GameLanguage.ZHS) {
            title = "残响乐团总指挥";
            flavor = "本应陨落于图书馆的阿尔加利亚于废墟中苏醒。在环视四周后，发现除了散落着的由团员化成的书籍外，还有一座高塔矗立在面前......";
        } else {
            title = "Argalia";
            flavor = "Argalia, who was meant to perish in the library, awakens from the ruins. As he looks around, NL he finds not only scattered books that were once his bandmates, but also a towering spire standing before him...";
        }

        return new CharSelectInfo(title, flavor, STARTING_HP, MAX_HP, HAND_SIZE, STARTING_GOLD, ASCENSION_MAX_HP_LOSS, this, getStartingRelics(), getStartingDeck(), false);
    }

    @Override
    public String getTitle(PlayerClass playerClass) {
        if (Settings.language == Settings.GameLanguage.ZHS) {
            return "阿尔加利亚";
        } else {
            return "Argalia";
        }
    }

    @Override
    public AbstractCard.CardColor getCardColor() {
        return AbstractCardEnum.Algaria_COLOR;
    }

    @Override
    public Color getCardRenderColor() {
        return SILVER;
    }

    @Override
    public AbstractCard getStartCardForEvent() {
        return null;
    }

    @Override
    public Color getCardTrailColor() {
        return SILVER;
    }

    @Override
    public int getAscensionMaxHPLoss() {
        return ASCENSION_MAX_HP_LOSS;
    }

    @Override
    public BitmapFont getEnergyNumFont() {
        return FontHelper.energyNumFontBlue;
    }

    @Override
    public void doCharSelectScreenSelectEffect() {

    }
    public void updateOrb(int orbCount) {
        this.energyOrb.updateOrb(orbCount);
    }

    @Override
    public String getCustomModeCharacterButtonSoundKey() {
        return null;
    }

    @Override
    public String getLocalizedCharacterName() {
        String char_name;
        if (Settings.language == Settings.GameLanguage.ZHS) {
            char_name = "阿尔加利亚";
        } else {
            char_name = "Argalia";
        }
        return char_name;
    }

    @Override
    public AbstractPlayer newInstance() {
        return (AbstractPlayer)new Algaria(this.name);
    }

    // 碎心图片
    @Override
    public ArrayList<CutscenePanel> getCutscenePanels() {
        ArrayList<CutscenePanel> panels = new ArrayList<>();
        // 有两个参数的，第二个参数表示出现图片时播放的音效
        panels.add(new CutscenePanel("img/char_Roland/Algaria_Victory_1.png"));
        panels.add(new CutscenePanel("img/char_Roland/Algaria_Victory_2.png"));
        return panels;
    }

    @Override
    public String getSpireHeartText() {
        if (Settings.language == Settings.GameLanguage.ZHS) {
            return "阿尔加利亚着向着前方走去......";
        } else {
            return "Argalia walked forward...";
        }
    }

    @Override
    public Color getSlashAttackColor() {
        return SILVER;
    }

    public AbstractGameAction.AttackEffect[] getSpireHeartSlashEffect() {
        return new AbstractGameAction.AttackEffect[] { AbstractGameAction.AttackEffect.BLUNT_LIGHT, AbstractGameAction.AttackEffect.BLUNT_HEAVY, AbstractGameAction.AttackEffect.BLUNT_LIGHT, AbstractGameAction.AttackEffect.BLUNT_HEAVY, AbstractGameAction.AttackEffect.BLUNT_HEAVY, AbstractGameAction.AttackEffect.BLUNT_LIGHT };
    }

    @Override
    public String getVampireText() {
        if (Settings.language == Settings.GameLanguage.ZHS) {
            return "小哥，要不要感受高塔的温暖";
        } else {
            return "Hey there. Want to feel the warmth of the tower?";
        }
    }

    public void applyEndOfTurnTriggers() {
        super.applyEndOfTurnTriggers();
    }

}

