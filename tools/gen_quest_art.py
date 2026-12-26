#!/usr/bin/env python3
"""FTB 任務介面的外觀：舊壁紙背景、牛皮紙面板、層級檔案的編號格子，以及主題檔。"""
import os
import random

from PIL import Image, ImageDraw

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "mod", "src", "main", "resources", "assets")
ART = os.path.join(RES, "backrooms", "textures", "gui", "quests")
FONT = {"0": ("111", "101", "101", "101", "111"), "1": ("010", "110", "010", "010", "111"), "2": ("111", "001", "111", "100", "111"),
        "3": ("111", "001", "111", "001", "111"), "4": ("101", "101", "111", "001", "001"), "5": ("111", "100", "111", "001", "111"),
        "6": ("111", "100", "111", "101", "111"), "7": ("111", "001", "010", "010", "010"), "8": ("111", "101", "111", "101", "111"),
        "9": ("111", "101", "111", "001", "111")}

# 層級檔案的格子：1 任務單位 = 48 px。格子 1.5 × 1.75，圖示中心在格子的 (36, 30)
UNIT, CELL_W, CELL_H, COLS, ROWS = 48, 72, 84, 10, 5
GRID = {"width": COLS * CELL_W / UNIT, "height": ROWS * CELL_H / UNIT, "dx": 1.5, "dy": 1.75}
GRID["x"] = GRID["width"] / 2 - 36 / UNIT
GRID["y"] = GRID["height"] / 2 - 30 / UNIT
# FTB 的座標含任務間距（1.75），圖片大小不含（1.5），所以圖要放大 7/6 才對得上
GRID["width"] = round(GRID["width"] * 7 / 6, 4)
GRID["height"] = round(GRID["height"] * 7 / 6, 4)


def wallpaper():
    """Level 0 的壁紙，燈熄掉之後的顏色。左右上下都接得起來。"""
    src = Image.open(os.path.join(RES, "backrooms", "textures", "block", "yellow_wallpaper.png")).convert("L").crop((0, 0, 16, 16))
    lo, hi = src.getextrema()
    r = random.Random(7)
    im = Image.new("RGBA", (64, 64))
    for y in range(64):
        for x in range(64):
            t = (src.getpixel((x % 16, y % 16)) - lo) / max(1, hi - lo)
            k = 0.75 + 0.35 * t + r.uniform(-0.035, 0.035)
            im.putpixel((x, y), (int(58 * k), int(50 * k), int(29 * k), 255))
    return im


def panel():
    """舊檔案夾的紙板。"""
    r = random.Random(11)
    im = Image.new("RGBA", (64, 64))
    for y in range(64):
        for x in range(64):
            k = r.uniform(0.94, 1.05) - (0.05 if y % 8 == 7 else 0)
            im.putpixel((x, y), (int(50 * k), int(40 * k), int(24 * k), 255))
    return im


def number(d, cx, y, s, color, k=3):
    x = cx - (len(s) * 4 - 1) * k // 2
    for ch in s:
        for j, row in enumerate(FONT[ch]):
            for i, on in enumerate(row):
                if on == "1":
                    d.rectangle((x + i * k, y + j * k, x + i * k + k - 1, y + j * k + k - 1), fill=color)
        x += 4 * k


def grid(start):
    im = Image.new("RGBA", (COLS * CELL_W, ROWS * CELL_H), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    for i in range(COLS * ROWS):
        cx, cy = i % COLS * CELL_W + 36, i // COLS * CELL_H + 30
        d.rectangle((cx - 29, cy - 29, cx + 28, cy + 28), fill=(18, 14, 7, 110), outline=(150, 128, 70, 150), width=2)
        number(d, cx, cy + 33, str(start + i), (214, 192, 120, 235))
    return im


THEME = """[*]
background:                 backrooms:textures/gui/quests/wallpaper.png; tile_size=64
chapter_panel_background:   hollow_rectangle:{{widget_border}}; round_edges + backrooms:textures/gui/quests/panel.png; tile_size=64; padding=1
key_reference_background:   backrooms:textures/gui/quests/panel.png; tile_size=64
context_menu:               hollow_rectangle:{{widget_border}}; round_edges + backrooms:textures/gui/quests/panel.png; tile_size=64; padding=1
selected_chapter_highlight_1: #60C8A850
selected_chapter_highlight_2: #28C8A850
text_color:                 #F0E6C4
hover_text_color:           #FFE27A
disabled_text_color:        #A09470
widget_border:              #15100A
widget_background:          #44000000
tasks_text_color:           #E0B84C
rewards_text_color:         #B8C878
quest_view_title:           #F0E6C4
quest_completed_color:      #C8C8DC6E
quest_started_color:        #C8FFD25A
quest_not_started_color:    #96E8DCB0
dependency_line_completed_color:   #B4B450
dependency_line_uncompleted_color: #B4A08C5A
dependency_line_unavailable_color: #64A08C5A
"""


def main():
    os.makedirs(ART, exist_ok=True)
    wallpaper().save(os.path.join(ART, "wallpaper.png"))
    panel().save(os.path.join(ART, "panel.png"))
    for start in range(0, 1000, COLS * ROWS):
        grid(start).save(os.path.join(ART, f"archive_{start:03d}.png"), optimize=True)
    os.makedirs(os.path.join(RES, "ftbquests"), exist_ok=True)
    with open(os.path.join(RES, "ftbquests", "ftb_quests_theme.txt"), "w", encoding="utf-8") as f:
        f.write(THEME)


if __name__ == "__main__":
    main()
