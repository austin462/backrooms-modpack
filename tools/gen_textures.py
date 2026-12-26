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


def hundreds():
    """Level 101–200 的方塊。"""
    r = rng(5100)
    a = base((224, 214, 182), 3, 501)
    for y, x, s in ((3, 4, 2.2), (11, 11, 2.8), (12, 2, 1.2), (4, 13, 1.4)):
        for j in range(16):
            for i in range(16):
                if (j - y) ** 2 + (i - x) ** 2 < s * s: a[j, i] = (14, 12, 14)
    T("spotted_wall", a)
    a = base((232, 188, 30), 3, 502); a[:, 0] *= .7; a[:, 15] *= .82; a[1, 2:14] *= .8; a[14, 2:14] *= .8; a[1:15, 2] *= .8; a[1:15, 13] *= 1.08; T("yellow_door", a)
    a = base((26, 92, 66), 3, 503); a[1:15, 2:14] = (190, 236, 206)
    for y in (2, 6, 10):
        for _ in range(9): a[y + r.integers(0, 3), 4 + r.integers(0, 8)] = (18, 70, 50)
        a[y, 5:11] = (18, 70, 50); a[y:y + 3, 7] = (18, 70, 50)
    T("alley_sign", a)
    for n, c, s in (("flower_wall", (176, 26, 46), 504), ("flower_wall_pink", (226, 104, 150), 505)):
        a = base((70, 20, 30), 6, s); q = rng(s)
        for _ in range(34):
            y, x = q.integers(0, 16, 2); f = .75 + .5 * q.random()
            for dy, dx in ((0, 0), (0, 1), (1, 0), (1, 1)): a[(y + dy) % 16, (x + dx) % 16] = np.array(c) * f * (1.15 if dy == dx == 0 else 1)
        T(n, a)
    a = base((214, 196, 158), 4, 506)
    for y in range(0, 16, 4): a[y] = (182, 164, 130); a[y:y + 4, 0 if y % 8 else 8] = (182, 164, 130)
    for y in range(1, 16, 4): a[y:y + 3, 1 + int(r.integers(0, 6)):8] *= .95 + .1 * r.random()
    T("pale_brick", a)
    a = base((120, 190, 206), 4, 507)
    for y in range(16): a[y] *= 1 + .1 * np.sin((np.arange(16)[:, None] + y * 2) * np.pi / 8)
    T("font_water", a)
    a = base((168, 132, 72), 6, 508); grid_lines(a, 8, (96, 74, 40)); stains(a, 509, 5, 3, .68); T("grimy_tile", a)
    a = base((168, 132, 72), 6, 510); a[1:15, 2:14] = (118, 120, 116); a[2:14, 3:13] = (142, 144, 138); a[4:7, 5:11] = (36, 36, 34); a[9, 5:11] = (180, 40, 30); a[11, 5:11] = (70, 70, 66); T("electric_box", a)
    a = base((62, 92, 38), 7, 511)
    for y, x in ((2, 3), (4, 11), (10, 6), (12, 13), (8, 1)):
        for d in range(-2, 3): a[y, (x + d) % 16] = (176, 46, 70); a[(y + 1) % 16, (x + d) % 16] = (120, 26, 50); a[y - 1, (x + d) % 16] = (150, 190, 90) if d % 2 else (62, 92, 38)
    T("flytrap", a)
    a = base((32, 52, 40), 4, 512); a[3:7, 3:13] = (200, 224, 230); a[9] = (214, 170, 40); a[12:14, 4:6] = a[12:14, 10:12] = (250, 240, 170); a[14:] = (120, 24, 24); T("toy_engine", a)
    a = base((122, 26, 30), 4, 513); a[4:8, 1:15:1] = (70, 24, 26); a[4:8, 2:5] = a[4:8, 7:10] = a[4:8, 12:15] = (232, 214, 150); a[10] = (214, 170, 40); a[14:] = (30, 30, 32); T("toy_wagon", a)
    for n, on in (("server_rack", 1), ("server_rack_off", 0)):
        a = base((26, 28, 32), 3, 514); a[:, 0] = a[:, 15] = (58, 60, 66)
        for y in range(1, 16, 3):
            a[y, 1:15] = (44, 47, 54)
            for x in range(2, 14):
                if r.random() < .5: a[y + 1, x] = ((60, 230, 110) if r.random() < .6 else (70, 160, 255) if r.random() < .8 else (255, 80, 60)) if on else (18, 19, 22)
        T(n, a)
    a = base((236, 236, 230), 2, 515); a[0] = a[15] = a[:, 0] = a[:, 15] = (20, 20, 20)
    for y in (3, 9):
        for x in range(2, 14, 3): a[y:y + 4, x] = (20, 20, 20); a[y, x:x + 2] = (20, 20, 20); a[y + 2, x:x + 2] = (20, 20, 20)
    T("road_ends", a)
    # 126–150
    a = base((222, 216, 194), 2, 520); a[0] = a[8] = (178, 170, 146); a[0:8, 0] = (178, 170, 146); a[8:, 8] = (178, 170, 146); T("painted_cmu", a)
    a = base((236, 236, 236), 2, 521); a[6:10, 2:14] = (46, 40, 140); a[2:14, 6:10] = (46, 40, 140); a[7:9, 3:6] = a[7:9, 10:13] = a[3:6, 7:9] = a[10:13, 7:9] = (236, 236, 236); T("cross_sign", a)
    a = base((22, 22, 26), 4, 522); _speckle(a, 523, 22, 2.4); T("soft_black_snow", a)
    a = base((40, 92, 156), 3, 524); a[:, ::4] *= .66; a[:, 1::4] *= 1.16; a[:, 2::8] *= .9; T("blue_curtain", a)
    a = base((255, 150, 190), 5, 525)
    for y in range(16):
        for x in range(16):
            d = abs(x - 7.5) + abs(y - 7.5); a[y, x] = a[y, x] * (1.25 - d * .05)
    T("heartstone", a)
    a = base((92, 60, 34), 4, 526); a[1:15, 1:15] = (214, 196, 150)
    for y, x, c in ((4, 4, (120, 86, 50)), (4, 11, (70, 60, 52)), (11, 4, (160, 120, 60)), (11, 11, (98, 74, 62))):
        for d in range(1, 4): a[y - 1:y + 2 - (d > 2), x - d] = c; a[y - 1:y + 2 - (d > 2), x + d] = c
        a[y - 2:y + 3, x] = (34, 26, 20)
    T("moth_case", a)
    a = base((246, 150, 40), 5, 527); a[9:] = (30, 110, 170); a[10::2, 4:12] = (250, 200, 90); a[5:9, 5:11] = (255, 226, 120); T("sunset_canvas", a)
    a = base((30, 96, 62), 4, 528); a[0] = a[15] = (20, 60, 40); a[2, 2::4] = a[13, 2::4] = (150, 170, 120); stains(a, 529, 2, 2.4, .7); T("boiler_plate", a)
    a = base((96, 66, 44), 5, 530)
    for y, x in ((4, 4), (4, 11), (11, 4), (11, 11)):
        for j in range(16):
            for i in range(16):
                d = ((j - y) ** 2 + (i - x) ** 2) ** .5
                if d < 3: a[j, i] = (232, 222, 196) if d < 2.3 else (180, 130, 60)
        a[y, x] = a[y - 1, x + 1] = (170, 30, 20)
    T("gauge_panel", a)
    a = base((110, 70, 46), 5, 531)
    for j in range(16):
        for i in range(16):
            d = ((j - 7.5) ** 2 + (i - 7.5) ** 2) ** .5
            if d < 5: a[j, i] = (8, 6, 6)
            elif d < 7: a[j, i] = (176, 116, 70)
    T("propane_pipe", a)
    a = base((112, 124, 130), 5, 532); a[::8] *= .8; a[:8, 7] *= .8; a[8:, 15] *= .8; stains(a, 533, 6, 3, np.array((.62, .74, .58))); T("cell_wall", a)
    a = base((255, 40, 56), 4, 534); T("red_eye", a)
    a = base((44, 30, 120), 3, 535); a[2:9, 1:15] = (150, 90, 210); a[2:9, 7:9] = (30, 22, 70); a[12] = (200, 180, 240); T("bus_side", a)
    a = base((255, 120, 24), 8, 540); stains(a, 541, 4, 3, .6); _speckle(a, 542, 12, 1.4); T("lava_mouth", a)
    a = np.zeros((16, 16, 4)); a[9:16, 7:9] = (60, 120, 50, 255); a[11, 4:7] = a[12, 9:12] = (70, 140, 60, 255)
    for _ in range(46):
        y, x = r.integers(1, 10), r.integers(3, 13)
        if (y - 5) ** 2 + (x - 7.5) ** 2 < 24: a[y, x] = (*(np.array((130, 140, 235)) * (.8 + .4 * r.random())), 255)
    T("hydrangea", a)
    a = np.zeros((16, 16, 4)); a[:12, 1] = a[:12, 14] = (120, 124, 130, 255); a[::3, 1] = a[::3, 14] = (70, 74, 80, 255); a[12:14, 1:15] = (26, 40, 70, 255); T("playground_swing", a)
    a = base((62, 50, 40), 4, 543); stains(a, 544, 4, 3, 1.2); T("deep_mud", a)
    a = base((150, 104, 66), 3, 545); a[:, 0] = a[:, 15] = (92, 56, 30); a[(np.arange(16) * 1) % 16, np.arange(16)] = (214, 170, 120); a[np.arange(15), np.arange(15) + 1] = (196, 150, 104); T("copper_mirror", a)
    a = base((122, 108, 96), 5, 536)
    for y in range(16): a[y] *= 1 + .16 * np.sin((np.arange(16)[:, None] * 1.0 + 3 * np.sin(y / 2.5)) * np.pi / 4)
    stains(a, 537, 3, 2.4, np.array((.8, .5, .5))); T("living_wall", a)
    hundreds2()


def hundreds2():
    """Level 151–175。"""
    r = rng(600)
    def disc(a, cy, cx, rad, col, inner=0):
        for y in range(16):
            for x in range(16):
                d = ((y - cy) ** 2 + (x - cx) ** 2) ** .5
                if inner <= d < rad: a[y, x] = col if a.shape[2] == 3 else (*col, 255)
    def rgba(): return np.zeros((16, 16, 4))
    def planks(col, seed, h=4):
        a = base(col, 4, seed); a[h - 1::h] *= .72
        for k in range(16 // h): a[k * h:k * h + h, (k * 7 + 3) % 16] *= .8
        return a
    a = base((64, 40, 22), 4, 601)
    for y0 in (1, 9):
        for x in range(1, 15): a[y0 + (x * 5 % 3 == 0):y0 + 6, x] = [(130, 40, 34), (44, 70, 100), (60, 96, 50), (170, 140, 70), (90, 50, 90)][(x * 7 + y0) % 5]
    a[4:6, 7:9] = (230, 200, 90); T("bookcase_door", a)
    a = rgba(); a[6:16, 7:9] = (236, 226, 200, 255); a[2:6, 7:9] = (255, 180, 60, 255); a[1, 7] = (255, 220, 130, 255); T("fake_candle", a)
    a = rgba()
    for x in range(1, 15):
        h = 6 + int(5 * abs(np.sin(x * 1.3))); a[16 - h:, x] = (240, 120, 30, 255); a[16 - h // 2:, x] = (255, 206, 70, 255); a[16 - h, x] = (190, 60, 20, 255)
    T("paper_fire", a)
    a = rgba(); a[0:5, 6:10] = (238, 206, 186, 255); a[0:2, 5:11] = (110, 64, 34, 255); a[2, 6] = a[2, 9] = (20, 20, 30, 255); a[4, 7:9] = (180, 40, 50, 255); a[5:12, 5:11] = (206, 90, 110, 255); a[5:10, 4] = a[5:10, 11] = (238, 206, 186, 255); a[12:16, 6] = a[12:16, 9] = (238, 206, 186, 255); T("mannequin_doll", a)
    a = base((176, 134, 88), 4, 602); a[0] = a[15] = a[:, 0] = a[:, 15] = (138, 100, 62); a[7:9] = (206, 180, 130); a[11:13, 10:14] = (120, 84, 52); T("cardboard", a)
    a = base((40, 42, 44), 3, 603); a[2:11, 2:14] = (6, 20, 8); a[3:10:2, 3:9] = (70, 230, 110); a[9, 10] = (120, 255, 150); a[12:15, 3:13:2] = (120, 122, 124); T("terminal", a)
    for k, c in enumerate(((90, 150, 250), (250, 220, 40), (240, 40, 40), (110, 250, 30), (250, 50, 220))):
        a = base((8, 8, 10), 2, 604 + k)
        if k == 0: a[2:14, 6:10] = c
        elif k == 1: disc(a, 7.5, 7.5, 6.5, c, 5); disc(a, 7.5, 7.5, 2.6, c)
        elif k == 2:
            for y in range(3, 14): w_ = (13 - y) / 2 + .5; a[y, int(8 - w_):int(8 + w_)] = c
            a[5:7, 7:9] = (8, 8, 10)
        elif k == 3: a[2:14, 2:14] = c; disc(a, 7.5, 7.5, 2.4, (8, 8, 10))
        else:
            for y in range(16):
                for x in range(16):
                    dy, dx = y - 8, x - 7.5; rr = (dy * dy + dx * dx) ** .5; an = np.arctan2(dx, -dy)
                    if rr < 3 + 4 * abs(np.cos(an * 2.5)) ** 2.2: a[y, x] = c
        T(f"symbol_{k}", a)
    a = rgba(); a[6:15, 2:14] = (96, 34, 40, 255); a[7:14, 3:8] = a[7:14, 8:13] = (240, 230, 206, 255); a[7:14, 8] = (170, 150, 120, 255); a[8:13:2, 4:7] = (90, 80, 90, 255); a[11, 9:13] = (120, 40, 140, 255); T("blanche_book", a)
    a = rgba(); a[7:9] = (255, 40, 60, 255); a[6] = a[9] = (180, 10, 40, 255); T("laser", a)
    a = rgba(); a[0:13, 3:13] = (230, 230, 236, 255); a[0, :] = (120, 90, 50, 255); a[4:9, 6:10] = (50, 50, 60, 255); a[13, 3:7] = a[13, 9:13] = (230, 230, 236, 255); T("hung_flag", a)
    a = base((236, 214, 196), 5, 610); stains(a, 611, 5, 3, np.array((1.05, .62, .4))); _speckle(a, 612, 12, 1.3); T("fire_salt_wall", a)
    a = planks((74, 48, 28), 613, 8); a[3, 5:11] = (214, 208, 190); T("stage_floor", a)
    a = base((236, 230, 210), 3, 614); a[0] = a[15] = a[:, 0] = a[:, 15] = (60, 50, 50); a[2:4, 3:13] = a[5:7, 4:12] = (24, 22, 24); a[8:13, 3:7] = (190, 50, 60); a[8:13, 9:13] = (60, 90, 150); T("poster_play", a)
    a = base((206, 24, 26), 4, 615); a[0:3] = (250, 150, 30); a[1, 2:14:3] = (255, 226, 90); a[4:6, 3:13] = (250, 240, 90); a[7, 4:12] = (255, 255, 255); a[9:12, 2:14] = (20, 10, 10); a[10, 3:13] = (250, 130, 30); a[13, 5:11] = (255, 255, 255); T("onslaught_poster", a)
    a = base((186, 184, 176), 3, 616); a[::8] = a[:, ::8] = (140, 138, 132); T("station_tile", a)
    a = base((150, 26, 34), 4, 617); a[1:11, 1:10] = (24, 30, 40)
    for y in (2, 5, 8): a[y:y + 2, 2:9:2] = (220, 180, 70); a[y:y + 2, 3:9:4] = (80, 170, 220)
    a[3:9, 12:14] = (210, 210, 214); a[12:14, 2:9] = (10, 8, 10); T("vending_machine_old", a)
    a = base((90, 96, 108), 3, 618); a[2:10, 2:14] = (20, 60, 110); a[4, 4:12] = a[6, 4:10] = (190, 220, 250); a[11:14, 5:11] = (30, 32, 36); a[12, 6:10:2] = (120, 124, 130); T("sound_kiosk", a)
    a = base((166, 190, 196), 3, 619); a[0] = a[15] = a[:, 0] = a[:, 15] = (110, 116, 120)
    for k in range(3, 12): a[k, 15 - k] = (220, 236, 240); a[k, 14 - k] = (200, 220, 226)
    T("washroom_mirror", a)
    a = base((58, 58, 62), 3, 620); disc(a, 7.5, 7.5, 7.6, (84, 84, 88)); disc(a, 7.5, 7.5, 6.6, (64, 64, 68)); a[4:12:2, 4:12] = (96, 96, 100); a[7:9, 3] = a[7:9, 12] = (12, 12, 14); T("manhole", a)
    a = base((220, 220, 222), 3, 621); a[0:3] = (200, 30, 36); a[4:8, 3:13] = (30, 36, 34); a[5, 4:8] = a[5, 9:12] = (240, 180, 60); a[10:14, 11:13] = (24, 24, 26); a[9, 4:9] = (200, 30, 36); T("gas_pump", a)
    a = planks((196, 156, 106), 622); T("paper_floor", a * np.array((1.02, .98, .94)))
    for nm, c, d in (("washer", (226, 228, 230), (60, 80, 96)), ("dark_washer", (70, 72, 78), (4, 4, 6))):
        a = base(c, 3, 623); a[0:3] *= .86; a[1, 2:5] = (90, 90, 96); a[1, 12:14] = (200, 60, 50); disc(a, 9, 7.5, 5.4, tuple(int(q * .7) for q in c)); disc(a, 9, 7.5, 4.2, d); T(nm, a)
    a = base((150, 148, 142), 4, 625); a[::4] *= .93; a[7, :] *= .92; a[3, 3] = a[3, 12] = a[12, 3] = a[12, 12] = (100, 98, 94); T("concrete_face", a)
    b = a.copy(); stains(b, 626, 6, 4, .62); T("damp_concrete", b)
    a = base((70, 72, 76), 3, 627); a[4:12, 4:12] = (20, 14, 12); a[5:8, 7:9] = (255, 90, 40); a[8:11, 6:10] = (255, 90, 40); T("lift_lamp", a)
    a = base((110, 20, 120), 4, 628); a[0:3] = (255, 200, 40); a[1, 1::3] = (255, 60, 90); a[4:9, 2:14] = (240, 236, 220); a[4:9, 5] = a[4:9, 10] = (40, 20, 40); a[5:8, 3] = a[5:8, 7] = a[5:8, 12] = (220, 30, 40); a[11:13, 3:13] = (250, 170, 40); pass
    a = base((40, 34, 30), 3, 629); g = r.integers(40, 240, (10, 12)); a[2:12, 2:14] = g[..., None]; a[13, 10:13] = (150, 140, 120); T("static_tv", a)
    a = base((70, 132, 56), 5, 630); a[:, 8:] *= 1.12; T("stadium_grass", a)
    T("red_clay", base((176, 92, 58), 6, 631))
    a = base((10, 10, 12), 3, 632); T("cave_mouth", a); T("mine_dark", base((14, 9, 4), 3, 633))
    a = base((170, 156, 128), 5, 634); stains(a, 635, 6, 3.4, np.array((.56, .56, .4))); _speckle(a, 636, 14, .4); T("rotten_plaster", a)
    a = base((84, 112, 88), 3, 637)
    for y, x in ((3, 3), (11, 11)): disc(a, y, x, 3.4, (106, 136, 106), 2); a[y, x] = (130, 156, 124)
    stains(a, 638, 2, 3, .8); T("green_damask", a)
    a = planks((150, 108, 66), 639); a[1::4, 1] = a[1::4, 14] = (90, 90, 94); T("lift_slat", a)
    a = base((120, 200, 230), 6, 640); a[:, ::3] *= 1.15; a[:, 1::5] *= .84; T("falls_bright", a)
    a = base((16, 40, 54), 4, 641); a[:, ::3] *= 1.4; T("falls_deep", a)
    a = base((250, 222, 150), 6, 642); T("cave_end", a)
    a = base((196, 160, 104), 4, 643); a[::8] *= .84; a[:8, 7] *= .84; a[8:, 15] *= .84; T("sepia_cinder", a)
    a = rgba()
    for x in range(16): a[4 + int(2.2 * np.sin(x / 15 * np.pi)), x] = (110, 80, 50, 255)
    a[6:12, 3:13] = (226, 200, 140, 255); a[7, 4:12] = a[10, 5:11] = (90, 50, 30, 255); T("do_not_enter", a)
    hundreds3()


MINE_FONT = {"S": "111100111001111", "A": "010101111101101", "W": "101101101111101", "D": "110101101101110", "C": "111100100100111"}


def hundreds3():
    """Level 176–200。"""
    r = rng(700)
    def rgba(): return np.zeros((16, 16, 4))
    def ell(a, cy, cx, ry, rx, col, inner=0.0):
        for y in range(16):
            for x in range(16):
                d = (((y - cy) / ry) ** 2 + ((x - cx) / rx) ** 2) ** .5
                if inner <= d <= 1: a[y, x] = col if a.shape[2] == 3 else (*col, 255)
    def water(name, c, seed, k=1.2):
        a = base(c, 3, seed)
        for y in range(16): a[y] *= 1 + (k - 1) * np.sin((np.arange(16)[:, None] + 3 * np.sin(y / 2.4)) * np.pi / 4)
        T(name, a)
    def boards(c, seed, n):
        a = base(c, 6, seed); a[:, ::4] *= .7
        for k in range(4): a[(k * 5 + 2) % 16, k * 4:k * 4 + 4] *= .7
        stains(a, seed + 1, n, 3, .8); return a
    T("narrow_cave", base((22, 12, 8), 4, 701)); T("seat_gap", base((16, 2, 4), 3, 702)); T("basement_door", base((8, 6, 6), 3, 703)); T("gallium_cave", base((26, 30, 38), 4, 704))
    a = base((190, 186, 120), 4, 705); a[:, ::2] *= .94; a[0] = a[15] = (44, 60, 44); T("tatami", a)
    a = base((244, 238, 220), 2, 706); a[::5] = a[:, ::5] = (92, 58, 34); T("shoji", a); T("dark_wall_spot", a * .5)
    water("onsen_water", (110, 176, 168), 707); water("not_water", (150, 224, 240), 708, 1.12); water("grey_sea", (124, 128, 130), 709); water("mercury", (196, 200, 208), 710, 1.3); water("sea_current", (70, 150, 200), 711, 1.4); water("wind_wall", (150, 142, 128), 712, 1.35)
    a = base((255, 222, 150), 4, 713); a[::3] *= .88; a[0] = a[15] = (50, 34, 24); T("paper_lantern", a)
    a = rgba(); a[1:15, 5:11] = (150, 40, 70, 255); a[2:9, 1:15] = (150, 40, 70, 255); a[8:10, 5:11] = (230, 190, 90, 255); a[1:8, 7:9] = (240, 236, 226, 255); a[4, 2:4] = a[12, 6:8] = a[6, 12:14] = (250, 190, 210, 255); T("kimono", a)
    a = rgba(); a[13:16, 3:13] = (70, 40, 26, 255); a[4:13, 4] = a[4:13, 11] = (70, 40, 26, 255)
    for k, c in ((5, (40, 40, 46)), (9, (120, 24, 30))): a[k, 1:15] = (*c, 255); a[k, 10:14] = (210, 180, 90, 255)
    T("katana_rack", a)
    T("almond_plaster", base((236, 220, 172), 3, 714))
    for k, cs in enumerate((((190, 40, 50), (240, 240, 240), (40, 80, 160)), ((240, 200, 60), (60, 60, 66), (230, 120, 160)), ((60, 130, 80), (230, 220, 200), (160, 60, 150)), ((240, 130, 50), (90, 150, 210), (30, 30, 34)))):
        a = rgba(); a[0, :] = (150, 152, 156, 255)
        for i, x in enumerate((0, 3, 6, 8, 11, 13)): c = np.array(cs[i % 3]) * (.85 + .3 * r.random()); a[1 + i % 2:12 + (i * 3) % 4, x:x + 3] = (*np.clip(c, 0, 255), 255); a[1 + i % 2:12, x] = (*(c * .7), 255)
        T(f"clothes_{k}", a)
    a = base((120, 122, 124), 5, 716)
    for y, x, s in ((3, 4, 3), (10, 10, 4), (12, 3, 2), (4, 12, 2)):
        for d in range(s): a[y - s + d + 1:y + s - d, x + d] = (40, 200, 130); a[y - s + d + 1:y + s - d, x - d] = (90, 240, 170)
    T("telepath_gem", a)
    for ch, f in MINE_FONT.items():
        a = base((140, 100, 60), 4, 717); a[1:15, 1:15] = (226, 214, 180); c = (30, 110, 50) if ch in "SA" else (190, 30, 30)
        for j in range(5):
            for i in range(3):
                if f[j * 3 + i] == "1": a[3 + j * 2:5 + j * 2, 5 + i * 2:7 + i * 2] = c
        T("mine_sign_" + ch.lower(), a)
    a = base((40, 90, 240), 6, 718); _speckle(a, 719, 10, 1.6); T("blue_cap", a)
    for nm, c in (("yellow_cup", (240, 200, 30)), ("scarlet_cup", (226, 24, 40))):
        a = rgba()
        for cy, cx in ((12, 4), (11, 10), (14, 13)): ell(a, cy, cx, 2.6, 3.2, tuple(int(q * .7) for q in c)); ell(a, cy - 1, cx, 1.4, 2.3, c)
        T(nm, a)
    a = rgba(); a[2:8, 4:12] = (246, 248, 250, 255); a[3, 10] = (180, 184, 190, 255); a[8:12, 3:13] = (250, 252, 254, 255); a[9, 4:12] = (190, 210, 220, 255); a[12:16, 5:11] = (236, 238, 242, 255); T("spotless_toilet", a)
    a = base((226, 236, 238), 2, 720); a[::4] = a[:, ::4] = (190, 206, 212); a[5:11, 5:11] *= 1.06; T("clean_ceiling", a)
    a = base((196, 176, 130), 4, 721); a[0] = a[15] = (110, 84, 50); a[6:10, 3:11] = (40, 36, 30); a[4:12, 10] = (40, 36, 30); a[5:11, 11] = (40, 36, 30); a[7:9, 12] = (40, 36, 30); T("field_signpost", a)
    T("grey_boards", boards((132, 122, 110), 722, 3))
    a = rgba(); a[6:16, 4] = a[5:16, 8] = a[7:16, 12] = (90, 150, 50, 255); a[10, 5:7] = a[12, 9:11] = (90, 150, 50, 255)
    for _ in range(60):
        y, x = r.integers(0, 8), r.integers(1, 15); a[y, x] = (250, 220 + r.integers(-20, 20), 30, 255)
    T("rapeseed", a)
    a = base((104, 72, 56), 6, 724); _bricks(a); stains(a, 725, 4, 4, .7); T("sooty_brick", a)
    a = base((96, 88, 84), 5, 726); a[:, 6:10] = (176, 178, 184); T("rail_iron", a); a = base((60, 70, 110), 4, 727); _speckle(a, 728, 18, 1.4); T("train_seat", a); a = base((44, 96, 60), 4, 729); _speckle(a, 730, 18, 1.4); T("valley_express", a)
    a = base((226, 172, 74), 9, 731); a[:, ::3] *= .86; T("stubble", a)
    a = base((236, 208, 160), 4, 732); _bricks(a); a[2:4, 2:5] = (250, 236, 200); a[10, 9:12] = (180, 110, 70); T("edible_temple", a)
    a = base((210, 216, 222), 2, 733); a[0] = a[15] = a[:, 0] = a[:, 15] = a[7] = a[:, 7] = (240, 240, 240); T("vacant_window", a)
    a = base((70, 72, 78), 3, 734); a[1:7, 3:13] = (20, 40, 50); a[3, 4:11] = (110, 230, 170); a[9:14, 2:14:2] = (200, 200, 200); a[12, 12:14] = (230, 40, 40); T("till", a)
    pal = [((40, 150, 200), (240, 240, 240)), ((220, 60, 50), (250, 210, 60)), ((70, 170, 90), (250, 250, 240)), ((240, 150, 40), (120, 50, 130)), ((230, 220, 210), (60, 80, 160))]
    for k, (c, d) in enumerate(pal):
        a = base((60, 58, 54), 4, 736 + k)
        for y0 in (1, 9):
            for i, x in enumerate(range(0, 16, 4)): q = c if (i + y0) % 2 else d; a[y0:y0 + 6, x:x + 3] = q; a[y0 + 1:y0 + 3, x:x + 3] = d if (i + y0) % 2 else c; a[y0 + 4, x:x + 3] = (250, 250, 250); a[y0 + 4, x + 1] = (10, 10, 10)
        T(f"goods_{k}", a)
    a = base((224, 218, 198), 2, 742); a[7:9] = (186, 182, 166); a[:, 7] *= .9; a[10:13, ::4] = a[10:13, 1::4] = a[10:13, 2::4] = (150, 84, 66); T("school_stripe", a)
    a = base((196, 202, 196), 3, 743); a[0] = a[:, 0] = (172, 178, 172); a[4:7, 6:12] *= 1.1; T("school_floor", a)
    a = base((86, 116, 140), 3, 744); a[:, 0] = a[:, 8] = (50, 70, 86); a[2:5, 2:7] = a[2:5, 10:15] = (64, 88, 108); a[9, 6] = a[9, 14] = (210, 210, 214); T("school_locker", a)
    a = base((206, 200, 180), 3, 745); a[2:11, 2:14] = (30, 50, 90); a[4, 4:10] = a[6, 4:12] = a[8, 4:8] = (170, 210, 240); a[13, 3:12] = (150, 144, 126); T("old_computer", a)
    a = rgba(); a[6:9, 1:14] = (60, 64, 72, 255); a[7, 14:16] = (120, 124, 134, 255); a[9:13, 3:5] = (40, 42, 48, 255); a[9:12, 8:10] = (90, 240, 200, 255); a[5, 6:10] = (30, 32, 36, 255); T("floating_arms", a)
    a = base((116, 74, 54), 6, 746); ell(a, 8, 8, 5.5, 7.4, (70, 40, 28)); ell(a, 8, 8, 4, 6, (190, 150, 120)); ell(a, 8, 8, 2.8, 2.8, (20, 10, 8)); a[7, 7] = (240, 220, 200); T("burl_eye", a)
    a = base((116, 74, 54), 6, 747); ell(a, 8, 8, 5, 7.4, (70, 40, 28)); ell(a, 8, 8, 3.4, 6, (14, 6, 6)); a[5:7, 4:13:2] = (170, 140, 110); T("burl_mouth", a)
    a = base((128, 128, 126), 5, 748); a[2:14, 2:14] = base((144, 144, 142), 4, 749)[2:14, 2:14]; stains(a, 750, 3, 3, np.array((.8, .94, .74))); T("blank_epitaph", a)
    a = base((84, 56, 34), 4, 751); a[2:14, 3:13] = (30, 16, 14); a[3:6, 5:11] = (226, 222, 214); T("empty_place", a)
    a = base((86, 92, 94), 6, 752); stains(a, 753, 5, 3, np.array((.7, .94, .74))); T("wet_stone", a)
    a = base((132, 146, 136), 8, 754); _speckle(a, 755, 26, 1.35); T("metal_turf", a)
    a = base((190, 204, 222), 5, 756)
    for k in range(16): a[k, (k * 5) % 16:(k * 5) % 16 + 3] *= 1.18
    T("gallium", a)
    a = base((178, 184, 190), 14, 757); _speckle(a, 758, 40, .7); _speckle(a, 759, 20, 1.3); T("aluminium_leaves", a)
    a = base((226, 176, 50), 16, 760)
    for k in range(0, 16, 3): a[k, :] *= .72
    ell(a, 8, 8, 4, 5, (120, 80, 20)); a[7:9, 6:10] = (255, 240, 170); T("golden_nest", a)
    a = rgba()
    for x, h in ((2, 6), (4, 10), (7, 8), (9, 12), (12, 7), (14, 9)): a[16 - h:, x] = (*(np.array((160, 172, 176)) * (.8 + .4 * r.random())), 255)
    T("metal_grass", a)
    T("tan_carpet", base((186, 142, 96), 5, 762))
    a = base((186, 142, 96), 5, 763); ell(a, 7.5, 7.5, 7.5, 6, (24, 18, 18)); ell(a, 7.5, 7.5, 6.6, 5.1, (170, 40, 44)); ell(a, 7.5, 7.5, 5.8, 4.3, (206, 168, 120)); a[4:12, 7:9] = (24, 18, 18); a[7:9, 5:11] = (24, 18, 18); T("oval_emblem", a)
    a = base((238, 238, 232), 2, 764); a[:, 0] = (206, 206, 200); a[15] = (120, 90, 70); T("pvc_wall", a)
    def sign(k, f):
        a = base((250, 196, 30), 2, 765); a[0] = a[15] = a[:, 0] = a[:, 15] = (30, 30, 30); f(a); T(f"world_sign_{k}", a)
    K = (20, 20, 20)
    def s0(a): a[10:13, 3:13] = K; a[7:10, 5:11] = K; a[4:7, 7:9] = K
    def s1(a): a[4:7, 3:8] = a[4:7, 9:13] = a[8:11, 3:5] = a[8:11, 6:11] = a[8:11, 12:13] = K
    def s2(a): a[3:9, 5:11] = K; a[8:10, 4:12] = K; a[10:14, 4] = a[10:14, 11] = K
    def s3(a):
        a[1:15, 1:15] = (40, 110, 200)
        for x in range(2, 14): a[int(5 + 1.5 * np.sin(x)), x] = a[int(10 + 1.5 * np.sin(x)), x] = (240, 240, 250)
    def s4(a): a[7:11, 2:14] = K; a[4:7, 4:11] = K; a[11:13, 4:6] = a[11:13, 10:12] = K
    for k, f in enumerate((s0, s1, s2, s3, s4)): sign(k, f)
    a = base((20, 110, 200), 4, 766); a[::3] *= .72; a[:, 0:2] *= .8; a[:, 14:] *= .8; T("plastic_chairs", a)
    for nm, c in (("turquoise", (70, 214, 200)), ("amethyst", (150, 80, 210)), ("carnelian", (206, 36, 30)), ("onyx", (60, 60, 72))):
        a = base(c, 5, 767)
        for y in range(16):
            for x in range(16): a[y, x] *= (.75, 1.0, 1.28, .9)[((x + y) // 5 + (x - y) // 7) % 4]
        T(nm + "_crystal", a)
    a = rgba(); a[8:16, 7:9] = (70, 150, 110, 255); ell(a, 5, 7.5, 5, 5, (150, 210, 255)); ell(a, 5, 7.5, 3, 3, (240, 200, 255)); a[4:6, 7:9] = (255, 255, 230, 255); T("dream_bloom", a)
    a = base((240, 236, 250), 3, 768); ell(a, 8, 8, 6, 6, (214, 206, 240)); ell(a, 8, 8, 3.4, 3.4, (250, 246, 255)); T("dream_pillow", a)
    a = base((150, 66, 62), 7, 769); stains(a, 770, 6, 3, np.array((.6, .4, .44))); a[(np.arange(16) * 3) % 16, np.arange(16)] = (206, 130, 120); T("town_flesh", a)
    a = rgba(); a[0:4, 6:10] = (226, 190, 160, 255); a[0, 6:10] = (80, 56, 36, 255); a[2, 7] = a[2, 9] = (0, 0, 0, 255); a[3, 6:10] = (150, 20, 24, 255); a[4:10, 5:11] = (90, 130, 170, 255); a[4:9, 4] = a[4:9, 11] = (226, 190, 160, 255); a[10:16, 6] = a[10:16, 9] = a[10:16, 7] = (60, 60, 80, 255); T("neighbour", a)
    a = rgba(); a[10:12, 2:14] = (236, 232, 222, 255); a[12:14, 3:13] = (214, 208, 196, 255); a[14:16, 5:11] = (190, 184, 172, 255); a[10, 3:13] = (150, 50, 40, 255); a[11:15, 8] = (60, 50, 46, 255); a[12, 9] = (60, 50, 46, 255); T("cracked_bowl", a)
    twohundreds1()


def twohundreds1():
    """Level 201–212。"""
    r = rng(800)
    a = base((150, 96, 190), 7, 801); _speckle(a, 802, 20, 1.2); T("violet_sand", a)
    T("sky_grid", base((250, 246, 255), 1, 803))
    for k, (n, c) in enumerate((("gold", (255, 206, 90)), ("orange", (255, 146, 70)), ("pink", (255, 92, 140)))): T("sun_" + n, base(c, 2, 804 + k))
    def board(seed):
        a = base((36, 52, 44), 3, seed); q = rng(seed)
        for _ in range(4): y, x = q.integers(0, 15), q.integers(0, 9); a[y, x:x + 7] *= 1.25
        return a
    T("chalkboard", board(810)); W = (222, 224, 218)
    a = board(811)
    for y, n in ((3, 11), (7, 9), (11, 12)):
        for x in range(2, 2 + n):
            if (x * 7 + y) % 5: a[y + (x * 3) % 3 - 1, x] = W
    T("chalk_text_0", a)
    a = board(812)
    for y, n in ((4, 12), (10, 8)):
        for x in range(1, 1 + n):
            if (x + y) % 4: a[y + (x * 5) % 4 - 1, x] = W; a[y + (x * 2) % 3, x] = W
    T("chalk_text_1", a)
    a = board(813); a[7:9, 2:13] = W
    for k in range(4): a[7 - k, 12 - k] = a[8 + k, 12 - k] = W
    T("chalk_text_2", a); T("chalk_text_3", a[:, ::-1])
    a = board(814); a[0:3] = a[13:] = a[:, 0:3] = a[:, 13:] = (120, 88, 56); _speckle(a, 815, 60, 1.6); T("chalk_frame", a)
    a = base((196, 164, 124), 5, 816)
    for pts in (((0, 5), (4, 6), (7, 3), (8, 0)), ((4, 6), (6, 11), (3, 15)), ((6, 11), (11, 10), (15, 13)), ((7, 3), (12, 4), (15, 2)), ((11, 10), (12, 4))):
        for (y0, x0), (y1, x1) in zip(pts, pts[1:]):
            for s in range(12): a[round(y0 + (y1 - y0) * s / 11), round(x0 + (x1 - x0) * s / 11)] = (92, 66, 44)
    T("cracked_earth", a)
    a = base((206, 194, 164), 6, 817)
    for _ in range(9):
        y, x, n = r.integers(1, 15), r.integers(0, 10), r.integers(3, 7); a[y, x:x + n] = (234, 226, 200); a[y - 1, x] = a[y - 1, x + n - 1] = (234, 226, 200); a[(y + 1) % 16, x:x + n] = (140, 122, 92)
    T("bone_mortar", a); T("bone_well", base((10, 12, 26), 4, 818))
    a = base((250, 200, 40), 2, 819); a[0:2] = a[14:] = (30, 70, 150)
    for x in range(3, 11): h = int(2.6 * np.sin((x - 3) / 7 * np.pi)); a[7 - h:9 + h, x] = (30, 70, 150)
    a[5:11, 12] = (30, 70, 150); a[6:10, 11] = (30, 70, 150); T("chippy_sign", a)
    a = base((92, 92, 94), 4, 820); a[2:5, 2:14] = a[10:13, 2:14] = (236, 200, 40); T("anti_slip", a)
    a = base((226, 222, 212), 3, 821); a[4:12, 4:12] = (250, 250, 250); a[6:10, 6:10] = (170, 60, 40); a[4:12, 2] = a[4:12, 13] = (150, 152, 160); T("dinner_table", a)
    a = base((156, 92, 96), 6, 822)
    for x in range(16): a[:, x] *= .82 + .3 * abs(np.sin(x * 1.1)); a[int(8 + 6 * np.sin(x)), x] *= 1.25
    T("mucosa", a)
    a = base((224, 176, 40), 5, 823); q = base((150, 146, 138), 6, 824)
    m_ = (np.add.outer(np.sin(np.arange(16) * 1.3), np.cos(np.arange(16) * .9)) > .75); a[m_] = q[m_]; T("peeling_yellow", a)
    a = base((62, 72, 104), 4, 825); a[:, 7:9] = (110, 120, 150); T("plane_floor", a)
    twohundreds2()


def twohundreds2():
    """Level 213–225。"""
    r = rng(840)
    a = base((232, 190, 74), 4, 841); T("diner_yellow", a); a = a.copy(); a[3:13, 2:14] = (40, 26, 20); a[4:12, 3:13] = (206, 200, 186); a[7:12, 5:11] = (90, 74, 66); a[5:8, 7:9] = (150, 116, 92); T("diner_photo", a)
    a = base((176, 178, 182), 3, 842); a[2:14, 2:14] = (110, 112, 116); a[4:7, 3:13] = (196, 120, 60); a[8:12, 3:8] = (178, 60, 40); a[8:12, 9:13] = (226, 190, 90); T("hot_plate", a)
    a = base((122, 132, 142), 3, 843); a[0] = a[:, 0] = a[15] = a[:, 15] = (206, 204, 198); a[8, :] = (206, 204, 198)
    for k in range(6): a[2 + k, 12 - k] = (160, 170, 180)
    T("stone_window", a)
    case = lambda s: base((52, 46, 42), 3, s)
    a = case(844)
    for x, h, c in ((2, 7, (150, 92, 58)), (7, 10, (120, 72, 48)), (12, 5, (176, 116, 74))): a[15 - h:15, x:x + 3] = c; a[14 - h, x + 1] = c; a[15 - h + 2, x:x + 3] = (60, 40, 30)
    T("exhibit_pots", a)
    a = case(845); a[2:9, 5:11] = (222, 218, 208); a[9:11, 6:10] = (200, 196, 186); a[11:15, 3:13] = (222, 218, 208); a[4, 6] = a[4, 9] = (150, 146, 138); a[7, 7:9] = (160, 156, 148); T("exhibit_bust", a)
    a = case(846)
    for x in range(2, 14, 2): a[4:12, x] = (226, 218, 196)
    a[7, 1:15] = (226, 218, 196); T("exhibit_bones", a)
    a = case(847); a[2:14, 3:13] = (206, 172, 134); a[5:7, 4:7] = a[5:7, 9:12] = (60, 40, 30); a[10:13, 5:11] = (60, 40, 30); a[10, 5:11] = (236, 226, 206); a[2, 3:13] = (160, 120, 86); T("exhibit_mask", a)
    a = base((255, 160, 80), 2, 848)
    for y in range(16): a[y] = (255 - y * 3, 196 - y * 7, 120 - y * 5)
    a[12:, :] = (74, 50, 46); a[10:12, 3:6] = a[9:12, 10:13] = (74, 50, 46); a[:, 0] = a[0] = a[:, 8] = (54, 36, 26); T("dusk_window", a)
    a = base((196, 198, 202), 3, 849); a[0] = a[:, 0] = (138, 142, 148); a[8, 8:] = a[4:8, 8] = (160, 164, 170)
    for y, x in ((2, 2), (2, 13), (13, 2), (13, 13)): a[y, x] = (110, 112, 118)
    T("station_hull", a)
    a = base((70, 26, 26), 4, 850); a[5:11, 2:14] = (255, 60, 50); T("station_red", a); T("planet_haze", base((70, 130, 200), 5, 851))
    a = base((120, 74, 36), 5, 852); a[::4] = a[:, ::4] = (214, 170, 96); T("solar_panel", a)
    a = base((128, 92, 60), 9, 853); _speckle(a, 854, 26, .7); _speckle(a, 855, 14, 1.35); T("lab_dirt", a); a = a.copy(); a[2:14, 2:14] = (92, 62, 36); a[2:14, 5] = a[2:14, 9] = (60, 38, 22); a[7:9, 11:13] = (170, 172, 176); T("dirt_hatch", a)
    a = base((232, 224, 200), 3, 856); a[3:13, 7:9] = a[7:9, 3:13] = (60, 110, 130); a[6:10, 6:10] = (180, 60, 40); T("museum_map", a)
    def gel(c, alpha, s):
        a = np.zeros((16, 16, 4)); a[..., :3] = base(c, 3, s); a[..., 3] = alpha; return a
    T("gel", gel((70, 190, 160), 96, 857)); T("gel_skin", gel((110, 220, 190), 150, 858)); a = base((120, 230, 200), 4, 859); a[::3] = (170, 250, 224); T("gel_climb", a)
    a = base((150, 122, 74), 14, 860)
    for _ in range(14): y, x = r.integers(0, 16), r.integers(0, 10); a[y, x:x + 6] = (206, 178, 116)
    a[6:10, 5:8] = a[7:11, 9:12] = (190, 226, 226); T("bird_nest", a)
    a = base((246, 247, 249), 1, 861); T("pure_wall", a); a = base((214, 216, 220), 2, 862); a[:, 0] = a[:, 15] = (160, 164, 170); a[7:9, 11:13] = (120, 124, 130); T("sealed_door", a)
    twohundreds3()


def twohundreds3():
    """Level 226–250。"""
    r = rng(900)
    yy, xx = np.mgrid[0:16, 0:16]; dist = np.hypot(yy - 7.5, xx - 7.5)
    def put(a, rows, x0, y0, c):
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch == "#": a[y0 + y, x0 + x] = c
    def cut(rgb): a = np.zeros((16, 16, 4)); a[..., :3] = base(rgb, 6, r.integers(1, 9999)); return a
    T("slam_eye", base((255, 238, 190), 3, 901))
    m_ = base((120, 170, 180), 2, 902)
    for k in range(16): m_[k, (15 - k) % 16] = m_[k, (13 - k) % 16] = (190, 224, 230)
    T("maze_mirror", m_)
    D = {"1": (".#.", "##.", ".#.", ".#.", "###"), "9": ("###", "#.#", "###", "..#", "###"), "6": ("###", "#..", "###", "#.#", "###")}
    a = m_.copy(); put(a, D["1"], 4, 5, (255, 40, 40)); put(a, D["1"], 9, 5, (255, 40, 40)); T("marked_mirror_11", a)
    a = m_.copy(); put(a, D["1"], 1, 5, (255, 40, 40)); put(a, D["9"], 6, 5, (255, 40, 40)); put(a, D["6"], 11, 5, (255, 40, 40)); T("marked_mirror_196", a)
    a = base((214, 184, 126), 6, 903); _speckle(a, 904, 22, .85); a[9:14, 2:6] = (176, 142, 92); a[3:5, 9:14] = (190, 156, 104); T("sand_plaster", a)
    a = cut((176, 142, 96)); ring = (dist < 7) & (((yy * 3 + xx * 5) % 4 < 2) | (abs(dist - 5) < 1)); a[ring, 3] = 255; T("tumbleweed", a)
    for n, c, k in (("closed_sign", (120, 30, 26), 7), ("rick_sign", (150, 84, 40), 11), ("sal_sign", (30, 90, 110), 9)):
        a = base((60, 42, 28), 4, 905 + k); a[3:13, 1:15] = c
        for y in (5, 8, 10): a[y, 3:3 + k] = (240, 226, 190)
        T(n, a)
    for n, c in (("yellow", (240, 206, 70)), ("blue", (80, 150, 240)), ("green", (90, 220, 130))):
        a = base(c, 6, 910); a[(xx + yy) % 7 == 0] = np.minimum(255, np.array(c) * 1.3); a[(xx - yy) % 9 == 0] = np.array(c) * .7; T(n + "_crystal", a)
    def shelf(s): a = base((44, 28, 18), 4, s); a[7] = a[15] = (92, 60, 36); a[:, 0] = a[:, 15] = (92, 60, 36); return a
    a = shelf(911)
    for y in (6, 14):
        for x, c in ((2, (60, 100, 170)), (6, (190, 70, 60)), (10, (220, 210, 190))): a[y - 4:y + 1, x:x + 3] = c; a[y - 5, x + 1] = c
    T("antique_vases", a)
    a = shelf(912)
    for y in (1, 9):
        for x in range(1, 15): a[y:y + 6, x] = [(170, 50, 40), (30, 30, 34), (200, 170, 90), (60, 80, 110), (24, 24, 26)][(x * 3 + y) % 5]
    T("antique_records", a)
    a = shelf(913)
    for y in (2, 10):
        for x in range(1, 15): a[y + x % 3 % 2:y + 5, x] = [(110, 62, 34), (90, 40, 30), (70, 74, 46), (140, 100, 60)][(x // 2 + y) % 4]
    T("antique_books", a)
    a = shelf(914); a[1:7, 2:7] = a[9:15, 9:14] = (120, 76, 40); a[2:5, 3:6] = a[10:13, 10:13] = (236, 226, 196); a[3, 4] = a[11, 11] = (20, 20, 20); a[10:15, 3:6] = (196, 160, 70); T("antique_clocks", a)
    a = base((86, 160, 128), 5, 915); a[::4] = a[:, ::8] = (62, 122, 98); T("bath_tile", a)
    a = base((196, 214, 190), 4, 916)
    for x in range(16): a[int(9 + 2 * np.sin(x / 2.5)):, x] = (96, 158, 146); a[int(12 + np.sin(x / 1.7)):, x] = (60, 120, 116)
    T("sea_mural", a)
    a = base((226, 222, 208), 3, 917)
    for x in range(16): a[int(9 + 5 * abs(np.sin(x * 1.4))):, x] = (170, 164, 146)
    a[5:7, 10:12] = (180, 150, 70); T("melting_door", a)
    a = base((90, 255, 130), 8, 918); a[dist > 6] = (50, 200, 90); T("green_portal", a)
    for n, k in (("ladder", 0), ("bridge", 1), ("ferry", 2)):
        a = base((92, 66, 40), 5, 919 + k); a[:, 3] = a[:, 12] = (200, 172, 116)
        if k < 2: a[2::5 - k, 3:13] = (200, 172, 116)
        else: a[7:9, :] = (200, 172, 116)
        T("knot_" + n, a)
    a = base((22, 22, 26), 3, 922); a[(xx + yy) % 2 == 0] = (34, 34, 40); T("trampoline", a); a = a.copy(); a[0:2] = a[14:] = a[:, 0:2] = a[:, 14:] = (120, 122, 128); a[5:9, 6:11] = (60, 58, 60); T("bare_trampoline", a)
    a = base((250, 240, 150), 2, 923)
    for y, c in ((4, (230, 60, 120)), (7, (60, 120, 220)), (10, (60, 180, 80))): a[y, 2:14:2] = c; a[y + 1, 3:14:3] = c
    T("birthday_sign", a)
    a = base((206, 194, 168), 5, 924); a[5:11, 2:14:3] = (190, 176, 150); a[0] = a[15] = (150, 128, 96); T("campbellville_sign", a)
    a = base((150, 44, 34), 4, 925); a[0:2] = (90, 26, 22); a[12:14] = (226, 200, 130); T("train_side", a)
    T("tar_wall", base((14, 13, 15), 3, 926)); a = base((58, 60, 66), 3, 927); a[(xx + yy) % 8 < 2] = (84, 86, 94); a[(xx - yy) % 8 == 0] = (40, 42, 46); T("patterned_metal", a)
    a = base((30, 40, 50), 3, 928); a[4:12, 2:14] = (110, 140, 150); a[6:10, 4:12] = (170, 200, 200); T("flicker_shop", a)
    a = base((12, 16, 30), 2, 929); a[8:, 1:6] = a[5:, 8:12] = (26, 28, 38); a[9, 3] = a[7, 9] = a[11, 10] = (240, 200, 110); a[:, 0] = a[0] = (50, 50, 54); T("night_window", a)
    a = base((20, 34, 40), 3, 930); a[dist < 6] = (236, 232, 200); a[dist < 3] = (10, 10, 12); T("lake_eye", a)
    a = base((246, 246, 246), 1, 931); K = (70, 60, 60)
    for x, y in ((3, 2), (10, 8)): a[y:y + 2, x:x + 2] = K; a[y + 2:y + 4, x] = K; a[y + 3, x - 1:x + 3] = K; a[y + 4, x - 1] = a[y + 4, x + 1] = K
    T("stickman_frame", a)
    a = base((216, 204, 176), 3, 932); K = (120, 92, 62)
    for x, y in ((3, 4), (10, 9)): a[y:y + 2, x:x + 3] = K; a[y - 2, x - 1] = a[y - 3, x + 1] = a[y - 2, x + 3] = K
    T("mud_paws", a)
    def stone(s): a = base((150, 150, 148), 6, s); a[0, :3] = a[0, 13:] = (110, 110, 108); return a
    a = stone(933); a[8:10, 6:10] = K; a[6, 5] = a[5, 7] = a[6, 10] = K; T("pet_grave", a)
    a = stone(934)
    for y, n in ((4, 8), (7, 10), (9, 6)): a[y, 3:3 + n] = (60, 60, 60)
    T("your_grave", a)
    a = base((104, 30, 44), 7, 935)
    for x in range(16): a[(np.arange(16) + int(3 * np.sin(x / 2.3))) % 5 == 0, x] = (62, 14, 26)
    T("rot_flesh", a); a = a.copy()
    for x in range(16): a[int(7 + 3 * np.sin(x / 2.5)):int(10 + 3 * np.sin(x / 2.5)), x] = (206, 84, 110)
    T("rot_vein", a)
    a = base((60, 62, 66), 3, 936); a[2:14, 3:13] = (236, 230, 210)
    for y in range(4, 13, 2): a[y, 4:4 + 5 + y % 4] = (180, 60, 80)
    a[2, 8] = (220, 40, 40); T("pinned_note", a); a = base((8, 8, 10), 1, 937); a[5:11, 5:11] = (220, 214, 196); a[7, 6:9] = a[9, 7:10] = (170, 160, 140); T("crumpled_note", a)
    a = base((178, 124, 72), 5, 938); a[::4] = (140, 92, 50); a[1:4, 5] = a[5:8, 11] = a[9:12, 3] = a[13:, 9] = (140, 92, 50); T("gallery_floor", a)
    a = base((128, 126, 118), 8, 939); _speckle(a, 940, 26, .75); _speckle(a, 941, 12, 1.25); a[11:14, 3:8] = (104, 116, 84); T("henge_stone", a)
    T("tree_hollow", base((14, 9, 6), 3, 942)); a = base((206, 198, 180), 3, 943); a[:, ::4] = (190, 178, 154); a[7:9, 1::4] = (160, 130, 90); T("pa_wall", a)
    a = base((108, 82, 56), 6, 944); a[::5] = (66, 48, 32); T("shed_floor", a)
    a = cut((22, 22, 26)); a[1:5, 6:10, 3] = 255; a[5:16, 4:12, 3] = 255; a[1:5, 6:10, :3] = (150, 140, 136); T("mourner", a); T("twin_star", base((255, 250, 226), 2, 945))
    a = cut((150, 160, 90)); 
    for x in (3, 7, 10, 13): a[1 + x % 4:, x, 3] = 255
    a[1:5, 7:9, 3] = 255; a[1:5, 7:9, :3] = (190, 170, 120); T("reed", a)
    a = cut((96, 140, 70)); a[2:, 7, 3] = 255; a[6:, 4, 3] = a[5:, 11, 3] = 255; a[1:6, 6:9, 3] = 255; a[1:6, 6:9, :3] = (110, 66, 36); T("cattail", a)
    twohundreds4()


def twohundreds4():
    """Level 251–275。"""
    r = rng(950)
    yy, xx = np.mgrid[0:16, 0:16]; dist = np.hypot(yy - 7.5, xx - 7.5)
    heart = np.array([[c == "#" for c in s] for s in (".##..##.", "########", "########", "########", ".######.", "..####..", "...##...")])
    def cut(rgb): a = np.zeros((16, 16, 4)); a[..., :3] = base(rgb, 6, r.integers(1, 9999)); return a
    def noise(d, s): g = rng(s).integers(d, 256, (16, 16)); return np.repeat(g[..., None], 3, 2).astype(float)
    a = base((92, 54, 52), 5, 951); a[::4] = (60, 36, 36); a[4:11, 4:12][heart] = (196, 70, 84); T("heart_wall", a)
    a = base((80, 20, 30), 3, 952); a[4:11, 4:12][heart] = (255, 150, 160); T("heart_lamp", a)
    a = base((70, 84, 58), 7, 953)
    for x in range(16): a[(np.arange(16) + x * 2) % 7 == 0, x] = (112, 140, 76)
    T("vine_pillar", a)
    a = base((70, 60, 110), 8, 954); a[(yy + (3 * np.sin(xx / 2.5)).astype(int)) % 6 < 2] = (120, 104, 166); T("breathing_planet", a)
    a = base((28, 48, 116), 4, 955); a[::8] = (20, 34, 86); T("observatory_blue", a); T("soot", base((62, 60, 60), 7, 956))
    a = base((170, 34, 30), 3, 957); a[2:7, 3:13] = (50, 60, 70); a[9:11, 10:13] = (200, 200, 200); a[0] = a[:, 0] = a[:, 15] = (110, 20, 20); T("truck_door", a)
    a = cut((150, 52, 48)); a[1:15, 5:11, 3] = 255; a[3:13, 3:13, 3] = 255; a[4:11, 6:8, :3] = (226, 190, 176); T("hung_meat", a)
    a = base((10, 10, 16), 2, 958)
    for x in range(16): a[:, x] = [(200, 50, 70), (30, 30, 50), (60, 200, 110), (110, 70, 220), (230, 210, 150)][(x + int(2 * np.sin(x))) // 2 % 5]
    a[::3] *= .6; T("glitch_screen", a)
    a = cut((74, 104, 62)); a[7:, 7, 3] = a[9:, 4, 3] = a[8:, 11, 3] = 255
    for x, y in ((7, 4), (4, 7), (11, 6)): a[y - 1:y + 2, x - 1:x + 2] = (138, 86, 190, 255); a[y, x] = (240, 220, 110, 255)
    T("violet", a)
    a = base((132, 18, 22), 14, 959); _speckle(a, 960, 40, .6); T("wet_red_carpet", a); a = a.copy(); a[dist < 6] = a[dist < 6] * .4 + np.array((70, 80, 44)) * .6; T("carpet_mold", a)
    a = np.zeros((16, 16, 4)); a[..., :3] = (90, 255, 140); a[..., 3] = 170 + 50 * np.sin(xx / 16 * 2 * np.pi * 2); T("aurora", a)
    for n, c in (("punish", (170, 40, 50)), ("privacy", (120, 70, 170)), ("space", (40, 80, 190)), ("peace", (110, 200, 190)), ("plain", (50, 110, 230))):
        a = base(c, 4, 961); a[dist > 7] = np.array(c) * .75; a[3:6, 4:7] = np.minimum(255, np.array(c) * 1.4); T("concept_" + n, a)
    a = np.zeros((16, 16, 4)); a[..., :3] = (120, 170, 255); a[..., 3] = 60; a[(xx == 0) | (yy == 0) | (xx == 15) | (yy == 15), 3] = 130; a[2:5, 2:5, 3] = 180; T("bubble_glass", a)
    a = base((226, 70, 210), 3, 962); a[:, 0] = a[:, 8] = (190, 50, 178); T("lovely_pink", a); T("pink_carpet", base((190, 44, 176), 8, 963))
    T("static_window", noise(150, 964)); a = noise(60, 965); a[..., 1] *= .7; T("static_door", a)
    a = base((240, 200, 60), 3, 966); a[1:7, 4:6] = a[1:7, 10:12] = (150, 110, 160); a[6:14, 3:13] = (150, 110, 160); a[8, 5] = a[8, 10] = (200, 20, 20); a[11, 5:11] = (40, 20, 30); T("bun_poster", a)
    a = base((104, 78, 112), 12, 967); _speckle(a, 968, 30, .7); T("bun_fur", a)
    a = base((112, 108, 104), 6, 969)
    for x in range(16): a[:, x] *= [1, .8, 1.1, .9, .72][(x * 7 // 3) % 5]
    T("grey_root", a)
    a = base((130, 146, 146), 6, 970); _speckle(a, 971, 40, .6); a[0] = a[15] = a[:, 0] = a[:, 15] = (74, 56, 40); T("dirty_mirror", a)
    a = base((186, 142, 34), 6, 972); a[::4] = (132, 98, 22); a[0:4, 7] = a[8:12, 7] = a[4:8, 15] = a[12:, 15] = (132, 98, 22); T("mustard_brick", a)
    a = base((206, 190, 140), 4, 973); a[:, 0] = a[:, 15] = (150, 130, 90); a[8:10, 12:14] = (200, 160, 60); T("closed_washroom", a); T("lit_transom", base((255, 226, 120), 3, 974))
    a = base((92, 62, 36), 4, 975); a[:, 10:] = (255, 214, 110); a[:, 9] = (255, 240, 180); T("gold_door_ajar", a); T("red_sun", base((255, 40, 30), 6, 976))
    a = base((96, 98, 104), 4, 977); a[3:11, 2:14] = (10, 24, 12)
    for y in range(4, 10, 2): a[y, 3:3 + 4 + y % 5 * 2] = (70, 230, 90)
    T("steel_breach", a)
    for n, c in (("a", (230, 196, 90)), ("b", (200, 60, 50))):
        a = base((52, 52, 58), 4, 978); a[4:9, 3:8] = c; a[5:8, 4:7] = (52, 52, 58); a[6, 8:14] = c; a[7:9, 11] = a[7:9, 13] = c; T("mine_key_" + n, a)
    twohundreds5()


def twohundreds5():
    """Level 276–300。"""
    r = rng(990)
    yy, xx = np.mgrid[0:16, 0:16]; dist = np.hypot(yy - 7.5, xx - 7.5)
    def cut(): return np.zeros((16, 16, 4))
    def plain(n, c, k=6): T(n, base(c, k, int(r.integers(1, 9999))))
    a = base((112, 6, 10), 10, 991); a[(yy * 2 + (3 * np.sin(xx / 2.2)).astype(int)) % 9 < 2] = (148, 16, 18); T("blood_river", a)
    a = base((206, 190, 158), 8, 992); a[np.hypot(yy % 8 - 3.5, (xx + (yy // 8) * 4) % 8 - 3.5) < 2.7] = (74, 20, 18); T("hive_comb", a)
    a = base((126, 12, 16), 9, 993); a[(xx * 3 + yy) % 13 == 0] = (170, 30, 32); T("red_ooze", a)
    a = base((236, 236, 232), 2, 994); q = r.random((12, 12)) < 0.5; a[2:14, 2:14][q] = (16, 16, 18)
    for y, x in ((2, 2), (2, 10), (10, 2)): a[y:y + 4, x:x + 4] = (16, 16, 18); a[y + 1:y + 3, x + 1:x + 3] = (236, 236, 232)
    T("qr_code", a)
    a = base((226, 184, 30), 3, 995); a[0] = a[15] = a[:, 0] = a[:, 15] = (30, 30, 30)
    for i, rows in enumerate((("###", "..#", "###", "#..", "###"), ("###", "..#", "..#", "..#", "..#"), ("###", "..#", "..#", "..#", "..#"))):
        for y, l in enumerate(rows):
            for x, c in enumerate(l):
                if c == "#": a[5 + y, 2 + i * 4 + x] = (20, 20, 20)
    T("level277_sign", a)
    plain("hermetic_plaster", (150, 106, 62), 8); plain("sand_dust", (164, 132, 88), 9); plain("nightmare_white", (232, 232, 236), 3); plain("scorched_grit", (40, 36, 34), 12)
    a = np.zeros((16, 16, 3)) + (255, 244, 206); a -= dist[..., None] * 5; T("soul_orb", a)
    a = base((66, 104, 82), 4, 996); a[14:] = (46, 74, 58); a[:, 0] = (56, 90, 70); T("gallery_green", a)
    a = base((168, 186, 196), 8, 997); a[(yy * 2 + xx) % 11 < 2] = (236, 246, 252); a[(yy - xx * 2) % 13 == 0] = (70, 84, 94); a[(yy + xx) % 16 == 5] = (40, 50, 58); T("mirror_shard", a)
    a = base((12, 120, 60), 3, 998); a[4:12, 2:4] = a[4, 2:7] = a[8, 2:6] = a[11, 2:7] = 240; a[5:11, 10:13] = 240; a[7:9, 8:15] = 240; T("green_exit", a)
    a = cut(); m = (yy < 7) & (np.hypot(yy - 7, xx - 7.5) < 7); a[m] = (112, 116, 122, 255); a[m & (xx % 4 == 1)] = (86, 90, 96, 255); a[7:15, 7] = (50, 50, 54, 255); a[14, 8:10] = (50, 50, 54, 255); T("grey_umbrella", a)
    for n, c, d in (("grey_wheat", (142, 138, 124), (176, 170, 150)), ("frost_shrub", (62, 84, 104), (120, 156, 180))):
        a = cut()
        for x in range(0, 16, 2):
            t = int(r.integers(1, 6)); a[t:, x] = (*c, 255); a[t:t + 4, x] = (*d, 255); a[t + 1:t + 4:2, min(15, x + 1)] = (*d, 255)
        T(n, a)
    a = base((74, 58, 48), 8, 999); a[:, 7:9] = (54, 42, 34); a[::5] = (90, 72, 58); a[11:14, 2:6] = (110, 40, 36); T("scarecrow_shirt", a)
    a = base((188, 164, 112), 8, 1000); a[5:8, 3:6] = a[5:8, 10:13] = (14, 10, 8); a[11, 3:13] = (30, 18, 12); a[10:13, 4:13:3] = (30, 18, 12); T("scarecrow_face", a)
    a = base((52, 56, 60), 4, 1001); a[(yy + xx) % 4 == 0] = a[(yy - xx) % 4 == 0] = (150, 154, 158); T("mesh_fence", a)
    a = base((20, 40, 90), 3, 1003); cols = [(226, 50, 46), (246, 206, 40), (50, 120, 226), (70, 190, 80), (240, 130, 40), (220, 90, 180)]
    for gy in range(4):
        for gx in range(4):
            c = np.array(cols[int(r.integers(0, 6))]); a[gy * 4:gy * 4 + 4, gx * 4:gx * 4 + 4] = c; a[gy * 4 + 3, gx * 4:gx * 4 + 4] = c * 0.6; a[gy * 4 + 1, gx * 4 + 1] = 250
    T("ball_pool", a)
    a = base((22, 24, 30), 3, 1004); a[::4] = a[:, ::4] = (236, 196, 40); T("play_net", a)
    a = cut(); a[:, 7:9] = (200, 60, 50, 255); a[::3, 7:9] = (150, 36, 30, 255); a[4:7, 5:11] = (240, 200, 60, 255); T("play_rope", a)
    a = base((250, 220, 60), 3, 1005); a[:, 7:9] = (170, 120, 20)
    for y, x in ((4, 3), (4, 5), (4, 10), (4, 12), (9, 2), (10, 3), (11, 4), (11, 5), (11, 10), (11, 11), (10, 12), (9, 13)): a[y:y + 2, x] = (220, 50, 90)
    T("fun_door", a)
    a = base((104, 70, 34), 4, 1006); a[2:14, 2:14] = (70, 90, 120); a[(np.hypot(yy - 8, xx - 7.5) < 4.6)] = (236, 226, 214); a[3:6, 3:5] = a[3:6, 11:13] = (210, 90, 40); a[7, 6] = a[7, 9] = (20, 20, 30); a[8:10, 7:9] = (210, 40, 40); a[11, 6:10] = (120, 20, 30); a[12, 5] = a[12, 10] = (120, 20, 30); T("worried_clown", a)
    a = base((236, 232, 222), 3, 1007); a[2:9, 3:13] = (206, 146, 60); a[3:8:2, 4:12:3] = (150, 90, 30); a[10:, 2:14] = (200, 40, 36); T("fried_snacks", a)
    a = base((96, 92, 100), 7, 1008)
    for y in range(2, 15, 4):
        for x in range(1, 15, 3): a[y:y + int(r.integers(1, 4)), x] = (54, 50, 58); a[y, x:x + int(r.integers(1, 3))] = (54, 50, 58)
    T("monolith", a)
    a = base((96, 16, 24), 6, 1009); a[:, ::4] = (58, 8, 14); a[14:] = (170, 130, 50); T("fallen_curtain", a)
    a = base((30, 30, 32), 4, 1010); a[np.abs(np.abs(xx - 7.5) + np.abs(yy - 7.5) - 6) < 1] = (206, 206, 204); a[dist < 2] = (206, 206, 204); a[::15, ::15] = (206, 206, 204); T("mono_carpet", a)
    a = base((22, 22, 24), 3, 1011); a[2:7, 3:13] = a[9:14, 3:13] = (12, 12, 14); a[8, 12:14] = (190, 190, 190); T("black_door", a)
    a = base((48, 22, 30), 4, 1012); a[(xx + yy) % 8 == 0] = (66, 32, 40); T("dark_cinema", a)
    a = cut()
    for _ in range(16): y, x = int(r.integers(11, 15)), int(r.integers(0, 15)); a[y:y + 2, x:x + 2] = (250, 236, 176, 255)
    T("spilled_popcorn", a)
    for n, c in (("ship_hatch", (96, 108, 112)), ("tower_hatch", (92, 62, 34))):
        a = base(c, 5, int(r.integers(1, 9999))); a[0] = a[15] = a[:, 0] = a[:, 15] = np.array(c) * 0.5; ring = np.abs(dist - 4) < 0.8; a[ring] = np.array(c) * 1.5; a[7:9, 4:12] = np.array(c) * 1.5; T(n, a)
    a = base((240, 240, 236), 3, 1013)
    for _ in range(34): a[int(r.integers(0, 16)), int(r.integers(0, 16))] = cols[int(r.integers(0, 6))]
    T("confetti_container", a)
    a = base((156, 48, 38), 9, 1014); a[(yy * 3 + xx) % 17 == 0] = (112, 30, 26); T("kryok_red", a); a = base((44, 138, 134), 9, 1015); a[(yy * 3 + xx) % 17 == 0] = (26, 100, 100); T("kryok_cyan", a)
    a = cut(); a[2:15, 5:11] = (226, 226, 226, 255); a[5:11, 2:14] = (226, 226, 226, 255); a[3:6, 6:10] = (30, 34, 44, 255); a[5:15, 5] = a[5:15, 10] = (20, 20, 22, 255); a[11:15, 7:9] = 0; a[8:10, 7:9] = (90, 30, 30, 255); T("broken_spacesuit", a)
    a = base((206, 216, 230), 3, 1016); a[dist < 4] = (180, 192, 212); T("snow_angel", a)
    a = base((250, 240, 204), 2, 1017); T("clock_dial", a)
    a = base((104, 58, 36), 8, 1018); a[:, ::5] = (66, 34, 22); a[(yy + xx * 3) % 11 == 0] = (134, 82, 50); T("life_bark", a)
    a = base((38, 84, 30), 16, 1019); a[r.random((16, 16)) < 0.2] = (12, 30, 10); a[r.random((16, 16)) < 0.14] = (98, 150, 60); T("thick_bush", a)
    import textures_300
    textures_300.draw(T, base, rng, BLOCK)


def third():
    r = rng(2100)
    a = base((226, 170, 36), 4, 71); a[3:12, 3:13] = (255, 250, 220); a[3:12, ::3] = (150, 110, 26); a[13:] = (52, 50, 48); T("work_lamp", a)          # 籠罩著的工作燈
    for n, c, s in (("home_sky", (134, 184, 226), 1), ("home_cloud", (236, 240, 242), 2), ("home_hill", (122, 160, 82), 3), ("home_hill_far", (104, 148, 132), 4)):   # 手刷的油漆，看得到筆觸
        a = base(c, 2.5, 80 + s); q = rng(90 + s)
        for y in range(16): a[y] *= 0.985 + 0.03 * q.random()
        for _ in range(5): y, x = q.integers(0, 16), q.integers(0, 10); a[y, x:x + 6] *= 1.035
        T(n, a)
    a = base((206, 184, 104), 4, 95); a[:, ::4] *= 0.93; stains(a, 96, 3, 3, 0.84); T("home_wallpaper", a)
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


def _bricks(a, h=4, w=8, k=0.72):
    a[::h] *= k
    for r_ in range(16 // h):
        a[r_ * h:(r_ + 1) * h, (r_ % 2) * w // 2::w] *= k


def _frame(a, col, t=1):
    a[:t] = a[-t:] = col; a[:, :t] = a[:, -t:] = col


def _peel(a, seed, under, n=5):
    r = rng(seed)
    for _ in range(n):
        y, x = r.integers(0, 14, 2); h, w = r.integers(2, 6, 2)
        for i in range(h):
            for j in range(w):
                if r.random() < .82: a[(y + i) % 16, (x + j) % 16] = np.array(under) + r.normal(0, 5)


def fourth():
    """Level 51–100 的方塊。"""
    r = rng(5100)
    a = base((226, 222, 212), 4, 51)
    for x in range(16):
        y = abs((x % 8) - 4); put(a, [(y + 2, x), (y + 3, x), (y + 10, x), (y + 11, x)], (206, 162, 60))
    T("gold_zigzag", a)
    a = base((14, 12, 16), 3, 52); _speckle(a, 5, 14, 2.6); T("black_ooze", a)
    a = base((128, 104, 78), 7, 53); stains(a, 6, 4, 3, .85); red = (120, 42, 26)
    put(a, [(3, 3), (3, 4), (3, 5), (3, 6), (4, 3), (4, 7), (4, 4), (4, 5), (4, 6), (5, 3), (5, 6), (6, 3), (6, 6), (2, 7), (2, 8), (1, 9)], red)      # 牛
    put(a, [(10, 11), (9, 10), (9, 12), (8, 9), (8, 11), (8, 13), (11, 10), (11, 11), (11, 12), (12, 11), (10, 10), (10, 12), (9, 11)], red)             # 手印
    put(a, [(10, 3), (11, 3), (12, 3), (11, 2), (11, 4), (13, 2), (13, 4), (9, 3)], red); T("cave_painting", a)
    a = base((150, 190, 208), 4, 54); a[:, ::4] *= .95; _speckle(a, 55, 22, .86); _speckle(a, 56, 10, 1.1); T("blue_peeling", a)
    a = base((150, 190, 208), 4, 54); a[:, ::4] *= .95; _peel(a, 55, (112, 104, 88), 5); T("blue_peeling_bad", a)
    a = base((92, 72, 52), 6, 56); a[::4] *= .6; stains(a, 8, 4, 2.6, .66); _peel(a, 57, (44, 34, 24), 2); T("rotten_planks", a)
    a = base((70, 52, 40), 5, 58); _frame(a, (112, 86, 50)); a[4:7, 3:13:2] = (190, 178, 140); a[9:12, 2:14:3] = (170, 60, 44); a *= 1; stains(a, 9, 4, 3, 1.25); T("shop_sign", a)
    a = base((44, 48, 56), 4, 59); a[2:6, 2:7] = (150, 190, 205); a[2:6, 9:14] = (150, 190, 205); a[8:10] = (196, 52, 40); a[11:14, 2:5] = (255, 244, 190); a[11:14, 11:14] = (255, 244, 190); T("train_front", a)
    a = base((112, 66, 48), 8, 60)
    for y in range(16):
        for x in range(16):
            if (x + y) % 8 == 0 and (x // 4 + y // 4) % 2 == 0 or (x - y) % 8 == 0 and (x // 4 + y // 4) % 2: a[y, x] = (76, 48, 38)
    T("herringbone", a)
    a = base((206, 188, 152), 3, 61); _speckle(a, 62, 10, .94); T("diner_wall", a)
    for n, c in (("red_freezer", (188, 34, 30)), ("gold_freezer", (224, 176, 50))):
        a = base(c, 4, 63); _frame(a, tuple(int(v * .6) for v in c)); a[7] = tuple(int(v * .5) for v in c); a[3:6, 12] = (230, 230, 230); a[9:13, 12] = (230, 230, 230); a[2:5, 3:9] = (190, 220, 230); T(n, a)

    def art(name, fn):
        a = base((60, 60, 60), 2, 64); fn(a); _frame(a, (150, 116, 56)); T("art_" + name, a)

    def f(a): a[:] = base((206, 190, 96), 4, 65); a[11:] = (150, 128, 70); a[1:3] = (232, 226, 190); a[4:12, 6:10] = (120, 100, 40); a[2, 5:11] = (255, 255, 240)
    art("yellow", f)
    def f(a): a[:] = base((92, 94, 96), 4, 66); a[11:] = (62, 64, 66); a[2:12, 3:5] = (140, 140, 138); a[2:12, 11:13] = (140, 140, 138); a[2, 6:10] = (250, 250, 230); a[12, 6:10] = (200, 180, 60)
    art("garage", f)
    def f(a): a[:] = base((222, 232, 230), 3, 67); a[::4] = (196, 212, 212); a[10:] = (70, 180, 196); a[12, 2:14:3] = (180, 236, 240); a[4:10, 6:10] = (52, 90, 100)
    art("pool", f)
    def f(a): a[:8] = (150, 164, 172); a[8:] = base((206, 170, 76), 9, 68)[8:]; a[5:8, 10:13] = (120, 50, 36); a[4, 10:13] = (70, 40, 32)
    art("field", f)
    def f(a): a[:3] = (70, 130, 150); a[3:8] = (24, 74, 104); a[8:] = (8, 26, 48); put(a, [(6, 5), (6, 6), (7, 6), (6, 7), (10, 10), (10, 11), (11, 11)], (230, 130, 50))
    art("ocean", f)
    def f(a): a[:8] = (58, 40, 26); a[8:] = (200, 168, 104); a[4, 3:13] = (226, 210, 170); a[3, 5:11] = (226, 210, 170); a[5:9, 4::3] = (214, 196, 156); a[:, :2] = (30, 20, 14)
    art("temple", f)
    def f(a): a[:] = (180, 192, 200); a[4:, 2:5] = (90, 100, 112); a[2:, 6:9] = (112, 120, 130); a[6:, 10:14] = (78, 88, 100); a[6::2, 7] = (240, 220, 140); a[13:] = (60, 62, 66)
    art("city", f)
    def f(a): a[:8] = (120, 186, 236); a[8:] = (40, 130, 176); a[7:10, 4:12] = (110, 170, 76); a[4:7, 7:10] = (240, 238, 228); a[3, 6:11] = (150, 70, 50)
    art("island", f)
    a = base((176, 172, 162), 5, 70)
    for c in ((214, 60, 90), (40, 120, 200), (60, 180, 110), (240, 190, 40), (130, 60, 180), (20, 20, 24)):
        y, x = r.integers(2, 12, 2)
        put(a, [(y + int(2 * np.sin(k)), x + k - 3) for k in range(8)] + [(y + 1 + int(2 * np.sin(k)), x + k - 3) for k in range(8)], c)
    T("graffiti_wall", a)
    a = base((56, 116, 176), 9, 71); a[::3, ::2] *= 1.2; T("plastic_turf_blue", a)
    a = base((150, 118, 74), 5, 72); a[::5] *= .75; _frame(a, (96, 74, 46)); a[3:13, 7:9] = (200, 24, 20); a[4, 6] = a[12, 6] = a[12, 9] = (200, 24, 20); T("red_one_box", a)
    a = base((250, 90, 190), 3, 73); a[:, :3] = (60, 220, 240); a[:, 13:] = (250, 220, 60); a[3:6, 4:12] = (255, 255, 255); a[4, 5:11:2] = (90, 40, 160); a[9:13, 5:11] = (60, 210, 90); put(a, [(10, 6), (11, 7), (10, 8), (9, 9)], (255, 255, 255)); T("member_kiosk", a)
    a = base((216, 214, 206), 4, 74); a[:, ::4] *= .84; stains(a, 11, 5, 2.6, .7); _peel(a, 75, (146, 82, 44), 4); T("shed_wall", a)
    a = base((44, 84, 30), 12, 76); a[2:, 4:12] = (6, 8, 6); a[:3, 6:10] = (6, 8, 6); T("bush_hole", a)
    a = base((96, 90, 82), 6, 77)
    for y in range(16):
        for x in range(16):
            if (y - 8) ** 2 + (x - 8) ** 2 * 1.2 < 38 + r.normal(0, 6): a[y, x] = (6, 5, 6)
    T("wall_hole", a)
    a = base((64, 44, 32), 4, 78)
    for cy, cx in ((4, 4), (4, 12), (12, 4), (12, 12)):
        for y in range(16):
            for x in range(16):
                d = (y - cy) ** 2 + (x - cx) ** 2
                if d <= 9: a[y, x] = (226, 216, 188) if d <= 5 else (124, 92, 44)
        ang = r.random() * 6.28; put(a, [(cy, cx), (cy + round(np.sin(ang)), cx + round(np.cos(ang))), (cy - 1, cx), (cy - 2, cx)], (20, 16, 14))
    T("wall_clock", a)
    a = base((138, 16, 18), 22, 79); _speckle(a, 80, 40, .5); _speckle(a, 81, 16, 1.4); T("blood_leaves", a)
    a = base((158, 58, 58), 9, 82); stains(a, 83, 5, 2.4, .7); _speckle(a, 84, 18, 1.35); T("flesh", a)
    a = base((120, 78, 44), 4, 85); a[7] = a[15] = (74, 46, 26); a[1:7] = np.minimum(a[1:7] * 1.3, 255)
    for i, c in enumerate(((222, 160, 80), (240, 200, 210), (110, 60, 36), (236, 214, 150), (206, 120, 60), (250, 240, 230))):
        y, x = (3 if i < 3 else 11), 1 + (i % 3) * 5; a[y:y + 4, x:x + 4] = c; a[y, x:x + 4] = np.minimum(np.array(c) * 1.15, 255)
    T("pastry_shelf", a)
    b = a.copy(); b[3:7, 6:10] = (120, 160, 60); b[4, 7] = b[5, 9] = (60, 90, 20); b[2, 7] = (90, 120, 50); T("pastry_odd", b)
    a = base((92, 22, 24), 4, 86); _frame(a, (50, 12, 14)); a[3:5, 4:12] = (214, 176, 80); a[7:12, 6:10] = (214, 176, 80); a[8:11, 7:9] = (92, 22, 24); T("origin_book", a)
    a = base((78, 50, 34), 4, 87)
    for cy, cx, c in ((4, 4, (236, 226, 206)), (4, 12, (196, 60, 48)), (12, 4, (220, 180, 70)), (12, 12, (236, 236, 240))):
        a[cy - 3:cy + 3, cx - 2:cx + 3] = c; put(a, [(cy - 1, cx - 1), (cy - 1, cx + 1)], (10, 8, 8)); a[cy + 1, cx - 1:cx + 2] = (40, 10, 10)
    T("mask_wall", a)
    a = base((236, 236, 228), 5, 88); _speckle(a, 89, 14, .8); T("cinema_screen", a)
    a = base((58, 58, 60), 5, 90); _speckle(a, 91, 20, 1.2); T("tunnel_road", a)
    a = clear()
    for cx, top, c in ((4, 7, (80, 255, 190)), (10, 4, (190, 90, 255)), (13, 10, (90, 200, 255))):
        a[top + 2:, cx] = (214, 226, 214, 255); a[top:top + 2, cx - 2:cx + 3] = (*c, 255); a[top - 1, cx - 1:cx + 2] = (*c, 255)
    T("glow_shroom", a)
    a = base((176, 164, 136), 5, 92); _bricks(a, 8, 16, .78); a[3:5, 3:13] = (206, 162, 60); T("temple_stone", a)
    a = base((92, 30, 24), 8, 93); _speckle(a, 94, 30, .7); T("red_soil", a)
    a = base((186, 192, 202), 5, 95); _bricks(a, 4, 8, .74); T("silver_brick", a)
    a = base((110, 14, 26), 3, 96); a[:, :1] = a[:, 15:] = (190, 196, 206); s_ = (210, 216, 226)
    for y, xs in ((6, (4, 5, 6, 9, 10, 11)), (7, range(4, 12)), (8, range(4, 12)), (9, range(5, 11)), (10, range(6, 10)), (11, (7, 8))): put(a, [(y, x) for x in xs], s_)
    put(a, [(5, 3), (4, 2), (3, 2), (2, 3), (3, 4), (5, 12), (4, 13), (3, 13), (2, 12), (3, 11)], s_); T("heart_banner", a)
    a = base((96, 62, 36), 5, 97); a[::4] *= .7; _frame(a, (30, 22, 16)); a[7:9, 2:4] = a[7:9, 12:14] = (150, 150, 154); T("stage_trap", a)
    a = base((206, 150, 78), 14, 130)
    for y in range(0, 16, 5): a[y] *= .72
    for r_, xs in ((1, (3, 11)), (6, (7, 15)), (11, (1, 10))):
        for x_ in xs: a[r_:min(r_ + 4, 16), x_] *= .74
    T("golden_stone", np.clip(a, 0, 255))
    a = base((112, 172, 160), 4, 98); _peel(a, 99, (206, 190, 156), 3); stains(a, 12, 3, 3, .9); T("teal_plaster", a)
    a = base((222, 206, 164), 4, 100); _peel(a, 101, (176, 152, 116), 3); stains(a, 13, 3, 3, .9); T("pale_plaster", a)
    a = base((132, 130, 122), 6, 102); a[1:15, 4:6] = (36, 32, 30); a[1:15, 10:12] = (36, 32, 30); a[1:4, 3] = a[1:4, 12] = (60, 54, 50); T("saola_horn", a)
    a = base((214, 218, 220), 3, 103); _frame(a, (150, 156, 162)); a[4:7, 3:13] = (184, 190, 196); a[10, 3:8] = (60, 90, 150); put(a, [(2, 2), (2, 13), (13, 2), (13, 13)], (96, 100, 106)); T("station_wall", a)
    a = base((70, 74, 82), 3, 104); a[2:7, 2:8] = (14, 26, 34); a[3, 3:7] = (70, 200, 160); a[5, 3:6] = (70, 200, 160)
    for y in (2, 5, 9, 12):
        for x in range(9 if y < 8 else 2, 15, 2): a[y, x] = ((230, 70, 60), (90, 220, 110), (240, 210, 90), (200, 204, 210))[r.integers(0, 4)]
    T("station_console", a)
    a = base((190, 196, 200), 3, 105); _frame(a, (120, 126, 132), 2); a[4:12, 4:12] = (176, 190, 200); a[6:12, 4:6] = (92, 98, 108); a[5:12, 9:12] = (112, 116, 124); a[10:12, 6:9] = (60, 62, 66); a[7, 10] = (250, 226, 140); T("airlock_street", a)
    a = base((120, 160, 128), 3, 106); a[::4] = (92, 124, 100); a[:, ::4] = (92, 124, 100); stains(a, 14, 3, 3, .86); T("bath_tile", a)
    a = base((82, 88, 84), 3, 107); a[7] = (50, 54, 52)
    for cy, cx in ((3, 3), (3, 11), (11, 3), (11, 11)):
        for y in range(16):
            for x in range(16):
                if (y - cy) ** 2 + (x - cx) ** 2 <= 7: a[y, x] = (238, 232, 206)
        put(a, [(cy, cx), (cy - 1, cx), (cy, cx + 1)], (180, 30, 30))
    T("clock_machine", a)
    a = base((206, 116, 44), 5, 108)
    for y in range(16):
        for x in range(16):
            d = abs((y % 8) - 4) + abs((x % 8) - 4)
            if d == 3: a[y, x] = (244, 200, 130)
            if d == 0: a[y, x] = (150, 50, 30)
    T("lace_wall", a)
    a = base((40, 88, 66), 4, 109); a[:, :2] *= .7; a[:, 14:] *= .7; a[7:9, 6:10] = (196, 158, 70); a[3, 7:9] = a[12, 7:9] = (196, 158, 70); T("market_iron", a)
    a = base((216, 216, 204), 3, 110); a[:, ::8] *= .8; a[8] *= .84; put(a, [(y, x) for y in (3, 12) for x in (3, 11)], (150, 150, 144)); stains(a, 15, 2, 2, .85); T("sub_hull", a)
    a = base((216, 216, 204), 3, 111)
    for y, x in ((1, 2), (3, 9), (8, 4), (9, 11)): a[y:y + 5, x:x + 5] = (250, 226, 90); a[y + 1, x + 1:x + 4] = a[y + 3, x + 1:x + 3] = (90, 80, 40)
    T("sticky_notes", a)
    a = base((98, 158, 34), 22, 112); a[:, ::3] *= 1.10; a[::5] *= .92; T("plastic_grass", np.clip(a, 0, 255))
    a = base((214, 186, 138), 4, 113); stains(a, 16, 3, 4, 1.07); a[0] *= .9; a[:, 0] *= .9; T("lobby_marble", a)
    a = base((150, 142, 84), 3, 114); a[:, ::8] *= .96; T("olive_wall", a)
    a = base((150, 142, 84), 3, 115); a[1:15, 2:14] = (110, 100, 56); a[3:13, 4:12] = (190, 182, 124); a[1, 2:14] = (70, 62, 34); T("empty_frame", a)
    a = base((104, 110, 104), 5, 116); a[:, 7:9] = (60, 64, 62); a[1::4, 1:7] *= .8; put(a, [(y, x) for y in (2, 7, 13) for x in (2, 13)], (176, 180, 172)); stains(a, 17, 4, 2, .74); T("blast_door", a)
    a = base((124, 184, 72), 3, 117); a[::4] *= .93; T("clay_grass", a)
    a = base((92, 150, 58), 3, 118); a[::4] *= .93; T("clay_grass_dark", a)
    a = base((240, 226, 190), 3, 119); stains(a, 18, 4, 3, .95); T("clay_cream", a)
    a = base((138, 82, 52), 4, 120); a[3::4] *= .8; T("clay_roof", a)
    a = base((196, 32, 44), 4, 121); _frame(a, (226, 182, 60), 2); a[6:10, 6:10] = (250, 214, 90); T("clay_throne", a)
    a = base((60, 58, 56), 4, 122)
    for y in range(16):
        for x in range(16):
            d, an = np.hypot(y - 7.5, x - 7.5), np.arctan2(y - 7.5, x - 7.5)
            if d < 5 or d < 7.4 and np.sin(an * 8) > 0: a[y, x] = np.array((142, 122, 88)) * (.8 if d > 5 else 1)
            if d < 1.8: a[y, x] = (24, 22, 22)
    T("gear_plate", a)
    a = base((74, 74, 80), 4, 123); a[:, ::8] *= .7
    for x in (2, 5, 11, 13): a[:r.integers(5, 16), x] = (22, 18, 16)
    T("oily_steel", a)
    a = base((28, 70, 190), 12, 124); a[2:14, 7:9] = (150, 190, 255); a[7:9, 2:14] = (150, 190, 255); _frame(a, (200, 206, 216)); T("sapphire_throne", a)
    a = base((150, 122, 88), 5, 125)
    for y, x in ((1, 1), (2, 9), (8, 4), (10, 10)): a[y:y + 5, x:x + 5] = (236, 230, 214); a[y + 1:y + 4, x + 1:x + 4] = (120, 110, 98)
    T("photo_floor", a)
    a = base((250, 208, 40), 3, 126); a[4:12, 2:4] = a[4:12, 6:8] = a[4:12, 10:12] = (20, 18, 16); a[4, 2:14] = (20, 18, 16); a[11, 6:9] = (20, 18, 16); T("diner_neon", a)
    a = base((178, 84, 40), 9, 127); _speckle(a, 128, 24, .72); _speckle(a, 129, 12, 1.25); T("rust_sand", a)
    a = base((120, 126, 130), 4, 130); _frame(a, (70, 74, 78)); a[3, 3:13] = (30, 32, 34)
    for c in ((214, 60, 90), (40, 120, 200), (240, 190, 40), (60, 180, 110)):
        y, x = r.integers(6, 13), r.integers(2, 9); put(a, [(y + (k % 3) - 1, x + k) for k in range(6)], c)
    T("graffiti_mailbox", a)
    a = base((142, 158, 132), 3, 131); _frame(a, (108, 122, 100)); a[3:13, 3:13] *= .95; a[7:9, 12] = (210, 206, 190); a[:2] = (222, 218, 208); T("sage_cabinet", a)
    a = base((238, 238, 234), 2, 132); a[6] = (190, 190, 188); a[2:5, 13] = a[8:12, 13] = (150, 150, 150)
    for y, x, c in ((2, 3, (220, 60, 50)), (3, 8, (60, 120, 210)), (9, 3, (240, 200, 60)), (11, 8, (70, 170, 90))): a[y:y + 2, x:x + 3] = c
    T("magnet_fridge", a)
    for n, c in (("seat_green", (44, 104, 66)), ("seat_orange", (206, 112, 44)), ("seat_blue", (62, 100, 160))):
        a = base(c, 5, 133); a[::4] *= .9; T(n, a)


def tall_doors():
    tall_door("return_door", (46, 116, 74), 41, window_door, (28, 74, 48))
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
    third(); hundreds()
    fourth()
    print("textures ok")
