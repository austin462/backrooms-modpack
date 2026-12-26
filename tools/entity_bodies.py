#!/usr/bin/env python3
"""每一種實體自己的身體，照 Wiki 的文字和圖片（零件在 entity_kit.py；最常遇到的十種在 entity_models2.py）。
Wiki 沒寫長相的才自己想：18、30、50、62、63、157、186、456。"""
import math

from entity_kit import P, SIDES, Body, arach, art, ball, beast, bird, dots, face, ghost, hair_, hat_, human, px, reg, snake, stains, stripe, tentacles

S4 = ("front", "back", "east", "west")
S6 = S4 + ("top", "bottom")


def many(b, name, xs, cube, anim="sway", parent=None, rots=None):
    for i, (x, y, z) in enumerate(xs):
        b.a(f"{name}{i}", (x, y, z), cube, anim, (rots or [(0, 0, 0)] * len(xs))[i], parent, i=i, ph=i % 2)
    return b


# ================= 物件型 =================
b = Body().a("glass", (0, 24, 0), [(-9, -26, 0, 18, 24, 1, 0x7E9AB0, "smooth")])                      # 2 窗戶：外面站著一個人影
b.a("frame", (0, 24, 0), [(-10, -28, -1, 20, 2, 3, 0xD8D2C4, "wood"), (-11, -2, -2, 22, 2, 5, 0xD8D2C4, "wood"), (-10, -26, -1, 2, 24, 3, 0xD8D2C4, "wood"), (8, -26, -1, 2, 24, 3, 0xD8D2C4, "wood"),
                          (-0.5, -26, -0.6, 1, 24, 1, 0xC8C2B4, "wood"), (-8, -15, -0.6, 16, 1, 1, 0xC8C2B4, "wood")])


def window(P_):
    for y in range(24):
        for x in range(18):
            c = 0x9FC4DC if y < 9 else 0xB86A30 if (x * 7 + y * 3) % 5 < 2 and y < 15 else 0x5A6A38
            m = math.hypot(x - 12.5, (y - 9) * 0.85) < 2.5 or (abs(x - 12.5) < 1.6 and y > 10) or (abs(x - 12.5) < 4.6 - (y == 13) - (y == 12) * 2 and y > 11)
            P_.px("glass", 0, "front", x, y, 0x0A0A10 if m else c)
            P_.px("glass", 0, "back", 17 - x, y, 0x0A0A10 if m else c)


reg(2, b.paint(window), static=True)

b = Body().a("body", (0, 24, 0), [(-8, -31, -6, 16, 31, 12, 0xA81E1E, "metal"), (-7, -29, -6.6, 10, 19, 1, 0x101418, "smooth"), (4, -26, -6.6, 3, 8, 1, 0x2A2A2E, "metal"), (-6, -8, -6.6, 8, 4, 1, 0x0A0A0C, "smooth")])   # 36 人制品售貨機
b.paint(lambda P_: [P_.rect("body", 1, "front", 1 + 3 * c, 1 + 4 * r, 2, 3, (0xD8B8A0, 0x8A2020, 0xE8E0C8, 0x6A3028, 0xC89080)[(r * 3 + c) % 5], True) for r in range(4) for c in range(3)] + [P_.px("body", 1, "front", x, 17, 0xF0E8C8, True) for x in range(1, 9)]
        + [P_.px("body", 2, "front", 1, y, 0x60FF80, True) for y in (1, 3)] + [P_.px("body", 3, "front", x, 3, 0x8A1010) for x in (2, 3, 6)])
b.paint(art("body", 0, "front", ["." * 16] + ["..D.D..DD.D..DD."] * 1, {"D": 0xF0F0E8}, "D"))
reg(36, b, static=True)

b = Body().a("body", (0, 24, 0), [(-10, -34, -2, 20, 34, 4, 0x8E9096, "metal"), (-8, -30, -2.4, 8, 30, 1, 0xB4B8BE, "metal"), (0, -30, -2.4, 8, 30, 1, 0xB4B8BE, "metal"), (8.4, -18, -2.7, 1, 6, 1, 0x303236, "smooth"), (-4, -33.6, -2.6, 8, 3, 1, 0x101014, "smooth")])   # 81 電梯
b.paint(px("body", 4, "front", [(3, 0), (2, 1), (3, 1), (4, 1)], 0xFF5030, True)).paint(px("body", 3, "front", [(0, 1), (0, 3)], 0xFFE080, True))
reg(81, b, static=True)

b = Body().a("lamp", (0, 20, 0), [(-3, -20, -3, 6, 22, 6, 0xC83028, "glow"), (-4, 2, -4, 8, 2, 8, 0x2A1A14, "wood"), (-4, -22, -4, 8, 2, 8, 0x2A1A14, "wood"), (-1, -24, -1, 2, 2, 2, 0x2A1A14, "wood")], "float", amp=0.6)   # 44 八卦標燈：方柱紙燈
b.paint(dots("lamp", 0, S4, 0xFFE8B0, 4, True)).paint(face("lamp", 0, "slit", 0x180404, "open", y=6))
reg(44, b)

b = Body().a("cube", (0, 14, 0), [(-6, -6, -6, 12, 12, 12, 0xF01828, "glow")], "spin").a("halo", (0, 14, 0), [(-7.5, -7.5, -7.5, 15, 1, 1, 0xFF6070, "glow"), (-7.5, 6.5, 6.5, 15, 1, 1, 0xFF6070, "glow"), (6.5, -7.5, -7.5, 1, 15, 1, 0xFF6070, "glow"), (-7.5, -7.5, 6.5, 1, 15, 1, 0xFF6070, "glow")], "spin")
reg(141, b, fly=True, hover=8)                                                                         # 141 特使：一塊紅光

b = Body().a("noise", (0, 24, 0), [(-6, -14, -5, 12, 14, 10, 0x3A0808, "leaf"), (-4, -19, -4, 9, 5, 8, 0x5A0C0C, "leaf")])   # 104 Photoshop：亂碼似的一塊，浮著剪下來的眼睛和嘴
b.a("cut0", (-1, 3, -6), [(-4, -3, 0, 8, 5, 0, 0xE0B898, "smooth")], "float", amp=0.7).a("cut1", (4, -4, -5), [(-4, -3, 0, 8, 5, 0, 0xE0B898, "smooth")], "float", (0, 0, 0.25), amp=1.1).a("cut2", (0, 9, -7), [(-5, -3, 0, 10, 6, 0, 0xC89880, "smooth")], "float", (0, 0, -0.1), amp=0.9)
for q in ("cut0", "cut1"):
    b.paint(lambda P_, q=q: (P_.rect(q, 0, "front", 1, 1, 6, 3, 0xF4F0EC), P_.rect(q, 0, "front", 3, 1, 2, 3, 0x305070), P_.px(q, 0, "front", 3, 2, 0x050505), [P_.px(q, 0, "front", x, 0, 0x301810) for x in range(8)]))
b.paint(lambda P_: (P_.rect("cut2", 0, "front", 1, 1, 8, 4, 0x1A0406), [P_.px("cut2", 0, "front", x, 1 + 3 * (x % 2), 0xF0ECE0) for x in range(1, 9)]))
reg(104, b, static=True)

b = Body().a("gun", (0, 21, 0), [(-1, -3, -9, 2, 3, 13, 0x26282C, "metal"), (-1, 0, 0.5, 2, 5, 3, 0x1E2024, "metal"), (-0.5, 0, -3, 1, 2, 1, 0x1A1A1C, "smooth"), (-0.5, -4, -8, 1, 1, 1, 0x3A3C40, "smooth")], rot=(0.15, 0, 0.35))   # 39 生物槍：握把長根
for i, (x, z, r) in enumerate(((-1, 2, 0.9), (1, 2, -0.8), (0, 3, 0.3), (0, 1, -0.3))):
    b.a(f"root{i}", (x, 22, z), [(-0.5, 0, -0.5, 1, 6, 1, 0x7A5A36, "wood"), (0, 1, -1.5, 0, 6, 3, 0x6A8A3A, "strands")], "sway", (0.9 - i * 0.5, 0, r))
reg(39, b, static=True)

b = Body().a("body", (0, 24, 0), [(-8, -22, 0, 16, 22, 0, 0xF4F4F0, "none")], "sway")                   # 54 畫仔：粉筆火柴人
b.paint(art("body", 0, "front", ["      WWWW      ", "     W    W     ", "    W W  W W    ", "    W      W    ", "    W W  W W    ", "     W WW W     ", "      WWWW      ", "  W    WW    W  ", "   W   WW   W   ", "    WW WW WW    ", "      WWWW      ", "       WW       ",
                                 "       WW       ", "       WW       ", "       WW       ", "      W  W      ", "     W    W     ", "     W    W     ", "    W      W    ", "   W        W   ", "   W        W   ", " WWW        WWW "], {"W": 0xF8F8F4}, "W"))
reg(54, b, w=0.6)

b = Body().a("rock", (0, 24, 0), ball(0, -5, 0, 6, 0xB8A88C, "stone") + [(2, -8, -1, 6, 8, 7, 0x8E8C88, "stone")])   # 113 沉思寵物石：米色和灰色兩顆
b.paint(face("rock", 2, "human", 0x1A1A1A, "smile", y=3)).paint(face("rock", 3, "closed", 0x2A2A2A, "line", 0x3A3A3A, y=2))
reg(113, b, s=0.6, static=True)

b = Body().a("body", (0, 17, 0), [(-7, -6, -14, 14, 7, 26, 0xE0A818, "metal"), (-5, -13, -13, 10, 7, 9, 0x2A2A2C, "metal"), (-6, -20, -2, 12, 14, 9, 0xE0A818, "metal"), (-5, -19, -2.4, 10, 7, 1, 0x7AA0B8, "smooth"), (4, -20, -9, 2, 8, 2, 0x3A3A3C, "metal")])   # 100 她是一臺推土機
b.a("blade", (0, 18, -18), [(-13, -7, -1, 26, 12, 2, 0xC89010, "metal"), (-13, 4, -2, 26, 2, 2, 0x8A8A8C, "metal"), (-9, -1, 1, 2, 2, 14, 0x5A5A5C, "metal"), (7, -1, 1, 2, 2, 14, 0x5A5A5C, "metal")])
for s, q in SIDES:
    b.a(f"track_{q}", (s * 9.5, 19, 0), [(-2.5, -5, -13, 5, 9, 26, 0x2C2A28, "metal"), (-2.7, -3, -14.5, 5, 5, 29, 0x222020, "metal")]).paint(stripe(f"track_{q}", 0, ("top", "east", "west"), 0x14100E, 3))
b.paint(stripe("body", 0, ("back",), 0x181818, 4)).paint(stains(["body", "blade"], 0x7A4A20, 12, 3))
reg(100, b, s=1.5, static=True)

b = Body().a("clay", (0, 24, 0), ball(0, -5, 0, 5, 0xD8782C, "smooth"))                                  # 152 易形複製者的真身：橙色硬殼的小東西
b.paint(face("clay", 2, "dot", 0x101010, "teeth", y=2))
for i in range(6):
    s = -1 if i % 2 else 1
    b.a(f"sleg{i}", (s * 3.5, 20, (i // 2 - 1) * 3), [(0 if s > 0 else -5, -0.5, -0.5, 5, 1, 1, 0xB05818, "smooth"), (4 if s > 0 else -5, 0, -0.5, 1, 4, 1, 0xB05818, "smooth")], "sleg", ph=i % 2, i=i // 2)
reg(152, b)

b = Body().a("box", (0, 24, 0), [(-5, -7, -4, 10, 7, 8, 0x8A5A34, "wood"), (-5.5, -8, -4.5, 11, 2, 9, 0x7A4A28, "wood"), (-1, -5, -4.5, 2, 2, 1, 0xD8B040, "metal"), (-1.5, -13, -1, 3, 5, 2, 0xE8C8C8, "cloth"), (-1, -16, -1, 2, 3, 2, 0xE8C0A8, "smooth")], "sway")   # 173 呼喚：舊音樂盒
reg(173, b)

b = Body()                                                                                              # 143 掠奪者雜草：一叢深紅的長葉
for i in range(9):
    a = i * 2.4
    r = 1.2 + (i % 3) * 1.5
    b.a(f"leaf{i}", (math.cos(a) * r, 24, math.sin(a) * r), [(-1.5, -9 - i % 4 * 2, 0, 3, 9 + i % 4 * 2, 1, (0x8A1018, 0x6A0C12, 0xA81820)[i % 3], "leaf"), (-0.5, -13 - i % 4 * 2, 0, 1, 5, 1, 0xC02830, "smooth")], "sway", (math.sin(a) * 0.35, a, math.cos(a) * 0.3), i=i)
reg(143, b, w=0.7, static=True)

b = Body().a("puff", (0, 18, 0), ball(0, 0, 0, 6, 0xF2EEE2, "smooth") + [(-2, 5, -2, 4, 2, 4, 0xD8D0BC, "strands")], "float", amp=2.5)   # 169 BOING!：會彈的白色真菌球
b.paint(dots("puff", 1, S6, 0xD8CDB8, 4)).paint(dots("puff", 0, ("east", "west"), 0xD8CDB8, 4)).paint(face("puff", 2, "dot", 0x3A3028, "smile", 0x3A3028, y=3))
reg(169, b)

b = Body().a("wheel_r", (-6, 17, 2), [(-1, -7, -3, 1, 14, 6, 0x1C1C1E, "smooth"), (-1, -5, -5, 1, 10, 10, 0x1C1C1E, "smooth"), (-1, -3, -7, 1, 6, 14, 0x1C1C1E, "smooth"), (-1.3, -4, -4, 1, 8, 8, 0xA8ACB2, "metal")], "wheel")   # 250 輪族：輪椅
b.a("wheel_l", (6, 17, 2), [(0, -7, -3, 1, 14, 6, 0x1C1C1E, "smooth"), (0, -5, -5, 1, 10, 10, 0x1C1C1E, "smooth"), (0, -3, -7, 1, 6, 14, 0x1C1C1E, "smooth"), (0.3, -4, -4, 1, 8, 8, 0xA8ACB2, "metal")], "wheel")
b.a("seat", (0, 14, 0), [(-5, 0, -6, 10, 2, 10, 0x2A3C5A, "cloth"), (-5, -13, 3, 10, 13, 2, 0x2A3C5A, "cloth"), (-6, -5, -5, 1, 1, 9, 0x8A8E94, "metal"), (5, -5, -5, 1, 1, 9, 0x8A8E94, "metal"), (-6, -14, 4, 1, 1, 4, 0x1A1A1A, "smooth"), (5, -14, 4, 1, 1, 4, 0x1A1A1A, "smooth"),
                          (-5, 2, -7, 1, 6, 1, 0x8A8E94, "metal"), (4, 2, -7, 1, 6, 1, 0x8A8E94, "metal"), (-5, 8, -10, 4, 1, 4, 0x3A3C40, "metal"), (1, 8, -10, 4, 1, 4, 0x3A3C40, "metal")])
b.a("caster_r", (-4, 22, -6), [(-0.5, -2, -2, 1, 4, 4, 0x1C1C1E, "smooth")], "wheel").a("caster_l", (4, 22, -6), [(-0.5, -2, -2, 1, 4, 4, 0x1C1C1E, "smooth")], "wheel")
reg(250, b)


def car(body, roof, glass, trim, low=False, wheel=0x1A1A1C, m="metal"):
    b = Body().a("body", (0, 19, 0), [(-9, -6, -19, 18, 6, 38, body, m), (-8, -8, -18, 16, 2, 13, body, m), (-8, -8, 9, 16, 2, 9, body, m), (-7, -13, -5, 14, 6, 14, roof, m), (-7.3, -12, -3, 15, 4, 10, glass, "smooth"), (-6.5, -12, -5.4, 13, 4, 1, glass, "smooth"),
                                       (-9.3, -3, -20, 19, 3, 2, trim, "metal"), (-9.3, -3, 18, 19, 3, 2, trim, "metal"), (-6, -5.5, -19.5, 12, 3, 1, 0x141416, "metal")])
    for i in range(4):
        s = -1 if i % 2 == 0 else 1
        b.a(f"wheel{i}", (s * 8.5, 20, -12 if i < 2 else 12), [(-1.5, -4, -2.5, 3, 8, 5, wheel, "smooth"), (-1.5, -2.5, -4, 3, 5, 8, wheel, "smooth"), (-1.7 if s < 0 else 0.7, -2, -2, 1, 4, 4, 0xA0A4A8, "metal")], "wheel")
    return b


b = car(0x7A5A3C, 0x6A4A34, 0x2A2C2A, 0x5A5650)                                                         # 776 狂野圾車：報廢車裝上鋸子
b.a("saw_r", (-11, 14, -18), [(-0.5, -5, -3, 1, 10, 6, 0xB0B0AC, "metal"), (-0.5, -3, -5, 1, 6, 10, 0xB0B0AC, "metal")], "spin").a("saw_l", (11, 12, -16), [(-0.5, -4, -2, 1, 8, 4, 0xB0B0AC, "metal"), (-0.5, -2, -4, 1, 4, 8, 0xB0B0AC, "metal")], "wheel")
b.a("claw", (0, 11, -18), [(-1, -2, -8, 2, 2, 8, 0x4A4642, "metal"), (-4, -2, -11, 2, 2, 5, 0x8A8680, "metal"), (2, -2, -11, 2, 2, 5, 0x8A8680, "metal")], "jaw", amp=0.5)
b.add("body", (4, -16, 2, 3, 3, 8, 0x3A3632, "metal"), (4.5, -15.5, -8, 2, 2, 11, 0x2A2826, "metal"))
b.paint(stains(["body", "body"], 0x9A4A1C, 26, 4, S6)).paint(px("body", 6, "front", [(1, 0), (2, 0), (2, 1), (16, 0), (17, 0)], 0xFFD060, True)).paint(lambda P_: [P_.px("body", 8, "front", x, y, 0xD0CCC0) for x in range(12) for y in range(3) if (x + y) % 2])
reg(776, b, w=1.6)
b = car(0x16161A, 0x101014, 0x3A0808, 0xB8BCC2)                                                         # 777 死靈狂車：黑色肌肉車
b.paint(px("body", 8, "front", [(0, 0), (1, 0), (0, 1), (1, 1), (10, 0), (11, 0), (10, 1), (11, 1)], 0xFFF4D0, True)).paint(px("body", 7, "back", [(x, 1) for x in (1, 2, 3, 15, 16, 17)], 0xFF2010, True)).paint(px("body", 5, "front", [(3, 2), (4, 2), (8, 2), (9, 2)], 0xFF3018, True))
b.add("body", (-3, -10, -14, 6, 2, 5, 0x8A8E94, "metal"))
reg(777, b, w=1.6)

# ================= 飄的 =================
b = Body().a("orb", (0, 14, 0), ball(0, 0, 0, 2, 0xFFFBE8, "glow"), "float", amp=1.5).a("halo", (0, 14, 0), [(-5, -5, 0, 10, 10, 0, 0xD8E4FF, "none"), (0, -5, -5, 0, 10, 10, 0xD8E4FF, "none")], "spin")   # 35 微光嚮導
STAR = ["    W     ", "    W     ", "  . W  .  ", "    WW    ", "WWWWWWWWW ", "   WWW    ", "  . W  .  ", "    W     ", "    W     ", "          "]
b.paint(art("halo", 0, "front", STAR, {"W": 0xF0F4FF, ".": 0}, "W")).paint(art("halo", 1, "east", STAR, {"W": 0xF0F4FF}, "W"))
reg(35, b, s=0.8, fly=True, hover=12)

b = ghost(0xE85A10, 0xFFB030, "pit", 0xFFF0A0, "open", skin=0xFFD070, hood=False, L=17)                   # 45 汲碌焰靈：火做的、裝成人的樣子
b.a("flame", (0, -7, 0), [(-3.5, -7, 0, 7, 8, 0, 0xFFC040, "strands"), (0, -8, -3.5, 0, 9, 7, 0xFF8020, "strands")], "hair", (P, 0, 0), parent="head")
b.paint(lambda P_: [P_.glow.__setitem__((slice(None), slice(None)), P_.img * 0.85)])
reg(45, b, fly=True, hover=3)

b = ghost(0x3A3048, 0x5C4C70, "pit", 0xFF3040, "open", skin=0x9C90A8, L=20)                              # 112 惡魂
reg(112, b, fly=True, hover=3)

b = ghost(0x0C0C10, 0x16161C, "slit", 0xF0F4FF, "none", skin=0x050507, L=22)                             # 97 尖噬怪：墨色斗篷，四條細觸手
b.drop("arm", "fore")
tentacles(b, 0x0A0A0E, 4, 3, 3, (13, 13), 2, "robe", tip=0x2A2A36, out=1.5)
reg(97, b, fly=True, hover=5)

b = Body()                                                                                              # 78 時之煙縷：淡藍的一縷煙，裡面有轉動的鐘面
for i in range(6):
    b.a(f"w{i}", (math.sin(i * 1.1) * 3, 4 + i * 2.5, math.cos(i * 1.1) * 2), [(-4 + i * 0.4, 0, 0, 8 - i, 9, 0, (0xA0F4FF, 0xD8FCFF)[i % 2], "strands")], "hair", (0, i * 0.9, 0), i=i)
b.a("clock", (0, 6, 0), [(-4, -4, -0.5, 8, 8, 1, 0xE8FAFF, "none")], "float", amp=1)
b.paint(art("clock", 0, "front", ["  CCCC  ", " C.KW.C ", "C..KW..C", "C..KWWWC", "C..KKK.C", "C..WWW.C", " C.WW.C ", "  CCCC  "], {"C": 0x60D8F0, "K": 0x103848, "W": 0xE8FAFF}, "CW")).paint(lambda P_: P_.glow.__setitem__((slice(None), slice(None)), P_.img * 0.7))
reg(78, b, fly=True, hover=6, w=0.5)

b = human(skin=0xF4F0EC, top=0xE83060, bottom=0x3060D8, shoe=0xD02020, hair="spiky", hairc=0x30B848, eyes="dot", eyec=0x101010, mouth="smile", mc=0xE01818, torso=16, width=12, leg=9, arm=15, hw=9, hh=9, hd=8, glove=0xF4F4F0, sm="gel", m="gel", collar=0xF0D030, button=0xF0D030)   # 109 Festa：小丑打扮的長氣球
b.add("head", (-1.5, -4.5, -5.5, 3, 3, 2, 0xE01818, "gel"))
b.paint(stripe("body", 0, S4, 0xF0C830, 4)).paint(px("head", 0, "front", [(1, 5), (7, 5)], 0xF08090))
reg(109, b, s=1.25)

b = Body().a("bal", (0, 2, 0), ball(0, 0, 0, 7, 0xD8181C, "gel") + [(-1, 6.5, -1, 2, 2, 2, 0xA81014, "smooth")], "float", amp=1.4)   # 110 食肉氣球：紅氣球，絲帶有毒
b.a("mouth", (0, 7, 0), [(-2, 0, -2, 4, 2, 4, 0x5A0808, "flesh")], "float", amp=1.4)
for i in range(3):
    b.a(f"rib{i}", (i - 1, 9, 0), [(-0.5, 0, 0, 1, 14, 0, 0xF0D8D8, "none")], "flail", ((i - 1) * 0.2, i * 1.1, (i - 1) * 0.15), i=i)
b.paint(px("mouth", 0, "front", [(0, 0), (2, 0), (1, 1), (3, 1)], 0xF0E8D8)).paint(px("bal", 2, "front", [(1, 2), (1, 3), (2, 1), (2, 2)], 0xFFC8C8))
reg(110, b, fly=True, hover=4)

b = Body().a("core", (0, 10, 0), ball(0, 0, 0, 6, 0x15131C, "smooth"), "float", amp=0.8)                  # 326 依擁之魘：黑霧球，暗紅末梢的觸手
b.a("fog", (0, 10, 0), [(-9, -9, 0, 18, 18, 0, 0x08080C, "mist"), (0, -9, -9, 0, 18, 18, 0x08080C, "mist")], "spin")
b.paint(px("core", 2, "front", [(2, 2), (3, 3), (6, 3), (5, 5), (6, 6)], 0x90C0FF, True)).paint(px("core", 0, "west", [(2, 2), (3, 3), (6, 5)], 0x90C0FF, True))
tentacles(b, 0x241420, 8, 4, 12, (8, 7), 3, tip=0x8A1822, out=0.9)
reg(326, b)

b = Body().a("bell", (0, 6, 0), [(-5, -3, -5, 10, 3, 10, 0x50C8E0, "gel"), (-4, -5, -4, 8, 2, 8, 0x80E8F0, "gel"), (-6, 0, -6, 12, 1, 12, 0x60F0A0, "gel")], "float", amp=1.5)   # 365 盲知：小水母，兩條編成麻花的腕
many(b, "ten", [(-4, 7, -4), (4, 7, -4), (-4, 7, 4), (4, 7, 4), (0, 7, -5), (0, 7, 5)], [(-0.5, 0, 0, 1, 12, 0, 0x90FFD0, "none")], "flail")
b.a("arm0", (-1, 7, 0), [(-1, 0, -1, 2, 14, 2, 0x70D8F0, "gel")], "sway", (0, 0, 0.1)).a("arm1", (1, 7, 0), [(-1, 0, -1, 2, 14, 2, 0x70F0C0, "gel")], "sway", (0, 0, -0.1))
b.paint(lambda P_: P_.glow.__setitem__((slice(None), slice(None)), P_.img * 0.75))
reg(365, b, s=0.55, fly=True, hover=6)
b = Body().a("bell", (0, 0, 0), [(-7, -4, -7, 14, 5, 14, 0x78A8F0, "gel"), (-5, -7, -5, 10, 3, 10, 0xA0C8FF, "gel"), (-8, 1, -8, 16, 1, 16, 0xD0E4FF, "gel")], "float", amp=1.5)   # 600 刺劍水母：觸手像細劍
many(b, "ten", [(-6, 2, -6), (6, 2, -6), (-6, 2, 6), (6, 2, 6), (-6, 2, 0), (6, 2, 0)], [(-0.5, 0, -0.5, 1, 13, 1, 0xB8D8FF, "gel")], "flail")
b.a("sword", (0, 2, -2), [(-1, 0, -0.5, 2, 16, 1, 0xF0F8FF, "metal"), (-0.5, 16, -0.5, 1, 5, 1, 0xFFFFFF, "metal")], "sway")
b.paint(lambda P_: P_.glow.__setitem__((slice(None), slice(None)), P_.img * 0.5))
reg(600, b, fly=True, hover=4)

b = Body().a("star", (0, 12, 0), [(-2, -10, -2, 4, 20, 4, 0xFF40B0, "glow"), (-9, -2, -2, 18, 4, 4, 0xFF40B0, "glow"), (-2, -2, -8, 4, 4, 16, 0xFF60C0, "glow")] + ball(0, 0, 0, 5, 0xFF50C0, "glow"), "spin")   # 124 記憶商人：亮粉色，一圈檸檬綠的光暈
b.a("halo", (0, 12, 0), [(-14, -14, 1, 28, 28, 0, 0xC0FF30, "none")], "float", amp=0)


def lime(P_):
    for y in range(28):
        for x in range(28):
            d = math.hypot(x - 13.5, y - 13.5)
            if abs(d - 12.2) > 1.3 or (d > 12.4 and (x * 5 + y * 3) % 7 == 0):
                P_.clear_px("halo", 0, "front", x, y)
            else:
                P_.px("halo", 0, "front", x, y, 0xC0FF30, True)


reg(124, b.paint(lime), fly=True, hover=3, w=0.9)

b = Body().a("core", (0, 0, 0), ball(0, 0, 0, 5, 0x5A2A80, "smooth") + [(-4, -9, -3, 8, 6, 7, 0x6A3494, "smooth")], "float", amp=0.8)   # 175 織網者：暗紫章魚，掛滿金線
b.paint(face("core", 3, "glow", 0xF0D060, "none", y=3)).paint(dots("core", 0, S4, 0x9A60C8, 3))
tentacles(b, 0x4A2270, 8, 4, 3, (9, 9), 3, "core", tip=0x7A40A8, out=0.7)
b.a("web", (0, 3, 0), [(-10, 0, 0, 20, 13, 0, 0xD8B040, "none"), (0, 0, -10, 0, 13, 20, 0xD8B040, "none")], "sway", parent="core")
b.paint(lambda P_: [P_.clear_px("web", i, s, x, y) for i, s in ((0, "front"), (1, "east")) for y in range(13) for x in range(20) if not ((x - 10) * 2 % (abs(y) + 3) == 0 or y % 5 == 4 and abs(x - 10) < y + 1)])
reg(175, b, fly=True, hover=2)

b = Body().a("core", (0, 8, 0), ball(0, 0, 0, 3, 0x7A5AA0, "gel") + [(-2.5, -9, -2, 5, 8, 4, 0x8C6CB4, "gel"), (-4.5, -7, -0.5, 9, 3, 1, 0xB094D0, "gel")], "float", amp=1.2)   # 9030 記憶潛伏者：小魷魚
b.paint(face("core", 2, "wide", 0x100818, "none", y=2))
tentacles(b, 0x9A7AC0, 8, 1.8, 2, (5, 6), 1, "core", tip=0xD0B8F0, out=0.4)
reg(9030, b, fly=True, hover=4)

b = human(skin=0xFFC890, top=0xB03058, bottom=0x7A2050, shoe=0xD89040, hair="flow", hairc=0xD83A28, eyes="glow", eyec=0xFFF0B0, mouth="smile", mc=0xA02838, coat="dress", coatc=0x9A2A60, thin=True, belt=0xF0C050, glove=0xFFC890)   # 700 索菈里斯：紅巨星，長髮像日珥
b.paint(lambda P_: P_.glow.__setitem__((slice(None), slice(None)), P_.img * 0.55))
reg(700, b, s=1.7, fly=True, hover=4)

b = Body().a("tail", (0, 0, 0), [(-6, 0, -5, 12, 6, 10, 0xD8B870, "straw"), (-4, 6, -3.5, 8, 5, 7, 0xC8A460, "straw"), (-2.5, 11, -2, 5, 6, 4, 0xB89050, "straw")], "spin")   # 9046 沙靈：旋沙和一張臉
b.a("head", (0, 0, 0), [(-4, -8, -4, 8, 8, 8, 0xE0C480, "straw")], "twitch").paint(face("head", 0, "hollow", mouth="open"))
for k, (s, q) in enumerate(SIDES):
    b.a(f"arm_{q}", (s * 7, 2, 0), [(-1.5, -1.5, -1.5, 3, 9, 3, 0xD0AC64, "straw"), (0, 2, -3, 0, 11, 6, 0xE0C480, "strands"), (-2, 7, -2, 4, 3, 4, 0xD8B870, "straw")], "arm", (-0.5, 0, -s * 0.35), ph=k)
b.a("dust", (0, 4, 0), [(-10, -6, 0, 20, 20, 0, 0xD8B870, "mist"), (0, -6, -10, 0, 20, 20, 0xD8B870, "mist")], "spin")
reg(9046, b, s=1.2, fly=True, hover=0, w=0.9)

# ================= 小飛蟲、紙鶴、風箏 =================
def bug(body, wing, tailc=None, glow=False, tw=7, wm="wing", ant=True, r=2):
    b = Body().a("body", (0, 18, 0), [(-r, -r, -3, 2 * r, 2 * r, 5, body, "hair"), (-r * 0.8, -r * 0.8, 2, 2 * r * 0.8, 2 * r * 0.8, 5, body if tailc is None else tailc, "glow" if glow else "hair")])
    b.a("head", (0, 18, -3), [(-1.5, -1.5, -3, 3, 3, 3, body, "hair")], "head").paint(px("head", 0, "front", [(0, 1), (2, 1)], 0x101010))
    if ant:
        b.add("head", (-1.5, -5, -2.5, 1, 4, 0, 0x2A2018, "skin"), (0.5, -5, -2.5, 1, 4, 0, 0x2A2018, "skin"))
    for s, q in SIDES:
        b.a(f"wing_{q}", (s * r, 16.5, -1), [(-tw if s < 0 else 0, 0, -4, tw, 0, 6, wing, wm)], "wing", side=s)
        b.a(f"hind_{q}", (s * r, 16.8, 1), [(-tw * 0.7 if s < 0 else 0, 0, 0, tw * 0.7, 0, 5, wing, wm)], "wing", side=s)
    return b


reg(70, bug(0x3A3226, 0xD8E8F0, 0xF4FF90, True, 7).a("bulb", (0, 18, 6), ball(0, 0, 0, 3, 0xF8FFB0, "glow") + [(-1, -1, -3.5, 2, 2, 1, 0x9A9CA0, "metal")]), s=0.45, fly=True, hover=8)   # 70 燈泡蟲
b = bug(0x5A1E08, 0xFF9A28, 0xFFD070, True, 10, r=1)                                                     # 315 冥火蝶
b.paint(lambda P_: P_.glow.__setitem__((slice(None), slice(None)), P_.img * 0.95))
reg(315, b, s=0.45, fly=True, hover=8)
b = bug(0x10F060, 0xFF30E0, 0x20E0FF, True, 9, "peel", r=2).a("err0", (3, 14, -2), [(0, 0, 0, 3, 3, 3, 0xFF20D0, "glow")], "spin").a("err1", (-6, 19, 2), [(0, 0, 0, 4, 2, 2, 0x20FFF0, "glow")], "spin")   # 95 現實之蟲：破圖
reg(95, b, s=0.55, fly=True, hover=8)

b = Body().a("body", (0, 16, 0), [(-1, -2, -4, 2, 4, 8, 0xF4F0EA, "smooth"), (-2, 1, -3, 4, 1, 6, 0xE8E2DA, "smooth")])   # 46 幸運紙鶴
b.a("neck", (0, 15, -4), [(-0.5, -7, -1, 1, 8, 2, 0xF4F0EA, "smooth"), (-0.5, -7, -4, 1, 1, 3, 0xD02030, "smooth")], rot=(0.35, 0, 0)).a("tail", (0, 15, 4), [(-0.5, -7, -1, 1, 8, 2, 0xF4F0EA, "smooth")], rot=(-0.7, 0, 0))
for s, q in SIDES:
    b.a(f"wing_{q}", (s, 14.5, 0), [(-9 if s < 0 else 0, 0, -3, 9, 0, 6, 0xF8F4F0, "smooth")], "wing", (0, 0, s * -0.5), side=s)
    b.paint(lambda P_, q=q: [P_.px(f"wing_{q}", 0, "top", x, y, 0xD02838) for x in range(9) for y in range(6) if (x + y) % 4 == 0 or y in (0, 5)])
reg(46, b, s=0.45, fly=True, hover=8)

b = Body().a("kite", (0, 6, 0), [(-7, -7, -0.5, 14, 14, 1, 0xE83828, "cloth")], "float", (0, 0, P / 4), amp=2)   # 22 警告風箏
b.paint(lambda P_: [P_.px("kite", 0, s, x, y, (0xF8C828, 0xE83828, 0x2880E0, 0xF8C828)[(x + y) // 7 % 4]) for s in ("front", "back") for x in range(14) for y in range(14)]).paint(lambda P_: [P_.rect("kite", 0, "front", x, y, 2, 2, 0x101010) for x, y in ((3, 6), (6, 3))])
b.a("t0", (0, 15, 0), [(-0.5, 0, -0.5, 1, 6, 1, 0xF0F0F0, "smooth"), (-2, 2, 0, 4, 2, 0, 0x2880E0, "cloth")], "sway").a("t1", (0, 6, 0), [(-0.5, 0, -0.5, 1, 6, 1, 0xF0F0F0, "smooth"), (-2, 2, 0, 4, 2, 0, 0xF8C828, "cloth"), (-2, 5, 0, 4, 2, 0, 0xE83828, "cloth")], "sway", parent="t0")
reg(22, b, fly=True, hover=8, w=0.7)

b = Body().a("body", (0, 17, 0), [(-1.5, -2, -8, 3, 4, 14, 0x9AA4A0, "metal"), (-1, -3.5, -2, 2, 2, 4, 0x6A90A8, "smooth"), (-1, -1.5, 6, 2, 2, 5, 0x9AA4A0, "metal"), (-0.5, -5, 9, 1, 4, 2, 0xC03028, "metal"), (-4, -1, 9, 8, 1, 2, 0x8A948E, "metal"),
                                   (-12, 0, -4, 24, 1, 4, 0x8A948E, "metal"), (-1, -1, -9, 2, 2, 1, 0xC03028, "metal")])   # 227 模型戰鬥機
b.a("prop", (0, 17, -9.5), [(-0.5, -4, 0, 1, 8, 0, 0x2A2A2A, "smooth"), (-4, -0.5, 0, 8, 1, 0, 0x2A2A2A, "smooth")], "spin").paint(px("body", 5, "top", [(3, 1), (4, 1), (3, 2), (4, 2), (19, 1), (20, 1), (19, 2), (20, 2)], 0xF0F0F0)).paint(stains(["body"], 0x2A2622, 4, 2, S4))
reg(227, b, s=0.55, fly=True, hover=8, w=0.8)

# ================= 鳥 =================
b = bird(0x2350C4, 0x1A3EA8, 0xF0B828, (2, 2, 2), 0x18181A, 0x3A3A3C, tail=(3, 13), tailc=0x2C60D8, eyes="human")   # 7 傑瑞：藍色金剛鸚鵡
reg(7, b.paint(lambda P_: [P_.px("head", 0, s, x, 2, 0xF0D040) for s in ("east", "west") for x in (0, 1, 2)]), fly=True)
reg(27, bird(0xF6F4EC, 0xECE8DC, None, (2, 1, 3), 0xF0A820, 0xF08A20, None, (4, 3), None, 5, legh=2), s=1.0)   # 27 鴨典娜：北京鴨
b = bird(0x2C4468, 0x1E3050, 0x9AB4D0, (1, 1, 3), 0x2A2A2E, 0x3A3A40, tail=(3, 8))                        # 37 受眷鳥：背上半透明的隆起
b.a("hump", (0, 16, 1), ball(0, -3, 0, 3, 0xB8E8FF, "sac"), "breathe", amp=3)
reg(37, b, fly=True)
b = bird(0x8E929C, 0x7A7E8A, None, (1, 1, 2), 0x3A3A3E, 0xD86858, tail=(4, 5), tailc=0x5A5E6A, eyec=0xF07020)   # 40 鴿子
reg(40, b.paint(lambda P_: [P_.px("neck", 0, s, x, y, 0x4A8A68 if (x + y) % 2 else 0x7A5A8A) for s in S4 for x in range(3) for y in range(3)]).paint(stripe("wing_r", 0, ("west",), 0x3A3C44, 5)).paint(stripe("wing_l", 0, ("east",), 0x3A3C44, 5)), s=0.8, fly=True)
b = bird(0xF4CC20, 0xE8BC18, 0x141418, (3, 1, 3), 0xF07818, 0xF07818, tail=(3, 2), legh=1)                 # 76 穿燕尾服、戴高禮帽的橡皮鴨
b.add("body", (-1, -2, -5, 2, 2, 1, 0xF4F4F4, "cloth"), (-3.3, 0, -3, 7, 3, 8, 0x141418, "cloth"))
hat_(b, "top", 0x101014, 4, 4, 4)
reg(76, b, s=0.5)
b = bird(0x7A2A24, 0x5A1E1A, 0x8A3A2C, (1, 1, 2), 0x2A2A2A, 0xD03028, 0x3A1414, (2, 14), 0x4A3A30)          # 192 欺詐鳥：紅色，一根很長的羽毛
reg(192, b.paint(stripe("tail", 0, ("top",), 0xA89878, 3, False)), s=0.8, fly=True)
b = bird(0x16161A, 0x0E0E12, None, (1, 2, 3), 0x5A5A62, 0x3A3A40, tail=(4, 7), eyes="glow", eyec=0xE8E8F0)   # 226 律法之鴉
reg(226, b, fly=True)
b = bird(0x9A8A70, 0x7A6A54, 0xD8CCB4, (2, 1, 3), 0x141414, 0x1C1C1C, None, (4, 4), 0x141414, 8, legh=6, R=4)   # 9122 躍鵝：黑脖子、白臉頰，長腿
for q in ("neck",):
    b.paint(lambda P_: [P_.px("neck", 0, s, x, y, 0x141416) for s in S4 for x in range(3) for y in range(9)]).paint(lambda P_: [P_.px("head", 0, s, x, y, 0xF0F0EC if y > 1 and s in ("east", "west") and x in (1, 2) else 0x141416) for s in S6 for x in range(4) for y in range(4)])
reg(9122, b)
b = bird(0x1E5A9A, 0x2A7A6A, 0x184878, (1, 1, 2), 0xD8B048, 0x6A6A6A, 0x3AA0A0, (6, 3), None, 5, R=4, legh=6)   # 182 蒙面信使：戴面具的孔雀，尾羽有一根是羽毛筆
b.add("head", (-2.2, -4.2, -3, 4.4, 3, 1, 0xE0B848, "metal"))
b.paint(px("head", 2, "front", [(0, 1), (3, 1)], 0x100818))
for i in range(5):
    b.a(f"fan{i}", (0, 12, 5), [(-1.5, 0, 0, 3, 18, 0, 0x7A2A98 if i % 2 else 0x9A3AB0, "cloth")], "hair", (1.2, 0, (i - 2) * 0.22), i=i)
    b.paint(lambda P_, i=i: [P_.px(f"fan{i}", 0, "front", x, y, c) for y in (11, 16) for x, c in ((0, 0xE8A0F0), (1, 0x201048), (2, 0xE8A0F0))])
b.a("quill", (0, 12, 5), [(-0.5, 0, 0.2, 1, 22, 0, 0xF8F4E8, "smooth")], "hair", (1.25, 0, 0), i=2)
reg(182, b)

# ================= 四足 =================
b = beast(0x8E8A98, 0x7C7888, L=14, W=10, H=9, leg=6, lw=3, head=(7, 7, 6), snout=None, neck=0, nrot=0.1, ears="big", tail=("thin", 5), m="skin", eyes="human", eyec=0x101010, horn="two")   # 12 灌籃崽：矮胖小象，頭上兩隻尖角
b.a("trunk", (0, 2, -6), [(-1.5, -1.5, -2, 3, 4, 3, 0x8E8A98, "skin")], "sway", (-0.3, 0, 0), parent="head").a("trunk2", (0, 2, -0.5), [(-1, 0, -1, 2, 6, 2, 0x7C7888, "skin")], "sway", (-0.35, 0, 0), parent="trunk")
reg(12, b, s=0.85)

b = beast(0x4A2E1C, 0x3A2416, L=17, W=7, H=8, leg=13, lw=2, head=(4, 5, 5), snout=(3, 4, 4), snc=0x3A2416, neck=7, nrot=0.65, ears="horse", tail=("horse", 9), mane=0x120C0A, eyes="dot", eyec=0x0A0808, foot=0x14100E)   # 23 觸不可及之駒
reg(23, b)
def cat(c, c2, eye, chest=None, fluffy=False, L=11):
    b = beast(c, c2, L=L, W=5, H=5, leg=6, lw=2, head=(5, 5, 4), snout=(3, 2, 1), neck=1, nrot=0.5, ears="cat", tail=("bushy", 9) if fluffy else ("thin", 11), eyec=eye, slim=0)
    if chest is not None:
        b.add("chest", (-2, -1, -L * 0.25 - 0.6, 4, 4, 1, chest, "hair"))
    if fluffy:
        b.add("chest", (-3.5, -2, -L * 0.25 - 1, 7, 6, 4, c, "hair"), (0, 3, -2, 0, 4, 6, c, "strands"))
    return b


b = cat(0x141416, 0xF0EEE8, 0x70D870, 0xF0EEE8)                                                          # 26 薩曼莎：黑白貓、綠眼
b.paint(px("head", 1, "front", [(0, 0), (0, 1), (2, 0), (2, 1), (1, 1)], 0xF0EEE8)).paint(px("head", 0, "front", [(2, 3), (2, 4), (1, 4), (3, 4)], 0xF0EEE8))
reg(26, b, s=0.75)
b = cat(0x1A191C, 0x141316, 0xE8C840, None, True)                                                        # 180 Berry：長毛黑貓，左臉兩根白鬍鬚
b.add("head", (2.5, 0, -4.5, 2, 0, 1, 0xF8F8F8, "smooth"), (2.5, 1.2, -4.5, 2, 0, 1, 0xF8F8F8, "smooth"))
reg(180, b, s=0.8)
b = cat(0x0E0E10, 0x0A0A0C, 0x60FF70)                                                                    # 220 喵師：黑貓，脖子掛一把鑰匙
b.add("neck", (-2.5, 0, -2.5, 5, 1, 5, 0xB02828, "cloth"), (-0.5, 1, -3, 1, 3, 1, 0xE0B848, "metal"))
reg(220, b, s=0.75)

b = Body().a("ball", (0, 16, 0), ball(0, 0, 0, 7, 0x2C2A2E, "hair"), "breathe", amp=2)                    # 29 球貓：圓的
b.add("ball", (-5, -9, -3, 3, 3, 2, 0x2C2A2E, "hair"), (2, -9, -3, 3, 3, 2, 0x2C2A2E, "hair"), *[(x, 6, z, 2, 1, 2, 0xE8A8A0, "smooth") for x in (-4, 2) for z in (-3, 2)])
b.paint(face("ball", 2, "closed", 0xF0E0A0, "smile", 0xF0D0D0, y=3)).a("tail", (0, 15, 6), [(-1, -1, 0, 2, 2, 6, 0x2C2A2E, "hair")], "tail", (0.5, 0, 0))
reg(29, b, s=0.6)

b = beast(0xE8DCC4, 0xD8C8A8, L=17, W=9, H=9, leg=9, lw=3, head=(7, 7, 6), snout=(4, 3, 4), neck=2, nrot=0.6, ears="dog", tail=("bushy", 11), eyes="none")   # 84 毛茸茸的大狗，毛深不見底
for i, z in enumerate((-6, -2, 2, 6)):
    b.a(f"fur{i}", (0, 7.5, z), [(-6, 0, 0, 12, 13, 0, 0xE8DCC4, "strands")], "hair", (0.1, 0.1 * (-1) ** i, 0), i=i)
for s, q in SIDES:
    b.a(f"side_{q}", (s * 5, 7, 0), [(0, 0, -8, 0, 13, 17, 0xE0D0B4, "strands")], "hair", (0, 0, -s * 0.15), i=2)
b.a("bangs", (0, -4.5, -6.5), [(-4, 0, 0, 8, 6, 0, 0xF0E6D0, "strands")], "hair", (-0.1, 0, 0), parent="head")
hat_(b, "crown", 0xE0B030, 4, 4.5, 4)
reg(84, b, s=1.0)

b = beast(0xE8D8B8, 0x4A3424, L=16, W=4, H=4, leg=4, lw=1, head=(4, 4, 4), snout=(2, 2, 2), neck=2, nrot=0.7, ears="cat", tail=("bushy", 9), eyec=0x101010, eyes="dot", foot=0x3A2818)   # 92 Ferren：像雪貂
reg(92, b.paint(lambda P_: [P_.px("head", 0, "front", x, y, 0x4A3424) for x in range(4) for y in (1,)]).paint(px("head", 0, "front", [(0, 1), (3, 1)], 0x080808)), s=0.8)

b = beast(0x5C5A54, 0x46443F, L=17, W=7, H=8, leg=11, lw=2, head=(6, 5, 5), snout=(3, 3, 4), neck=3, nrot=0.9, ears="cat", tail=("bushy", 11), eyec=0xE8C840, mane=0x3A3834, mouth="teeth", claws=True)   # 9047 偵察狼
reg(9047, b)

b = Body()                                                                                              # 25 瘟疫地精：狐狸身、瘟疫醫生的鳥嘴面罩
b = beast(0x4A4038, 0x3A322C, L=9, W=5, H=5, leg=6, lw=2, head=(5, 5, 4), snout=(2, 2, 6), snc=0x181614, neck=2, nrot=0.3, ears="long", tail=("bushy", 10), eyes="none", claws=True)
b.add("head", (-2.7, -3.6, -4.4, 5.4, 5, 3, 0x1E1C1A, "smooth"), (-2.5, -2.7, -4.9, 2, 2, 1, 0x8A8478, "metal"), (0.5, -2.7, -4.9, 2, 2, 1, 0x8A8478, "metal"))
b.paint(px("head", 3, "front", [(0, 0), (1, 1)], 0xE8D070, True)).paint(px("head", 4, "front", [(0, 0), (1, 1)], 0xE8D070, True))
b.a("pack", (0, -2.5, 2), [(-3.5, -5, -2, 7, 6, 5, 0x6A5030, "cloth"), (-2, -7, -1, 1, 4, 1, 0x8A8A8A, "metal"), (1, -6, 0, 2, 3, 2, 0xD8D0B8, "smooth")], parent="rump")
reg(25, b, s=0.95)

b = Body().a("nut", (0, 24, 0), ball(0, -6, 0, 6, 0x6A4A2C, "straw"))                                     # 61 椰餌：住在椰子殼裡的無毛齧齒動物
b.paint(lambda P_: [P_.px("nut", 2, "front", x, y, 0x0C0806) for x in range(1, 8) for y in range(1, 8)])
b.a("head", (0, 18.5, -4.5), [(-2.5, -2.5, -4, 5, 5, 5, 0xD8A898, "skin"), (-1.5, 0, -6, 3, 2, 2, 0xC89080, "skin"), (-1, 2, -6, 2, 2, 0, 0xF0E8C8, "none"), (-3, -4, -1, 2, 2, 1, 0xC89080, "skin"), (1, -4, -1, 2, 2, 1, 0xC89080, "skin")], "head").paint(face("head", 0, "dot", 0x100808, "none", y=1))
for i, (x, z) in enumerate(((-3, -4), (3, -4), (-3, 4), (3, 4))):
    b.a(f"leg{i}", (x, 21, z), [(-0.5, 0, -1.5, 1, 3, 2, 0xD8A898, "skin")], "leg", ph=i % 2)
reg(61, b, s=0.7)

b = beast(0xE8EEF4, 0xD8E4F0, L=16, W=6, H=7, leg=13, lw=2, head=(4, 5, 4), snout=(3, 3, 4), neck=7, nrot=0.6, ears="long", tail=("stub", 3), eyes="glow", eyec=0x60C8FF, claws=True)   # 201 藍環鹿：藍圈、兔耳、有爪


def rings(P_):
    for n in ("chest", "rump", "neck", "head"):
        for s in ("east", "west", "top", "front", "back"):
            x0, y0, w, h = P_.at(n, 0, s)
            for cy in range(2, h, 6):
                for cx in range(2 + (cy // 6 % 2) * 3, w, 7):
                    for y in range(h):
                        for x in range(w):
                            if 1.2 < math.hypot(x - cx, y - cy) < 2.3:
                                P_.px(n, 0, s, x, y, 0x2C88F0, True)


reg(201, b.paint(rings))

b = beast(0x20241E, 0x181A16, L=20, W=9, H=10, leg=15, lw=3, head=(6, 7, 6), snout=(4, 4, 5), snc=0xD8D0B8, neck=6, nrot=0.7, ears=None, tail=("horse", 13), mane=0x3A5A34, horn="antler", hornc=0x6A5236, eyes="glow", eyec=0x70FF90, mouth="teeth", claws=True, foot=0x101010)   # 398 狂獵：骨面具、鹿角、羽毛、爪
b.add("head", (-3.4, -4.8, -6.6, 7, 6, 2, 0xD8D0B8, "smooth"))
b.paint(face("head", 2, "pit", 0x70FF90, "none", y=2))
for s, q in SIDES:
    b.a(f"plume_{q}", (s * 4.8, -5, 0), [(0, 0, -5, 0, 12, 12, 0x2E4A30, "strands")], "hair", (0, 0, -s * 0.35), parent="chest", i=1)
reg(398, b)

b = beast(0xB8CCDC, 0x8AA4BC, L=16, W=9, H=9, leg=8, lw=3, head=(7, 7, 6), snout=(4, 4, 4), snc=0xA08C90, neck=1, nrot=0.3, ears="dog", tail=("thin", 6), horn="tusk", hornc=0xE8F8FF, eyes="glow", eyec=0x80E0FF, mane=0xE8F4FC, foot=0x3A4450)   # 456 霜野豬：背上結冰
b.a("ice", (0, -5, 0), [(-2, -4, -3, 2, 5, 2, 0xC0F0FF, "gel"), (0.5, -6, 0, 2, 7, 2, 0xD8F8FF, "gel"), (-1.5, -4, 3, 2, 5, 2, 0xC0F0FF, "gel")], parent="chest")
reg(456, b)

b = beast(0x6E7276, 0xB87830, L=18, W=8, H=8, leg=14, lw=2, head=(5, 5, 6), snout=(4, 4, 4), snc=0x4A4C50, neck=6, nrot=0.7, ears="horse", tail=("thin", 8), m="metal", eyec=0xFFA030, foot=0x3A3A3C)   # 166 裂械：機械馬
b.a("cargo", (0, -5, 3), [(-6, -2, -4, 3, 7, 8, 0x8A6A3C, "cloth"), (3, -2, -4, 3, 7, 8, 0x8A6A3C, "cloth")], parent="chest").add("neck", (-1, -8, 2, 2, 8, 1, 0xB87830, "metal"))
b.paint(px("chest", 0, "front", [(3, 3), (4, 3), (5, 3), (4, 4)], 0xFFA030, True))
reg(166, b)

b = beast(0xC8CCD4, 0x3C62A8, L=13, W=7, H=6, leg=8, lw=2, head=(7, 6, 5), snout=(3, 2, 2), snc=0x3C62A8, neck=2, nrot=0.4, ears="cat", tail=("thin", 7), m="metal", eyec=0xFF3020, claws=True)   # 9085 機器寵物
b.add("head", (-0.5, -7, -2, 1, 3, 1, 0x8A8E94, "metal"), (-1, -8, -2.5, 2, 2, 2, 0xFF4030, "glow"))
reg(9085, b.paint(stains(["chest", "rump"], 0x2A2220, 5, 3, S4)))

b = beast(0x7C7A74, 0x6E6C66, L=14, W=9, H=9, leg=7, lw=3, head=(6, 6, 6), snout=(5, 3, 5), neck=6, nrot=0.45, ears=None, tail=("bushy", 13), horn="two", hornc=0x8E8C86, eyes="hollow", m="stone", mouth="teeth", claws=True)   # 43 龍石像：空洞的眼睛
for s, q in SIDES:
    b.a(f"wing_{q}", (s * 4, -4, 1), [(-1, -14, -1, 2, 15, 2, 0x7C7A74, "stone"), (0, -13, 0, 0, 16, 11, 0x6A6862, "strands"), (-0.5, -14, 0, 1, 2, 11, 0x7C7A74, "stone")], None, (-0.35, s * 0.5, s * 0.5), parent="chest")
b.add("neck", *[(-0.5, y, 1.5, 1, 2, 2, 0x8E8C86, "stone") for y in (-7, -4, -1)])
reg(43, b, s=1.15)

b = beast(0x6A5440, 0x57432F, L=15, W=12, H=10, leg=6, lw=4, head=(9, 7, 6), snout=None, neck=0, nrot=0.1, ears=None, tail=None, m="skin", eyes="many", eyec=0x0A0808, slim=5)   # 14 地棲怪：前面兩條壯手臂，後面三隻細腿，鏟子腳，管狀嘴
b.drop("leg0", "leg1", "shin0", "shin1").add("head", (-1, 1, -9, 2, 2, 4, 0x3A2A20, "skin"))
b.paint(dots("chest", 0, ("top", "east", "west"), 0xE8E0D0, 4)).paint(dots("rump", 0, ("top", "east", "west"), 0xE8E0D0, 4))
b.a("leg4", (0, 15, 7), [(-1, 0, -1, 2, 8, 2, 0x57432F, "skin")], "leg", (0.2, 0, 0), ph=1)
for k, (s, q) in enumerate(SIDES):
    b.a(f"arm_{q}", (s * 6.5, 11, -4), [(-2.5, -2.5, -2.5, 5, 9, 5, 0x6A5440, "skin")], "arm", (-0.4, 0, -s * 0.5), ph=k)
    b.a(f"fore_{q}", (0, 5.5, 0), [(-2, 0, -2, 4, 9, 4, 0x6A5440, "skin"), (-4, 7, -3, 8, 6, 2, 0x3A2A20, "smooth"), *[(x, 12, -3, 1, 3, 1, 0xC8BCA0, "smooth") for x in (-3.5, -1.3, 0.7, 2.7)]], rot=(-0.5, 0, s * 0.5), parent=f"arm_{q}")
reg(14, b, w=1.1)

b = Body().a("body", (0, 14, 2), [(-7, -5, -6, 14, 12, 14, 0xE8C430, "skin"), (-6, -7, -3, 12, 3, 9, 0xE8C430, "skin"), (-5, -3, 7, 10, 9, 3, 0xD8B428, "skin")], "breathe")   # 121 骨盜：黃色、一張全黑的大嘴
b.a("head", (0, 11, -3), [(-6, -13, -5, 12, 14, 7, 0xE8C430, "skin"), (-5, -15, -4, 10, 2, 5, 0xE8C430, "skin")], "twitch", (0.25, 0, 0))


def maw(P_):
    for y in range(14):
        for x in range(12):
            if ((x - 5.5) / 4.6) ** 2 + ((y - 7.5) / 6.4) ** 2 < 1:
                P_.px("head", 0, "front", x, y, 0x040406)
    for x in (3, 8):
        P_.px("head", 0, "front", x, 4, 0xF0F0E0, True)
    for s in ("east", "west"):
        for y in range(4, 14):
            P_.px("head", 0, s, 3, y, 0x5AA0D8)


b.paint(maw).paint(dots("body", 0, ("top", "east", "west"), 0xC8A020, 4))
for i, (x, z) in enumerate(((-7, -3), (7, -3), (-6, 8), (6, 8))):
    s = 1 if x > 0 else -1
    b.a(f"leg{i}", (x, 18, z), [(-2, -2, -2, 4, 6, 4, 0xE8C430, "skin"), (-3, 4, -6, 6, 2, 7, 0xD8B428, "skin")], "leg", (0, -s * 0.4, 0), ph=i % 2)
reg(121, b, s=1.2)

b = Body()                                                                                              # 49 葡萄藤怪：藤蔓纏成的大獸
b = beast(0x4A5A2A, 0x3E4A22, L=20, W=13, H=13, leg=11, lw=4, head=(8, 8, 7), snout=None, neck=2, nrot=0.4, ears=None, tail=None, m="leaf", eyes="hollow")
for i in range(12):
    a = i * 0.9
    b.a(f"vine{i}", (math.sin(a) * 6.5, 2 + i % 4 * 2, -9 + i * 1.6), [(-3, 0, 0, 6, 13, 0, (0x5A6E30, 0x6A5236)[i % 2], "strands")], "hair", (0.15, a, math.sin(a) * -0.3), i=i)
for i in range(7):
    b.a(f"twig{i}", ((i % 3 - 1) * 4, 1, -7 + i * 2.3), [(-0.5, -8, -0.5, 1, 9, 1, 0x5A4630, "wood"), (0, -7, 0, 0, 7, 4, 0x5A6E30, "strands")], "sway", ((i % 3 - 1) * 0.3, i, (i % 2 - 0.5) * 0.7))
b.add("chest", *[(x, 5, z, 2, 3, 2, 0xE8E4D0, "gel") for x, z in ((-7.5, -3), (6, 0), (-3, -5.6))])
reg(49, b, s=0.95, w=1.2)

# ================= 魚、水裡的 =================
def fish(c, c2, belly, L=22, H=8, W=6, fin=6, eyes="dot", eyec=0x080808, m="skin", teeth=True):
    b = Body().a("body", (0, 14, 0), [(-W / 2, -H / 2, -L * 0.3, W, H, L * 0.5, c, m), (-W / 2 + 0.5, H / 2 - 1.5, -L * 0.3, W - 1, 2, L * 0.5, belly, m), (-W / 2 + 0.5, -H / 2 + 0.5, -L * 0.3 - 5, W - 1, H - 2, 5.5, c, m), (-W / 2 + 1, -H / 2 + 1, -L * 0.3 - 8, W - 2, H - 4, 3.5, c, m), (-0.5, -H / 2 - fin, -1, 1, fin, 4, c2, m), (-0.5, -H / 2 - fin + 2, 2.5, 1, fin - 2, 3, c2, m)], face=True)
    b.a("jaw", (0, H / 2 - 2, -L * 0.3 + 1), [(-W / 2 + 1, 0, -8, W - 2, 2, 8, belly, m), (-W / 2 + 1, -1, -8, W - 2, 1, 6, 0xF0F0E8, "none")], "jaw", (0.15, 0, 0), parent="body")
    b.paint(lambda P_: [P_.clear_px("jaw", 1, s, x, 0) for s in S4 for x in range(9) if x % 2]).paint(lambda P_: [P_.px("body", 2, s, 2 if s == "east" else 3, 1, eyec, eyes == "glow") for s in ("east", "west")])
    b.paint(stripe("body", 2, ("east", "west"), 0, 2, mul=0.86))
    b.a("tail", (0, 0, L * 0.2), [(-W / 3, -H / 3, 0, W * 0.67, H * 0.67, L * 0.25, c, m)], "tail", parent="body").a("tail2", (0, 0, L * 0.25), [(-W / 6, -H / 5, 0, W / 3, H * 0.4, L * 0.2, c, m), (-0.5, -H * 0.9, L * 0.12, 1, H * 1.1, 3, c2, m), (-0.5, 0, L * 0.12, 1, H * 0.6, 3, c2, m)], "tail", parent="tail")
    for s, q in SIDES:
        b.a(f"fin_{q}", (s * W / 2, H / 3, -L * 0.12), [(-fin - 1 if s < 0 else 0, 0, -1, fin + 1, 1, 4, c2, m)], "sway", (0, -s * 0.35, s * 0.35), parent="body")
    return b


reg(283, fish(0x6E8496, 0x5A7082, 0xE4E8EA), fly=True, hover=6, w=0.9)                                    # 283 飛鯊

b = fish(0x3A4A4E, 0x2A383C, 0x8A9A94, 26, 12, 8, 5, "glow", 0xE8FFE0, "ribs")                             # 9107 小小：半腐爛的巨大深海魚
b.a("lure", (0, -6, -10), [(-0.5, -8, -0.5, 1, 8, 1, 0x3A4A4E, "skin"), (-1.5, -10, -4, 3, 3, 3, 0xD8FFD0, "glow"), (-0.5, -8.5, -3, 1, 1, 3, 0x3A4A4E, "skin")], "sway", parent="body")
b.paint(stains(["body"], 0x7A3A34, 8, 4, S4))
reg(9107, b, s=4.0, w=1.0, h=0.9)                                                                         # 首領：飛行設定沿用原本

b = Body().a("body", (0, 14, 0), [(-1.5, -4, -3, 3, 8, 5, 0x1C2C6A, "scales"), (-1, -7, 0, 2, 4, 4, 0x24388A, "scales")], "float", amp=1)   # 207 浪引：發光的葉海龍
b.a("head", (0, -6, 0), [(-1.5, -3, -3, 3, 4, 5, 0x24388A, "scales"), (-1, -1.5, -8, 2, 2, 5, 0x1C2C6A, "scales"), (-1, 0.5, -8, 2, 1, 4, 0xF0F0FF, "none")], "head", parent="body").paint(lambda P_: [P_.px("head", 0, s, 2, 1, 0xFF8020, True) for s in ("east", "west")])
for i in range(5):
    b.a(f"tl{i}", (0, 4 if i == 0 else 3.4, 0 if i == 0 else 0), [(-1.2 + i * 0.12, 0, -1.2, max(1, 2.4 - i * 0.3), 4, max(1, 2.4 - i * 0.3), (0x1C2C6A, 0x3050B0)[i % 2], "scales")], "sway", (-0.35 - i * 0.1, 0, 0), parent="body" if i == 0 else f"tl{i - 1}")
for i in range(6):
    b.a(f"sp{i}", (0, -7 + i * 2, 3 if i < 4 else 2), [(-0.5, -0.5, 0, 1, 1, 6, 0x40F0FF, "glow"), (-1, -1, 5, 2, 2, 2, 0x80FFF0, "glow")], "sway", (0.5 - i * 0.2, 0, 0), parent="body")
b.paint(dots("body", 0, S4, 0x60C0FF, 2, True))
reg(207, b, s=0.8, fly=True, hover=4)

b = Body().a("body", (0, 20, 0), [(-3, -2, -6, 6, 3, 6, 0xB86A48, "scales"), (-2.5, -2, 0, 5, 3, 5, 0xA85A3C, "scales"), (-2, -1.5, 5, 4, 2, 4, 0xB86A48, "scales"), (-3, -1, 9, 6, 1, 4, 0xD89070, "strands")])   # 20 旱蝦：奇蝦，兩側是一片片的槳葉
b.a("head", (0, 20, -6), [(-2.5, -2, -3, 5, 3, 3, 0xC87A54, "scales"), (-4, -2.5, -2, 2, 2, 2, 0x141414, "smooth"), (2, -2.5, -2, 2, 2, 2, 0x141414, "smooth")], "head")
for s, q in SIDES:
    b.a(f"claw_{q}", (s * 1.3, 0.5, -3), [(-0.5, -0.5, -4, 1, 1, 4, 0xD89070, "scales"), (-0.5, -0.5, -5, 1, 4, 1, 0xD89070, "scales")], "jaw", (0, -s * 0.15, 0), parent="head")
    for i in range(6):
        b.a(f"lobe{i}_{q}", (s * 2.8, 20.5, -5 + i * 2.6), [(-4 + i * 0.3 if s < 0 else 0, 0, -1, 4 - i * 0.3, 0, 3, 0xD88A68, "cloth")], "sway", (0, 0, s * 0.25), i=i)
reg(20, b, s=0.8, w=0.7)

# ================= 蛇、蟲 =================
b = Body()                                                                                              # 42 記憶蠕蟲：四分之三埋在地下，漩渦狀的牙
for i in range(5):
    b.a(f"w{i}", (0, 24 if i == 0 else -7, 0), [(-5 - (i == 4), -8, -5 - (i == 4), 10 + 2 * (i == 4), 8, 10 + 2 * (i == 4), (0xD88890, 0xC87880)[i % 2], "skin"), (-5.5, -2, -5.5, 11, 1, 11, 0xB86870, "skin")], "sway", (0 if i == 0 else 0.14 + 0.1 * i, 0, 0.05), parent=None if i == 0 else f"w{i - 1}", i=i)
b.a("maw", (0, -8, 0), [(-6, -2, -6, 12, 2, 12, 0x8A2A34, "flesh")], parent="w4")


def vortex(P_):
    for y in range(12):
        for x in range(12):
            d = math.hypot(x - 5.5, y - 5.5)
            a = math.atan2(y - 5.5, x - 5.5)
            P_.px("maw", 0, "top", x, y, 0x0A0204 if d < 1.6 else 0xF0E8D0 if int(d * 1.2 + a * 1.9) % 3 == 0 and d < 5.8 else 0x5A141C)


many(b, "tooth", [(math.cos(i * P / 5) * 5.2, -2, math.sin(i * P / 5) * 5.2) for i in range(10)], [(-0.5, -3, -0.5, 1, 3, 1, 0xF0E8D0, "smooth")], None, "maw", [(-math.sin(i * P / 5) * 0.4, 0, math.cos(i * P / 5) * 0.4) for i in range(10)])
reg(42, b.paint(vortex), s=1.5, w=0.9)

reg(57, snake(0xE4ECF0, 0xC8D6E0, 6, 2.5, 4, (5, 4, 5), "dot", 0x101418, "gel", taper=0.6, band=False), s=0.7)   # 57 蛭蛇：白胖，珠子眼
b = snake(0x8A6E48, 0x745A38, 8, 2.8, 5, (6, 6, 7), "wide", 0x101008, "carpet", rear=9, tongue=0xB04030, taper=0.15)   # 59 伏絨：捲起來的地毯
b.a("fangs", (0, 3, -6.5), [(-2.5, 0, 0, 1, 4, 1, 0xD8DCE0, "metal"), (1.5, 0, 0, 1, 4, 1, 0xD8DCE0, "metal")], parent="head")
b.paint(px("head", 0, "front", [(1, 0), (4, 0), (1, 1), (4, 1), (1, 2), (4, 2)], 0xF0E040, True)).paint(px("head", 0, "front", [(1, 1), (4, 1)], 0x101008))
reg(59, b, w=0.8)
b = snake(0x2A3226, 0x3C4634, 10, 3.5, 6, (8, 7, 9), "glow", 0xF8FFF0, "scales", rear=14, mouth="none", taper=0.7)   # 75 牧蛇：會像鑽頭一樣旋轉，眼睛發出白光
b.add("head", (-5, -2, -4, 10, 4, 4, 0x2A3226, "scales"), (-2, 1.5, -13, 4, 2, 5, 0x3C4634, "scales"))
for i in range(4):
    b.paint(stripe(f"seg{i}", 0, S4, 0xA8A860, 4))
reg(75, b, s=1.1, w=1.0)
b = snake(0x6CD0A0, 0x6CD0A0, 7, 2, 3, (4, 4, 4), "dot", 0x204030, "gel", taper=0.3, wave=1.2)             # 155 這肉真黏牙：毛毛蟲軟糖
reg(155, b, s=0.9)
b = snake(0x0E1A22, 0x1C3440, 14, 3.5, 5, (8, 7, 10), "many", 0xB0F0E8, "scales", taper=0.75, mouth="teeth", wave=3)   # 9007 七層之物
for i in range(0, 12, 2):
    b.a(f"dor{i}", (0, -2, 2), [(0, -6, -2, 0, 6, 7, 0x3A6470, "strands")], None, parent=f"seg{i}")
b.a("jaw", (0, 3, -1), [(-3.5, 0, -9, 7, 2, 9, 0x14242C, "scales"), (-3.5, -2, -9, 7, 2, 7, 0xE8F0E8, "none")], "jaw", parent="head").paint(lambda P_: [P_.clear_px("jaw", 1, s, x, y) for s in S4 for x in range(9) for y in range(2) if x % 2])
reg(9007, b, s=5.0, fly=True, w=0.7, h=0.45)
b = snake(0xA89E8C, 0x8A8070, 10, 2, 5, (7, 6, 9), "hollow", m="stone", taper=0.5, mouth="teeth", headc=0xC8BEA8)   # 9041 膠原利維坦：半石化的骨骼
for i in range(8):
    for s, q in SIDES:
        b.a(f"rib{i}{q}", (s * 1.5, -1, 2), [(0 if s > 0 else -4, 0, 0, 4, 1, 1, 0xC8BEA8, "smooth"), (3 if s > 0 else -4, 0, 0, 1, 5, 1, 0xC8BEA8, "smooth")], None, (0, 0, s * 0.1), parent=f"seg{i}")
reg(9041, b, s=1.5, w=0.7)

b = snake(0x08080A, 0x101014, 11, 2, 3, (4, 4, 4), "none", m="smooth", feet=0x050506, rear=15, taper=0.3, wave=1.4)   # 134 恐懼蜈蚣：不反光的黑，頂著一顆女人的頭
b.a("lady", (0, -1, -1), [(-3.5, -8, -3.5, 7, 8, 7, 0xE8DCD4, "smooth")], "twitch", (0.1, 0, 0.12), parent="head").paint(face("lady", 0, "pit", 0xF4F4FF, "grin"))
hair_(b, "long", 0x0E0C10, 7, 8, 7, "lady")
b.a("smoke", (0, 12, 0), [(-8, -8, 0, 16, 18, 0, 0x040406, "mist")], "sway")
reg(134, b, s=0.9, w=0.7)
b = snake(0x120A0C, 0x5A0E14, 14, 3, 3, (7, 5, 6), "glow", 0xE02028, "smooth", feet=0x7A141A, taper=0.35, wave=2)   # 9065 血蜈蚣
b.a("man_r", (-2, 1, -5.5), [(-1, -0.5, -4, 1, 1, 5, 0xA01C22, "smooth")], "jaw", (0, -0.4, 0), parent="head").a("man_l", (2, 1, -5.5), [(0, -0.5, -4, 1, 1, 5, 0xA01C22, "smooth")], "jaw", (0, 0.4, 0), parent="head")
b.add("head", (-2.5, -3, -9, 1, 1, 5, 0x5A0E14, "smooth"), (1.5, -3, -9, 1, 1, 5, 0x5A0E14, "smooth"))
reg(9065, b, s=1.25, w=0.7)

b = snake(0x4A3E34, 0x3A3028, 7, 3, 4, (7, 7, 7), "pit", 0xE8D8A0, "skin", rear=12, taper=0.6, mouth="teeth")   # 9064 潛伏者：蟲狀的身體，用長手臂拖行
for k, (s, q) in enumerate(SIDES):
    b.a(f"arm_{q}", (s * 3, 1, 2), [(-1 if s > 0 else -1, -1, -1, 2, 12, 2, 0x4A3E34, "skin")], "arm", (-0.7, 0, -s * 0.7), ph=k, parent="seg1")
    b.a(f"fore_{q}", (0, 11, 0), [(-1, 0, -1, 2, 11, 2, 0x3A3028, "skin"), (-2, 10, -1, 1, 5, 1, 0x1A1410, "smooth"), (0, 10, -1, 1, 6, 1, 0x1A1410, "smooth"), (1.5, 10, -1, 1, 5, 1, 0x1A1410, "smooth")], rot=(0.3, 0, s * 0.7), parent=f"arm_{q}")
reg(9064, b, s=1.1, w=1.0)

b = Body().a("body", (0, 17, 1), [(-4, -5, -5, 8, 9, 11, 0xA8483C, "flesh"), (-3, -4, 6, 6, 7, 4, 0x8A3830, "flesh"), (-2, -2, 10, 4, 4, 3, 0x7A2E28, "flesh")], "breathe", amp=2)   # 89 肉蛻：肌肉的蛹，突出的大口器
b.a("head", (0, 16, -4), [(-3.5, -4, -3, 7, 8, 4, 0xB85A48, "flesh")], "head").a("prob0", (0, 0, -3), [(-2, -2, -4, 4, 4, 4, 0x9A3A34, "flesh")], "jaw", parent="head", amp=0.4).a("prob1", (0, 0, -4), [(-1.5, -1.5, -4, 3, 3, 4, 0xC87060, "flesh"), (-2.5, -2.5, -6, 5, 5, 2, 0xD88878, "flesh")], "jaw", parent="prob0", amp=0.4)
b.paint(lambda P_: [P_.px("prob1", 1, "front", x, y, 0x140404 if 0 < x < 4 and 0 < y < 4 else 0xF0E0C8 if (x + y) % 2 else 0x8A2020) for x in range(5) for y in range(5)])
for i, (x, z) in enumerate(((-4, -3), (4, -3), (-3, 4), (3, 4))):
    b.a(f"leg{i}", (x, 20, z), [(-1, 0, -1, 2, 4, 2, 0x8A3830, "flesh")], "leg", (0, 0, -0.2 if x > 0 else 0.2), ph=i % 2)
reg(89, b, s=0.8)

# ================= 多足 =================
b = arach(0x2A2620, 0x3C342A, 4, 11, 15, 2, (8, 6, 8), (13, 10, 14), "many", 0xB8F040, "scales", "hair", 0.65, (7, 6, 5), 0x14100C)   # 16 Nguithr'xurh
b.add("abd", (-3, 0, 14, 6, 5, 3, 0x9AC030, "sac"))
reg(16, b, s=1.15, w=1.5)
b = arach(0x4A3826, 0x7A5E38, 4, 13, 18, 3, (10, 8, 10), (18, 14, 20), "many", 0xD8F060, "scales", "hair", 0.7, (9, 7, 6), 0x14100C)   # 9077 女王：腹部掛卵
b.a("eggs", (0, 6, 12), sum((ball(x, y, z, 2, 0xE0E0A0, "sac") for x, y, z in ((-7, -3, 0), (7, -2, 3), (-5, 2, 6), (5, 3, -2), (0, -8, 5))), []), parent="abd")
hat_(b, "crown", 0x8A7040, 7, 4, 5)
reg(9077, b, s=1.4, w=1.5, h=1.5)
b = arach(0xD8CCAC, 0xA89470, 4, 9, 11, 1, (5, 4, 6), (6, 5, 7), "hollow", m="peel", lm="scales", tilt=0.75, fang=0x8A7450)   # 48 活體居蛛：蛻下來的空殼
for i in range(8):
    b.paint(stripe(f"slo{i}", 0, S4, 0x5A4630, 4, False)).paint(stripe(f"sleg{i}", 0, ("top", "front", "back"), 0x5A4630, 4))
reg(48, b, s=0.9)
b = arach(0x0A0A0C, 0x101014, 3, 10, 13, 2, (7, 5, 9), None, "glow", 0xF0F0F4, "smooth", "skin", 0.7, (6, 7, 6), None)   # 60 爬爬：黑色粒子聚成的多肢人形
for i in range(6):
    b.add(f"slo{i}", (-1.5, 12, -2.5, 1, 1, 3, 0x0A0A0C, "skin"), (0.5, 12, -2.5, 1, 1, 3, 0x0A0A0C, "skin"))
b.a("smoke", (0, 12, 0), [(-9, -9, 0, 18, 16, 0, 0x060608, "mist"), (0, -9, -9, 0, 16, 18, 0x060608, "mist")], "sway")
reg(60, b, w=1.1)
b = arach(0x201C1E, 0x2C2628, 4, 17, 25, 2, (8, 7, 10), (12, 10, 15), "many", 0xFF3028, "smooth", "smooth", 0.85, (7, 6, 6), 0x5A5A60, 0xB8BCC4)   # 93 夜隨：四肢末端像匕首
reg(93, b, s=1.25, w=1.5)
b = arach(0xB04848, 0x9A3838, 3, 13, 20, 2, (4, 3, 4), None, m="flesh", lm="flesh", tilt=0.8, head=None)   # 96 鄰里守望：巨大的眼球，六條神經構成的腿
b.a("eye", (0, 7, 0), ball(0, 0, 0, 7, 0xF0ECE4, "smooth"), "head")


def iris(P_, part="eye", i=2, w=10, c=0x5A8AC0):
    for y in range(w):
        for x in range(w):
            d = math.hypot(x - (w - 1) / 2, y - (w - 1) / 2)
            if d < w * 0.36:
                P_.px(part, i, "front", x, y, 0x080808 if d < w * 0.17 else c, d < w * 0.17 and False)
            elif (x * 3 + y * 7) % 11 == 0:
                P_.px(part, i, "front", x, y, 0xD06058)


reg(96, b.paint(iris), w=1.2)
b = arach(0x9A1010, 0x7A0C0C, 4, 6, 9, 1, (4, 3, 4), None, m="hair", lm="skin", tilt=0.8, head=None)       # 164 猩紅之眼：紅毛肉球、獨眼裡三隻瞳孔、八條腿
b.a("eye", (0, 8, 0), ball(0, 0, 0, 7, 0x8A1014, "hair"), "head")
b.paint(lambda P_: [P_.px("eye", 2, "front", x, y, 0xFFE4DC, True) for x in range(10) for y in range(10) if math.hypot((x - 4.5) * 0.9, (y - 4.5) * 1.15) < 4.4]).paint(lambda P_: [P_.rect("eye", 2, "front", x, y, 2, 2, 0x90000A) for x, y in ((4, 2), (2, 5), (6, 5))])
reg(164, b, w=0.9)
b = arach(0xE4DCC8, 0xCFC4AA, 4, 6, 7, 1, (6, 5, 7), (9, 7, 10), "dot", 0x201810, "gel", "smooth", 0.55, (4, 4, 3), None)   # 9024 月蟎
reg(9024, b, s=1.1)

b = Body().a("body", (0, 8, 0), [(-6, -8, -5, 12, 13, 10, 0x6A4E34, "metal"), (-8, -6, -3, 16, 6, 8, 0x5A5A5C, "metal"), (-4, -12, -4, 8, 5, 8, 0x8A5A30, "metal"), (-5, 5, -4, 10, 4, 8, 0x4A4442, "metal")], "breathe")   # 503 伏特：齒輪、銅線、鋼片拼成，兩把巨大的刀臂
b.paint(face("body", 2, "glow", 0xFFB040, "teeth", y=1)).paint(px("body", 0, "front", [(5, 4), (6, 4), (5, 5), (6, 5), (4, 6), (7, 6), (5, 7), (6, 8)], 0x60D0FF, True))
for k, (s, q) in enumerate(SIDES):
    b.a(f"gear_{q}", (s * 8, 1, 3), [(-1, -5, -2, 2, 10, 4, 0xB87838, "metal"), (-1, -2, -5, 2, 4, 10, 0xB87838, "metal"), (-1, -3.5, -3.5, 2, 7, 7, 0x9A6430, "metal")], "wheel")
    b.a(f"arm_{q}", (s * 9, 5, -2), [(-2, -2, -2, 4, 11, 4, 0x4A4A4C, "metal")], "arm", (-0.9, 0, -s * 0.25), ph=k)
    b.a(f"fore_{q}", (0, 9, 0), [(-1.5, 0, -3, 3, 10, 6, 0x7A7A7C, "metal"), (-1, 10, -2, 2, 8, 4, 0xB0B4B8, "metal"), (-0.5, 18, -1, 1, 5, 2, 0xD8DCE0, "metal")], rot=(0.4, 0, 0), parent=f"arm_{q}")
    b.a(f"leg_{q}", (s * 4, 14, 0), [(-2.5, 0, -2.5, 5, 9, 5, 0x5A4A3A, "metal"), (-3, 8, -5, 6, 2, 8, 0x3A3A3C, "metal")], "leg", ph=k)
reg(503, b, s=1.4, w=1.1)

b = Body().a("cake", (0, 24, 0), [(-14, -13, -14, 28, 13, 28, 0xE8C48C, "carpet"), (-14.5, -16, -14.5, 29, 4, 29, 0xF8B0D0, "gel"), (-10, -27, -10, 20, 12, 20, 0xE8C48C, "carpet"), (-10.5, -30, -10.5, 21, 4, 21, 0xF8F0F0, "gel")])   # 167 派對之主：蛋糕做的巨怪，中央一隻大眼
b.a("eye", (0, 4, -9), ball(0, 0, 0, 7, 0xF4F0EA, "smooth"), "head").paint(lambda P_: iris(P_, "eye", 2, 10, 0x4A90C0))
b.a("jaw", (0, 14, -13), [(-9, 0, -3, 18, 6, 4, 0x6A1420, "flesh"), (-9, -2, -3.4, 18, 3, 1, 0xF4F0E0, "none"), (-9, 4, -3.4, 18, 3, 1, 0xF4F0E0, "none")], "jaw", amp=0.25).paint(lambda P_: [P_.clear_px("jaw", i, "front", x, y) for i in (1, 2) for x in range(18) for y in range(3) if (x % 3 == 0) or (y == (2 if i == 1 else 0) and x % 3 != 1)])
b.paint(lambda P_: [P_.px("cake", i, s, x, y, 0xF8B0D0 if i == 0 else 0xF8F0F0) for i in (0, 2) for s in S4 for x in range(P_.at("cake", i, s)[2]) for y in range(1 + (x * 5) % 4)])
for i, (x, z) in enumerate(((-7, -7), (7, -7), (-7, 7), (7, 7), (0, 0))):
    b.a(f"candle{i}", (x, -6, z), [(-1, -7, -1, 2, 7, 2, (0x60B0F0, 0xF0D040, 0x70D080)[i % 3], "smooth"), (-0.5, -10, -0.5, 1, 3, 1, 0xFFD060, "glow")])
for i in range(6):
    a = i * P / 3 + 0.5
    b.a(f"rib{i}", (math.cos(a) * 14, 12, math.sin(a) * 14), [(-1, 0, 0, 2, 16, 1, (0xF04080, 0x40B0F0, 0xF0D030)[i % 3], "cloth")], "flail", (math.sin(a) * 1.0, 0, -math.cos(a) * 1.0), i=i)
reg(167, b, w=1.6, static=True)

# ================= 雕像、樹、稻草 =================
b = Body()                                                                                              # 51 午夜帶的掠食：離地飄浮的扭曲雕像
for i in range(7):
    b.a(f"st{i}", (0, 20 if i == 0 else -7, 0), [(-3 + i * 0.25, -8, -3 + i * 0.25, 6 - i * 0.5, 8, 6 - i * 0.5, 0x8FA6A2, "stone")], "sway", (math.sin(i * 1.3) * 0.28, 0.35, math.cos(i * 1.1) * 0.28), parent=None if i == 0 else f"st{i - 1}", i=i)
b.a("head", (0, -7, 0), [(-3, -7, -3, 6, 7, 6, 0x9AB2AE, "stone")], "head", parent="st6").paint(face("head", 0, "hollow", mouth="open"))
for i in range(5):
    b.a(f"ray{i}", (0, -6.5, 1), [(-0.5, -7, -0.5, 1, 7, 1, 0x9AB2AE, "stone")], None, (-0.2, 0, (i - 2) * 0.5), parent="head")
for k, (s, q) in enumerate(SIDES):
    b.a(f"limb_{q}", (s * 2, -4, 0), [(-1, 0, -1, 2, 11, 2, 0x8FA6A2, "stone")], "flail", (-0.7, 0, -s * 1.0), parent="st4", i=k).a(f"limb2_{q}", (0, 10, 0), [(-1, 0, -1, 2, 11, 2, 0x8FA6A2, "stone"), (-2, 10, -1, 4, 4, 2, 0x8FA6A2, "stone")], "flail", (-0.9, 0, s * 1.4), parent=f"limb_{q}", i=k + 3)
reg(51, b, s=1.2, fly=True, hover=14, w=0.8)

b = Body().a("trunk", (0, 24, 0), [(-2, -7, -2, 4, 7, 4, 0x5A3E26, "wood")]).a("tree", (0, 17, 0), [(-9, -6, -9, 18, 6, 18, 0x1E4A24, "leaf"), (-7, -12, -7, 14, 6, 14, 0x24562A, "leaf"), (-5, -18, -5, 10, 6, 10, 0x1E4A24, "leaf"), (-3, -23, -3, 6, 5, 6, 0x24562A, "leaf"), (-1, -26, -1, 2, 3, 2, 0x1E4A24, "leaf"), (-2.5, -30, -0.5, 5, 5, 1, 0xF8D040, "glow")], "sway")   # 56 聖誕樹殺手
b.paint(lambda P_: [P_.px("tree", i, s, x, y, (0xE02828, 0xF0C030, 0x40A0F0)[(x + y + i) % 3], True) for i in range(4) for s in S4 for y in (2, 4) for x in range(1 + (y + i) % 3, P_.at("tree", i, s)[2], 4)])
b.paint(lambda P_: [P_.px("tree", 1, "front", x, 1 + y, c, l) for x, y, c, l in [(3, 0, 0xFF3020, True), (4, 1, 0xFF3020, True), (10, 0, 0xFF3020, True), (9, 1, 0xFF3020, True)]] + [P_.px("tree", 0, "front", x, y, 0xF0E8D0 if (x + y) % 2 else 0x100404) for x in range(3, 15) for y in (1, 2)])
for i, a in enumerate((0.6, 2.4, 3.9, 5.5)):
    b.a(f"root{i}", (math.cos(a) * 2, 22, math.sin(a) * 2), [(-1, 0, -1, 2, 2, 8, 0x4A3220, "wood")], "leg", (0, -a + P / 2, 0), ph=i % 2)
reg(56, b, w=1.0)

def scare(cloth, pants, head, facef, hat=None, hatc=0x5A4020, tie=None):
    b = human(skin=0xC8A050, top=cloth, bottom=pants, shoe=0x5A4020, eyes="none", mouth="none", hat=hat, hatc=hatc, tie=tie, sm="straw", thin=True, spread=1.35, tilt=0.18, hw=7, hd=6)
    b.parts[1]["cubes"][0].update(c=head, p="cloth")
    b.a("pole", (0, 24, 1.5), [(-1, -30, 0, 2, 30, 1, 0x6A4C2C, "wood"), (-13, -21, 0, 26, 1, 1, 0x6A4C2C, "wood")])
    for q in ("r", "l"):
        b.add(f"fore_{q}", (0, 3, -2.5, 0, 6, 5, 0xD8B45C, "strands")), b.add(f"shin_{q}", (0, 3, -2.5, 0, 5, 5, 0xD8B45C, "strands"))
    return b.paint(facef)


b = scare(0x6A5A3C, 0x4A4438, 0xC8A868, lambda P_: None, "wide", 0x6A4E28)                               # 126 稻草人：臉上附著一張牆面具
b.add("head", (-3, -7.5, -4, 6, 7, 1, 0xE8E2D4, "stone"))
b.paint(face("head", 3, "hollow", mouth="smile", mc=0x2A1A14))
reg(126, b, w=0.7)
b = scare(0x4A5A78, 0x3A3A40, 0xF0ECE2, lambda P_: None, None, tie=0xC02028)                             # 555 孤獨稻草人：白布臉、紅點領帶、衣服很新
b.paint(dots("body", 2, ("front",), 0xF4F0E8, 2)).paint(stripe("head", 0, S4, 0, 3, mul=0.93)).paint(px("head", 0, "front", [(1, 3), (5, 3)], 0xB8B0A0))
reg(555, b, w=0.7)

b = human(skin=0x8E8E88, top=0x868680, bottom=0x7C7C76, shoe=0x7C7C76, eyes="closed", eyec=0x5A5A54, mouth="line", mc=0x5A5A54, coat="robe", coatc=0x828280, hair="bob", hairc=0x787872, sm="stone", m="stone", pose=0.9, glove=0x8E8E88)   # 380 行政哨兵構體：墓園石像
b.a("base", (0, 24, 0), [(-8, 0, -7, 16, 6, 14, 0x7A7A74, "stone"), (-9, 5, -8, 18, 3, 16, 0x6E6E68, "stone")])
reg(380, b, w=0.9, static=True)
b = Body()                                                                                              # 216 源始神子之化形：扭在一起、往上伸手的銅像
for j, (x, z, h, r) in enumerate(((-3, 0, 0, 0.12), (3, 1, 6, -0.14), (0, -2, 10, 0.05))):
    c = 0x6A6252 if j % 2 else 0x7A7260
    b.a(f"leg{j}", (x, 24, z), [(-1.5, -14 + h * 0.5, -1.5, 3, 14 - h * 0.5, 3, c, "stone")], None, (0, 0.4 * j, r))
    b.a(f"tor{j}", (0, -13 + h * 0.5, 0), [(-2.5, -11, -1.5, 5, 12, 3, c, "stone"), (-1, -17, -2, 3, 5, 4, c, "stone")], "sway", (0.1, 0, -r * 2), parent=f"leg{j}")
    for s, q in SIDES:
        b.a(f"up{j}{q}", (s * 2.5, -10, 0), [(-0.5, -10, -0.5, 1, 11, 1, c, "stone")], None, (0.2 * s, 0, s * (0.3 + 0.2 * j)), parent=f"tor{j}").a(f"ha{j}{q}", (0, -10, 0), [(-0.5, -7, -0.5, 1, 7, 1, c, "stone"), (-1.5, -9, -0.5, 3, 2, 1, c, "stone")], None, (0, 0, -s * 0.6), parent=f"up{j}{q}")
reg(216, b, w=0.9, static=True)

b = Body().a("hay", (0, 24, 0), ball(0, -12, 0, 12, 0xD0A848, "straw") + [(-9, -4, -9, 18, 4, 18, 0xB89038, "straw")])   # 9187 草垛
many(b, "tuft", [(math.cos(i) * 11, 13 + (i * 5) % 9, math.sin(i) * 11) for i in range(9)], [(-3, 0, 0, 6, 8, 0, 0xE0BC60, "strands")], "hair", None, [(0, -i + P / 2, 0) for i in range(9)])
reg(9187, b, w=1.4)
b = human(skin=0x4E8A38, top=0x47803A, bottom=0x3E7030, shoe=0x35602A, eyes="none", mouth="none", hat="cap", hatc=0xF0F0E8, sm="leaf", m="leaf", hold=[(-0.5, -2, -9, 1, 1, 22, 0x8A8E94, "metal"), (-3, -2, -10, 6, 5, 1, 0x6A6E74, "metal")])   # 9161 果嶺維護員：草皮做的人，拿耙子
reg(9161, b)
b = human(skin=0x3E6A2C, top=0x4A7A34, bottom=0x35602A, shoe=0x4A3420, eyes="hollow", mouth="none", hat="wide", hatc=0xB89A58, sm="leaf", m="leaf", torso=15, width=11, leg=14, arm=17, apron=0x6A5236,
          hold=[(-1, -1, -12, 1, 1, 12, 0xB8BCC2, "metal"), (0.5, -1, -12, 1, 1, 12, 0xB8BCC2, "metal"), (-2, -1, 0, 2, 1, 5, 0x9A3A28, "smooth"), (1, -1, 0, 2, 1, 5, 0x9A3A28, "smooth")])   # 9247 園丁：修剪成人形的樹籬，拿大剪刀
for i in range(6):
    b.a(f"sprig{i}", ((i % 3 - 1) * 4, -14 + i * 2, -2.4 if i % 2 else 2.4), [(-2, -2, 0, 4, 5, 0, 0x6AA048, "strands")], "hair", (0, 0, i), parent="body", i=i)
reg(9247, b, s=1.25)

# ================= 人形 =================
STICK = lambda c=0x8A8E94, L=20, m="metal": [(-0.5, -1, -L * 0.6, 1, 1, L, c, m)]
KNIFE = [(-0.5, -1, -2, 1, 1, 3, 0x3A2418, "wood"), (-0.5, -2, -9, 1, 2, 7, 0xC4C8CC, "metal")]
BOOK = [(-3, -1, -4, 5, 1, 6, 0x6A3028, "cloth"), (-2.8, -1.6, -3.8, 5, 1, 6, 0xF0E8D4, "smooth")]
BAG = [(-1.5, 0.5, -5, 3, 7, 10, 0x6A4424, "cloth"), (-0.5, -1, -2, 1, 2, 4, 0x3A2414, "smooth")]
glowall = lambda k: (lambda P_: P_.glow.__setitem__((slice(None), slice(None)), P_.img * k))
stitch = lambda part, i, side, x, ys, c=0x3A2A1A: (lambda P_: [P_.px(part, i, side, x + (y % 2), y, c) for y in ys])


def claws(b, c=0x141010, L=3, parts=("fore_r", "fore_l")):
    for q in parts:
        cu = next(p for p in b.parts if p["name"] == q)["cubes"][1]
        y = cu["o"][1] + cu["s"][1] - 0.3
        b.add(q, *[(x, y, z, 1, L, 1, c, "smooth") for x, z in ((-1.4, -1.5), (0, -1.6), (0.6, 0.2))])
    return b


b = human(0x060608, 0x060608, 0x050507, 0x050507, eyes="none", mouth="none", coat="long", leg=14, torso=14, arm=17, hat="wide", hatc=0x030304, m="smooth", sm="none")   # 13 傳送者：吸光的黑，一隻眼
b.paint(px("head", 0, "front", [(3, 3), (2, 3), (4, 3), (3, 2), (3, 4)], 0x2A2A30)).paint(px("head", 0, "front", [(3, 3)], 0x707078, True)).a("fog", (0, 20, 0), [(-8, -8, 0, 16, 12, 0, 0x040406, "mist"), (0, -8, -8, 0, 12, 16, 0x040406, "mist")], "spin")
reg(13, b, s=1.1, hover=4)

b = claws(human(0x9A8E78, 0x6A6456, 0x4A463C, eyes="hollow", mouth="open", hunch=0.35, sm="flesh"), 0xD8D0B0, 5)   # 17 爬菌：長滿亮白菌絲的屍體
for i, (p, x, y, z) in enumerate((("body", -3, -11, -2), ("body", 3, -7, -2), ("body", 0, -9, 2), ("head", 3, -6, 0), ("head", -2, -8, 1), ("arm_l", 1, 2, 0), ("arm_r", -1, 4, 0), ("leg_r", -1, 2, -1), ("body", -2, -3, 2))):
    b.a(f"fungus{i}", (x, y, z), ball(0, 0, 0, 2 if i % 2 else 1.5, 0xF8F8F2, "sac") + [(-3, -3, 0, 6, 6, 0, 0xF0F4EC, "strands")], None, (0, i, i * 0.5), parent=p)
b.paint(stains(["body", "leg_r", "leg_l", "head"], 0xF4F4EE, 14, 2))
reg(17, b)

b = human(0x1C3A44, 0x14161C, 0x101218, 0x0A0A0C, eyes="glow", eyec=0x50F0FF, mouth="none", hat="top", coat="long", collar=0xE0E4E8, tie=0x1A6A78, leg=14, torso=13, arm=14, holdl=STICK(0x20262A, 16))   # 18 第五層的野獸：燕尾服與觸手（沒有寫長相，自己想的）
for i in range(5):
    b.a(f"beard{i}", ((i - 2) * 1.4, -1.5, -3.6), [(-0.7, 0, -0.7, 1, 6 + i % 2 * 2, 1, 0x2A5A64, "skin")], "flail", (-0.15, 0, (2 - i) * 0.1), parent="head", i=i)
for i, a in enumerate((0.5, 2.6, 3.8, 5.6)):
    b.a(f"ten{i}", (math.cos(a) * 3, 10, 2), [(-1.2, 0, -1.2, 2, 11, 2, 0x1C3A44, "skin")], "flail", (1.2, 0, -math.cos(a) * 1.1), i=i).a(f"tip{i}", (0, 10.5, 0), [(-0.6, 0, -0.6, 1, 9, 1, 0x3A7A86, "skin")], "flail", (-0.9, 0, math.cos(a) * 0.7), parent=f"ten{i}", i=i + 2)
reg(18, b, s=1.2)

b = human(0xE8E0D4, 0x5A3A24, 0x4A3020, eyes="dot", mouth="none", coat="short", collar=0xF4F2EC, tie=0x8A2020, sm="hair", glove=0xF0ECE4)   # 28 迎賓女郎：兔頭、棕西裝
for s, q in SIDES:
    b.a(f"ear_{q}", (s * 1.8, -7.5, 0), [(-1, -10, -0.5, 2, 10, 1, 0xE8E0D4, "hair")], "sway", (0.05, 0, s * 0.12), parent="head").paint(lambda P_, q=q: [P_.px(f"ear_{q}", 0, "front", 0, y, 0xE0A8A8) for y in range(2, 9)])
b.add("head", (-2, -3.5, -4.5, 4, 3, 2, 0xF4EEE6, "hair"))
b.paint(px("head", 1, "front", [(1, 0), (2, 0)], 0xC87080))
reg(28, b)
b = claws(human(0xC8BCB0, 0x4A4650, 0x3A3640, eyes="closed", mouth="smile", mc=0x7A2828, hair="wet", hairc=0x1C1614, coat="robe", coatc=0x55505C, leg=17, torso=13, arm=20, thin=True, apron=0xB8AE9C), 0x2A2020, 3)   # 30 母親
reg(30, b, s=1.05)

b = Body().a("body", (0, 14, 0), [(-4, -3, -8, 8, 6, 9, 0x6E7050, "skin"), (-3, -2.5, 1, 6, 5, 8, 0x5C6044, "skin")], "breathe", (0.1, 0, 0))   # 31 迷彩爬行者：四條手臂、又大又白的盲眼
b.a("head", (0, 12.5, -8), [(-3.5, -4, -6, 7, 7, 7, 0x6E7050, "skin")], "twitch").paint(face("head", 0, "wide", 0xF8F8F0, "teeth", y=2, white=0xF8F8F0))
for i, (z, L) in enumerate(((-6, 1), (-1, 0.9), (7, 0.75))):
    for k, (s, q) in enumerate(SIDES):
        b.a(f"leg{i}{q}", (s * 3.5, 13, z), [(-1, -1, -1, 2, 9 * L + 1, 2, 0x6E7050, "skin")], "leg", (0, 0, -s * 1.15), ph=(i + k) % 2)
        b.a(f"shin{i}{q}", (0, 9 * L, 0), [(-1, 0, -1, 2, 10 * L, 2, 0x5C6044, "skin"), (-2, 10 * L, -3, 4, 1, 4, 0x4A4C38, "skin"), (-2, 10 * L, -5, 1, 1, 2, 0x2A2A20, "smooth"), (1, 10 * L, -5, 1, 1, 2, 0x2A2A20, "smooth")], rot=(0, 0, s * 1.15), parent=f"leg{i}{q}")
b.paint(dots("body", 0, S6, 0x3E442E, 3)).paint(dots("body", 1, S6, 0x8A8A64, 3))
reg(31, b, w=1.0)
b = human(0xF0EEE8, 0xF0EEE8, 0x141416, 0xF0EEE8, eyes="none", mouth="grin", glove=0xF8F8F8, thin=True, leg=9, torso=9, arm=10, width=6, hw=9, hh=8, hd=8, hat="top", hatc=0x141416)   # 32 動畫：三〇年代橡皮管卡通，灰階
b.paint(lambda P_: [(P_.rect("head", 0, "front", x, 1, 2, 4, 0x101010), P_.px("head", 0, "front", x + 1, 2, 0xF8F8F8)) for x in (2, 5)] + [P_.px("head", 0, "front", x, y, 0x101010) for x, y in ((1, 5), (7, 5), (2, 6), (3, 7), (4, 7), (5, 7), (6, 6))] + [P_.px("head", 0, "front", x, 6, 0xF8F8F8) for x in (3, 4, 5)]).paint(stripe("arm_r", 0, S4, 0x141416, 1)).paint(stripe("arm_l", 0, S4, 0x141416, 1))
b.paint(lambda P_: [P_.px(p, i, s, x, y, 0x141416) for p, i in (("arm_r", 0), ("arm_l", 0), ("fore_r", 0), ("fore_l", 0)) for s in S4 for x in range(3) for y in range(9)]).paint(px("body", 0, "front", [(2, 5), (3, 5)], 0x101010))
reg(32, b)
b = human(0x7A7A78, 0x6E6E6C, 0x64645F, 0x5A5A56, eyes="pit", eyec=0xD02020, mouth="teeth", hat="crown", hatc=0xA08838, sm="stone", m="stone", coat="cloak", coatc=0x4A2024, hunch=0.2, torso=14, width=11, arm=15,
          hold=[(-0.5, -1, -3, 1, 1, 6, 0x3A2A1A, "wood"), (-2.5, -1, -4, 5, 1, 1, 0x8A8E90, "metal"), (-1, -1, -20, 2, 1, 16, 0xA0A4A6, "metal")])   # 33 王：扭曲的石像、王冠、劍
b.a("extra", (4, -10, 1), [(-1, -9, -1, 2, 10, 2, 0x7A7A78, "stone"), (-2, -11, -1, 4, 3, 2, 0x7A7A78, "stone")], None, (0.3, 0, 0.8), parent="body")
b.paint(lambda P_: [P_.px("body", 0, "front", 3 + (y * 7 % 5) // 2, y, 0x2A0A0A) for y in range(12)])
reg(33, b, s=1.5)
b = human(0xD8A888, 0x9A3A2C, 0x7A2E24, 0x3A2420, eyes="x", eyec=0x181010, mouth="smile", mc=0x6A1818, hair="spiky", hairc=0xE8C840, sm="carpet", m="carpet", leg=8, torso=9, arm=9, width=7, hw=9, hh=8, hd=8, button=0xF0E0C0)   # 34 娃娃臉：布娃娃
reg(34, b.paint(stitch("body", 0, "front", 3, range(9))).paint(px("head", 0, "front", [(1, 4), (7, 4)], 0xE07868)), s=0.75)
b = human(0x0C0A0E, 0x0C0A0E, 0x0C0A0E, 0x0C0A0E, eyes="slit", eyec=0xF0F0F0, mouth="none", m="smooth", leg=13, torso=13, arm=14)   # 38 類人：純黑
reg(38, b)
b = human(0xF0C8B0, 0x9A78C8, 0x9A78C8, 0xE8E0F0, hair="long", hairc=0x6A4228, mouth="smile", eyec=0x4A3020, hold=[(-0.5, -1, -7, 1, 1, 9, 0xC89050, "wood"), (-0.8, -1.3, -9, 2, 2, 2, 0x40A0E0, "hair")], holdl=[(-1, -3, -5, 1, 7, 9, 0xD8B080, "wood")])   # 41 藝術家：紫框眼鏡、紫睡衣
b.add("head", (-3.2, -5.4, -4.2, 3, 3, 1, 0x7A40C0, "none"), (0.2, -5.4, -4.2, 3, 3, 1, 0x7A40C0, "none"), (-0.5, -5, -4.2, 1, 1, 1, 0x7A40C0, "smooth"))
b.paint(lambda P_: [P_.clear_px("head", i, s, 1, 1) for i in (P_.n_("head") - 3, P_.n_("head") - 2) for s in ("front", "back")]).paint(dots("body", 0, S4, 0xD8C8F0, 3)).paint(lambda P_: [P_.rect("item_l", 0, "west", x, y, 2, 1, c) for x, y, c in ((1, 1, 0xE04040), (4, 2, 0x40A0E0), (6, 4, 0xF0D040), (2, 4, 0x50C060))])
reg(41, b, s=0.93)
b = human(0xE4D8C4, 0xD8CAB4, 0xD8CAB4, 0xC8B8A0, eyes="hollow", mouth="smile", mc=0x3A2018, hair="shaggy", hairc=0x4A3020, sm="hair", m="hair", leg=6, torso=9, arm=8, width=9, hw=10, hh=8, hd=8,
          hold=[(-1, -1, -8, 1, 1, 8, 0xC0C4C8, "metal"), (0.6, -1, -8, 1, 1, 8, 0xC0C4C8, "metal"), (-2, -1, 0, 2, 1, 3, 0xB02020, "smooth"), (0.6, -1, 0, 2, 1, 3, 0xB02020, "smooth")], holdl=[(-3, -1, -6, 6, 5, 6, 0xC03040, "cloth"), (-0.5, -1.2, -6.2, 1, 5, 6, 0xF0E0A0, "smooth")])   # 47 泰迪：空眼、人的頭髮、剪刀和禮物
b.add("head", (-6, -9, -1, 3, 3, 2, 0xE4D8C4, "hair"), (3, -9, -1, 3, 3, 2, 0xE4D8C4, "hair"), (-2, -3.5, -5, 4, 3, 2, 0xF0E6D4, "hair"))
reg(47, b, s=0.85)
b = human(0xB87868, 0x6A625C, 0x504A46, eyes="hollow", mouth="line", sm="flesh", hunch=0.12)              # 50 無感之人：燒傷的皮膚
reg(50, b.paint(stains(["head", "body", "arm_r", "arm_l"], 0x7A3028, 16, 2)))
b = claws(human(0xA89C90, 0x9A8E84, 0x8E8278, 0x7A7068, eyes="none", mouth="teeth", leg=7, torso=15, arm=27, thin=True, width=7, hunch=0.95, m="ribs", sm="skin", hw=6, hh=8, hd=8), 0xD8D0B8, 7)   # 53 狹隙生物：後腿很短，兩條大爪臂拖著走
reg(53, b, s=1.25, w=0.9)
b = human(0xE87818, 0x4A2A5A, 0x3A2248, 0x2A1810, eyes="none", mouth="none", coat="cloak", coatc=0x4A2A5A, glove=0x3A6A28, hw=9, hh=8, hd=9, sm="gel", collar=0x3A6A28, holdl=[(-2.5, 1, -4, 5, 5, 5, 0xE87818, "gel")])   # 58 艾蒂姆：南瓜魔法
b.paint(lambda P_: [P_.px("head", 0, "front", x, y, 0xFFD040, True) for x, y in ((2, 2), (1, 3), (2, 3), (3, 3), (6, 2), (5, 3), (6, 3), (7, 3), (1, 5), (2, 6), (3, 5), (4, 6), (5, 5), (6, 6), (7, 5))]).paint(stripe("head", 0, S4, 0, 3, mul=0.85)).add("head", (-1, -11, -1, 2, 3, 2, 0x4A6A28, "wood"))
b.paint(px("item_l", 0, "front", [(1, 1), (3, 1), (1, 3), (2, 3), (3, 3)], 0xFFD040, True))
reg(58, b)
b = claws(human(0x8A7E88, 0x5A525E, 0x4A434E, 0x3A343C, eyes="wide", eyec=0x101010, mouth="open", leg=26, torso=10, arm=15, thin=True, width=6, hair="wet", hairc=0x18141A, hw=6, hh=8, hd=6), 0x2A2428, 3)   # 62 長足者
reg(62, b, s=1.2, w=0.7)
b = human(0xC87840, 0x8A4A20, 0x6A3818, eyes="hollow", mouth="open", sm="flesh", hunch=0.25)              # 63 殘缺者：橘霧裡缺了一塊的人
b.drop("arm_l", "fore_l").add("body", (4, -11, -1.5, 1, 3, 3, 0x7A2018, "flesh"))
b.a("fog", (0, 12, 0), [(-9, -9, 0, 18, 20, 0, 0xF08830, "mist"), (0, -9, -9, 0, 20, 18, 0xF08830, "mist")], "spin").paint(lambda P_: [P_.clear_px("head", 0, s, x, y) for s in ("front", "west", "top") for x in (0, 1) for y in (0, 1, 2)])
reg(63, b)


def cracks(parts, c, k=3):
    def f(P_):
        for p in parts:
            for s in S4:
                x0, y0, w, h = P_.at(p, 0, s)
                for _ in range(k if w > 4 else 1):
                    x = P_.rnd.randrange(w)
                    for y in range(h):
                        P_.px(p, 0, s, x, y, c, True)
                        if P_.rnd.random() < 0.5:
                            x = max(0, min(w - 1, x + P_.rnd.choice((-1, 1))))
    return f


b = human(0xA08C78, 0x4A4A50, 0x34343A, eyes="glow", eyec=0xFFE040, mouth="teeth", hair="bald", hairc=0x3A3028, sm="skin", hunch=0.15)   # 66 奪神屍：身上的裂縫透出黃光
reg(66, b.paint(cracks(["head", "body", "arm_r", "arm_l", "fore_r", "leg_l"], 0xFFD830, 2)))
b = human(0xF4D028, 0xF4D028, 0xF0C820, 0xF4D028, eyes="none", mouth="none", m="gel", sm="gel", leg=13, torso=14, arm=16, width=7, thin=True, hw=7, hh=9, hd=7, neck=0)   # 67 派對客：黃色光滑的管狀身體，紅色 =)
b.paint(lambda P_: [P_.px("head", 0, "front", x, y, 0xD01818) for x, y in ((1, 2), (2, 2), (1, 4), (2, 4), (4, 1), (5, 2), (5, 3), (5, 4), (4, 5))])
b.a("feeler", (0, 6, -1.2), [(-1, 0, -0.5, 2, 6, 1, 0x101010, "smooth")], "flail", (0.3, 0, 0), parent="fore_r").add("fore_r", *[(x, 1 + i * 1.6, -1, 1, 1, 1, 0x101010, "smooth") for i in range(3) for x in (-1.7, 0.7)])
hat_(b, None, 0, 7, 9, 7)
b.add("head", (-2, -12, -2, 4, 3, 4, 0x40A0F0, "cloth"), (-1, -15, -1, 2, 3, 2, 0xF04080, "cloth"), (-1, -16.5, -1, 2, 2, 2, 0xF8F8F8, "hair"))
reg(67, b, s=1.05)
b = human(0x50B8D0, 0x26282E, 0x1E2024, 0x141416, eyes="dot", eyec=0x102028, mouth="frown", mc=0x102028, hat="hood", hatc=0x26282E, sm="leather")   # 68 掃興客：藍綠色皮革、皺眉、連帽衫
reg(68, b)

b = Body().a("pool", (0, 24, 0), [(-10, -2, -9, 20, 2, 18, 0x08080C, "gel"), (-7, -5, -6, 14, 3, 12, 0x0C0C12, "gel")], "breathe", amp=3)   # 73 深異濃液
b.a("lump", (-1, 19, 0), ball(0, -3, 0, 5, 0x0A0A10, "gel"), "float", amp=1)
for i, a in enumerate((0.3, 1.7, 3.1, 4.6)):
    b.a(f"arm{i}", (math.cos(a) * 6, 20, math.sin(a) * 5), [(-1.5, -7, -1.5, 3, 8, 3, 0x0C0C12, "gel")], "flail", (math.sin(a) * -0.5, 0, math.cos(a) * 0.5), i=i).a(f"arm{i}b", (0, -7, 0), [(-1, -6, -1, 2, 6, 2, 0x14141C, "gel"), (-1.5, -7, -1.5, 3, 2, 3, 0x14141C, "gel")], "flail", (math.sin(a) * -0.7, 0, math.cos(a) * 0.7), parent=f"arm{i}", i=i + 2)
reg(73, b.paint(px("lump", 2, "front", [(2, 2), (5, 3), (3, 5)], 0xD8E0F0, True)))

b = human(0xE0B898, 0x3A6A8A, 0x2E3440, hair="short", hairc=0x4A3020, mouth="smile", apron=0x2A8A58, hat="cap", hatc=0x2A8A58)   # 77 擬態客：打工的年輕人
reg(77, b.paint(px("body", 2, "front", [(1, 1), (2, 1), (3, 1)], 0xF0F0F0)))
b = human(0xB88868, 0x6A5638, 0x4A4030, hair="shaggy", hairc=0x4A3828, coat="long", coatc=0x5A4A30, mouth="line", collar=0x8A3A28, hold=STICK(0x6A4A28, 24, "wood"))   # 79 流浪異人：背著一大包貨
b.a("pack", (0, -11, 2), [(-5, -2, 0, 10, 12, 6, 0x6A5030, "cloth"), (-6, -5, 1, 12, 3, 4, 0x3A5A48, "cloth"), (5, 2, 1, 2, 4, 3, 0x8A8E94, "metal"), (-6.5, 4, 1, 2, 4, 3, 0xC87030, "glow")], parent="body")
reg(79, b)
b = human(0x6A5A44, 0x5A4632, 0x4A3A2A, eyes="none", mouth="none", coat="robe", coatc=0x624C36, hat="hood", hatc=0x5A4632, leg=18, torso=14, arm=17, hold=[(-0.5, -1, -10, 1, 1, 13, 0x5A3A20, "wood"), (-5, -1, -9, 10, 1, 1, 0x3A3A3C, "metal"), (-0.5, -1.6, -13, 1, 1, 9, 0xB0A890, "smooth")], holdl=[(-0.5, -1, -10, 1, 1, 12, 0x8A8478, "metal"), (-0.5, 0, -10, 1, 2, 10, 0xC8C4B8, "metal")])   # 83 隱士：補丁長斗篷、髒白鳥顱骨面具、弩和骨鋸
b.add("head", (-3, -7, -4.6, 6, 6, 2, 0xD0C8B4, "stone"), (-1.5, -4.5, -9, 3, 2, 5, 0xC4BCA4, "stone"), (-1, -3, -11, 2, 2, 3, 0xB8B098, "stone"))
b.paint(lambda P_: [P_.rect("head", P_.n_("head") - 3, "front", x, 2, 2, 2, 0x080606) for x in (0, 4)]).paint(lambda P_: [P_.rect("skirt", i, s, 2 + 3 * i, 1, 3, 3, 0x7A6A50) for i in range(3) for s in ("front", "back", "east")])
reg(83, b, s=1.15, w=0.7)
b = human(0xE4D4CC, 0x8A8A88, 0xA02828, 0xE4D4CC, hair="shaggy", hairc=0x5A3C28, mouth="open", eyes="wide", hunch=0.15)   # 87 未命名項目：破灰衣、紅短褲白補丁
b.paint(lambda P_: [P_.px(f"shin_{q}", 0, s, x, y, 0xE4D4CC) for q in "rl" for s in S4 for x in range(4) for y in range(6)] + [P_.rect(f"leg_{q}", 0, "front", 1, 2, 2, 2, 0xF0F0EC) for q in "rl"]).paint(stains(["body"], 0x4A4844, 5, 2))
reg(87, b, s=0.95)


def robot(c, c2, headw=9, headh=8, headd=8, face_=None, **k):
    k = {**dict(eyes="none", mouth="none", m="metal", sm="metal", tilt=0, neck=1), **k}
    b = human(c, c, c2, c2, hw=headw, hh=headh, hd=headd, **k)
    for q in "rl":
        b.add(f"arm_{q}", (-2, -2, -2.2, 4, 4, 4.4, c2, "metal"))
    return b.paint(face_) if face_ else b


b = robot(0xB4B8BC, 0x8A8E92, torso=12, width=10, face_=lambda P_: [P_.px("head", 0, "front", x, y, c, True) for x, y, c in ((2, 3, 0x60D0FF), (3, 3, 0x60D0FF), (5, 3, 0x60D0FF), (6, 3, 0x60D0FF), (2, 5, 0xFF5050), (3, 6, 0xF0D040), (4, 6, 0x50F070), (5, 6, 0xF0D040), (6, 5, 0xFF5050))])   # 88 機器人視界：拉絲鋼錫機器人，方頭、LED
b.add("head", (-0.5, -12, -0.5, 1, 4, 1, 0x8A8E92, "metal"), (-1, -13, -1, 2, 2, 2, 0xFF5050, "glow"), (-5.5, -5, -1.5, 1, 3, 3, 0x8A8E92, "metal"), (4.5, -5, -1.5, 1, 3, 3, 0x8A8E92, "metal"))
b.paint(lambda P_: [P_.rect("body", 0, "front", 2, 3, 6, 4, 0x2A2E32)] + [P_.px("body", 0, "front", 3 + i * 2, 4, (0xFF5050, 0x50F070, 0x60D0FF)[i], True) for i in range(3)])
reg(88, b)
b = human(0x9AA0B8, 0x3A7AB0, 0xB08A30, 0x7A4A90, eyes="glow", eyec=0xE0F0FF, mouth="smile", mc=0x505870, m="metal", sm="metal", collar=0xC04848, belt=0x50A070)   # 90 鋼皮：彩色金屬
reg(90, b.paint(lambda P_: [P_.px(f"arm_{q}", 0, s, x, y, 0xC04848 if q == "r" else 0x50A070) for q in "rl" for s in S4 for x in range(3) for y in range(3)]))
b = human(0x0A0A0C, 0x2850D0, 0xE8C020, 0x2850D0, eyes="none", mouth="none", collar=0xF0D040, glove=0xF4F4F4, button=0xF4F4F4)   # 99 遊戲大師：藍黃小丑，黑臉上寫著 XD
b.paint(lambda P_: [P_.px("head", 0, "front", x, y, 0xF8F040, True) for x, y in ((0, 2), (2, 2), (1, 3), (0, 4), (2, 4), (4, 2), (5, 2), (4, 3), (6, 3), (4, 4), (5, 4))]).paint(lambda P_: [P_.rect("body", 0, s, 4, 0, 4, 12, 0xE8C020) for s in ("front", "back")] + [P_.rect("leg_r", 0, s, 0, 0, 4, 6, 0x2850D0) for s in S4])
b.add("head", (-4, -9, -4, 8, 2, 8, 0x2850D0, "cloth"))
for s, q in SIDES:
    b.a(f"horn_{q}", (s * 2, -8.5, 0), [(-1.5, -6, -1.5, 3, 6, 3, 0x2850D0 if s < 0 else 0xE8C020, "cloth")], "sway", (0, 0, s * 0.75), parent="head").a(f"horn2_{q}", (0, -5.5, 0), [(-1, -4, -1, 2, 4, 2, 0x2850D0 if s < 0 else 0xE8C020, "cloth"), (-1, -5.5, -1, 2, 2, 2, 0xF8F8F8, "metal")], "sway", (0, 0, s * 1.2), parent=f"horn_{q}")
reg(99, b)
b = human(0xA8ACB2, 0x9CA0A8, 0x8A8E96, 0x7A7E86, eyes="none", mouth="none", m="metal", sm="metal", leg=9, torso=10, arm=10, hat="helmet", hatc=0xA8ACB2, belt=0x6A1A1E, hold=[(-0.5, -1, -2, 1, 1, 3, 0x5A3A20, "wood"), (-2, -1, -3, 4, 1, 1, 0xD8B040, "metal"), (-0.5, -1, -13, 1, 1, 10, 0xD0D4D8, "metal")], holdl=[(-2, -4, -4, 1, 9, 8, 0xA02020, "metal"), (-2.4, -1, -1, 1, 3, 2, 0xD8B040, "metal")])   # 101 扈從：小騎士、紅羽飾
b.paint(lambda P_: [P_.px("head", 0, "front", x, 3, 0x050506) for x in range(7)]).a("plume", (0, -9, 1), [(0, -5, -2, 0, 8, 8, 0xD02020, "strands"), (-0.5, -4, -1, 1, 4, 5, 0xB01818, "hair")], "hair", (-0.2, 0, 0), parent="head")
reg(101, b, s=0.95)
b = human(0xD8C0B0, 0x18181C, 0x18181C, 0x0A0A0A, head=False, coat="long", collar=0xE8E4DC, tie=0x6A1014, neck=2, leg=13, torso=13, arm=14, hold=[(-0.5, -1, -14, 1, 1, 18, 0x3A3A3E, "metal"), (-0.5, 0, -14, 1, 2, 1, 0x3A3A3E, "metal"), (-0.6, -1.1, -14, 1.2, 1.2, 5, 0x7A1014, "gel")])   # 102 無頭獵手：黑條紋西裝、染血撬棍
reg(102, b.paint(stripe("body", 0, S4, 0x4A4A52, 2)).paint(stripe("leg_r", 0, S4, 0x4A4A52, 2)).paint(stripe("leg_l", 0, S4, 0x4A4A52, 2)).paint(lambda P_: [P_.px("body", 1, s, x, y, 0x8A1418) for s in ("top", "front") for x in range(3) for y in range(2)]))
b = human(0x5A2414, 0x141418, 0x141418, 0x0A0A0C, eyes="none", mouth="none", coat="dress", coatc=0x141418, apron=0xF0EEE8, collar=0xF0EEE8, hw=6, hh=6, hd=8, sm="smooth", glove=0xF0EEE8, thin=True, arm=14)   # 111 管家：黑裙白圍裙、螞蟻頭
b.add("head", (-3.5, -5, -4.5, 2, 3, 3, 0x0A0A0C, "gel"), (1.5, -5, -4.5, 2, 3, 3, 0x0A0A0C, "gel"), (-3, -7.5, 0, 6, 2, 3, 0xF0EEE8, "cloth"))
for s, q in SIDES:
    b.a(f"ant_{q}", (s * 1.2, -6, -3), [(-0.5, -5, -0.5, 1, 5, 1, 0x3A180C, "smooth")], "twitch", (-0.4, 0, s * 0.35), parent="head").a(f"ant2_{q}", (0, -5, 0), [(-0.5, -0.5, -5, 1, 1, 5, 0x3A180C, "smooth")], None, (0.3, 0, 0), parent=f"ant_{q}").a(f"man_{q}", (s * 1.5, -1, -4), [(-0.5, 0, -3, 1, 1, 3, 0x2A1008, "smooth")], "jaw", (0.3, s * 0.4, 0), parent="head", amp=0.4)
reg(111, b)

b = Body().a("stick", (0, 24, 0), [(-1, -38, -1, 2, 38, 2, 0x0A0A0C, "wood")], "sway")                   # 114 洛特卡：巨大的黑火柴棒、圓黑頭、白眼
b.a("head", (0, -36, 0), ball(0, -4, 0, 5, 0x0E0E12, "smooth"), "twitch", parent="stick").paint(face("head", 2, "glow", 0xF8F8FF, "none", y=2))
for s, q in SIDES:
    b.a(f"arm_{q}", (s, -24, 0), [(-0.5, 0, -0.5, 1, 14, 1, 0x0A0A0C, "wood")], "arm", (0, 0, -s * 0.4), parent="stick")
reg(114, b, s=1.1, w=0.6)

b = human(0xC8B8A8, 0xE4E8EA, 0xD0D8DC, 0x2A2A2C, eyes="pit", eyec=0xF0F0E0, mouth="none", coat="long", coatc=0xE4E8EA, hat="hood", hatc=0xD0D8DC, glove=0x60B8C0, hold=[(-0.5, -1, -4, 1, 1, 6, 0xB8BCC0, "metal"), (-0.5, -1, -9, 1, 1, 5, 0xE0E4E8, "metal"), (-1, -1.5, -5, 2, 2, 2, 0x8A8E94, "metal")])   # 116 牙醫：兜帽、口罩、電鑽
b.add("head", (-3.6, -3.4, -3.9, 7.2, 3.4, 1, 0x80C8D0, "cloth"), (-2, -6.8, -4.4, 4, 2, 1, 0xD8E0E4, "metal"))
b.paint(stains(["skirt", "body", "fore_r"], 0x8A1818, 7, 2)).paint(px("head", 7, "front", [(1, 0), (2, 0)], 0xFFF8D0, True))
reg(116, b)
b = robot(0x5E6650, 0x464C3E, 8, 7, 8, torso=16, width=14, leg=10, arm=14, face_=lambda P_: [P_.px("head", 0, "front", x, 3, 0xFF3018, True) for x in range(1, 7)])   # 120 殺戮機器：四〇年代的方塊機器人，手臂是槍管
b.drop("fore_")
for s, q in SIDES:
    b.add(f"arm_{q}", (-3, 5, -3, 6, 5, 6, 0x464C3E, "metal")).a(f"gun_{q}", (0, 8, -2), [(-2, -2, -9, 1, 1, 9, 0x26282A, "metal"), (1, -2, -9, 1, 1, 9, 0x26282A, "metal"), (-2, 1, -9, 1, 1, 9, 0x26282A, "metal"), (1, 1, -9, 1, 1, 9, 0x26282A, "metal")], parent=f"arm_{q}")
b.paint(lambda P_: [P_.rect("body", 0, "front", 3, 3, 8, 5, 0x2E3228)] + [P_.px("body", 0, "front", x, 5, 0xF0A030, True) for x in (4, 6, 8)] + [P_.px("body", 0, "front", x, 11, 0x2A2E24) for x in range(3, 11)]).paint(stains(["body", "leg_r", "leg_l"], 0x6A3A1C, 8, 2))
reg(120, b, s=1.1, w=1.0)
b = human(0x2E2622, 0xE8E6E0, 0x1E1E24, 0x0E0E10, eyes="none", mouth="none", tie=0x101014, glove=0x2E2622, hw=6, hh=7, hd=6, sm="hair", leg=15, torso=13, arm=14)   # 131 看門人：黑山羊頭、捲起袖子的白襯衫、黑領帶、多的眼睛
b.add("head", (-2, -4, -8, 4, 4, 5, 0x2E2622, "hair"), (-0.5, 0, -6, 1, 4, 1, 0x4A3E36, "hair"), (-5, -6, 0, 2, 1, 2, 0x2E2622, "hair"), (3, -6, 0, 2, 1, 2, 0x2E2622, "hair"))
for s, q in SIDES:
    b.a(f"horn_{q}", (s * 2, -7, 0), [(-1, -4, -1, 2, 4, 2, 0x5A5046, "wood")], None, (-0.6, 0, s * 0.3), parent="head").a(f"horn2_{q}", (0, -4, 0), [(-0.7, -5, -0.7, 1.4, 5, 1.4, 0x5A5046, "wood")], None, (-0.9, 0, 0), parent=f"horn_{q}")
b.paint(lambda P_: [P_.px("head", 0, "front", x, y, 0xF0D040, True) for x, y in ((0, 2), (5, 2), (1, 4), (4, 4), (2, 1), (3, 1))]).paint(lambda P_: [P_.px(f"fore_{q}", 0, s, x, y, 0x2E2622) for q in "rl" for s in S4 for x in range(3) for y in range(1, 8)])
reg(131, b, s=1.1)
b = human(0xC8A890, 0xE0E4EC, 0x2A3040, 0x141416, eyes="none", mouth="none", tie=0x3050A0, hw=11, hh=9, hd=9, sm="smooth", tilt=0.28)   # 132 電視腦袋
b.parts[1]["cubes"][0].update(c=0x4A3A2C, p="wood")
b.add("head", (-0.5, -14, 0, 1, 5, 1, 0x8A8E94, "metal")).a("wire", (0, -9, 0), [(-0.5, -6, -0.5, 1, 6, 1, 0x8A8E94, "metal")], None, (0, 0, 0.7), parent="head")


def tv(P_):
    for y in range(1, 8):
        for x in range(1, 9):
            v = P_.rnd.randrange(90, 235)
            P_.px("head", 0, "front", x, y, v << 16 | v << 8 | min(255, v + 15), True)
    for x, y in ((9, 2), (9, 4)):
        P_.px("head", 0, "front", x, y, 0xD8B040)


reg(132, b.paint(tv))
b = human(0xD0C0B0, 0x3A4A3C, 0x2C3830, 0x1A1410, eyes="closed", mouth="line", leg=20, torso=15, arm=19, thin=True, coat="long", coatc=0x34443A, hat="cap", hatc=0x2C3830, holdl=BAG, hold=[(-2, -1, -5, 4, 1, 6, 0xF0E8D4, "smooth")])   # 133 信使：很高很瘦、一袋信
reg(133, b.paint(px("item_r", 0, "top", [(1, 2), (2, 2)], 0xB02020)), s=1.05)
b = human(0xC89868, 0x1C2A54, 0x1C2A54, 0x0E0E12, eyes="none", mouth="none", hat="bell", hatc=0x1C2A54, button=0xE0B030, collar=0xE0B030, glove=0xF4F4F0, sm="wood", hold=BAG)   # 135 行李員：深藍制服、金釦、木面具臉
reg(135, b.paint(lambda P_: [P_.px("head", 0, "front", x, y, 0x2A1408) for x, y in ((1, 3), (2, 3), (4, 3), (5, 3), (2, 6), (3, 6), (4, 6), (3, 4), (3, 5))]).paint(stripe("leg_r", 0, ("west",), 0xE0B030, 3)).paint(stripe("leg_l", 0, ("east",), 0xE0B030, 3)))
b = human(0xE0D0C0, 0x24242C, 0x24242C, 0x0A0A0C, eyes="closed", mouth="smile", hat="top", coat="long", collar=0xF0ECE4, tie=0xA02030, leg=15, torso=13, arm=14, hair="short", hairc=0x1A1614, holdl=[(-2.5, -5, -5, 2, 6, 5, 0x8A4A1C, "wood"), (-2.5, -4, -1, 2, 4, 5, 0x8A4A1C, "wood"), (-2, -3, 3, 1, 1, 9, 0x1A1210, "wood")], hold=[(-0.5, -1, -13, 1, 1, 15, 0xC8A068, "wood")])   # 137 音樂家：細條紋西裝、高帽、小提琴
reg(137, b.paint(stripe("body", 0, S4, 0x5A5A68, 2)).paint(stripe("leg_r", 0, S4, 0x5A5A68, 2)).paint(stripe("leg_l", 0, S4, 0x5A5A68, 2)))
b = human(0xF0E4DC, 0xF4F0EA, 0xF0E4DC, 0xF4F0EA, hair="long", hairc=0xE8D080, eyec=0x4878A8, mouth="smile", mc=0xC87878, coat="dress", coatc=0xF4F0EA, thin=True, belt=0xE0D8C8)   # 140 Blanche：金長髮、白裙、藍寶石墜子
b.add("body", (-0.5, -10.5, -2.2, 1, 2, 1, 0x2050E0, "glow"))
reg(140, b)
b = human(0xD02020, 0x2860C8, 0x3A4A6A, 0x2A2A20, eyes="none", mouth="none", coat="long", coatc=0x2860C8, hat="hood", hatc=0x2860C8, button=0xF0D040, glove=0x1A1A1A)   # 144 偽皈依者：藍雨衣配紅面具是最兇的
reg(144, b.paint(lambda P_: [P_.px("head", 0, "front", x, y, 0x100404) for x, y in ((1, 3), (2, 3), (4, 3), (5, 3), (1, 6), (2, 5), (3, 5), (4, 5), (5, 6))]).paint(px("fore_r", 1, "front", [(0, 1), (1, 2), (2, 0)], 0xFF3030, True)))
b = human(0x0A0A0C, 0x3A3E44, 0x24262C, 0x141416, eyes="slit", eyec=0xD8D8D0, mouth="none", hat="hood", hatc=0x3A3E44, hunch=0.12)   # 150 潛行者：帽兜裡只有一片黑
reg(150, b)
b = human(0xC8A890, 0xE8E4D8, 0xE8E4D8, 0x1A1A1A, eyes="none", mouth="none", hat="cap", hatc=0x8A2020, button=0x8A2020, belt=0x3A2418, hold=[(-0.5, -1, -4, 1, 1, 6, 0xB07840, "wood"), (-1, -1.5, -16, 2, 2, 12, 0xC89050, "wood")], glove=0xC8A890)   # 157 跑壘手：老式棒球衣、臉是糊的
reg(157, b.paint(stripe("body", 0, S4, 0x9A9A9A, 3)).paint(lambda P_: [P_.px("head", 0, "front", x, y, 0xB89880 if (x + y) % 3 else 0xA88870) for x in range(7) for y in range(3, 7)]).paint(lambda P_: [P_.px(f"shin_{q}", 0, s, x, y, 0x8A2020) for q in "rl" for s in S4 for x in range(4) for y in range(1, 5)]))
b = human(0xE0B494, 0x2050C0, 0x2050C0, 0xD02020, eyes="human", mouth="smile", hair="short", hairc=0x2A1C14, torso=13, width=10, belt=0xF0D030, glove=0xD02020, coat="cloak", coatc=0xD02020)   # 160 超級英雄
b.paint(lambda P_: [P_.px("head", 0, "front", x, 2, 0xD02020) for x in (0, 3, 6)] + [P_.px("head", 0, "front", x, 4, 0xD02020) for x in range(7)]).paint(lambda P_: [P_.px("body", 0, "front", x, y, 0xF0D030) for x, y in ((4, 2), (5, 2), (4, 3), (5, 3), (2, 4), (3, 4), (4, 4), (5, 4), (6, 4), (7, 4), (3, 5), (4, 5), (5, 5), (6, 5), (3, 6), (6, 6))])
b.parts = [p for p in b.parts if p["name"] != "skirt"]
b.a("cape", (0, 0.5, 2.3), [(-6, 0, 0, 12, 20, 1, 0xD02020, "cloth")], "sway", (0.2, 0, 0))
reg(160, b, s=1.05)
b = human(0x0E0C10, 0x3A1420, 0x1A1A20, 0x0A0A0C, eyes="glow", eyec=0xFF3028, mouth="grin", hair="shaggy", hairc=0x0A080A, collar=0xE8E4E0, tie=0xC03040, coat="short", coatc=0x3A1420, hold=[(-0.5, -1, -4, 1, 1, 6, 0x2A2A2C, "smooth"), (-1, -1.5, -7, 2, 2, 3, 0xA0A4A8, "metal")])   # 185 喜劇演員：黑臉、亂髮、紅眼、麥克風
reg(185, b)
b = human(0x6A3418, 0x18181C, 0x20283A, 0x101010, eyes="none", mouth="none", hw=7, hh=6, hd=7, sm="gel", m="leather", collar=0x8A8E94)   # 186 搖滾明星：蟑螂，拿電吉他
b.add("head", (-3.8, -5, -4, 3, 2, 2, 0x101010, "gel"), (0.8, -5, -4, 3, 2, 2, 0x101010, "gel"), (-1, -5, -4, 2, 1, 1, 0x101010, "gel"), (-1, -9, -2, 2, 4, 7, 0xE02878, "hair"))
for s, q in SIDES:
    b.a(f"ant_{q}", (s * 2, -6, -2), [(-0.5, -12, 0, 1, 12, 0, 0x3A1C0C, "smooth")], "hair", (-0.4, 0, s * 0.4), parent="head", i=1)
    b.a(f"mid_{q}", (s * 4, -5, -1), [(0 if s > 0 else -6, -0.5, -0.5, 6, 1, 1, 0x5A2C14, "gel"), (5 if s > 0 else -6, 0, -0.5, 1, 5, 1, 0x5A2C14, "gel")], "flail", (0, s * 0.3, 0), parent="body", i=2)
b.a("guitar", (1, -4, -4.5), [(-5, -3, -1, 6, 6, 1, 0xD02028, "gel"), (-6.5, -4, -1, 3, 3, 1, 0xD02028, "gel"), (-6.5, 2, -1, 3, 3, 1, 0xD02028, "gel"), (1, -0.7, -1.2, 12, 1.4, 1, 0x2A1810, "wood"), (12, -1.5, -1.2, 3, 3, 1, 0x101010, "smooth")], "sway", (0, 0, -0.35), parent="body")
reg(186, b)
b = human(0x9A9CA0, 0x6A6C72, 0x54565C, 0x3A3C40, eyes="glow", eyec=0xB02828, mouth="line", mc=0x5A5C60, hair="short", hairc=0x4A4C50, belt=0x3A3230)   # 187 僕從：灰皮膚、微弱紅眼
reg(187, b, s=0.97)
b = human(0xD0C4B8, 0x141416, 0x141416, 0x0A0A0A, eyes="none", mouth="line", hat="fedora", hatc=0x121214, coat="long", collar=0xE8E8E4, tie=0x0A0A0A, leg=13, torso=13, arm=13)   # 190 黑衣人
b.add("head", (-3.2, -5.4, -4, 6.4, 1.8, 1, 0x060608, "gel"))
reg(190, b)
b = human(0xE8D4C8, 0xE8D4C8, 0x3A3438, 0x2A2420, hair="shaggy", hairc=0x120E10, mouth="line", m="smooth", belt=0x5A4030, eyec=0x3A5A78, thin=True)   # 196 殘垣子裔：裸上身、左邊的燒傷疤
b.paint(lambda P_: [P_.px("head", 0, "front", x, y, 0xA8564C) for x, y in ((5, 5), (6, 5), (6, 4), (5, 6), (6, 6))] + [P_.px("body", 0, "front", x, y, 0xA8564C) for x in (5, 6, 7) for y in range(1, 9) if (x * 3 + y * 5) % 7 < 5])
reg(196, b, s=0.92)
b = human(0xE0B030, 0x20243A, 0x20243A, 0x0A0A0C, head=False, neck=2, collar=0xF0F0EC, tie=0xE0B030, coat="short", glove=0xF0F0EC, hold=[(-0.5, -1, -3, 1, 1, 5, 0x141414, "wood")])   # 197 爵士腦：頭是一支小號
b.a("horn", (0, -14, 0), [(-1, -6, -1, 2, 6, 2, 0xE0B030, "gel"), (-1, -7, -5, 2, 2, 9, 0xE0B030, "gel"), (-1, -3, -4, 2, 2, 7, 0xE0B030, "gel"), (-2, -8, -7, 4, 4, 2, 0xE0B030, "gel"), (-3, -9, -8, 6, 6, 1, 0xF0C848, "gel"), (-0.5, -9, -1, 1, 2, 1, 0xF8E8A0, "gel"), (-0.5, -9, 1, 1, 2, 1, 0xF8E8A0, "gel"), (-0.5, -7, 4, 1, 1, 4, 0xC89820, "gel")], "twitch", (0, 0, 0.08), parent="body", face=False).paint(lambda P_: [P_.px("horn", 4, "front", x, y, 0x2A1C08) for x in range(1, 5) for y in range(1, 5)])
reg(197, b)

b = Body().a("body", (0, 14, 0), [(-4, -5, -3, 8, 10, 7, 0xE05070, "carpet"), (-3, -4, -3.6, 6, 8, 1, 0xF4B8C0, "carpet")], "breathe")   # 198 毛絨恐龍：粉紅色填充玩具
b.a("head", (0, 9, -1), [(-4, -7, -4, 8, 7, 7, 0xE05070, "carpet"), (-3, -4, -7, 6, 4, 4, 0xE86A84, "carpet")], "head").paint(lambda P_: [P_.rect("head", 0, "front", x, 1, 2, 2, 0x101010) for x in (1, 5)] + [P_.px("head", 0, "front", x, 1, 0xF8F8F8) for x in (1, 5)] + [P_.px("head", 1, "front", x, 2, 0x8A2038) for x in range(1, 5)])
b.a("t1", (0, 16, 3), [(-2, -2, 0, 4, 4, 6, 0xE05070, "carpet")], "tail").a("t2", (0, 0, 5.5), [(-1, -1, 0, 2, 3, 5, 0xE05070, "carpet")], "tail", parent="t1")
b.add("head", *[(-0.5, -8.5, z, 1, 2, 2, 0xF8D048, "carpet") for z in (-3, 0)]).add("body", *[(-0.5, y, 3.8, 1, 2, 2, 0xF8D048, "carpet") for y in (-4, -1, 2)])
for k, (s, q) in enumerate(SIDES):
    b.a(f"leg_{q}", (s * 2.5, 18.5, 0), [(-1.5, 0, -2, 3, 5.5, 4, 0xE05070, "carpet"), (-1.5, 4, -3, 3, 2, 2, 0xF4B8C0, "carpet")], "leg", ph=k).a(f"arm_{q}", (s * 4, 11, -2), [(-1, -1, -1, 2, 5, 2, 0xE05070, "carpet")], "arm", (-0.8, 0, -s * 0.2), ph=1 - k)
reg(198, b, s=0.8)
b = human(0xF4D050, 0x60B0D8, 0x4A5A8A, 0xF0F0F0, hair="bun", hairc=0xD83020, mouth="smile", apron=0xF4F0E8, glove=0xE04848, eyec=0x308040)   # 199 遊戲玩家：紅馬尾、黃皮膚、圍裙、隔熱手套
b.a("pony", (0, -9, 3.5), [(-1.5, 0, 0, 3, 10, 3, 0xD83020, "hair")], "hair", (0.5, 0, 0), parent="head")
reg(199, b.paint(dots("body", 1, ("front",), 0xE04848, 3)))
b = human(0xE8D8B0, 0xC8A070, 0x6A8AB0, 0x8A5A34, eyes="dot", mouth="smile", mc=0x6A3020, m="carpet", sm="carpet", glove=0xB08048, leg=9, torso=10, arm=10, hw=9, hh=8, hd=8, button=0xD04040)   # 200 我的朋友：泡棉、鈕釦、木頭、棉花做的偶
b.paint(lambda P_: [(P_.rect("head", 0, "front", x, 2, 2, 2, c), P_.px("head", 0, "front", x, 2, 0x202020)) for x, c in ((1, 0x3060B0), (6, 0xC03030))]).add("head", (-2, -10, -2, 4, 3, 4, 0xF8F8F4, "hair"))
for q in "rl":
    b.paint(lambda P_, q=q: [P_.px(f"fore_{q}", 0, s, x, y, 0xA87848) for s in S4 for x in range(3) for y in range(4) if (x + y) % 2])
reg(200, b, s=0.72)

b = human(0x7A1C18, 0x7A1C18, 0x3A1010, 0x1A0808, eyes="glow", eyec=0xFFB030, mouth="teeth", torso=15, width=13, arm=16, leg=13, m="skin", sm="skin", belt=0x2A1A14, hw=6, hh=7, hd=6, hold=[(-0.5, -1, -16, 1, 1, 30, 0x18141E, "gel"), (-2.5, -1, -17, 5, 1, 1, 0x18141E, "gel"), (-2.5, -1, -24, 1, 1, 7, 0x2A2034, "gel"), (1.5, -1, -24, 1, 1, 7, 0x2A2034, "gel")])   # 202 雙叉矛魔使：兩顆光頭、黑曜石雙叉矛
h0 = next(p for p in b.parts if p["name"] == "head")
h0["pivot"][0] = -3.6
b.a("head2", (3.6, -15.8, -0.3), [(-3, -7, -3, 6, 7, 6, 0x7A1C18, "skin")], "twitch", (0, -0.2, 0.15), parent="body").paint(face("head2", 0, "glow", 0xFFB030, "teeth"))
reg(202, claws(b, 0x1A0A0A, 2), s=1.25)
b = human(0xD8B8A0, 0x7A8A6A, 0x4A5060, hair="short", hairc=0x3A2A20, eyes="wide", eyec=0x101010, mouth="grin", arm=14, tilt=0.35)   # 204 鬼伴：像你的朋友，但哪裡不對
reg(204, b)
b = human(0xD8C8BC, 0x141418, 0x1C1E26, 0x0A0A0C, hat="hood", hatc=0x141418, eyec=0x202028, mouth="line")   # 210 內鬼：黑帽 T 的人
reg(210, b)
b = human(0xB07838, 0xA06C30, 0x8A5C28, 0x6A4420, eyes="glow", eyec=0xFFE080, mouth="smile", mc=0x5A3818, m="metal", sm="metal", leg=5, torso=7, arm=8, width=6, thin=True, hw=7, hh=7, hd=6, hat="cap", hatc=0xE0B040, belt=0x5A3818, hold=[(-0.5, -1, -7, 1, 1, 9, 0x6A4A28, "wood"), (-1.5, -2, -9, 3, 3, 2, 0x8A8E94, "metal")])   # 215 青銅建造者：二十公分高
b.a("key", (0, -4, 1.8), [(-0.5, -0.5, 0, 1, 1, 2, 0xE0B040, "metal"), (-2, -1.5, 2, 4, 3, 1, 0xE0B040, "metal")], "spin", parent="body")
reg(215, b, s=0.42)
b = robot(0x30343A, 0x1E2126, 7, 8, 8, torso=13, width=9, thin=False, face_=face("head", 0, "hollow", mouth="teeth"))   # 222 噬靈人：顱骨似的機器，胸口紅光
b.parts[1]["cubes"][0].update(c=0xC8C4B8)
b.paint(lambda P_: [P_.px("body", 0, "front", x, y, 0xFF2018, True) for x in range(9) for y in range(13) if math.hypot(x - 4, y - 4) < 2.4]).paint(stripe("body", 0, S4, 0x101214, 3, False)).paint(px("head", 0, "front", [(1, 3), (5, 3)], 0xFF2018, True))
b.paint(lambda P_: [P_.px("body", 0, "front", x, y, 0xFF5030 if math.hypot(x - 4, y - 4) < 1.2 else 0xE01810, True) for x in range(9) for y in range(13) if math.hypot(x - 4, y - 4) < 2.4])
reg(222, claws(b, 0x8A8E94, 3), s=1.15)
b = human(0x141210, 0x3A3444, 0x2A2630, 0x14100E, eyes="slit", eyec=0xE0C060, mouth="none", hat="hood", hatc=0x4A3E5A, coat="cloak", coatc=0x4A3E5A, belt=0x8A6A30, holdl=[(-1.5, 0, -2, 3, 1, 3, 0x2A2420, "metal"), (-1, 1, -1.5, 2, 3, 2, 0xF0C060, "glow"), (-1.5, 4, -2, 3, 1, 3, 0x2A2420, "metal")])   # 230 兜帽商人
b.a("pack", (0, -9, 3.5), [(-4, -2, 0, 8, 10, 4, 0x5A4430, "cloth"), (-5, 0, 1, 1, 4, 2, 0x50B0A0, "gel"), (4, 2, 1, 1, 4, 2, 0xB05080, "gel")], parent="body")
reg(230, b)
b = human(0x4A5048, 0x6A5038, 0x3A3630, 0x1A1614, eyes="none", mouth="none", hw=8, hh=8, hd=8, torso=14, width=14, arm=15, leg=11, m="hair", sm="leather", coat="long", coatc=0x6A5038, collar=0x8A6E4C, hat="cap", hatc=0x3A3A34, glove=0x2A2420)   # 231 搬運工：防毒面具、毛皮大衣
b.add("head", (-3.4, -5.6, -4.8, 3, 3, 1, 0xC8D0A0, "gel"), (0.4, -5.6, -4.8, 3, 3, 1, 0xC8D0A0, "gel"), (-1.5, -2.6, -7, 3, 3, 3, 0x2A2C28, "metal"), (-4.6, -2.4, -5, 2, 2, 2, 0x2A2C28, "metal"))
b.a("crate", (0, -9, 3), [(-7, -7, 0, 14, 13, 9, 0x9A7444, "wood")], parent="body")
reg(231, b, s=1.15, w=0.95)
b = human(0x7A9088, 0xC8B030, 0x3A4448, 0x101214, eyes="pit", eyec=0xD0F0E8, mouth="open", hat="hood", hatc=0xC8B030, coat="long", coatc=0xC8B030, glove=0x7A9088, hunch=0.2)   # 232 水鬼：褪色黃雨衣、黑雨靴
b.paint(lambda P_: [P_.px(f"shin_{q}", 0, s, x, y, 0x101214) for q in "rl" for s in S4 for x in range(4) for y in range(6)])
for i, x in enumerate((-2.5, 0, 2.5)):
    b.a(f"weed{i}", (x, -6, -3.7), [(-1, 0, 0, 2, 9, 0, 0x2A4A34, "strands")], "hair", parent="head", i=i)
reg(232, b.paint(stains(["skirt", "body"], 0x8A8038, 8, 2)))
b = human(0xE0C0A8, 0x8A6A4A, 0x3A4A5A, hair="short", hairc=0x6A4A2C, mouth="smile", eyec=0x4A6A4A)       # 234 無謂敵意：看起來就是普通人
reg(234, b)

b = Body().a("core", (0, 0, 0), [(-8, -14, -8, 16, 14, 16, 0x5A2434, "skin"), (-7, -20, -5, 14, 7, 15, 0x6A2C3E, "skin"), (-5, -24, 0, 10, 5, 12, 0x5A2434, "skin")], "breathe", amp=2)   # 299 克拉肯：一直睡著，露出一大團觸手
for s, q in SIDES:
    b.a(f"eye_{q}", (s * 8, -6, -4), [(-1, -2, -2, 2, 4, 4, 0xC8A040, "gel"), (-1.2, -0.6, -2.2, 2.4, 1.2, 4.4, 0x3A1420, "smooth")], None, parent="core")
b.paint(dots("core", 1, S6, 0xA04A60, 4)).paint(dots("core", 0, S4, 0xA04A60, 4))
for i in range(8):
    a = i * P / 4 + 0.2
    b.a(f"ten{i}", (math.cos(a) * 6, -2, math.sin(a) * 6), [(-2.5, -1, -2.5, 5, 13, 5, 0x5A2434, "skin")], "sway", (math.sin(a) * 1.15, 0, -math.cos(a) * 1.15), i=i)
    b.a(f"mid{i}", (0, 11.5, 0), [(-2, 0, -2, 4, 12, 4, 0x6A2C3E, "skin")], "sway", (-math.sin(a) * 0.5, 0, math.cos(a) * 0.5), parent=f"ten{i}", i=i + 1)
    b.a(f"tip{i}", (0, 11.5, 0), [(-1, 0, -1, 2, 12, 2, 0xA04A60, "skin")], "sway", (-math.sin(a) * 1.5, 0, math.cos(a) * 1.5), parent=f"mid{i}", i=i + 2)
    b.paint(dots(f"mid{i}", 0, S4, 0xD88A98, 3))
reg(299, b, s=5.5, w=0.9)

b = human(0x9A968C, 0xF0EEE8, 0xE4E2DC, 0x6A6A66, eyes="human", mouth="none", hat="gnome", hatc=0xE8B830, sm="stone", leg=5, torso=8, arm=8, hw=8, hh=7, hd=7, belt=0xE8B830, hold=[(-0.5, -1, -7, 1, 1, 9, 0x8A8E94, "metal"), (-1.5, -1, -9, 3, 1, 2, 0x8A8E94, "metal")])   # 332 技工：石皮膚、白衣、金帽的花園地精
b.add("head", (-3, -2, -4.5, 6, 6, 1, 0xF4F2EC, "hair"), (-1, -3.5, -4.8, 2, 2, 2, 0xA8A49A, "stone"))
reg(332, b, s=0.7)
b = human(0xB8BCC4, 0xD8D4CC, 0x4A4458, 0x2A2630, eyes="none", mouth="none", coat="robe", coatc=0x4A4458, sm="metal", hw=8, hh=8, hd=8, glove=0xE8E0D8)   # 346 月兔：帶長吻的金屬頭盔、大披肩、及地長裙
b.add("head", (-2, -4, -8, 4, 3.5, 4, 0xA0A4AC, "metal"), (-4.2, -6.5, -4.4, 3.4, 2, 1, 0x1A1C28, "gel"), (0.8, -6.5, -4.4, 3.4, 2, 1, 0x1A1C28, "gel")).add("body", (-6, -12.5, -3, 12, 7, 6.5, 0xB85A4A, "carpet"), (-3, -6, -3.4, 6, 6, 1, 0xB85A4A, "strands"))
for s, q in SIDES:
    b.a(f"ear_{q}", (s * 2, -7.5, 1), [(-1, -10, -0.5, 2, 10, 1, 0xB8BCC4, "metal")], "sway", (-0.15, 0, s * 0.15), parent="head")
reg(346, b)
b = human(0xFFF4D8, 0xF8E8B8, 0xF0DCA0, 0xF8E8B8, eyes="glow", eyec=0xFFFFFF, mouth="none", coat="robe", coatc=0xF8E8B8, leg=18, torso=15, arm=17, holdl=BOOK, hair="long", hairc=0xFFFCE8)   # 440 歷史學家：九呎高的發光男人
reg(440, b.paint(glowall(0.8)), s=1.35)
b = human(0xDCB496, 0x88C0E8, 0x18181C, 0x101012, hair="short", hairc=0x3A2A20, hat="cap", hatc=0x3A6AA8, mouth="line")   # 467 職員：帽子、淺藍 T 恤、黑褲
reg(467, b.paint(lambda P_: [P_.px(f"fore_{q}", 0, s, x, y, 0xDCB496) for q in "rl" for s in S4 for x in range(3) for y in range(8)] + [P_.rect("body", 0, "front", 5, 2, 2, 2, 0xF4F4F4)]))
b = human(0x9A8468, 0x7A6448, 0x5A4A36, 0x3A3024, eyes="none", mouth="none", sm="hair", m="hair", coat="cloak", coatc=0x8A6A9A, thin=True, leg=16, torso=13, arm=15, hw=7, hh=7, hd=7)   # 471 羽蛻之士：蛾人、羽狀觸角、白毛領、拼布斗篷
b.add("head", (-4, -5.5, -4, 3, 4, 3, 0x1A1420, "gel"), (1, -5.5, -4, 3, 4, 3, 0x1A1420, "gel")).add("body", (-6, -13.5, -4, 12, 5, 8, 0xF8F4EC, "hair"))
for s, q in SIDES:
    b.a(f"ant_{q}", (s * 1.5, -7, -2), [(-0.5, -8, 0, 1, 8, 0, 0xC8B090, "smooth"), (-2.5, -9, 0, 5, 8, 0, 0xD8C4A0, "strands")], "hair", (-0.3, 0, s * 0.5), parent="head", i=1)
    b.a(f"wing_{q}", (s * 3, -11, 3.6), [(-9 if s < 0 else 0, 0, 0, 9, 18, 0, 0xB89A78, "wing")], "sway", (0.08, s * -0.3, 0), parent="body")
b.paint(lambda P_: [P_.rect("skirt", 0, "back", x, y, 4, 4, (0xA05A6A, 0x5A7AA0, 0xC8A050, 0x6A8A5A)[(x // 4 + y // 4) % 4]) for x in range(0, 9, 4) for y in range(0, 24, 4) if (x + y) % 8 == 0])
reg(471, b, w=0.8)
b = human(0x9A9C9E, 0x8A8C8E, 0x7E8082, 0x6A6C6E, eyes="none", mouth="line", mc=0x5A5C5E, sm="stone", m="stone", coat="robe", coatc=0x8A8C8E, hat="hood", hatc=0x8A8C8E, leg=16, torso=14, arm=15,
          hold=[(-0.5, -1, -3, 1, 1, 7, 0x3A2A1A, "wood"), (-3, -1, -4, 6, 1, 1, 0xC8A848, "metal"), (-1.5, -1, -26, 3, 1, 22, 0xC0C4C8, "metal")], holdl=[(-0.5, -1, -0.5, 1, 6, 1, 0xC8A848, "metal"), (-5, 4, -0.5, 10, 1, 1, 0xC8A848, "metal"), (-6, 9, -1.5, 3, 1, 3, 0xC8A848, "metal"), (3, 9, -1.5, 3, 1, 3, 0xC8A848, "metal"), (-5, 5, 0, 1, 4, 0, 0xC8A848, "smooth"), (4, 5, 0, 1, 4, 0, 0xC8A848, "smooth")])   # 740 判官：灰石長袍、蒙眼、天秤、巨劍
b.add("head", (-3.7, -5.6, -3.8, 7.4, 2, 7.6, 0xE8E4D8, "cloth"))
reg(740, b, s=1.35)
b = human(0xD89890, 0xF0ECE4, 0x3A3A40, 0x1A1414, eyes="dot", mouth="none", torso=13, width=14, arm=13, leg=10, hw=9, hh=8, hd=8, hat="chef", hatc=0xF4F2EC, apron=0xE8E4DC, coat="short", coatc=0xF0ECE4, button=0x2A2A2A, hold=[(-0.5, -1, -2, 1, 1, 5, 0x3A2418, "wood"), (-0.5, -4, -10, 1, 5, 8, 0xC0C4C8, "metal")])   # 800 廚師：豬頭、染血白衣、切肉刀
b.add("head", (-2.5, -4, -6, 5, 4, 3, 0xE0A8A0, "skin"), (-5.5, -8, -1, 3, 3, 1, 0xD08880, "skin"), (2.5, -8, -1, 3, 3, 1, 0xD08880, "skin"), (-3, -1, -6, 1, 2, 1, 0xF0E8D0, "smooth"), (2, -1, -6, 1, 2, 1, 0xF0E8D0, "smooth"))
b.add("body", (-6, -9, -4, 12, 8, 3, 0xF0ECE4, "cloth")).paint(lambda P_: [P_.px("head", 3, "front", x, 1, 0x5A2828) for x in (1, 3)]).paint(stains(["body", "apron", "arm_r", "fore_r"], 0x9A1418, 14, 2)).paint(lambda P_: P_.blot("body", P_.n_("body") - 1, "front", 4, 0x9A1418))
reg(800, b, s=1.2, w=1.0)

b = beast(0x8A8478, 0x6E685E, L=19, W=8, H=8, leg=13, lw=2, head=(5, 5, 5), snout=(4, 4, 5), neck=7, nrot=0.6, ears="horse", tail=("horse", 10), mane=0xC8C4B8, eyes="hollow", foot=0x2A2622)   # 888 令人不安之騎師
b.a("rider", (0, -4, 2), [(-3.5, -12, -2, 7, 12, 4, 0x3A2A4A, "cloth")], "breathe", parent="chest").a("rhead", (0, -12.5, 0), [(-3, -7, -3, 6, 7, 6, 0xD8D0C4, "smooth")], "twitch", (0, 0, 0.3), parent="rider").paint(face("rhead", 0, "wide", 0x101010, "grin"))
b.add("rhead", (-3.4, -8.5, -3.4, 7, 3, 7, 0x8A2030, "cloth"), (-3, -6.5, -6, 6, 1, 3, 0x8A2030, "cloth"))
for s, q in SIDES:
    b.a(f"rleg_{q}", (s * 4, -1, 0), [(-1, 0, -1.5, 2, 9, 3, 0xE0DCD0, "cloth"), (-1.2, 7, -2.5, 2.4, 5, 4, 0x141012, "smooth")], None, (-0.35, 0, -s * 0.25), parent="rider").a(f"rarm_{q}", (s * 4, -10.5, 0), [(-1, 0, -1, 2, 10, 2, 0x3A2A4A, "cloth"), (-1, 9, -1, 2, 2, 2, 0xD8D0C4, "smooth")], None, (-0.95, 0, s * 0.25), parent="rider")
reg(888, b, w=1.0)
b = beast(0x0E0A0A, 0x080606, L=21, W=9, H=9, leg=15, lw=2, head=(5, 6, 6), snout=(4, 4, 5), neck=8, nrot=0.6, ears="horse", tail=("horse", 12), mane=0xFF7020, eyes="glow", eyec=0xFF7020, foot=0xFF7020)   # 900 九層之靈：無首騎士
b.a("rider", (0, -4.5, 2), [(-4.5, -14, -2.5, 9, 14, 5, 0x14100E, "metal"), (-5.5, -15, -3, 11, 4, 6, 0x1E1814, "metal"), (-2, -16, -2, 4, 2, 4, 0x4A0C0C, "flesh")], "breathe", parent="chest")
b.a("cape", (0, -13, 3), [(-6, 0, 0, 12, 22, 1, 0x3A0E0E, "cloth")], "sway", (0.35, 0, 0), parent="rider")
for i in range(3):
    b.a(f"fire{i}", (0, -16, 0), [(-2.5, -8 - i, 0, 5, 8 + i, 0, 0xFF8028, "strands")], "hair", (0, i * 1.05, 0), parent="rider", i=i)
for s, q in SIDES:
    b.a(f"rleg_{q}", (s * 5, -1, 0), [(-1.5, 0, -2, 3, 10, 4, 0x14100E, "metal"), (-1.7, 8, -3, 3.4, 5, 5, 0x0A0808, "metal")], None, (-0.35, 0, -s * 0.2), parent="rider")
b.a("arm_r", (-6, -12, 0), [(-1.5, -1, -1.5, 3, 11, 3, 0x1E1814, "metal")], "arm", (-1.2, 0, 0.3), parent="rider").a("blade", (0, 9, 0), [(-0.5, 0, -2, 1, 1, 5, 0x2A1A10, "wood"), (-0.5, -0.5, -22, 1, 2, 20, 0xB8BCC0, "metal")], None, (0.6, 0, 0), parent="arm_r")
b.a("arm_l", (6, -12, 0), [(-1.5, -1, -1.5, 3, 11, 3, 0x1E1814, "metal")], None, (-0.8, 0, -0.3), parent="rider").a("pumpkin", (0, 12, 0), ball(0, 0, 0, 3, 0xE87018, "gel"), None, (0.8, 0, 0), parent="arm_l").paint(px("pumpkin", 2, "front", [(1, 1), (3, 1), (1, 3), (2, 3), (3, 3)], 0xFFE060, True))
b.paint(lambda P_: [P_.glow.__setitem__((slice(y0, y0 + h), slice(x0, x0 + w)), P_.img[y0:y0 + h, x0:x0 + w]) for p in ("fire0", "fire1", "fire2", "mane", "tail") for i, s in ((0, "front"), (0, "back"), (0, "east"), (0, "west")) for x0, y0, w, h in [P_.at(p, i, s)] if w and h])
reg(900, b, s=1.15, w=1.1)

b = human(0x2A2226, 0x2A2226, 0x241C20, 0x1A1416, eyes="glow", eyec=0xFF4020, mouth="none", leg=12, torso=17, arm=21, thin=True, hunch=0.15, sm="skin", m="ribs")   # 987 Level 532 之神：坐著的瘦黑人影
b.drop("leg", "shin")
for s, q in SIDES:
    b.a(f"leg_{q}", (s * 3, 11, 0), [(-1.5, 0, -1.5, 3, 12, 3, 0x241C20, "skin")], None, (-1.5, -s * 0.25, 0)).a(f"shin_{q}", (0, 11, 0), [(-1, 0, -1, 2, 13, 2, 0x241C20, "skin"), (-1.5, 12, -3, 3, 1, 4, 0x1A1416, "skin")], None, (1.5, 0, 0), parent=f"leg_{q}")
b.a("seat", (0, 12, 1), [(-7, 0, -4, 14, 3, 10, 0x4A4640, "stone"), (-7, -22, 5, 14, 25, 2, 0x4A4640, "stone"), (-7, 3, -4, 2, 10, 10, 0x4A4640, "stone"), (5, 3, -4, 2, 10, 10, 0x4A4640, "stone")])
reg(987, claws(b, 0x0A0608, 3), s=2.2, w=0.8, static=True)

# ---------------- 層級頁裡的居民 ----------------
b = human(0xE0BCA0, 0x2A3A6A, 0x2A3A6A, 0xF0F0F0, eyes="none", mouth="none", hair="short", hairc=0x6A4428, button=0xF0F0F0, belt=0x1A2240)   # 9031 教練
b.paint(lambda P_: [P_.px(p, 0, s, x, y, 0xF4F4F4) for p, s in (("arm_r", "west"), ("fore_r", "west"), ("arm_l", "east"), ("fore_l", "east"), ("leg_r", "west"), ("shin_r", "west"), ("leg_l", "east"), ("shin_l", "east")) for x in (0, 2) for y in range(8)]).add("body", (-1, -8, -2.8, 2, 2, 1, 0xD8D8DC, "metal"))
reg(9031, b)
b = human(0xE0D8C4, 0x18161E, 0x18161E, eyes="hollow", mouth="teeth", coat="dress", coatc=0x201C28, hat="crown", hatc=0x9A7A30, hair="long", hairc=0x4A4640, leg=20, torso=14, arm=18, thin=True, m="cloth", sm="skin", belt=0x6A5A30)   # 9032 骷髏女皇
for i in range(6):
    a = i * P / 3
    b.a(f"tat{i}", (math.cos(a) * 5, 17, math.sin(a) * 4), [(-3, 0, 0, 6, 7, 0, 0x2A2434, "strands")], "hair", (0.1, -a + P / 2, 0), i=i)
reg(9032, claws(b, 0xD0C8B0, 3), s=1.3)
b = human(0xF0E4DC, 0xD8702C, 0xF0E4DC, coat="dress", coatc=0xD8702C, hair="long", hairc=0x14100E, eyec=0x3A2A20, mouth="line", thin=True, belt=0x8A3A10)   # 9132 貝麗
reg(9132, b)
b = human(0xE0B898, 0x2868D8, 0x2A2A34, 0x1A1A1A, hair="short", hairc=0x4A3020, mouth="smile", leg=23, torso=18, arm=25, thin=True)   # 9040 Pat：被拉長
reg(9040, b, s=0.95)
b = human(0xE8CCB8, 0x8AA0C0, 0x8AA0C0, 0xE8CCB8, hair="shaggy", hairc=0x5A4430, mouth="smile", button=0xF0F0F0, hold=[(-0.5, -1, -7, 1, 1, 9, 0xC89050, "wood"), (-1, -1.5, -9, 2, 2, 2, 0xC03030, "hair")], holdl=[(-1, -3, -5, 1, 7, 9, 0xD8B080, "wood")])   # 9057 畫家
reg(9057, b.paint(stains(["body", "fore_r", "leg_l"], 0xC04040, 3, 1)).paint(stains(["body", "fore_l", "leg_r"], 0xE0C040, 3, 1)).paint(lambda P_: [P_.rect("item_l", 0, "west", x, y, 2, 1, c) for x, y, c in ((1, 1, 0xE04040), (4, 2, 0x40A0E0), (6, 4, 0xF0D040), (2, 4, 0x50C060))]))
b = human(0x3060A8, 0xF0F0EC, 0xE4E4E0, 0xD8D8D4, eyes="none", mouth="none", coat="robe", coatc=0xF0F0EC, leg=18, torso=14, arm=17, sm="gel", glove=0xE8D8CC, hold=[(-0.5, -1, -13, 1, 1, 16, 0xC89050, "wood"), (-1.5, -1.5, -16, 3, 2, 3, 0x3060A8, "hair")])   # 9157 壁畫師：白紗、藍陶面具
b.add("head", (-4.5, -9.5, -3, 9, 2, 8, 0xF8F8F6, "cloth")).a("veil", (0, -9, 1), [(-5, 0, 3.4, 10, 22, 0, 0xF8F8F6, "peel"), (-5, 0, -2, 0, 18, 6, 0xF8F8F6, "peel"), (5, 0, -2, 0, 18, 6, 0xF8F8F6, "peel")], "hair", parent="head", i=1)
reg(9157, b.paint(lambda P_: [P_.px("head", 0, "front", x, y, 0xF0F0F0) for x, y in ((1, 3), (5, 3), (3, 1), (2, 6), (3, 6), (4, 6), (0, 1), (6, 1), (3, 4))]), s=1.05)
b = human(0xD8BCA0, 0xF0F0EC, 0x6A7A58, 0xF0F0F0, eyes="hollow", mouth="open", hat="cap", hatc=0xF0F0EC, thin=True, leg=16, torso=13, arm=17, width=6)   # 9061 球童：骨瘦如柴，背球袋
b.a("bag", (2, -11, 2), [(-2, -2, 0, 5, 15, 5, 0x3A6A3A, "cloth"), (-1, -7, 1, 1, 5, 1, 0xB8BCC0, "metal"), (1, -8, 2, 1, 6, 1, 0xB8BCC0, "metal"), (-1.5, -8, 0.5, 2, 2, 2, 0x8A8E94, "metal"), (0.5, -9, 1.5, 2, 2, 2, 0x8A5A30, "wood")], None, (0, 0, 0.25), parent="body")
reg(9061, b)


def blur(P_):
    img = P_.img.copy()
    for p in ("head",):
        for s in S4:
            x0, y0, w, h = P_.at(p, 0, s)
            for y in range(h):
                for x in range(w):
                    v = 0.82 + 0.3 * ((x // 2 + y // 2 + (y // 3)) % 2)
                    P_.mul(p, 0, s, x, y, v)


b = human(0xA8A4A0, 0x8A8A90, 0x6A6A72, 0x5A5A60, eyes="none", mouth="none", hair="short", hairc=0x7A7672, m="cloth")   # 9080 模糊的居民
reg(9080, b.paint(blur))
b = human(0xB8A898, 0x707078, 0x50505A, 0x3A3A40, eyes="none", mouth="none", hair="bob", hairc=0x5A4A40, coat="short", coatc=0x7A7A84)   # 9098 失焦的客人
b.a("ghost", (0, 12, 0), [(-6, -14, -3, 12, 26, 0, 0xA8A4A8, "mist"), (-6, -14, 3, 12, 26, 0, 0xA8A4A8, "mist")], "sway")
reg(9098, b.paint(blur))
b = claws(human(0x7E8466, 0x4A4438, 0x3A362E, eyes="pit", eyec=0xE0E8A0, mouth="teeth", hunch=0.45, hair="bald", hairc=0x3A3830, arm=15, sm="flesh", thin=False), 0x2A2418, 3)   # 9097 食屍鬼
reg(9097, b.paint(stains(["body", "leg_r", "leg_l"], 0x5A1A14, 7, 2)))
b = human(0xA8785A, 0x7A4A28, 0x4A4A5A, eyes="pit", eyec=0xF0E0A0, mouth="grin", hunch=0.15, hat="fedora", hatc=0x5A4028, sm="flesh", collar=0xD8C8A0)   # 9099 食屍鬼鎮民
reg(9099, b)
b = human(0xD0C0B4, 0x4A3A60, 0x2E2640, 0x1A1620, eyes="glow", eyec=0xB050FF, mouth="line", hair="long", hairc=0xD8D4E0, coat="long", coatc=0x5A4478)   # 9121 紫眸者
reg(9121, b)


def lamp(lit):
    b = human(0x26262C, 0x2A2A32, 0x24242A, 0x1A1A20, head=False, neck=3, leg=20, torso=15, arm=20, thin=True, m="skin", sm="skin", width=7)
    b.a("lamp", (0, -17.5, 0), [(-3.5, -8, -4, 7, 7, 7, 0x3A3A44, "metal"), (-4.5, -9, -6, 9, 9, 2, 0x4A4A54, "metal"), (-3.5, -8, -6.6, 7, 7, 1, 0xFFF8D8 if lit else 0x1C1C22, "glow" if lit else "gel"), (-1.5, -2, -1.5, 3, 2, 3, 0x26262C, "metal")], "head", (0.15, 0, 0), parent="body")
    if lit:
        b.a("beam", (0, -4.5, -6.6), [(-6, -6, -9, 12, 12, 0, 0xFFF8D8, "mist")], None, parent="lamp")
        b.paint(lambda P_: [P_.glow.__setitem__((slice(y0, y0 + h), slice(x0, x0 + w)), P_.img[y0:y0 + h, x0:x0 + w] * 0.5) for x0, y0, w, h in [P_.at("beam", 0, "front")]])
    else:
        b.paint(px("lamp", 2, "front", [(3, 3)], 0xFF6030, True))
    return b


reg(9144, lamp(True), s=4.0, w=0.6)                                                                      # 9144 Effulgentine：頭是一盞燈的巨人
reg(9145, lamp(False), s=4.0, w=0.6)
b = Body().a("base", (0, 24, 0), [(-5, -3, -5, 10, 3, 10, 0xE8E0D0, "stone"), (-4, -5, -4, 8, 2, 8, 0xDCD4C4, "stone"), (-3, -14, -3, 6, 9, 6, 0xE8E0D0, "stone"), (-4, -16, -4, 8, 2, 8, 0xDCD4C4, "stone")])   # 9158 棋子：騎士
b.a("horse", (0, 8, 0), [(-2, -9, -1, 4, 9, 5, 0xE8E0D0, "stone"), (-2, -12, -4, 4, 5, 7, 0xE8E0D0, "stone"), (-1.5, -10, -8, 3, 4, 4, 0xE8E0D0, "stone"), (-0.5, -13, 2, 1, 11, 3, 0xD0C8B8, "stone"), (-2, -14, -1, 1, 2, 1, 0xE8E0D0, "stone"), (1, -14, -1, 1, 2, 1, 0xE8E0D0, "stone")], "head").paint(lambda P_: [P_.px("horse", 1, s, 3, 1, 0x1A1410) for s in ("east", "west")])
reg(9158, b, s=1.1)
b = human(0x1C1C20, 0x26262A, 0x1C1C20, 0x101012, eyes="none", mouth="none", coat="long", leg=19, torso=14, arm=18, thin=True, holdl=BOOK, hold=[(-0.5, -4, -1, 1, 5, 1, 0xF0ECE0, "smooth")], hat="fedora", hatc=0x18181C)   # 9202 書寫者
reg(9202, b)
b = human(0xB8A088, 0xC8B8A0, 0x9A8A78, 0x7A5A40, eyes="hollow", mouth="open", hunch=0.25, m="sac", sm="sac", torso=13, width=9)   # 9215 鏽蝕體：塑膠袋繃緊的肉、鏽
b.paint(stains(["head", "body", "arm_r", "arm_l", "leg_r", "leg_l"], 0x9A4A1C, 20, 2)).paint(stains(["body", "arm_l"], 0x8A3A48, 6, 2))
for i, (p, x, y) in enumerate((("body", -4, -9), ("body", 4, -5), ("arm_r", -1, 3), ("head", 3, -3))):
    b.a(f"bag{i}", (x, y, 0), [(-3, 0, 0, 6, 8, 0, 0xE8ECF0, "peel")], "hair", (0.2, i, 0.2), parent=p, i=i)
reg(9215, b)
b = human(0xC0B8B0, 0xA8A098, 0x9A928A, 0x8A827A, eyes="none", mouth="none", sm="skin", m="skin", arm=15)   # 9234 擬形者：半成形的人
b.a("half", (2, -3, 0), [(-2, -6, -4, 5, 6, 6, 0xB0A89E, "skin")], "twitch", (0.2, 0.4, 0.6), parent="head").paint(px("half", 0, "front", [(1, 2), (3, 3)], 0x100808))
b.a("melt", (0, -2, -1), [(-4.5, 0, -2, 9, 7, 5, 0xB0A89E, "sac")], "sway", parent="body")
reg(9234, b)
b = human(0xD0C0B0, 0x7A4A5A, 0x3A3A4A, 0x2A2020, eyes="none", mouth="none", hair="bob", hairc=0x4A3428, leg=8, torso=8, arm=9, width=6, thin=True, hw=7, hh=7, hd=7)   # 9253 幼年無面靈
reg(9253, b)
b = claws(human(0x101014, 0x101014, 0x0C0C10, 0x0C0C10, eyes="none", mouth="grin", leg=20, torso=15, arm=23, thin=True, hunch=0.25, m="skin", sm="skin"), 0x3A3A44, 4)   # 9280 追逐者
reg(9280, b)
b = human(0xD8C8BC, 0x8A2A2A, 0x3A4A6A, 0x1A1614, eyes="hollow", mouth="grin", hair="bob", hairc=0x1C1414, leg=8, torso=8, arm=9, width=6, thin=True, hw=8, hh=8, hd=7, holdl=[(-1, 0, -1, 2, 3, 2, 0xC8A070, "carpet"), (-1.5, -2, -1.5, 3, 3, 3, 0xC8A070, "carpet")])   # 9298 「孩子」
reg(9298, b.paint(stripe("body", 0, S4, 0xE8E0D0, 3, False)))

