# 模组协作索引

本工程是《杀戮尖塔》一代的《废墟图书馆》双角色模组，角色为罗兰与阿尔加利亚。模组 ID 是 `roland`。首次接手可先看[模组体检与卡组构筑](模组体检与卡组构筑.md)，其中有旧版问题的复现条件和本地修复记录、旧战绩样本和各流派的抓牌思路。

## 项目入口

| 要查什么 | 从哪里开始 |
| --- | --- |
| 实际注册了哪些角色、牌、遗物、语言和音效 | [RolandMod.java](src/main/java/demoMod/RolandMod.java)。选项牌也在注册表中，普通战斗奖励池要再看卡牌颜色与稀有度。 |
| 初始牌组和遗物 | [罗兰](src/main/java/characters/Roland.java)、[阿尔加利亚](src/main/java/characters/Algaria.java) 的 `getStartingDeck` 和 `getStartingRelics`。 |
| 单卡如何结算 | [卡牌](src/main/java/cards)下分罗兰、`Algaria` 和 `optionCards`。从实际调用的 `use` 追到 [actions](src/main/java/actions)、[powers](src/main/java/powers) 和 [relics](src/main/java/relics)。`addToBot` 会排队，同一个 `use` 中紧接着读取层数会拿到动作执行前的值。 |
| 跨卡计数、场景、特效 | [patches](src/main/java/patches)、[scene](src/main/java/scene)、[vfx](src/main/java/vfx)。震颤判定在 [BlueResonance](src/main/java/patches/BlueResonance.java)，按场累计次数在 [BattleState](src/main/java/patches/BattleState.java)。 |
| 玩家看到的文本和素材 | [localization](src/main/resources/localization) 包含中文、英文和作者的 [rizhi](src/main/resources/localization/rizhi)。运行时使用 [resources](src/main/resources) 下的素材，另有原始素材目录 `D:\HuaweiMoveData\Users\huawei\Desktop\做mod图片素材`。 |

## 心灵震颤与烧伤

- 用户确认，打给自身和没有目标的牌不触发心灵震颤，也不消耗「绕梁残音」。单体牌检查选定的活敌，群体牌任一活敌满足即判定成功一次。多段攻击的每一击能获得加伤。
- [出牌补丁](src/main/java/patches/BlueResonancePatch.java)在标准 `AbstractPlayer.useCard` 中包住实际的 `card.use`。这里已经取得目标和打牌前的能量。无论牌色，普通卡牌自动参与。只有需要额外效果的牌才在自己的 `use` 中读取 `BlueResonance.triggered(this)`。例如「苍蓝轨迹」在牌内只写专属的 +8，通用 +2 由敌方伤害结算统一处理。
- 延迟动作保留这次出牌的来源，命中时与 StSLib 的伤害来源核对。这样一次群攻只加一次计数，多段伤害逐段吃加成，格挡和无实体均能正常生效。「蓝色音律」用 `GrantsBlueResonance` 标签标明本牌可开启机制。
- 用户确认，[烧伤](src/main/java/powers/Fire.java)在**持有者回合结束**时结算。怪物和玩家共用引擎的 `atEndOfTurn(boolean)`；层数伤害和衰减提示与结算共用计算方法。

## 工坊反馈修复（本地 1.2.4）

- [工坊反馈汇总](模组体检与卡组构筑.md)保留每项原帖及修复前的复现条件。「共鸣之镰」只取得本场累计加伤，自身不触发或消耗残音；类似例外使用卡牌标签 `CannotTriggerBlueResonance`。
- 用户确认烧伤的每层 1% 加伤只来自持有者的「燃烧之心」。「复仇」固定为 1.5 倍，打第二张不会继续增加。罗兰「追忆·漆黑噤默」的中英文牌面均指定同名卡共享成长。
- 与蕾忍同开时，通用包名曾让两个模组争用同一个 Java 类。角色、卡色和图鉴枚举的声明位于 [roland/patches](src/main/java/roland/patches)。保存用的枚举值沿用原名。清理旧的编译输出后再打包，避免把旧声明也塞进 JAR。
- 「带数学家」在游戏的回合能量回复回调取值。「魔法·进攻」和「轮盘重工」读本次命中实际造成的伤害。背景演出画在当前房间原背景上，原章节场景继续负责后续房间。

## 战斗提示与动作演出（本地 1.2.5）

- **手牌判定**由 [CombatCuePatches](src/main/java/patches/CombatCuePatches.java) 复用实际的震颤和九页记录。瞄准单体时取瞄准的敌人，未瞄准时遍历活敌。费用不足、自身牌和无目标牌不亮。读提示不会消耗残音或计数。九种书页按本轮是否记录显示费用球下方的交叉双剑。图案使用原计数器的剑，整体 70 × 67，与费用球等大。九页清零后重新显示。
- **卡面和角色**由 [CombatCueRenderer](src/main/java/vfx/CombatCueRenderer.java) 按卡牌局部坐标绘制，卡片倾斜、放大时特效跟随。卡后是轮廓，卡前是墨浪、音符和三线谱。Furioso 在手时罗兰出现聚拢黑烟，手套每第三张攻击另播短暂银光。
- **动作与来源**以用户指定的本地视频和打点优先，其次看工程原有透明小人。两段视频位于 `D:\HuaweiMoveData\Users\huawei\Desktop\做mod图片素材`。[Furioso 时间轴及姿势图集](src/main/resources/img/effects_Roland/Furioso) 对应大招视频 16.00–25.72 秒；[FuriosoSequence](src/main/java/vfx/FuriosoSequence.java) 管理播放和收刀，[FuriosoStrokes](src/main/java/vfx/FuriosoStrokes.java) 补武器轨迹和命中光。隐藏只依赖当前动作、人物和战斗，提前移除动作即可恢复。新提议的三费按序重放九页仍在讨论。
- **生死界限**使用同目录绿幕原片。去绿后的 [72 帧图集](src/main/resources/img/effects_Roland/DeathLimit) 按 20 FPS 播放；[追忆·し协会](src/main/java/cards/MemoryDeath_Roland.java) 只有掷到 444 分支才播放，约 1.67 秒横斩时结算命中。持有「生死界限」时 44 点的概率从 25% 升为 92%，444 点始终为 4%。
- **墨工坊次元斩**由 [MoAttackEffect](src/main/java/vfx/MoAttackEffect.java) 在命中前聚线，0.34 秒时采样敌人附近当帧的战场，把人物和背景沿同一组切面错开，0.90 秒结束。伤害动作紧随前摇，技能接牌的回费和抽牌按原顺序结算。检查渲染时要带敌人和背景，空白画布只能检验斩线。
- **本地编辑器**从 [打开特效编辑器.cmd](tools/打开特效编辑器.cmd) 启动，可暂停、逐帧和调节强度。卡面是 Canvas 预览，最终混色与遮挡以游戏的 SpriteBatch 渲染为准。编辑器和游戏使用[同一份参数](src/main/resources/effects/combat-cues.properties)，保存后重新打包并启动游戏才会载入。Furioso 的姿势和分镜读取游戏资源中的同一份时间轴。

## 1.2.6 · 角色与武器演出

- **面具**由 [Roland](src/main/java/characters/Roland.java) 管理。开局露脸，第九种书页集齐时立即戴上，满手时也生效。按作者确认，就绪或使用「认知阻碍面具」技能牌都记到本场结束。面具遗物单独按持有状态判断。准备黑烟仍跟随手中的 Furioso。
- **Furioso** 使用 [时间轴、蒙面姿势及独立墨迹](src/main/resources/img/effects_Roland/Furioso)。1.2.6 常速 4.55 秒，快速 2.275 秒；最后一斩结束即交还战斗人物。改姿势时对照脚点，改方向时对照原图坐标的 `outerPivots` 和 `reveals`。同一挥刀的连续位移共享展开进度。[揭示着色器](src/main/resources/effects/furioso-reveal.frag) 沿突刺方向、挥刀弧或交叉斩交点显出原本墨迹；用同一张技能原画的墨迹逐笔拓宽至约两倍厚，拓边预留白由 `edgePad` 对齐，旋转和翻面时均紧贴原刃。三枪共用[逻辑工作室命中图](src/main/java/vfx/LuoJiAttackEffect.java)。
- **战斗人物**由 [BattlePortraitMotion](src/main/java/vfx/BattlePortraitMotion.java) 绘制。先按足底对齐再做呼吸和受击后仰，碰撞框独立。实际掉血换受击姿势，完全格挡只轻退，自付生命不触发。作者选定阿尔加利亚以「默认 SD」垂镰待机，受击使用「受击 SD」。两张图按脚底对齐、朝向敌人。
- **素材出处及维护顺序**：优先使用作者的 `D:\HuaweiMoveData\Users\huawei\Desktop\做mod图片素材`。苍蓝取自其中的 `blue` 素材，罗兰沿用工程站姿和 `新建文件夹/images` 中的旧 PSD 特效。缺失的蒙面/露脸和受击分层取自本机 Project Moon《废墟图书馆》`LibraryOfRuina_Data/StreamingAssets/AssetBundles/char/char_685.pres`（蒙面）与 `char_421.pres`（露脸）。随包出处见 [美术素材说明](src/main/resources/effects/ART-CREDITS.txt)。

## 1.2.7 · Furioso 的突刺与下砸

- [时间轴](src/main/resources/img/effects_Roland/Furioso/timeline.json) 全段常速 3.80 秒，快速 1.90 秒。琅琊两刺分别从 0.440、0.585 秒起，轮盘重工从 2.12 秒抬刀，约 2.30 秒触地。其他挥斩的刃痕在该笔前 28% 的时间内展开。
- 琅琊沿原枪锋拉出银芯，再依次放出侧锋和余墨。轮盘绕脚点蓄力下挥，触地才绘制贴地冲击和飞屑。[游戏演出](src/main/java/vfx/FuriosoSequence.java) 与[编辑器分镜](tools/vfx-editor/furioso.mjs) 共读两张图集。每条专用动作的 `foot` 记录时间、前移、抬高和仰角，`contactX` 对齐目标，帧偏移从原姿势格左上角量起。左右翻转时武器、动作和落点一起翻转。
- 调节武器外观时，先对照素材目录的罗兰原片，再看《人格解体》`mods/boss战 瓦伦希娜/招式演出分段.md` 中「尖端打击」的长短双刺时序。重建脚本位于 `D:\codexmcp\slay_furioso_weapon_frames.py`，接受 Furioso 源素材目录与 D 盘临时输出目录两个参数。编辑器能按 120 FPS 选帧，普通速度录像在素材目录的 `预览/slaySpireMod-1.2.7`。

## 1.2.8 · Furioso 收刀与墨工坊

- 作者指定连段特效在收招帧直接撤掉。普通挥斩的笔触沿原方向展开，开场枪火、琅琊的两道刺和轮盘的地墨均保留出手动作。收尾分别由着色器的笔段时长、枪火时长和专用图集的首张空帧控制。
- 用素材目录 `新建文件夹/images/Mo1.png` 对照确认，墨工坊是时间轴从零计的姿势 4。两次拔刀分别覆盖 0.88–1.07 秒和 2.72–3.05 秒，2.87 秒仅位移，同一道切口持续至收刀。后续更换图集时以 `mookPose` 标记姿势，隐藏该姿势的旧圆环。
- 连段和单独出牌共用 [MoAttackEffect](src/main/java/vfx/MoAttackEffect.java) 对敌人与背景的实时切片。连段只按笔段进度绘制，完整裂隙保持到切镜；单独出牌按原 0.90 秒播放。录制本地游戏渲染时，目标与背景都应在调用前画到舞台上。最新常速录像位于素材目录 `预览/slaySpireMod-1.2.8`。

## 1.2.9 · 手牌资源提示

- 费用下的交叉双剑只读本轮九页记录。卡边和卡面黑气由 [ResourceBonus](src/main/java/cards/ResourceBonus.java) 查询持有者当前资源，有门槛的卡在 use 或费用计算中复用相同判断。新增卡按自身需求实现 DurandalPage 或 MemoryCard。产层牌不冒黑气。
- 「杜兰达尔·爆发」覆盖各书页的资源奖励。墨工坊在爆发期间无需持有或扣除 2 层即可拿额外抽牌。前一张技能的回费过牌独立判断。

## 1.2.15 · 镰刃提示和遗物

- 1.2.19 的常驻演出跟随能力持有者：燃烧之心复用「燃烧重击」原图左侧火翼，以原图宽高的四分之一在背向敌人的一侧展开，翼尖单独起伏，不谐和音的三片碎谱在身前大幅交叉翻动。共用 GlowBlade 状态的烙印工造和灼热之刃分别让罗兰持剑手冒火、阿尔加利亚主镰外侧的凸刃泛红。红色亮锋从刃根流向刃尖，锚点取自 [人物切图](src/main/java/vfx/BattlePortraitMotion.java) 和 [镰刀刃线](src/main/java/vfx/ScytheGlow.java)。[旧日记忆的拨雾](src/main/java/vfx/MemoryMist.java) 在每张技能牌结算后触发，各次进度存在本场能力实例上，记忆牌抽牌仍单独判定。
- [能力演出](src/main/java/vfx/AbilityAuras.java)跟随战斗内的能力状态。「残响乐团总指挥」任一抉择生效，乐谱按同一时刻分后、前两半绕过角色身体。「复仇」让一团黑烟贴着罗兰背后打旋，烟瓣向外飘散，全场雾挂在原版战斗背景和换景贴图之后、单位之前。能力重复获得只画一份。
- 1.2.18 起，阿尔加利亚实际获得「灵能共鸣」后点亮全镰，本场持续至战斗结束，下一场开战重置。卡边音符仍由 CombatCuePatches.showResonance 按可打性和瞄准目标判定。1.2.17 起，[ScytheGlow](src/main/java/vfx/ScytheGlow.java) 按待机、横扫和受击原图的尾饰、外露镰杆、主刃及副刃分段取点，手和衣物遮挡处断开，复用人物实际绘制的条带坐标，蓝白流光随呼吸和翻面贴刃移动。飘起的音符从发出位置独立上升。
- 历史版本中「共振调节」与「灵能共鸣」共用卡牌 ID，后注册的「灵能共鸣」覆盖了旧键。为保持读档结果，「灵能共鸣」沿用旧键，「共振调节」改用带 roland 命名空间的独立 ID。
- 永久得牌走原版 ShowCardAndObtainEffect，由演出统一加入主牌组并通知其他遗物。战斗开始时的手套走 MakeTempCardInHandAction；卦象选择使用原版飞入手牌或弃牌堆的演出。
- 作者确认，杜兰达尔按攻击牌每个目标的每次命中分别判定，穿过格挡严格大于 10 即给 1 层；血魔面具按敌人实际损血同时给治疗和鲜血；傀儡师面具的 3 层傀儡线作为一次普通减益结算，1 层人工制品即可抵消。
- 八大主厨面具各波结算见 [ChefBiteAction](src/main/java/actions/ChefBiteAction.java)，每个目标当场检查致死，沿用召唤物和半死例外。检查遗物时要覆盖本次击杀最后一个敌人的情形。

## 1.2.14 · 苍蓝残响普通攻击

- [阿尔加利亚](src/main/java/characters/Algaria.java)在引擎的攻击牌回调原地切成「共鸣之镰」落地横扫，使用素材目录里的 `blue/阿尔加利亚共鸣之镰2SD.webp`。源图向左，导出时镜像一次，支撑脚跟对齐待机的后脚；战斗中背对、受击与呼吸均由 BattlePortraitMotion 处理。两位角色共用普通 0.22 秒、快速 0.15 秒的计时。

## 1.2.12 · 攻击切图和八张牌

- [罗兰](src/main/java/characters/Roland.java)复用引擎打攻击牌时调用的 useFastAttackAnimation。普通站姿原地切到杜兰达尔第一段，标准速度 0.22 秒，快速模式 0.15 秒；受击和 Furioso 各有自己的显示优先级。1.2.13 把露脸和蒙面首斩统一成与站姿相同的朝右素材。导出时围绕脚点将整张画布水平翻转，战斗中再跟随角色转身。两张材质共用脚点，翻转和原版染色由 [BattlePortraitMotion](src/main/java/vfx/BattlePortraitMotion.java) 处理。露脸帧来自作者的 roland/17.webp，蒙面头部取自已有 Furioso 姿势图集第 10 格（从 0 起算）。重建脚本在 D:/codexmcp/slay_durandal_pose_1212.py。
- [本版八张牌](模组体检与卡组构筑.md#1212-已实装的八张牌)记录白板、升级和计数顺序。血液吸收的上限转移由 BaseMod 战斗开始回调重置，同一场的所有副本共用一次；足量鲜血的治疗可以重复。血红之爪在每段实际伤害回调检查已有鲜血，再给该段的 2 层。
- 「回忆」沿用原有卡牌和状态 ID，与「记忆」标签分开。技能固定抽 1，核对中英文卡牌、状态和 RolandMod 注册的关键词时应使用同一口径。

## 1.2.11 · 反击与卡池评估

- [反击清单](模组体检与卡组构筑.md#1211-九页之外能获得反击的卡)记录该版实装规则。已确认的五张为肃杀之夜、血红音符、招架、开幕盛典及痛殴。
- [痛殴](src/main/java/cards/Algaria/Beaten_Algaria.java)按出牌时的攻击数值除以 2、向下取整。敌人格挡不影响反击，结算 0 层时不创建状态。检查血红音符时要分别核对卡牌基础收益、震颤额外收益和本地特效编辑器里显示的白板。

## 1.2.10 · 书页平衡、烧伤血条与背景

- 九页、升级、费用和其他反击来源见[书页及反击清单](模组体检与卡组构筑.md#1210-漆黑噤默书页调整清单)。墨工坊可出且接技能时由原版手牌检查显示金色描边，杜兰达尔达标单独显示黑气。手中判断查本回合最后一张，出牌结算时引擎已记录本牌，需要查倒数第二张。
- [轮盘](src/main/java/patches/WheelInterrupt.java)借用原版 STUN 意图。只遮盖出招显示、跳过这一次 takeTurn，保留原有招式名、段数及历史，下一次敌方行动照常打出蓄好的大招。改动回归时检查含人工制品的多段攻击、恰好等伤、非攻击意图。
- [烧伤](src/main/java/powers/Fire.java)通过 StSLib 的 HealthBarRenderPower 画橙色扣血段，与中毒的绿色分段共存。预览取当前燃烧之心减免、格挡、无实体、缓冲等状态，不调用会扣资源的受击回调。
- [战斗背景](src/main/java/scene/CustomScene.java)仅在触发演出的战斗房间上覆盖贴图，沿横向往返平移，原章节场景对象一直保留。战斗结束先停止绘制，再由 [MusicManager](src/main/java/patches/MusicManager.java) 用回调所属房间匹配并清理贴图和音乐；不要用固定章节构造器还原。

- 本地编辑器选墨工坊，可分别切换「本轮书页」与「资源门槛」，检验双剑、黑气的四种组合。

## 腐化之心结算图

两位角色的 getCutscenePanels 返回同一底图坐标系内的透明分镜，资源在 [角色图片](src/main/resources/img/char_Roland)。罗兰三格，阿尔加利亚两格。BaseMod 把角色的列表交给原版 Cutscene，游戏逐格激活、同屏叠画，最后统一淡出。检查画框时先按相同比例叠图，再看当前屏幕比例的裁切。

## 1.2.20 · 角色动作入口和震颤预览

- 原版 `AbstractPlayer.render` 对无骨骼人物直接调用 `SpriteBatch.draw`。[人物绘制补丁](src/main/java/patches/CombatCuePatches.java) 将两位角色的常规站姿送入各自的 `renderPlayerImage`。检查待机、攻击、受击或武器附着特效时，从房间实际调用的 `player.render` 进入；篝火使用独立肩图。
- 苍蓝待机图高 556 像素，从上数（零起）靴底在 434、镰刃最低点在 529。三个姿势共用靴底锚点。与原生整图绘制相比，人物下移 95 个素材像素，随游戏缩放。
- 心灵震颤的伤害数字在手牌绘制正文期间使用本帧卡边判定；五张额外增加单段伤害的牌通过 `BlueResonance.BonusDamage` 向预览与结算提供同一数值。罗兰工坊的自定义武器音效已撤下，待作者确定新素材后再配置。

- 隔离游戏副本用本机默认模组组合验证了两位角色的待机、攻击、受击及罗兰蒙面姿势。震颤时打击的中文牌面和扣血均为 8，苍蓝轨迹每击 16、共两击。打击换到不满足条件的目标后恢复为 6。

- 苍蓝的招架原图在素材目录 `blue/阿尔加利亚招架SD.webp`。按角色切图的 0.605 倍缩放，招架的刃底比靴底低约 87 像素，待机低 95 像素。对照图在素材目录 `预览/slaySpireMod-1.2.20/苍蓝四姿势脚线对照.png`。当前「招架」是反击技能牌，完全格挡沿用轻退，两者均未绑定招架切图。

## 1.2.21 · 墨工坊命中时闪退

- 玩家报告的顺序是「共鸣之剑 → B.E.S.H+ → 琅琊工坊两次 → 墨工坊」。工坊 1.2.20 的 JAR 在游戏自带 Java 8u144 上按此顺序重现，单独渲染墨工坊的裂隙也可触发。堆栈入口为 [MoAttackEffect.captureBattlefield](src/main/java/vfx/MoAttackEffect.java)，在命中后首次读取视口时抛出 `NoSuchMethodError: java.nio.IntBuffer.clear()Ljava/nio/IntBuffer;`。
- [Maven 配置](pom.xml)在 JDK 9 及以上用 `--release 8` 同时约束类文件和标准库 API，视口缓冲区显式调用 Java 8 的 `Buffer.clear()`。检查发行 JAR 的实际字节码可用 `javap -c -p -classpath target/slaySpireMod.jar vfx.MoAttackEffect`。回归时让特效越过 0.34 秒命中点，并覆盖 Furioso 共用的切画面分支。本机 1.2.21 在相同模组组合与种子 14 下跑完队列，琅琊两次各两击，墨工坊接手套加伤后命中，独立斩击与 Furioso 的切面均通过渲染检查。

## 1.2.22 · 战斗特效排查

- 原版地城更新特效时只移除已结束的实例。命中和护盾等单图淡出使用 [FadingSpriteEffect](src/main/java/vfx/FadingSpriteEffect.java) 按路径共享贴图，并在绘制后恢复传入的颜色。反击仍跟随目标移动。复测时先把 23 个素材分支各播一次，再各重播三次，用游戏内的 `Texture.getNumManagedTextures()` 比较前后数量。1.2.21 增加 66 张，1.2.22 增加 0 张。
- 现役大招从 [FuriosoSequence](src/main/java/vfx/FuriosoSequence.java) 进入。[FuriosoStrokes](src/main/java/vfx/FuriosoStrokes.java) 在驱动拒绝编译揭示着色器时使用原墨迹。检查常速和快速、左右向、目标中途死亡，以及着色器失败后动作是否结束并交还角色。旧 [FuriousEffect](src/main/java/vfx/FuriousEffect.java) 使用独立的 39 张大图，重叠播放时共享，最后一段结束时释放。旧 [LBDarkSlientEffect](src/main/java/vfx/LBDarkSlientEffect.java) 也复用单图淡出，两者目前均无卡牌直接调用。
- 核对 Java 兼容性时，用游戏自带 Java 8u144 核对发行包引用的标准库方法和字段签名。检查卡面三层提示，可用墨工坊、杜兰达尔 5 层、敌方震颤 3 层和当前能量 3 点，再将能量改为 7 对照失去共鸣的表现。本机用 GLProfiler 定位到原版字体首次绘制血量和状态数字时的 GL_INVALID_ENUM，来自 FreeType 字形图集设置纹理过滤，特效绘制另行核对。

## Steam 创意工坊发布

- 本模组在一代的 AppID 为 `646570`，[原工坊条目](https://steamcommunity.com/sharedfiles/filedetails/?id=3476371730) 的 ID 为 `3476371730`。上传目录是 `E:\SteamLibrary\steamapps\common\SlayTheSpire\Roland\content`，订阅者取得的文件名为 `Roland.jar`。发布前对照项目构建包与上传目录内 JAR 的 SHA-256。
- 工坊维护独立的简体中文和英文标题、描述。游戏自带的 `mod-uploader.jar` 含 SteamUGC 接口。追加前分别用 `setLanguage` 和 `setReturnLongDescription(true)` 读取原文（含 BBCode）。提交本地化字段时，每种语言同时设置原有标题和完整描述：此次实测仅写中文描述会清空该语言标题。中英文改动说明可放在上传游戏包时的同一条记录中。提交后分别回读两种语言并核对文件大小。
- 1.2.20 已于 2026-11-28 上传到上述条目。文件大小为 115619679 字节，发布包 SHA-256 为 `842e2a26236b43aeebd513a4aa329f9254bfd398f93001c3c4d683af6a07b1ff`。
- 1.2.22 于 2026-11-29 发布。工坊安装包为 115617003 字节，SHA-256 为 `7ed971818e95de3a34a5ccfe0c3fcf617a84ebd543890a5c786e813671150f1f`。本次只提交安装包和中英双语改动说明，两种语言的标题和描述已分别回读核对。

## 发布与核对顺序

1. 问某个现象是否出现在玩家机器上，先确认加载的 JAR，再比对同名类、资源和日志。修复前本机盘点时，[清单](src/main/resources/ModTheSpire.json)和两个安装包均标 1.2.2，但 `E:\SteamLibrary\steamapps\common\SlayTheSpire\mods\slaySpireMod.jar` 与 `E:\SteamLibrary\steamapps\workshop\content\646570\3476371730\Roland.jar` 的内容有差异。游戏目录下 `sendToDevs\logs` 有历史日志，`runs\Roland_CLASS`、`runs\Algaria_CLASS` 有旧战绩。
2. 问**现有工程的行为**，从注册表、可达的代码和本机游戏依赖核对。问**原设计**，先看用户确认的规则，再对照中英文牌面和调整日志。例如日志把「破甲弹改为衍生牌」列在“想法”下，当前仍注册为可获取的罕见牌。
3. [pom.xml](pom.xml) 依赖本地 Steam 的游戏本体、BaseMod、ModTheSpire、StSLib、ActLikeIt。Maven 的 `package` 阶段会复制 JAR 到游戏的 `mods`。只检查编译时可用 JDK 的 `javac --release 8 -encoding UTF-8`，把这五个 JAR 放入类路径，输出放在下条所列的临时目录。
4. 本项目的临时文件统一放在模组根目录的 `temp`，每次任务单建子目录。修改前的临时备份、编译中间文件和后台测试副本都放在这里，验证通过后清理本次文件。涉及玩法时分别记录编译结果、隔离逻辑测试和实际游戏表现。
5. 作者希望减少长期留存的本地备份。小改动只保留修改前的临时副本，验证通过即清理。每完成一批已验证的修改，向 [GitHub 模组备份目录](https://github.com/CupOfChino/lost-found-system/tree/main/backups/slaySpireMod) 提交源码和对应的可安装 JAR；JAR 沿用 Git LFS，核对远端提交和安装包的 SHA-256。

本地 1.2.3 的回退文件位于[修复前源码压缩包](备份/1.2.2-修复前源码.zip)。旧本地游戏 JAR 在游戏目录的 `Roland/content/Roland.jar` 有一份已核对哈希的相同副本。
