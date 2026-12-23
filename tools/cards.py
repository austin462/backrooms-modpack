"""層級檔案卡：Wiki 每一頁開頭的「生存難度」框。

資料在 level_cards.json（parse_cards.py 從 Wiki 整理，簡體）。這裡負責轉成三種語言、畫出標頭圖。
"""
import colorsys
import hashlib
import json
import os
import re

from opencc import OpenCC
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
CARDS = {int(k): v for k, v in json.load(open(os.path.join(HERE, "level_cards.json"), encoding="utf-8")).items()}
S2T = OpenCC("s2tw").convert
ART = os.path.join(HERE, "..", "mod", "src", "main", "resources", "assets", "backrooms", "textures", "card")
FONT = "/usr/share/fonts/truetype/wqy/wqy-zenhei.ttc"
W, H = 720, 96

# 等級 → (標頭 簡中, 標頭 英文, 主色 RGB, 三個特徵 英文)。中文特徵已經在 level_cards.json 裡
CLASS = {
    "0": ("等级 0", "Class 0", (247, 227, 117), "Safe|Secure|Devoid of entities"),
    "1": ("等级 1", "Class 1", (255, 201, 14), "Safe|Secure|Minimal entity count"),
    "2": ("等级 2", "Class 2", (245, 156, 0), "Unsafe|Secure|Low entity count"),
    "3": ("等级 3", "Class 3", (249, 90, 0), "Unsafe|Unsecure|Medium entity count"),
    "4": ("等级 4", "Class 4", (254, 23, 1), "Unsafe|Unsecure|High entity count"),
    "5": ("等级 5", "Class 5", (175, 6, 6), "Unsafe|Unsecure|Entity infestation"),
    **{f"{i}e": (f"等级 {i} - 环境危害", f"Class {i} - Environmental", c, "Environmental hazards|See the description|Few or no entities")
       for i, c in ((1, (255, 201, 14)), (2, (245, 156, 0)), (3, (249, 90, 0)), (4, (254, 23, 1)), (5, (175, 6, 6)))},
    "unknown": ("未定分级", "Undetermined", (84, 84, 84), "Mysterious properties|Unknown information|Undocumented entities"),
    "habitable": ("宜居", "Habitable", (26, 128, 111), "Safe|Sustained communities|Devoid of harmful entities"),
    "deadzone": ("死区", "Deadzone", (96, 22, 20), "Environmental hazards|Strictly uninhabitable|Potential for anomalous entities"),
    "pending": ("等待分级", "Pending", (150, 150, 150), "Safety undetermined|Unsecured|Presence of entities undetermined"),
    "n/a": ("不适用", "N/A", (84, 84, 84), "Non-existent|Devoid of matter|Unfit for life"),
    "amended": ("修正", "Amended", (185, 135, 212), "Unsafe and unsecure|Undocumented entities|Altered files"),
    "omega": ("终结", "Omega", (25, 46, 255), "Hidden documentation|Classified properties|Protected entities"),
    "none": ("尚无纪录", "NO DATA", (70, 70, 70), "Not recorded on the wiki"),
    "other": ("未标示", "Not rated", (110, 100, 80), "The wiki page gives no rating"),
}
NO_TRAITS = {"none": ["Wiki 尚未收录", "安全、稳定、实体都未知"], "other": ["页面没有写等级", "安全、稳定、实体都要自己判断"]}


def rgb(c):
    """自訂等級的顏色：parse_cards 抓到的 CSS 顏色，抓不到就用暗金色。"""
    m = re.findall(r"\d+", c or "")
    if len(m) >= 3 and "#" not in c:
        return tuple(min(255, int(x)) for x in m[:3])
    m = re.search(r"#([0-9a-fA-F]{6})", c or "")
    return tuple(int(m[1][i:i + 2], 16) for i in (0, 2, 4)) if m else (150, 118, 40)


def header(n):
    """(標頭 簡中, 標頭 英文, 顏色)"""
    c = CARDS[n]
    if c["key"] in CLASS and not c["text"]:
        return CLASS[c["key"]][:3]
    t = c["text"].lstrip("：: ") or c["key"].upper()
    short = re.fullmatch(r"[\w?？.\-+]{1,8}", t) and not re.search("[\u4e00-\u9fff]", t)
    return ("等级 " + t if short else t), "Class " + t, rgb(c["color"])


def traits(n):
    """(簡中 list, 英文 list)"""
    c = CARDS[n]
    zh = c["traits"] or NO_TRAITS.get(c["key"], NO_TRAITS["other"])
    std = CLASS.get(c["key"])
    same = std and any(o["key"] == c["key"] and o["traits"] == zh for m, o in CARDS.items() if m != n) if c["traits"] else True
    return zh, std[3].split("|") if std and same else zh


def bright(c):
    """深色的等級在任務書的暗底上看不清楚，文字用亮一點的版本。"""
    h, s, v = colorsys.rgb_to_hsv(*(x / 255 for x in c))
    return tuple(round(x * 255) for x in colorsys.hsv_to_rgb(h, min(s, .75), max(v, .8)))


def draw(text, color):
    """深紅外框＋往右漸亮成等級顏色的長條。回傳材質路徑；同樣的標頭只畫一次。"""
    name = hashlib.sha1(f"{text}{color}".encode()).hexdigest()[:12]
    p = os.path.join(ART, name + ".png")
    if not os.path.exists(p):
        im = Image.new("RGB", (W, H), (58, 12, 12))
        d = ImageDraw.Draw(im)
        dark = tuple(round(x * .28) for x in color)
        for x in range(8, W - 8):
            f = ((x - 8) / (W - 16)) ** 1.4
            d.line([(x, 8), (x, H - 9)], fill=tuple(round(a + (b - a) * f) for a, b in zip(dark, color)))
        d.rectangle([4, 4, W - 5, H - 5], outline=(128, 34, 30), width=2)
        size = 46
        while (font := ImageFont.truetype(FONT, size)).getlength(text) > W - 60:
            size -= 2
        d.text((28, H / 2), text, font=font, anchor="lm", fill=(255, 250, 235), stroke_width=3, stroke_fill=(20, 6, 6))
        im.quantize(96).save(p, optimize=True)
    return f"backrooms:textures/card/{name}.png"


def reset():
    os.makedirs(ART, exist_ok=True)
    for f in os.listdir(ART):
        os.remove(os.path.join(ART, f))


def page(n, lang):
    """任務說明最上面的卡片：標頭圖、三個特徵、介紹。"""
    zh, en, color = header(n)
    tz, te = traits(n)
    conv = S2T if lang == "zh_tw" else (lambda s: s)
    title = "Survival Difficulty: " + en if lang == "en_us" else conv("生存难度：" + zh)
    esc = lambda s: s.replace("\\", "").replace("&", "\\&").replace("{", "(").replace("}", ")")  # noqa: E731
    dot = "&#%02X%02X%02X◆&r " % bright(color)
    out = [f"{{image:{draw(title, color)} width:210 height:28 align:center}}", ""]
    out += [dot + "&l" + esc(t if lang == "en_us" else conv(t)) + "&r" for t in (te if lang == "en_us" else tz)]
    # 遊戲只在空格換行，中文裡的空格要換成不斷行空格，不然「Level 41」會被拆成兩行
    intro = re.sub(r" +([，。、；：])", r"\1", CARDS[n]["intro"]).replace(" ", "\u00a0")
    if lang == "en_us":
        return out
    return out + ["", esc(conv(intro)) if intro else conv("中文\u00a0Wiki\u00a0目前没有这一层的页面。你看到的一切，都还没有人写下来。")]


def chat(n):
    """進入層級時聊天欄那一行：(en, zh_tw, zh_cn)"""
    zh, en, _ = header(n)
    tz, te = traits(n)
    cn = f"生存难度：{zh}　◆ " + "　◆ ".join(tz)
    return f"Survival Difficulty: {en}  ◆ " + "  ◆ ".join(te), S2T(cn), cn


def colour(n):
    return "%02X%02X%02X" % bright(header(n)[2])
