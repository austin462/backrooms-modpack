#!/usr/bin/env python3
"""把後室 Wiki 的物品頁（object-N）整理成 tools/wiki_objects.json。

用法：python3 tools/parse_objects.py <中文維基 html 資料夾>
內容來自後室中文維基，依 CC BY-SA 3.0 授權使用。
"""
import html
import json
import os
import re
import sys
import urllib.parse

from opencc import OpenCC

S2T = OpenCC("s2t").convert
OUT = os.path.join(os.path.dirname(__file__), "wiki_objects.json")

# 外形（決定貼圖）：越前面越優先
SHAPES = [
    ("KEY", r"钥匙|key"),
    ("BOTTLE", r"水|饮料|汁|液|茶|奶|酒|血清|药剂|汽水|可乐|咖啡|瓶"),
    ("FOOD", r"糖|食|口粮|饼|果|肉|面包|罐头|蛋糕|零食|披萨|汉堡|薯"),
    ("PILL", r"药|胶囊|绷带|针剂|疫苗"),
    ("LAMP", r"灯|蜡烛|手电|火柴|打火机|灯泡|光"),
    ("WEAPON", r"刀|枪|剑|武器|斧|锤|弹|匕首|棍"),
    ("PAPER", r"纸|书|笔记|地图|照片|日记|信|报|卡|票|海报|画"),
    ("DEVICE", r"装置|机|电话|收音|相机|电子|计算|屏幕|遥控|电视|设备|仪|表|钟"),
    ("GEM", r"石|晶|玉|宝|裂片|硬币|骰|珠|金|戒指|项链|水晶"),
    ("TOY", r"玩具|娃娃|球|熊|木偶|人偶|稻草人|面具"),
    ("BOX", r"罐|盒|箱|袋|包"),
    ("CLOTH", r"衣|帽|鞋|手套|围巾|布"),
    ("PLANT", r"花|草|种子|植物|叶|蘑菇|虫"),
]


def text(raw):
    m = re.search(r'id="page-title">(.*?)</div>', raw, re.S)
    title = html.unescape(re.sub(r"<[^>]+>", "", m.group(1))).strip() if m else ""
    i = raw.find('id="page-content"')
    j = raw.find('id="page-info"', i)
    body = raw[i:j if j > 0 else None]
    body = re.sub(r"<script.*?</script>|<style.*?</style>", "", body, flags=re.S)
    body = re.sub(r'<div class="code">.*?</div>', "", body, flags=re.S)
    tags = [urllib.parse.unquote(t) for t in re.findall(r'<a href="/system:page-tags/tag/([^"#]+)', raw)]
    t = re.sub(r"</?(a|span|strong|em|b|i|sup|sub|u|s)\b[^>]*>", "", body)
    t = re.sub(r"<br\s*/?>|</p>|</li>|</h\d>|</div>|</tr>", "\n", t)
    t = html.unescape(re.sub(r"<[^>]+>", " ", t))
    t = re.sub(r"[ \t\u3000]+", " ", t)
    lines = [l.strip() for l in t.split("\n")]
    out = []
    for l in lines:
        if not l or re.search(r"[{};]|^--|^/\*|\*/|^@import|^#", l):
            continue
        out.append(l)
    t = "\n".join(out)
    # 去掉「著作信息……收起」導覽框與頁尾的授權
    t = re.sub(r"著作信息.*?收起", "", t, flags=re.S)
    t = re.split(r"«\s*Object|‡ 授权", t)[0]
    return title, t, tags


def clean(s):
    s = re.sub(r"(?<=[\u4e00-\u9fff。，])\d{1,2}(?=[，。、；]|$)", "", s)   # 註腳數字
    return s.strip()


def describe(t):
    """找描述：先找「描述／外观／概述」段，否則用第一段夠長的中文。"""
    paras = [p for p in t.split("\n") if len(re.findall(r"[\u4e00-\u9fff]", p)) >= 25]
    for key in ("描述", "外观", "概述", "简介", "说明", "物品描述"):
        m = re.search(r"(^|\n)\s*" + key + r"\s*[:：]?\s*\n?(.+)", t)
        if m:
            cand = m.group(2).strip()
            if len(cand) < 25:
                rest = t[m.end():].split("\n")
                cand = next((p for p in rest if len(re.findall(r"[\u4e00-\u9fff]", p)) >= 25), cand)
            return clean(cand)
    return clean(paras[0]) if paras else ""


def cut(s, n):
    if len(s) <= n:
        return s
    m = list(re.finditer(r"[。！？]", s[:n]))
    return s[:m[-1].end()] if m and m[-1].end() > n // 3 else s[:n - 1] + "…"


def main(src):
    res = {}
    for f in sorted(os.listdir(src)):
        if not f.startswith("object-") or not f.endswith(".html"):
            continue
        raw = open(os.path.join(src, f), encoding="utf-8", errors="replace").read()
        if raw.strip() == "404":
            continue
        slug = f[:-5]
        try:
            n = int(slug.split("-")[1])
        except ValueError:
            continue
        title, t, tags = text(raw)
        m = re.search(r"[“\"「](.+?)[”\"」]", title)
        name = (m.group(1) if m else re.sub(r"^Object\s*\d+\s*[-–—:：]?\s*", "", title)).strip()
        d = describe(t)
        levels = sorted({int(x) for x in re.findall(r"Level\s*(\d{1,3})\b", t)})
        shape = next((k for k, rx in SHAPES if re.search(rx, name)), None) or \
            next((k for k, rx in SHAPES if re.search(rx, d[:60])), "MISC")
        res[slug] = {"n": n, "name": name, "tags": tags, "desc": cut(d, 90), "levels": levels[:12], "shape": shape,
                     "harmful": any(x in tags for x in ("有害品", "危险", "诅咒", "邪恶")),
                     "consumable": "消耗品" in tags or shape in ("BOTTLE", "FOOD", "PILL")}
    json.dump(res, open(OUT, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
    print(len(res), "objects")


if __name__ == "__main__":
    main(sys.argv[1])
