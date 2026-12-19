#!/usr/bin/env python3
"""產生模組所有 JSON：維度、生態域、方塊模型、戰利品、配方、進度、語言。"""
import json
import os

RES = os.path.join(os.path.dirname(__file__), "..", "mod", "src", "main", "resources")
NS = "backrooms"


def w(path, obj):
    full = os.path.join(RES, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")


# ---------- 層級 ----------
LEVELS = {
    # id: (dimension_type, fog_color, ambient)
    "level_0": ("liminal", 0x6B6237),
    "level_1": ("liminal", 0x2A2C2E),
    "level_2": ("liminal", 0x1C120C),
    "level_37": ("poolrooms", 0xBFE3EA),
}


def dim_type(ambient):
    return {
        "ultrawarm": False, "natural": False, "piglin_safe": False,
        "respawn_anchor_works": False, "bed_works": False, "has_raids": False,
        "has_skylight": False, "has_ceiling": True, "coordinate_scale": 1.0,
        "ambient_light": ambient, "fixed_time": 6000, "logical_height": 256,
        "effects": "minecraft:overworld", "infiniburn": "#minecraft:infiniburn_overworld",
        "min_y": 0, "height": 256,
        "monster_spawn_light_level": 0, "monster_spawn_block_light_limit": 0,
    }


w(f"data/{NS}/dimension_type/liminal.json", dim_type(0.0))
w(f"data/{NS}/dimension_type/poolrooms.json", dim_type(0.3))

for lid, (dtype, fog) in LEVELS.items():
    w(f"data/{NS}/dimension/{lid}.json", {
        "type": f"{NS}:{dtype}",
        "generator": {
            "type": f"{NS}:backrooms",
            "biome_source": {"type": "minecraft:fixed", "biome": f"{NS}:{lid}"},
            "layout": lid,
        },
    })
    w(f"data/{NS}/worldgen/biome/{lid}.json", {
        "has_precipitation": False, "temperature": 0.8, "downfall": 0.0,
        "effects": {
            "fog_color": fog, "sky_color": fog,
            "water_color": 0x7FD8E8 if lid == "level_37" else 0x3F5A4A,
            "water_fog_color": 0x9FE8F0 if lid == "level_37" else 0x1A2A22,
            "ambient_sound": f"{NS}:ambient.{lid}",
            "mood_sound": {"sound": "minecraft:ambient.cave", "tick_delay": 6000,
                           "block_search_extent": 8, "offset": 2.0},
        },
        "spawners": {}, "spawn_costs": {}, "carvers": {}, "features": [],
    })

# ---------- 方塊 ----------
SIMPLE = ["yellow_wallpaper", "damp_carpet", "ceiling_tile", "fluorescent_light", "rusty_pipes",
          "dim_bulb", "pool_tile", "pool_light", "noclip_block", "exit_door", "exit_sign",
          "wooden_door", "white_door", "glass_door", "elevator_door"]
w(f"assets/{NS}/blockstates/threshold.json", {"variants": {"": {"model": f"{NS}:block/threshold"}}})
w(f"assets/{NS}/models/block/threshold.json", {"textures": {"particle": f"{NS}:block/noclip_block"}})
w(f"assets/{NS}/models/item/threshold.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:block/exit_sign"}})
for b in SIMPLE:
    w(f"assets/{NS}/blockstates/{b}.json", {"variants": {"": {"model": f"{NS}:block/{b}"}}})
    w(f"assets/{NS}/models/block/{b}.json", {"parent": "minecraft:block/cube_all",
                                             "textures": {"all": f"{NS}:block/{b}"}})
    w(f"assets/{NS}/models/item/{b}.json", {"parent": f"{NS}:block/{b}"})

w(f"assets/{NS}/blockstates/flickering_light.json", {"variants": {
    "lit=true": {"model": f"{NS}:block/flickering_light"},
    "lit=false": {"model": f"{NS}:block/flickering_light_off"}}})
for m in ("flickering_light", "flickering_light_off"):
    w(f"assets/{NS}/models/block/{m}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/{m}"}})
w(f"assets/{NS}/models/item/flickering_light.json", {"parent": f"{NS}:block/flickering_light"})
w(f"assets/{NS}/models/item/almond_water.json", {"parent": "minecraft:item/generated",
                                                 "textures": {"layer0": f"{NS}:item/almond_water"}})

# 可以撿起來的方塊掉落自己（切出方塊、出口門、出口標誌無法破壞）
for b in ["yellow_wallpaper", "damp_carpet", "ceiling_tile", "fluorescent_light", "flickering_light",
          "rusty_pipes", "dim_bulb", "pool_tile", "pool_light"]:
    w(f"data/{NS}/loot_table/blocks/{b}.json", {"type": "minecraft:block", "pools": [{
        "rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:{b}"}],
        "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

w(f"data/minecraft/tags/block/mineable/pickaxe.json", {"values": [
    f"{NS}:ceiling_tile", f"{NS}:rusty_pipes", f"{NS}:pool_tile", f"{NS}:fluorescent_light",
    f"{NS}:flickering_light", f"{NS}:dim_bulb", f"{NS}:pool_light"]})


# ---------- 補給箱 ----------
def item(name, weight, lo=1, hi=1):
    e = {"type": "minecraft:item", "name": name, "weight": weight}
    if hi > 1:
        e["functions"] = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]
    return e


w(f"data/{NS}/loot_table/chests/supply.json", {"type": "minecraft:chest", "pools": [{
    "rolls": {"type": "minecraft:uniform", "min": 2, "max": 5},
    "entries": [
        item(f"{NS}:almond_water", 14, 1, 2),
        item("minecraft:bread", 8, 1, 3),
        item("minecraft:baked_potato", 6, 1, 3),
        item("minecraft:torch", 8, 2, 6),
        item("minecraft:paper", 5, 1, 4),
        item("minecraft:lantern", 3),
        item("minecraft:iron_ingot", 3, 1, 3),
        item("minecraft:flint_and_steel", 2),
        item("minecraft:compass", 1),
        item("minecraft:golden_apple", 1),
        item(f"{NS}:noclip_block", 1),
    ]}]})

# ---------- 配方 ----------
w(f"data/{NS}/recipe/noclip_block.json", {
    "type": "minecraft:crafting_shaped", "category": "misc",
    "pattern": ["YPY", "PEP", "YPY"],
    "key": {"Y": {"item": "minecraft:yellow_wool"}, "P": {"item": "minecraft:ender_pearl"},
            "E": {"item": "minecraft:ender_eye"}},
    "result": {"id": f"{NS}:noclip_block", "count": 1}})
w(f"data/{NS}/recipe/almond_water.json", {
    "type": "minecraft:crafting_shapeless", "category": "misc",
    "ingredients": [{"item": "minecraft:glass_bottle"}, {"item": "minecraft:cocoa_beans"}, {"item": "minecraft:sugar"}],
    "result": {"id": f"{NS}:almond_water", "count": 1}})


# ---------- 進度（流程） ----------
def adv(name, parent, icon, criteria, frame="task", background=None):
    d = {"icon": {"id": icon},
         "title": {"translate": f"advancements.{NS}.{name}.title"},
         "description": {"translate": f"advancements.{NS}.{name}.description"},
         "frame": frame, "show_toast": True, "announce_to_chat": True}
    if background:
        d["background"] = background
    obj = {"display": d, "criteria": criteria}
    if parent:
        obj["parent"] = f"{NS}:{parent}"
    w(f"data/{NS}/advancement/{name}.json", obj)


def to(dim, frm=None):
    c = {"to": dim}
    if frm:
        c["from"] = frm
    return {"go": {"trigger": "minecraft:changed_dimension", "conditions": c}}


adv("root", None, f"{NS}:yellow_wallpaper", to(f"{NS}:level_0"),
    background=f"{NS}:textures/block/yellow_wallpaper.png")
adv("almond_water", "root", f"{NS}:almond_water",
    {"drink": {"trigger": "minecraft:consume_item", "conditions": {"item": {"items": f"{NS}:almond_water"}}}})
adv("level_1", "root", f"{NS}:fluorescent_light", to(f"{NS}:level_1"))
adv("level_2", "level_1", f"{NS}:rusty_pipes", to(f"{NS}:level_2"))
adv("level_37", "level_2", f"{NS}:pool_tile", to(f"{NS}:level_37"))
adv("escape", "level_37", f"{NS}:exit_door", to("minecraft:overworld", f"{NS}:level_37"), frame="challenge")

# ---------- 音效 ----------
sounds = {f"ambient.{l}": {"sounds": [{"name": f"{NS}:ambient/{l}", "stream": True}]} for l in LEVELS}
sounds["noclip"] = {"sounds": [f"{NS}:noclip"], "subtitle": f"subtitles.{NS}.noclip"}
sounds["light_buzz"] = {"sounds": [f"{NS}:light_buzz"], "subtitle": f"subtitles.{NS}.light_buzz"}
w(f"assets/{NS}/sounds.json", sounds)

# ---------- 語言 ----------
BLOCK_NAMES = {
    "yellow_wallpaper": ("Yellow Wallpaper", "黃色壁紙", "黄色壁纸"),
    "damp_carpet": ("Damp Carpet", "潮濕地毯", "潮湿地毯"),
    "ceiling_tile": ("Ceiling Tile", "天花板吸音板", "天花板吸音板"),
    "fluorescent_light": ("Fluorescent Light", "日光燈", "日光灯"),
    "flickering_light": ("Flickering Light", "閃爍的日光燈", "闪烁的日光灯"),
    "rusty_pipes": ("Rusty Pipes", "生鏽管線", "生锈管线"),
    "dim_bulb": ("Dim Bulb", "昏暗燈泡", "昏暗灯泡"),
    "pool_tile": ("Pool Tile", "泳池磁磚", "泳池瓷砖"),
    "pool_light": ("Pool Light", "泳池燈", "泳池灯"),
    "noclip_block": ("Noclip Block", "切出方塊", "切出方块"),
    "exit_door": ("Metal Exit Door", "金屬出口門", "金属出口门"),
    "wooden_door": ("Wooden Door", "木門", "木门"),
    "white_door": ("White Wooden Door", "純白木門", "纯白木门"),
    "glass_door": ("Glass Door", "玻璃門", "玻璃门"),
    "elevator_door": ("Elevator Door", "電梯門", "电梯门"),
    "threshold": ("Threshold", "閾界", "阈界"),
    "exit_sign": ("Exit Sign", "出口標誌", "出口标志"),
}
LEVEL_NAMES = {
    "level_0": ("Level 0 — The Lobby", "Level 0 —「大廳」", "Level 0 —「大厅」"),
    "level_1": ("Level 1 — Habitable Zone", "Level 1 —「適居地帶」", "Level 1 —「宜居地带」"),
    "level_2": ("Level 2 — Pipe Dreams", "Level 2 —「管道夢境」", "Level 2 —「管道梦境」"),
    "level_37": ("Level 37 — The Poolrooms", "Level 37 —「泳池房」", "Level 37 —「泳池房」"),
}
ADV = {
    "root": (("The Backrooms", "If you're not careful and you noclip out of reality..."),
             ("後室", "如果你不小心，切出了現實……"), ("后室", "如果你不小心，切出了现实……")),
    "almond_water": (("Almond Water", "Drink almond water to steady your mind."),
                     ("杏仁水", "喝下杏仁水，穩住理智。"), ("杏仁水", "喝下杏仁水，稳住理智。")),
    "level_1": (("Habitable Zone", "Find an exit out of Level 0."),
                ("適居地帶", "找到 Level 0 的出口。"), ("宜居地带", "找到 Level 0 的出口。")),
    "level_2": (("Pipe Dreams", "Go deeper."), ("管道夢境", "再往深處走。"), ("管道梦境", "再往深处走。")),
    "level_37": (("The Poolrooms", "It's quiet here. Too quiet."),
                 ("泳池房", "這裡很安靜。太安靜了。"), ("泳池房", "这里很安静。太安静了。")),
    "escape": (("Back to Reality?", "Escape the Backrooms through Level 37's exit."),
               ("回到現實？", "從 Level 37 的出口逃出後室。"), ("回到现实？", "从 Level 37 的出口逃出后室。")),
}
for idx, lang in enumerate(["en_us", "zh_tw", "zh_cn"]):
    L = {}
    for b, names in BLOCK_NAMES.items():
        L[f"block.{NS}.{b}"] = names[idx]
    L[f"item.{NS}.almond_water"] = ("Almond Water", "杏仁水", "杏仁水")[idx]
    L[f"itemGroup.{NS}"] = ("Backrooms", "後室", "后室")[idx]
    for l, names in LEVEL_NAMES.items():
        L[f"{NS}.level.{l}"] = names[idx]
    L[f"{NS}.escaped"] = ("You woke up. Was it all a dream?", "你醒了過來。那一切都是夢嗎？", "你醒了过来。那一切都是梦吗？")[idx]
    L[f"{NS}.door.locked"] = ("It's locked.", "門鎖住了。", "门锁住了。")[idx]
    L[f"{NS}.hud.sanity"] = ("Sanity %s", "理智 %s", "理智 %s")[idx]
    L[f"subtitles.{NS}.noclip"] = ("Reality tears", "現實撕裂", "现实撕裂")[idx]
    L[f"subtitles.{NS}.light_buzz"] = ("Light buzzes", "燈管嗡嗡作響", "灯管嗡嗡作响")[idx]
    for a, names in ADV.items():
        L[f"advancements.{NS}.{a}.title"] = names[idx][0]
        L[f"advancements.{NS}.{a}.description"] = names[idx][1]
    w(f"assets/{NS}/lang/{lang}.json", L)

# ---------- 層級連結圖（依後室 Wiki 中文分部，2026-12 查閱） ----------
# "_note" 只是給人看的說明，模組不會讀它。
def node(dim, note, doors=(), thresholds=(), noclip=()):
    return {"dimension": dim, "_note": note,
            "doors": [{"style": st, "to": to, "weight": wt} for st, to, wt in doors],
            "thresholds": [{"to": to, "weight": wt} for to, wt in thresholds],
            "noclip": [{"to": to, "weight": wt} for to, wt in noclip]}


GRAPH = {
    "overworld": node("minecraft:overworld",
                      "前廳。Wiki：意外切出是進入 Level 0 最普遍的方式；Level 2 頁面：許多流浪者也直接從前廳切入 Level 2。",
                      noclip=[("backrooms:level_0", 9), ("backrooms:level_2", 1)]),
    "level_0": node("backrooms:level_0",
                    "Wiki：離開 Level 0 的唯一方式是切出，一般會進入 Level 1。（沒有門）",
                    noclip=[("backrooms:level_1", 1)]),
    "level_1": node("backrooms:level_1",
                    "Wiki：Level 1 到 Level 2 的閾界非常穩定，沿著管道與儀表盤逐漸顯現的方向走即可。"
                    "Level 1 的門通往的層級（22、154、159…）模組包還沒有，所以暫時沒有門出口。",
                    thresholds=[("backrooms:level_2", 1)]),
    "level_2": node("backrooms:level_2",
                    "Wiki：最常用的出口是通往 Level 1、3、4 的未上鎖的門；返回顏色較白的走廊可回到 Level 1（平滑閾界）。"
                    "【非 Wiki】切出到 Level 37 是暫時連結，等 Level 233 / 130 加入後移除。",
                    doors=[("metal", "backrooms:level_1", 1)],
                    thresholds=[("backrooms:level_1", 1)],
                    noclip=[("backrooms:level_37", 1)]),
    "level_37": node("backrooms:level_37",
                     "Wiki：入口在 Level 58 / 119 / 233 / 130，出口在 130 / 43 / 233，和 0、1、2 沒有直接連結。"
                     "【非 Wiki】純白木門通往現實是本模組包自己的結局設計。",
                     doors=[("white", "minecraft:overworld", 1)]),
}
for name, obj in GRAPH.items():
    w(f"data/{NS}/backrooms_levels/{name}.json", obj)

print("data ok")
