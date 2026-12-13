package roland.echo;

import com.megacrit.cardcrawl.core.Settings;

/** Identity, source portrait and the three separately triggered effects. */
public enum Kind {
    FINN("MemoryFinen", "芬恩", "Finn",
        "每回合第一次打出能力牌时，获得1点能量。", "将一张自强不息加入手牌。", "获得2点格挡。",
        "Gain 1 Energy on the first Power each turn.", "Gain Self-reliance.", "Gain 2 Block."),
    ZWEI("MemoryZwei", "Zwei协会", "Zwei",
        "回合结束时，获得2点格挡和1层反击。从卡牌获得的反击增加1层。", "获得6点格挡和6层反击。", "获得1层反击。",
        "End turn with 2 Block and 1 Counter. Cards grant 1 more Counter.", "Gain 6 Block and 6 Counter.", "Gain 1 Counter."),
    DAWN("MemorySun", "黎明事务所", "Dawn Office",
        "打出攻击牌时，给予目标1层烧伤。从卡牌获得的格挡增加1点。", "给予所有敌人4层烧伤。获得8点格挡。", "给予目标2层烧伤。",
        "Attacks inflict 1 Burn. Cards give 1 more Block.", "Inflict 4 Burn on ALL. Gain 8 Block.", "Inflict 2 Burn."),
    SHI("MemoryDeath", "し协会", "Shi",
        "卡牌造成的伤害增加1点。生命低于一半时，改为增加2点。", "将一张生死界限加入手牌。", "该段伤害提高50%。",
        "Cards deal 1 more damage, or 2 below half HP.", "Gain Boundary of Death.", "Deal 50% more damage."),
    OLIVIER("MemoryOlivier", "奥利维耶", "Olivier",
        "每回合开始时，随机发动一卦。", "立即发动四卦。", "附带四卦挥砍的加成。",
        "Invoke a random trigram each turn.", "Invoke all four now.", "Apply Trigram Slash bonuses."),
    LIU("MemoryShao", "六协会", "Liu",
        "每回合开始时，给予所有敌人3层烧伤。", "所有敌人的烧伤立即结算一次，层数不变。", "引爆目标烧伤。",
        "Inflict 3 Burn on ALL each turn.", "Trigger all Burn without decay.", "Trigger Burn on target."),
    VIOLET("MemoryPurple", "堇紫泪滴", "Purple Tear",
        "每回合开始时切换架势。", "自选架势，本回合效果翻倍。", "抽1张牌。",
        "Change stance each turn.", "Choose a stance and double it this turn.", "Draw 1."),
    BLUE("MemoryBlue", "苍蓝残响", "Blue Reverberation",
        "每当你打出攻击牌，对所有敌人额外造成3点伤害。", "本回合追加攻击多触发一次。", "获得1点能量。",
        "After each Attack deal 3 damage to ALL.", "One more follow-up this turn.", "Gain 1 Energy."),
    WHITE("LookBackDarkSlient", "漆黑噤默", "Black Silence",
        "每回合有4点能量。你打出漆黑噤默书页时，优先使用本轮未用过的书页追击。", "将一张漆黑华尔兹加入手牌。", "获得4层杜兰达尔。",
        "Follow up pages, preferring unused ones. 4 Energy each turn.", "Gain Black Waltz.", "Gain 4 Durandal."),
    ORLANDO("MemoryOfPianist", "愤怒的奥兰多", "Orlando Furioso",
        "你造成和受到的攻击伤害翻倍。抵消一次致死伤害，每局游戏限一次。", "立即将杜兰达尔转化为永久力量，层数不变。", "该段伤害翻倍。",
        "Double attack damage dealt and taken. Prevent death once per run.", "Convert Durandal to Strength without spending it.", "Double damage.");

    public final String id, name, passive, reprise, command, tip;
    Kind(String key, String zh, String en, String p, String r, String c, String ep, String er, String ec) {
        id = key + "_Roland";
        name = text(zh,en);
        passive = text(p,ep);
        reprise = text(r,er);
        command = text(c,ec);
        // 选项卡用纯文本。悬停说明用 TipHelper 的颜色标记，避免把 #y 印在选项上。
        String body = passive + " NL #y" + text("重现","Reprise") + "  " + reprise
                + " NL #y" + text("交战","Command") + "  " + command;
        tip = Settings.language == Settings.GameLanguage.ZHS
                ? body.replaceAll("漆黑噤默书页|漆黑华尔兹|生死界限|自强不息|杜兰达尔|格挡|反击|烧伤|力量|四卦", " #y$0 ")
                : body;
    }
    public static String text(String zh, String en) {
        return Settings.language == Settings.GameLanguage.ZHS ? zh : en;
    }
    public static String stance(int n) {
        return text(new String[]{"斩击","突刺","打击","防御"}[n], new String[]{"Slash","Pierce","Blunt","Guard"}[n]);
    }
    public static String stanceDesc(int n) {
        return text(new String[]{"卡牌额外造成10%的伤害，至少1点。","卡牌施加的负面效果+1。","每回合首次攻击命中时，给予目标1层虚弱。","卡牌提供的格挡+25%。"}[n],
            new String[]{"Extra hit for 10% of card damage, minimum 1.","Cards apply 1 more of each debuff.","First attack hit each turn inflicts 1 Weak.","25% more Block from cards."}[n]);
    }
}
