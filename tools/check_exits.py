"""檢查 Level 101–200：設定裡的出口（門的樣式、要碰／站在旁邊的方塊），生成器裡真的有放。"""
import glob, json, os, re
root = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "mod", "src", "main")
src = {}
for f in glob.glob(root + "/java/dev/backrooms/gen/*undreds*.java"):
    t = open(f, encoding="utf-8").read()
    parts = re.split(r"static final class L(\d+) extends", t)
    for n, body in zip(parts[1::2], parts[2::2]): src[int(n)] = body
bad = 0
for n in sorted(src):
    node = json.load(open(f"{root}/resources/data/backrooms/backrooms_levels/level_{n}.json", encoding="utf-8"))
    b = src[n]
    if '"kitchen"' in b: b += " magnet_fridge "   # Kit2.furnish 的廚房有冰箱
    if "CABINETS" in b: b += " arcade_red arcade_blue arcade_yellow "   # Kit.CABINETS 三種都會放
    for e in node["exits"]:
        s = json.dumps(e, ensure_ascii=False)
        tr = e.get("trigger") or e.get("on") or ""
        if tr:
            m = re.match(r"(touch|near|on|in|use|walk|sit|late|kneel):?([a-z_][\w.]*)?", tr)
            if m and m[2]:
                name = m[2]
                key = name.split(".")[1].upper() if name.startswith("minecraft.") else name
                short = {"WHITE_CONCRETE": "WHITE", "SNOW_BLOCK": "SNOW", "GRASS_BLOCK": "GRASS"}.get(key, key)   # Kit 裡的簡寫
                if not re.search(rf"\b{short}\b", b) and not any(key.startswith(p) for p in re.findall(r'm\("(\w+_)" \+', b)): print(n, "沒放", tr); bad += 1
        elif e.get("style") and f'"{e["style"]}"' not in b: print(n, "沒有門", e["style"]); bad += 1
print("有問題的出口：", bad, "／檢查了", len(src), "層")
