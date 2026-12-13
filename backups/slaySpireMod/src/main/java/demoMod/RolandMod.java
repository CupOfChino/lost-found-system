package demoMod;

import actlikeit.dungeons.CustomDungeon;
import basemod.BaseMod;
import basemod.interfaces.*;
import cards.*;
import cards.Algaria.*;
import cards.optionCards.*;
import characters.Algaria;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardHelper;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.Keyword;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.potions.Elixir;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.unlock.UnlockTracker;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndAddToDrawPileEffect;
import patches.*;
import roland.patches.AbstractCardEnum;
import roland.patches.ThmodClassEnum;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;

import characters.Roland;

import powers.DarkSlientCount;
import relics.*;

@SpireInitializer
public class RolandMod implements RelicGetSubscriber, PostPowerApplySubscriber, PostExhaustSubscriber, PostBattleSubscriber, OnStartBattleSubscriber, PostDungeonInitializeSubscriber, EditCharactersSubscriber, PostInitializeSubscriber, EditRelicsSubscriber, EditCardsSubscriber, EditStringsSubscriber, OnCardUseSubscriber, EditKeywordsSubscriber, OnPowersModifiedSubscriber, PostDrawSubscriber, PostEnergyRechargeSubscriber {

    private static final String MOD_BADGE = "img/UI_Roland/badge.png";
    //攻击、技能、能力牌的图片(512)
    private static final String ATTACK_CC = "img/512/bg_attack_Roland_s.png";
    private static final String ATTACK_AA = "img/512/Algaria/bg_attack_Algaria_s.png";
    private static final String SKILL_CC = "img/512/bg_skill_Roland_s.png";
    private static final String SKILL_AA = "img/512/Algaria/bg_skill_Algaria_s.png";
    private static final String POWER_CC = "img/512/bg_power_Roland_s.png";
    private static final String POWER_AA = "img/512/Algaria/bg_power_Algaria_s.png";
    private static final String ENERGY_ORB_CC = "img/512/RolandOrb.png";
    private static final String ENERGY_ORB_AA = "img/512/Algaria/Algaria_orb.png";
    //攻击、技能、能力牌的图片(1024)
    private static final String ATTACK_CC_PORTRAIT = "img/1024/bg_attack_Roland.png";
    private static final String ATTACK_AA_PORTRAIT = "img/1024/Algaria/bg_attack_Algaria.png";
    private static final String SKILL_CC_PORTRAIT = "img/1024/bg_skill_Roland.png";
    private static final String SKILL_AA_PORTRAIT = "img/1024/Algaria/bg_skill_Algaria.png";
    private static final String POWER_CC_PORTRAIT = "img/1024/bg_power_Roland.png";
    private static final String POWER_AA_PORTRAIT = "img/1024/Algaria/bg_power_Algaria.png";
    private static final String ENERGY_ORB_CC_PORTRAIT = "img/1024/RolandOrb.png";
    private static final String ENERGY_ORB_AA_PORTRAIT = "img/1024/Algaria/Algaria_orb.png";
    public static final String CARD_ENERGY_ORB = "img/UI_Roland/energyOrb.png";
    public static final String CARD_ENERGY_ORB_AA = "img/UI_Roland/energyOrb.png";
    //选英雄界面的角色图标、选英雄时的背景图片
    private static final String MY_CHARACTER_BUTTON = "img/charSelect/RolandButton.png";
    private static final String MY_CHARACTER_BUTTON_AA = "img/charSelect/AlgariaButton.png";
    private static final String MARISA_PORTRAIT = "img/charSelect/RolandPortrait.png";
    private static final String MARISA_PORTRAIT_AA = "img/charSelect/AlgariaPortrait.png";
    public static final Color SILVER = CardHelper.getColor(201, 201, 201);
    public static final Color ALGARIA = CardHelper.getColor(101, 150, 238);
    private ArrayList<AbstractCard> cardsToAdd = new ArrayList<>();
    public static ArrayList<AbstractCard> recyclecards = new ArrayList<>();

    public static final String MY_MUSIC_KEY = "MY_MUSIC_KEY";
    public static final String MY_MUSIC_KEY2 = "MY_MUSIC_KEY2";

    public static final String MY_MUSIC_KEY3 = "MY_MUSIC_KEY3";




    public RolandMod() {
        //构造方法，初始化各种参数
        BaseMod.subscribe(this);
        BaseMod.addColor(AbstractCardEnum.Roland_COLOR, SILVER, SILVER, SILVER, SILVER, SILVER, SILVER, SILVER,
                ATTACK_CC, SKILL_CC, POWER_CC, ENERGY_ORB_CC,
                ATTACK_CC_PORTRAIT, SKILL_CC_PORTRAIT, POWER_CC_PORTRAIT, ENERGY_ORB_CC_PORTRAIT, CARD_ENERGY_ORB);

        BaseMod.addColor(AbstractCardEnum.Algaria_COLOR, ALGARIA, ALGARIA, ALGARIA, ALGARIA, ALGARIA, ALGARIA, ALGARIA,
                ATTACK_AA, SKILL_AA, POWER_AA, ENERGY_ORB_AA,
                ATTACK_AA_PORTRAIT, SKILL_AA_PORTRAIT, POWER_AA_PORTRAIT, ENERGY_ORB_AA_PORTRAIT, CARD_ENERGY_ORB_AA);


        BaseMod.addSaveField("roland:orlando", new roland.echo.OrlandoSave());

        MusicManager.getInstance(); //背景+音乐
    }


    @Override
    public void receiveEditCharacters() {
        //添加角色到MOD中
        BaseMod.addCharacter((AbstractPlayer)new Roland("Roland"), MY_CHARACTER_BUTTON, MARISA_PORTRAIT, ThmodClassEnum.Roland_CLASS);
        BaseMod.addCharacter(new Algaria("Algaria"), MY_CHARACTER_BUTTON_AA, MARISA_PORTRAIT_AA, ThmodClassEnum.Algaria_CLASS);
    }
    //初始化整个MOD,一定不能删
    public static void initialize() {
        new RolandMod();
    }

    @Override
    public void receiveEditCards() {
        CardArtLayout.register(ATTACK_CC, ATTACK_CC_PORTRAIT);
        //将卡牌批量添加
        loadCardsToAdd();
        Iterator<AbstractCard> var1 = this.cardsToAdd.iterator();
        while (var1.hasNext()) {
            AbstractCard card = var1.next();
            BaseMod.addCard(card);
        }
    }

    @Override
    public void receivePostExhaust(AbstractCard c) {}

    @Override
    public void receivePostPowerApplySubscriber(AbstractPower pow, AbstractCreature target, AbstractCreature owner) {

    }



    @Override
    public void receivePowersModified() {}


    @Override
    public void receivePostDungeonInitialize() {
        removeElixirFromShopAndRewardPools();
    }

    private void removeElixirFromShopAndRewardPools() {

        // 清理奖励药水池
        AbstractDungeon.bossRelicPool.removeIf(relic -> relic.equals(Elixir.POTION_ID));
        AbstractDungeon.commonRelicPool.removeIf(relic -> relic.equals(Elixir.POTION_ID));
        AbstractDungeon.uncommonRelicPool.removeIf(relic -> relic.equals(Elixir.POTION_ID));
        AbstractDungeon.rareRelicPool.removeIf(relic -> relic.equals(Elixir.POTION_ID));

    }

    @Override
    public void receivePostDraw(AbstractCard arg0) {}

    private static String loadJson(String jsonPath) {
        return Gdx.files.internal(jsonPath).readString(String.valueOf(StandardCharsets.UTF_8));
    }


    @Override
    public void receiveEditKeywords() {
        BaseMod.addKeyword("roland", "残像", new String[]{"残像"}, "无法被选为攻击目标的友方。再次唤起同名残像时，触发 #y重现 。达到上限后，唤起其他残像时选择一个替换。");
        BaseMod.addKeyword("roland", "重现", new String[]{"重现"}, "立刻触发该残像的特殊效果。不会重置能量或每回合的触发次数。");
        if (Settings.language == Settings.GameLanguage.ZHS) {
            for (roland.echo.Kind kind : roland.echo.Kind.values()) {
                // 尖塔的中文分词先转为小写，牌面和提示标题保留 Zwei 的大写。
                String key = kind.name.toLowerCase(java.util.Locale.ROOT);
                String[] names = key.equals(kind.name) ? new String[]{key} : new String[]{key, kind.name};
                BaseMod.addKeyword("roland", kind.name, names, kind.tip);
            }
            BaseMod.addKeyword("roland", "消散", new String[]{"消散"}, "移除这个 #y残像 和它身上的效果。");
            BaseMod.addKeyword("roland", "协同攻击", new String[]{"协同攻击"}, "让每个 #y残像 按牌面基础伤害攻击该敌人，触发各自的 #y交战 效果。");
            BaseMod.addKeyword("roland", "漆黑之束", new String[]{"漆黑之束"}, "每当你打出攻击牌时，该残像失去 #b1 层漆黑之束，进行一次基础伤害为 #b5 点的攻击。不触发 #y交战 效果。");
            BaseMod.addKeyword("roland", "纯白圆舞曲", new String[]{"纯白圆舞曲"}, "若漆黑噤默残像在场，她对所有敌人造成 #b10 点伤害，你获得 #b10 点 #y格挡 。");
            BaseMod.addKeyword("roland", "漆黑噤默计数", new String[]{"漆黑噤默计数"}, "本轮已使用的不同 #y漆黑噤默书页 的数量。集齐 #b9 种后获得 #yFurioso 。");
        }
        BaseMod.addKeyword("roland", "Echo", new String[]{"echo"}, "An untargetable ally. Summon it again to trigger its Reprise.");
        BaseMod.addKeyword("roland", "Reprise", new String[]{"reprise"}, "Trigger an Echo's special effect without resetting its energy or limits.");
        //Gson gson = new Gson();
        //String jsonPath = "localization/Roland_keywords-zh.json";
       // String json = Gdx.files.internal(jsonPath).readString(String.valueOf(StandardCharsets.UTF_8));
        //Keyword[] keywords = gson.fromJson(json, Keyword[].class);
        //if (keywords != null) {
            //for (Keyword keyword : keywords) {
           //     BaseMod.addKeyword("roland", keyword.NAMES[0], keyword.NAMES, keyword.DESCRIPTION);
           // }
       // }
        BaseMod.addKeyword("roland", "BlackSilencePage", new String[]{"black_silence_page"}, "Gain #y1 counter when you play #yBlack #ySilence's #yPage.  When the counter reaches #y9 , gain  #yFurioso .");
        BaseMod.addKeyword("roland", "Durandal", new String[]{"durandal"}, "At the start of your turn, consume half of this effect's stacks to gain #yStrength ( #yup #yto #y5). #rThe #rstacks #rhave #rno #rupper #rlimit.");
        BaseMod.addKeyword("roland", "Counterattack", new String[]{"counterattack"}, "Deal damage to the attacker when #yattacked, and #yreduce #yincoming #ydamage #yby #yspending #yCounter #yvalue.");
        BaseMod.addKeyword("roland", "Dizziness", new String[]{"dizziness"}, "Your dealt damage is reduced by #y100%!");
        BaseMod.addKeyword("roland", "Finisher", new String[]{"finisher"}, "Your next #yX Attack cards deal double damage.");
        BaseMod.addKeyword("roland", "Burn", new String[]{"burn"}, "Take #ydamage #yequal #yto #ythis #ydebuff's #yamount at the end of your turn.");
        BaseMod.addKeyword("roland", "BladeOfSearingHeat", new String[]{"blade_of_searing_heat"}, "Apply #yX Burn whenever you deal unblocked damage.");
        BaseMod.addKeyword("roland", "Recollection", new String[]{"recollection", "memories_of_her"}, "#yGain #yX #yDurandal when playing an #yAttack, #ydraw #y1 #ycard when playing a #ySkill, and #yheal #yX #yHP when playing a #yPower. X equals this #yeffect's #yamount.");
        BaseMod.addKeyword("roland", "AssignedTarget", new String[]{"assigned_target"}, "Each stack adds 1 damage and grants 1 Durandal on each hit by Roland or his Echoes.");
        BaseMod.addKeyword("roland", "MadOrlando", new String[]{"mad_or_lando"}, " #yDurandal no longer decreases. At the start of your turn, gain #y2 #yDurandal . At the end of your turn, deal #yDurandal #y+ #y2 damage to all enemies.");
        BaseMod.addKeyword("roland", "Vengeance", new String[]{"vengeance"}, "#yCounter will not be removed at the start of your turn, and #yCounter #ydamage is increased by #y1.5x.");
        BaseMod.addKeyword("roland", "DefensiveCounter", new String[]{"defensive_counter"}, "At the end of your turn, gain #yCounter equal to this effect's amount.");
        BaseMod.addKeyword("roland", "Pinocchio", new String[]{"pinocchio"}, "At the start of your turn and after playing any card, randomly change the #ycost , #ytype , and #yupgrade state of all cards in your hand.");
        BaseMod.addKeyword("roland", "FourTrigrams", new String[]{"four_trigrams"}, "Gam, Geon, Gam, Ri (originally from Library of Ruina).");
        BaseMod.addKeyword("roland", "TrigramEffects", new String[]{"trigram_effects"}, "If you have #yGeon , increase damage by #yGeon #yx #y2. If you have #yGon , gain #yGon #yx #y5 #yBlock. If you have #yGam, #yrestore #yGam #y[E]. If you have #yRi , #ydraw #yRi #ycards.");
        BaseMod.addKeyword("roland", "PowerNull", new String[]{"power_null"}, "This card cannot benefit from #yStrength increases.");
        BaseMod.addKeyword("roland", "Smoke", new String[]{"smoke"}, "Each stack increases incoming damage by #y5%. Gain #y1 #ytemporary #yStrength if you have #y10 or more stacks.");
        BaseMod.addKeyword("roland", "Tremor", new String[]{"tremor"}, "#y#rTremor is a necessary condition for triggering #ythe #yMental_Tremor. When applied, if the #ytarget has Block then there is a #ychance of failure.");

        BaseMod.addKeyword("roland", "Vibration", new String[]{"vibration"}, " #yMental_tremor The required state of the trigger");
        BaseMod.addKeyword("roland", "Resonance", new String[]{"resonance"}, "When you play a card targeting enemies, trigger once if any target's #yTremor is within #b1 of your pre-play #yEnergy. Each hit of that card deals #b2 additional damage.");
        BaseMod.addKeyword("roland", "Echo Ensemble", new String[]{"echo_ensemble"}, "This card belongs to the #yEcho_Ensemble category.");
        BaseMod.addKeyword("roland", "Thought Gear", new String[]{"thought_gear"}, "Each stack of #yThought_Gear #yincreases #ydamage dealt by #y1.5% and #yreduces #ydamage taken by #y1.5%; up to 30 stacks.");
        BaseMod.addKeyword("roland", "Ingredient", new String[]{"ingredient"}, "#yEach #ystack #yincreases #ydamage #ytaken #yby #y1. If an enemy is killed with this effect active, the killer gains #ymax HP equal to three times the number of stacks.");
        BaseMod.addKeyword("roland", "Bremen Band", new String[]{"bremen_band"}, "For each member of the #yBremen_Band (#yHoohey, #yWanwu, #yGugu), increase damage by #y3 and #ystatus application amount by 1.");
        BaseMod.addKeyword("roland", "Mermaid Miss", new String[]{"mermaid_miss"}, "Consume #yall #yenergy, reducing all enemies' #yStrength for the turn.");
        BaseMod.addKeyword("roland", "Mr Blade", new String[]{"mr_blade"}, "Consume all energy, dealing multiple attacks to all enemies.");
        BaseMod.addKeyword("roland", "Puppet Strings", new String[]{"puppet_strings"}, "At 5 stacks, take #r300 damage per turn.");
        BaseMod.addKeyword("roland", "Blood", new String[]{"blood"}, "A resource that some cards require to be consumed.");
        BaseMod.addKeyword("roland", "Light Contract", new String[]{"light_contract"}, "At the start of your turn, #ydouble #yyour #yEnergy. At the end of your turn, #rlose #r5 #rHP #rfor #reach #rremaining #renergy.");
        BaseMod.addKeyword("roland", "Strength Contract", new String[]{"strength_contract"}, "#yGain #y2 #gDexterity. At the start of each turn, #ygain #y4 #gtemporary #gStrength. Take #r4 #radditional #rdamage #rfrom #rattacked.");
        BaseMod.addKeyword("roland", "Speed Contract", new String[]{"speed_contract"}, "At the start of your turn, #ydraw #y3 #yadditional #ycards. #rYou #rcan't #rdraw #rcards for the rest of the turn.");
        BaseMod.addKeyword("roland", "Amplify Contract", new String[]{"amplify_contract"}, "At the start of each turn, select a random card cost. #yWhen #yplaying #ya #ycard #ywith #ythe #yselected #ycost #ythis #yturn, #yplay #yit #yagain. Playing a card that does not meet the criteria results in a #r50% #rchance #rto #rlose #r6 #rHP.");
        BaseMod.addKeyword("roland", "Freedom Contract", new String[]{"freedom_contract"}, "At the start of each turn, select a random card cost. #yCards #ywith #ythe #yselected #ycost #yhave #ytheir #ycost #yreduced #yto #y0 #ythis #yturn. Playing #rnon-zero-cost cards results in #rlosing #r6 #rHP.");


        BaseMod.addKeyword("roland", "漆黑噤默书页", new String[]{"漆黑噤默书页"}, "每使用一种不同的书页， #y漆黑噤默计数 增加 #b1 。集齐 #b9 种后获得 #yFurioso 。");
        BaseMod.addKeyword("roland", "杜兰达尔", new String[]{"杜兰达尔"}, "回合开始时消耗一半层数来获取消耗层数的一半点 #y临时力量 （ #y最大5点 ）（ #r消耗层数无上限 ）。");
        BaseMod.addKeyword("roland", "反击", new String[]{"反击"}, "受到攻击时对敌人造成伤害并减少对应层数来降低受到的伤害。");
        BaseMod.addKeyword("roland", "眩晕", new String[]{"眩晕"}, "造成的伤害降低 #y100%！");
        BaseMod.addKeyword("roland", "收尾", new String[]{"收尾"}, "使用的下 #yX张攻击牌 造成双倍伤害。");
        BaseMod.addKeyword("roland", "烧伤", new String[]{"烧伤"}, "回合结束时受到等同于层数的伤害。");
        BaseMod.addKeyword("roland", "燃烧刀", new String[]{"燃烧刀"}, "造成未被格挡的伤害时施加 #yX层烧伤 。");
        BaseMod.addKeyword("roland", "回忆", new String[]{"回忆", "与她的回忆"}, "本回合，每当你打出攻击牌，获得等同于层数的 #y杜兰达尔 。打出技能牌时抽 #b1 张牌。打出能力牌时回复等同于层数的生命。");
        BaseMod.addKeyword("roland", "委托目标", new String[]{"委托目标"}, "罗兰或 #y残像 每次命中该敌人时，每层使其多受到 #b1 点伤害，并使罗兰获得 #b1 层 #y杜兰达尔 。");
        BaseMod.addKeyword("roland", "疯狂的奥兰多", new String[]{"疯狂的奥兰多"}, " #y杜兰达尔 不再减少，回合开始时获得 #y2层 #y杜兰达尔 ;回合结束时对所有敌人造成 #y杜兰达尔 #y+2 伤害");
        BaseMod.addKeyword("roland", "复仇", new String[]{"复仇"}, " #y反击 在回合开始时将不再移除； #y反击 的伤害提升1.5倍 ");
        BaseMod.addKeyword("roland", "防守反击", new String[]{"防守反击"}, "  回合结束时获得此效果层数反击  ");
        BaseMod.addKeyword("roland", "撒谎", new String[]{"撒谎"}, " 回合开始以及每次打出手牌时，都可能会变更所有手牌的费用、标签、和升级状态 ");
        BaseMod.addKeyword("roland", "四卦", new String[]{"四卦"}, " 干、坤、坎、离（来源于废墟图书馆） ");
        BaseMod.addKeyword("roland", "四卦加成", new String[]{"四卦加成"}, " 有 #y干 时， #y伤害 提升等同于 #y干 层数*2 NL 有 #y坤 时，获得等同于 #y坤 层数*5的 #y格挡 NL 有 #y坎 时，恢复等同于 #y坎 层数的 [E] NL 有 #y离 时，抽取等同于 #y离 层数的 #y卡牌 ");
        BaseMod.addKeyword("roland", "威力无效", new String[]{"威力无效"}, " 不会受到 #y力量 加成 ");
        BaseMod.addKeyword("roland", "烟气", new String[]{"烟气"}, "每层使受到的攻击伤害增加 #b5% ，最多 #b20 层。达到 #b10 层时获得 #b1 点 #y临时力量 。");

        BaseMod.addKeyword("roland", "震颤", new String[]{"震颤"}, " #y心灵震颤 触发的必要条件； 施加时若 #y目标拥有格挡 则 #y概率失败 ");
        BaseMod.addKeyword("roland", "心灵震颤", new String[]{"心灵震颤"}, "对敌出牌前，#y能量 与目标 #y震颤 层数相差至多 #b1 时触发。群体牌有任一目标符合即触发一次。该牌每次造成伤害 #b+2 。");
        BaseMod.addKeyword("roland", "残响乐团", new String[]{"残响乐团"}, " 此卡牌属于 #y残响乐团 类别 ");
        BaseMod.addKeyword("roland", "思想齿轮", new String[]{"思想齿轮"}, " 每一层 #y思想齿轮 使得 #y造成的伤害 提高 #y1.5% ； #y受到的伤害 降低 #y1.5% ；至多30层 ");
        BaseMod.addKeyword("roland", "食材", new String[]{"食材"}, " 每一层使受到的伤害+1；带有此效果被 #y开饭 击杀时，使击杀者获得该效果 #y层数x3 的 #y最大生命值 ");
        BaseMod.addKeyword("roland", "不来梅乐队", new String[]{"不来梅乐队"}, " 每拥有一名 #y不来梅乐队成员（吼嘿、汪呜、咕哦） ，伤害提高 #y3 点 ， #y状态施加量+1 ");
        BaseMod.addKeyword("roland", "美人鱼小姐", new String[]{"美人鱼小姐"}, " 消耗所有能量，令所有敌人本回合力量下降 ");
        BaseMod.addKeyword("roland", "利刃先生", new String[]{"利刃先生"}, " 消耗所有能量，对所有敌人造成多次伤害 ");
        BaseMod.addKeyword("roland", "傀儡线", new String[]{"傀儡线"}, " 层数达到5层时，每回合受到300点伤害 ");
        BaseMod.addKeyword("roland", "鲜血", new String[]{"鲜血"}, " 部分卡牌需要消耗的资源 ");
        BaseMod.addKeyword("roland", "光明合同", new String[]{"光明合同"}, " 回合开始时，将你的 #y能量翻倍 ；回合结束时， #r每剩余一点能量就会失去5点生命值 ");
        BaseMod.addKeyword("roland", "力量合同", new String[]{"力量合同"}, "  获得2点 #y敏捷 ； 每回合开始获得 #y4点临时力量 ； 你 #r受到的所有伤害+4点  ");
        BaseMod.addKeyword("roland", "神速合同", new String[]{"神速合同"}, " 回合开始时， #y额外抽取3张卡牌 ； 回合内 #r你不能再抽牌 ");
        BaseMod.addKeyword("roland", "增幅合同", new String[]{"增幅合同"}, " 每回合开始， #y随机一种费用 ； 本回合打出 #y费用等同于目标费用的卡牌时，额外再打出一次 ； 打出 #y不满足条件的牌时， #r50%概率失去6点生命 ");
        BaseMod.addKeyword("roland", "自由合同", new String[]{"自由合同"}, "  每回合开始， #y随机一种费用 ； 本回合 #y此费用所对应的卡牌的费用消耗变为0 ； #r打出非0费卡牌时，失去6点生命  ");






    }

    @Override
    public void receiveEditStrings() {
        String relic="", card="", power="", potion="", event="";
        // Algaria 的本地化路径变量
        String algariaCard = "", algariaPower = "", algariaRelic = "";
        // 根据语言选择路径
        if (Settings.language == Settings.GameLanguage.ZHS) {
            // 中文
            card = "localization/Roland_cards-zh.json";
            relic = "localization/Roland_relics-zh.json";
            power = "localization/Roland_powers-zh.json";


            algariaCard = "localization/Algaria_cards-zh.json";
            algariaPower = "localization/Algaria_powers-zh.json";
            algariaRelic = "localization/Algaria_relics-zh.json";
        } else if (Settings.language == Settings.GameLanguage.ENG) { // 英文配置
            card = "localization/English-EN/Roland_cards-en.json";
            relic = "localization/English-EN/Roland_relics-en.json";
            power = "localization/English-EN/Roland_powers-en.json";


            algariaCard = "localization/English-EN/Algaria_cards-en.json";
            algariaPower = "localization/English-EN/Algaria_powers-en.json";
            algariaRelic = "localization/English-EN/Algaria_relics.json";
        } else {
            //暂时默认
            card = "localization/English-EN/Roland_cards-en.json";
            relic = "localization/English-EN/Roland_relics-en.json";
            power = "localization/English-EN/Roland_powers-en.json";

            algariaCard = "localization/English-EN/Algaria_cards-en.json";
            algariaPower = "localization/English-EN/Algaria_powers-en.json";
            algariaRelic = "localization/English-EN/Algaria_relics.json";
        }

        // 加载卡片本地化
        if (!card.isEmpty() && Gdx.files.internal(card).exists()) {
            String cardStrings = Gdx.files.internal(card).readString(String.valueOf(StandardCharsets.UTF_8));
            BaseMod.loadCustomStrings(CardStrings.class, cardStrings);
        }

        // 加载遗物本地化
        if (!relic.isEmpty() && Gdx.files.internal(relic).exists()) {
            String relicStrings = Gdx.files.internal(relic).readString(String.valueOf(StandardCharsets.UTF_8));
            BaseMod.loadCustomStrings(RelicStrings.class, relicStrings);
        }

        // 加载能力本地化
        if (!power.isEmpty() && Gdx.files.internal(power).exists()) {
            String powerStrings = Gdx.files.internal(power).readString(String.valueOf(StandardCharsets.UTF_8));
            BaseMod.loadCustomStrings(PowerStrings.class, powerStrings);
        }


        if (!algariaCard.isEmpty() && Gdx.files.internal(algariaCard).exists()) {
            String cardStrings = Gdx.files.internal(algariaCard).readString(String.valueOf(StandardCharsets.UTF_8));
            BaseMod.loadCustomStrings(CardStrings.class, cardStrings);
        }

        // 加载遗物本地化
        if (!algariaRelic.isEmpty() && Gdx.files.internal(algariaRelic).exists()) {
            String relicStrings = Gdx.files.internal(algariaRelic).readString(String.valueOf(StandardCharsets.UTF_8));
            BaseMod.loadCustomStrings(RelicStrings.class, relicStrings);
        }

        // 加载能力本地化
        if (!algariaPower.isEmpty() && Gdx.files.internal(algariaPower).exists()) {
            String powerStrings = Gdx.files.internal(algariaPower).readString(String.valueOf(StandardCharsets.UTF_8));
            BaseMod.loadCustomStrings(PowerStrings.class, powerStrings);
        }


    }

    private void loadCardsToAdd() {
        //将自定义的卡牌添加到这里
        this.cardsToAdd.clear();
        this.cardsToAdd.add(new Strike_Roland());
        this.cardsToAdd.add(new Defend_Roland());
        this.cardsToAdd.add(new Durandal_Roland());
        this.cardsToAdd.add(new Assault_Roland());
        this.cardsToAdd.add(new OldMan_Roland());
        this.cardsToAdd.add(new Mo_Roland());
        this.cardsToAdd.add(new LangYa_Roland());
        this.cardsToAdd.add(new ALS_Roland());
        this.cardsToAdd.add(new BeechTrees_Roland());
        this.cardsToAdd.add(new LuoJi_Roland());
        this.cardsToAdd.add(new KaLiSiTa_Roland());
        this.cardsToAdd.add(new LunPan_Roland());
        this.cardsToAdd.add(new Furious_Roland());
        this.cardsToAdd.add(new Rest_Roland());
        this.cardsToAdd.add(new DarkSlientGloves_Roland());
        this.cardsToAdd.add(new FinishWork_Roland());
        this.cardsToAdd.add(new GlowBlade_Roland());
        this.cardsToAdd.add(new ScorchSword_Roland());
        this.cardsToAdd.add(new MemoryWithHer_Roland());
        this.cardsToAdd.add(new LookBackDarkSlient_Roland());
        this.cardsToAdd.add(new Boundary_Roland());
        this.cardsToAdd.add(new Waltz_Roland());
        this.cardsToAdd.add(new Pipe_Roland());
        this.cardsToAdd.add(new Trail_Roland());
        this.cardsToAdd.add(new HiddenBlade_Roland());
        this.cardsToAdd.add(new SmokeJet_Roland());
        this.cardsToAdd.add(new DeepBreath_Roland());
        this.cardsToAdd.add(new HotAttack_Roland());
        this.cardsToAdd.add(new RunWildly_Roland());
        this.cardsToAdd.add(new YardToYard_Roland());
        this.cardsToAdd.add(new ProcessingOfDelegations_Roland());
        this.cardsToAdd.add(new MemoryOfPianist_Roland());
        this.cardsToAdd.add(new Unquenchable_Roland());
        this.cardsToAdd.add(new NightSlaughter_Roland());
        this.cardsToAdd.add(new MemoryFinen_Roland());
        this.cardsToAdd.add(new ToStrong_Roland()); //27
        this.cardsToAdd.add(new Revenge_Roland());
        this.cardsToAdd.add(new MemoryZwei_Roland());
        this.cardsToAdd.add(new HundredSlaughtered_Roland());
        this.cardsToAdd.add(new Resonance_Roland());
        this.cardsToAdd.add(new RemnantsPast_Roland());
        this.cardsToAdd.add(new MemorySun_Roland());
        this.cardsToAdd.add(new MemoryShao_Roland());
        this.cardsToAdd.add(new MemoryDeath_Roland());
        this.cardsToAdd.add(new MemoryOlivier_Roland());
        this.cardsToAdd.add(new Cannibalism_Roland());
        this.cardsToAdd.add(new MemoryPurple_Roland());
        this.cardsToAdd.add(new MemoryBlue_Roland());
        this.cardsToAdd.add(new Transformation_Roland());
        this.cardsToAdd.add(new Indomitable_Roland());
        this.cardsToAdd.add(new Lies_Roland());
        this.cardsToAdd.add(new NotLies_Roland());
        this.cardsToAdd.add(new Unsheathed_Roland());
        this.cardsToAdd.add(new Sharpening_Roland());
        this.cardsToAdd.add(new FireDance_Roland()); //46
        this.cardsToAdd.add(new Confrontation_Roland());
        this.cardsToAdd.add(new ReflectionShield_Roland());
        this.cardsToAdd.add(new Smoggy_Roland());
        this.cardsToAdd.add(new WindPuncture_Roland());
        this.cardsToAdd.add(new ArmorDS_Roland());
        this.cardsToAdd.add(new Disappear_Roland());
        this.cardsToAdd.add(new WeaponsRecycle_Roland()); //53
        this.cardsToAdd.add(new Slash_Roland());
        this.cardsToAdd.add(new Geon_Roland());
        this.cardsToAdd.add(new Gon_Roland());
        this.cardsToAdd.add(new Gam_Roland());
        this.cardsToAdd.add(new Ri_Roland());
        this.cardsToAdd.add(new FourTrigram_Roland());
        this.cardsToAdd.add(new DarkMask_Roland());
        this.cardsToAdd.add(new DarkPower_Roland());
        this.cardsToAdd.add(new WhitePower_Roland());
        this.cardsToAdd.add(new BESH_Roland());
        this.cardsToAdd.add(new Durandal_Restrictions_lifted_Roland());
        this.cardsToAdd.add(new Durandal_Erupt_Roland());
        this.cardsToAdd.add(new Durandal_Breakthrough_Shackles_Roland());
        this.cardsToAdd.add(new DecisiveBattle_Roland());


        //蓝人
        this.cardsToAdd.add(new Algaria_Strike());
        this.cardsToAdd.add(new Algaria_Defend());
        this.cardsToAdd.add(new Largo_Algaria());
        this.cardsToAdd.add(new Allegro_Algaria());
        this.cardsToAdd.add(new BlueDance_Algaria());
        this.cardsToAdd.add(new BlueTrails_Algaria());
        this.cardsToAdd.add(new ResonanceRegulation_Algaria());
        this.cardsToAdd.add(new Resonating_Algaria());
        this.cardsToAdd.add(new ScytheOfResonance_Algaria());
        this.cardsToAdd.add(new Finale_Algaria());
        this.cardsToAdd.add(new Crescendo_Algaria());
        this.cardsToAdd.add(new DissonantHarmony_Algaria());
        this.cardsToAdd.add(new Ob_Algaria());
        this.cardsToAdd.add(new EnergyPower_Algaria());
        this.cardsToAdd.add(new RhythmSwitching_Algaria());
        this.cardsToAdd.add(new AdjustPosture_Algaria());
        this.cardsToAdd.add(new BandInChief_Algaria());
        this.cardsToAdd.add(new ChooseBandInChiefOther());
        this.cardsToAdd.add(new ChooseBandInChiefSelf());
        this.cardsToAdd.add(new Fabric_Algaria());
        this.cardsToAdd.add(new ScarletNote_Algaria());
        this.cardsToAdd.add(new DullSound_Algaria());
        this.cardsToAdd.add(new DeadlyMelody_Algaria());
        this.cardsToAdd.add(new Parry_Algaria());
        this.cardsToAdd.add(new LingeringSounds_Algaria());
        this.cardsToAdd.add(new OnSiteRetrofits_Algaria());
        this.cardsToAdd.add(new ImpactAbsorption_Algaria());
        this.cardsToAdd.add(new StrengthContracts_Algaria());
        this.cardsToAdd.add(new BrightContract_Algaria());
        this.cardsToAdd.add(new SpeedContract_Algaria());
        this.cardsToAdd.add(new AmplificationContract_Algaria());
        this.cardsToAdd.add(new FreeContract_Algaria());
        this.cardsToAdd.add(new UnsignedContract_Algaria());
        this.cardsToAdd.add(new ScorchingShield_Algaria());
        this.cardsToAdd.add(new GlowBlade_Algaria());
        this.cardsToAdd.add(new BurstOfWill_Algaria());
        this.cardsToAdd.add(new ScorchingAshes_Algaria());
        this.cardsToAdd.add(new FlameOfDespair_Algaria());
        this.cardsToAdd.add(new RekindleBlow_Algaria());
        this.cardsToAdd.add(new ThoughtGearsSpeed_Algaria());
        this.cardsToAdd.add(new ThoughtGearsRevelation_Algaria());
        this.cardsToAdd.add(new ThoughtGearsMissionary_Algaria());
        this.cardsToAdd.add(new ThoughtGearsBrainwash_Algaria());
        this.cardsToAdd.add(new ThoughtGearsStrangulation_Algaria());
        this.cardsToAdd.add(new ThoughtGearsSeance_Algaria());
        this.cardsToAdd.add(new CookingPreparation_Algaria());
        this.cardsToAdd.add(new CookingPreparation_1_Algaria());
        this.cardsToAdd.add(new CookingPreparation_2_Algaria());
        this.cardsToAdd.add(new CookingPreparation_3_Algaria());
        this.cardsToAdd.add(new CookingPreparation_4_Algaria());
        this.cardsToAdd.add(new HoHei_Algaria());
        this.cardsToAdd.add(new WaWu_Algaria());
        this.cardsToAdd.add(new GuOu_Algaria());
        this.cardsToAdd.add(new BremenBand_Algaria());
        this.cardsToAdd.add(new PeakEnsemble_Algaira());
        this.cardsToAdd.add(new OpeningCeremony_Algria());
        this.cardsToAdd.add(new HappyTogether_Algaria());
        this.cardsToAdd.add(new SharpSir_Algaria());
        this.cardsToAdd.add(new MissMermaid_Algaria());
        this.cardsToAdd.add(new MyFriends_Algaria());
        this.cardsToAdd.add(new GolemLine_Algaria());
        this.cardsToAdd.add(new OffensiveMagic_Algaria());
        this.cardsToAdd.add(new DefendMagic_Algaria());
        this.cardsToAdd.add(new Punch_Algaria());
        this.cardsToAdd.add(new Kicks_Algaria());
        this.cardsToAdd.add(new WolfTime_Algaira());
        this.cardsToAdd.add(new Overdrive_Algaria());
        this.cardsToAdd.add(new Beaten_Algaria());
        this.cardsToAdd.add(new ThirstBlood_Algaria());
        this.cardsToAdd.add(new ScarletClaws_Algaria());
        this.cardsToAdd.add(new BloodAbsorption_Algaria());
        this.cardsToAdd.add(new LoudSounds_Algaria());
        this.cardsToAdd.add(new Mathematician_Algaria());
        this.cardsToAdd.add(new Psionic_Resonance_Algaria());
        this.cardsToAdd.add(new Anger_Branding_Algaria());
        this.cardsToAdd.add(new Stepped_forward_Algaria());
        this.cardsToAdd.add(new Scorching_Shield_Algaria());
        this.cardsToAdd.add(new Blazing_Sword_Algaria());
        this.cardsToAdd.add(new Grieving_Remnant_Sun_Algaria());
        this.cardsToAdd.add(new Burning_Blow_Algaria(0));
        this.cardsToAdd.add(new Shackled_Algaria());
        this.cardsToAdd.add(new No_Fear_Regrets_Algaria());
        this.cardsToAdd.add(new ThoughtGearsPerpetual_motion_Algaria());
        this.cardsToAdd.add(new Steam_Eruption_Algaria());
        this.cardsToAdd.add(new Burning_Heart_Algaria());

    }

    @Override
    public void receiveEditRelics() {
        //将自定义的遗物添加到这里
        BaseMod.addRelicToCustomPool((AbstractRelic)new DarkSlientGloves(),AbstractCardEnum.Roland_COLOR);
        BaseMod.addRelicToCustomPool((AbstractRelic)new ArchetypalHexagram(),AbstractCardEnum.Roland_COLOR);
        BaseMod.addRelicToCustomPool((AbstractRelic)new Durandal_Relics(),AbstractCardEnum.Roland_COLOR);
        BaseMod.addRelicToCustomPool((AbstractRelic)new Mo(),AbstractCardEnum.Roland_COLOR);
        BaseMod.addRelicToCustomPool((AbstractRelic)new DarkMask_relics(),AbstractCardEnum.Roland_COLOR);
        BaseMod.addRelicToCustomPool((AbstractRelic)new Death_relics(),AbstractCardEnum.Roland_COLOR);

        BaseMod.addRelicToCustomPool((AbstractRelic)new Headdress(),AbstractCardEnum.Algaria_COLOR);
        BaseMod.addRelicToCustomPool((AbstractRelic)new Chef_Front(),AbstractCardEnum.Algaria_COLOR);
        BaseMod.addRelicToCustomPool((AbstractRelic)new Puppeteer_Front(),AbstractCardEnum.Algaria_COLOR);
        BaseMod.addRelicToCustomPool((AbstractRelic)new BloodNight_Front(),AbstractCardEnum.Algaria_COLOR);
        BaseMod.addRelicToCustomPool((AbstractRelic)new Bremen_Front(),AbstractCardEnum.Algaria_COLOR);
        BaseMod.addRelicToCustomPool((AbstractRelic)new GearGod_Front(),AbstractCardEnum.Algaria_COLOR);

    }

    @Override
    public void receiveRelicGet(AbstractRelic relic) {
        //移除遗物
        //if (AbstractDungeon.player.name == "Roland") {
        //    AbstractDungeon.shopRelicPool.remove("TinyHouse");
        //}
    }

    @Override
    public void receiveCardUsed(AbstractCard abstractCard) {

    }


    @Override
    public void receiveOnBattleStart(AbstractRoom room) {
        roland.echo.Echoes.beginBattle();
        actions.BloodAbsorption_Action.resetForCombat();
        vfx.CounterAttackEffect.resetForCombat();
    }

    @Override
    public void receivePostBattle(AbstractRoom room) {
        roland.echo.Echoes.endBattle();
        vfx.BlueDanceEffect.clear();

        Iterator<AbstractPower> powerIterator = AbstractDungeon.player.powers.iterator();
        while (powerIterator.hasNext()) {
            AbstractPower power = powerIterator.next();
            if (power instanceof DarkSlientCount) {
                powerIterator.remove();
            }
        }
    }

    @Override
    public void receivePostInitialize() {

        CustomDungeon.tempmusic.put("MY_MUSIC_KEY", "audio/music/Mili-GoneAngels.mp3");
        // CustomDungeon.tempmusic.put("MY_MUSIC_KEY2", "audio/music/Mili-IronLotus.mp3");
        CustomDungeon.tempmusic.put("MY_MUSIC_KEY3", "audio/music/Roland_Revenge_music.ogg");

        // 解锁所有自定义卡片
        loadCardsToAdd();  // 确保加载所有卡片
        for (AbstractCard card : cardsToAdd) {
            UnlockTracker.unlockCard(card.cardID);
        }

        // 如果有其他需要解锁的内容（比如角色、遗物等），也可以在这里进行解锁
        // UnlockTracker.unlockCharacter(AbstractPlayer.PlayerClass.YOUR_CUSTOM_CLASS);

        // 其他初始化操作...
    }

    @Override
    public void receivePostEnergyRecharge() {
        Iterator<AbstractCard> var1 = recyclecards.iterator();

        while (var1.hasNext()) {
            AbstractCard c = var1.next();
            AbstractCard card = c.makeStatEquivalentCopy();
            AbstractDungeon.effectList.add(new ShowCardAndAddToDrawPileEffect(card, Settings.WIDTH / 2.0F, Settings.HEIGHT / 2.0F, false, true, true));
        }
        recyclecards.clear();
    }

    class Keywords {
        Keyword[] keywords;
    }
}
