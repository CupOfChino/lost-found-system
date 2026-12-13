# 废墟图书馆角色模组 · 1.3.0-beta.11

《杀戮尖塔》角色模组，包含罗兰与阿尔加利亚。本目录备份了[创意工坊](https://steamcommunity.com/sharedfiles/filedetails/?id=3476371730)的 1.3.0-beta.11 版。

修复罗兰持有「杜兰达尔」遗物时开战抽牌可能闪退的问题。

## 罗兰重构

旧日残像取代了记忆计数。打出追忆牌唤起残像，重复唤起同名残像可触发「重现」。收尾人牌通过「委托」让罗兰与残像一起积攒杜兰达尔，烟气可换取格挡、抽牌或杜兰达尔。安洁莉卡可以和罗兰打出联合书页。

**本版通过隔离战斗的 [133 项功能和显示检查](tools/echo-qa/1.3.0-beta.11-checks.txt)，尚未实战测试数值平衡。**

- 参见[残像设计](罗兰旧日残像设计.md)、[收尾人与烟霾](罗兰收尾人与烟霾分组.md)、[美术来源](罗兰残像美术清单.md)和[测试说明](tools/echo-qa/README.md)。
- [联合书页预览](tools/echo-qa/shot.png) · [Furioso](tools/echo-qa/furioso-cuts.mp4) · [澜·舞](tools/echo-qa/blue-dance.mp4)

## 安装

用 Git LFS 检出仓库后，将 [slaySpireMod.jar](dist/slaySpireMod.jar) 放进游戏的 `mods` 文件夹。所需依赖为 ModTheSpire、BaseMod、StSLib 和 ActLikeIt。文件大小为 155659648 字节，SHA-256 为 `d131b91fb615310be3b9b9b53ef1cbdc0ca502144fb123c67a6b80157357121d`。

## 开发与预览

- [src](src) 包含 Java 源码、卡牌文本、图像、音效和演出资源。[pom.xml](pom.xml) 中的 `Steam.path` 应指向开发机器的 `steamapps` 目录。
- [本地特效编辑器](tools/vfx-editor) 可通过 [Windows 启动脚本](tools/打开特效编辑器.cmd) 打开。[武器图集生成脚本](tools/slay_furioso_weapon_frames.py) 用于重建琅琊、轮盘的动作帧。
- [Furioso 游戏渲染录像](preview/Furioso-游戏渲染.mp4) 与[编辑器录像](preview/Furioso-编辑器全段.mp4) 取自 1.2.8。
- [罗兰普通攻击预览](preview/罗兰普通攻击.gif) 展示 1.2.13 的露脸和蒙面朝向。[攻击姿势生成脚本](tools/slay_durandal_pose_1212.py) 使用作者的原作素材重建两张切图。
- [苍蓝残响普通攻击预览](preview/苍蓝残响普通攻击.gif) 展示阿尔加利亚朝敌人挥镰的切图。[姿势生成脚本](tools/slay_algaria_slash.py) 用作者素材重建攻击帧。
- [1.2.22 能力演出](preview/单翼乱谱外刃与拨雾.gif) 展示单翼火翅、身前乱谱、主镰外刃红光、手焰和技能牌拨雾。[腐化之心结算同屏](preview/腐化之心结算同屏.png) 按原版 16∶9 显示范围叠合两位角色各自的分镜。

[能力演出预览](preview/能力演出.gif) 展示初始能力开启的环身乐谱，以及「复仇」的背后烟团和场景雾。全镰流光由「灵能共鸣」开启。

[全镰流光预览](preview/心灵震颤全镰流光.gif) 包含待机、挥镰及受击三种姿势。蓝光沿尾饰、外露镰杆和双刃行进。
- [AI 协作](AI协作.md)、[模组体检与卡组构筑](模组体检与卡组构筑.md) 记录项目结构、机制和历史修改。[美术素材说明](src/main/resources/effects/ART-CREDITS.txt) 记录角色与演出美术来源。
