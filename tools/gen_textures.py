#!/usr/bin/env python3
"""程式生成所有方塊／物品貼圖（16x16 像素風）。執行：python3 tools/gen_textures.py"""
import os
import random

import numpy as np
from PIL import Image

ROOT = os.path.join(os.path.dirname(__file__), "..", "mod", "src", "main", "resources", "assets", "backrooms", "textures")
BLOCK = os.path.join(ROOT, "block")
ITEM = os.path.join(ROOT, "item")
os.makedirs(BLOCK, exist_ok=True)
os.makedirs(ITEM, exist_ok=True)


def rng(seed):
    return np.random.default_rng(seed)


def save(arr, path):
    Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8), "RGBA" if arr.shape[2] == 4 else "RGB").save(path)


def base(color, noise, seed, size=16):
    r = rng(seed)
    a = np.zeros((size, size, 3), dtype=float)
    a[:, :] = color
    a += r.normal(0, noise, (size, size, 1))
    return a


def _speckle(a, seed, n, f):
    r = rng(seed)
    for _ in range(n):
        y, x = r.integers(0, 16, 2)
        a[y, x] *= f


def chevron(color, seed, dark=0.84):
    """照片裡的人字紋壁紙：直條之間疊著往上指的箭頭。"""
    a = base(color, 2.2, seed)
    for x in range(16):
        c = x % 8
        if c == 0:
            a[:, x] *= 0.93
        for y in range(16):
            d = abs(c - 4)
            if 1 <= c <= 7 and (y - d) % 8 in (0, 1) and d <= 3:
                a[y, x] *= dark if (y - d) % 8 == 0 else dark + 0.08
    return a


def dotted(color, seed):
    a = base(color, 2.2, seed)
    for y in range(16):
        for x in range(16):
            if y % 4 == 1 and x % 4 == (1 if y % 8 == 1 else 3):
                a[y, x] *= 0.8
    return a


def rail(a):
    """牆腳：踢腳板＋木色腰線。"""
    a = a.copy()
    a[4:6, :] = (150, 118, 62)
    a[4, :] *= 1.12
    a[6, :] *= 0.86
    a[13:16, :] = (196, 182, 132)
    a[13, :] *= 0.86
    return a


YELLOW, DOT = (222, 212, 146), (224, 214, 146)


def bsave(a, name):
    save(a, os.path.join(BLOCK, name + ".png"))


def yellow_wallpaper():
    a = chevron(YELLOW, 1)
    bsave(a, "yellow_wallpaper")
    bsave(rail(a), "yellow_wallpaper_rail")
    o = rail(a)
    o[7:12, 6:10] = (214, 204, 164)
    o[7, 6:10] *= 0.85
    for y in (8, 10):
        o[y, 7] = o[y, 8] = (70, 62, 44)
    bsave(o, "wallpaper_outlet")
    d = dotted(DOT, 5)
    bsave(d, "dotted_wallpaper")
    bsave(rail(d), "dotted_wallpaper_rail")
    bsave(base((216, 204, 172), 2.5, 6), "pale_wallpaper")
    g = chevron((150, 142, 104), 7, 0.9) + rng(8).normal(0, 13, (16, 16, 1))
    bsave(g, "rough_wallpaper")
    red = chevron((206, 34, 24), 9, 0.84)
    bsave(red, "red_wallpaper")
    # 剝落：黃壁紙破開，底下是紅的
    pe = a.copy()
    r = rng(12)
    for x in range(16):
        top = 3 + int(3 * np.sin(x * 0.9)) + int(r.integers(0, 3))
        if 3 <= x <= 12:
            pe[top:top + 7, x] = red[top:top + 7, x]
            pe[min(15, top + 7), x] = np.array(YELLOW) * 1.12
    bsave(pe, "peeling_wallpaper")
    bsave(base((222, 200, 140), 2.5, 13), "manila_wallpaper")


def _carpet(color, seed, noise=6):
    """柏柏爾地毯：一圈一圈的短毛。"""
    a = base(color, noise, seed)
    for y in range(16):
        for x in range(16):
            if (x + (y % 2) * 2) % 4 == 0:
                a[y, x] *= 0.94
            elif (x + (y % 2) * 2) % 4 == 1:
                a[y, x] *= 1.03
    return a


def damp_carpet():
    bsave(_carpet((176, 154, 108), 2, 4), "damp_carpet")
    d = _carpet((156, 133, 90), 22, 7)
    _speckle(d, 23, 26, 0.78)
    bsave(d, "deep_carpet")
    k = _carpet((160, 30, 22), 24, 8)
    _speckle(k, 25, 30, 0.7)
    bsave(k, "sticky_carpet")
    w = np.zeros((16, 16, 4))
    w[:, :, :3] = base((74, 66, 38), 5, 26)
    w[:, :, 3] = 165
    bsave(w, "stagnant_fluid")
    v = base((196, 190, 164), 2, 27)
    v[2:14, 2:14] = (60, 56, 46)
    for y in range(3, 14, 3):
        v[y, 2:14] = (128, 122, 104)
    bsave(v, "ceiling_vent")


def ceiling_tile():
    a = base((214, 206, 176), 2.5, 3)
    r = rng(31)
    for _ in range(22):  # 吸音板的小孔
        x, y = r.integers(1, 15, 2)
        a[y, x] *= 0.82
    a[0, :] *= 0.8
    a[:, 0] *= 0.8
    a[15, :] *= 0.9
    a[:, 15] *= 0.9
    save(a, os.path.join(BLOCK, "ceiling_tile.png"))


def light_panel(name, inner, frame=(190, 188, 178), tubes=True):
    a = base(frame, 2, 4)
    a[2:14, 2:14] = inner
    if tubes:
        for y in (5, 6, 9, 10):
            a[y, 2:14] = np.minimum(np.array(inner) * 1.0 + 12, 255)
        a[7:9, 2:14] = np.array(inner) * 0.94
    a[1, 1:15] *= 0.85
    a[14, 1:15] *= 0.85
    a[1:15, 1] *= 0.85
    a[1:15, 14] *= 0.85
    save(a, os.path.join(BLOCK, name + ".png"))


def rusty_pipes():
    a = base((34, 30, 27), 3, 5)
    r = rng(51)
    for top in (1, 6, 11):
        for y in range(top, top + 4):
            shade = [0.75, 1.15, 1.0, 0.7][y - top]
            for x in range(16):
                c = np.array((128, 74, 38)) if r.random() > 0.25 else np.array((98, 92, 84))
                a[y, x] = c * shade + r.normal(0, 6)
        # 法蘭
        fx = (top * 5) % 16
        a[top - 1 if top > 0 else 0:top + 5, fx] = (70, 66, 60)
    save(a, os.path.join(BLOCK, "rusty_pipes.png"))


def dim_bulb():
    a = base((40, 34, 28), 3, 6)
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d < 4.5:
                k = 1 - d / 4.5
                a[y, x] = np.array((255, 170, 70)) * (0.55 + 0.45 * k)
    a[0, :] *= 0.7
    a[:, 0] *= 0.7
    save(a, os.path.join(BLOCK, "dim_bulb.png"))


def pool_tile():
    a = base((234, 240, 241), 2.2, 7)
    grout = np.array((176, 198, 204))
    for i in (0, 4, 8, 12):
        a[i, :] = grout
        a[:, i] = grout
    r = rng(71)
    for ty in range(4):
        for tx in range(4):
            f = 1 + r.normal(0, 0.015)
            a[ty * 4 + 1:ty * 4 + 4, tx * 4 + 1:tx * 4 + 4] *= f
            a[ty * 4 + 1, tx * 4 + 1] = np.minimum(a[ty * 4 + 1, tx * 4 + 1] + 10, 255)  # 反光
    save(a, os.path.join(BLOCK, "pool_tile.png"))


FONT = {
    "E": ["###", "#..", "##.", "#..", "###"],
    "X": ["#.#", "#.#", ".#.", "#.#", "#.#"],
    "I": ["#", "#", "#", "#", "#"],
    "T": ["###", ".#.", ".#.", ".#.", ".#."],
}


def exit_sign():
    a = base((34, 12, 12), 2, 9)
    a[0, :] = a[15, :] = (70, 70, 70)
    a[:, 0] = a[:, 15] = (70, 70, 70)
    x = 2
    for ch in "EXIT":
        g = FONT[ch]
        for gy, row in enumerate(g):
            for gx, c in enumerate(row):
                if c == "#":
                    a[5 + gy, x + gx] = (255, 64, 48)
        x += len(g[0]) + 1
    save(a, os.path.join(BLOCK, "exit_sign.png"))


def noclip_block(frames=10):
    """動畫貼圖：一塊「錯掉」的黃色壁紙。"""
    strip = []
    for f in range(frames):
        r = rng(100 + f)
        a = base((196, 180, 98), 5, 200 + f)
        # 水平錯位帶
        for _ in range(4):
            y = r.integers(0, 16)
            h = r.integers(1, 3)
            shift = r.integers(-5, 6)
            a[y:y + h] = np.roll(a[y:y + h], shift, axis=1)
        # RGB 分離
        a[:, :, 0] = np.roll(a[:, :, 0], r.integers(-2, 3), axis=1)
        a[:, :, 2] = np.roll(a[:, :, 2], r.integers(-2, 3), axis=0)
        # 雜訊像素
        for _ in range(14):
            x, y = r.integers(0, 16, 2)
            a[y, x] = r.choice([(0, 0, 0), (255, 0, 220), (0, 255, 200), (255, 255, 255)])
        # 中間一條黑色裂縫
        cx = 7 + int(np.sin(f / frames * 6.28) * 2)
        a[:, cx] = a[:, cx] * 0.2
        strip.append(a)
    save(np.concatenate(strip, axis=0), os.path.join(BLOCK, "noclip_block.png"))
    with open(os.path.join(BLOCK, "noclip_block.png.mcmeta"), "w") as fp:
        fp.write('{"animation": {"frametime": 2, "interpolate": false}}\n')


BOTTLE = [
    "................",
    "......####......",
    "......#gg#......",
    ".......##.......",
    "......#..#......",
    ".....#....#.....",
    "....#wwwwww#....",
    "...#wwwwwwww#...",
    "...#wlwwwwww#...",
    "...#wlwwwwww#...",
    "...#wwwwwwww#...",
    "...#wwwwwwdw#...",
    "....#wwwwdd#....",
    ".....######.....",
    "................",
    "................",
]


def almond_water():
    a = np.zeros((16, 16, 4))
    cols = {"#": (60, 70, 90, 255), "g": (150, 110, 70, 255), "w": (238, 226, 196, 255),
            "l": (255, 255, 250, 255), "d": (205, 190, 150, 255), ".": (0, 0, 0, 0)}
    for y, row in enumerate(BOTTLE):
        for x, c in enumerate(row):
            a[y, x] = cols[c]
    a[4:6, 6:10] = np.where(a[4:6, 6:10, 3:4] == 0, (200, 220, 230, 120), a[4:6, 6:10])
    save(a, os.path.join(ITEM, "almond_water.png"))


def vent_grate():
    a = base((92, 88, 82), 4, 18)
    a[:, :] *= 0.9
    for y in range(2, 14, 2):
        a[y, 2:14] = (30, 28, 26)                      # 柵縫
        a[y + 1, 2:14] *= 1.15
    a[0:2, :] = (70, 66, 60); a[14:16, :] = (70, 66, 60); a[:, 0:2] = (70, 66, 60); a[:, 14:16] = (70, 66, 60)
    for (y, x) in ((1, 1), (1, 14), (14, 1), (14, 14)):
        a[y, x] = (160, 150, 130)                      # 螺絲
    r = rng(19)
    rust = r.random((16, 16)) < 0.18
    a[rust] = a[rust] * 0.6 + np.array((120, 60, 30)) * 0.4
    save(a, os.path.join(BLOCK, "vent_grate.png"))


def hotel_wallpaper():
    a = base((96, 22, 28), 3, 20)
    for y in range(16):
        for x in range(16):
            if (x + (y // 4) * 2) % 8 in (0, 1) and y % 4 == 1:
                a[y, x] = (150, 120, 60)              # 金色花紋
    a[:, 7] *= 0.9
    save(a, os.path.join(BLOCK, "hotel_wallpaper.png"))


def hotel_carpet():
    a = base((70, 20, 30), 4, 21)
    for y in range(16):
        for x in range(16):
            if (x + y) % 8 == 0 or (x - y) % 8 == 0:
                a[y, x] = (140, 110, 50)
    save(a, os.path.join(BLOCK, "hotel_carpet.png"))


def office_carpet():
    a = base((88, 92, 98), 5, 22)
    r = rng(23)
    dots = r.random((16, 16)) < 0.12
    a[dots] *= 0.8
    save(a, os.path.join(BLOCK, "office_carpet.png"))



# ================= 第二批：各層級的牆／地／天花板 =================
def T(name, a):
    save(a, os.path.join(BLOCK, name + ".png"))


def grid_lines(a, step, col, off=0, axis="both"):
    for i in range(off, 16, step):
        if axis in ("both", "h"):
            a[i, :] = col
        if axis in ("both", "v"):
            a[:, i] = col


def stains(a, seed, n, rad, k):
    r = rng(seed)
    for _ in range(n):
        cx, cy = r.uniform(0, 16, 2)
        rr = r.uniform(rad * 0.6, rad)
        for y in range(16):
            for x in range(16):
                dx = min(abs(x - cx), 16 - abs(x - cx)); dy = min(abs(y - cy), 16 - abs(y - cy))
                if (dx * dx + dy * dy) ** 0.5 < rr:
                    a[y, x] *= k


def drywall():
    a = base((226, 222, 210), 2.0, 301)
    a[:, 15] *= 0.93                                    # 板縫
    T("drywall", a)


def stained_drywall():
    a = base((214, 206, 186), 2.5, 302)
    a[:, 15] *= 0.92
    stains(a, 303, 3, 3.5, 0.9)
    for y in range(9, 16):                              # 往下流的水痕
        a[y, 4] *= 0.92; a[y, 11] *= 0.95
    T("stained_drywall", a)


def warehouse_concrete():
    a = base((128, 128, 124), 5, 304)
    stains(a, 305, 4, 2.5, 0.94)
    for (y, x) in ((3, 3), (3, 12), (12, 3), (12, 12)):  # 模板孔
        a[y, x] = (82, 82, 80); a[y, x + 1] = (100, 100, 98)
    a[0, :] *= 0.86
    T("warehouse_concrete", a)


def concrete_floor():
    a = base((150, 148, 142), 3.5, 306)
    stains(a, 307, 2, 4, 0.95)                          # 油漬
    r = rng(308)
    x, y = 2, 3
    for _ in range(6):                                   # 細小裂縫
        a[y % 16, x % 16] *= 0.86
        y += 1; x += int(r.integers(-1, 2))
    T("concrete_floor", a)


def hazard_stripe():
    a = np.zeros((16, 16, 3))
    for y in range(16):
        for x in range(16):
            a[y, x] = (222, 180, 30) if ((x + y) // 4) % 2 == 0 else (30, 28, 26)
    a += rng(309).normal(0, 6, (16, 16, 1))
    stains(a, 310, 3, 2, 0.8)                           # 磨損
    T("hazard_stripe", a)


def industrial_panel():
    a = base((52, 54, 56), 3, 311)
    grid_lines(a, 8, (30, 31, 33))
    for y in (2, 13):
        for x in (2, 5, 10, 13):
            a[y, x] = (96, 98, 100)                     # 鉚釘
    stains(a, 312, 3, 2.5, 0.85)
    r = rng(313)
    rust = r.random((16, 16)) < 0.04
    a[rust] = a[rust] * 0.5 + np.array((110, 62, 34)) * 0.5
    T("industrial_panel", a)


def metal_grating():
    a = base((70, 72, 74), 3, 314)
    for y in range(16):
        for x in range(16):
            if x % 4 == 1 or y % 4 == 1:
                a[y, x] = (16, 16, 18)                  # 網格孔
    T("metal_grating", a)


def grimy_brick():
    a = base((86, 60, 48), 5, 315)
    for y in range(16):
        if y % 4 == 3:
            a[y, :] = (48, 44, 40)
        off = 0 if (y // 4) % 2 == 0 else 4
        a[y, (np.arange(16) % 8) == off] = (48, 44, 40)
    stains(a, 316, 3, 4, 0.75)                           # 煙燻
    T("grimy_brick", a)


def breaker_panel():
    a = base((120, 124, 120), 2.5, 317)
    a[0, :] = a[15, :] = (70, 72, 70); a[:, 0] = a[:, 15] = (70, 72, 70)
    for row in (3, 7, 11):
        a[row:row + 2, 3:13] = (40, 40, 40)
        for x in range(3, 13, 2):
            a[row, x] = (200, 200, 190)                 # 斷路器開關
    a[2, 12] = (220, 40, 30)                            # 紅色指示燈
    a[2, 10] = (60, 210, 60)
    T("breaker_panel", a)


def hotel_wainscot():
    a = base((62, 34, 22), 3, 318)
    for x in range(16):
        a[:, x] *= 1 + 0.05 * np.sin(x * 1.9)
    a[0:2, :] = (92, 58, 34)                            # 頂飾條
    a[4:14, 2] *= 0.7; a[4:14, 13] *= 1.2; a[4, 2:14] *= 0.7; a[13, 2:14] *= 1.2
    T("hotel_wainscot", a)


def black_plaster():
    a = base((22, 22, 24), 3.5, 319)
    stains(a, 320, 4, 3, 0.8)
    T("black_plaster", a)


def wet_concrete():
    a = base((92, 100, 104), 4, 321)
    stains(a, 322, 4, 3.5, 0.85)
    r = rng(323)
    for _ in range(6):
        x, y = r.integers(0, 16, 2)
        a[y, x] = (150, 170, 176)                       # 水光
    T("wet_concrete", a)


def vinyl_siding():
    a = base((206, 204, 192), 2, 324)
    for y in range(16):
        if y % 4 == 3:
            a[y, :] *= 0.78
        elif y % 4 == 0:
            a[y, :] *= 1.04
    stains(a, 325, 2, 3, 0.95)
    T("vinyl_siding", a)


def asphalt():
    a = base((46, 46, 48), 7, 326)
    r = rng(327)
    pts = r.random((16, 16)) < 0.1
    a[pts] += 30
    T("asphalt", a)


def sidewalk():
    a = base((168, 166, 158), 4, 328)
    a[0, :] *= 0.7; a[:, 0] *= 0.7
    stains(a, 329, 2, 2, 0.9)
    T("sidewalk", a)


def curtain_wall():
    a = base((70, 104, 128), 3, 330)
    for i in range(16):
        for j in range(16):
            if (i + j) % 11 in (0, 1):
                a[i, j] = np.minimum(a[i, j] + 40, 255)      # 反光
    a[:, 0] = a[0, :] = (150, 156, 160)                 # 窗框
    a[8, :] = (110, 116, 120)
    T("curtain_wall", a)


def void_white():
    a = base((246, 246, 244), 0.8, 331)
    T("void_white", a)


def apartment_wallpaper():
    a = base((212, 196, 164), 2.5, 332)
    for x in range(16):
        if x % 8 in (0, 1):
            a[:, x] *= 0.93
        if x % 8 == 4:
            for y in range(1, 16, 4):
                a[y, x] = (176, 150, 112); a[y + 1, x] = (186, 160, 120)
    T("apartment_wallpaper", a)


def hallway_carpet():
    a = base((98, 44, 40), 5, 333)
    for y in range(16):
        for x in range(16):
            if (x in (1, 14)) or (abs(x - 7.5) + abs((y % 8) - 3.5) < 2.2):
                a[y, x] = (164, 132, 72)
    T("hallway_carpet", a)


def linoleum():
    a = np.zeros((16, 16, 3))
    for y in range(16):
        for x in range(16):
            a[y, x] = (224, 222, 214) if ((x // 4) + (y // 4)) % 2 == 0 else (150, 152, 156)
    a += rng(334).normal(0, 3, (16, 16, 1))
    stains(a, 335, 2, 3, 0.93)
    T("linoleum", a)


def lab_panel():
    a = base((236, 238, 240), 1.6, 336)
    a[:, 0] = (196, 200, 204); a[0, :] = (204, 208, 212)
    a[7, 2:14] = (222, 226, 230)
    T("lab_panel", a)


def lab_floor():
    a = base((214, 220, 222), 2.5, 337)
    r = rng(338)
    flecks = r.random((16, 16)) < 0.12
    a[flecks] = (150, 160, 168)
    a[0, :] *= 0.9; a[:, 0] *= 0.9
    T("lab_floor", a)


def bulkhead_steel():
    a = base((132, 138, 136), 3, 339)
    a[0, :] = (96, 100, 98); a[:, 0] = (96, 100, 98)
    for x in range(2, 16, 3):
        a[2, x] = (176, 180, 176); a[3, x] = (90, 94, 92)  # 鉚釘
    stains(a, 340, 2, 2.5, 0.9)
    T("bulkhead_steel", a)


def deck_plate():
    a = base((104, 106, 108), 3, 341)
    for y in range(16):
        for x in range(16):
            if (y % 4 == 0 and x % 4 in (0, 1)) or (y % 4 == 2 and x % 4 in (2, 3)):
                a[y, x] = (150, 152, 154)              # 花紋鋼板
    T("deck_plate", a)


def foam_mat():
    cols = [(232, 90, 80), (80, 160, 230), (250, 210, 70), (110, 200, 110)]
    a = np.zeros((16, 16, 3))
    for y in range(16):
        for x in range(16):
            a[y, x] = cols[((x // 8) + 2 * (y // 8)) % 4]
    for i in (7, 8):                                    # 拼圖接縫
        a[i, :] *= 0.85; a[:, i] *= 0.85
    a[3:5, 7:9] = a[3:5, 5:7]; a[11:13, 7:9] = a[11:13, 10:12]
    a += rng(342).normal(0, 3, (16, 16, 1))
    T("foam_mat", a)


def nursery_wallpaper():
    a = base((236, 222, 230), 2, 343)
    star = [(0, 1), (1, 0), (1, 1), (1, 2), (2, 1)]
    for (cy, cx, col) in ((3, 3, (250, 220, 120)), (11, 10, (150, 200, 240)), (5, 12, (180, 230, 170)), (12, 2, (250, 170, 170))):
        for dy, dx in star:
            a[(cy + dy) % 16, (cx + dx) % 16] = col
    T("nursery_wallpaper", a)


def attic_planks():
    a = base((106, 82, 58), 4, 344)
    for y in range(16):
        if y % 4 == 0:
            a[y, :] *= 0.68
    r = rng(345)
    for row in range(4):
        x = r.integers(0, 16)
        a[row * 4 + 1:row * 4 + 4, x] *= 0.75           # 接頭
    a = a * 0.85 + 30                                  # 灰塵
    T("attic_planks", a)


def insulation():
    a = base((232, 150, 160), 9, 346)
    for y in range(16):
        a[y, :] *= (1 + 0.06 * np.sin(y * 1.3 + np.arange(16) * 0.7))[:, None]
    T("insulation", a)


def waiting_tile():
    a = base((232, 230, 224), 2, 347)
    a[0, :] = (190, 188, 182); a[:, 0] = (190, 188, 182)
    a[8, :] *= 0.96; a[:, 8] *= 0.96
    T("waiting_tile", a)


def waiting_carpet():
    a = base((104, 74, 52), 5, 348)
    for y in range(16):
        for x in range(16):
            if (x % 8 == 3 and y % 2 == 0) or (y % 8 == 3 and x % 2 == 0):
                a[y, x] = (150, 106, 64)
    T("waiting_carpet", a)


def neon(name, col):
    a = np.zeros((16, 16, 3))
    a[:, :] = (20, 18, 24)
    c = np.array(col, dtype=float)
    a[1:15, 1:15] = c * 0.6
    a[3:13, 3:13] = c
    a[6:10, 2:14] = np.minimum(c + 70, 255)
    T(name, a)


SECOND = [drywall, stained_drywall, warehouse_concrete, concrete_floor, hazard_stripe, industrial_panel,
          metal_grating, grimy_brick, breaker_panel, hotel_wainscot, black_plaster, wet_concrete, vinyl_siding,
          asphalt, sidewalk, curtain_wall, void_white, apartment_wallpaper, hallway_carpet, linoleum, lab_panel,
          lab_floor, bulkhead_steel, deck_plate, foam_mat, nursery_wallpaper, attic_planks, insulation,
          waiting_tile, waiting_carpet]


def tall_door(name, col, seed, draw, frame):
    """16x32 的一整扇門，切成上下兩張；另外一張門框、一張物品圖示。"""
    r = rng(seed)
    a = np.ones((32, 16, 3)) * np.array(col, dtype=float) + r.normal(0, 3, (32, 16, 1))
    draw(a)
    a = np.clip(a, 0, 255)
    save(a[:16], os.path.join(BLOCK, f"{name}_top.png"))
    save(a[16:], os.path.join(BLOCK, f"{name}_bottom.png"))
    save(np.clip(base(frame, 3, seed + 1), 0, 255), os.path.join(BLOCK, f"{name}_frame.png"))
    icon = np.zeros((16, 16, 4))
    icon[:, 4:12, :3] = a[::2, ::2]
    icon[:, 4:12, 3] = 255
    save(icon, os.path.join(BLOCK, f"{name}_item.png"))


def panels(a):
    for x in range(16):
        a[:, x] *= 1 + 0.04 * np.sin(x * 1.7)
    for y0, y1 in ((3, 14), (18, 29)):                 # 上下兩塊門板，各一圈刻線
        for x0, x1 in ((2, 7), (9, 14)):
            a[y0, x0:x1] *= 0.66; a[y0:y1, x0] *= 0.72
            a[y1 - 1, x0:x1] *= 1.18; a[y0:y1, x1 - 1] *= 1.12


def window_door(a):
    a[4:12, 5:11] = (26, 34, 40); a[4, 5:11] = (90, 110, 118); a[4:12, 5] = (60, 74, 80)
    a[18, 1:15] = (184, 184, 174); a[19, 1:15] = (112, 112, 106)
    a[28:31, 1:15] *= 0.8                              # 踢腳板


def stairs_door(a):
    window_door(a)
    for i in range(4):
        a[26 - i, 4 + i * 2:6 + i * 2] = (235, 235, 225); a[26 - i:27, 4 + i * 2] = (235, 235, 225)


def glass_panel(a):
    for i in range(32):
        for o in (6, 9, 24):
            if 0 <= o + 12 - i < 16:
                a[i, o + 12 - i] = (220, 245, 250)
    m = (90, 96, 100)
    a[:, :1] = m; a[:, 15:] = m; a[:1] = m; a[30:] = m; a[13:20, 12:13] = (210, 210, 210)


def lift(a):
    for x in range(16):
        a[:, x] *= 0.95 + 0.05 * ((x % 3) == 0)
    a[:, 7:9] = (52, 54, 58)


# ---------- Level 21–50（tools/blocks3.py） ----------
GLYPH = ["111101101101111", "010110010010111", "111001111100111", "111001111001111", "101101111001001",
         "111100111001111", "111100111101111", "111001001001001", "111101111101111", "111101111001111"]


def put(a, pts, col):
    for y, x in pts:
        if 0 <= y < 16 and 0 <= x < 16:
            a[y, x] = col


def clear():
    return np.zeros((16, 16, 4))


def third():
    r = rng(2100)
    a = base((150, 138, 122), 3, 1)                                  # 21：棕灰條紋地毯
    a[2:6] = np.array((98, 84, 72)) + r.normal(0, 3, (4, 16, 1)); a[10:14] = np.array((98, 84, 72)) + r.normal(0, 3, (4, 16, 1))
    T("striped_carpet", a)
    a = base((148, 146, 142), 6, 2); stains(a, 3, 3, 2.6, 0.86); _speckle(a, 4, 14, 1.15); T("moon_paint", a)
    a = base((226, 224, 214), 2, 5); a[::8] *= 0.94; T("moon_plastic", a)
    a = base((92, 26, 34), 3, 6); a[:, ::8] *= 0.88; stains(a, 7, 1, 3, 0.9); T("maroon_wall", a)
    a = base((26, 20, 52), 3, 8)                                     # 星球與彗星圖案的地毯
    for i, c in enumerate(((230, 70, 160), (60, 200, 220), (240, 200, 60), (120, 80, 220), (240, 120, 50))):
        y, x = r.integers(1, 15, 2); put(a, [(y, x), (y, x + 1), (y + 1, x), (y - 1, x + 2 if i % 2 else x), (y + 1, x + 1)], c)
    _speckle(a, 9, 10, 3.0); T("arcade_carpet", a)
    a = base((226, 128, 34), 3, 10); T("party_wall", a)

    def poster(rev):
        p = base((226, 128, 34), 3, 10); p[2:14, 2:14] = (238, 236, 224)
        for i, (y, x, c) in enumerate(((4, 3, (60, 150, 190)), (4, 6, (220, 90, 110)), (4, 9, (120, 170, 60)), (7, 7, (230, 210, 60)),
                                       (10, 3, (120, 170, 60)), (10, 6, (220, 90, 110)), (10, 9, (60, 150, 190)))):
            p[y:y + 2, x:x + 2] = c; p[y + 2, x] = c
        if rev:
            p[2:14, 2:14] = p[2:14, 2:14][:, ::-1]
            q = p.copy(); q[1:15, 1:15] = (p[:14, 1:15] + p[2:, 1:15] + p[1:15, :14] + p[1:15, 2:] + p[1:15, 1:15]) / 5; p = q
        return p
    T("party_poster", poster(False)); T("party_poster_reversed", poster(True))
    a = base((92, 88, 60), 5, 11)
    for c in ((230, 60, 60), (60, 120, 230), (240, 210, 50), (70, 200, 90)):
        for _ in range(4):
            a[tuple(r.integers(0, 16, 2))] = c
    T("party_carpet", a)
    a = base((150, 118, 82), 4, 12); a[::4] *= 0.72; stains(a, 13, 3, 3, np.array((0.75, 0.25, 0.22))); T("bloody_deck", a)
    a = base((208, 208, 202), 2, 14); a[0] *= 0.8; a[:, 0] *= 0.86; a[2::6, 2::6] *= 0.7; stains(a, 15, 1, 3, np.array((0.9, 0.72, 0.55))); T("ship_hull", a)
    a = base((196, 138, 78), 3, 16); a[::4] *= 0.86; a[1:4, 7] *= 0.88; a[9:12, 3] *= 0.88; a[2, 3:9] *= 1.15; T("rink_wood", a)
    a = base((190, 178, 154), 5, 17); stains(a, 18, 4, 2.6, 0.9); a[5, 2:11] *= 0.84; a[11, 7:15] *= 0.86; T("limestone", a)
    a = base((156, 158, 160), 2, 19); a[::3] *= 0.7; a[1::3] *= 1.08; T("mall_shutter", a)
    a = base((206, 200, 180), 3, 20); stains(a, 21, 5, 3, np.array((0.5, 0.6, 0.42))); T("moldy_wall", a)
    a = base((196, 196, 186), 3, 22); grid_lines(a, 8, (120, 122, 108)); stains(a, 23, 5, 2.8, np.array((0.55, 0.68, 0.45))); T("moldy_tile", a)
    a = base((150, 118, 54), 7, 24)
    for y in range(0, 16, 4):
        a[y] = (74, 62, 34); a[y:y + 4, (0 if y % 8 else 8)] = (74, 62, 34)
    stains(a, 25, 2, 3, 0.75); T("sewer_brick", a)
    a = base((40, 42, 40), 3, 26); a[:, 1::3] = (170, 178, 168); a[0] = a[15] = (110, 112, 106); T("sewer_grate", a)
    a = base((24, 24, 26), 3, 27)
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** .5
            if d < 3.6: a[y, x] = (138, 140, 144)
            elif 5 < d < 6: a[y, x] = (46, 46, 48)
    T("tire", a)
    a = base((210, 30, 30), 5, 28); a[:, 8:] = np.array((40, 80, 230)) + r.normal(0, 5, (16, 8, 1)); a[14:] = (60, 60, 62); T("siren", a)
    a = base((66, 78, 98), 4, 29); a[(np.arange(16) * 3) % 16, np.arange(16)] = (110, 124, 146); T("airport_carpet", a)
    a = base((10, 12, 14), 1, 30)
    for y in range(2, 15, 3):
        for x in range(1, 15):
            if r.random() < .62: a[y, x] = (240, 190, 50) if x < 10 else (110, 220, 120)
    T("departure_board", a)
    plane = [(3, 8), (4, 8), (5, 8), (6, 8), (7, 8), (8, 8), (9, 8), (10, 8), (11, 8), (6, 7), (7, 6), (7, 5), (8, 4), (8, 3), (6, 9), (7, 10), (7, 11), (8, 12), (8, 13), (11, 7), (12, 6), (11, 9), (12, 10)]
    a = base((244, 196, 30), 2, 31); put(a, plane, (20, 20, 20)); T("plane_sign", a)
    a = base((34, 32, 34), 5, 32); _speckle(a, 33, 12, 1.7); T("black_sand", a)
    a = base((150, 132, 96), 6, 34)
    for y in range(0, 16, 5):
        a[y] *= 0.55; a[y:y + 5, (4 if (y // 5) % 2 else 11)] *= 0.62
    T("sandbag", a)
    a = base((86, 68, 48), 5, 35); a[:, ::4] *= 0.5; stains(a, 36, 3, 2.6, 0.75); a[3, ::4] *= 1.8; T("trench_planks", a)
    a = base((126, 74, 44), 6, 37); a[:, ::4] *= 0.68; a[:, 2::4] *= 1.14; stains(a, 38, 3, 3, 0.78); T("corrugated_rust", a)
    a = np.zeros((16, 16, 3))
    for y in range(16):
        for x in range(16):
            t = np.sin((x + y * 2) * np.pi / 8); a[y, x] = (16 + 10 * max(0, t), 14 + 8 * max(0, -t), 24 + 16 * abs(t))
    T("iris_black", a)
    a = base((196, 214, 226), 2, 39); a[0:2] = a[14:] = (84, 86, 88); a[:, 0:1] = a[:, 15:] = (84, 86, 88); a[:, 7:9] = (84, 86, 88); a[10:14, 1:7] = (150, 164, 150); a[10:14, 9:15] = (150, 164, 150); T("false_window", a)
    a = base((92, 52, 140), 3, 40)
    for y in (1, 6, 11):
        a[y:y + 4, 1:15] = (32, 24, 44)
        for x in (2, 6, 10):
            a[y + 1:y + 3, x:x + 3] = ((206, 196, 170), (170, 92, 60), (60, 90, 160))[(x + y) % 3]; a[y + 3, x:x + 3:2] = (240, 120, 40)
    T("shoe_shelf", a)
    a = base((216, 210, 196), 1.5, 41); a[0] *= 1.06; a[15] *= 0.86; T("plastic_white", a)
    a = base((40, 16, 24), 3, 42)
    for i in range(8):
        put(a, [(8 - i, 8), (7 + i, 8), (8, 8 - i), (8, 7 + i)], (255, 60 + i * 24, 40)); put(a, [(8 - i, 8 - i), (7 + i, 7 + i), (8 - i, 7 + i), (7 + i, 8 - i)], (255, 210, 60) if i < 6 else (90, 255, 130))
    T("star_lamp", a)
    a = base((236, 236, 230), 1, 43); a[1:5, 1:15] = (200, 30, 30)
    for y in (7, 9, 11, 13):
        for x in range(2, 14):
            if r.random() < .7: a[y, x] = (30, 30, 30)
    T("staff_sign", a)
    a = base((206, 178, 124), 5, 44)
    for y in (2, 7, 12):
        for x in range(1, 15, 3):
            put(a, [(y + int(q[0]), x + int(q[1])) for q in r.integers(0, 3, (4, 2))], (120, 92, 56))
    T("glyph_stone", a)
    a = base((62, 58, 54), 3, 45); a[:, 2:4] = a[:, 12:14] = (214, 208, 190); a[3:5] = a[11:13] = (200, 194, 176); put(a, [(7, 6), (7, 9)], (170, 30, 30)); a[8:10, 7:9] = (30, 28, 26); T("bone_throne", a)
    a = base((38, 150, 138), 3, 61)
    for y in range(3, 13):
        for x0 in (2, 9): a[y, x0 + abs(y - 7) // 1 if False else min(15, x0 + (y - 3 if y < 8 else 12 - y)):min(16, x0 + 3 + (y - 3 if y < 8 else 12 - y))] = (16, 22, 24)
    T("chevron_sign", a)
    a = base((226, 206, 140), 3, 62); stains(a, 63, 2, 3, 0.95); T("cream_wall", a)
    a = base((168, 118, 66), 5, 64)
    for y in range(0, 16, 4):
        a[y] = (74, 54, 36); a[y:y + 4, (0 if y % 8 else 8)] = (74, 54, 36); a[y + 1, 1:7] *= 1.18; a[y + 1, 9:15] *= 1.18
    T("glazed_brick", a)
    a = np.zeros((16, 16, 4))
    for y in range(3, 14):
        k = (y - 3) // 3 + 1; a[y, 8 - k:8 + k] = (236, 234, 226, 255) if y in (7, 8) else (226, 92, 30, 255)
    a[14:16, 2:14] = (60, 58, 56, 255); T("traffic_cone", a)
    # 街機：側面、正面上下、亮／暗
    for name, col in (("arcade_red", (180, 36, 36)), ("arcade_blue", (36, 70, 180)), ("arcade_yellow", (226, 180, 40)), ("arcade_vine", (92, 84, 70)), ("arcade_zoo", (60, 150, 70))):
        seed = len(name) * 7
        side = base(col, 4, seed); side[:, 0] *= .6; side[:, 15] *= .6; side[6:9, 3:13] = np.array(col)[::-1]
        for lit in (0, 1):
            up = base((22, 22, 24), 2, seed + 1); up[0:4] = np.array(col) * (1.25 if lit else .6) + r.normal(0, 4, (4, 16, 1)); up[1:3, 3:13:2] = (255, 250, 200) if lit else (90, 88, 80)
            up[5:14, 2:14] = (14, 18, 40) if lit else (24, 27, 27)
            if lit:
                for _ in range(16):
                    y, x = r.integers(5, 14), r.integers(2, 14); up[y, x] = ((80, 240, 120), (250, 90, 90), (250, 230, 80), (90, 190, 255))[r.integers(0, 4)]
            else:
                put(up, [(6, 4), (7, 5), (8, 6), (7, 7), (9, 7), (10, 8), (8, 9)], (110, 116, 116))
            low = base(col, 4, seed + 2); low[0:4] = (30, 30, 32); put(low, [(0, 4), (1, 4)], (20, 20, 20)); put(low, [(1, 8), (1, 10), (2, 12)], (230, 60, 60)); put(low, [(0, 4)], (220, 40, 40)); low[8:13, 5:11] = (50, 50, 54); put(low, [(9, 6), (9, 9)], (255, 200, 60) if lit else (120, 100, 60)); low[15] *= .4
            if name == "arcade_vine":
                for q in (up, low):
                    for x in (1, 5, 12, 14):
                        for y in range(int(r.integers(6, 16))): q[y, (x + (y // 3) % 2) % 16] = (54, 104, 44)
            T(f"{name}_up" + ("_lit" if lit else ""), up)
            if lit: T(f"{name}_low", low)
        if name == "arcade_vine": stains(side, 5, 5, 2.4, np.array((.5, 1.0, .5)))
        T(f"{name}_side", side)
    for n, c in (("seat_wood", (140, 100, 60)), ("seat_black", (38, 40, 44)), ("seat_red", (196, 56, 34)), ("seat_party", (140, 200, 40)), ("table_wood", (150, 108, 66)), ("table_white", (224, 224, 218)), ("table_party", (60, 170, 210)), ("table_chess", (150, 108, 66))):
        a = base(c, 4, len(n)); a[0] *= .85; a[:, 0] *= .9; a[15] *= .8
        if n == "table_chess":
            for i in range(8):
                for j in range(8): a[i * 2:i * 2 + 2, j * 2:j * 2 + 2] = (232, 226, 206) if (i + j) % 2 else (44, 40, 38)
        if n == "table_party":
            for _ in range(14): a[tuple(r.integers(0, 16, 2))] = ((240, 130, 40), (150, 210, 60), (250, 250, 240))[r.integers(0, 3)]
        T(n, a)
    for n in range(12):
        a = base((34, 34, 36), 1, 60); a[1:15, 0] = a[1:15, 15] = (60, 60, 62); a[0] = a[15] = (120, 120, 116)
        if n < 10:
            for i, ch in enumerate(GLYPH[n]):
                if ch == "1": a[3 + (i // 3) * 2:5 + (i // 3) * 2, 5 + (i % 3) * 2:7 + (i % 3) * 2] = (244, 240, 224)
        elif n == 10:
            put(a, [(4, 5), (5, 5), (4, 10), (5, 10), (9, 3), (10, 4), (11, 5), (12, 6), (12, 7), (12, 8), (12, 9), (11, 10), (10, 11), (9, 12)], (250, 220, 60))
        else:
            put(a, plane, (250, 210, 60))
        T(f"door_digit_{n}", a)
    a = base((16, 13, 13), 2, 61); put(a, [(3, 4), (4, 4), (4, 5), (10, 11), (11, 11), (11, 10), (7, 8)], (64, 58, 56)); put(a, [(12, 3), (5, 12)], (150, 70, 20)); T("tar", a)
    a = base((20, 24, 18), 2, 62); stains(a, 63, 2, 3, 1.7); put(a, [(4, 9), (11, 4)], (90, 110, 70)); T("black_acid", a)
    B = (226, 222, 206, 255); D = (120, 116, 104, 255)
    a = clear(); a[0:5, 7:9] = (90, 70, 50, 255); a[5:13, 4:12] = B; put(a, [(7, 5), (7, 6), (8, 5), (8, 6), (7, 9), (7, 10), (8, 9), (8, 10), (10, 7), (10, 8)], (20, 18, 18, 255)); a[12, 4:12:2] = D; a[13:16, 7:9] = B; T("skeleton_top", a)
    a = clear(); a[:, 7:9] = B
    for y in (1, 4, 7): a[y, 2:14] = B; a[y + 1, 2:14] = D
    a[1:14, 1] = B; a[1:14, 14] = B; a[12:15, 4:12] = B; a[14, 6:10] = D; T("skeleton_mid", a)
    a = clear(); a[0:14, 5:7] = B; a[0:14, 9:11] = B; a[6] = a[6] * .8; a[13:15, 3:7] = B; a[13:15, 9:13] = B; T("skeleton_low", a)
    a = clear()
    for x in range(16):
        for f, o in ((1, 0), (-1, 8)):
            y = int(8 + 5 * np.sin((x + o) * np.pi / 5)); a[y % 16, x] = (120, 96, 80, 255)
            if x % 4 == 0: put(a, [(y - 1, x), (y + 1, x)], (170, 160, 150, 255))
    T("barbed_wire", a)


def tall_doors():
    tall_door("rusty_door", (122, 70, 42), 31, lambda a: (window_door(a), stains(a[:16], 3, 4, 3, 0.7), stains(a[16:], 4, 5, 3, 0.66)), (80, 46, 30))
    tall_door("wooden_door", (112, 78, 46), 12, panels, (84, 58, 34))
    tall_door("dark_wood_door", (58, 38, 24), 17, panels, (40, 26, 16))
    tall_door("white_door", (232, 230, 224), 13, panels, (206, 204, 198))
    tall_door("blue_door", (52, 92, 170), 24, panels, (36, 64, 120))
    tall_door("exit_door", (74, 92, 96), 8, window_door, (48, 58, 62))
    tall_door("stairwell_door", (150, 60, 48), 16, stairs_door, (92, 40, 34))
    tall_door("glass_door", (150, 205, 215), 14, glass_panel, (90, 96, 100))
    tall_door("elevator_door", (150, 152, 156), 15, lift, (96, 98, 102))


if __name__ == "__main__":
    vent_grate()
    hotel_wallpaper()
    hotel_carpet()
    office_carpet()
    random.seed(0)
    yellow_wallpaper()
    damp_carpet()
    ceiling_tile()
    light_panel("fluorescent_light", (252, 252, 238))
    light_panel("flickering_light", (246, 246, 228))
    light_panel("flickering_light_off", (128, 128, 120))
    light_panel("pool_light", (250, 254, 255), frame=(226, 236, 240), tubes=False)
    rusty_pipes()
    dim_bulb()
    pool_tile()
    exit_sign()
    noclip_block()
    almond_water()
    for fn in SECOND:
        fn()
    neon("neon_pink", (255, 70, 190)); neon("neon_cyan", (60, 230, 255))
    neon("neon_green", (90, 255, 110)); neon("neon_orange", (255, 150, 40))
    tall_doors()
    third()
    print("textures ok")
