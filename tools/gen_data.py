#!/usr/bin/env python3
"""產生模組所有 JSON：維度、生態域、方塊模型、戰利品、配方、進度、語言。"""
from handbook_text import HANDBOOK_TEXT
import json
import os

from opencc import OpenCC

import cards

T2S = OpenCC("t2s").convert
S2T = OpenCC("s2t").convert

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
    # id: (dimension_type, fog_color)
    "level_0": ("liminal", 0x6B6237),
    "level_1": ("liminal", 0x2A2C2E),
    "level_2": ("liminal", 0x160D07),
    "level_3": ("liminal", 0x0E0B08),
    "level_4": ("liminal", 0x7E8388),
    "level_5": ("liminal", 0x150706),
    "level_6": ("liminal", 0x000000),
    "level_7": ("liminal", 0x061420),
    "level_8": ("liminal", 0x040404),
    "level_9": ("outdoor_night", 0x0A0C10),
    "level_10": ("outdoor_day", 0x9A9FA0),
    "level_11": ("outdoor_day", 0xC3CACE),
    "level_12": ("bright", 0xEDEDED),
    "level_13": ("liminal", 0x0C0A08),
    "level_14": ("outdoor_stars", 0x120A18),
    "level_15": ("liminal", 0x747A80),
    "level_16": ("dawn", 0x4A78B0),
    "level_17": ("liminal", 0x0C0D0E),
    "level_18": ("liminal", 0x6A5A48),
    "level_19": ("liminal", 0x120A04),
    "level_20": ("liminal", 0x0C0514),
    "level_37": ("poolrooms", 0xA9D3DA),
    # 物品帶你去的小空間（VisitLayout.java）
    "meadow": ("outdoor_day", 0xBFDCF0),
    "book_loop": ("liminal", 0x2A1E14),
    "sack": ("liminal", 0x3A2A1A),
    "home": ("home", 0xBFDCF0),        # 家（Home.java）
    "the_will": ("liminal", 0x0A0806),   # 主線（story/）
    "frontrooms": ("outdoor_day", 0xBFDCF0),
}
# 環境音：沒有自己的就借用相近的，None = 只有洞穴氛圍音
AMBIENT = {"level_1": "level_1", "level_2": "level_2", "level_37": "level_37",
           "level_3": "level_2", "level_4": "level_1", "level_5": "level_5", "level_7": "level_37",
           "level_12": "level_2", "level_13": "level_1", "level_15": "level_1", "level_17": "level_2", "level_20": "level_20", "the_will": "level_20"}
WATER = {"level_37": (0x7FD8E8, 0x9FE8F0), "level_7": (0x1E4A6A, 0x0A1E2E), "level_10": (0x4A7AA8, 0x30506A)}


def dim_type(ambient):
    return {
        "ultrawarm": False, "natural": False, "piglin_safe": False,
        "respawn_anchor_works": False, "bed_works": False, "has_raids": False,
        "has_skylight": False, "has_ceiling": True, "coordinate_scale": 1.0,
        "ambient_light": ambient, "fixed_time": 6000, "logical_height": 256,
        "effects": f"{NS}:indoor", "infiniburn": "#minecraft:infiniburn_overworld",
        "min_y": 0, "height": 256,
        "monster_spawn_light_level": 0, "monster_spawn_block_light_limit": 0,
    }


w(f"data/{NS}/dimension_type/liminal.json", dim_type(0.0))
w(f"data/{NS}/dimension_type/poolrooms.json", dim_type(0.3))
w(f"data/{NS}/dimension_type/bright.json", dim_type(0.9))   # Level 12：明亮的白色，沒有可見的光源


def outdoor_type(time):
    d = dim_type(0.0)
    d.update({"has_skylight": True, "has_ceiling": False, "fixed_time": time})
    return d


w(f"data/{NS}/dimension_type/outdoor_night.json", outdoor_type(18000))
w(f"data/{NS}/dimension_type/outdoor_day.json", outdoor_type(6000))
home = outdoor_type(6000)              # 家：床可以睡（不會爆炸）
home.update({"natural": True, "bed_works": True, "ambient_light": 0.12})
w(f"data/{NS}/dimension_type/home.json", home)
stars = outdoor_type(18000)          # Level 14：無垠閃耀的星空
stars["effects"] = "minecraft:overworld"
w(f"data/{NS}/dimension_type/outdoor_stars.json", stars)
dawn = outdoor_type(23100)          # Level 16：一直處於黎明
dawn.update({"effects": "minecraft:overworld", "ambient_light": 0.06})
w(f"data/{NS}/dimension_type/dawn.json", dawn)
w(f"data/{NS}/damage_type/acid.json", {"message_id": "backrooms.acid", "scaling": "never", "exhaustion": 0.1})

for lid, (dtype, fog) in LEVELS.items():
    w(f"data/{NS}/dimension/{lid}.json", {
        "type": f"{NS}:{dtype}",
        "generator": {
            "type": f"{NS}:backrooms",
            "biome_source": {"type": "minecraft:fixed", "biome": f"{NS}:{lid}"},
            "layout": lid,
        },
    })
    effects = {
        "fog_color": fog, "sky_color": {"level_10": 0xC8CCD0, "level_11": 0x9CB8D8, "level_16": 0x6E9CDC, "meadow": 0x78B0E8, "home": 0x78B0E8, "frontrooms": 0x78B0E8}.get(lid, fog),
        "water_color": WATER.get(lid, (0x3F5A4A, 0))[0],
        "water_fog_color": WATER.get(lid, (0, 0x1A2A22))[1],
        "grass_color": 0x4A5A3A if lid == "level_9" else 0x8AA860,
        "mood_sound": {"sound": "minecraft:ambient.cave", "tick_delay": 6000,
                       "block_search_extent": 8, "offset": 2.0},
    }
    if lid in AMBIENT:
        effects["ambient_sound"] = f"{NS}:ambient.{AMBIENT[lid]}"
    w(f"data/{NS}/worldgen/biome/{lid}.json", {
        "has_precipitation": False, "temperature": 0.8, "downfall": 0.0,
        "effects": effects,
        "spawners": {}, "spawn_costs": {}, "carvers": {}, "features": [],
    })

# ---------- 方塊 ----------
BLOCKS2 = json.load(open(os.path.join(os.path.dirname(__file__), "blocks2.json"), encoding="utf-8"))
from blocks3 import BLOCKS3, CUBES, OF  # noqa: E402
# Level 0（照 Wiki 照片）的方塊：id -> (英, 繁, 簡)
LV0 = {
    "yellow_wallpaper_rail": ("Yellow Wallpaper Baseboard", "黃色壁紙牆腳", "黄色壁纸墙脚"),
    "dotted_wallpaper": ("Dotted Wallpaper", "點點壁紙", "圆点壁纸"),
    "dotted_wallpaper_rail": ("Dotted Wallpaper Baseboard", "點點壁紙牆腳", "圆点壁纸墙脚"),
    "wallpaper_outlet": ("Wallpaper with Outlet", "有插座的牆", "有插座的墙"),
    "pale_wallpaper": ("Pale Wall", "淺色牆", "浅色墙"),
    "rough_wallpaper": ("Rough Wallpaper", "粗糙的壁紙", "粗糙的壁纸"),
    "peeling_wallpaper": ("Peeling Wallpaper", "剝落的壁紙", "剥落的壁纸"),
    "red_wallpaper": ("Red Wallpaper", "紅色壁紙", "红色壁纸"),
    "manila_wallpaper": ("Manila Wall", "馬尼拉色牆", "马尼拉色墙"),
    "deep_carpet": ("Deep Damp Carpet", "厚重的潮濕地毯", "厚重的潮湿地毯"),
    "sticky_carpet": ("Sticky Carpet", "黏膩的地毯", "黏腻的地毯"),
    "ceiling_vent": ("Ceiling Vent", "天花板通風口", "天花板通风口"),
    "dead_light": ("Dead Fluorescent Light", "壞掉的日光燈", "坏掉的日光灯"),
}
SIMPLE = ["yellow_wallpaper", "damp_carpet", "ceiling_tile", "fluorescent_light", "rusty_pipes",
          "dim_bulb", "pool_tile", "pool_light", "noclip_block", "exit_door", "exit_sign",
          "wooden_door", "white_door", "glass_door", "elevator_door", "stairwell_door", "dark_wood_door",
          "vent_grate", "blue_door", "office_carpet", "hotel_wallpaper", "hotel_carpet"] + [b[0] for b in BLOCKS2] + list(LV0) + CUBES
w(f"assets/{NS}/blockstates/threshold.json", {"variants": {"": {"model": f"{NS}:block/threshold"}}})
w(f"assets/{NS}/models/block/threshold.json", {"textures": {"particle": f"{NS}:block/noclip_block"}})
w(f"assets/{NS}/models/item/threshold.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:block/exit_sign"}})
# 出口門：兩格高的一扇門（門框突出、門板內縮、有門把），上下半各一個模型
DOORS = ["exit_door", "wooden_door", "white_door", "glass_door", "elevator_door", "stairwell_door", "dark_wood_door", "blue_door", "rusty_door", "return_door"]


def door_model(b, upper):
    tex = f"{NS}:block/{b}_" + ("top" if upper else "bottom")
    h = 14 if upper else 16
    side = {"uv": [0, 2 if upper else 0, 16, 16], "texture": "#door"}
    el = [{"from": [2, 0, 2], "to": [14, h, 14], "faces": {k: side for k in ("north", "south", "east", "west")}}]
    post = lambda a, c: {"from": a, "to": c, "faces": {k: {"texture": "#frame"} for k in ("north", "south", "east", "west", "up", "down")}}
    el += [post([x, 0, z], [x + 2, h, z + 2]) for x in (0, 14) for z in (0, 14)]
    if upper:
        el.append(post([0, 14, 0], [16, 16, 16]))
    elif b in ("wooden_door", "white_door", "dark_wood_door", "blue_door"):
        knob = lambda a, c: {"from": a, "to": c, "faces": {k: {"uv": [0, 0, 2, 2], "texture": "#knob"} for k in ("north", "south", "east", "west", "up", "down")}}
        el += [knob([11, 13, 1], [13, 15, 2]), knob([3, 13, 14], [5, 15, 15]), knob([1, 13, 3], [2, 15, 5]), knob([14, 13, 11], [15, 15, 13])]
    return {"parent": "minecraft:block/block", "textures": {"door": tex, "frame": f"{NS}:block/{b}_frame", "knob": f"{NS}:block/{b}_frame", "particle": tex}
            | ({"knob": "minecraft:block/gold_block"} if b != "white_door" else {"knob": "minecraft:block/iron_block"}), "elements": el}


for b in DOORS:
    w(f"assets/{NS}/blockstates/{b}.json", {"variants": {"upper=false": {"model": f"{NS}:block/{b}_bottom"}, "upper=true": {"model": f"{NS}:block/{b}_top"}}})
    w(f"assets/{NS}/models/block/{b}_bottom.json", door_model(b, False))
    w(f"assets/{NS}/models/block/{b}_top.json", door_model(b, True))
    w(f"assets/{NS}/models/item/{b}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:block/{b}_item"}})
for b in SIMPLE:
    if b in DOORS:
        continue
    w(f"assets/{NS}/blockstates/{b}.json", {"variants": {"": {"model": f"{NS}:block/{b}"}}})
    w(f"assets/{NS}/models/block/{b}.json", {"parent": "minecraft:block/cube_all",
                                             "textures": {"all": f"{NS}:block/" + ("flickering_light_off" if b == "dead_light" else b)}})
    w(f"assets/{NS}/models/item/{b}.json", {"parent": f"{NS}:block/{b}"})

w(f"assets/{NS}/blockstates/flickering_light.json", {"variants": {
    "lit=true": {"model": f"{NS}:block/flickering_light"},
    "lit=false": {"model": f"{NS}:block/flickering_light_off"}}})
for m in ("flickering_light", "flickering_light_off"):
    w(f"assets/{NS}/models/block/{m}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/{m}"}})
w(f"assets/{NS}/models/item/flickering_light.json", {"parent": f"{NS}:block/flickering_light"})
w(f"assets/{NS}/models/item/almond_water.json", {"parent": "minecraft:item/generated",
                                                 "textures": {"layer0": f"{NS}:item/almond_water"}})
# 手電筒（開著換貼圖）、電池、手電筒光束（看不見的方塊，只要粒子貼圖）
w(f"assets/{NS}/models/item/flashlight.json", {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{NS}:item/flashlight"},
                                               "overrides": [{"predicate": {f"{NS}:on": 1}, "model": f"{NS}:item/flashlight_on"}]})
w(f"assets/{NS}/models/item/flashlight_on.json", {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{NS}:item/flashlight_on"}})
w(f"assets/{NS}/models/item/battery.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/battery"}})
w(f"assets/{NS}/models/block/flashlight_beam.json", {"textures": {"particle": f"{NS}:item/flashlight_on"}})
w(f"assets/{NS}/blockstates/flashlight_beam.json", {"variants": {"": {"model": f"{NS}:block/flashlight_beam"}}})

# ---------- Level 21–50 的方塊（tools/blocks3.py） ----------
with open(os.path.join(RES, "backrooms_blocks3.json"), "w", encoding="utf-8") as f:
    json.dump([{"id": b[0], "kind": b[1], "light": b[2]} for b in BLOCKS3], f)
ROT = {"north": 0, "east": 90, "south": 180, "west": 270}


def box(a, b, tex="#t", faces=("north", "south", "east", "west", "up", "down"), uv=None):
    # 高過 16 的部分要自己給 uv，不然會取到圖集裡隔壁的材質
    return {"from": a, "to": b, "faces": {f: {"texture": tex} | ({"uv": uv} if uv else {}) for f in faces}}


def rot(model, facing):
    return {"model": model} | ({"y": ROT[facing]} if ROT[facing] else {})


for b in OF("seat"):      # 模型朝北：椅背在南面，坐著的人面向北
    w(f"assets/{NS}/models/block/{b}.json", {"parent": "minecraft:block/block", "textures": {"t": f"{NS}:block/{b}", "leg": "minecraft:block/iron_block", "particle": f"{NS}:block/{b}"},
      "elements": [box([2, 7, 2], [14, 9, 14]), box([2, 9, 12], [14, 21, 14], uv=[2, 2, 14, 14])] + [box([x, 0, z], [x + 1.5, 7, z + 1.5], "#t" if b == "seat_wood" else "#leg") for x in (2.5, 12) for z in (2.5, 12)]})
    w(f"assets/{NS}/blockstates/{b}.json", {"variants": {f"facing={d}": rot(f"{NS}:block/{b}", d) for d in ROT}})
    w(f"assets/{NS}/models/item/{b}.json", {"parent": f"{NS}:block/{b}"})
w(f"assets/{NS}/models/block/work_lamp.json", {"parent": "minecraft:block/block", "textures": {"t": f"{NS}:block/work_lamp", "leg": "minecraft:block/iron_block", "k": "minecraft:block/black_concrete", "particle": f"{NS}:block/work_lamp"},
  "elements": [box([4, 0, 4], [12, 2, 12], "#k"), box([5, 2, 5], [11, 9, 11]), box([4.5, 9, 4.5], [11.5, 10, 11.5], "#k"), box([7, 10, 7.5], [9, 11, 8.5], "#leg")]})
for b in OF("handlamp"):
    w(f"assets/{NS}/blockstates/{b}.json", {"variants": {"": {"model": f"{NS}:block/{b}"}}})
    w(f"assets/{NS}/models/item/{b}.json", {"parent": f"{NS}:block/{b}"})
w(f"assets/{NS}/models/item/field_log.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/field_log"}})
w(f"assets/{NS}/models/item/home_key.json", {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{NS}:item/home_key"}})
for b in OF("table"):
    w(f"assets/{NS}/models/block/{b}.json", {"parent": "minecraft:block/block", "textures": {"t": f"{NS}:block/{b}", "leg": "minecraft:block/iron_block", "particle": f"{NS}:block/{b}"},
      "elements": [box([0, 13, 0], [16, 16, 16]), box([7, 1, 7], [9, 13, 9], "#t" if b == "table_wood" else "#leg"), box([4, 0, 4], [12, 1, 12], "#t" if b == "table_wood" else "#leg")]})
    w(f"assets/{NS}/blockstates/{b}.json", {"variants": {"": {"model": f"{NS}:block/{b}"}}})
    w(f"assets/{NS}/models/item/{b}.json", {"parent": f"{NS}:block/{b}"})
for b in OF("cross") + OF("wire"):
    w(f"assets/{NS}/models/block/{b}.json", {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout", "textures": {"cross": f"{NS}:block/{b}"}})
    w(f"assets/{NS}/blockstates/{b}.json", {"variants": {"": {"model": f"{NS}:block/{b}"}}})
    w(f"assets/{NS}/models/item/{b}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:block/{b}"}})
for b in OF("flat"):       # 貼在地上的薄片
    w(f"assets/{NS}/models/block/{b}.json", {"parent": "minecraft:block/block", "render_type": "minecraft:translucent", "textures": {"t": f"{NS}:block/{b}", "particle": f"{NS}:block/{b}"},
      "elements": [{"from": [0, 0.4, 0], "to": [16, 0.4, 16], "faces": {"up": {"texture": "#t"}, "down": {"texture": "#t"}}}]})
    w(f"assets/{NS}/blockstates/{b}.json", {"variants": {"": {"model": f"{NS}:block/{b}"}}})
    w(f"assets/{NS}/models/item/{b}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:block/{b}"}})
LOW_BOX = {"coconut": [box([4, 0, 4], [10, 6, 10]), box([9, 0, 9], [13, 4, 13])], "gurney": [box([0, 7, 1], [16, 9, 15]), box([1, 0, 2], [2, 7, 3]), box([14, 0, 2], [15, 7, 3]), box([1, 0, 13], [2, 7, 14]), box([14, 0, 13], [15, 7, 14])],
           "pool_ring": [box([1, 0, 1], [15, 4, 4]), box([1, 0, 12], [15, 4, 15]), box([1, 0, 4], [4, 4, 12]), box([12, 0, 4], [15, 4, 12])], "old_mattress": [box([0, 0, 0], [16, 5, 16])]}
for b in OF("low"):
    w(f"assets/{NS}/models/block/{b}.json", {"parent": "minecraft:block/block", "textures": {"t": f"{NS}:block/{b}", "particle": f"{NS}:block/{b}"}, "elements": LOW_BOX.get(b, [box([1, 0, 1], [15, 9, 15])])})
    w(f"assets/{NS}/blockstates/{b}.json", {"variants": {"": {"model": f"{NS}:block/{b}"}}})
    w(f"assets/{NS}/models/item/{b}.json", {"parent": f"{NS}:block/{b}"})
for b in OF("liquid"):
    w(f"assets/{NS}/models/block/{b}.json", {"parent": "minecraft:block/block", "textures": {"t": f"{NS}:block/{b}", "particle": f"{NS}:block/{b}"}, "elements": [
        {"from": [0, 0, 0], "to": [16, 14, 16], "faces": {f: {"texture": "#t"} | ({} if f == "up" else {"cullface": f}) for f in ("north", "south", "east", "west", "up", "down")}}]})
    w(f"assets/{NS}/blockstates/{b}.json", {"variants": {"": {"model": f"{NS}:block/{b}"}}})
    w(f"assets/{NS}/models/item/{b}.json", {"parent": f"{NS}:block/{b}"})
for n in range(12):
    w(f"assets/{NS}/models/block/door_digit_{n}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/door_digit_{n}"}})
w(f"assets/{NS}/blockstates/door_digit.json", {"variants": {f"n={n}": {"model": f"{NS}:block/door_digit_{n}"} for n in range(12)}})
w(f"assets/{NS}/models/item/door_digit.json", {"parent": f"{NS}:block/door_digit_0"})
for b in OF("arcade"):
    var = {}
    side = f"{NS}:block/{b}_side"
    for part, front in (("low", "low"), ("up", "up"), ("up_lit", "up_lit")):
        w(f"assets/{NS}/models/block/{b}_{part}.json", {"parent": "minecraft:block/orientable", "textures": {"top": side, "side": side, "front": f"{NS}:block/{b}_{front}"}})
    for d in ROT:
        for up in ("true", "false"):
            for lit in ("true", "false"):
                var[f"facing={d},lit={lit},upper={up}"] = rot(f"{NS}:block/{b}_" + ("low" if up == "false" else "up_lit" if lit == "true" else "up"), d)
    w(f"assets/{NS}/blockstates/{b}.json", {"variants": var})
    w(f"assets/{NS}/models/item/{b}.json", {"parent": f"{NS}:block/{b}_up_lit"})

# 地毯樓梯
for suffix, parent in (("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs")):
    w(f"assets/{NS}/models/block/damp_carpet_stairs{suffix}.json", {"parent": f"minecraft:block/{parent}",
      "textures": {k: f"{NS}:block/damp_carpet" for k in ("bottom", "top", "side")}})
w(f"assets/{NS}/models/item/damp_carpet_stairs.json", {"parent": f"{NS}:block/damp_carpet_stairs"})
STAIR = {}
for facing, y0 in (("east", 0), ("south", 90), ("west", 180), ("north", 270)):
    for half in ("bottom", "top"):
        for shape in ("straight", "inner_left", "inner_right", "outer_left", "outer_right"):
            y = y0
            if half == "bottom" and shape.endswith("left"):
                y -= 90
            if half == "top" and shape.endswith("right"):
                y += 90
            v = {"model": f"{NS}:block/damp_carpet_stairs" + ("" if shape == "straight" else "_" + shape.split("_")[0])}
            if half == "top":
                v["x"] = 180
            if y % 360:
                v["y"] = y % 360
            if len(v) > 1:
                v["uvlock"] = True
            STAIR[f"facing={facing},half={half},shape={shape}"] = v
w(f"assets/{NS}/blockstates/damp_carpet_stairs.json", {"variants": STAIR})
# 停電區地上的積水：薄薄一層
w(f"assets/{NS}/models/block/stagnant_fluid.json", {"render_type": "minecraft:translucent",
  "textures": {"all": f"{NS}:block/stagnant_fluid", "particle": f"{NS}:block/stagnant_fluid"},
  "elements": [{"from": [0, 0, 0], "to": [16, 5, 16], "faces": {"up": {"texture": "#all"}}}]})
w(f"assets/{NS}/models/item/stagnant_fluid.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:block/stagnant_fluid"}})
w(f"assets/{NS}/blockstates/stagnant_fluid.json", {"variants": {"": {"model": f"{NS}:block/stagnant_fluid"}}})

# 只有燈具挖得下來；牆、地板、天花板比照強化深板岩，不掉東西（ModBlocks.solid）
import shutil  # noqa: E402
shutil.rmtree(os.path.join(RES, "data", NS, "loot_table", "blocks"), ignore_errors=True)
import story_def  # noqa: E402
story_def.write(w, NS)
LAMPS = ["fluorescent_light", "flickering_light", "dead_light", "dim_bulb", "pool_light"] + [b[0] for b in BLOCKS2 if b[6]] + OF("lamp") + OF("seat") + OF("table") + OF("low") + OF("arcade") + OF("handlamp")
for b in LAMPS:
    w(f"data/{NS}/loot_table/blocks/{b}.json", {"type": "minecraft:block", "pools": [{
        "rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:{b}"}],
        "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
w("data/minecraft/tags/block/mineable/pickaxe.json", {"values": [f"{NS}:{b}" for b in LAMPS + ["jade_ore", "sage_ore"]]})
w("data/minecraft/tags/block/mineable/axe.json", {"values": []})
w("data/minecraft/tags/block/climbable.json", {"values": [f"{NS}:gel_climb", f"{NS}:play_rope"]})
for _b in ("gel", "gel_skin", "aurora", "bubble_glass"):   # 半透明
    w(f"assets/{NS}/models/block/{_b}.json", {"parent": "minecraft:block/cube_all", "render_type": "minecraft:translucent", "textures": {"all": f"{NS}:block/{_b}"}})
w("data/minecraft/tags/block/stairs.json", {"values": [f"{NS}:damp_carpet_stairs"]})
# 生成器拿來當牆／地板／屋頂的原版方塊：在後室裡一樣難挖（家具、作物、箱子不在這裡）
COLORS = ["white", "red", "gray", "light_gray", "black", "yellow", "purple", "orange", "lime", "light_blue", "blue"]
NOT_STRUCTURE = set(LAMPS) | {"noclip_block", "exit_sign", "exit_door", "wooden_door", "white_door", "glass_door", "elevator_door",
                              "stairwell_door", "dark_wood_door", "vent_grate", "blue_door", "tire"}
w(f"data/{NS}/tags/block/structure.json", {"values": [f"{NS}:object_50"] + [f"{NS}:{b}" for b in SIMPLE + ["damp_carpet_stairs"] if b not in NOT_STRUCTURE] + [f"minecraft:{c}_concrete" for c in COLORS] + [
    "#minecraft:terracotta", "#minecraft:planks", "#c:glass_blocks"] + [f"minecraft:{b}" for b in (
    "smooth_quartz", "quartz_block", "quartz_pillar", "stone", "deepslate", "tuff", "smooth_stone", "smooth_sandstone",
    "sandstone", "polished_deepslate", "polished_andesite", "polished_blackstone", "polished_basalt", "blackstone", "stone_bricks",
    "chiseled_stone_bricks", "bricks", "packed_mud", "packed_ice", "prismarine_bricks")]})
# 拆得下來做裝備的東西：機器、管件、欄杆（原木本來就能砍）
w(f"data/{NS}/tags/block/salvage.json", {"values": [f"minecraft:{b}" for b in ("iron_block", "gold_block", "waxed_cut_copper", "iron_bars")]})
w(f"data/{NS}/tags/block/object_90.json", {"values": [f"{NS}:object_90_{c}" for c in ("blue", "clear", "curved")]})


# ---------- 補給箱 ----------
def item(name, weight, lo=1, hi=1):
    e = {"type": "minecraft:item", "name": name, "weight": weight}
    if hi > 1:
        e["functions"] = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]
    return e


SUPPLY_POOL = {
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
        item(f"{NS}:battery", 6, 1, 2),
        item(f"{NS}:flashlight", 2),
    ]}

# 木桶：一半是空的，另一半只有一點點
w(f"data/{NS}/loot_table/chests/barrel.json", {"type": "minecraft:chest", "pools": [
    {"rolls": 1, "conditions": [{"condition": "minecraft:random_chance", "chance": 0.55}], "entries": [{"type": "minecraft:loot_table", "value": f"{NS}:chests/barrel_items"}]},
    {"rolls": 1, "conditions": [{"condition": "minecraft:random_chance", "chance": 0.2}], "entries": [{"type": "minecraft:loot_table", "value": f"{NS}:chests/barrel_items"}]}]})
w(f"data/{NS}/loot_table/chests/barrel_items.json", {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": [
    item(f"{NS}:almond_water", 10), item("minecraft:bread", 8, 1, 2), item("minecraft:baked_potato", 6, 1, 3), item("minecraft:torch", 9, 2, 5), item("minecraft:string", 6, 1, 4),
    item("minecraft:stick", 6, 2, 6), item("minecraft:iron_nugget", 7, 3, 12), item("minecraft:paper", 5, 1, 4), item("minecraft:glass_bottle", 5, 1, 2), item(f"{NS}:battery", 4),
    item("minecraft:coal", 5, 1, 4), item("minecraft:leather", 3, 1, 2), item("minecraft:bone", 3, 1, 3), item("minecraft:rotten_flesh", 4, 1, 4),
    item("minecraft:sugar", 4, 1, 3), item("minecraft:cocoa_beans", 3, 1, 3), item("minecraft:white_wool", 4, 1, 3), item("minecraft:redstone", 3, 1, 4), item("minecraft:copper_ingot", 4, 1, 3),
    item("minecraft:feather", 2, 1, 2), item("minecraft:spider_eye", 2)]}]})
w(f"data/{NS}/loot_table/chests/boss.json", {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": [
    item(f"{NS}:almond_water", 8, 2, 4), item("minecraft:golden_apple", 5, 1, 2), item("minecraft:diamond", 6, 1, 3), item("minecraft:iron_ingot", 6, 4, 10), item("minecraft:gold_ingot", 4, 3, 8),
    item("minecraft:ender_pearl", 4, 1, 3), item(f"{NS}:battery", 4, 3, 6), item("minecraft:experience_bottle", 5, 4, 10), item("minecraft:totem_of_undying", 1), item("minecraft:netherite_scrap", 2)]}]})
# 家裡的物資：夠用，不夠揮霍。食物櫃吃完每小時補一次（Home.java）
HOME_BOX = lambda name, rolls, *e: w(f"data/{NS}/loot_table/chests/{name}.json", {"type": "minecraft:chest", "pools": [{"rolls": rolls, "entries": list(e)}]})
HOME_BOX("home_food", {"type": "minecraft:uniform", "min": 4, "max": 6}, item("minecraft:bread", 10, 3, 6), item("minecraft:baked_potato", 8, 3, 6), item("minecraft:cooked_beef", 5, 2, 4),
         item(f"{NS}:almond_water", 8, 1, 2), item("minecraft:apple", 6, 2, 4), item("minecraft:cookie", 4, 4, 8), item("minecraft:honey_bottle", 3, 1, 2))
HOME_BOX("home_garden", 5, item("minecraft:wheat_seeds", 6, 3, 8), item("minecraft:bone_meal", 6, 4, 8), item("minecraft:oak_sapling", 4, 1, 2), item("minecraft:sugar_cane", 4, 2, 4),
         item("minecraft:pumpkin_seeds", 3, 1, 3), item("minecraft:stone_hoe", 2), item("minecraft:bucket", 2))
HOME_BOX("home_medicine", 4, item(f"{NS}:almond_water", 10, 2, 3), item("minecraft:golden_apple", 3), item("minecraft:honey_bottle", 5, 1, 2), item("minecraft:paper", 3, 2, 5))
HOME_BOX("home_tools", 7, item("minecraft:iron_ingot", 8, 4, 8), item("minecraft:coal", 8, 6, 12), item(f"{NS}:battery", 7, 2, 4), item("minecraft:torch", 8, 8, 16), item("minecraft:oak_log", 7, 6, 12),
         item("minecraft:iron_pickaxe", 3), item("minecraft:shield", 3), item("minecraft:string", 5, 3, 6), item("minecraft:leather", 4, 2, 5), item("minecraft:arrow", 4, 8, 16))
for d in ("madness", "infection", "radiation", "eruption", "kraken", "swallowed"):
    w(f"data/{NS}/damage_type/{d}.json", {"message_id": f"{NS}.{d}", "scaling": "never", "exhaustion": 0.1})
w("data/minecraft/tags/damage_type/bypasses_armor.json", {"values": [f"{NS}:{d}" for d in ("madness", "infection", "radiation", "swallowed")]})
w("data/minecraft/tags/damage_type/no_knockback.json", {"values": [f"{NS}:{d}" for d in ("madness", "infection", "radiation", "swallowed", "kraken")]})

# 物品（Object）：模型、戰利品表、語言（見 tools/gen_objects.py）
import gen_objects  # noqa: E402
OBJ_LANG = gen_objects.write(w, SUPPLY_POOL)

# ---------- 配方 ----------
# 每個配方的材料都要在後室裡找得到（箱子、木桶、實體、地上），不必回現實
w(f"data/{NS}/recipe/flashlight.json", {
    "type": "minecraft:crafting_shaped", "category": "tools", "pattern": ["G", "B", "I"],
    "key": {"G": {"item": "minecraft:glass_bottle"}, "B": {"item": f"{NS}:battery"}, "I": {"item": "minecraft:iron_ingot"}},
    "result": {"id": f"{NS}:flashlight", "count": 1}})
w(f"data/{NS}/recipe/battery_coal.json", {
    "type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["N", "C", "N"],
    "key": {"N": {"item": "minecraft:iron_nugget"}, "C": {"tag": "minecraft:coals"}},
    "result": {"id": f"{NS}:battery", "count": 1}})
# 背包：原本要八張皮革，後室裡湊不到
w(f"data/{NS}/recipe/backpack.json", {
    "neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": "sophisticatedbackpacks"}],
    "type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["SLS", "SBS", " L "],
    "key": {"S": {"item": "minecraft:string"}, "L": {"item": "minecraft:leather"}, "B": [{"item": "minecraft:barrel"}, {"item": "minecraft:chest"}]},
    "result": {"id": "sophisticatedbackpacks:backpack", "count": 1}})
w(f"data/{NS}/recipe/battery.json", {
    "type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["C", "R", "C"],
    "key": {"C": {"item": "minecraft:copper_ingot"}, "R": {"item": "minecraft:redstone"}},
    "result": {"id": f"{NS}:battery", "count": 2}})
# 流浪者手冊：一開始就有；真的弄丟了用一本書、一張地圖紙重做
w(f"data/{NS}/recipe/field_log.json", {
    "type": "minecraft:crafting_shapeless", "category": "misc",
    "ingredients": [{"item": "minecraft:book"}, {"item": "minecraft:paper"}],
    "result": {"id": f"{NS}:field_log", "count": 1}})
# 家門鑰匙：走過 15 層會拿到第一把，丟了可以再做
w(f"data/{NS}/recipe/home_key.json", {
    "type": "minecraft:crafting_shaped", "category": "tools", "pattern": ["I ", "IB", " A"],
    "key": {"I": {"item": "minecraft:iron_ingot"}, "B": {"item": f"{NS}:battery"}, "A": {"item": f"{NS}:almond_water"}},
    "result": {"id": f"{NS}:home_key", "count": 1}})
# 沒有樹的層：把箱子、木桶拆成木板，才有第一把鎬
for box in ("chest", "barrel"):
    w(f"data/{NS}/recipe/planks_from_{box}.json", {
        "type": "minecraft:crafting_shapeless", "category": "building", "ingredients": [{"item": f"minecraft:{box}"}],
        "result": {"id": "minecraft:oak_planks", "count": 6}})
# 切出方塊不能合成，也不再生成（切出見 ThinWalls.java、Bounds.java）。
w(f"data/{NS}/recipe/almond_water.json", {
    "type": "minecraft:crafting_shapeless", "category": "misc",
    "ingredients": [{"item": "minecraft:glass_bottle"}, {"item": "minecraft:cocoa_beans"}, {"item": "minecraft:sugar"}],
    "result": {"id": f"{NS}:almond_water", "count": 1}})


# ---------- 進度（流程） ----------
def adv(name, parent, icon, criteria, frame="task", background=None):
    d = {"icon": {"id": icon},
         "title": {"translate": f"advancements.{NS}.{name}.title"},
         "description": {"translate": f"advancements.{NS}.{name}.description"},
         "frame": frame, "show_toast": not name.startswith("level_"), "announce_to_chat": not name.startswith("level_")}   # 到新的層由手冊提醒，不另外跳通知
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
for lvl, parent, icon in [("level_3", "level_2", "minecraft:iron_block"), ("level_4", "level_2", f"{NS}:office_carpet"),
                          ("level_5", "level_4", f"{NS}:hotel_wallpaper"), ("level_6", "level_5", "minecraft:black_concrete"),
                          ("level_7", "level_6", "minecraft:water_bucket"), ("level_8", "level_7", "minecraft:glow_lichen"),
                          ("level_9", "level_5", "minecraft:spruce_planks"), ("level_10", "level_9", "minecraft:wheat"),
                          ("level_11", "level_9", "minecraft:light_blue_stained_glass")]:
    adv(lvl, parent, icon, to(f"{NS}:{lvl}"))
adv("level_37", "level_11", f"{NS}:pool_tile", to(f"{NS}:level_37"), frame="goal")
for lvl, parent, icon in [("level_12", "level_11", "minecraft:verdant_froglight"), ("level_13", "level_12", "minecraft:oak_door"),
                          ("level_14", "root", "minecraft:dark_oak_sapling"), ("level_15", "root", "minecraft:quartz_block"),
                          ("level_16", "root", "minecraft:sand"), ("level_17", "root", "minecraft:iron_block"),
                          ("level_18", "level_17", "minecraft:birch_planks"), ("level_19", "level_1", "minecraft:shroomlight"),
                          ("level_20", "level_2", f"{NS}:blue_door")]:
    adv(lvl, parent, icon, to(f"{NS}:{lvl}"))

# ---------- 音效 ----------
# 環境音一律當背景，不能蓋過腳步聲。Level 0 的實際音量由 LobbyHum.java 控制。
VOL = {"level_0": 0.3, "level_1": 0.08, "level_2": 0.1, "level_5": 0.1, "level_20": 0.12, "level_37": 0.2}
sounds = {f"ambient.{l}": {"sounds": [{"name": f"{NS}:ambient/{l}", "stream": True, "volume": VOL.get(l, 0.14)}]}
          for l in ("level_0", "level_1", "level_2", "level_5", "level_20", "level_37")}
sounds["entity.breath"] = {"sounds": [{"name": f"{NS}:entity/breath", "volume": 0.4}], "subtitle": f"subtitles.{NS}.entity.breath"}
sounds["noclip"] = {"sounds": [f"{NS}:noclip"], "subtitle": f"subtitles.{NS}.noclip"}
sounds["light_buzz"] = {"sounds": [f"{NS}:light_buzz"], "subtitle": f"subtitles.{NS}.light_buzz"}
# Level 0 的異響（Wiki：耳語、像在叫你的人聲、牆後的抓刮、蟲鳴）
for n in ("voices", "scratching", "insects"):
    sounds[f"level0.{n}"] = {"sounds": [f"{NS}:level0/{n}"], "subtitle": f"subtitles.{NS}.level0.{n}"}
for n, v in (("clang", 0.8), ("door", 0.8), ("drag", 0.7), ("drip", 0.8), ("switch", 0.9)):
    sounds[f"dread.{n}"] = {"sounds": [{"name": f"{NS}:dread/{n}", "volume": v}], "subtitle": f"subtitles.{NS}.dread"}
w(f"assets/{NS}/sounds.json", sounds)

# ---------- 層級連結圖（依後室 Wiki 中文分部，2026-12 查閱） ----------
# 每一層列出 Wiki 上主要的出口。目的地模組包裡還沒有的，不會生成，也不會寫進手冊。
# how: door（門，style 決定外觀）/ threshold（平滑閾界）/ noclip（切出）/ other（只有說明，還沒實作）
# "_note" 只是給人看的說明，模組不會讀它。
EN_DESC = {}


def S(trigger, to, zh, en, weight=1):
    """特殊走法；trigger 的寫法見 SpecialExits.java。"""
    e, en = E("special", to, zh, en, weight=weight)
    e["trigger"] = trigger
    return e, en


def E(how, to, zh, en, style=None, weight=1):
    to = to if ":" in to else f"backrooms:{to}"
    e = {"how": how, "to": to, "desc": zh}
    if style:
        e["style"] = style
    if weight != 1:
        e["weight"] = weight
    return e, en


def node(name, dim, note, *exits):
    EN_DESC[name] = [en for _, en in exits]
    return {"dimension": dim, "_note": note, "exits": [e for e, _ in exits]}


GRAPH = {
    "overworld": node("overworld", "minecraft:overworld",
        "前廳。Wiki：意外切出是進入 Level 0 最普遍的方式。從主世界掉進來一律是 Level 0。",
        E("noclip", "level_0", "在現實中卡進牆裡、切出現實", "Glitch into a wall and noclip out of reality")),
    "level_0": node("level_0", "backrooms:level_0",
        "Wiki：離開 Level 0 的唯一方式是切出，一般會進入 Level 1。",
        E("noclip", "level_1", "切出 Level 0（牆壁薄弱處、掉出地板、離開結構）", "Noclip out of Level 0 (thin spots in the walls, falling through the floor, leaving the structure)"),
        E("other", "level_0", "朝任一方向走極長的距離，找到馬尼拉房間（死路）", "Walk extremely far in any direction to find the Manila Room (a dead end)")),
    "level_1": node("level_1", "backrooms:level_1",
        "Wiki：Level 1 到 Level 2 的閾界非常穩定，沿著管道與儀表盤逐漸顯現的方向走即可。",
        E("threshold", "level_2", "沿著管道與儀表盤逐漸顯現的方向走（非常穩定）", "Follow the direction where pipes and gauges start to appear (very stable)", weight=8),
        E("door", "level_22", "玻璃門", "A glass door", style="glass"),
        E("door", "level_154", "日光燈走廊盡頭、帶有獨特符號的門", "A door with a unique symbol at the end of a fluorescent-lit hallway"),
        E("door", "level_159", "結冰的金屬門", "A frozen metal door"),
        E("door", "level_218", "掩體門", "A bunker door"),
        E("door", "level_389", "出現在莫名其妙位置的木門", "A wooden door in a nonsensical place", style="wooden"),
        E("door", "level_998", "像電梯一樣的雙開鐵門", "Double iron doors that look like an elevator", style="elevator"),
        E("door", "level_998_2", "純白木門", "A pure white wooden door", style="white"),
        E("other", "the_hub", "依特定順序穿過門與走廊", "Pass through doors and hallways in a specific order"),
        E("threshold", "level_19", "爬進天花板上發著橙光的洞", "Climb into an orange-glowing hole in the ceiling"),
        E("threshold", "level_38", "走在一條故障逐漸加劇的小徑上", "Walk a path that glitches more and more"),
        E("threshold", "level_128", "牆上呈現出室外景色的缺口", "Gaps in the wall that show the outdoors"),
        E("threshold", "level_800", "爬進開放的通風管道", "Crawl into an open air vent"),
        E("noclip", "level_128", "切出某些牆", "Noclip through certain walls"),
        E("noclip", "level_305", "切入一棵枯樹", "Noclip into a dead tree"),
        E("noclip", "level_817", "切入一個裝滿廢金屬的板條箱", "Noclip into a crate full of scrap metal")),
    "level_2": node("level_2", "backrooms:level_2",
        "Wiki：最常用的出口是通往 Level 1、3、4 的未上鎖的門（旁邊的牆上通常留有流浪者的記號）；返回顏色較白的走廊可回到 Level 1。",
        E("door", "level_1", "牆上留有記號的未上鎖出口門", "An unlocked exit door with wanderers' marks on the wall", style="metal"),
        E("door", "level_3", "牆上留有記號的未上鎖出口門", "An unlocked exit door with wanderers' marks on the wall", style="metal"),
        E("door", "level_4", "牆上留有記號的未上鎖出口門", "An unlocked exit door with wanderers' marks on the wall", style="metal"),
        E("threshold", "level_1", "走回顏色較白、較乾淨的走廊", "Walk back toward the whiter, cleaner hallways"),
        E("door", "level_31", "膠合板做的門", "A plywood door", style="wooden"),
        E("door", "level_137", "看起來老舊的木門", "An old-looking wooden door", style="wooden"),
        E("door", "level_70", "刻著「70」、比一般門大得多的門", "An oversized door engraved with \"70\""),
        E("door", "level_283", "漆成彩虹色、比一般門大得多的門", "An oversized door painted in rainbow colors"),
        E("door", "level_175", "藍色的門", "A blue door", style="blue"),
        E("door", "level_20", "寫著「娛樂區」的藍色門", "A blue door marked \"Recreation\"", style="blue"),
        E("door", "level_997", "粉紅色的門", "A pink door"),
        E("door", "level_998", "電梯門外觀的門徑", "A doorway that looks like an elevator door", style="elevator"),
        E("other", "the_hub", "用和 Level 1 一樣的方法切入", "Use the same method as in Level 1")),
    "level_3": node("level_3", "backrooms:level_3",
        "Wiki：搭乘 Level 3 裡的電梯通常可以前往 Level 4 和 Level 55；木門通向 Level 31。",
        E("door", "level_4", "搭乘電梯", "Take an elevator", style="elevator"),
        E("door", "level_55", "搭乘電梯", "Take an elevator", style="elevator"),
        E("door", "level_31", "木門", "A wooden door", style="wooden"),
        S("touch:seat_black", "level_69", "坐上電力房裡汽車的前座，失去知覺", "Sit in the front seat of a car in a power room and pass out")),
    "level_4": node("level_4", "backrooms:level_4",
        "Wiki：出口大多是辦公室風格的樓梯間（通往 Level 5、6），有時是通往 Level 3 的電梯；很少見的地下室樓梯通往 Level 71。",
        E("door", "level_5", "辦公室風格的樓梯間", "An office-style stairwell", style="stairwell"),
        E("door", "level_6", "辦公室風格的樓梯間", "An office-style stairwell", style="stairwell"),
        E("door", "level_3", "電梯", "An elevator", style="elevator"),
        E("door", "level_71", "通往地下室的樓梯（很少見）", "Stairs leading down to a basement (rare)", style="stairwell")),
    "level_5": node("level_5", "backrooms:level_5",
        "Wiki 出口：樓梯回 Level 4、電梯回 Level 3、深入鍋爐房到 Level 6、深色木門到 Level 9，以及許多通往更遠層級的門。",
        E("door", "level_4", "轉身走回帶你來的樓梯", "Turn back to the stairs that brought you here", style="stairwell"),
        E("door", "level_3", "回到電梯", "Go back to the elevator", style="elevator"),
        E("threshold", "level_6", "深入鍋爐房（極度高溫，非常不建議）", "Go deep into the boiler room (extremely hot, not recommended)"),
        E("door", "level_9", "打開一扇深色木門", "Open a dark wooden door", style="dark_wood"),
        E("door", "level_63", "牆、地板或天花板上一扇開著、顯現出森林景象的門", "An open door in a wall, floor or ceiling showing a forest"),
        E("door", "level_98", "主廳裡的金屬門", "A metal door in the main hall", style="metal"),
        E("door", "level_427", "周圍燈光同時閃爍時出現的木門", "A wooden door that appears when all the lights flicker at once", style="wooden"),
        S("use:arcade_red", "level_40", "在鍋爐房玩街機遊戲機", "Play an arcade machine in the boiler room"),
        E("door", "level_78", "鍋爐房裡像氣閘門一樣的大門", "An airlock-like door in the boiler room"),
        E("door", "level_84", "貝弗莉室裡巨大的木製大門", "A giant wooden gate in the Beverly Room"),
        E("door", "level_171", "旅館裡被 M.E.G. 看守的那一側", "The side of the hotel guarded by the M.E.G.", style="dark_wood")),
    "level_6": node("level_6", "backrooms:level_6",
        "Wiki：深入就能找到往下通往 Level 7 的樓梯井（留意微弱的海浪聲）；轉錯彎也可能阻斷回 Level 5 的路。",
        E("door", "level_7", "往下的樓梯井（留意微弱的海浪聲）", "A stairwell leading down (listen for faint waves)", style="stairwell"),
        E("threshold", "level_5", "摸黑走回鍋爐房的方向", "Feel your way back toward the boiler room"),
        E("door", "level_129", "一扇令人感到極冷的巨大鐵門", "A huge iron door that feels freezing cold"),
        S("trip", "level_6_1", "意外被電線絆倒", "Trip over a wire")),
    "level_7": node("level_7", "backrooms:level_7",
        "Wiki：最知名的出口是午夜帶底部海底山側面的岩洞（通往 Level 8）；入口房間西側水下有一扇通往 Level 9 的木門。"
        "模組包：海沒有底，潛到最深處就會進入 Level 8。",
        E("noclip", "level_8", "一直往下潛，潛進海底山的岩洞", "Dive down and down, into the cave in the undersea mountain"),
        E("door", "level_9", "水下石台上的木門（小心棲息在附近的東西）", "A wooden door on an underwater stone platform (beware what lives nearby)", style="wooden"),
        S("drown:2-24", "level_83", "潛入深淵帶，讓自己陷入昏迷", "Dive into the abyssal zone and lose consciousness"),
        S("west:1500", "level_880", "從入口房間划船向西移動極遠的距離", "Row a boat extremely far west from the entrance room")),
    "level_8": node("level_8", "backrooms:level_8",
        "Wiki：「第九大道」是離開 Level 8 最好的路線，直通 Level 9；洞頂的通風管道據稱通往 Level 2（有大量屍鼠）。",
        E("threshold", "level_9", "跟著第九大道的道標走", "Follow the Ninth Avenue waymarkers"),
        E("door", "level_2", "洞頂的通風管道（棲息著大量屍鼠）", "Air vents in the cave ceiling (infested with corpse rats)", style="vent"),
        S("in:tar", "level_41", "掉進焦油坑", "Fall into a tar pit"),
        S("walk:minecraft.iron_block:6", "level_75", "被銀色物質包裹的狹窄隧道", "A narrow tunnel coated in a silver substance"),
        E("noclip", "level_93", "從特定洞穴的牆壁切出", "Noclip through the walls of certain caves"),
        E("door", "level_203", "哈莫茲四號營地附近洞穴裡的一扇門（沒有出口）", "A door in a cave near Hamoz Camp 4 (Level 203 has no exits)"),
        E("noclip", "level_205", "抱著明確的目的從洞頂切出", "Noclip through the cave ceiling with clear intent"),
        E("noclip", "level_69", "從地面掉出去", "Fall through the ground")),
    "level_9": node("level_9", "backrooms:level_9",
        "Wiki：沿著箭頭路牌走 100～200 英里會抵達 Level 11；通往草地的步道通往 Level 9.1 或 Level 10。",
        E("threshold", "level_11", "沿著箭頭路牌一直走", "Keep following the arrow road signs", weight=2),
        E("threshold", "level_10", "走上通往草地的步道", "Take the walkway that leads into the grass"),
        E("threshold", "level_9_1", "走上通往草地的步道", "Take the walkway that leads into the grass"),
        E("noclip", "level_60", "切入街道的地面", "Noclip into the street"),
        E("door", "level_53", "走進房屋（隨機）", "Enter a house (random)"),
        S("walk:minecraft.coarse_dirt:25", "level_113", "沿著輸電線走", "Walk along the power lines"),
        E("door", "level_36", "走路牌途中找到的機場", "An airport found along the road signs", style="glass"),
        S("on:minecraft.yellow_wool", "level_283", "爬過遊樂場裡有白色發光窗戶的管道", "Crawl through a playground tube with glowing white windows")),
    "level_10": node("level_10", "backrooms:level_10",
        "Wiki：找到一條小徑並沿著它長時間行走，最終會到達 Level 11。",
        E("threshold", "level_11", "找到一條小徑，沿著它走很久", "Find a path and follow it for a long time"),
        S("in:minecraft.dandelion", "level_184", "在小麥中找到一片芥花田並走進去", "Find a patch of canola among the wheat and walk into it"),
        S("swim", "level_7", "在湖中游泳（會進入水域層級，研究中）", "Swim in a lake (leads to water levels; still being researched)")),
    "level_11": node("level_11", "backrooms:level_11",
        "Wiki：一些建築會通往 Level 0、1、2、3、4；大公園的草地通往 Level 37；街道旁的偏僻小道可以回到 Level 10。",
        E("door", "level_0", "走進某些建築", "Enter certain buildings", style="glass"),
        E("door", "level_1", "走進某些建築", "Enter certain buildings", style="glass"),
        E("door", "level_2", "走進某些建築", "Enter certain buildings", style="glass"),
        E("door", "level_3", "走進某些建築", "Enter certain buildings", style="glass"),
        E("door", "level_4", "走進某些建築", "Enter certain buildings", style="glass"),
        E("threshold", "level_37", "找到一座大公園，在草地上滾上幾個小時", "Find a large park and roll around on the grass for hours"),
        E("threshold", "level_10", "街道旁的一條偏僻小道", "A secluded trail beside certain streets", weight=2),
        E("noclip", "level_12", "以某些特定的窗戶為導向標切入（安全）", "Use certain windows as a beacon and noclip through (safe)"),
        E("door", "level_13", "走進某棟公寓樓", "Enter a certain apartment building", style="wooden"),
        E("door", "level_20", "走進名為「娛樂區」的建築", "Enter a building called \"Recreation\"", style="blue"),
        E("door", "level_33", "找到一座商場", "Find a shopping mall", style="glass"),
        S("on:sewer_grate", "level_34", "鑽進下水道的排水口", "Go into a sewer drain"),
        S("touch:minecraft.yellow_concrete", "level_43", "坐上一輛計程車（有機會）", "Get in a taxi (sometimes)"),
        S("on:minecraft.cobbled_deepslate", "level_55", "找到一條小巷子（有機會）", "Find an alleyway (sometimes)"),
        S("on:minecraft.polished_deepslate", "level_59", "走進地下地鐵站", "Enter an underground subway station"),
        E("door", "level_60", "走進任何一間洗衣店", "Enter any laundromat", style="glass"),
        E("door", "level_98", "一扇奇怪的金屬門", "A strange metal door", style="metal"),
        E("door", "level_171", "標有「Defratton City Hotel」的旅館", "A hotel marked \"Defratton City Hotel\"", style="glass"),
        S("on:minecraft.gravel", "level_205", "爬過通往空曠地帶的鐵絲網", "Climb a chain-link fence into an empty area")),
    "level_12": node("level_12", "backrooms:level_12",
        "Wiki（SL12M「矩陣」探險紀錄）：坐在主房間的椅子上十五分鐘→試著開鎖著的門→到外面走進一扇一樣的門→等剛好一小時→再開主房間的門（Matrix.java）。Level 13 頁面：隨機、平淡無奇的門通向 Level 13。",
        *[S("matrix", f"level_{n}", "「矩陣」逃生步驟：坐主房間的椅子 → 試那扇鎖著的門 → 走進外面一樣的門 → 等剛好一小時再開門", "The Matrix steps: sit in the main room's chair, try the locked door, walk through a matching door outside, wait exactly an hour, try the door again") for n in (1, 4, 10, 19, 23, 25, 34, 287)],
        E("door", "level_13", "外面隨機、平淡無奇的門", "A random, unremarkable door outside", style="wooden")),
    "level_13": node("level_13", "backrooms:level_13",
        "Wiki：出口通常不顯眼。單調、不顯眼的門通往 Level 0、114、327、395、410；底層往下通往 70 或 208。",
        E("door", "level_0", "單調、不顯眼的門", "A plain, inconspicuous door", style="wooden"),
        E("door", "level_114", "單調、不顯眼的門", "A plain, inconspicuous door", style="wooden"),
        E("door", "level_327", "單調、不顯眼的門", "A plain, inconspicuous door", style="wooden"),
        E("door", "level_395", "單調、不顯眼的門", "A plain, inconspicuous door", style="wooden"),
        E("door", "level_410", "單調、不顯眼的門", "A plain, inconspicuous door", style="wooden"),
        E("door", "level_70", "在底層透過樓梯或電梯往下", "Go down the stairs or elevator from the bottom floor", style="stairwell"),
        E("door", "level_208", "在底層透過樓梯或電梯往下", "Go down the stairs or elevator from the bottom floor", style="stairwell"),
        S("use:table_chess", "level_157", "觸摸房間裡自然出現的西洋棋盤", "Touch a chessboard that appeared in a room on its own"),
        E("door", "level_235", "標有「235」的門", "A door marked \"235\""),
        E("door", "level_275", "紅色的門", "A red door"),
        E("noclip", "level_289", "切入壁紙顏色比較深黃的牆", "Noclip into a wall with darker yellow wallpaper"),
        E("door", "level_387", "進入任何公寓建築（幾乎沒有紀錄）", "Enter any apartment building (almost never recorded)", style="wooden"),
        S("walk:minecraft.stone_brick_stairs:75", "level_280", "（罕見）樓梯開始沒有盡頭地往上延伸", "(Rare) The stairs start to climb endlessly")),
    "level_14": node("level_14", "backrooms:level_14",
        "Wiki：入口——「你現在知道怎麼過來。繼續前進就好，你很接近了。」出口——「你不會擔心這個的。」（沒有已知的出口，也沒有已知的入口）"),
    "level_15": node("level_15", "backrooms:level_15",
        "Wiki：進出 Level 15 非常困難，目前只記錄過兩種方式；唯一可能的出口是引擎室後方發著白光的門框。",
        E("door", "anywhere", "引擎室後方散發白光、裡面像夜空的門框（通往哪裡沒有紀錄）", "A glowing doorframe behind an engine room, with a night sky inside")),
    "level_16": node("level_16", "backrooms:level_16",
        "Wiki：找到並爬上一棵覆蓋著沙子的樹會通往 Level 46；Level 20 頁面：在 Level 16 寒冷的時候看向天空，有機率被傳送到 Level 20。",
        S("on:minecraft.suspicious_sand", "level_46", "找到並爬上一棵覆蓋著沙子的樹", "Find and climb a tree covered in sand"),
        S("on:minecraft.suspicious_sand", "level_46", "冰河期時：站上一片覆蓋著沙子的冰層", "In the ice age: stand on a sheet of ice covered in sand"),
        S("sky", "level_20", "在寒冷的地方抬頭看著天空（有機率）", "Look up at the sky while it is cold (sometimes)")),
    "level_17": node("level_17", "backrooms:level_17",
        "Wiki：唯一已知的出入口是穿過一間不起眼的儲存室；Level 18 頁面：Level 17 有一個通往 Level 18 的入口，但很罕見。",
        E("door", "level_18", "（罕見）一扇加固的艙壁門", "(Rare) A reinforced bulkhead door", style="metal"),
        S("near:minecraft.barrel:15", "anywhere", "穿過一間不起眼的儲存室（通往哪裡沒有紀錄）", "Go through an inconspicuous storage room")),
    "level_18": node("level_18", "backrooms:level_18",
        "Wiki：最簡單的方法是轉身離開，會來到 Level 19；跟著毛絨恐龍走一段時間，會到你想去的層級。",
        E("threshold", "level_19", "轉身離開", "Turn around and leave"),
        S("follow:e_198:60", "anywhere", "跟著毛絨恐龍走一段時間（有時要很久）", "Follow a plush dinosaur for a while (sometimes for a long time)")),
    "level_19": node("level_19", "backrooms:level_19",
        "Wiki：目前沒有出口的紀錄（「溫暖的光芒將會是你的出口」）；Level 20 頁面：Level 19 中破損的門有極小機率通往 Level 20。",
        E("door", "level_20", "（極小機率）破損或被毀壞的門", "(Very rarely) A broken or destroyed door", style="wooden"),
        S("touch:minecraft.shroomlight", "anywhere", "溫暖的光芒將會是你的出口", "The warm glow will be your exit")),
    "level_20": node("level_20", "backrooms:level_20",
        "Wiki：最快、最推薦的出口是等待廳的員工專用門（通往 Level 2）；切入窗戶到 24 / 78；霓虹區遊戲的門有極小機率通往 4 / 21 / 36。",
        E("door", "level_2", "等待廳裡的員工專用門（最推薦）", "A staff-only door in the waiting hall (recommended)", style="metal", weight=6),
        E("noclip", "level_24", "切入等待廳的窗戶", "Noclip into a waiting-hall window"),
        E("noclip", "level_78", "切入等待廳的窗戶", "Noclip into a waiting-hall window"),
        E("door", "level_4", "（極小機率）霓虹區遊戲的門，附近總有出口標誌", "(Very rarely) A game door in the Neon Zone, always near an exit sign", style="wooden"),
        E("door", "level_21", "（極小機率）霓虹區遊戲的門", "(Very rarely) A game door in the Neon Zone", style="wooden"),
        E("door", "level_36", "（極小機率）霓虹區遊戲的門", "(Very rarely) A game door in the Neon Zone", style="wooden"),
        S("touch:minecraft.red_stained_glass", "dangerous", "在霓虹區輸掉遊戲（一定會去到危險的層級）", "Lose a game in the Neon Zone (always leads somewhere dangerous)")),
    "level_37": node("level_37", "backrooms:level_37",
        "Wiki：出口在 130 / 43 / 233，和 0、1、2 沒有直接連結。沒有回到現實的出口。",
        S("drown:0-60", "level_130", "浸入水中", "Submerge yourself in the water"),
        S("walk:minecraft.dark_prismarine:3", "level_43", "封閉、陰暗的隧道", "Enclosed, dark tunnels"),
        E("threshold", "level_233", "走廊有小機率連到 Level 233 相同的走廊", "Hallways sometimes connect to identical hallways in Level 233")),
}
for name, obj in GRAPH.items():
    w(f"data/{NS}/backrooms_levels/{name}.json", obj)

# ---------- 佔位層級 Level 21–999（由 tools/parse_wiki.py 從 Wiki 整理成 tools/wiki_levels.json） ----------
WIKI = json.load(open(os.path.join(os.path.dirname(__file__), "wiki_levels.json"), encoding="utf-8"))
CARDS = {int(k): v for k, v in json.load(open(os.path.join(os.path.dirname(__file__), "level_cards.json"), encoding="utf-8")).items()}
for _r in WIKI.values():      # 索引頁的正式名稱（補上標題空白的、後來有中文的）
    if (_nm := CARDS[_r["n"]]["name"]) and "不存在" not in _nm:
        _r["name"] = _nm
        _r["lang"] = "cn" if _r["n"] in (110, 119, 135) else _r["lang"]
WIKI["level_512"]["name"] = ""                 # 索引頁把模板的名字寫進來了，頁面本身沒有標題
ZH_NAME = {254: "繁星之夜", 604: "沼澤精華"}     # 只有英文頁的：名字自己譯
# Wiki 上沒有任何紀錄的層：沒有描述可以照著做，用編號決定長相，不要四百多層都是同一種房間
NONE_KINDS = ["LIMINAL", "CONCRETE", "OFFICE", "LIMINAL", "WAREHOUSE", "HOTEL", "INDUSTRIAL", "SCHOOL", "LIMINAL", "POOL", "HOUSE", "CONCRETE",
              "HOSPITAL", "MALL", "LIMINAL", "OFFICE", "LIBRARY", "WAREHOUSE", "CONCRETE"]
FOG_BY_KIND = {"LIMINAL": 0x6B6237, "OFFICE": 0x8A8F94, "HOTEL": 0x3A1A14, "MALL": 0xC8C8C8, "SCHOOL": 0x8A8F84,
               "HOSPITAL": 0xC8D4D4, "WAREHOUSE": 0x2E2E2E, "INDUSTRIAL": 0x1C120C, "POOL": 0xBFE3EA, "HOUSE": 0x6E6250,
               "LIBRARY": 0x3A2410, "DARK": 0x000000, "CAVE": 0x070707, "CONCRETE": 0x4A4A4A, "FIELD": 0xB8C4D0,
               "FOREST": 0x5A6058, "DESERT": 0xD8C890, "SNOW": 0xE0E8F0, "OCEAN": 0x0E2A3A, "CITY": 0xB8C4D0}
FAR_BY_KIND = {"DARK": 24, "CAVE": 80, "WAREHOUSE": 150, "MALL": 150, "FIELD": 160, "DESERT": 128, "OCEAN": 96,
               "CITY": 160, "SNOW": 96, "FOREST": 80}
STYLE_EN = {"metal": "A metal door", "wooden": "A wooden door", "white": "A white door", "glass": "A glass door",
            "elevator": "An elevator", "stairwell": "A stairwell door", "dark_wood": "A dark wooden door",
            "vent": "A vent", "blue": "A blue door", "": "A door"}
HOW_EN = {"noclip": "Noclip out (as recorded on the wiki)", "threshold": "Walk on until the surroundings change",
          "other": "Another way (see the wiki)"}
PLACEHOLDERS = {}
PH_NAMES = {}
PH_EXIT_LANG = {}


def jitter(color, n):
    r, g, b = (color >> 16) & 255, (color >> 8) & 255, color & 255
    d = (n * 37) % 21 - 10
    return (max(0, min(255, r + d)) << 16) | (max(0, min(255, g + d // 2)) << 8) | max(0, min(255, b - d))


def dim(skylight, ambient, time, effects):
    d = dim_type(ambient)
    d.update({"has_skylight": skylight, "has_ceiling": not skylight, "effects": effects})
    if time is None:
        del d["fixed_time"]
    else:
        d["fixed_time"] = time
    return d


INDOOR_SKY, REAL_SKY = f"{NS}:indoor", "minecraft:overworld"
for k, d in {"moon": dim(False, 0.55, 18000, INDOOR_SKY),        # 24：黑色天空、被照亮的模型
             "lit": dim(False, 0.3, 18000, INDOOR_SKY),          # 101–200 裡照片很亮的室內
             "blank": dim(False, 0.85, 18000, INDOOR_SKY),       # 138、155：一片白
             "gloom": dim(True, 0.14, 13800, INDOOR_SKY),        # 28、42：沒有太陽的微光
             "sky_day": dim(True, 0.0, 5000, REAL_SKY),
             "dusk": dim(True, 0.08, 13150, REAL_SKY),           # 39：永恆的黃昏
             "sunset": dim(True, 0.05, 12300, REAL_SKY),         # 48：晴朗的日落
             "moonsea": dim(True, 0.22, 18000, REAL_SKY),        # 59、73：永恆的滿月
             "crescent": dim(True, 0.18, 90000, REAL_SKY),      # 97：永恆的彎月
             "cycle": dim(True, 0.0, None, REAL_SKY),            # 46：白天、夜晚、黎明
             "cycle_fog": dim(True, 0.0, None, REAL_SKY)}.items():
    w(f"data/{NS}/dimension_type/{k}.json", d)

import levels_21_50  # noqa: E402
import levels_51_100  # noqa: E402
import levels_101_200  # noqa: E402
import levels_201_300  # noqa: E402
import levels_301_400  # noqa: E402
OWN = levels_21_50.build(E, S) | levels_51_100.build(E, S) | levels_101_200.build(E, S) | levels_201_300.build(E, S) | levels_301_400.build(E, S)

for lid, r in WIKI.items():
    n = r["n"]
    own = OWN.get(n)
    kind = r["kind"] if r["lang"] != "none" else NONE_KINDS[(n * 7 + n // 19) % len(NONE_KINDS)]
    outdoor = kind in ("OCEAN", "FOREST", "DESERT", "SNOW", "CITY", "FIELD")
    dtype = ("outdoor_night" if r["night"] else "outdoor_day") if outdoor else "liminal"
    fog = jitter(FOG_BY_KIND[kind], n)
    cls = r["class"]
    PLACEHOLDERS[lid] = {"kind": kind, "variant": n, "fog": fog, "far": FAR_BY_KIND.get(kind, 120),
                         "drain": round(0.08 if cls < 0 else 0 if cls <= 1 else 0.02 + 0.03 * cls, 3)}
    if own:
        kind = own["kind"]
        dtype = own.get("dtype", "liminal")
        outdoor = kind in ("OCEAN", "FOREST", "DESERT", "SNOW", "CITY", "FIELD")
        fog = own["fog"]
        PLACEHOLDERS[lid].update({"kind": kind, "fog": fog, "far": own["far"]} | ({"drain": own["drain"]} if "drain" in own else {}))
    w(f"data/{NS}/dimension/{lid}.json", {
        "type": f"{NS}:{dtype}",
        "generator": {"type": f"{NS}:backrooms", "biome_source": {"type": "minecraft:fixed", "biome": f"{NS}:{lid}"}, "layout": lid},
    })
    w(f"data/{NS}/worldgen/biome/{lid}.json", {
        "has_precipitation": False, "temperature": 0.8, "downfall": 0.0,
        "effects": {"fog_color": fog, "sky_color": own.get("sky", fog) if own else 0x9CB8D8 if outdoor and not r["night"] else fog,
                    "water_color": (own or {}).get("water", 0x3F5A4A), "water_fog_color": 0x1A2A22, "grass_color": (own or {}).get("grass", 0x8AA860),
                    "mood_sound": {"sound": "minecraft:ambient.cave", "tick_delay": 6000, "block_search_extent": 8, "offset": 2.0}},
        "spawners": {}, "spawn_costs": {}, "carvers": {}, "features": [],
    })
    exits = []
    for i, (ex, en) in enumerate(own["exits"] if own else []):
        exits.append(ex)
        PH_EXIT_LANG[(lid, i)] = (en, ex["desc"], T2S(ex["desc"]))
    for i, e in enumerate([] if own else r["exits"]):
        ex = {"how": e["how"], "to": f"{NS}:{e['to']}", "desc": e["desc"]}
        if e["how"] == "door":
            ex["style"] = e["style"] or "metal"
        if e["weight"] != 1:
            ex["weight"] = e["weight"]
        exits.append(ex)
        if r["lang"] == "en":
            PH_EXIT_LANG[(lid, i)] = (e["desc"], e["desc"], e["desc"])
        else:
            en = STYLE_EN.get(e["style"], "A door") if e["how"] == "door" else HOW_EN[e["how"]]
            PH_EXIT_LANG[(lid, i)] = (en, S2T(e["desc"]), e["desc"])
    w(f"data/{NS}/backrooms_levels/{lid}.json", {"dimension": f"{NS}:{lid}", "_note": "照 Wiki 手動整理" if own else "由 Wiki 自動整理（佔位層級）", "exits": exits})
    name = r["name"]
    if n in ZH_NAME:
        PH_NAMES[lid] = (f"Level {n} — \"{name}\"", f"Level {n} —「{ZH_NAME[n]}」", f"Level {n} —「{T2S(ZH_NAME[n])}」")
    elif r["lang"] == "none":
        PH_NAMES[lid] = (f"Level {n} (unrecorded)", f"Level {n}（尚無紀錄）", f"Level {n}（尚无记录）")
    elif r["lang"] == "en":
        PH_NAMES[lid] = (f"Level {n} — \"{name}\"" if name else f"Level {n}", f"Level {n} —「{name}」" if name else f"Level {n}",
                         f"Level {n} —「{name}」" if name else f"Level {n}")
    else:
        PH_NAMES[lid] = (f"Level {n}", f"Level {n} —「{S2T(name)}」" if name else f"Level {n}", f"Level {n} —「{name}」" if name else f"Level {n}")

# 還沒做的層（401 以後）權重降到四分之一：前面的路大多通往做好的層，偶爾才會走進沒有人記錄過的地方
for _f in os.listdir(os.path.join(RES, f"data/{NS}/backrooms_levels")):
    _p = f"data/{NS}/backrooms_levels/{_f}"
    _o = json.load(open(os.path.join(RES, _p), encoding="utf-8"))
    _num = lambda t: int(t.rsplit("_", 1)[1]) if t.rsplit("_", 1)[-1].isdigit() else 0
    if _num(_f[:-5]) > 400 or not any(_num(e["to"]) > 400 for e in _o["exits"]) or all(_num(e["to"]) > 400 for e in _o["exits"]):
        continue
    for e in _o["exits"]:
        if _num(e["to"]) <= 400:
            e["weight"] = e.get("weight", 1) * 4
    w(_p, _o)

with open(os.path.join(RES, "backrooms_placeholders.json"), "w", encoding="utf-8") as f:
    json.dump(PLACEHOLDERS, f, separators=(",", ":"))

MSG = {
    "exit.not_yet": ("It won't budge yet.", "它現在還打不開。", "它现在还打不开。"),
    "exit.sleepy": ("Your eyelids grow heavy…", "眼皮越來越重……", "眼皮越来越重……"),
    "hazard.absolute_zero": ("The cold here is absolute.", "這裡的寒冷是絕對的。", "这里的寒冷是绝对的。"),
    "hazard.headache": ("The beige walls press on your eyes. Your head is splitting.", "米黃色的牆壓著你的眼睛，頭痛欲裂。", "米黄色的墙压着你的眼睛，头痛欲裂。"),
    "hazard.heat": ("It is far too hot. You are burning through water and food.", "熱得受不了。體力和水分流失得很快。", "热得受不了。体力和水分流失得很快。"),
    "hazard.lift": ("The chair keeps going. It is colder than it was a minute ago.", "纜椅還在往前。比一分鐘前更冷了。", "缆椅还在往前。比一分钟前更冷了。"),
    "hazard.theatre": ("The seat is so comfortable. Why would you ever get up?", "座椅好舒服。為什麼還要站起來呢？", "座椅好舒服。为什么还要站起来呢？"),
    "hazard.vanish": ("The dark is taking you apart. Get back under a street lamp.", "黑暗正在把你一點一點抹掉。快回到路燈底下。", "黑暗正在把你一点一点抹掉。快回到路灯底下。"),
    "hazard.digest": ("The seat is warm. And wet. It is digesting you.", "椅子是溫的，還濕濕的。它正在消化你。", "椅子是温的，还湿湿的。它正在消化你。"),
    "hazard.sewage": ("The black water burns.", "黑色的水在灼燒你。", "黑色的水在灼烧你。"),
    "hazard.road": ("A horn, very close. GET OFF THE ROAD!", "喇叭聲，很近。快離開車道！"),
    "hazard.strobe": ("The walls will not stop flashing. You feel sick.", "牆一直在閃，你想吐。"),
    "hazard.rust": ("You are breathing rust. Cover your head.", "你正在吸進鐵鏽。找個東西罩住頭。", "你正在吸进铁锈。找个东西罩住头。"),
    "hazard.beam": ("THE LIGHT. Get out of its sight!", "那道光。躲開它的視線！", "那道光。躲开它的视线！"),
    "arcade.dead": ("The machine is dead.", "這台早就壞了。"),
    "entry.1": ("You lean into the wall. Keep walking…", "牆比你想的還要冷。", "墙比你想的还要冷。"),
    "entry.2": ("The wall feels a little soft…", "牆摸起來有點軟……", "墙摸起来有点软……"),
    "entry.3": ("You can hear fluorescent lights buzzing.", "你聽見日光燈的嗡嗡聲。", "你听见日光灯的嗡嗡声。"),
    "push.solid": ("This wall is solid. Look for one that flickers black and buzzes.", "這面牆是實心的。找那種會閃黑、會嗡嗡響的牆。"),
    "push.none": ("Nothing gives way. This level has other ways out.", "牆紋絲不動。這一層得找別的出路。", "墙纹丝不动。这一层得找别的出路。"),
    "unrecorded": ("Nobody has mapped this level yet. A green door, never far away, leads back to %s.", "這一層還沒有人記錄過。附近一定有一扇綠色的門，可以回到 %s。"),
    "home.not_here": ("It only works inside the Backrooms.", "只有在後室裡才有用。"),
    "home.locked": ("The key turns, but there is no door yet. Levels explored: %s/%s", "鑰匙轉得動，但還沒有門。走過的層：%s/%s"),
    "home.unlocked": ("There is a key in your pocket. It was not there a moment ago. (Fifteen levels: hold use on the House Key to go home.)", "你的口袋裡多了一把鑰匙，剛才還沒有的。（走過 15 層：按住右鍵使用家門鑰匙，就能回家）"),
    "home.restock": ("The pantry has been refilled. You live alone.", "食物櫃又滿了。你是一個人住的。"),
    "home.rested": ("You slept. Really slept.", "你睡著了。真的睡著了。"),
    "home.lost": ("You kept half of what you carried. The rest is still lying in %s, at %s, %s, %s.", "你只保住了身上一半的東西。其餘的還躺在 %s（%s, %s, %s）。"),
    "home.warn": ("One page of the handbook is circled in red: \"Die in here and you drop %s%% of what you carry.\"", "手冊有一頁被紅筆圈了起來：「死在這裡，身上的東西會掉 %s%%。」"),
    "home.warn2": ("What you drop stays where you died. Don't carry everything valuable at once.", "掉的東西會留在你死掉的地方，可以回去撿。貴重的別全帶在身上。"),
    "home.home": ("You are home.", "你回到家了。"),
    "home.back": ("You are back where you left off.", "你回到了剛才離開的地方。"),
    "home.woke": ("You wake up at home.", "你在家裡醒來。"),
    "home.hunted": ("Something is hunting you. The key will not turn.", "有東西正盯著你，鑰匙轉不動。"),
    "stage.nap": ("Just five more minutes...", "再躺五分鐘就好……"),
    "stage.forget": ("Which pocket did you put it in?", "你剛剛把東西放在哪個口袋？"),
    "stage.12.0": ("The chairs are out of sight. White, in every direction.", "已經看不到桌椅了。每個方向都是白的。"),
    "stage.12.1": ("You have been walking in a straight line. You think.", "你一直走直線。應該吧。"),
    "stage.12.2": ("Someone is walking beside you, just out of view.", "有人走在你旁邊，剛好在視線外。"),
    "stage.12.3": ("You no longer remember what the room looked like.", "你想不起那個房間長什麼樣子了。"),
    "stage.13.0": ("It is quite cosy here, actually.", "其實這裡還滿舒服的。"),
    "stage.13.1": ("You catch yourself calling one of the rooms \"mine\".", "你發現自己把其中一間叫作「我房間」。"),
    "stage.13.2": ("Why did you want to leave, again?", "你當初為什麼想離開？"),
    "stage.13.3": ("You live here. You have always lived here.", "你住在這裡。你一直都住在這裡。"),
    "stage.13.stay0": ("Your hand is on the handle. Maybe tomorrow.", "手已經放在門把上了。還是明天再說吧。"),
    "stage.13.stay1": ("You forgot to turn off the kettle.", "水好像還在燒，先回去看看。"),
    "stage.13.stay2": ("It is late. Going out now would be silly.", "這麼晚了，現在出門太傻了。"),
    "stage.13.stay3": ("You turn around before you know it.", "回過神來，你已經轉身了。"),
    "stage.19.0": ("Was that box there before?", "那個箱子剛剛就在那裡嗎？"),
    "stage.19.1": ("Someone moved downstairs. There is no downstairs.", "樓下有人在走動。這裡沒有樓下。"),
    "stage.19.2": ("The attic smells like your grandmother's house.", "這閣樓聞起來像外婆家。"),
    "stage.19.3": ("You can no longer tell which of these things are real.", "你分不出哪些東西是真的了。"),
    "stage.20": ("It is getting colder. It gets colder the deeper you go.", "越往下越冷。"),
    "stage.31.0": ("You've been skating a while, kid. Lace up and head for the door.", "你已經溜很久了，孩子。鞋帶綁好，往門口走吧。"),
    "stage.31.1": ("I'm not joking. Closing time. You don't want to be here for it.", "我沒在開玩笑。要打烊了，你不會想待到那個時候。"),
    "stage.31.2": ("Out. Now. Please.", "出去。現在。拜託。"),
    "stage.33.0": ("The lights here are dimmer. The signs are a little wrong.", "這裡的燈比較暗，招牌也有點不對。"),
    "stage.33.1": ("Mould on the tiles. No shop has a name any more.", "地磚開始發霉，店家都沒有名字了。"),
    "stage.33.2": ("The mall is rotting, and it is noticing you.", "商場正在腐爛，而且它注意到你了。"),
    "stage.33.3": ("It is burning somewhere ahead. You should have turned back.", "前面有地方在燒。你早該回頭的。"),
    "stage.38.0": ("The walls lean in, just slightly.", "牆壁好像往內傾了一點。"),
    "stage.38.1": ("You keep hearing your own footsteps, late.", "你一直聽到自己的腳步聲，慢了半拍。"),
    "stage.38.2": ("Something here has learned your name.", "這裡有什麼東西學會了你的名字。"),
    "stage.38.3": ("You are not walking deeper. It is swallowing.", "不是你越走越深，是它在往下吞。"),
    "stage.52.0": ("You are being looked at.", "有人在看你。"),
    "stage.52.1": ("Every wall has a side facing you.", "每一面牆都有一面朝著你。"),
    "stage.52.2": ("They do not blink any more.", "它們不再眨眼了。"),
    "stage.52.3": ("Do not look back at them.", "不要回看它們。"),
    "stage.64.0": ("You have been in the dark for a while. So has it.", "你在黑暗裡待了一陣子。它也是。"),
    "stage.64.1": ("The breathing is not yours.", "那個呼吸聲不是你的。"),
    "stage.64.2": ("Find a light.", "去找光。"),
    "stage.64.3": ("FIND A LIGHT.", "去 找 光。"),
    "stage.74.hush": ("The applause stops. Every seat is empty. It has been empty this whole time.", "掌聲停了。每個座位都是空的。一直都是空的。"),
    "stage.74.0": ("Something moved in the wings.", "側幕裡有東西動了一下。"),
    "stage.74.1": ("The spotlight is looking for somebody.", "聚光燈正在找人。"),
    "stage.74.2": ("The show is not over.", "表演還沒結束。"),
    "stage.74.3": ("You are the show.", "你就是表演。"),
    "stage.79": ("The machine knocks once. The whole level answers.", "機器敲了一下，整層都跟著震。"),
    "stage.92": ("The clicking gets faster the further in you go.", "越往裡面走，喀喀聲越密。"),
    "stage.93.0": ("The mountain wakes up. FIND A ROOF.", "山醒了。快找屋頂！"),
    "stage.93.1": ("Rocks are falling.", "石頭開始掉下來了。"),
    "stage.93.2": ("The mountain goes back to sleep.", "山又睡著了。"),
    "boss.18.talk0": ("Ah. A guest. Do sit down.", "啊，有客人。請坐。"),
    "boss.18.talk1": ("You are frightened. I could take that away from you.", "你在害怕。我可以把它拿走。"),
    "boss.18.talk2": ("A handshake is all it takes. A gentleman's agreement.", "握個手就好。君子協定。（右鍵＝握手）"),
    "boss.18.talk3": ("You would never be afraid again.", "你再也不會感到恐懼。"),
    "boss.18.talk4": ("You hesitate. I find that... disappointing.", "你在猶豫。這讓我……有點失望。"),
    "boss.18.talk5": ("Last chance, my friend.", "最後一次機會了，朋友。"),
    "boss.18.doubt": ("Then you doubt me.", "所以，你懷疑我。"),
    "boss.18.half": ("Enough manners.", "禮貌到此為止。"),
    "boss.18.deal": ("A pleasure doing business. I shall be watching.", "合作愉快。我會一直看著你。"),
    "boss.9032.arrive": ("You followed her. They always do.", "你跟著她來了。他們總是如此。"),
    "boss.9032.mercy": ("You know your place. Go. Call it a dream.", "你懂分寸。走吧，就當是一場夢。"),
    "boss.9032.insolent": ("On your knees, or in pieces.", "不跪，那就碎成一塊一塊。"),
    "boss.9032.run": ("How amusing. Run, then. Run!", "有意思。那就跑吧，跑！"),
    "boss.9032.bored": ("...You bore me.", "……沒意思了。"),
    "boss.hint.bow": ("Kneel (hold sneak).", "跪下（按住蹲下）。"),
    "boss.hint.run": ("Do not stop moving.", "不要停下來。"),
    "boss.hint.charge": ("It lifts its sword. Get a wall behind you and step aside.", "他舉起劍了。背對一面牆，然後閃開。"),
    "boss.hint.stunned": ("It hit the wall. Now!", "他撞上去了，就是現在！"),
    "boss.hint.hooves": ("Hoofbeats. There are no horses here.", "馬蹄聲。這裡沒有馬。"),
    "boss.hint.deep": ("Something vast turns towards you. It has never seen light.", "有個巨大的東西轉向你。牠從沒見過光。"),
    "boss.hint.shallow": ("It heard you. Swim slowly. Loud noises hurt it.", "牠聽見你了。慢慢游。巨大的聲響會讓牠難受。"),
    "boss.hint.light": ("It recoils from the light.", "牠避開了光。"),
    "boss.hint.deaf": ("The noise stuns it.", "巨響讓牠昏了頭。"),
    "boss.hint.quiet": ("It cannot hear you.", "牠聽不見你。"),
    "boss.hint.web": ("It spits. Move!", "牠吐絲了，快離開原地！"),
    "boss.hint.queen": ("The brood goes silent. Something bigger is coming.", "幼體突然安靜了。更大的要來了。"),
    "boss.hint.whirl": ("The current is pulling you in. Get out while you can.", "水流正把你往裡面拉。趁還走得掉快離開。"),
    "push.thin": ("The wall is giving way…", "牆在往後退……", "墙在往后退……"),
    "hazard.trench": ("Rifles in no man's land have found you. GET BACK IN THE TRENCH.", "無人區的步槍已經瞄準你了。快回戰壕裡！", "无人区的步枪已经瞄准你了。快回战壕里！"),
    "flight.wait": ("Flight to Level %s is not boarding yet. Please wait %s s.", "前往 Level %s 的航班尚未開始登機，請再等候 %s 秒。"),
    "matrix.sit": ("You sit down. It is very quiet.", "你坐了下來。非常安靜。"),
    "matrix.sit_more": ("Your thoughts start to blur. Keep sitting.", "思緒開始變得模糊。再坐一會兒。"),
    "matrix.stand": ("It feels like fifteen minutes. Get up and try the door.", "感覺過了十五分鐘。起身，去試試那扇門。"),
    "matrix.locked": ("Locked. Leave through a corner and find a door just like this one outside.", "鎖著。從角落走出去，在外面找一扇一模一樣的門。"),
    "matrix.return": ("You are back in the main room. Now wait exactly one hour.", "你回到了主房間。現在，等剛好一小時。"),
    "matrix.again": ("You are back in the main room.", "你又回到了主房間。"),
    "matrix.half": ("About half an hour.", "大概過了半小時。"),
    "matrix.now": ("One hour. The handle clicks.", "一小時。門把喀了一聲。"),
    "matrix.late": ("Too late. Try the locked door and start over.", "太晚了。再去試一次那扇鎖著的門，重來一遍。"),
    "matrix.early": ("Not yet.", "還不到時候。"),
    "matrix.shut": ("It's locked. There is a table and a chair in the middle of the room.", "鎖著。房間中央有一張桌子和一把椅子。"),
}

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
    "stairwell_door": ("Stairwell Door", "樓梯間門", "楼梯间门"),
    "dark_wood_door": ("Dark Wooden Door", "深色木門", "深色木门"),
    "vent_grate": ("Vent Grate", "通風口格柵", "通风口格栅"),
    "blue_door": ("Blue Door", "藍色的門", "蓝色的门"),
    "office_carpet": ("Office Carpet", "辦公室地毯", "办公室地毯"),
    "hotel_wallpaper": ("Hotel Wallpaper", "旅館壁紙", "旅馆壁纸"),
    "hotel_carpet": ("Hotel Carpet", "旅館地毯", "旅馆地毯"),
    "threshold": ("Threshold", "閾界", "阈界"),
    "exit_sign": ("Exit Sign", "出口標誌", "出口标志"),
}
BLOCK_NAMES.update(LV0)
BLOCK_NAMES["damp_carpet_stairs"] = ("Damp Carpet Stairs", "潮濕地毯樓梯", "潮湿地毯楼梯")
BLOCK_NAMES["stagnant_fluid"] = ("Stagnant Fluid", "不明積水", "不明积水")
for b in BLOCKS2:
    BLOCK_NAMES[b[0]] = (b[1], b[2], b[3])
for b in BLOCKS3:
    BLOCK_NAMES[b[0]] = b[3:6]
BLOCK_NAMES["return_door"] = ("Way Back", "回頭的門", "回头的门")
BLOCK_NAMES["rusty_door"] = ("Rusty Door", "生鏽的門", "生锈的门")
LEVEL_NAMES = {
    "level_0": ("Level 0 — The Lobby", "Level 0 —「大廳」", "Level 0 —「大厅」"),
    "level_1": ("Level 1 — Habitable Zone", "Level 1 —「適居地帶」", "Level 1 —「宜居地带」"),
    "level_2": ("Level 2 — Pipe Dreams", "Level 2 —「管道夢境」", "Level 2 —「管道梦境」"),
    "level_3": ("Level 3 — Electrical Station", "Level 3 —「發電站」", "Level 3 —「发电站」"),
    "level_4": ("Level 4 — Abandoned Office", "Level 4 —「廢棄辦公室」", "Level 4 —「废弃办公室」"),
    "level_5": ("Level 5 — Terror Hotel", "Level 5 —「恐怖旅館」", "Level 5 —「恐怖旅馆」"),
    "level_6": ("Level 6 — Lights Out", "Level 6 —「熄燈之時」", "Level 6 —「熄灯之时」"),
    "level_7": ("Level 7 — Thalassophobia", "Level 7 —「深海恐懼症」", "Level 7 —「深海恐惧症」"),
    "level_8": ("Level 8 — Cave System", "Level 8 —「岩洞系統」", "Level 8 —「岩洞系统」"),
    "level_9": ("Level 9 — The Suburbs", "Level 9 —「郊區」", "Level 9 —「郊区」"),
    "level_10": ("Level 10 — Field of Wheat", "Level 10 —「豐裕」", "Level 10 —「丰裕」"),
    "level_11": ("Level 11 — The Endless City", "Level 11 —「無垠城市」", "Level 11 —「无垠城市」"),
    "level_12": ("Level 12 — Matrix", "Level 12 —「矩陣」", "Level 12 —「矩阵」"),
    "level_13": ("Level 13 — Boiling Frog", "Level 13 —「溫水煮青蛙」", "Level 13 —「温水煮青蛙」"),
    "level_14": ("Level 14 — Paradise", "Level 14 —「天堂」", "Level 14 —「天堂」"),
    "level_15": ("Level 15 — Future Hallways", "Level 15 —「未來走廊」", "Level 15 —「未来走廊」"),
    "level_16": ("Level 16 — Terrain Shift", "Level 16 —「地形轉變」", "Level 16 —「地形转变」"),
    "level_17": ("Level 17 — Plane #17", "Level 17 —「平面 #17」", "Level 17 —「平面 #17」"),
    "level_18": ("Level 18 — Memories", "Level 18 —「回憶」", "Level 18 —「回忆」"),
    "level_19": ("Level 19 — The Attic", "Level 19 —「閣樓」", "Level 19 —「阁楼」"),
    "level_20": ("Level 20 — Boreas' Building", "Level 20 —「玻瑞阿斯的建築」", "Level 20 —「玻瑞阿斯的建筑」"),
    "level_37": ("Level 37 — The Poolrooms", "Level 37 —「泳池房」", "Level 37 —「泳池房」"),
    "unknown": ("an unknown level", "未知的層級", "未知的层级"),
    "anywhere": ("wherever you want to go", "你想去的層級", "你想去的层级"),
    "dangerous": ("a dangerous level", "危險的層級", "危险的层级"),
    # 尚未做出來、但會出現在出口說明裡的地方
    "overworld": ("Reality (the Frontrooms)", "現實（前廳）", "现实（前厅）"),
    "the_hub": ("The Hub", "樞紐", "枢纽"),
}
ADV = {
    "root": (("The Backrooms", "If you're not careful and you noclip out of reality..."),
             ("後室", "如果你不小心，切出了現實……"), ("后室", "如果你不小心，切出了现实……")),
    "almond_water": (("Almond Water", "Drink almond water to steady your mind."),
                     ("杏仁水", "喝下杏仁水，穩住理智。"), ("杏仁水", "喝下杏仁水，稳住理智。")),
    "level_1": (("Habitable Zone", "Find an exit out of Level 0."),
                ("適居地帶", "找到 Level 0 的出口。"), ("宜居地带", "找到 Level 0 的出口。")),
    "level_2": (("Pipe Dreams", "Go deeper."), ("管道夢境", "再往深處走。"), ("管道梦境", "再往深处走。")),
    "level_3": (("Electrical Station", "Take a marked door out of Level 2."), ("發電站", "穿過 Level 2 有記號的門。"), ("发电站", "穿过 Level 2 有记号的门。")),
    "level_4": (("Abandoned Office", "Nobody comes to work anymore."), ("廢棄辦公室", "再也沒有人來上班了。"), ("废弃办公室", "再也没有人来上班了。")),
    "level_5": (("Terror Hotel", "Check in. Never check out."), ("恐怖旅館", "入住，然後永遠不退房。"), ("恐怖旅馆", "入住，然后永远不退房。")),
    "level_6": (("Lights Out", "There is nothing here."), ("熄燈之時", "這裡什麼都沒有。"), ("熄灯之时", "这里什么都没有。")),
    "level_7": (("Thalassophobia", "The sea has no bottom."), ("深海恐懼症", "海沒有底。"), ("深海恐惧症", "海没有底。")),
    "level_8": (("Cave System", "Stay on Ninth Avenue."), ("岩洞系統", "別離開第九大道。"), ("岩洞系统", "别离开第九大道。")),
    "level_9": (("The Suburbs", "Endless night."), ("郊區", "永遠的夜晚。"), ("郊区", "永远的夜晚。")),
    "level_10": (("Field of Wheat", "The wheat is always ripe."), ("豐裕", "麥子永遠是熟的。"), ("丰裕", "麦子永远是熟的。")),
    "level_11": (("The Endless City", "Follow the road signs out of the suburbs."), ("無垠城市", "沿著路牌走出郊區。"), ("无垠城市", "沿着路牌走出郊区。")),
    "level_12": (("Matrix", "Look through the windows of Level 11."), ("矩陣", "透過 Level 11 的窗戶看出去。"), ("矩阵", "透过 Level 11 的窗户看出去。")),
    "level_13": (("Boiling Frog", "It's so comfortable here."), ("溫水煮青蛙", "這裡好舒服。"), ("温水煮青蛙", "这里好舒服。")),
    "level_14": (("Paradise", "You already know how to get here."), ("天堂", "你現在知道怎麼過來。"), ("天堂", "你现在知道怎么过来。")),
    "level_15": (("Future Hallways", "Hard to get in, harder to get out."), ("未來走廊", "很難進來，更難出去。"), ("未来走廊", "很难进来，更难出去。")),
    "level_16": (("Terrain Shift", "Wasn't this place explored before?"), ("地形轉變", "這裡以前不是被探索過嗎？"), ("地形转变", "这里以前不是被探索过吗？")),
    "level_17": (("Plane #17", "Civilians are not allowed aboard."), ("平面 #17", "平民不得登艦。"), ("平面 #17", "平民不得登舰。")),
    "level_18": (("Memories", "Just turn around and leave."), ("回憶", "轉身離開就好。"), ("回忆", "转身离开就好。")),
    "level_19": (("The Attic", "Don't crawl into the glowing hole."), ("閣樓", "別爬進那個發光的洞。"), ("阁楼", "别爬进那个发光的洞。")),
    "level_20": (("Boreas' Building", "A blue door marked \"Recreation\"."), ("玻瑞阿斯的建築", "寫著「娛樂區」的藍色門。"), ("玻瑞阿斯的建筑", "写着“娱乐区”的蓝色门。")),
    "level_37": (("The Poolrooms", "It's quiet here. Too quiet."),
                 ("泳池房", "這裡很安靜。太安靜了。"), ("泳池房", "这里很安静。太安静了。")),
}
# 實體（見 tools/gen_entities.py）
import gen_entities  # noqa: E402
ENT_LANG = gen_entities.write(w, {f[:-5] for f in os.listdir(os.path.join(os.path.dirname(__file__), "..", "mod", "src", "main",
                                                                          "resources", "data", NS, "dimension"))})

# 馬尼拉房間裡的 M.E.G. 文件（內容依 Level 0 頁面整理）
MANILA = [
    ("If you are reading this, you walked very far.\n\nThis is the Manila Room. Other wanderers can be met here. It is a dead end: there is no exit from Level 0 in this room.",
     "能讀到這張紙，代表你走了很遠。\n\n這裡是馬尼拉房間，在這裡可以遇到其他流浪者。但這是一條死路，這裡沒有離開 Level 0 的出口。",
     "能读到这张纸，代表你走了很远。\n\n这里是马尼拉房间，在这里可以遇到其他流浪者。但这是一条死路，这里没有离开 Level 0 的出口。"),
    ("The only way out is to noclip. Find a stretch of wall that feels wrong: the buzzing skips, the seam does not line up. Lean into it and keep walking.",
     "離開的唯一方法是「切出」。找一面不太對勁的牆：靠近時嗡鳴會斷一下，接縫對不齊。貼著它，一直往前走。",
     "离开的唯一方法是“切出”。找一面不太对劲的墙：靠近时嗡鸣会断一下，接缝对不齐。贴着它，一直往前走。"),
    ("The halls change when you are not looking. Do not trust your own tracks.\n\nIf the wallpaper peels red and the carpet turns sticky, turn around at once.\n\nDo not drink from the carpet.",
     "你沒在看的時候，走廊會改變。別相信自己的足跡。\n\n如果壁紙剝落露出紅色、地毯變黏，馬上回頭。\n\n不要喝地毯裡的液體。",
     "你没在看的时候，走廊会改变。别相信自己的足迹。\n\n如果壁纸剥落露出红色、地毯变黏，马上回头。\n\n不要喝地毯里的液体。"),
]
for idx, lang in enumerate(["en_us", "zh_tw", "zh_cn"]):
    L = {}
    for b, names in BLOCK_NAMES.items():
        L[f"block.{NS}.{b}"] = names[idx]
    L[f"item.{NS}.almond_water"] = ("Almond Water", "杏仁水", "杏仁水")[idx]
    L["gamerule.backroomsDeathLoss"] = ("Backrooms: percentage of items lost on death", "後室：死亡時失去的物品百分比", "后室：死亡时失去的物品百分比")[idx]
    L[f"{NS}.level.home"] = ("Home", "家", "家")[idx]
    L[f"item.{NS}.home_key"] = ("House Key", "家門鑰匙", "家门钥匙")[idx]
    L[f"item.{NS}.home_key.tip"] = ("Hold use for 5 seconds: go home (after exploring 15 levels). At home: go back where you left.", "走過 15 層後，按住右鍵 5 秒：回家。在家裡用：回到剛才離開的地方", "走过 15 层后，按住右键 5 秒：回家。在家里用：回到刚才离开的地方")[idx]
    L[f"item.{NS}.flashlight"] = ("Flashlight", "手電筒", "手电筒")[idx]
    L[f"item.{NS}.battery"] = ("Battery", "電池", "电池")[idx]
    L[f"block.{NS}.flashlight_beam"] = ("Flashlight Beam", "手電筒光", "手电筒光")[idx]
    L[f"{NS}.flashlight.charge"] = ("Charge: %s:%s", "電量：%s:%s", "电量：%s:%s")[idx]
    L[f"{NS}.flashlight.tip"] = ("Use: on/off · Sneak + use: recharge with a battery",
                                 "右鍵開關 · 潛行右鍵用電池充電", "右键开关 · 潜行右键用电池充电")[idx]
    L[f"{NS}.flashlight.dead"] = ("The flashlight is out of battery.", "手電筒沒電了。", "手电筒没电了。")[idx]
    L[f"{NS}.flashlight.full"] = ("The battery is already full.", "電量已經是滿的。", "电量已经是满的。")[idx]
    L[f"{NS}.flashlight.no_battery"] = ("You have no batteries.", "你身上沒有電池。", "你身上没有电池。")[idx]
    L[f"{NS}.flashlight.charged"] = ("New battery in.", "換上了新電池。", "换上了新电池。")[idx]
    L[f"itemGroup.{NS}"] = ("Backrooms", "後室", "后室")[idx]
    for l, names in LEVEL_NAMES.items():
        L[f"{NS}.level.{l}"] = names[idx]
    L[f"{NS}.escaped"] = ("You woke up. Was it all a dream?", "你醒了過來。那一切都是夢嗎？", "你醒了过来。那一切都是梦吗？")[idx]
    L[f"{NS}.no_light"] = ("The light dies the moment you set it down.", "光源一放下就失去了作用。", "光源一放下就失去了作用。")[idx]
    L[f"{NS}.woke_up"] = ("You wake up on damp carpet. You are still in the Backrooms.", "你在潮濕的地毯上醒來。你還在後室裡。", "你在潮湿的地毯上醒来。你还在后室里。")[idx]
    L[f"subtitles.{NS}.entity.breath"] = ("Something breathes", "有東西在呼吸", "有东西在呼吸")[idx]
    L[f"key.{NS}.zoom"] = ("Zoom (hold; scroll to adjust)", "放大鏡（按住，滾輪調整倍率）", "放大镜（按住，滚轮调整倍率）")[idx]
    L[f"key.categories.{NS}"] = ("Backrooms", "後室", "后室")[idx]
    L[f"{NS}.door.locked"] = ("It's locked.", "門鎖住了。", "门锁住了。")[idx]
    for k, v in HANDBOOK_TEXT.items():
        L[f"{NS}.log.{k}"] = (v[1], v[0], T2S(v[0]))[idx]
    L[f"item.{NS}.field_log"] = ("Wanderer's Handbook", "流浪者手冊", "流浪者手册")[idx]
    L[f"item.{NS}.field_log.tip"] = ("Use to open. Someone else's name is scratched off the cover.", "右鍵翻開。封面上別人的名字被刮掉了。", "右键翻开。封面上别人的名字被刮掉了。")[idx]
    L[f"{NS}.exits.header"] = ("Known exits (M.E.G. records):", "已知出口（M.E.G. 紀錄）：", "已知出口（M.E.G. 记录）：")[idx]
    L[f"{NS}.exits.none"] = ("No known exits. Noclipping here wakes you in Level 0, 1 or 2.", "沒有已知的出口。在這裡切出會回到 Level 0、1 或 2。", "没有已知的出口。在这里切出会回到 Level 0、1 或 2。")[idx]
    L[f"{NS}.exits.chance"] = (" (~%s%%)", "（約 %s%%）", "（约 %s%%）")[idx]
    L[f"{NS}.exits.no_noclip"] = ("[Noclip] No known noclip destinations here: you only wake up elsewhere in this level.",
                                 "[切出] 這一層沒有已知的切出去處，只會在同一層的別處醒來。",
                                 "[切出] 这一层没有已知的切出去处，只会在同一层的别处醒来。")[idx]
    for how, names in {"door": ("[Door]", "[門]", "[门]"), "threshold": ("[Threshold]", "[閾界]", "[阈界]"),
                       "noclip": ("[Noclip]", "[切出]", "[切出]"), "other": ("[Other]", "[其他]", "[其他]"), "special": ("[Special]", "[特殊]", "[特殊]")}.items():
        L[f"{NS}.exits.how.{how}"] = names[idx]
    for lid, names in PH_NAMES.items():
        L[f"{NS}.level.{lid}"] = names[idx]
    for (lid, i), texts in PH_EXIT_LANG.items():
        L[f"{NS}.exit.{lid}.{i}"] = texts[idx]
    for lvl, obj in GRAPH.items():
        for i, e in enumerate(obj["exits"]):
            L[f"{NS}.exit.{lvl}.{i}"] = e["desc"] if idx == 1 else (EN_DESC[lvl][i] if idx == 0 else T2S(e["desc"]))
    for k, v in MSG.items():
        L[f"{NS}.{k}"] = (v[0], v[1], T2S(v[1]))[idx]
    story_def.lang(L, idx, NS, T2S)
    for n in range(1000):
        L[f"{NS}.card.level_{n}"] = cards.chat(n)[idx]
    L[f"{NS}.level.anywhere"] = ("anywhere", "任何地方", "任何地方")[idx]
    L[f"{NS}.level.below_38"] = ("one of Levels 0-37", "Level 0～37 的其中一層", "Level 0～37 的其中一层")[idx]
    L[f"{NS}.level.back"] = ("the level you came from", "你來的那一層", "你来的那一层")[idx]
    L[f"{NS}.hud.sanity"] = ("Sanity %s", "理智 %s", "理智 %s")[idx]
    L[f"death.attack.{NS}.acid"] = ("%1$s dissolved in the black liquid", "%1$s 溶進了黑色的液體裡", "%1$s 溶进了黑色的液体里")[idx]
    for k, v in {"madness": ("%1$s lost their mind", "%1$s 失去了理智"), "infection": ("%1$s was taken by the living abyss", "%1$s 被活體深淵侵染了"),
                 "radiation": ("%1$s stayed in the hot zone too long", "%1$s 在輻射區待太久了"), "eruption": ("%1$s was buried by the eruption", "%1$s 被火山碎屑埋住了"),
                 "kraken": ("%1$s was dragged into the whirlpool", "%1$s 被捲進了漩渦"), "swallowed": ("The ground swallowed %1$s whole", "大地把 %1$s 吞了下去")}.items():
        for s in ("", ".player"):
            L[f"death.attack.{NS}.{k}{s}"] = (v[0], v[1], T2S(v[1]))[idx]
    L[f"death.attack.{NS}.acid.player"] = L[f"death.attack.{NS}.acid"]
    L[f"subtitles.{NS}.noclip"] = ("Reality tears", "現實撕裂", "现实撕裂")[idx]
    L[f"subtitles.{NS}.level0.voices"] = ("Someone speaks", "有人在說話？", "有人在说话？")[idx]
    L[f"subtitles.{NS}.dread"] = ("Something, far away", "很遠的地方，有什麼", "很远的地方，有什么")[idx]
    L[f"subtitles.{NS}.level0.scratching"] = ("Scratching behind the wall", "牆後的抓刮聲", "墙后的抓刮声")[idx]
    L[f"subtitles.{NS}.level0.insects"] = ("Insects chirp", "蟲鳴", "虫鸣")[idx]
    L[f"{NS}.manila.title"] = ("M.E.G. Notice", "M.E.G. 告示", "M.E.G. 告示")[idx]
    for i, pg in enumerate(MANILA):
        L[f"{NS}.manila.{i}"] = pg[idx]
    L[f"subtitles.{NS}.light_buzz"] = ("Light buzzes", "燈管嗡嗡作響", "灯管嗡嗡作响")[idx]
    for a, names in ADV.items():
        L[f"advancements.{NS}.{a}.title"] = names[idx][0]
        L[f"advancements.{NS}.{a}.description"] = names[idx][1]
    L.update(OBJ_LANG[idx])
    L.update(ENT_LANG[idx])
    w(f"assets/{NS}/lang/{lang}.json", L)


print("data ok")
