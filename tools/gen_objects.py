"""物品（Object）的資料：設定檔、模型、配方、戰利品、世界擺放、攤販、三種語言。由 gen_data.py 呼叫。"""
import glob
import json
import os

from opencc import OpenCC

from objects_def import LOOT, M, O, P, PLACES, RECIPES, SHOPS
from objects_text import BOOK, table

T2S = OpenCC("t2s").convert
NS = "backrooms"
RES = os.path.join(os.path.dirname(__file__), "..", "mod", "src", "main", "resources")
ITEMS = {**{d["id"]: d for d in O.values() if not d["block"] and not d.get("vanilla")}, **M}
HANDHELD = {"gun", "rifle", "baton", "squirt", "lantern"}
ORES = {"jade_ore": ("福友玉礦", "Friend Jade Ore", "object_101", 1), "sage_ore": ("聖晶礦", "Sage Crystal Ore", "object_82", 3)}

EFFECTS = {"repellent": ("Repellent", "驅笑"), "babel": ("Babel", "巴別"), "sight": ("Second Sight", "看穿"), "persuasion": ("Persuasion", "說服力"),
           "numb": ("Numb", "失去觸覺"), "acid": ("Acid Spit", "酸性唾液"), "clarity": ("Clarity", "頭腦清醒"), "hush": ("Hush", "寂靜"),
           "attachment": ("Attachment", "依戀"), "corruption": ("Corruption", "腐化"), "watched": ("Watched", "被注視"), "unreality": ("Unreality", "失真"),
           "infection": ("Abyssal Infection", "深淵侵染"), "radiation": ("Radiation Sickness", "輻射病")}


def nid(x):
    return x if ":" in x else f"{NS}:{x}"


def ing(x):
    return {"tag": x[1:]} if x.startswith("#") else {"item": nid(x)}


def wrap_cjk(s, n=22):
    out, cur = [], ""
    for ch in s:
        cur += ch
        if len(cur) >= n and ch in "，。！？、；：」）…" or len(cur) >= n + 6:
            out.append(cur)
            cur = ""
    if cur:
        out = out[:-1] + [out[-1] + cur] if out and len(cur) <= 3 else out + [cur]
    return out[:5]


def wrap_en(s, n=42):
    out, cur = [], ""
    for word in s.split():
        if len(cur) + len(word) + 1 > n and cur:
            out.append(cur)
            cur = word
        else:
            cur = f"{cur} {word}".strip()
    return (out + [cur] if cur else out)[:5]


def spec(d):
    return {"id": d["id"], "n": d["n"], "rarity": d["rarity"], "stack": d.get("stack", 1), "eat": d.get("eat", False), "drink": d.get("drink", False),
            "bottle": d.get("bottle", False), "nut": d.get("nut", 0), "sat": d.get("sat", 0.0), "equip": d.get("equip", ""),
            "vars": len(d.get("variants", [])), "dur": d.get("dur", 0), "light": d.get("light", False), "lines": 0}


def dump(name, obj):
    with open(os.path.join(RES, name), "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, separators=(",", ":"))


def textures_of(d):
    """這件物品的貼圖：[(檔名, 主色, 副色)]，第一張是預設。給貼圖產生器用。"""
    return [d["id"]] + [f"{d['id']}_{i}" for i in range(extra_textures(d))]


def extra_textures(d):
    return 7 if d["id"] == "object_7" else 5 if d["id"] == "object_101" else len(d.get("variants", []))


# ---------- 方塊模型 ----------
SPECIAL = {"screen_green", "screen_blue", "screen_static", "sign_meg", "exit_green", "mirror", "neon", "glass_pink"}   # 整張圖鋪滿一面


def prop_model(pid, d, swap):
    tex, els = {}, []
    for x0, y0, z0, x1, y1, z1, mat in d["boxes"]:
        mat = (swap or {}).get(mat, mat)
        tex[mat] = f"{NS}:block/prop/{mat}"
        faces = {}
        for f, (du, dv) in {"north": (x1 - x0, y1 - y0), "south": (x1 - x0, y1 - y0), "west": (z1 - z0, y1 - y0), "east": (z1 - z0, y1 - y0),
                            "up": (x1 - x0, z1 - z0), "down": (x1 - x0, z1 - z0)}.items():
            faces[f] = {"texture": f"#{mat}", "uv": [0, 0, 16, 16] if mat in SPECIAL else [0, 0, max(1, min(16, du)), max(1, min(16, dv))]}
        els.append({"from": [max(-16, x0), max(-16, y0), max(-16, z0)], "to": [min(32, x1), min(32, y1), min(32, z1)], "faces": faces})
    first = next(iter(tex.values()))
    big = max(max(b[3] for b in d["boxes"]) - min(b[0] for b in d["boxes"]), max(b[4] for b in d["boxes"]), 16)
    k = round(0.625 * 16 / big, 3)
    return {"parent": "minecraft:block/block", "ambientocclusion": False, "render_type": "minecraft:cutout" if "glass" not in tex and "glass_pink" not in tex else "minecraft:translucent",
            "textures": {"particle": first, **tex}, "elements": els,
            "display": {"gui": {"rotation": [30, 225 - 45, 0], "translation": [0, -max(0, (big - 16) * k * 0.45), 0], "scale": [k, k, k]},
                        "ground": {"scale": [k * 0.5] * 3}, "fixed": {"scale": [k] * 3},
                        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [k * 0.6] * 3},
                        "firstperson_righthand": {"rotation": [0, 45, 0], "scale": [k * 0.64] * 3}}}


def write(w, supply_pool):
    # 舊檔清掉，避免留下已經不存在的東西
    for pat in (f"assets/{NS}/models/item/object_*.json", f"data/{NS}/loot_table/chests/levels/*.json", f"data/{NS}/recipe/o_*.json"):
        for f in glob.glob(os.path.join(RES, pat)):
            os.remove(f)

    dump("backrooms_objects.json", [spec(d) for d in ITEMS.values()])
    dump("backrooms_props.json", [{"kind": {k: d[k] for k in ("id", "w", "h", "d", "wall", "shop", "base", "light")}, "hard": d["hard"]} for d in P.values()])
    dump("backrooms_places.json", PLACES)
    dump("backrooms_shops.json", {k: {"foreign": f, "offers": offers} for k, (_, _, f, offers) in SHOPS.items()})

    # 物品模型：有款式的用 backrooms:v 換貼圖
    for d in ITEMS.values():
        par = "minecraft:item/handheld" if d["sprite"] in HANDHELD else "minecraft:item/generated"
        n = extra_textures(d)
        model = {"parent": par, "textures": {"layer0": f"{NS}:item/{d['id']}"}}
        if n:
            first = 1 if d["id"] == "object_7" else 0
            model["overrides"] = [{"predicate": {f"{NS}:v": i + first}, "model": f"{NS}:item/{d['id']}_{i}"} for i in range(n)]
            for i in range(n):
                w(f"assets/{NS}/models/item/{d['id']}_{i}.json", {"parent": par, "textures": {"layer0": f"{NS}:item/{d['id']}_{i}"}})
        w(f"assets/{NS}/models/item/{d['id']}.json", model)

    # 方塊模型
    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    for pid, d in P.items():
        w(f"assets/{NS}/models/block/{pid}.json", prop_model(pid, d, None))
        used = f"{NS}:block/{pid}"
        if d["used"]:
            w(f"assets/{NS}/models/block/{pid}_used.json", prop_model(pid, d, d["used"]))
            used += "_used"
        w(f"assets/{NS}/blockstates/{pid}.json", {"variants": {f"facing={f},used={u}": {"model": used if u == "true" else f"{NS}:block/{pid}", **({"y": y} if y else {})}
                                                               for f, y in rot.items() for u in ("false", "true")}})
        w(f"assets/{NS}/models/item/{pid}.json", {"parent": f"{NS}:block/{pid}"})
    for b in list(ORES) + ["object_50"]:
        w(f"assets/{NS}/blockstates/{b}.json", {"variants": {"": {"model": f"{NS}:block/{b}"}}})
        w(f"assets/{NS}/models/block/{b}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/{b}"}})
        w(f"assets/{NS}/models/item/{b}.json", {"parent": f"{NS}:block/{b}"})
    w(f"assets/{NS}/blockstates/loose_item.json", {"variants": {"": {"model": f"{NS}:block/loose_item"}}})
    w(f"assets/{NS}/models/block/loose_item.json", {"textures": {"particle": f"{NS}:block/prop/paper"}})
    w(f"assets/{NS}/blockstates/warpberry_bush.json", {"variants": {f"age={i}": {"model": f"{NS}:block/warpberry_bush_{i}"} for i in range(4)}})
    for i in range(4):
        w(f"assets/{NS}/models/block/warpberry_bush_{i}.json", {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout", "textures": {"cross": f"{NS}:block/warpberry_bush_{i}"}})

    # 礦石、漿果叢掉的東西
    for b, (_, _, drop, hi) in ORES.items():
        w(f"data/{NS}/loot_table/blocks/{b}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{
            "type": "minecraft:item", "name": nid(drop), "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": hi}}]}]}]})
    w(f"data/{NS}/loot_table/blocks/warpberry_bush.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:warpberry_seeds"}]}]})

    # 箱子：一般補給箱沒有 Object；只有 Wiki 說放在箱子裡的才放
    w(f"data/{NS}/loot_table/chests/supply.json", {"type": "minecraft:chest", "pools": [supply_pool]})
    for lid, es in LOOT.items():
        pool = {"rolls": {"type": "minecraft:uniform", "min": 1, "max": 2}, "entries": [
            {"type": "minecraft:item", "name": nid(i), "weight": wt, "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]}
            for i, wt, lo, hi in es] + [{"type": "minecraft:empty", "weight": 20}]}
        w(f"data/{NS}/loot_table/chests/levels/{lid}.json", {"type": "minecraft:chest", "pools": [supply_pool, pool]})
    dump("backrooms_object_loot.json", sorted(LOOT))

    # 做法
    for k, r in enumerate(RECIPES):
        kind = r[0]
        if kind == "heat":
            for t, time in (("smelting", 200), ("campfire_cooking", 600)):
                w(f"data/{NS}/recipe/o_{t}_{r[2].split(':')[-1]}_{k}.json", {"type": f"minecraft:{t}", "category": "misc", "ingredient": ing(r[1]), "result": {"id": nid(r[2]), **({"components": {"minecraft:custom_data": r[3]}} if len(r) > 3 else {})}, "experience": 0.1, "cookingtime": time})
            continue
        out = {"id": nid(r[2]), "count": r[3]}
        path = f"data/{NS}/recipe/o_{r[2].split(':')[-1]}_{k}.json"
        if kind == "shaped":
            w(path, {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": r[4], "key": {c: ing(x) for c, x in r[1].items()}, "result": out})
        else:
            w(path, {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [ing(x) for x in r[1]], "result": out})

    return lang()


def lang():
    langs = [{}, {}, {}]

    def add(k, en, tw):
        langs[0][k], langs[1][k], langs[2][k] = en, tw, T2S(tw)

    for d in ITEMS.values():
        base = f"item.{NS}.{d['id']}"
        add(base, f"Object {d['n']}: \"{d['en']}\"" if d["n"] else d["en"], f"Object {d['n']}「{d['tw']}」" if d["n"] else d["tw"])
        en, tw = wrap_en(d["short_en"]), wrap_cjk(d["short"])
        for i in range(5):   # 每種語言都寫滿（空字串不顯示），避免缺的行退回英文
            add(f"{base}.desc.{i}", en[i] if i < len(en) else "", tw[i] if i < len(tw) else "")
        for i, (tw, en) in enumerate(d.get("variants", [])):
            add(f"{base}.v.{i}", en, tw)
    for d in P.values():
        add(f"block.{NS}.{d['id']}", d["en"], d["tw"])
    for b, (tw, en, _, _) in ORES.items():
        add(f"block.{NS}.{b}", en, tw)
    add(f"block.{NS}.object_50", "Object 50: Voidstone", "Object 50「虛空石」")
    add(f"block.{NS}.loose_item", "Something on the Floor", "掉在這裡的東西")
    add(f"block.{NS}.warpberry_bush", "Warp Berry Bush", "遷躍漿果叢")
    for k, (en, tw) in table().items():
        add(f"{NS}.o.{k}", en, tw)
    for k, (tw, en, _, _) in SHOPS.items():
        add(f"{NS}.shop.{k}", en, tw)
    for i, (tw, en) in enumerate(BOOK):
        add(f"{NS}.book.cookbook.{i}", en, tw)
    for eid, (en, tw) in EFFECTS.items():
        add(f"effect.{NS}.{eid}", en, tw)
    add(f"entity.{NS}.object_projectile", "Thrown Object", "丟出的物品")
    add(f"entity.{NS}.companion", "Companion", "同伴")
    add(f"{NS}.level.book_loop", "Inside the Book", "書裡面")
    add(f"{NS}.level.meadow", "The Meadow", "童年的草地")
    add(f"{NS}.level.sack", "Inside the Sack", "布袋裡面")
    return langs
