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


def exit_door():
    a = base((66, 84, 88), 3, 8)
    a[:, 0] *= 0.6
    a[:, 15] *= 0.6
    a[0, :] *= 0.6
    a[2:6, 5:11] = (26, 34, 40)          # 小窗
    a[2, 5:11] = (90, 110, 118)
    a[8, 2:14] = (180, 180, 170)         # 推桿
    a[9, 2:14] = (110, 110, 104)
    for y in range(11, 15):
        a[y, 3] *= 0.85
        a[y, 12] *= 0.85
    save(a, os.path.join(BLOCK, "exit_door.png"))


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


def wooden_door():
    a = base((112, 78, 46), 4, 12)
    for x in range(16):
        a[:, x] *= 1 + 0.04 * np.sin(x * 1.7)        # 木紋
    for (y0, y1) in ((2, 7), (9, 14)):                # 兩片門板
        a[y0, 3:13] *= 0.75
        a[y0:y1, 3] *= 0.75
        a[y1 - 1, 3:13] *= 1.1
        a[y0:y1, 12] *= 1.1
    a[8, 11:13] = (200, 170, 80)                      # 門把
    a[:, 0] *= 0.6; a[:, 15] *= 0.6; a[0, :] *= 0.6
    save(a, os.path.join(BLOCK, "wooden_door.png"))


def white_door():
    a = base((232, 230, 224), 2, 13)
    for (y0, y1) in ((2, 7), (9, 14)):
        a[y0, 3:13] *= 0.86
        a[y0:y1, 3] *= 0.86
    a[8, 11:13] = (150, 150, 150)
    a[:, 0] *= 0.8; a[:, 15] *= 0.8; a[0, :] *= 0.8
    save(a, os.path.join(BLOCK, "white_door.png"))


def glass_door():
    a = base((150, 205, 215), 3, 14)
    for i in range(16):
        if 0 <= 12 - i < 16:
            a[i, 12 - i] = (220, 245, 250)            # 反光斜線
    a[:, 0:2] = (90, 96, 100); a[:, 14:16] = (90, 96, 100); a[0:2, :] = (90, 96, 100); a[14:16, :] = (90, 96, 100)
    a[8, 3:6] = (200, 200, 200)
    save(a, os.path.join(BLOCK, "glass_door.png"))


def elevator_door():
    a = base((150, 152, 156), 3, 15)
    for x in range(16):
        a[:, x] *= 0.95 + 0.05 * ((x % 3) == 0)       # 拉絲金屬
    a[:, 7:9] = (60, 62, 66)                          # 中間的縫
    a[0, :] = (90, 92, 96)
    save(a, os.path.join(BLOCK, "elevator_door.png"))


def stairwell_door():
    a = base((150, 60, 48), 3, 16)                    # 紅色防火門
    a[:, 0] *= 0.6; a[:, 15] *= 0.6; a[0, :] *= 0.6
    a[2:6, 6:10] = (40, 44, 48); a[2, 6:10] = (120, 130, 136)   # 小窗
    a[8, 3:13] = (190, 190, 180)                      # 推桿
    for i in range(4):                                # 樓梯圖示
        a[13 - i, 4 + i * 2:6 + i * 2] = (235, 235, 225)
        a[13 - i:14, 4 + i * 2] = (235, 235, 225)
    save(a, os.path.join(BLOCK, "stairwell_door.png"))


def dark_wood_door():
    a = base((58, 38, 24), 3, 17)
    for x in range(16):
        a[:, x] *= 1 + 0.05 * np.sin(x * 2.3)
    for (y0, y1) in ((2, 7), (9, 14)):
        a[y0, 3:13] *= 0.7
        a[y0:y1, 3] *= 0.7
        a[y1 - 1, 3:13] *= 1.15
        a[y0:y1, 12] *= 1.15
    a[8, 11:13] = (176, 140, 60)
    a[:, 0] *= 0.55; a[:, 15] *= 0.55; a[0, :] *= 0.55
    save(a, os.path.join(BLOCK, "dark_wood_door.png"))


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



def blue_door():
    a = base((52, 92, 170), 3, 24)
    for (y0, y1) in ((2, 7), (9, 14)):
        a[y0, 3:13] *= 0.78
        a[y0:y1, 3] *= 0.78
        a[y1 - 1, 3:13] *= 1.12
        a[y0:y1, 12] *= 1.12
    a[8, 11:13] = (210, 210, 210)
    a[:, 0] *= 0.6; a[:, 15] *= 0.6; a[0, :] *= 0.6
    save(a, os.path.join(BLOCK, "blue_door.png"))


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


if __name__ == "__main__":
    wooden_door()
    white_door()
    glass_door()
    elevator_door()
    stairwell_door()
    blue_door()
    dark_wood_door()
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
    exit_door()
    exit_sign()
    noclip_block()
    almond_water()
    for fn in SECOND:
        fn()
    neon("neon_pink", (255, 70, 190)); neon("neon_cyan", (60, 230, 255))
    neon("neon_green", (90, 255, 110)); neon("neon_orange", (255, 150, 40))
    print("textures ok")
