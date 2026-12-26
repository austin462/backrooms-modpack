#!/usr/bin/env python3
"""產生實體的資料、貼圖、語言。由 gen_data.py 呼叫：gen_entities.write(w) → 回傳各語言要加的字串。

- resources/backrooms_entity_models.json  身體樣板（entity_models.py）
- resources/backrooms_entities.json       每個實體的設定（entities_def.py）＋出沒層級
- textures/entity/e_N.png（＋ e_N_glow.png：黑暗中發光的部分）
- 生怪蛋的物品模型
出沒層級：以 Wiki 的「層級頁」為準（Level 0–20、37 見 BY_PAGE，其他見 wiki_entity_levels.json）。
沒有任何層級頁提到的實體，才用牠自己頁面寫的層，而且只給最低的出現權重。寫明沒有實體的層就是沒有。
- resources/backrooms_spawn.json         每一層多久遇到一次敵對實體（分鐘，照 Wiki 寫的實體數量）
"""
import json
import os
import re
import random
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(__file__))
from entity_models import ARCH, PAINT3, SCALE  # noqa: E402
from entity_models2 import PAINT, fill  # noqa: E402
from entities_def import E_LIST, NAMES  # noqa: E402
from entity_traits import FIX, SAY, TALKS, TRAITS  # noqa: E402

PAINT.update(PAINT3)
for _e in E_LIST:   # 有自己身體的（entity_bodies.py）就不用樣板；體型也看那邊
    if f"x{_e['n']}" in ARCH:
        _e.update(arch=f"x{_e['n']}", s=SCALE[_e["n"]])
    _e.update(FIX.get(_e["n"], {}))

HERE = os.path.dirname(__file__)
RES = os.path.join(HERE, "..", "mod", "src", "main", "resources")
TEX = os.path.join(RES, "assets", "backrooms", "textures", "entity")

try:
    from opencc import OpenCC
    T2S = OpenCC("t2s").convert
except ImportError:  # pragma: no cover
    T2S = lambda s: s  # noqa: E731


def rgb(c):
    return np.array(((c >> 16) & 255, (c >> 8) & 255, c & 255), dtype=float)


# ---------------- 貼圖 ----------------

def faces(c):
    """原版方塊 UV 展開：回傳 {面: (u, v, 寬, 高)}。"""
    u, v = c["uv"]
    w, h, d = (int(round(x)) for x in c["s"])
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d),
            "east": (u, v + d, d, h), "front": (u + d, v + d, w, h),
            "west": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}


SHADE = {"top": 1.12, "bottom": 0.72, "east": 0.92, "west": 0.86, "front": 1.0, "back": 0.9}


def pattern(img, rect, pat, base, c2, rnd, face):
    x0, y0, w, h = rect
    for y in range(h):
        for x in range(w):
            px = base.copy()
            n = rnd.random()
            if pat == "fur":
                px *= 0.86 + 0.2 * ((x * 7 + (y // 2) * 3 + int(n * 3)) % 5) / 5
            elif pat == "spots":
                if n < 0.08:
                    px = c2 * 0.9
            elif pat == "flesh":
                if (x + y * 3) % 7 == 0 and n < 0.6:
                    px = px * 0.7 + np.array([60, 0, 0])
            elif pat == "shell":
                px *= 0.82 if y % 3 == 0 else 1.0
            elif pat == "scales":
                px *= 0.85 if (x // 2 + y // 2) % 2 else 1.05
            elif pat == "stripes":
                if y % 4 == 1:
                    px = c2.copy()
            elif pat == "metal":
                if x == 0 or y == 0 or (w > 6 and x == w // 2):
                    px *= 0.8
                if (x in (1, w - 2)) and (y in (1, h - 2)) and w > 4 and h > 4:
                    px = px * 0.6 + 90
            elif pat == "stone":
                if n < 0.06:
                    px *= 0.7
            elif pat == "straw":
                if (x + int(n * 4)) % 3 == 0:
                    px = px * 0.8 + np.array([40, 30, 0])
            elif pat == "carpet":
                px *= 0.9 + 0.15 * ((x + y) % 2)
            elif pat == "vines":
                if (x * 3 + y) % 9 == 0:
                    px = c2.copy()
            elif pat == "wings":
                if face in ("top", "bottom") and (x - w // 2) ** 2 + (y - h // 2) ** 2 < 5:
                    px = c2 * 0.5
                elif (x + y) % 5 == 0:
                    px *= 0.8
            elif pat == "rings":
                if y % 4 == 0:
                    px = c2.copy()
            elif pat == "glitch":
                if n < 0.25:
                    px = rgb(rnd.choice([0xFF00FF, 0x00FF00, 0x00FFFF, 0xFFFFFF]))
            elif pat == "rust":
                if n < 0.2:
                    px = px * 0.7 + np.array([70, 30, 0])
            elif pat == "feathers":
                px *= 0.85 if (x + 2 * y) % 4 == 0 else 1.0
            elif pat == "skin":
                px *= 0.95 + 0.08 * ((x * 13 + y * 7) % 3) / 2
            px *= 0.95 + 0.1 * n                     # 一點雜訊，原版風格
            if x == 0 or y == 0 or x == w - 1 or y == h - 1:
                px *= 0.9                             # 面的邊緣稍暗，輪廓比較清楚
            img[y0 + y, x0 + x, :3] = px
            img[y0 + y, x0 + x, 3] = 255


def put(img, glow, x, y, col, lit):
    if 0 <= y < img.shape[0] and 0 <= x < img.shape[1]:
        img[y, x, :3] = col
        img[y, x, 3] = 255
        if lit is not None:
            glow[y, x, :3] = col
            glow[y, x, 3] = 255


def draw_face(img, glow, rect, e):
    x0, y0, w, h = rect
    style = e["face"]
    gc = rgb(e["glow"]) if e.get("glow") else None
    eye = gc if gc is not None else rgb(0x101010)
    lit = gc
    ey = y0 + max(1, int(h * 0.38))
    es = 2 if w >= 7 else 1                   # 眼睛大小（原版生物多半是 2 格）
    lx, rx = x0 + max(0, int(w * 0.22)), x0 + w - max(0, int(w * 0.22)) - es

    def eye_at(x, y, s=es, col=None):
        col = eye if col is None else col
        for dy in range(s):
            for dx in range(s):
                put(img, glow, x + dx, y + dy, col, lit)
        if gc is None and s >= 2:            # 不發光的眼睛加一點反光
            put(img, glow, x, y, rgb(0xE8E8E8), None)

    if style in ("eyes", "smile"):
        eye_at(lx, ey)
        eye_at(rx, ey)
    if style == "smile":
        my = y0 + int(h * 0.68)
        teeth = rgb(0xF4F4EC) if gc is None else gc
        for x in range(x0 + max(0, w // 8), x0 + w - max(0, w // 8)):
            put(img, glow, x, my, teeth if x % 2 == 0 else rgb(0x050505), teeth if x % 2 == 0 else None)
            if h >= 6:
                put(img, glow, x, my + 1, rgb(0x050505) if x % 2 == 0 else teeth, None if x % 2 == 0 else teeth)
        for end in (x0 + max(0, w // 8) - 1, x0 + w - max(0, w // 8)):
            put(img, glow, end, my - 1, teeth, teeth)
    if style == "hollow":                      # 深黑的眼窩，沒有表情
        sw, sh = (2, 3) if w >= 7 else (1, 2 if h > 4 else 1)
        for x in (lx, rx):
            for dy in range(sh):
                for dx in range(sw):
                    put(img, glow, x + dx, ey - 1 + dy, rgb(0x050505), None)
        if h >= 8:
            for x in range(x0 + w // 2 - 2, x0 + w // 2 + 2):
                put(img, glow, x, y0 + int(h * 0.78), rgb(0x1A0808), None)
    if style == "eye1":
        s = max(2, w // 3)
        cx, cy = x0 + w // 2 - s // 2, y0 + h // 2 - s // 2
        for dy in range(s):
            for dx in range(s):
                put(img, glow, cx + dx, cy + dy, rgb(0xF0F0E8), None)
        eye_at(cx + s // 2 - max(1, s // 4) // 2, cy + s // 2 - max(1, s // 4) // 2, max(1, s // 3), gc if gc is not None else rgb(0x101010))
    if style == "many":                       # 像蜘蛛那樣兩排眼睛
        for row, cnt in ((0, 4), (1, 2)):
            for k in range(cnt):
                x = x0 + int((k + 0.5) * w / cnt) - (es // 2)
                eye_at(x, y0 + int(h * (0.3 + 0.22 * row)), max(1, es - row))
    if style in ("party", "frown"):
        ink = rgb(0x111111)
        cx = x0 + w // 2
        for dx in range(-3, 0):
            put(img, glow, cx + dx - 1, y0 + int(h * 0.38), ink, None)
            put(img, glow, cx + dx - 1, y0 + int(h * 0.55), ink, None)
        mouth = [(1, 0), (2, 1), (2, 2), (2, 3), (1, 4)] if style == "party" else [(2, 0), (1, 1), (1, 2), (1, 3), (2, 4)]
        for dx, dy in mouth:
            put(img, glow, cx + dx, y0 + int(h * 0.3) + dy, ink, None)
    if style == "tv":
        r = random.Random(e["n"])
        for dy in range(1, h - 1):
            for dx in range(1, w - 1):
                v = r.randrange(120, 255)
                put(img, glow, x0 + dx, y0 + dy, np.array([v * 0.8, v * 0.85, v]), True)


def texture(e):
    a = ARCH[e["arch"]]
    if e["arch"] in PAINT:
        return fill(a, e, faces)
    tw, th = a["tex"]
    img = np.zeros((th, tw, 4))
    glow = np.zeros((th, tw, 4))
    c1, c2 = rgb(e["c1"]), rgb(e["c2"])
    rnd = random.Random(e["n"] * 31)
    for p in a["parts"]:
        for i, c in enumerate(p["cubes"]):
            base = c1 if c["c"] == 1 else rgb(e.get("c3", e["c2"])) if c["c"] == 3 else c2
            for fname, rect in faces(c).items():
                pattern(img, rect, e.get("pat"), base * SHADE[fname], c2 * SHADE[fname], rnd, fname)
            if p.get("face") and i == p.get("facecube", 0) and e["face"] != "none":
                draw_face(img, glow, faces(c)["front"], e)
    if e.get("bright"):
        glow = img.copy()
    return img, (glow if glow[:, :, 3].any() else None)


# ---------------- 資料 ----------------

# 補在 BY_PAGE 之外的：藍環鹿放 Level 33（光暈抗病毒血清的材料）；35 笑魘蟄伏其中；93 帳篷裡會生出獵犬與悲屍；
# 215 街上常見獵犬與笑靨；171「疫病」是常見實體混成的一群；212 起降區的實體爆發沒寫是哪幾種，用最常見的
EXTRA_LEVELS = {201: [33], 3: [35, 171, 212, 215], 8: [93, 171, 212, 215], 15: [93, 171, 212], 10: [171, 212]}


# 層級頁自己寫的實體。空的 = 頁面寫明沒有，或沒有提到任何一種
BY_PAGE = {0: [], 1: [3, 5, 6, 8, 10, 15, 16, 17, 25], 2: [3, 4, 5, 8, 9, 10, 15, 16, 24, 36, 75], 3: [3, 4, 5, 6, 8, 9, 10, 11, 15],
           4: [6, 8],                      # 「接近實體絕跡。獵犬和鈍人是唯二可以觀測到的實體」
           5: [4, 8, 10, 16, 24, 75], 6: [], 7: [283, 299], 8: [3, 4, 12, 15, 16, 20, 24, 31, 35, 37],
           9: [3, 4, 7, 8, 10, 13, 15, 22, 24, 63, 96], 10: [], 11: [8, 9], 12: [], 13: [], 14: [], 15: [], 16: [35],
           17: [4, 51, 70, 88, 116], 18: [198], 19: [], 20: [4, 5, 8, 9, 10, 16, 75], 37: [],
           21: [3, 5, 6, 8, 10, 11, 15], 22: [3, 8, 24], 23: [3, 4, 5, 8, 24, 37, 75], 24: [], 25: [],
           26: [67, 109, 110, 167], 27: [], 28: [],   # 28：從別層切進來的實體會立刻解體
           29: [283, 299], 30: [3, 42], 31: [9], 32: [], 33: [3, 6, 8, 10, 24, 201], 34: [3, 8, 10, 24], 35: [], 36: [],
           38: [3, 8, 9, 51, 70, 88, 116], 39: [], 40: [], 41: [], 42: [], 43: [3, 6, 8, 9, 10, 15, 24, 75], 44: [3, 24, 75],
           45: [4, 37], 46: [], 47: [], 48: [], 49: [3, 8, 24], 50: [],
           51: [4, 24, 11, 31], 52: [], 53: [], 54: [3, 8, 10], 55: [], 56: [4, 24], 57: [], 58: [2, 3, 6, 15], 59: [], 60: [3], 61: [],
           62: [4, 8], 63: [], 64: [], 65: [], 66: [], 67: [9], 68: [], 69: [3, 15], 70: [9, 3, 8, 10, 24], 71: [], 72: [],
           73: [2, 3, 4, 5, 6, 8, 10, 24, 31], 74: [], 75: [], 76: [], 77: [16], 78: [15, 6, 4], 79: [], 80: [], 81: [],
           82: [9, 3, 8, 11, 32, 116], 83: [], 84: [3, 8, 9, 10], 85: [], 86: [9, 41], 87: [], 88: [], 89: [], 90: [], 91: [],
           92: [5, 8, 3], 93: [], 94: [32, 3, 10, 8, 4, 24], 95: [], 96: [], 97: [], 98: [], 99: [], 100: []}
# 多久會遇到一次敵對實體（分鐘，中位數）。照層級頁檔案卡上寫的實體數量；沒寫的看生存難度
CARDS = json.load(open(os.path.join(HERE, "level_cards.json"), encoding="utf-8"))
AMOUNT = [(20, "绝迹|无有害|无敌|无实体|无害|无危险|无已知实体|友好|友善|善意|无威胁|温和|消极行为|非实体"), (1, "横行|侵扰|支配|主导|猛攻|强大实体"),
          (1.5, "大量|高数量|渐增|咫尺争端"), (2.5, "中量|中等"), (6, "极少"), (4, "少量|低实体")]


def pace(n):
    if n == 4:      # 「接近實體絕跡」
        return 12
    t = "|".join(CARDS.get(str(n), {}).get("traits", []))
    for minutes, words in AMOUNT:
        if re.search(words, t):
            return minutes
    return {5: 2, 4: 2.5, 3: 3.5}.get(CLASSES.get(n), 4.5)


COMMON = ([3, 10], [8, 15], [3, 5], [8, 24], [10, 15], [3, 8], [6, 4], [5, 8])
# 頁面自己說完全沒有東西的
EMPTY = {12, 15, 25, 27, 36, 37, 39, 42, 55}


def fill_empty(out):
    """名單上沒有敵對實體、但檔案卡沒說「實體絕跡」的層：放最常見的兩種（每層固定），再加無面靈。不然那一層永遠遇不到東西。"""
    by = {d["n"]: d for d in out}
    has = {l for d in out if d["ai"] in HOSTILE for l in d["levels"]}
    added = 0
    for x in range(1000):
        lv = f"level_{x}"
        if lv in has or x in EMPTY or pace(x) >= 20 or CLASSES.get(x) == 0:
            continue
        pick = [3] if x == 0 else COMMON[(x * 7 + x // 10) % len(COMMON)] + [9]      # Level 0：只有停電區裡的笑魘
        for n in pick:
            if lv not in by[n]["levels"]:
                by[n]["levels"].append(lv)
        added += 1
    return added


CLASSES = {int(v["n"]): v["class"] for v in json.load(open(os.path.join(HERE, "wiki_levels.json"), encoding="utf-8")).values()}
FALLBACK = set()
HOSTILE = {"hunter", "stare", "smiler", "angel", "ambush", "burst", "swarm", "trap"}


def closed(x):
    """這一層不接受層級頁以外的實體。"""
    return x == 4 or CLASSES.get(x) == 0 or (x in BY_PAGE and len(BY_PAGE[x]) < 2)


def levels_for(e, wiki, page_levels, existing):
    if e.get("lv"):
        lv = e["lv"]
    else:
        lv = {int(x) for x in page_levels.get(str(e["n"]), []) if int(x) not in BY_PAGE and CLASSES.get(int(x)) != 0}
        lv |= {x for x, es in BY_PAGE.items() if e["n"] in es} | set(EXTRA_LEVELS.get(e["n"], []))
        if not lv:
            FALLBACK.add(e["n"])
            lv = {int(x) for x in wiki.get(str(e["n"]), {}).get("levels", []) if not closed(int(x))
                  and not (CLASSES.get(int(x), {1: 1, 11: 1, 18: 1}.get(int(x), 9)) == 1 and e["ai"] in HOSTILE)}
    return sorted(f"level_{x}" for x in lv if int(x) != 0 and f"level_{x}" in existing)


def write(w, existing_levels):
    os.makedirs(TEX, exist_ok=True)
    wiki = json.load(open(os.path.join(HERE, "wiki_entities.json"), encoding="utf-8"))
    page_levels = json.load(open(os.path.join(HERE, "wiki_entity_levels.json"), encoding="utf-8"))
    models = {k: {"tex": v["tex"], "dims": v["dims"], "fly": v.get("fly", False), "static": v.get("static", False),
                  "parts": v["parts"]} for k, v in ARCH.items() if k in {e["arch"] for e in E_LIST}}
    with open(os.path.join(RES, "backrooms_entity_models.json"), "w", encoding="utf-8") as f:
        json.dump(models, f, ensure_ascii=False, separators=(",", ":"))

    out = []
    langs = [{}, {}, {}]
    for e in E_LIST:
        n = e["n"]
        a = ARCH[e["arch"]]
        img, glow = texture(e)
        Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGBA").save(os.path.join(TEX, f"e_{n}.png"))
        gpath = os.path.join(TEX, f"e_{n}_glow.png")
        if glow is not None:
            Image.fromarray(np.clip(glow, 0, 255).astype(np.uint8), "RGBA").save(gpath)
        elif os.path.exists(gpath):
            os.remove(gpath)
        s = e.get("s", 1.0)
        d = {k: e[k] for k in ("n", "arch", "ai", "hp", "dmg", "spd")}
        d.update(scale=s, w=round(a["dims"][0] * s, 3), h=round(a["dims"][1] * s, 3),
                 fly=a.get("fly", False) or e.get("fly", False), glow=glow is not None, fx=e.get("fx", ""), snd=e.get("snd", "none"),
                 grp=list(e.get("grp", (1, 1))), weight=e.get("w", 2), dark=e.get("dark", False), aura=e.get("aura", 0.0),
                 talk=e.get("talk", False), uniq=e.get("uniq", False), c1=e["c1"], c2=e["c2"],
                 tr={k: v for k, _, v in (t.partition(":") for t in TRAITS.get(n, "").split())}, lines=len(TALKS.get(n, [])),
                 levels=levels_for(e, wiki, page_levels, existing_levels))
        if n in FALLBACK:
            d["weight"] = 1
        out.append(d)
        en, tw = NAMES.get(n) or (wiki[str(n)]["en"], wiki[str(n)]["tw"].strip("“”\"' "))
        for i, nm in enumerate((en, tw, T2S(tw))):
            langs[i][f"entity.backrooms.e_{n}"] = nm
            langs[i][f"item.backrooms.e_{n}_spawn_egg"] = (f"{nm} Spawn Egg", f"{nm}生怪蛋", f"{nm}刷怪蛋")[i]
        w(f"assets/backrooms/models/item/e_{n}_spawn_egg.json", {"parent": "minecraft:item/template_spawn_egg"})
    print("entities: filled", fill_empty(out), "levels")
    for d in out:
        d["levels"].sort()
    with open(os.path.join(RES, "backrooms_entities.json"), "w", encoding="utf-8") as f:
        json.dump(out, f, ensure_ascii=False, separators=(",", ":"))

    rate = {f"level_{x}": pace(x) for x in range(1000)}
    with open(os.path.join(RES, "backrooms_spawn.json"), "w", encoding="utf-8") as f:
        json.dump(rate, f, separators=(",", ":"))

    for i, t in enumerate(TALK):
        for k, line in enumerate(t):
            langs[i][f"backrooms.talk.{k}"] = line
    for n, ls in TALKS.items():
        for k, line in enumerate(ls):
            tw, en = line.split("|")
            for i, x in enumerate((en, tw, T2S(tw))):
                langs[i][f"backrooms.talk.{n}.{k}"] = x
    for k, (tw, en) in SAY.items():
        for i, x in enumerate((en, tw, T2S(tw))):
            langs[i][f"backrooms.e.{k}"] = x
    for i, (g, el) in enumerate(MSG):
        langs[i]["backrooms.talk.garbled"] = g
        langs[i]["backrooms.elevator"] = el
    print(len(out), "entities,", sum(1 for d in out if d["levels"]), "with levels")
    return langs


# 友善實體會說的話（擦了巴別潤唇膏才聽得懂）
TALK = [
    ["You're new here, aren't you? Don't drink anything that isn't almond water.",
     "If you hear laughing, walk the other way. Slowly.",
     "Some doors only open once. Remember which ones.",
     "The lights are louder on this floor. You get used to it.",
     "Have you seen the M.E.G.? They keep records of every exit.",
     "Don't run from the eyes in the dark. Running is what they want.",
     "I used to remember the sky. Now I remember carpet.",
     "Sleep in a room with a door you can lock.",
     "Noclipping is an accident, not a plan.",
     "Everything here wants to be somewhere else. So do you."],
    ["你是新來的吧？除了杏仁水，什麼都別亂喝。",
     "聽到笑聲就往反方向走，慢慢走。",
     "有些門只開一次，記住是哪些。",
     "這層的燈比較吵，久了就習慣了。",
     "你見過 M.E.G. 嗎？他們記錄了每一個出口。",
     "黑暗裡的眼睛，別跑。它們就是在等你跑。",
     "我以前記得天空的樣子，現在只記得地毯。",
     "睡覺要找有門能鎖的房間。",
     "切出是意外，不是計畫。",
     "這裡的東西都想去別的地方，你也是。"],
    ["你是新来的吧？除了杏仁水，什么都别乱喝。",
     "听到笑声就往反方向走，慢慢走。",
     "有些门只开一次，记住是哪些。",
     "这层的灯比较吵，久了就习惯了。",
     "你见过 M.E.G. 吗？他们记录了每一个出口。",
     "黑暗里的眼睛，别跑。它们就是在等你跑。",
     "我以前记得天空的样子，现在只记得地毯。",
     "睡觉要找有门能锁的房间。",
     "切出是意外，不是计划。",
     "这里的东西都想去别的地方，你也是。"],
]
MSG = [("It says something, but you can't make out the words.", "The elevator doors close. The floor indicator spins."),
       ("它說了些什麼，但你聽不懂。", "電梯門關上了，樓層指示燈開始亂轉。"),
       ("它说了些什么，但你听不懂。", "电梯门关上了，楼层指示灯开始乱转。")]
