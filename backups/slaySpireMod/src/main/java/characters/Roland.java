package characters;

import basemod.abstracts.CustomPlayer;
import com.badlogic.gdx.Gdx;
import com.megacrit.cardcrawl.cards.DamageInfo;
import vfx.BattlePortraitMotion;
import vfx.CounterAttackEffect;
import vfx.RolandWeaponPose;
import powers.DarkSlientCount;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import relics.DarkMask_relics;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.EnergyManager;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.cutscenes.CutscenePanel;
import com.megacrit.cardcrawl.helpers.CardHelper;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.screens.CharSelectInfo;
import com.megacrit.cardcrawl.unlock.UnlockTracker;
import roland.patches.ThmodClassEnum;
import roland.patches.AbstractCardEnum;
import java.util.ArrayList;

public class Roland extends CustomPlayer implements CounterAttackEffect.Animated {
    private static final int ENERGY_PER_TURN = 3;
    //以下图片依次作用为[篝火休息处的角色背影2，篝火休息处的角色背影1，角色死亡后倒下的图片，角色平常站立时的图片]
    private static final String Roland_SHOULDER_2 = "img/char_Roland/shoulder2.png";
    private static final String Roland_SHOULDER_1 = "img/char_Roland/shoulder1.png";
    private static final String Roland_CORPSE = "img/char_Roland/fallen.png";
    private static final String Roland_STAND = "img/char_Roland/Roland.png";
    private static final String MASKED_STAND = "img/char_Roland/Roland_mask.png";
    //各种素材，不是很懂
    private static final String[] ORB_TEXTURES = new String[] { "img/UI_Roland/EPanel/layer5.png", "img/UI_Roland/EPanel/layer4.png", "img/UI_Roland/EPanel/layer3.png", "img/UI_Roland/EPanel/layer2.png", "img/UI_Roland/EPanel/layer1.png", "img/UI_Roland/EPanel/layer0.png", "img/UI_Roland/EPanel/layer5d.png", "img/UI_Roland/EPanel/layer4d.png", "img/UI_Roland/EPanel/layer3d.png", "img/UI_Roland/EPanel/layer2d.png", "img/UI_Roland/EPanel/layer1d.png" };
    private static final String ORB_VFX = "img/UI_Roland/energyBlueVFX.png";
    private static final float[] LAYER_SPEED = new float[] { -40.0F, -32.0F, 20.0F, -20.0F, 0.0F, -10.0F, -8.0F, 5.0F, -5.0F, 0.0F };


    private static final int STARTING_HP = 70;
    private static final int MAX_HP = 70;
    private static final int STARTING_GOLD = 99;
    private static final int HAND_SIZE = 0;
    private static final int ASCENSION_MAX_HP_LOSS = 5;
    //颜色
    public static final Color SILVER = CardHelper.getColor(201, 201, 201);


    private final BattlePortraitMotion portrait = new BattlePortraitMotion(2.85f, 5, 5, true,
            "img/char_Roland/Roland-hit.png", "img/char_Roland/Roland-mask-hit.png");
    private final Texture bareFace;
    private static Texture maskedFace;
    private RolandWeaponPose attackPose = RolandWeaponPose.DURANDAL;
    private boolean cardPlaysOwnAttack;
    private AbstractRoom maskedInRoom;

    public Roland(String name) {
        super(name, ThmodClassEnum.Roland_CLASS, ORB_TEXTURES, ORB_VFX, LAYER_SPEED, null, null);
        this.dialogX = this.drawX + 0.0F * Settings.scale;
        this.dialogY = this.drawY + 220.0F * Settings.scale;

        this.currentHealth = STARTING_HP;
        this.maxHealth = MAX_HP;

        initializeClass(Roland_STAND, Roland_SHOULDER_2, Roland_SHOULDER_1, Roland_CORPSE,
                getLoadout(),
                0.0F, 5.0F, 240.0F, 300.0F,
                new EnergyManager(ENERGY_PER_TURN));
        bareFace = img;
    }

    public static void wearMaskForCombat(AbstractCreature wearer) {
        if (wearer instanceof Roland && AbstractDungeon.currMapNode != null) {
            ((Roland) wearer).maskedInRoom = AbstractDungeon.getCurrRoom();
        }
    }

    @Override
    public void preBattlePrep() {
        maskedInRoom = null;
        portrait.reset();
        super.preBattlePrep();
    }

    public boolean usesStandingPortrait() {
        return img == bareFace || (maskedFace != null && img == maskedFace);
    }

    public boolean hasFuriosoInHand() {
        return hand.findCardById(cards.Furious_Roland.ID) != null;
    }

    @Override
    public void renderPlayerImage(SpriteBatch sb) {
        AbstractRoom room = AbstractDungeon.currMapNode == null ? null : AbstractDungeon.getCurrRoom();
        boolean fighting = room != null && room.phase == AbstractRoom.RoomPhase.COMBAT && !room.isBattleOver;
        boolean inHand = fighting && hasFuriosoInHand();
        if (inHand) maskedInRoom = room;
        boolean masked = hasRelic(DarkMask_relics.ID) || (fighting && maskedInRoom == room);
        if (usesStandingPortrait()) {
            if (masked && maskedFace == null) maskedFace = ImageMaster.loadImage(MASKED_STAND);
            img = masked ? maskedFace : bareFace;
        }

        boolean ready = inHand && !AbstractDungeon.isScreenUp;
        vfx.AbilityAuras.revengeSmoke(sb, this);
        // 背层在 EchoView.render 中先于所有残像绘制。
        if (usesStandingPortrait()) {
            int skin = masked ? 1 : 0;
            portrait.renderWeapon(sb, this, skin, fighting && portrait.isAttacking() ? attackPose : null);
        } else {
            super.renderPlayerImage(sb);
        }
        if (ready) vfx.CombatCueRenderer.aura(sb, this, true);
    }


    @Override
    public void useCounterAttackAnimation() {
        if (usesStandingPortrait()) {
            attackPose = RolandWeaponPose.DURANDAL;
            portrait.startCounterAttack();
        }
        else super.useFastAttackAnimation();
    }

    @Override
    public void useCard(AbstractCard card, AbstractMonster target, int energyOnUse) {
        // 引擎在写入 cardInUse 前会先调用通用挥击。九页按命中播，Furioso 自带整套演出。
        boolean previous = cardPlaysOwnAttack;
        cardPlaysOwnAttack = DarkSlientCount.isWorkshopPage(card.cardID) || card instanceof cards.Furious_Roland;
        try {
            super.useCard(card, target, energyOnUse);
        } finally {
            cardPlaysOwnAttack = previous;
        }
    }

    public void playWeaponAttack(RolandWeaponPose pose) {
        if (!usesStandingPortrait() || isDead || isDying) return;
        attackPose = pose;
        portrait.startAttack();
    }

    @Override
    public void useFastAttackAnimation() {
        if (usesStandingPortrait()) {
            if (!cardPlaysOwnAttack) playWeaponAttack(RolandWeaponPose.DURANDAL);
        } else {
            super.useFastAttackAnimation();
        }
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
        retVal.add("Strike_Roland");
        retVal.add("Strike_Roland");
        retVal.add("Strike_Roland");
        retVal.add("Strike_Roland");
        retVal.add("Strike_Roland");
        retVal.add("Defend_Roland");
        retVal.add("Defend_Roland");
        retVal.add("Defend_Roland");
        retVal.add("Defend_Roland");
        retVal.add("Defend_Roland");
        retVal.add("Durandal_Roland");
        retVal.add("Assault_Roland");
        return retVal;
    }

    @Override
    public ArrayList<String> getStartingRelics() {
        ArrayList<String> retVal = new ArrayList<>();
        retVal.add("DarkSlientGloves");
        UnlockTracker.markRelicAsSeen("DarkSlientGloves");
        return retVal;
    }

    @Override
    public CharSelectInfo getLoadout() {
        String title = "";
        String flavor = "";
        if (Settings.language == Settings.GameLanguage.ZHS) {
            title = "罗兰";
            flavor = "在图书馆完成接待后的牢罗突然被一股神秘力量包围，等他回过神来时，一座高耸的尖塔，屹立在他面前。";
        } else {
            title = "Roland";
            flavor = "After finishing his duty at the library, Roland was suddenly engulfed by a mysterious force. NL When he came to, a towering spire stood before him.";
        }

        return new CharSelectInfo(title, flavor, STARTING_HP, MAX_HP, HAND_SIZE, STARTING_GOLD, ASCENSION_MAX_HP_LOSS, this, getStartingRelics(), getStartingDeck(), false);
    }

    @Override
    public String getTitle(PlayerClass playerClass) {
        if (Settings.language == Settings.GameLanguage.ZHS) {
            return "罗兰";
        } else {
            return "Roland";
        }
    }

    @Override
    public AbstractCard.CardColor getCardColor() {
        return AbstractCardEnum.Roland_COLOR;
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
            char_name = "罗兰";
        } else {
            char_name = "Roland";
        }
        return char_name;
    }

    @Override
    public AbstractPlayer newInstance() {
        return (AbstractPlayer)new Roland(this.name);
    }

    // 碎心图片
    @Override
    public ArrayList<CutscenePanel> getCutscenePanels() {
        ArrayList<CutscenePanel> panels = new ArrayList<>();
        // 有两个参数的，第二个参数表示出现图片时播放的音效
        panels.add(new CutscenePanel("img/char_Roland/Roland_Victory1.png"));
        panels.add(new CutscenePanel("img/char_Roland/Roland_Victory2.png"));
        panels.add(new CutscenePanel("img/char_Roland/Roland_Victory3.png"));
        return panels;
    }

    @Override
    public String getSpireHeartText() {
        if (Settings.language == Settings.GameLanguage.ZHS) {
            return "罗兰将杜兰达尔握在手上向着前方走去......";
        } else {
            return "Roland grips Durandal tightly and walks forward into the unknown...";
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
