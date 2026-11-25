# 废墟图书馆角色模组 · 1.2.8

《杀戮尖塔》角色模组，包含罗兰与阿尔加利亚。这是本地 1.2.8 的备份。

## 安装

用 Git LFS 检出仓库后，将 [slaySpireMod.jar](dist/slaySpireMod.jar) 放进游戏的 `mods` 文件夹。所需依赖为 ModTheSpire、BaseMod、StSLib 和 ActLikeIt。文件大小为 115092157 字节，SHA-256 为 `7c29390e972509f0c5ff55901e6c60443482661060641b40322cff6af293ea53`。

## 开发与预览

- [src](src) 包含 Java 源码、卡牌文本、图像、音效和演出资源。[pom.xml](pom.xml) 中的 `Steam.path` 应指向开发机器的 `steamapps` 目录。
- [本地特效编辑器](tools/vfx-editor) 可通过 [Windows 启动脚本](tools/打开特效编辑器.cmd) 打开。[武器图集生成脚本](tools/slay_furioso_weapon_frames.py) 用于重建琅琊、轮盘的动作帧。
- [Furioso 游戏渲染录像](preview/Furioso-游戏渲染.mp4) 与[编辑器录像](preview/Furioso-编辑器全段.mp4) 均为当前版本。
- [AI 协作](AI协作.md)、[模组体检与卡组构筑](模组体检与卡组构筑.md) 记录项目结构、机制和历史修改。[美术素材说明](src/main/resources/effects/ART-CREDITS.txt) 记录角色与演出美术来源。
