#!/usr/bin/env python3
"""把 Wiki 層級頁最上面的「檔案卡」（生存難度、三個特徵）和描述的開頭整理成 tools/level_cards.json。

用法：python3 tools/parse_cards.py <目錄頁 html> <中文頁資料夾> [更新的中文頁資料夾 ...]
每個資料夾裡是 level-<N>.html 或 l<N>.html；後面的資料夾優先。
沒填特徵的卡用 component:sd-class 樣式表裡的正式預設文字。內容依 CC BY-SA 3.0 授權使用。
"""
import html
import json
import os
import re
import sys
import urllib.parse

from card_fixes import INTRO, NAME  # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))
DEFAULT = {
    "0": ("安全", "稳定", "实体绝迹"), "1": ("安全", "稳定", "极少量实体"), "2": ("不安全", "稳定", "少量实体"),
    "3": ("不安全", "不稳定", "中量实体"), "4": ("不安全", "不稳定", "大量实体"), "5": ("不安全", "不稳定", "实体横行"),
    "1e": ("稳定", "极少量实体", "环境危害"), "2e": ("不安全", "少量实体", "环境危害"), "3e": ("不安全", "中量实体", "环境危害"),
    "4e": ("不安全", "大量实体", "环境危害"), "5e": ("不安全", "实体横行", "环境危害"),
    "unknown": ("性质未解明", "信息未知", "未探明实体"), "habitable": ("安全", "长期聚居地", "无有害实体"),
    "deadzone": ("环境危害", "极度不宜居", "潜在异常实体"), "pending": ("安全性未知", "不稳定", "未探明实体存在"),
    "n/a": ("不存在", "缺失物质", "不适合生命存在"), "amended": ("不安全且不稳定", "未知实体数量", "文件被篡改"),
    "omega": ("隐藏的档案", "机密性质", "受保护的实体")}
ALIAS = {"宜居": "habitable", "死区": "deadzone", "未知": "unknown", "等待分级": "pending", "待定": "pending", "不适用": "n/a", "终结": "omega", "修正": "amended", "？": "unknown"}
# 開頭是故事或閒聊，改抓頁面裡「Level N 是／由……」那一段
SECOND = {139, 155, 163, 256, 288, 340, 371, 427, 522, 550, 614, 714, 737, 799, 878, 919}
# 樣式打架、程式認不出來的，讀過頁面後手動寫
FIX = {
    36: {"key": "1", "traits": ["容易逃离", "少量环境风险", "无敌对实体"]},
    116: {"traits": ["安全性适中", "若干新奇罕有的事物", "人口数量众多"]},
    707: {"key": "1", "traits": ["空间不稳定", "实体无交互"]},
}


def plain(s):
    return re.sub(r"\s+", " ", html.unescape(re.sub(r"<[^>]+>", "", s))).strip()


def body(raw):
    i = raw.find('id="page-content"')
    return raw[raw.find(">", i) + 1:raw.find("page-info-break", i)]


def norm(cls):
    c = re.sub(r"[*{}$\s。]|//", "", cls or "").replace("𝟤", "2")
    c = re.sub(r"[-－]环境(危害)?$", "", c).lower()
    return ALIAS.get(c, c)


def card(raw):
    b = body(raw)
    m = re.search(r'class="bottom-text">(.*?)</div>(.*?)</ul>', b, re.S)
    if m:
        top = b[max(0, m.start() - 2500):m.start()]
        q = re.findall(r'class="top-box class-([^" ]*)', top)
        col = re.findall(r"--custom-color: ?(#[0-9a-fA-F]{6})", top)
        txt = plain(re.sub(r'<span class="lang-tr">.*?</span>', "", m[1]))
        txt = re.sub(r"[*{}$]|//|\bclass\b", "", re.sub(r"^等级[ ：:]*", "", txt)).strip()
        key = norm(q[0] if q and q[0] else txt)
        li = []
        for x in re.findall(r"<li>(.*?)</li>", m[2], re.S):
            t = re.sub(r"\{\$\w+\}", "", plain(x)).strip().rstrip(".。").strip()
            li.append(t)
        li = (li + ["", "", ""])[:3]
        d = DEFAULT.get(key)
        if d:
            li = [a or c for a, c in zip(li, d)]
        return {"key": key, "text": "" if key in DEFAULT else txt, "color": col[0] if col else None, "traits": [x for x in li if x]}
    L = paragraphs(raw)
    for i, l in enumerate(L):                                 # 自己畫的卡：「生存难度：」後面跟著等級與三行短句
        if l.rstrip(" ：:") == "生存难度" and i + 2 < len(L):
            t = L[i + 1:i + 5]
            own = re.match(r"^等级 ?(\S+)$", t[0])
            tr = [x.strip(" .。") for x in (t[1:4] if own else t[:4]) if len(x) <= 14 and "Level" not in x and x != "描述"]
            if len(tr) >= 2:
                k = norm(own[1]) if own else "own"
                return {"key": k, "text": "" if k in DEFAULT else own[1] if own else tr[0], "color": None, "traits": tr[:3] if own else tr[1:4]}
            break
    tags = [urllib.parse.unquote(t) for t in re.findall(r'page-tags/tag/([^"#]+)', raw)]
    for t in tags:
        if t.startswith("生存难度"):
            k = norm(t[4:])
            if k in DEFAULT:
                return {"key": k, "text": "", "color": None, "traits": list(DEFAULT[k])}
            if k == "psi":
                return {"key": "psi", "text": "Ψ", "color": None, "traits": ["不安全", "不稳定", "精神危害"]}
    return {"key": "other", "text": "", "color": None, "traits": []}


JUNK = re.compile(r"组件|include|module|译注|译者|授权|许可|引用|CSS|版式|评分|图片|照片|作者|主题|字体|参数|点击|浏览|生存难度|等级|文件名|wikidot|http|原文|翻译|本页|该页|页面|[{}$=]|^\d+\.|显示|隐藏|收起|展开|Level \d+[^，。]{0,12} \| ")
HEAD = re.compile(r"^[« #—\-]*(?:层级)?(?:描述|概述|简介|概况|Description|DESCRIPTION|层级描述)[ ：:»\-]*$")


def paragraphs(raw):
    b = re.sub(r"<(script|style|table|sup|iframe)\b.*?</\1>", "", body(raw), flags=re.S)
    b = re.sub(r'<div style="display: ?none;?">\s*<hr.*?</div>\s*</div>', "", b, count=1, flags=re.S)
    b = re.sub(r"</?(?:a|span|strong|em|b|i|sub|u|s|tt)\b[^>]*>", "", b)
    out = []
    for l in re.sub(r"<[^>]+>", "\n", b).split("\n"):
        l = re.sub(r"\s+", " ", html.unescape(l)).strip()
        if l:
            out.append(l)
    return out


def intro(raw, n, limit=190):
    L = paragraphs(raw)
    good = lambda l: len(re.findall(r"[\u4e00-\u9fff]", l)) >= 16 and re.search(r"[。！？”…]", l) and not JUNK.search(l)
    start = next((i + 1 for i, l in enumerate(L) if HEAD.match(l) and any(good(x) for x in L[i + 1:i + 9])), None)
    if start is None:
        start = next((i for i, l in enumerate(L) if good(l) and re.search(rf"Level ?{n}\b", l)), None)
    if start is None:
        start = 0
    def about(l):
        return re.search(rf"Level ?{n} ?(?:似乎|通常|看[起上]来|的外[观貌表])?(?:是|为|由|呈|表现|类似|像|包含|被|坐落|位于|展现|拥有|有着)", l)
    if n in SECOND:
        start = next((i for i, l in enumerate(L) if good(l) and about(l) and not re.search("第 ?\\d+ ?层", l)), start)
    text = ""
    for l in L[start:]:
        if not good(l):
            if text and len(l) < 12:
                break
            continue
        l = re.sub(r"(?<=[\u4e00-\u9fff，。])\d{1,2}(?=[，。、\u4e00-\u9fff])", lambda m: m[0] if re.match(r"[\u4e00-\u9fff]", l[m.end():m.end() + 1]) else "", l)
        if re.search(rf"^Level ?{n} ?(?:是后室的?|为后室的?)第 ?\d+ ?层[。，]?$", l):
            continue
        text += l
        if len(text) > 90:
            break
    if len(text) > limit:                                     # 切在句號
        cut = max(text.rfind(c, 0, limit) for c in "。！？")
        text = text[:cut + 1] if cut > 40 else text[:limit].rstrip("，、；") + "……"
    return text


def main():
    index = open(sys.argv[1], errors="ignore").read()
    names = {}
    for m in re.finditer(r'<li><a[^>]*>\s*Level (\d+)\s*</a>(.*?)</li>', index, re.S):
        t = plain(m[2]).lstrip("-—– ").strip()
        names[int(m[1])] = "" if "NO DATA" in t.upper() else t.strip("“”\"「」 ")
    out = {}
    for n in range(1000):
        raw = None
        for d in sys.argv[2:]:
            for f in (f"level-{n}.html", f"l{n}.html"):
                p = os.path.join(d, f)
                if os.path.exists(p):
                    s = open(p, errors="ignore").read()
                    if 'id="page-content"' in s and "page-info-break" in s and "此页面不存在" not in s[:60000]:
                        raw = s
        c = dict(card(raw), intro=intro(raw, n)) if raw else {"key": "none", "text": "", "color": None, "traits": [], "intro": ""}
        c["name"] = names.get(n, "")
        c.update(FIX.get(n, {}))
        c["name"] = NAME.get(n, c["name"])
        c["intro"] = INTRO.get(n, c["intro"])
        if n == 320:      # 原文筆誤，寫成 Level 32
            c["intro"] = c["intro"].replace("Level 32是", "Level 320是")
        out[n] = c
    with open(os.path.join(HERE, "level_cards.json"), "w", encoding="utf-8") as f:
        f.write("{\n" + ",\n".join(f'"{n}": {json.dumps(c, ensure_ascii=False)}' for n, c in out.items()) + "\n}\n")
    from collections import Counter
    print(Counter(c["key"] if c["key"] in DEFAULT or c["key"] in ("none", "other", "psi") else "*custom" for c in out.values()))
    print("no intro:", [n for n, c in out.items() if c["key"] != "none" and not c["intro"]])


if __name__ == "__main__":
    main()
