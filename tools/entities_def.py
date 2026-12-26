#!/usr/bin/env python3
"""後室 Wiki 的實體，手動挑選與設定（名字與出沒層級另外從 wiki_entities.json / 層級頁整理）。

E(編號, 身體樣板, 主色, 副色, 臉, 行為, 血量, 傷害, 速度, **選項)

臉：eyes 兩隻眼｜smile 發光的眼睛加一整排牙（笑魘）｜blank 沒有五官｜hollow 黑洞眼窩｜eye1 一隻大眼
    ｜many 好幾隻眼｜party 派對客的 =)｜frown 掃興客｜tv 電視雜訊｜none 不畫
行為：
  hunter  看到就追（大部分敵對實體）
  stare   獵犬型：被盯著會退開，沒被看就追
  smiler  笑魘：只在暗處，被開著的光源或奔跑吸引；盯著它就不動
  angel   被看著時完全不動，沒被看就靠近（鈍人、雕像、稻草人）
  stalker 遠遠跟著你、從不攻擊，但待在附近理智會掉
  ambush  不動，等你走到很近才撲上來
  burst   靠近後鼓脹爆開（爆酸者）
  swarm   一小群一起出現、會攻擊
  neutral 被打才還手
  passive 閒晃，被打會逃
  flee    怕人，看到就躲
  friendly 友善，會看著你；talk=True 的右鍵會說話（沒擦巴別潤唇膏聽不懂）
  static  不會動（陷阱型如果有傷害會攻擊貼近的人：trap）
  trap    不會動，靠太近會被攻擊
  elevator 電梯：右鍵搭乘，隨機到別的層
選項：s=體型倍率 glow=發光顏色（眼睛／臉在黑暗中發光） bright=整隻發光 fx=打中時的效果
  snd=聲音（原版音效組） grp=(最少,最多) 一群 w=出現權重 dark=只在暗處生成 aura=附近每秒掉理智
  talk=會說話 uniq=同一層只會有一隻 lv=手動指定層級 fly=會飛 pat=花紋
"""

E_LIST = []


def E(n, arch, c1, c2, face, ai, hp, dmg=0, spd=0.25, **kw):
    E_LIST.append(dict(n=n, arch=arch, c1=c1, c2=c2, face=face, ai=ai, hp=hp, dmg=dmg, spd=spd, **kw))


# ---- 前幾層最常見的 ----
E(3, "smiler", 0x060608, 0x0a0a0c, "smile", "smiler", 40, 8, 0.30, glow=0xF4F4EC, dark=True, w=10, snd="none", fx="darkness")
E(8, "hound", 0x6C6A66, 0x3E3C3A, "eyes", "stare", 30, 6, 0.34, glow=0xC8C040, w=8, snd="wolf", pat="skin")
E(5, "clump", 0xC89A80, 0x8A4A3A, "none", "hunter", 30, 7, 0.38, w=5, snd="spider", pat="flesh")
E(6, "duller", 0x56595F, 0x46494F, "blank", "angel", 25, 6, 0.30, w=6, snd="none")
E(9, "faceling", 0x1C1C20, 0x2E3A52, "blank", "friendly", 20, 0, 0.23, w=8, talk=True, snd="none")
E(10, "stealer", 0xD8CC98, 0x5A3A30, "hollow", "hunter", 50, 9, 0.30, s=1.15, w=6, snd="zombie", pat="skin")
E(11, "burster", 0x9AA070, 0x6A7A30, "eyes", "burst", 20, 10, 0.30, w=5, snd="slime", fx="poison", pat="spots")
E(15, "wretch", 0x8A8A78, 0x4A4A42, "hollow", "hunter", 25, 5, 0.22, w=8, snd="zombie", fx="hunger", pat="skin")
E(4, "deathmoth", 0x8A7A5A, 0x5A4A30, "eyes", "swarm", 8, 3, 0.35, glow=0xFF4020, grp=(2, 4), w=5, snd="bee", fx="poison", pat="wings")
E(24, "rat", 0x5A5048, 0xC09080, "eyes", "swarm", 6, 2, 0.33, s=0.7, glow=0xFF3030, grp=(2, 4), w=6, snd="silverfish", pat="fur")
E(20, "spider", 0x8A6A4A, 0xB08A60, "eyes", "flee", 4, 0, 0.30, s=0.35, w=6, snd="silverfish", pat="shell")
E(2, "panel", 0x3A3F4A, 0x0D0F14, "eyes", "trap", 30, 6, 0.0, glow=0xF0F0E0, w=3, snd="none")
E(7, "bird", 0xF0D040, 0xE08020, "eyes", "neutral", 6, 12, 0.30, w=2, snd="parrot")
E(12, "small", 0x8A6A9A, 0xC08AB0, "eyes", "passive", 10, 0, 0.25, w=3, snd="frog")
E(13, "tall", 0xD8D8E0, 0xA0A0B0, "blank", "hunter", 30, 1, 0.28, fly=True, fx="teleport", w=2, snd="vex")
E(14, "spider", 0x5A4030, 0x3A2A20, "eyes", "ambush", 35, 8, 0.32, glow=0xD03020, w=4, snd="spider", pat="shell")
E(16, "spider", 0x2A2420, 0x504030, "many", "ambush", 60, 10, 0.15, s=1.8, glow=0xB0F040, w=2, snd="spider", fx="slow", pat="shell")
E(17, "humanoid", 0x6A7A5A, 0xD8C8A0, "hollow", "hunter", 20, 4, 0.24, w=4, snd="husk", fx="poison", pat="spots")
E(18, "tall", 0x2A1A1A, 0x8A1A1A, "eyes", "friendly", 260, 13, 0.30, s=1.2, glow=0xFF2020, talk=True, uniq=True, w=1, lv=[5], snd="none")
E(22, "kite", 0xE04040, 0xF0D040, "eyes", "passive", 6, 0, 0.25, w=3, snd="none", pat="stripes")
E(23, "quad_tall", 0x4A3020, 0x2A1A10, "eyes", "flee", 30, 0, 0.30, w=2, snd="horse", pat="fur")
E(25, "small", 0x2A2A2A, 0xD8D0B0, "eyes", "flee", 12, 0, 0.30, w=3, snd="fox")
E(26, "quad", 0x9A8A7A, 0xE0D0C0, "eyes", "neutral", 20, 6, 0.30, s=0.6, glow=0x80FF80, talk=True, uniq=True, w=1, snd="cat", pat="fur")
E(27, "bird", 0xF4F4F0, 0xF0B030, "eyes", "passive", 6, 0, 0.25, fly=False, w=4, snd="chicken")
E(28, "humanoid", 0xE8C8A8, 0xC03050, "smile", "friendly", 30, 0, 0.23, talk=True, uniq=True, w=1, snd="none")
E(29, "blob", 0xF0A0C0, 0xFFFFFF, "eyes", "passive", 10, 0, 0.25, s=0.5, w=3, snd="cat", pat="fur")
E(30, "tall", 0xD0C0B0, 0x6A3040, "hollow", "hunter", 60, 10, 0.24, uniq=True, w=1, snd="zombie")
E(31, "crawler", 0x8A7A60, 0x6A5A48, "eyes", "ambush", 30, 7, 0.34, glow=0xE8E8E0, w=4, snd="husk", pat="skin")
E(32, "small", 0x101010, 0xF0F0F0, "eyes", "hunter", 25, 6, 0.30, w=5, snd="none")
E(33, "tall", 0x1A1010, 0xD0A020, "eyes", "hunter", 150, 14, 0.26, s=1.6, glow=0xFF2020, uniq=True, w=1, snd="warden")
E(34, "small", 0xE8D0C0, 0xC04060, "eyes", "angel", 14, 5, 0.32, w=4, snd="none")
E(35, "floater", 0xFFF8D0, 0xFFFFFF, "none", "friendly", 4, 0, 0.30, s=0.3, bright=True, w=3, snd="allay")
E(36, "cabinet", 0xB02020, 0x2A2A2A, "eyes", "trap", 40, 6, 0.0, glow=0xF0F060, w=2, snd="none")
E(37, "bird", 0x4A6A9A, 0xE0E0E0, "eyes", "passive", 6, 0, 0.30, w=3, snd="parrot")
E(38, "humanoid", 0x0A0A0A, 0x0A0A0A, "blank", "neutral", 25, 5, 0.25, w=4, snd="none")
E(39, "plant", 0x4A6A2A, 0x3A3020, "none", "trap", 15, 5, 0.0, w=2, snd="none")
E(40, "bird", 0x6A4A2A, 0x9A7A4A, "eyes", "neutral", 8, 4, 0.30, w=3, snd="parrot")
E(41, "humanoid", 0xE8C8A8, 0x6A4A8A, "eyes", "friendly", 30, 0, 0.23, talk=True, uniq=True, w=1, lv=[57], snd="none")
E(42, "serpent", 0x8A8AB0, 0xD0D0F0, "eyes", "neutral", 80, 8, 0.25, s=2.0, glow=0xC0C0FF, fx="sanity", w=1, snd="phantom", pat="scales")
E(43, "humanoid", 0x7A7A7A, 0x5A5A5A, "hollow", "angel", 60, 8, 0.32, w=2, snd="none", pat="stone")
E(44, "cube", 0x5A5A6A, 0x40FF80, "eyes", "static", 10, 0, 0.0, s=0.5, glow=0x40FF80, fly=False, aura=0.3, w=3, snd="none", pat="stone")
E(45, "floater", 0xFF8020, 0xFFD040, "eyes", "hunter", 15, 4, 0.30, bright=True, fx="fire", w=2, snd="blaze")
E(46, "bird", 0xF0E0E0, 0xE04050, "none", "passive", 4, 0, 0.30, s=0.45, w=2, snd="none")
E(47, "small", 0xE8E8E0, 0x2A2A2A, "hollow", "angel", 20, 6, 0.30, uniq=True, w=1, snd="none", pat="fur")
E(48, "spider", 0xC0A880, 0x8A7050, "eyes", "passive", 15, 0, 0.25, w=2, snd="spider", pat="shell")
E(49, "blob", 0x4A2050, 0x5A7A2A, "eyes", "hunter", 40, 6, 0.20, w=2, snd="slime", pat="vines")
E(50, "humanoid", 0xD0B8A8, 0x6A2020, "hollow", "passive", 4, 0, 0.18, uniq=True, w=1, snd="none")
E(51, "fish", 0x0A0A1A, 0x203050, "eyes", "hunter", 30, 8, 0.32, s=2.0, glow=0x40A0FF, w=1, snd="guardian")
E(53, "crawler", 0x3A3530, 0x1A1A18, "eyes", "hunter", 35, 8, 0.36, s=1.3, glow=0xE0E0D0, w=3, snd="spider")
E(54, "panel", 0xF8F8F0, 0x3060E0, "smile", "friendly", 10, 0, 0.0, w=2, snd="none")
E(56, "tree", 0x2A5A2A, 0xE03030, "eyes", "angel", 30, 7, 0.30, glow=0xFF4030, w=2, snd="none")
E(57, "serpent", 0x9AB0A0, 0x6A8070, "eyes", "hunter", 18, 4, 0.30, fx="wither", w=3, snd="silverfish")
E(58, "humanoid", 0x2A2A2A, 0xE08020, "eyes", "neutral", 40, 8, 0.27, glow=0xFF9020, uniq=True, w=1, snd="none")
E(59, "serpent", 0x8A7A50, 0x6A5A38, "eyes", "ambush", 25, 6, 0.30, glow=0xF0E040, w=3, snd="silverfish", pat="carpet")
E(60, "spider", 0x0A0A0A, 0x1A1A1A, "eyes", "ambush", 25, 6, 0.34, glow=0xF0F0F0, fx="sanity", w=3, snd="spider")
E(61, "quad", 0x6A4A2A, 0xF0F0E0, "eyes", "neutral", 8, 3, 0.32, s=0.4, w=3, snd="silverfish", pat="fur")
E(62, "tall", 0x2A2A2A, 0x1A1A1A, "eyes", "hunter", 50, 8, 0.30, s=1.5, glow=0xE0E0E0, dark=True, w=2, snd="none")
E(63, "humanoid", 0xA07060, 0x6A2020, "hollow", "hunter", 35, 7, 0.26, w=2, snd="zombie", pat="flesh")
E(66, "humanoid", 0x5A6A7A, 0x80E0FF, "eyes", "hunter", 35, 7, 0.28, glow=0x80E0FF, fx="shock", w=2, snd="none")
E(67, "humanoid", 0xF0D020, 0xF0D020, "party", "hunter", 40, 7, 0.30, talk=True, w=16, grp=(1, 3), snd="none")
E(68, "humanoid", 0x9A9AA0, 0x6A6A70, "frown", "friendly", 25, 0, 0.23, talk=True, w=3, snd="none")
E(70, "moth", 0x3A3A2A, 0xF0FF80, "none", "passive", 2, 0, 0.30, s=0.3, bright=True, grp=(2, 5), w=3, snd="none")
E(73, "blob", 0x101018, 0x302040, "eyes", "hunter", 40, 6, 0.20, glow=0xB040FF, fx="wither", w=2, snd="slime")
E(75, "serpent", 0x5A6A3A, 0xA0A050, "eyes", "ambush", 30, 6, 0.28, s=1.5, glow=0xF0F040, fx="hypnosis", w=2, snd="silverfish", pat="scales")
E(76, "bird", 0xF0D020, 0xF08020, "eyes", "passive", 4, 0, 0.20, s=0.45, fly=False, uniq=True, w=1, snd="none")
E(77, "humanoid", 0xC8A888, 0x4A5A8A, "eyes", "neutral", 25, 6, 0.26, w=2, snd="none")
E(78, "floater", 0x80F0FF, 0xC0FFFF, "none", "passive", 4, 0, 0.30, s=0.35, bright=True, w=2, snd="allay")
E(79, "humanoid", 0xD8C8A0, 0x8A8070, "eyes", "passive", 20, 0, 0.20, w=3, snd="none")
E(81, "cabinet", 0xA0A0A8, 0x606068, "none", "elevator", 100, 0, 0.0, w=2, snd="none", pat="metal")
E(83, "boxhead", 0x7A6A5A, 0x5A4A3A, "eyes", "friendly", 30, 0, 0.20, talk=True, uniq=True, w=1, snd="none")
E(84, "quad", 0x6A8A4A, 0xD0B040, "eyes", "friendly", 20, 0, 0.22, s=0.6, talk=True, uniq=True, w=1, snd="none")
E(87, "humanoid", 0xE8D8D0, 0xC03030, "eyes", "flee", 15, 0, 0.30, uniq=True, w=1, snd="none")
E(88, "boxhead", 0xB8B8C0, 0x8A8A90, "eyes", "friendly", 30, 0, 0.22, glow=0x60E0FF, talk=True, w=3, snd="golem", pat="metal")
E(89, "blob", 0xB07060, 0x6A3030, "eyes", "hunter", 15, 4, 0.28, s=0.6, fx="poison", w=3, snd="slime", pat="flesh")
E(90, "boxhead", 0x9A9AA8, 0x6A6A78, "eyes", "neutral", 60, 9, 0.25, glow=0x60A0FF, w=2, snd="golem", pat="metal")
E(92, "quad", 0xE8DCC8, 0x5A4030, "eyes", "friendly", 10, 0, 0.32, s=0.45, uniq=True, w=1, snd="fox", pat="fur")
E(93, "spider", 0x1A1A1A, 0x3A3030, "many", "hunter", 80, 12, 0.30, s=2.2, glow=0xFF3030, uniq=True, w=1, snd="spider")
E(95, "moth", 0x40FF40, 0xFF40FF, "none", "passive", 4, 0, 0.30, s=0.4, bright=True, grp=(1, 3), w=2, snd="none", pat="glitch")
E(96, "tall", 0x3A3A3A, 0x6A6A6A, "eyes", "angel", 40, 7, 0.30, glow=0xF0E080, w=2, snd="none")
E(97, "floater", 0xE0E8F0, 0xA0B0C0, "hollow", "hunter", 20, 5, 0.30, w=3, snd="vex")
E(99, "humanoid", 0xF0F0F0, 0xE03030, "smile", "friendly", 40, 0, 0.23, talk=True, uniq=True, w=1, snd="none")
E(100, "car", 0xE0B020, 0x2A2A2A, "eyes", "static", 200, 0, 0.0, s=1.4, uniq=True, w=1, snd="none", pat="metal")
E(101, "humanoid", 0x8A8A90, 0x6A2A2A, "eyes", "friendly", 30, 0, 0.23, s=0.85, talk=True, w=2, snd="none", pat="metal")
E(102, "headless", 0x3A2A20, 0x1A1A1A, "none", "hunter", 70, 10, 0.32, dark=True, uniq=True, w=1, snd="none")
E(104, "cube", 0x2A5AA0, 0x31A8FF, "eyes", "trap", 20, 8, 0.0, s=0.6, fly=False, glow=0x31A8FF, w=2, snd="none")
E(109, "floater", 0xF04080, 0xF0D040, "smile", "friendly", 20, 0, 0.25, s=2.0, uniq=True, w=1, snd="none")
E(110, "floater", 0xE03030, 0xF0F0F0, "eyes", "ambush", 10, 6, 0.30, s=0.9, w=3, snd="none")
E(111, "humanoid", 0x2A2A2A, 0xE8E8E8, "blank", "hunter", 50, 9, 0.30, uniq=True, w=1, snd="none")
E(112, "floater", 0x302838, 0x504060, "eyes", "hunter", 25, 6, 0.30, glow=0xFF3040, fx="wither", w=3, snd="vex")
E(113, "blob", 0x8A8A88, 0x6A6A68, "eyes", "static", 6, 0, 0.0, s=0.3, w=2, snd="none", pat="stone")
E(114, "tall", 0x0A0A0A, 0x0A0A0A, "eyes", "friendly", 40, 0, 0.23, glow=0xFFFFFF, talk=True, uniq=True, w=1, snd="none")
E(116, "humanoid", 0xE8F0F0, 0x60A0A0, "hollow", "hunter", 35, 7, 0.27, w=2, snd="none")
E(120, "boxhead", 0x5A5A60, 0xC02020, "eyes", "hunter", 80, 12, 0.30, glow=0xFF2020, uniq=True, w=1, snd="golem", pat="metal")
E(121, "blob", 0xC0A860, 0x8A7040, "eyes", "neutral", 100, 8, 0.18, s=1.5, w=1, snd="slime", pat="spots")
E(124, "humanoid", 0x3A2A4A, 0x6A4A8A, "eyes", "friendly", 30, 0, 0.23, glow=0xC0A0FF, talk=True, uniq=True, w=1, snd="none")
E(126, "humanoid", 0xC8A860, 0x5A4A30, "eyes", "angel", 30, 6, 0.30, w=3, snd="none", pat="straw")
E(131, "tall", 0x2A1A2A, 0x6A1A2A, "many", "friendly", 60, 0, 0.23, glow=0xF0C040, talk=True, uniq=True, w=1, snd="none")
E(132, "boxhead", 0x4A4A50, 0x5A6AA0, "tv", "neutral", 30, 6, 0.25, glow=0xC0D0FF, w=2, snd="none")
E(133, "humanoid", 0x3A4A7A, 0xD0B080, "eyes", "friendly", 25, 0, 0.27, talk=True, uniq=True, w=1, snd="none")
E(134, "centipede", 0x6A2A1A, 0xC0603A, "eyes", "hunter", 20, 5, 0.30, fx="sanity", dark=True, w=3, snd="silverfish", pat="shell")
E(135, "humanoid", 0xA02020, 0xD0A020, "eyes", "neutral", 30, 6, 0.27, w=1, snd="none")
E(137, "tall", 0x2A2A3A, 0x1A1A1A, "blank", "friendly", 30, 0, 0.23, talk=True, uniq=True, w=1, snd="none", pat="stripes")
E(140, "humanoid", 0xF0E0D8, 0xF0D060, "eyes", "friendly", 30, 0, 0.23, talk=True, uniq=True, w=1, snd="none")
E(141, "cube", 0x2A2A3A, 0x8080FF, "eye1", "neutral", 30, 5, 0.25, glow=0x8080FF, fx="teleport", w=2, snd="none")
E(143, "plant", 0x8A1A1A, 0x5A1010, "none", "trap", 10, 4, 0.0, fx="slow", w=3, snd="none")
E(144, "humanoid", 0x5A5A5A, 0x8A7A5A, "hollow", "hunter", 30, 6, 0.26, w=2, snd="none")
E(150, "humanoid", 0xD0B8A0, 0x3A3A4A, "eyes", "stalker", 30, 0, 0.27, aura=0.15, w=3, snd="none")
E(152, "cube", 0x8A8A8A, 0x5A5A5A, "none", "ambush", 25, 7, 0.30, fly=False, w=2, snd="none")
E(155, "blob", 0xD06070, 0x8A2A3A, "eyes", "passive", 20, 0, 0.20, w=2, snd="slime", pat="flesh")
E(157, "humanoid", 0xF0F0F0, 0x2A3A8A, "eyes", "hunter", 30, 6, 0.38, w=3, snd="none")
E(160, "humanoid", 0x3050C0, 0xD03030, "eyes", "friendly", 40, 0, 0.28, talk=True, w=1, snd="none")
E(164, "floater", 0x8A1010, 0xFF2020, "eye1", "ambush", 25, 7, 0.30, glow=0xFF2020, dark=True, w=1, snd="none")
E(166, "crawler", 0x6A6A70, 0xC08030, "eyes", "hunter", 35, 7, 0.32, glow=0xFFA040, w=2, snd="golem", pat="metal")
E(167, "blob", 0xF0D8B0, 0xF080B0, "eye1", "trap", 80, 8, 0.0, s=2.0, w=1, snd="slime")
E(169, "plant", 0xF0F0E8, 0xD04040, "smile", "trap", 10, 3, 0.0, fx="spores", w=2, snd="none", pat="spots")
E(173, "cube", 0xC0A080, 0x806040, "none", "ambush", 20, 6, 0.30, s=0.5, fly=False, w=2, snd="none")
E(175, "kite", 0x7A3AA0, 0xD0B040, "none", "friendly", 30, 0, 0.25, talk=True, uniq=True, w=1, snd="none", pat="stripes")
E(180, "quad", 0x101010, 0x202020, "eyes", "friendly", 20, 0, 0.30, s=0.55, glow=0xF0E040, uniq=True, w=1, snd="cat", pat="fur")
E(182, "humanoid", 0x2A2A2A, 0xE8E8E8, "blank", "friendly", 25, 0, 0.27, talk=True, w=1, snd="none")
E(185, "humanoid", 0x3A3A3A, 0x8A2A2A, "smile", "friendly", 25, 0, 0.23, talk=True, uniq=True, w=1, snd="none")
E(186, "humanoid", 0x1A1A1A, 0xD02020, "eyes", "friendly", 25, 0, 0.25, talk=True, uniq=True, w=1, snd="none")
E(187, "humanoid", 0x6A6A7A, 0x8080FF, "eyes", "hunter", 25, 6, 0.27, glow=0x8080FF, w=2, snd="none")
E(190, "humanoid", 0x111111, 0xE0E0E0, "blank", "neutral", 40, 8, 0.27, w=2, snd="none")
E(192, "bird", 0x7A7A8A, 0xA0A0B0, "eyes", "flee", 6, 0, 0.30, w=3, snd="parrot")
E(196, "humanoid", 0xE8E0D8, 0x1A1A1A, "eyes", "friendly", 20, 0, 0.25, s=0.9, talk=True, uniq=True, w=1, snd="none")
E(197, "humanoid", 0x5A3A2A, 0xD0A040, "eyes", "friendly", 25, 0, 0.23, talk=True, w=2, snd="none")
E(198, "small", 0x60A060, 0x90D090, "eyes", "passive", 15, 0, 0.20, uniq=True, w=1, snd="none", pat="fur")
E(199, "humanoid", 0x4A6A9A, 0x2A2A2A, "eyes", "friendly", 25, 0, 0.23, talk=True, uniq=True, w=1, snd="none")
E(200, "boxhead", 0xC0C0C8, 0x4080E0, "eyes", "friendly", 15, 0, 0.25, s=0.6, glow=0x60C0FF, w=2, snd="golem", pat="metal")
E(201, "quad_tall", 0xE8E8E0, 0x3080E0, "eyes", "flee", 20, 0, 0.32, s=0.8, glow=0x40A0FF, w=2, snd="goat", pat="rings")
E(202, "tall", 0x3A1A1A, 0xC0A040, "eyes", "hunter", 90, 12, 0.30, s=1.3, glow=0xFF3020, uniq=True, w=1, snd="none")
E(204, "humanoid", 0xC8B8A8, 0x6A6A70, "blank", "stalker", 20, 0, 0.27, aura=0.2, w=3, snd="none")
E(207, "fish", 0x60F0FF, 0xC0FFFF, "eyes", "friendly", 6, 0, 0.30, s=0.4, bright=True, w=3, snd="none")
E(210, "humanoid", 0xD8C0A0, 0x4A6A3A, "eyes", "neutral", 25, 6, 0.27, w=2, snd="none")
E(215, "cube", 0xB08040, 0x806030, "eyes", "passive", 30, 0, 0.15, fly=False, glow=0xFFD080, w=2, snd="golem", pat="metal")
E(216, "humanoid", 0x8A8A80, 0x6A6A60, "hollow", "static", 60, 0, 0.0, w=2, snd="none", pat="stone")
E(220, "quad", 0x151515, 0x2A2A2A, "eyes", "neutral", 20, 5, 0.32, s=0.55, glow=0x60FF60, uniq=True, w=1, snd="cat", pat="fur")
E(222, "humanoid", 0x6A6A6A, 0x3A3A3A, "eyes", "hunter", 50, 9, 0.27, s=1.15, glow=0xFF2020, fx="sanity", w=2, snd="golem", pat="metal")
E(226, "bird", 0x151515, 0x2A2A2A, "eyes", "neutral", 10, 4, 0.30, glow=0xE0E0E0, w=2, snd="parrot")
E(227, "bird", 0x8A9A7A, 0x5A6A4A, "none", "swarm", 4, 2, 0.35, s=0.45, grp=(3, 5), w=2, snd="bee", pat="metal")
E(230, "humanoid", 0x5A4A3A, 0x3A2A1A, "eyes", "hunter", 30, 7, 0.27, glow=0xE0C060, w=3, snd="none")
E(231, "humanoid", 0x5A4A3A, 0x2A2A2A, "eyes", "hunter", 35, 7, 0.26, w=3, snd="none")
E(232, "humanoid", 0x4A6A6A, 0x2A4A4A, "hollow", "hunter", 30, 7, 0.27, w=3, snd="drowned")
E(234, "humanoid", 0x5A5A5A, 0x3A3A3A, "eyes", "hunter", 30, 6, 0.27, w=2, snd="none")
E(250, "car", 0x7A7A80, 0x2A2A2A, "none", "friendly", 15, 0, 0.25, s=0.35, w=2, snd="none", pat="metal")
E(283, "fish", 0x7A8A9A, 0xE0E0E0, "eyes", "hunter", 25, 7, 0.32, w=3, snd="guardian")
E(299, "kraken", 0x6A2A3A, 0xC06070, "eyes", "static", 1000, 14, 0.0, s=5.5, uniq=True, w=1, snd="guardian", lv=[29])          # 克拉肯：一直在休眠
E(315, "moth", 0x3A2A20, 0xFFB040, "none", "passive", 2, 0, 0.30, s=0.3, bright=True, grp=(2, 4), w=3, snd="none")
E(326, "blob", 0x1A1A2A, 0x8A1A2A, "eyes", "ambush", 40, 8, 0.30, glow=0xFF2030, w=2, snd="none")
E(332, "small", 0xE0A030, 0x5A5A6A, "eyes", "friendly", 20, 0, 0.25, talk=True, w=2, snd="none")
E(346, "humanoid", 0xF0F0F0, 0x8A9AD0, "eyes", "friendly", 30, 0, 0.23, talk=True, uniq=True, w=1, snd="rabbit")
E(365, "floater", 0x60D0C0, 0x80FF80, "none", "passive", 10, 0, 0.20, s=1.2, bright=True, w=3, snd="none")
E(380, "boxhead", 0xD0D0D8, 0x40A0FF, "eyes", "neutral", 100, 12, 0.27, s=1.3, glow=0x40A0FF, w=1, snd="golem", pat="metal")
E(398, "quad_tall", 0x2A3A2A, 0x60FF80, "eyes", "hunter", 50, 9, 0.38, glow=0x60FF80, grp=(2, 3), w=2, snd="horse")
E(440, "tall", 0xF8F8F0, 0xFFFFE0, "blank", "neutral", 80, 10, 0.25, s=1.4, bright=True, fx="blind", uniq=True, w=1, snd="none")
E(456, "quad_tall", 0xC0D0E0, 0x80A0C0, "eyes", "neutral", 30, 6, 0.30, s=0.9, w=2, snd="hoglin", pat="fur")
E(467, "humanoid", 0x3A4A6A, 0x2A2A2A, "eyes", "neutral", 30, 6, 0.25, w=2, snd="none")
E(471, "tall", 0x6A5A4A, 0xC0B090, "eyes", "friendly", 40, 0, 0.23, talk=True, uniq=True, w=1, snd="parrot", pat="feathers")
E(503, "blob", 0x7A5A3A, 0xC07030, "eyes", "hunter", 150, 14, 0.16, s=2.0, glow=0xFFA030, uniq=True, w=1, snd="golem", pat="metal")
E(555, "humanoid", 0xC8A860, 0x5A4A30, "eyes", "angel", 30, 6, 0.30, uniq=True, w=1, snd="none", pat="straw")
E(600, "floater", 0x80C0FF, 0xFFFFFF, "none", "neutral", 20, 6, 0.30, bright=True, fx="poison", w=2, snd="none")
E(700, "floater", 0xFFD040, 0xFFF0A0, "eyes", "friendly", 60, 0, 0.25, s=1.5, bright=True, talk=True, uniq=True, w=1, snd="none")
E(740, "tall", 0xE0E0E0, 0xC0A040, "blank", "neutral", 150, 14, 0.25, s=1.3, uniq=True, w=1, snd="none")
E(776, "car", 0x7A5A3A, 0x5A5A5A, "eyes", "hunter", 60, 10, 0.35, glow=0xFFD060, w=2, snd="none", pat="rust")
E(777, "car", 0x5A1A10, 0x1A1A1A, "eyes", "hunter", 80, 14, 0.40, glow=0xFFF0C0, uniq=True, w=1, snd="none", pat="metal")
E(800, "humanoid", 0xF0F0F0, 0x8A1A1A, "hollow", "hunter", 70, 10, 0.28, s=1.2, uniq=True, w=1, snd="none")
E(888, "quad_tall", 0x1A1A1A, 0x3A3A3A, "eyes", "angel", 60, 10, 0.32, glow=0xE0E0E0, uniq=True, w=1, snd="horse")
E(900, "rider", 0x140C0A, 0x0A0A0C, "eyes", "hunter", 260, 10, 0.30, s=1.15, glow=0xFF7020, uniq=True, w=1, snd="none", lv=[9])     # 九層之靈：無首的騎士（BossEntity）
E(987, "tall", 0x4A4A4A, 0x8A1A1A, "eyes", "static", 300, 0, 0.0, s=2.2, glow=0xFF4020, aura=0.5, uniq=True, w=1, snd="none")

# Wiki 上有、但這裡不做成生物的（概念、病毒、黑洞、軟體、建築、團體、已滅絕、故事）：
SKIPPED = [1, 19, 21, 52, 55, 64, 65, 69, 74, 80, 82, 85, 106, 123, 125, 128, 129, 142, 179, 189, 191, 194, 246, 288, 297,
           333, 350, 400, 404, 415, 500, 666, 699, 709, 720, 999]

# 名字從 Wiki 抓下來會有雜訊，這裡修正
# ---- 層級自己的原生實體：沒有編號，寫在層級頁裡（Level 24、30、31、32、40、41、46） ----
E(9024, "spider", 0xD8D0B8, 0xA89878, "eyes", "passive", 16, 0, 0.22, s=1.3, w=5, grp=(3, 6), snd="none", lv=[24])               # 月蟎：無害，會避開人
E(9030, "floater", 0x8A6AB0, 0xC8A8E0, "eyes", "hunter", 14, 3, 0.30, s=0.6, w=5, fx="hypnosis", aura=0.4, snd="none", lv=[30])     # 記憶潛伏者：小型魷魚
E(9031, "humanoid", 0xE0B090, 0x30343C, "blank", "friendly", 30, 0, 0.23, w=6, talk=True, uniq=True, snd="none", lv=[31])        # 教練：條紋教練服、棕髮的無面人
E(9032, "queen", 0xD8D0C0, 0x18181E, c3=0x6A5A30, face="hollow", ai="stalker", hp=320, dmg=0, spd=0.22, s=1.3, w=1, uniq=True, snd="none", lv=[32])             # 骷髏女皇：高大、破舊的黑裙
E(9132, "gown", 0xE8DCD4, 0xC86A20, c3=0x14100E, face="eyes", ai="passive", hp=40, dmg=0, spd=0.22, w=1, uniq=True, snd="none", lv=[32])                       # 貝麗：橙色長裙、面色蒼白
E(9007, "serpent", 0x10161C, 0x2A3A44, "many", "hunter", 420, 14, 0.4, s=7.0, uniq=True, fly=True, glow=0xB0E8E0, w=1, snd="guardian", lv=[7])   # 七層之物
E(9107, "fish", 0x5A7A80, 0xB0C0B8, "hollow", "hunter", 300, 10, 0.4, s=5.0, uniq=True, w=1, snd="guardian", lv=[7])                # 小小
E(9077, "spider", 0x4A3626, 0xA08050, "many", "hunter", 280, 11, 0.30, s=1.9, glow=0xD0F060, uniq=True, w=1, snd="spider", pat="shell", lv=[77])   # Nguithr'xurh 女王
E(9040, "tall", 0xD8B090, 0x2868D8, "eyes", "friendly", 60, 0, 0.18, w=4, talk=True, uniq=True, snd="none", lv=[40])             # Pat：拉長的人形、亮藍襯衫
E(9041, "serpent", 0x8A8478, 0x5A544A, "hollow", "ambush", 40, 7, 0.28, s=2.0, w=3, snd="silverfish", lv=[41])                    # 膠原利維坦：半石化的骨骼
E(9046, "floater", 0xD8B870, 0xB08840, "hollow", "hunter", 24, 6, 0.32, s=1.4, w=5, snd="none", lv=[46])                          # 沙靈

# ---- Level 51–100 ----
E(9057, "humanoid", 0xE8C8B0, 0x88A8D0, "eyes", "friendly", 30, 0, 0.23, w=6, talk=True, uniq=True, snd="none", lv=[57])         # 畫家：穿褪色藍睡衣
E(9157, "tall", 0xF0F0EC, 0x3060A0, "blank", "friendly", 60, 0, 0.18, w=4, talk=True, uniq=True, snd="none", lv=[57])            # 壁畫師：白紗、藍色陶面具
E(9061, "tall", 0xC8B090, 0xF0F0F0, "hollow", "flee", 20, 0, 0.30, w=5, snd="none", lv=[61])                                     # 球童：骨瘦如柴
E(9161, "humanoid", 0x4A8A3A, 0x2A5A2A, "blank", "passive", 30, 0, 0.22, w=5, snd="none", lv=[61])                               # 果嶺維護員
E(9064, "crawler", 0x4A4038, 0x2A2420, "eyes", "hunter", 40, 8, 0.33, s=1.5, w=6, dark=True, snd="silverfish", lv=[64])          # 潛伏者：蟲狀身體，怕光
E(9080, "humanoid", 0x8A8A90, 0x5A5A62, "blank", "passive", 20, 0, 0.18, w=6, talk=True, snd="none", lv=[80])                    # 模糊的居民
E(9085, "quad", 0xC8C8D0, 0x4060A0, "eyes", "hunter", 35, 7, 0.32, glow=0xFF3020, w=5, snd="golem", pat="metal", lv=[85])        # 機器寵物
E(9097, "humanoid", 0x6A705A, 0x3A3A30, "hollow", "hunter", 24, 4, 0.16, w=8, grp=(2, 4), fx="slow", lv=[97])                    # 食屍鬼：走得慢，抓住人就不放
E(9098, "humanoid", 0xB0A090, 0x707078, "blank", "static", 20, 0, 0.0, w=6, snd="none", lv=[98])                                 # 失焦的客人
E(9099, "humanoid", 0x8A6A50, 0x6A3A20, "hollow", "friendly", 30, 0, 0.20, w=8, talk=True, lv=[99])                              # 鎮上的食屍鬼

# ---- 層級頁自己寫的、沒有編號的實體（9 + 層級）：原本那幾層標了「有實體」卻一隻都沒有 ----
E(9047, "quad", 0x6A6A64, 0x3A3A38, "eyes", "stalker", 16, 0, 0.32, glow=0xC8B040, w=4, snd="wolf", pat="fur", lv=[47])          # 偵察狼：長時間近距離跟著你，不攻擊
E(9065, "centipede", 0x0C0A0C, 0x5A0A10, "eyes", "hunter", 30, 7, 0.32, s=2.0, glow=0x9A1018, w=8, snd="spider", pat="shell", lv=[65])  # 血蜈蚣：兩公尺長、黑亮外骨骼
E(9121, "humanoid", 0xC8B8A8, 0x4A3A5A, "eyes", "friendly", 30, 0, 0.24, glow=0xA050F0, w=5, talk=True, snd="none", lv=[121])      # 紫眸者
E(9122, "bird", 0x8A7A64, 0x1A1A1A, "eyes", "neutral", 10, 3, 0.30, s=1.4, w=4, snd="chicken", lv=[121])                           # 躍鵝
E(9144, "tall", 0x2A2A30, 0x4A4A52, "eye1", "neutral", 300, 16, 0.24, s=4.0, glow=0xFFF8D8, w=6, snd="none", lv=[144])              # Effulgentine：巨大的人形，頭上的光來回掃
E(9145, "tall", 0x1A1A1E, 0x2A2A30, "hollow", "hunter", 300, 14, 0.27, s=4.0, w=4, snd="warden", lv=[144])                          # 追捕時會把自己的燈熄掉
E(9158, "gown", 0xE8E0D0, 0x2A2420, "blank", "neutral", 40, 8, 0.24, w=6, snd="none", lv=[157])                                     # 棋子：守著自己的國域
E(9187, "blob", 0xC8A040, 0x8A6A20, "none", "stalker", 30, 0, 0.20, s=1.6, w=6, snd="none", pat="fur", lv=[187])                    # 草垛
E(9202, "tall", 0x2A2A2C, 0x1A1A1C, "blank", "stalker", 20, 0, 0.26, w=4, snd="none", lv=[202])                                     # 書寫者：只在遠處看著
E(9215, "humanoid", 0xC8B088, 0x7A6A90, "hollow", "hunter", 28, 6, 0.24, w=6, snd="zombie", fx="poison", pat="spots", lv=[215])     # 鏽蝕體：繃緊的塑膠袋和真空包裝的肉
E(9234, "humanoid", 0xB8B0A8, 0x5A5450, "blank", "hunter", 45, 8, 0.30, w=6, snd="none", lv=[234])                                  # 擬形者
E(9247, "tall", 0x4A7A38, 0x2E4A22, "hollow", "neutral", 140, 14, 0.22, s=1.5, w=5, snd="none", pat="fur", lv=[247])                # 園丁：被打才還手
E(9253, "small", 0xC8B8A8, 0x5A3A4A, "blank", "ambush", 14, 4, 0.34, s=0.9, w=6, snd="none", lv=[253])                              # 幼年無面靈：靠太近、太吵就撲上來
E(9280, "tall", 0x101014, 0x1C1C22, "blank", "angel", 40, 8, 0.32, w=6, snd="none", lv=[280])                                       # 追逐者：你不動，它也不動
E(9298, "small", 0x3A4A6A, 0x8A2A2A, "hollow", "angel", 16, 5, 0.30, w=6, snd="none", lv=[298])                                     # 「孩子」：咯咯笑著逼近


NAMES = {
    18: ("The Beast of Level 5", "第五層的野獸"), 9007: ("The Thing on Level 7", "七層之物"), 9107: ("Tiny", "小小"),
    9132: ("Belle", "貝麗"), 9077: ("Nguithr'xurh Queen", "Nguithr'xurh 女王"),
    9057: ("The Painter", "畫家"), 9157: ("The Muralist", "壁畫師"), 9061: ("Caddy", "球童"), 9161: ("Greenskeeper", "果嶺維護員"),
    9064: ("Lurker", "潛伏者"), 9080: ("Resident", "模糊的居民"), 9085: ("Robot Pet", "機器寵物"), 9097: ("Ghoul", "食屍鬼"),
    9098: ("Unfocused Guest", "失焦的客人"), 9099: ("Ghoultown Local", "食屍鬼鎮民"),
    9047: ("Scout Wolf", "偵察狼"), 9065: ("Blood Centipede", "血蜈蚣"), 9121: ("Violet-Eyed", "紫眸者"), 9122: ("Leap Goose", "躍鵝"),
    9144: ("Effulgentine", "Effulgentine"), 9145: ("Effulgentine (Dark)", "熄燈的 Effulgentine"), 9158: ("Chessfolk", "棋子"),
    9187: ("Hay-Stack", "草-垛"), 9202: ("The Writer", "書寫者"), 9215: ("Corroded", "鏽蝕體"), 9234: ("Mimeform", "擬形者"),
    9247: ("Gardener", "園丁"), 9253: ("Child Faceling", "幼年無面靈"), 9280: ("Chaser", "追逐者"), 9298: ("\"Child\"", "「孩子」"),
    9024: ("Moon Mite", "月蟎"), 9030: ("Memory Lurker", "記憶潛伏者"), 9031: ("The Coach", "教練"), 9032: ("The Skeleton Queen", "骷髏女皇"),
    9040: ("Pat", "Pat"), 9041: ("Collagen Leviathan", "膠原利維坦"), 9046: ("Sand Spirit", "沙靈"),
    5: ("Clump", "肢團"), 11: ("Burster", "爆酸者"), 12: ("Dunk", "灌籃崽"), 14: ("Reviook", "地棲怪"),
    16: ("Nguithr'xurh", "Nguithr'xurh"), 17: ("Crawler", "爬菌"), 20: ("Scit", "旱蝦"), 22: ("Warning Kite", "警告風箏"),
    24: ("Death Rat", "屍鼠"), 26: ("Samantha", "薩曼莎"), 31: ("Camo Crawler", "迷彩爬行者"), 34: ("Dollface", "娃娃臉"),
    35: ("Light Guide", "微光向導"), 36: ("Cannibal Cuisine", "人制品售貨機"), 38: ("Humanoid", "類人"), 39: ("Organigun", "生物槍"),
    41: ("The Artist", "藝術家"), 44: ("Gossip Beacon", "八卦標燈"), 45: ("Chupavida", "汲碌焰靈"), 53: ("Crevice Creature", "狹隙生物"),
    55: ("Acathasia", "亢奮原"), 61: ("Coconut Snare", "椰餌"), 66: ("Shocker Ghoul", "奪神屍"), 67: ("Partygoer", "派對客 =)"),
    68: ("Partypooper", "掃興客"), 84: ("King Rasputin Bartholemew III", "拉斯普京·巴塞洛繆國王三世"), 104: ("Photoshop", "Photoshop"),
    110: ("Carnivorous Balloon", "食肉氣球"), 132: ("TV Head", "電視腦袋"), 133: ("The Mail Carrier", "信使"),
    135: ("The Bellhopper", "行李員"), 137: ("The Musician", "音樂家"), 143: ("Snatcher Weed", "掠奪者雜草"), 144: ("Nonbeliever", "偽皈依者"),
    152: ("Xerox", "易形複製者"), 164: ("The Scarlet Eye", "猩紅之眼"), 167: ("The Party Host", "派對之主"), 173: ("Evocationary", "呼喚"),
    175: ("Webmaker", "織網者"), 180: ("Berry", "Berry"), 201: ("Blue-Ringed Deerling", "藍環鹿"), 222: ("Soulsucker", "噬靈人"),
    227: ("Model Fighter", "模型戰鬥機"), 230: ("Bagger", "兜帽商人"), 231: ("Porter", "搬運工"), 299: ("The Kraken", "克拉肯"),
    503: ("Volts", "伏特"), 2: ("The Window", "窗戶"), 4: ("Deathmoth", "死亡飛蛾"), 6: ("Duller", "鈍人"), 8: ("Hound", "獵犬"),
    9: ("Faceling", "無面靈"), 10: ("Skin-Stealer", "竊皮者"), 15: ("Wretch", "悲屍"), 13: ("Transporter", "傳送者"),
    32: ("Animation", "動畫"), 43: ("Dracolith", "龍石像"), 46: ("Lucky Crane", "幸運紙鶴"), 48: ("Livingshed", "活體居蛛"),
    56: ("Killer Christmas Tree", "聖誕樹殺手"), 57: ("Leech Adder", "蛭蛇"), 59: ("Snagsturt", "伏絨"), 62: ("Legger", "長足者"),
    70: ("Bulb-Bug", "燈泡蟲"), 73: ("Abyssal Ooze", "深異濃液"), 75: ("Wrangler", "牧蛇"), 76: ("What the hell is this?", "這你嗎啥啊？"),
    77: ("Part-timer", "擬態客"), 78: ("Chrono-Wisp", "時之煙縷"), 79: ("Wanderer", "流浪異人"), 81: ("Elevator", "電梯"),
    89: ("Tendril Frog", "肉蛻"), 95: ("Reality Bug", "現實之蟲"), 97: ("Scream Eater", "尖噬怪"), 101: ("Squire", "扈從"),
    112: ("Wraith", "惡魂"), 113: ("Pensive Pet Rock", "沉思寵物石"), 116: ("Dentist", "牙醫"), 121: ("Bone Thief", "骨盜"),
    126: ("Scarecrow", "稻草人"), 134: ("Phobic Centipede", "恐懼蜈蚣"), 141: ("Ambassador", "特使"), 150: ("Stalker", "潛行者"),
    157: ("Homerunner", "跑壘手"), 160: ("Backrooms Superhero", "後室超級英雄"), 166: ("Rivech", "裂械"), 182: ("Masked Messenger", "蒙面信使"),
    187: ("Servant", "僕從"), 190: ("Man in Black", "黑衣人"), 192: ("Swindlebird", "欺詐鳥"), 197: ("Jazzhead", "爵士腦"),
    200: ("My Friend", "我的朋友"), 204: ("Tagalong", "鬼伴"), 207: ("Will o' Wave", "浪引"), 210: ("Imposter", "內鬼"),
    215: ("Bronze Builder", "青銅建造者"), 216: ("Petrified Subject", "源始神子之化形"), 226: ("Lawcrow", "律法之鴉"),
    232: ("Drowner", "水鬼"), 234: ("Meaningless Opposition", "無謂敵意"), 250: ("Wheelfolk", "輪族"), 283: ("Volare", "飛鯊"),
    315: ("Hearsefly", "冥火蝶"), 326: ("Cuddlemare", "依擁之魘"), 332: ("Constructor", "技工"), 365: ("Sightless Seer", "盲知"),
    380: ("Administrative Sentinel", "行政哨兵構體"), 398: ("The Wild Hunt", "狂獵"), 440: ("The Historian", "歷史學家"),
    456: ("Frost Boar", "霜野豬"), 467: ("Staffer", "職員"), 600: ("Saberzoa", "刺劍水母"), 700: ("Solaris", "索菈里斯"),
    776: ("Junkhunk", "狂野圾車"), 777: ("Necromobile", "死靈狂車"), 900: ("What Hides in Level 9", "九層之靈"),
    987: ("The God on Level 532", "Level 532 之神"), 3: ("Smiler", "笑魘"), 7: ("Jerry", "傑瑞"),
    23: ("Kicking Horse on Broken Hill", "觸不可及之駒"), 25: ("Plague Goblin", "瘟疫地精"), 27: ("Athenian Duck", "鴨典娜"),
    29: ("Blub Cat", "球貓"), 37: ("Curabitur Bird", "受眷鳥"), 40: ("Reverse Defecation Bird", "反向排泄鳥"),
    100: ("She Was a Bulldozer", "她是一臺推土機"), 109: ("Festa!!", "Festa！！"),
}
