from pathlib import Path
from PIL import Image, ImageOps
import sys

# 在模组工程下运行，两个参数分别为作者素材目录和预览输出目录。
base, preview = map(Path, sys.argv[1:])
art = Path('src/main/resources/img/char_Roland/Algaria')
source = Image.open(base / 'blue/阿尔加利亚共鸣之镰2SD.webp').convert('RGBA')
idle = Image.open(art / 'Algaria-idle.png').convert('RGBA')
# 默认 SD 已按原画的 0.605 倍绘制；两张图共用足底纵坐标。
scale = 0.605
pose = ImageOps.mirror(source).resize(tuple(round(n * scale) for n in source.size), Image.Resampling.LANCZOS)
attack = Image.new('RGBA', (864, idle.height))
rear_heel = round((source.width - 1 - 705) * scale)
x = attack.width // 2 + (229 - idle.width // 2) - rear_heel
y = 433 - round(406 * scale)
attack.paste(pose, (x, y))
attack.save(art / 'Algaria-attack.png', optimize=True)

stage_size = (640, 390)
frames = []
for frame in (idle, attack):
    stage = Image.new('RGB', stage_size, '#777b82')
    sprite = frame.resize(tuple(round(n * .82) for n in frame.size), Image.Resampling.LANCZOS)
    stage.paste(sprite, (213 - sprite.width // 2, 300 - round(433 * .82)), sprite)
    frames.append(stage)
preview.mkdir(parents=True, exist_ok=True)
frames[0].save(preview / '苍蓝残响普通攻击.gif', save_all=True, append_images=frames[1:],
               duration=[950, 220], loop=0, disposal=2)
