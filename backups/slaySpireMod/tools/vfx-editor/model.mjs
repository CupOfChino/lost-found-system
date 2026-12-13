export const parameters = {
  pageSmokeIntensity: ['烟气浓度', 0, 2, 0.05, 1],
  pageSmokeReach: ['烟气外扩', 0, 2, 0.05, 1],
  cardFaceCoverage: ['卡面覆盖', 0, 2, 0.05, 1],
  staffIntensity: ['谱线亮度', 0, 2, 0.05, 1],
  staffSpeed: ['环绕速度', 0, 2, 0.05, 1],
  auraIntensity: ['烟雾浓度', 0, 2, 0.05, 1],
  auraReach: ['气流范围', 0, 2, 0.05, 1],
  gloveReach: ['流光长度', 0, 2, 0.05, 1],
  deathWidth: ['演出宽度（像素）', 320, 960, 1, 650]
};

export const cues = {
  page: { name: '书页双剑与资源黑气', actor: '罗兰', fps: 60, frames: 240, image: 'durandal', params: ['pageSmokeIntensity','pageSmokeReach','cardFaceCoverage'] },
  staff: { name: '心灵震颤', actor: '阿尔加利亚', fps: 60, frames: 360, image: 'largo', params: ['staffIntensity','staffSpeed','cardFaceCoverage'] },
  aura: { name: 'Furioso 就绪', actor: '罗兰', fps: 30, frames: 109, image: 'roland', params: ['auraIntensity','auraReach'] },
  glove: { name: '手套第三次攻击', actor: '罗兰', fps: 60, frames: 44, image: 'gloves', params: ['gloveReach'] },
  death: { name: '生死界限', actor: '444 伤害', fps: 20, frames: 72, image: 'deathIcon', params: ['deathWidth'] },
  furioso: { name: 'Furioso 连击', actor: '罗兰', fps: 120, frames: 1, image: 'furiosoCard', params: [] },
  mook: { name: '墨工坊 · 次元斩', actor: '罗兰', fps: 50, frames: 46, image: 'mook', params: [] }
};

export const mookStages=[
  {time:0,name:'银线收束'},{time:.20,name:'裂隙拔刀'},{time:.34,name:'命中与错位'},
  {time:.62,name:'碎片合拢'},{time:.90,name:'复原'}
];

export const assets = {
  durandal: 'cards_Roland/Durandal_p.png', mook: 'cards_Roland/Mo_Roland_p.png',
  largo: 'cards_Roland/cards_Algaria/Largo_p.png', note: 'cards_Roland/cards_Algaria/ScarletNote_Algaria_p.png',
  frame: '512/bg_attack_Roland_s.png', blueFrame: '512/Algaria/bg_attack_Algaria_s.png',
  orb: '512/RolandOrb.png', blueOrb: '512/Algaria/Algaria_orb.png',
  counter: 'effects_Roland/unused-page-cross.png', roland: 'char_Roland/Roland_mask.png', bareRoland: 'char_Roland/Roland.png',
  mookTarget: 'char_Roland/Algaria/Algaria-idle.png',
  gloves: 'relics_Roland/DarkSlientGloves.png', deathIcon: 'powers_Roland/Death_power128.png',
  furiosoCard: 'cards_Roland/Furious_Roland_p.png', furiosoPoses: 'effects_Roland/Furioso/poses.png',
  furiosoOuter: 'effects_Roland/Furioso/outer.png', workshopShot: 'effects_Roland/LuoJi_attack.png',
  furiosoEdge: 'effects_Roland/Furioso/outer-edge.png',
  weaponInk: 'effects_Roland/Furioso/weapon-ink.png',
  RISING: 'effects_Roland/WeaponStrikes/RISING.png', FALLING: 'effects_Roland/WeaponStrikes/FALLING.png',
  WHEELS: 'effects_Roland/WeaponStrikes/WHEELS.png',
  scene: 'scence/Scence2_Roland.png',
  death0: 'effects_Roland/DeathLimit/death-limit-0.png',
  death1: 'effects_Roland/DeathLimit/death-limit-1.png',
  death2: 'effects_Roland/DeathLimit/death-limit-2.png'
};

export const cards = {
  durandal: ['杜兰达尔',2,['漆黑噤默书页','造成 5 点伤害 2 次','造成伤害时，获得 3 层杜兰达尔。']],
  mook: ['墨工坊',2,['漆黑噤默书页 · 造成 11 点伤害','上一张为技能牌时恢复 1 能量，抽 1 张牌','消耗 2 层杜兰达尔额外抽 1 张牌']],
  largo: ['Largo',0,['造成 7 点伤害','命中时震颤层数减少 1 层','触发心灵震颤时抽 1 张牌，获得 1 能量']],
  note: ['血红音符',1,['造成 5 点伤害','获得 3 层反击','触发心灵震颤时反击层数 +2','并施加 1 层震颤']]
};
