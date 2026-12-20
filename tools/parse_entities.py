#!/usr/bin/env python3
"""把後室 Wiki 的實體頁（entity-N）整理成 tools/wiki_entities.json（只當參考，真正的設定在 entities_def.py）。

用法：python3 tools/parse_entities.py <中文維基 html 資料夾>
內容來自後室中文維基，依 CC BY-SA 3.0 授權使用。
"""
import html
import json
import os
import re
import sys

from opencc import OpenCC

S2T = OpenCC("s2t").convert
OUT = os.path.join(os.path.dirname(__file__), "wiki_entities.json")


def text(h):
    h = re.sub(r"<script.*?</script>|<style.*?</style>", "", h, flags=re.S)
    t = re.sub(r"<[^>]+>", "\n", h)
    t = re.sub(r"&nbsp;|&#\d+;", " ", t)
    return re.sub(r"\n\s*\n+", "\n", t)


def main(d):
    names = {}
    for f, key in (("_entities.html", "cn"), ("_en_entities.html", "en")):
        s = open(os.path.join(d, f), encoding="utf-8").read()
        for slug, a, rest in re.findall(r'<a href="/(entity-[\w-]+)"[^>]*>(.*?)</a>(.*?)</li>', s, flags=re.S):
            nm = re.sub(r"<.*?>", "", rest).strip(" -–—\n")
            nm = nm.strip("“”\"' ")
            names.setdefault(slug, {})[key] = nm
    out = {}
    for f in sorted(os.listdir(d)):
        m = re.match(r"entity-(\d+)\.html$", f)
        if not m:
            continue
        n = int(m.group(1))
        h = open(os.path.join(d, f), encoding="utf-8").read()
        i = h.find("page-content")
        body = h[i:]
        t = text(body)
        start = max(t.find("实体编号"), 0)
        end = t.find("‡")
        main_t = t[start:end if end > 0 else None]
        hab = re.search(r"栖息地[:：]\s*\n?(.*?)\n(?:描述|危险|简介|概述|行为)", main_t, flags=re.S)
        desc = re.search(r"\n描述\n(.*?)(?:\n行为|\n生物学|\n发现|$)", main_t, flags=re.S)
        beh = re.search(r"\n行为\n(.*?)(?:\n生物学|\n发现|\n行为准则|$)", main_t, flags=re.S)
        tags = re.search(r"_授权\n(.*?)\n页面版本", t, flags=re.S)
        lv_html = body[body.find("实体编号"):] if "实体编号" in body else body
        levels = sorted(set(re.findall(r'href="/level-(\d+)"', lv_html)), key=int)
        clean = lambda s: S2T(re.sub(r"\s+", "", s))[:260] if s else ""
        out[n] = {"tw": S2T(names.get(f"entity-{n}", {}).get("cn", "")), "en": html.unescape(names.get(f"entity-{n}", {}).get("en", "")).strip("\"“” "),
                  "habitat": clean(hab.group(1)) if hab else "", "levels": levels,
                  "tags": S2T(" ".join(tags.group(1).split())) if tags else "",
                  "desc": clean(desc.group(1)) if desc else clean(main_t[:300]),
                  "beh": clean(beh.group(1)) if beh else ""}
    json.dump(out, open(OUT, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
    print(len(out), "entities")


if __name__ == "__main__":
    main(sys.argv[1])
