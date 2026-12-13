# 模组协作索引

本工程是《杀戮尖塔》一代的《废墟图书馆》双角色模组，角色为罗兰与阿尔加利亚。模组 ID 是 `roland`。首次接手可先看[模组体检与卡组构筑](模组体检与卡组构筑.md)，其中有旧版问题的复现条件和本地修复记录、旧战绩样本和各流派的抓牌思路。

## 1.3.0-beta.11 · 杜兰达尔遗物与抽牌

- [杜兰达尔遗物](src/main/java/relics/Durandal_Relics.java)的 `shouldPushMods` 在 StSLib 2.12.0 刷新手牌或瞄准预览时会收到空的 `DamageInfo`。此时返回 false。真正的命中由 StSLib 另行绑定，仍按攻击牌每段穿过格挡的伤害大于 10 获得 1 层。
- 旧测试会清空遗物。新增的 [durandalRelic()](tools/echo-qa/EchoQA.java) 主动装备遗物并让抽牌动作抽到攻击牌。原版 beta.10 在第 41 行复现玩家调用栈。相同环境的 beta.11 通过[全部 133 项](tools/echo-qa/1.3.0-beta.11-checks.txt)，包括 10 与 11 点的边界、完全格挡和双目标三段群攻。仅测模组依赖和独立测试模组。
- 隐藏测试窗口时，启动器由测试用的 Loader 加载，隐藏画布用的 LwjglGraphics 只放进独立的游戏测试副本。不要把游戏 JAR 加到启动器的父类路径，否则 BaseMod 可能遇到重复类加载。勿在原游戏或指向它的硬链接上替换文件。

## 罗兰玩法重构（2026-12-12，本地试作）

- [残像设计与结算](罗兰旧日残像设计.md)和[收尾人、联合、烟气](罗兰收尾人与烟霾分组.md)是作者规则入口。收尾人不加标签。1.2.27 的旧池只作对照。新池 76 张注册牌，含基础 4、特殊 7、白 16、蓝 28、金 21，奖励共 65 张。
- [残像状态与指令](src/main/java/roland/echo/Echoes.java)按单位身份处理选择、同名重现、到期和消散。友方单位不进敌人列表。[奥兰多免死](src/main/java/roland/echo/OrlandoSave.java)按玩家存档，换战不刷新。中英文状态在 [Kind](src/main/java/roland/echo/Kind.java)，卡牌文本仍进 localization。
- [出牌补丁](src/main/java/patches/BlueResonancePatch.java)在原书页登记前取[追击计划](src/main/java/roland/echo/Pages.java)。悬停与出牌共用同一候选顺序，预览不消耗随机数。联合走[实际伤害回调](src/main/java/roland/echo/EchoHooks.java)，只追加本次攻击，无第二次出牌事件。改时一起测群攻、第九页、余额不足和共鸣之剑。
- [残像绘制](src/main/java/roland/echo/EchoView.java)管理出场、状态栏、烟雾连线、头顶书页和副槽。副槽读取安洁莉卡自己的能量。人物、牌图来源和备选存放位置见[美术清单](罗兰残像美术清单.md)。[动作表](src/main/java/roland/echo/EchoArt.java)按身体高度和脚点对齐单张原图，安洁莉卡与奥兰多只用第三阶段同场造型。残像按罗兰约 310 像素的站立高度对齐，身体由头到脚逐渐透明。残像中仅安洁莉卡用白烟，其余九人压成半透明黑影。し协会用作者提供的[柳真](src/main/resources/img/echo/sd/yujin)，别按交接清单误分给六协会。换姿势核对脚点、跟随转身和[同场比例](tools/echo-qa/echo-pair.png)，勿用特效外框计算身高。
- 匹诺曹的 [Lies](src/main/java/powers/Lies.java) 每次触发只排一次整手随机。[词条修改器](src/main/java/actions/RandomCardCostAction.java) 由 BaseMod 设置实际标记与文案，独立 ID 只移除自己添加的词条。不要提前把标记设为真。
- [里恩准备墨焰](src/main/java/roland/echo/EchoMist.java)由九名黑影和持有 Furioso 的罗兰共享。罗兰背层先画，黑影之后再画安洁莉卡，残像状态和书页预览最后画。[同场示例](tools/echo-qa/furioso-party.png)可用于检查遮挡。来源、脚点和循环范围见[美术清单](罗兰残像美术清单.md)。编辑器「Furioso 就绪」读取同一份帧。参照[就绪与原连击](tools/echo-qa/furioso.mp4)和[新版连击](tools/echo-qa/furioso-cuts.mp4)。
- [烟气](src/main/java/powers/Smoke.java)由[玩家和怪物渲染补丁](src/main/java/roland/echo/EchoHooks.java)读取各自层数。[前景灰白雾](src/main/java/roland/echo/SmokeFog.java)用 beta.5 的残像黑雾。角色和怪物各自画完身体再画烟，两组都在前景，20 层封顶。安洁莉卡身上的白烟和其他残像的墨焰独立。保留[玩家分档](tools/echo-qa/smoke-levels.png)和[敌人对照](tools/echo-qa/smoke-enemies.png)。
- [追忆·六协会](src/main/java/cards/MemoryShao_Roland.java)只给全体敌人 6（10）烧伤并召唤。作者暂时停用《铁莲》和专属背景。恢复时对照卡上注释、[旧动作](src/main/java/actions/ShaoScenceMusicAction.java)、RolandMod 中 MY_MUSIC_KEY2 注册三处，音乐和背景原文件都保留。
- 查数值先看注册、单卡与实际动作。原作先对照用户提供的素材目录和本地简中资料，再查 Wiki。烟气与原作「浓烟」有别。调整共享烟气时核对阿尔加利亚的蒸汽喷发。
- `1.3.0-beta.10` 在游戏自带 Java 8u144、ModTheSpire 3.30.3 的隔离房间通过 [125 项检查](tools/echo-qa/EchoQA.java)。见[联合悬停](tools/echo-qa/shot.png)、[动作总览](tools/echo-qa/echo-actions.png)和[七张卡图](tools/echo-qa/echo-cards.png)。未做实战数值平衡测试，未跑完整爬塔、真实跨局存读或全组合兼容。安装包 SHA-256 为 `75975e81343e17cd56267dc73cd97be0c5b71788384b2636237eb77b62e87f09`。编译和打包必须共用同一个干净输出目录。曾因打包读了上次的类，加载时仍查找旧的 ShiFixer_Default。换图后按相对路径比对包内每个 class 和本次编译的字节，并在隔离房间实际召唤。

## 中文卡面与底板（本地 beta.10）

- [实拍对照](tools/echo-qa/cards-beta10.html)收录 32 张罗兰牌的普通版和升级版，另有澜·舞、原版牌和单卡放大图。先看游戏内的实际分行和关键词，再改 [罗兰文本](src/main/resources/localization/Roland_cards-zh.json)。原版简中参照游戏安装包 `desktop-1.0.jar` 中的 `localization/zhs/cards.json`。原版关键词前后留空格，自定义关键词用 `roland:` 前缀。在 [RolandMod](src/main/java/demoMod/RolandMod.java) 注册小写键，保留 Zwei 的显示大小写。
- 花费烟气与整张牌的「消耗」分开写。十名残像的卡牌提示与场上悬停共用 [Kind](src/main/java/roland/echo/Kind.java) 的说明，选择框仍用纯文本。交战第二个数字为协攻基础值，用 `!M!`，别把玩家修正后的 `!D!` 直接套给残像。双束联合仍为隐藏联动。
- [CardArtLayout](src/main/java/patches/CardArtLayout.java) 按本模组卡牌的牌型和路径处理小图缓存，单卡查看单独处理放大图。罗兰三种牌共用底板，内框和两侧边沿分别对齐。原画无需裁切。更换底板时核对 512 和 1024 两档尺寸，也检查 [长文案绘制](src/main/java/patches/CombatCuePatches.java) 结束后还原位置与缩放。单卡查看另用独立的中文绘制入口。直接用 javac 编译时可能不含局部变量名，弹窗补丁用 ReflectionHacks 读取当前牌，避免按参数名注入私有字段导致补丁加载失败。

## Furioso 和澜·舞演出（本地 beta.9）

- 罗兰按作者要求沿用 18 个分镜和原姿势，出手立即换位。以[时间轴](src/main/resources/img/effects_Roland/Furioso/timeline.json)的 `time`、`strike`、`angle`、`curve` 分别调整切位、命中、刀锋方向和弯曲程度。普通 3.37 秒，快速约 2.02 秒。[连击动作](src/main/java/vfx/FuriosoSequence.java)驱动[命中层](src/main/java/vfx/FuriosoCuts.java)，开场三枪只在敌人身上画命中，图集里的枪口笔触也跳过。末三刀的刀弧沿罗兰朝向落下，反向站位时一起翻转。墨工坊连续拔刀共享裂隙进度。单张杜兰达尔和轮盘的速度不动。编辑器的 [Canvas 预览](tools/vfx-editor/furioso.mjs)用于检查分镜，最终以游戏录像为准。
- [澜·舞](src/main/java/cards/Algaria/BlueDance_Algaria.java)对应[横向空间斩](src/main/java/vfx/BlueDanceEffect.java)。参照作者的里恩模组 `src/RienRift.cs` 和 `src/RienStrikeLight.cs`。按存活敌人的共同高度取水平线。第一帧即贯穿视口，细线骤宽后上下两半反向平移。画面完全错开后停 0.30 秒，随后用 0.425 秒复原。白刃与蓝光全程等长，只沿竖向收细。快速模式各段时长乘 0.6。只在开始时从 GPU 取景一次，RGB 纹理避免重复混合旧位置的人物透明度，施术者附近留出收势。战斗结束在 RolandMod 中释放。核对[横斩录像](tools/echo-qa/blue-dance.mp4)时注意背景柱子要平直。
- [回归说明](tools/echo-qa/README.md)列有[三段演出](tools/echo-qa/cuts-replay.mp4)的录制方法。默认检查伤害、震颤、朝向、时长和交还角色。遇到 GL 错误先区分进入预览前的状态与具体出错帧。

## 项目入口

| 要查什么 | 从哪里开始 |
| --- | --- |
| 实际注册了哪些角色、牌、遗物、语言和音效 | [RolandMod.java](src/main/java/demoMod/RolandMod.java)。选项牌也在注册表中，普通战斗奖励池要再看卡牌颜色与稀有度。 |
| 初始牌组和遗物 | [罗兰](src/main/java/characters/Roland.java)、[阿尔加利亚](src/main/java/characters/Algaria.java) 的 `getStartingDeck` 和 `getStartingRelics`。 |
| 单卡如何结算 | [卡牌](src/main/java/cards)下分罗兰、`Algaria` 和 `optionCards`。从实际调用的 `use` 追到 [actions](src/main/java/actions)、[powers](src/main/java/powers) 和 [relics](src/main/java/relics)。`addToBot` 会排队，同一个 `use` 中紧接着读取层数会拿到动作执行前的值。 |
| 跨卡计数、场景、特效 | [patches](src/main/java/patches)、[scene](src/main/java/scene)、[vfx](src/main/java/vfx)。震颤判定在 [BlueResonance](src/main/java/patches/BlueResonance.java)，按场累计次数在 [BattleState](src/main/java/patches/BattleState.java)。 |
| 玩家看到的文本和素材 | [localization](src/main/resources/localization) 包含中文、英文和作者的 [rizhi](src/main/resources/localization/rizhi)。运行时使用 [resources](src/main/resources) 下的素材，另有原始素材目录 `做mod图片素材`。 |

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
- **动作与来源**以用户指定的本地视频和打点优先，其次看工程原有透明小人。两段视频位于 `做mod图片素材`。[Furioso 时间轴及姿势图集](src/main/resources/img/effects_Roland/Furioso) 对应大招视频 16.00–25.72 秒；[FuriosoSequence](src/main/java/vfx/FuriosoSequence.java) 管理播放和收刀，[FuriosoStrokes](src/main/java/vfx/FuriosoStrokes.java) 补武器轨迹和命中光。隐藏只依赖当前动作、人物和战斗，提前移除动作即可恢复。新提议的三费按序重放九页仍在讨论。
- **生死界限**使用同目录绿幕原片。去绿后的 [72 帧图集](src/main/resources/img/effects_Roland/DeathLimit) 按 20 FPS 播放，约 1.67 秒横斩时结算命中。1.3.0 起，[追忆·し协会](src/main/java/cards/MemoryDeath_Roland.java) 改为召唤残像，[生死界限](src/main/java/cards/Boundary_Roland.java) 是单独的衍生牌，只有 444 分支播放这段。三档概率及上限看 [Echoes.boundaryValue](src/main/java/roland/echo/Echoes.java)，计数排除本次出牌。
- **墨工坊次元斩**由 [MoAttackEffect](src/main/java/vfx/MoAttackEffect.java) 在命中前聚线，0.34 秒时采样敌人附近当帧的战场，把人物和背景沿同一组切面错开，0.90 秒结束。单卡和连击都先按目标体型限制原始尺寸，再把裂隙、碎片与取景范围统一放大至 1.5 倍。核对[单卡回放](tools/echo-qa/mook-cut.mp4)时一并检查连击的两次拔刀。[墨工坊牌面](tools/echo-qa/mook-beta10.png)使用「若上一张牌打出的是技能牌」和「花费2层杜兰达尔」。在「上一张牌」后换行，两版保留六行。实际判断只查本回合，花费杜兰达尔的抽牌独立结算。检查渲染时要带敌人和背景，空白画布只能检验斩线。
- **本地编辑器**从 [打开特效编辑器.cmd](tools/打开特效编辑器.cmd) 启动，可暂停、逐帧和调节强度。卡面是 Canvas 预览，最终混色与遮挡以游戏的 SpriteBatch 渲染为准。编辑器和游戏使用[同一份参数](src/main/resources/effects/combat-cues.properties)，保存后重新打包并启动游戏才会载入。Furioso 的姿势和分镜读取游戏资源中的同一份时间轴。

## 1.2.6 · 角色与武器演出

- **面具**由 [Roland](src/main/java/characters/Roland.java) 管理。开局露脸，第九种书页集齐时立即戴上，满手时也生效。按作者确认，就绪或使用「认知阻碍面具」技能牌都记到本场结束。面具遗物单独按持有状态判断。准备黑烟仍跟随手中的 Furioso。
- **Furioso** 使用 [时间轴、蒙面姿势及独立墨迹](src/main/resources/img/effects_Roland/Furioso)。1.2.6 常速 4.55 秒，快速 2.275 秒；最后一斩结束即交还战斗人物。改姿势时对照脚点，改方向时对照原图坐标的 `outerPivots` 和 `reveals`。同一挥刀的连续位移共享展开进度。[揭示着色器](src/main/resources/effects/furioso-reveal.frag) 沿突刺方向、挥刀弧或交叉斩交点显出原本墨迹；用同一张技能原画的墨迹逐笔拓宽至约两倍厚，拓边预留白由 `edgePad` 对齐，旋转和翻面时均紧贴原刃。三枪共用[逻辑工作室命中图](src/main/java/vfx/LuoJiAttackEffect.java)。
- **战斗人物**由 [BattlePortraitMotion](src/main/java/vfx/BattlePortraitMotion.java) 绘制。先按足底对齐再做呼吸和受击后仰，碰撞框独立。实际掉血换受击姿势，完全格挡只轻退，自付生命不触发。作者选定阿尔加利亚以「默认 SD」垂镰待机，受击使用「受击 SD」。两张图按脚底对齐、朝向敌人。
- **素材出处及维护顺序**：优先使用作者的 `做mod图片素材`。苍蓝取自其中的 `blue` 素材，罗兰沿用工程站姿和 `新建文件夹/images` 中的旧 PSD 特效。缺失的蒙面/露脸和受击分层取自本机 Project Moon《废墟图书馆》`LibraryOfRuina_Data/StreamingAssets/AssetBundles/char/char_685.pres`（蒙面）与 `char_421.pres`（露脸）。随包出处见 [美术素材说明](src/main/resources/effects/ART-CREDITS.txt)。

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

## 1.2.23 · 反击动作

- [反击能力](src/main/java/powers/CounterAttack.java)在有效反击触发时通知人物挥击。每场首次立即播放，下一次从上次实际播放起满 1 秒即可触发，快速模式同样是 1 秒。层数耗尽再获得、跨回合及更换攻击目标均沿用本场计时。每段反击伤害、层数消耗及敌方命中特效照常结算。
- 罗兰和苍蓝复用各自的攻击姿势，[人物动作](src/main/java/vfx/BattlePortraitMotion.java)让反击先于同次受伤或格挡的后撤显示。冷却只检查反击，普通攻击牌随时可以播放自己的动作。

## 1.2.24 · 反击刀光与逻辑工作室齐射

- [反击命中特效](src/main/java/vfx/CounterAttackEffect.java)读取反击者决定贴图。罗兰保留原黑色墨迹，苍蓝使用原版斜斩图加蓝色染色并跟随朝向。两者在 0.085 秒内显现，每段反击都显示命中特效。1 秒间隔只管人物挥击。
- [逻辑工作室](src/main/java/cards/LuoJi_Roland.java)按牌面段数齐射，每发为所有存活目标同时显示命中图，并用一次原版群伤动作结算各自的伤害。验证时对比一名与三名敌人的扣血帧，另测有易伤、格挡及中途死亡的目标。

## 1.2.25 · 漆黑书页动作与苍蓝反击

- 九张书页按实际攻击段触发人物动作。逻辑工作室在每轮齐射只触发一次，两次手枪后接双手长枪。单体书页的 [RolandWeaponPose](src/main/java/vfx/RolandWeaponPose.java) 随该段伤害传到 [命中补丁](src/main/java/patches/WorkshopAnimationPatch.java)。按作者要求，静态小人保留原画墨迹；脚点、武器手、位移和后坐都随朝向翻转。露脸源图在作者素材目录的 `roland/1–18.webp`，蒙面取同工程 Furioso 的头部，导出脚本在 D:/codexmcp/slay_workshop_poses_1225.py。
- 杜兰达尔上挑和下劈、轮盘重工下砸在单卡与 Furioso 共用 [WorkshopImpactEffect](src/main/java/vfx/WorkshopImpactEffect.java) 和三张逐帧图集。单卡靠实际命中接亮白斜线或触地冲击。作者选定目标特效的宽、高各放大 25%，命中锚点与小人墨迹的原尺寸保持独立。Furioso 依 [时间轴](src/main/resources/img/effects_Roland/Furioso/timeline.json) 的 `impactClips` 映射分镜，角色随身墨迹与目标刀光单独绘制。本地编辑器使用同套帧。重建图集用 D:/codexmcp/slay_durandal_wheels_1225.py。
- 苍蓝反击用卡莉斯塔十字原图的透明轮廓生成蓝边白芯，0.085 秒显现。反击动作的 1 秒间隔与逐次命中贴图分别计时。录制预览时 OpenGL 原始像素从左下角起，导出 PNG 应按从上到下的行序写入。用脚底与枪口方向核对截帧。
- 恢复旧时间戳的 PNG 后，Maven 可能同时跳过资源复制和 JAR 重建。发布前逐文件比对 `src/main/resources` 与 JAR 条目内容。如有差异，同步对应的 `target/classes` 资源，暂存已有产物，再重新打包并比对实际安装包。

- 本地 1.2.25 使用游戏自带 Java 8u144 跑过九页的 24 组出牌用例，另测杜兰达尔、轮盘在普通及快速模式下的实际伤害或扣盾帧与亮光帧一致。Furioso 左右两侧都读取了三种逐帧图集。最终本地测试包 SHA-256 为 `16c4b7551388c376a337b092071754dae7fff5964033bcbf9a9122908412588d`。

## 1.2.26 · 杜兰达尔与轮盘命中白光

- [命中特效](src/main/java/vfx/WorkshopImpactEffect.java)从命中帧开始，按实际秒数以 40 FPS 取图。杜兰达尔前 0.50 秒出刃，再保持最终弧形 0.30 秒，刃纹沿弧闪动。两刀分别使用上挑、下劈的长白刃，0.10 秒亮、0.70 秒收。外围淡白弧与独立长白刃分层。轮盘从落点的原墨迹起笔，0.10–0.40 秒流光，0.50 秒结束。
- [Furioso 分镜](src/main/resources/img/effects_Roland/Furioso/timeline.json)的 `impactAt` 是命中在整段演出中的时间。切换分镜和角色收刀均允许已命中的刃光自然播完。游戏与本地编辑器共用三张图集。生成脚本在 D:/codexmcp/slay_strike_light_1226.py。320 像素格包含旧构图外围各 48 个单位的留白，主剑气沿用上一版的 125% 尺寸。
- 朝右出手时，上挑的长白刃从左上斜至右下，下劈则从左下斜至右上；朝左出手时两者水平镜像。这个方向只用于命中的长白刃，主弧沿各刀原有的挥动方向。
- 在游戏 Java 8u144 中以固定 60 FPS 检查左右出手、快速模式和完全格挡。单卡从实际扣血或扣盾的帧点亮，杜兰达尔每刀显示 48 帧，轮盘显示 30 帧。杜兰达尔的伤害帧在普通模式为第 24、67 帧，快速模式为第 24、56 帧。Furioso 共触发一记上挑、一次下砸和三记下劈，收刀后的余光也要计入预览范围。

## 战斗人物朝向与节奏（本地）

- [人物动作](src/main/java/vfx/BattlePortraitMotion.java)单独校正罗兰露脸和蒙面受击图的原始左右朝向。后仰仍按角色面向计算，手部火光与镰刃发光从实际绘制条带取坐标。苍蓝受击原图与待机图同向。
- 两位角色的单次出手和受击后仰在普通模式为 0.50 秒，加速模式为 0.30 秒。完全格挡只轻退，普通模式 0.16 秒，加速模式 0.096 秒。反击和罗兰工坊武器共用出手计时。待机呼吸周期为罗兰 2.85 秒、苍蓝 3.32 秒，脚点保持固定。
- [战斗演出计时](src/main/java/vfx/BattleAnimationTiming.java)让加速模式用常速时长的 60%。枪火、反击命中、单张淡出图和连续刀光都应用此比例。墨工坊及生死界限在改画面速度时也同步换算出牌队列的命中等待。Furioso 的位移、镜头与刀光按同一时间轴播放，常速 3.80 秒、加速 2.28 秒，武器依旧在原分镜的接触处点亮。
- 游戏自带 Java 8u144 在隐藏的测试副本中经 `AbstractPlayer.render` 验证罗兰两张脸和苍蓝的左右受击、完全格挡、出手及反击。三种站姿的上身条带起伏为约 ±7.6 个素材像素。ModTheSpire 的 `--skip-launcher` 仍会显示启动器，后台复测时需在测试副本同时隐藏启动器与游戏窗口。
- 出手与反击在固定 60 FPS 下分别显示 30 帧和 18 帧，对应普通和加速模式。并排动图位于素材目录 `预览/slaySpireMod-1.2.26/出手节奏对照.gif`，用游戏离屏绘制的 30 FPS 帧，通过 `D:/codexmcp/slay_attack_timing_preview_1129.py` 合成。
- Furioso 在中英文牌面共用显示名，牌的存档 ID 为 `Furious_Roland`。「漆黑噤默书页」在游戏中的关键词提示由 [RolandMod](src/main/java/demoMod/RolandMod.java) 的 `receiveEditKeywords` 注册，改名时同步核对这里和 [中文本地化](src/main/resources/localization)。

## 篝火背影（本地）

- 作者最终选回较早的粗笔触侧背图，按参考红线抬高下缘裁切，再将下缘贴到画面底边。应沿用原来头部的尺寸、笔触、亮度和横向位置。游戏 JAR 的 `images/characters/ironclad/shoulder.png` 和 `images/characters/theSilent/shoulder.png` 可对照场景质感。
- 图像导出脚本在 `D:/codexmcp/slay_campfire_portraits_1129.py`。在原有缩放下，罗兰从底部裁去 132 像素，苍蓝裁去 130 像素。最终画布为 1920 × 1136，两张 `shoulder1.png` 与两张 `shoulder2.png` 分别供原版休息选项显示和隐藏时使用。游戏画面预览在素材目录 `预览/slaySpireMod-1.2.26/篝火背影对照-上裁.png`。

## Steam 创意工坊发布

- 本模组在一代的 AppID 为 `646570`，[原工坊条目](https://steamcommunity.com/sharedfiles/filedetails/?id=3476371730) 的 ID 为 `3476371730`。上传目录是 `E:\SteamLibrary\steamapps\common\SlayTheSpire\Roland\content`，订阅者取得的文件名为 `Roland.jar`。发布前对照项目构建包与上传目录内 JAR 的 SHA-256。
- 工坊维护独立的简体中文和英文标题、描述。游戏自带的 `mod-uploader.jar` 含 SteamUGC 接口。追加前分别用 `setLanguage` 和 `setReturnLongDescription(true)` 读取原文（含 BBCode）。提交本地化字段时，每种语言同时设置原有标题和完整描述：此次实测仅写中文描述会清空该语言标题。中英文改动说明可放在上传游戏包时的同一条记录中。提交后分别回读两种语言并核对文件大小。
- 1.2.20 已于 2026-11-28 上传到上述条目。文件大小为 115619679 字节，发布包 SHA-256 为 `842e2a26236b43aeebd513a4aa329f9254bfd398f93001c3c4d683af6a07b1ff`。
- 1.2.22 于 2026-11-29 发布。工坊安装包为 115617003 字节，SHA-256 为 `7ed971818e95de3a34a5ccfe0c3fcf617a84ebd543890a5c786e813671150f1f`。本次只提交安装包和中英双语改动说明，两种语言的标题和描述已分别回读核对。
- 1.2.24 已于 2026-11-29 发布，回读大小 115619089 字节，发布包 SHA-256 为 `7ca3d6fdac03ca279d0577c6b3f659cb9f166fb378fac17f41c35e20c953342b`。中英文更新记录均已核对。游戏 Java 8u144 在固定 60 帧下测试单目标和三目标，三次扣血都发生在第 12、30、48 帧，快速模式为第 12、22、32 帧。

- 1.2.26 于 2026-11-29 发布。工坊回读大小为 121126909 字节，发布包 SHA-256 为 `ef12cf9a8152e3204aefd0e9030019c368822193824d89c57be2be0fad406fea`。中英文页面的最新改动说明均已核对，为「特效调整 / Visual effects adjustments」。
- 1.2.27 于 2026-11-29 发布。工坊回读大小为 120804406 字节，发布包 SHA-256 为 `292700a82c8354ec618f3475d4046474f043e08fe9de5a9ad68a9a6807bd2b1a`。工坊更新记录按作者原文提交并回读，为「修复了一些文本bug」。中英文标题与描述已分别核对。
- 1.3.0-beta.10 于 2026-12-13 发布。工坊回读为 159583396 字节，简中和英文标题未变，正文与提交内容逐字一致。重构介绍和未实战测试数值平衡的说明置顶，原介绍作为旧版记录保留。安装包校验值见上方同版本记录。[125 项检查结果](tools/echo-qa/1.3.0-beta.10-checks.txt)只覆盖功能和显示。

## 发布与核对顺序

1. 问某个现象是否出现在玩家机器上，先确认加载的 JAR，再比对同名类、资源和日志。修复前本机盘点时，[清单](src/main/resources/ModTheSpire.json)和两个安装包均标 1.2.2，但 `E:\SteamLibrary\steamapps\common\SlayTheSpire\mods\slaySpireMod.jar` 与 `E:\SteamLibrary\steamapps\workshop\content\646570\3476371730\Roland.jar` 的内容有差异。游戏目录下 `sendToDevs\logs` 有历史日志，`runs\Roland_CLASS`、`runs\Algaria_CLASS` 有旧战绩。
2. 问**现有工程的行为**，从注册表、可达的代码和本机游戏依赖核对。问**原设计**，先看用户确认的规则，再对照中英文牌面和调整日志。例如日志把「破甲弹改为衍生牌」列在“想法”下，当前仍注册为可获取的罕见牌。
3. [pom.xml](pom.xml) 依赖本地 Steam 的游戏本体、BaseMod、ModTheSpire、StSLib、ActLikeIt。Maven 的 `package` 阶段会复制 JAR 到游戏的 `mods`。只检查编译时可用 JDK 的 `javac --release 8 -encoding UTF-8`，把这五个 JAR 放入类路径，输出放在下条所列的临时目录。
4. 本项目的临时文件统一放在模组根目录的 `temp`，每次任务单建子目录。修改前的临时备份、编译中间文件和后台测试副本都放在这里，验证通过后清理本次文件。涉及玩法时分别记录编译结果、隔离逻辑测试和实际游戏表现。
5. 作者希望减少长期留存的本地备份。小改动只保留修改前的临时副本，验证通过即清理。每完成一批已验证的修改，向 [GitHub 模组备份目录](https://github.com/CupOfChino/lost-found-system/tree/main/backups/slaySpireMod) 提交源码和对应的可安装 JAR；JAR 沿用 Git LFS，核对远端提交和安装包的 SHA-256。

本地 1.2.3 的回退文件位于[修复前源码压缩包](备份/1.2.2-修复前源码.zip)。旧本地游戏 JAR 在游戏目录的 `Roland/content/Roland.jar` 有一份已核对哈希的相同副本。
