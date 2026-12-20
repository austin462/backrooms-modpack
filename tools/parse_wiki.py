#!/usr/bin/env python3
"""把後室 Wiki 的層級頁面整理成 tools/wiki_levels.json（名稱、地形種類、生存難度、出口）。

用法：python3 tools/parse_wiki.py <中文維基 html 資料夾> <英文維基 html 資料夾>
每個資料夾裡是 level-<N>.html；中文維基沒有翻譯的層（內容是 404）改用英文維基。
內容來自後室中文維基／英文維基，依 CC BY-SA 3.0 授權使用。
"""
import html
import json
import os
import re
import sys

from opencc import OpenCC

S2T = OpenCC("s2t").convert
OUT = os.path.join(os.path.dirname(__file__), "wiki_levels.json")

# ---------- 地形種類：在描述開頭找關鍵字，越前面出現的越重要 ----------
KINDS = [
    ("OCEAN", r"海洋|大海|海水|海面|无边的海|ocean|\bsea\b"),
    ("FOREST", r"森林|树林|丛林|林地|forest|woods|jungle"),
    ("DESERT", r"沙漠|沙丘|desert|dunes"),
    ("SNOW", r"雪原|冰原|冰川|暴风雪|积雪|tundra|snowfield|blizzard|frozen"),
    ("CITY", r"城市|街道|城镇|小镇|街区|city|town|streets?\b"),
    ("FIELD", r"草原|田野|草地|平原|麦田|field|meadow|grassland|plains"),
    ("CAVE", r"洞穴|岩洞|洞窟|矿井|矿洞|cave|cavern|mine shaft|mines?\b"),
    ("HOTEL", r"酒店|旅馆|宾馆|hotel|motel"),
    ("OFFICE", r"办公|office"),
    ("MALL", r"商场|超市|购物中心|商店|mall|supermarket|store"),
    ("SCHOOL", r"学校|教室|school|classroom"),
    ("HOSPITAL", r"医院|病房|hospital|clinic|asylum"),
    ("WAREHOUSE", r"仓库|warehouse|storage facility"),
    ("INDUSTRIAL", r"工厂|管道|机器|锅炉|factory|industrial|pipes|machinery"),
    ("POOL", r"泳池|游泳池|pool"),
    ("HOUSE", r"房屋|住宅|公寓|房子|house|apartment|home"),
    ("LIBRARY", r"图书馆|书架|library|bookshel"),
    ("DARK", r"黑暗|漆黑|虚空|darkness|pitch.black|\bvoid\b"),
    ("LIMINAL", r"房间|走廊|墙纸|壁纸|rooms?\b|hallways?|corridors?|wallpaper"),
]
OUTDOOR = {"OCEAN", "FOREST", "DESERT", "SNOW", "CITY", "FIELD"}
NIGHT = r"夜晚|黑夜|夜空|月亮|永夜|night|moon"
FOG = {"LIMINAL": 0x6B6237, "OFFICE": 0x8A8F94, "HOTEL": 0x3A1A14, "MALL": 0xC8C8C8, "SCHOOL": 0x8A8F84,
       "HOSPITAL": 0xC8D4D4, "WAREHOUSE": 0x2E2E2E, "INDUSTRIAL": 0x1C120C, "POOL": 0xBFE3EA, "HOUSE": 0x6E6250,
       "LIBRARY": 0x3A2410, "DARK": 0x000000, "CAVE": 0x070707, "CONCRETE": 0x4A4A4A, "FIELD": 0xB8C4D0,
       "FOREST": 0x5A6058, "DESERT": 0xD8C890, "SNOW": 0xE0E8F0, "OCEAN": 0x0E2A3A, "CITY": 0xB8C4D0}
FAR = {"DARK": 16, "CAVE": 28, "WAREHOUSE": 64, "MALL": 96, "FIELD": 160, "DESERT": 128, "OCEAN": 96, "CITY": 160, "SNOW": 64}


def page_text(raw):
    m = re.search(r'id="page-title">(.*?)</div>', raw, re.S)
    title = html.unescape(re.sub(r"<[^>]+>", "", m.group(1))).strip() if m else ""
    i = raw.find('id="page-content"')
    j = raw.find('id="page-info"', i)
    body = raw[i:j if j > 0 else None]
    body = re.sub(r"<script.*?</script>|<style.*?</style>", "", body, flags=re.S)
    tags = re.findall(r'<a href="/system:page-tags/tag/([^"#]+)', raw)
    # 讓連結文字跟前後文接在同一行
    txt = re.sub(r"</?(a|span|strong|em|b|i|sup|sub|u|s)\b[^>]*>", "", body)
    txt = re.sub(r"<br\s*/?>|</p>|</li>|</h\d>|</div>|</tr>", "\n", txt)
    txt = html.unescape(re.sub(r"<[^>]+>", " ", txt))
    txt = re.sub(r"[ \t\u3000]+", " ", txt)
    txt = re.sub(r"\n\s*", "\n", txt).strip()
    return title, txt, tags


def nickname(title, n):
    m = re.search(r"Level\s*\d+\s*[-–—:：]\s*(.+)$", title)
    if not m:
        return ""
    name = m.group(1).strip().strip("\"“”「」'")
    return name[:24]


def section(txt, starts, ends):
    """取出某個段落：從 starts 的任一標題開始，到 ends 的任一標題為止。"""
    best = -1
    for s in starts:
        for m in re.finditer(r"(^|\n)\s*(" + s + r")\s*[:：]?\s*(\n|$)", txt):
            best = m.end() if best < 0 else best
            break
    if best < 0:
        return ""
    rest = txt[best:]
    cut = len(rest)
    for e in ends:
        m = re.search(r"\n\s*(" + e + r")", rest)
        if m and m.start() < cut:
            cut = m.start()
    return rest[:cut]


def classify(desc, title, tags=()):
    hay = (title + "\n" + " ".join(tags) + "\n" + desc[:900]).lower()
    best, pos = "CONCRETE", 10 ** 9
    for kind, rx in KINDS:
        m = re.search(rx, hay)
        if m and m.start() < pos:
            best, pos = kind, m.start()
    return best


DOOR_STYLES = [("dark_wood", r"深色木|dark wood"), ("wooden", r"木门|木质|木制|wooden"), ("white", r"白色的?门|white door"),
               ("glass", r"玻璃门|glass door"), ("elevator", r"电梯|elevator|lift"), ("stairwell", r"楼梯|stair"),
               ("blue", r"蓝色的?门|blue door"), ("vent", r"通风|vent")]


def how_of(s):
    low = s.lower()
    if re.search(r"门|door|电梯|elevator|hatch|舱口", low):
        style = next((st for st, rx in DOOR_STYLES if re.search(rx, low)), "metal")
        return "door", style
    if re.search(r"切出|切入|穿墙|穿过墙|掉落|跌落|坠落|掉进|跳进|noclip|clip|fall|jump into|dive", low):
        return "noclip", ""
    if re.search(r"走|前往|沿着|穿过|进入|离开|爬|游|跟随|walk|follow|enter|go |head|climb|swim|travel|leave|exit through", low):
        return "threshold", ""
    return "other", ""


def weight_of(s):
    low = s.lower()
    if re.search(r"极少|罕见|极小|很小|小概率|很少|稀有|极低|rare|unlikely|small chance", low):
        return 1
    if re.search(r"有时|偶尔|可能|有几率|有概率|sometimes|occasionally|may|might|chance", low):
        return 3
    if re.search(r"通常|一般|常见|最常|最简单|最快|usually|common|most|easiest|reliabl", low):
        return 6
    return 3


LEVEL_REF = re.compile(r"Level\s*(\d{1,4})(?:\.(\d+))?(?![\d.])", re.I)


ENDS = [r"\+ ?展示", r"\+ ?显示", r"\+ ?打开", r"作者", r"档案", r"附录", r"脚注", r"Footnotes", r"«", r"\+ ?Show", r"Author",
        r"Appendix", r"Discovery", r"Bases", r"基地", r"参见", r"See also", r"Trivia", r"Gallery", r"_cc", r"‡"]
LEAVE = r"离开|出口|返回|回到|通往|通向|带你|送往|送入|传送|去往|前往|抵达|到达|leave|leaving|exit|return|lead|take you|transport|arrive"
ENTRY = r"入口|进入本层|抵达本层|到达本层|进入该层|进入此层|来到本层|entrance|enter this level|reach this level|enter level \d+ by"


def exits_of(txt, n, en):
    sec = section(txt, [r"出口", r"Exits?"], ENDS)
    combined = False
    if not sec.strip() or not LEVEL_REF.search(sec):
        sec = section(txt, [r"入口[与和及、/ ]*出口", r"Entrances? (?:and|&) Exits?", r"Entrance/Exit"], ENDS)
        combined = True
    if not sec:
        return []
    out, seen = [], set()
    for sent in re.split(r"(?<=[。；;!！?？])|\n|(?<=\.)\s+", sec):
        sent = sent.strip(" -•·*")
        if len(sent) < 4:
            continue
        refs = [(int(a), b) for a, b in LEVEL_REF.findall(sent)]
        if not refs:
            continue
        low = sent.lower()
        if combined and (not re.search(LEAVE, low) or re.search(ENTRY, low)):
            continue
        how, style = how_of(sent)
        weight = weight_of(sent)
        desc = re.sub(r"\s+", " ", sent).strip(" ，,。.：:；;")
        if len(desc) > 40:
            desc = desc[:39] + "…"
        for num, sub in refs:
            if num == n and not sub:
                continue
            to = f"level_{num}" + (f"_{sub}" if sub else "")
            key = (how, style, to)
            if key in seen:
                continue
            seen.add(key)
            out.append({"how": how, "style": style, "to": to, "weight": weight, "desc": desc})
    return out[:12]


def difficulty(txt, tags):
    for t in tags:
        m = re.match(r"(?:生存难度|class-?)(\d)", t)
        if m:
            return int(m.group(1))
    m = re.search(r"(?:生存难度|Survival Difficulty)[^0-9\n]{0,20}(?:等级|Class)?\s*(\d)", txt)
    return int(m.group(1)) if m else -1


def parse(path, n, en):
    raw = open(path, encoding="utf-8", errors="replace").read()
    if raw.strip() == "404" or 'id="page-content"' not in raw:
        return None
    title, txt, tags = page_text(raw)
    desc = section(txt, [r"描述", r"Description"], [r"入口", r"Entrances?", r"基地", r"Bases", r"实体", r"Entities"]) or txt[:1500]
    kind = classify(desc, title, [t for t in tags if not re.match(r'(生存难度|class)', t)])
    night = bool(re.search(NIGHT, desc[:900], re.I))
    cls = difficulty(txt, tags)
    return {
        "n": n, "lang": "en" if en else "cn", "name": nickname(title, n),
        "kind": kind, "outdoor": kind in OUTDOOR, "night": night, "class": cls,
        "exits": exits_of(txt, n, en),
    }


def main():
    cn_dir, en_dir = sys.argv[1], sys.argv[2]
    levels = {}
    for n in range(21, 1000):
        if n == 37:
            continue
        r = parse(os.path.join(cn_dir, f"level-{n}.html"), n, False) if os.path.exists(os.path.join(cn_dir, f"level-{n}.html")) else None
        if r is None and os.path.exists(os.path.join(en_dir, f"level-{n}.html")):
            r = parse(os.path.join(en_dir, f"level-{n}.html"), n, True)
        if r is None:
            r = {"n": n, "lang": "none", "name": "", "kind": "CONCRETE", "outdoor": False, "night": False, "class": -1, "exits": []}
        levels[f"level_{n}"] = r
    json.dump(levels, open(OUT, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
    kinds = {}
    for r in levels.values():
        kinds[r["kind"]] = kinds.get(r["kind"], 0) + 1
    print(len(levels), "levels;", sum(1 for r in levels.values() if r["exits"]), "with exits;",
          sum(len(r["exits"]) for r in levels.values()), "exits;", kinds)
    print("sources:", {k: sum(1 for r in levels.values() if r["lang"] == k) for k in ("cn", "en", "none")})


if __name__ == "__main__":
    main()
