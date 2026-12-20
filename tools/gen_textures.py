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


def yellow_wallpaper():
    a = base((196, 180, 98), 3.5, 1)
    # 細直條紋
    for x in range(16):
        if x % 4 == 0:
            a[:, x] *= 0.93
        elif x % 4 == 2:
            a[:, x] *= 1.03
    # 很淡的菱形花紋
    for y in range(16):
        for x in range(16):
            if (x + y) % 8 == 0 and x % 4 == 2 or (x - y) % 8 == 0 and x % 4 == 2:
                a[y, x] *= 0.95
    # 潮濕水漬
    r = rng(11)
    for _ in range(3):
        cx, cy = r.integers(0, 16, 2)
        for y in range(16):
            for x in range(16):
                d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
                if d < 2.2:
                    a[y, x] *= 0.94
    save(a, os.path.join(BLOCK, "yellow_wallpaper.png"))


def damp_carpet():
    a = base((158, 136, 74), 9, 2)
    r = rng(21)
    # 地毯纖維：交錯的亮暗點
    for y in range(16):
        for x in range(16):
            if (x * 3 + y * 5) % 7 == 0:
                a[y, x] *= 0.9
    # 濕掉的深色斑塊
    for _ in range(5):
        cx, cy = r.integers(0, 16, 2)
        a[cy, cx] *= 0.78
        a[(cy + 1) % 16, cx] *= 0.85
    save(a, os.path.join(BLOCK, "damp_carpet.png"))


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
    print("textures ok")
