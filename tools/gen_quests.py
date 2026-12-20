#!/usr/bin/env python3
"""產生 FTB Quests 任務線（SNBT）。輸出到 pack/config/ftbquests/quests/。
任務只用原版物資當獎勵，物資的取得方式也照原版（合成、補給箱）。"""
import hashlib
import os

OUT = os.path.join(os.path.dirname(__file__), "..", "pack", "config", "ftbquests", "quests")


def qid(name):
    """由名字產生固定的 16 位 ID，重跑腳本 ID 不會變（玩家進度不會掉）。"""
    return hashlib.sha1(name.encode()).hexdigest()[:16].upper()


CHAPTER = qid("chapter:survival_guide")

from opencc import OpenCC  # noqa: E402

T2S = OpenCC("t2s").convert


def Q(key, x, y, icon, deps, rewards, zh, en):
    """一個「抵達某層」的任務；簡體由繁體自動轉換。"""
    cn = (T2S(zh[0]), T2S(zh[1]), [T2S(l) for l in zh[2]])
    return (key, x, y, icon, deps, [("dimension", f"backrooms:{key}")], [r if r[0] == "xp" else ("item",) + r[1:] for r in rewards],
            "circle", {"zh_tw": zh, "zh_cn": cn, "en_us": en})

# (key, x, y, icon, deps, tasks, rewards, shape, text)
# text = {lang: (title, subtitle, [description lines])}
QUESTS = [
    ("prepare", -1.5, 0, "minecraft:torch", [],
     [("item", "minecraft:torch", 16), ("item", "minecraft:bread", 8)],
     [("xp", 50)], "square",
     {"zh_tw": ("出發前的準備", "沒有人是準備好才進去的。", [
         "後室裡沒有太陽、沒有怪物生成，也沒有礦。",
         "你能帶進去的，就是你全部的東西。",
         "", "帶上火把和食物——在黑暗的房間裡，理智掉得特別快。"]),
      "zh_cn": ("出发前的准备", "没有人是准备好才进去的。", [
         "后室里没有太阳、没有怪物生成，也没有矿。", "你能带进去的，就是你全部的东西。",
         "", "带上火把和食物——在黑暗的房间里，理智掉得特别快。"]),
      "en_us": ("Before You Go", "Nobody is ever ready.", [
         "There is no sun in the Backrooms, no mobs, no ores.", "What you bring is all you have.",
         "", "Bring torches and food. Your sanity drains faster in the dark."])}),

    ("noclip", 0, 0, "backrooms:noclip_block", [],
     [("dimension", "backrooms:level_0")],
     [("item", "backrooms:almond_water", 2)], "circle",
     {"zh_tw": ("切出現實", "如果你不小心……", [
         "有兩種方法會掉進後室：",
         "- 在主世界被卡進牆裡窒息時，有機率&e切出&r。",
         "- 用 黃色羊毛、終界珍珠、終界之眼 合成&e切出方塊&r，然後走進去。",
         "", "你會醒在 &6Level 0「大廳」&r。"]),
      "zh_cn": ("切出现实", "如果你不小心……", [
         "有两种方法会掉进后室：", "- 在主世界被卡进墙里窒息时，有几率&e切出&r。",
         "- 用 黄色羊毛、末影珍珠、末影之眼 合成&e切出方块&r，然后走进去。", "", "你会醒在 &6Level 0「大厅」&r。"]),
      "en_us": ("Noclip Out of Reality", "If you're not careful...", [
         "There are two ways to fall into the Backrooms:",
         "- Suffocating inside a wall in the Overworld may &enoclip&r you.",
         "- Craft a &eNoclip Block&r (yellow wool, ender pearls, an eye of ender) and walk into it.",
         "", "You will wake up in &6Level 0 - The Lobby&r."])}),

    ("almond_water", 1.5, -1.5, "backrooms:almond_water", ["noclip"],
     [("advancement", "backrooms:almond_water")],
     [("item", "backrooms:almond_water", 2)], "circle",
     {"zh_tw": ("杏仁水", "唯一可靠的東西。", [
         "理智值會在後室裡慢慢下降。太低時你會聽見不存在的聲音、眼前發黑。",
         "杏仁水可以恢復 35 點理智。", "", "在補給箱裡找，或用 玻璃瓶＋可可豆＋糖 自己調。"]),
      "zh_cn": ("杏仁水", "唯一可靠的东西。", [
         "理智值会在后室里慢慢下降。太低时你会听见不存在的声音、眼前发黑。",
         "杏仁水可以恢复 35 点理智。", "", "在补给箱里找，或用 玻璃瓶＋可可豆＋糖 自己调。"]),
      "en_us": ("Almond Water", "The only thing you can trust.", [
         "Your sanity slowly drains in the Backrooms. When it gets low you hear things and your vision darkens.",
         "Almond Water restores 35 sanity.", "", "Find it in supply crates, or mix a glass bottle, cocoa beans and sugar."])}),

    ("level_1", 1.5, 0, "backrooms:fluorescent_light", ["noclip"],
     [("dimension", "backrooms:level_1")],
     [("item", "minecraft:bread", 6), ("item", "minecraft:torch", 8)], "circle",
     {"zh_tw": ("適居地帶", "Level 0 沒有門。", [
         "Level 0 的唯一出路是&e切出&r。",
         "留意那些看起來「錯掉」的牆面和地板——或者，乾脆挖穿地板往下掉。",
         "", "&6Level 1「適居地帶」&r是個巨大的混凝土倉庫，有補給。"]),
      "zh_cn": ("宜居地带", "Level 0 没有门。", [
         "Level 0 的唯一出路是&e切出&r。", "留意那些看起来“错掉”的墙面和地板——或者，干脆挖穿地板往下掉。",
         "", "&6Level 1「宜居地带」&r是个巨大的混凝土仓库，有补给。"]),
      "en_us": ("The Habitable Zone", "Level 0 has no doors.", [
         "The only way out of Level 0 is to &enoclip&r.",
         "Watch for walls and floors that look *wrong*, or just dig through the floor.",
         "", "&6Level 1 - Habitable Zone&r is a vast concrete warehouse with supplies."])}),

    ("supplies", 3, -1.5, "minecraft:chest", ["level_1"],
     [("item", "minecraft:lantern", 1), ("item", "backrooms:almond_water", 3)],
     [("xp", 100)], "square",
     {"zh_tw": ("搜刮補給", "前人留下的東西。", [
         "Level 1 的柱子旁邊偶爾有補給箱。", "找到提燈和杏仁水，再往深處走。"]),
      "zh_cn": ("搜刮补给", "前人留下的东西。", ["Level 1 的柱子旁边偶尔有补给箱。", "找到提灯和杏仁水，再往深处走。"]),
      "en_us": ("Scavenge", "Left behind by those before you.", [
         "Supply crates sit next to some pillars in Level 1.", "Find a lantern and some Almond Water before going deeper."])}),

    ("level_2", 3, 0, "backrooms:rusty_pipes", ["level_1"],
     [("dimension", "backrooms:level_2")],
     [("item", "backrooms:almond_water", 2)], "circle",
     {"zh_tw": ("管道夢境", "跟著管線走。", [
         "Level 1 有些走廊會比別的更長。",
         "往牆上開始出現&e管道與儀表板&r的方向一直走——這是一道&e平滑閾界&r。",
         "", "&6Level 2&r 又熱、又窄、又暗。走回顏色比較白的走廊，就能回到 Level 1。"]),
      "zh_cn": ("管道梦境", "跟着管线走。", [
         "Level 1 有些走廊会比别的更长。", "往墙上开始出现&e管道与仪表板&r的方向一直走——这是一道&e平滑阈界&r。",
         "", "&6Level 2&r 又热、又窄、又暗。走回颜色比较白的走廊，就能回到 Level 1。"]),
      "en_us": ("Pipe Dreams", "Follow the pipes.", [
         "Some corridors in Level 1 run longer than the rest.",
         "Keep walking where &epipes and gauges&r start to appear on the walls. This is a &esmooth threshold&r.",
         "", "&6Level 2&r is hot, narrow and dark. Walk back toward the whiter corridors to return to Level 1."])}),

    *[Q(*args) for args in [
        ("level_3", 4.5, -1.5, "minecraft:iron_block", ["level_2"], [("item", "minecraft:iron_ingot", 4)],
         ("發電站", "機器的轟鳴。", ["Level 2 牆上留有&e記號&r的未上鎖出口門，有些通往&6Level 3「發電站」&r。",
                                  "這裡又熱又吵，到處是磚牆和機器。", "", "搭乘&e電梯&r可以前往 Level 4。"]),
         ("Electrical Station", "The hum of machines.", ["Some of the &emarked&r unlocked exit doors in Level 2 lead to &6Level 3 - Electrical Station&r.",
                                  "It is hot and loud, full of brick walls and machinery.", "", "Take an &eelevator&r to reach Level 4."])),
        ("level_4", 4.5, 1.5, "backrooms:office_carpet", ["level_2"], [("item", "minecraft:bread", 6)],
         ("廢棄辦公室", "空無一人的辦公室。", ["從 Level 2 的出口門或 Level 3 的電梯都能來到&6Level 4&r。",
                                  "這裡相對安全，燈光充足。", "", "辦公室風格的&e樓梯間門&r通往 Level 5 或 Level 6。"]),
         ("Abandoned Office", "An office with no one in it.", ["Level 2's exit doors and Level 3's elevators both lead to &6Level 4&r.",
                                  "It is relatively safe and well lit.", "", "Office-style &estairwell doors&r lead to Level 5 or Level 6."])),
        ("level_5", 6, 1.5, "backrooms:hotel_wallpaper", ["level_4"], [("item", "minecraft:lantern", 1)],
         ("恐怖旅館", "歡迎光臨。請勿久留。", ["&6Level 5&r 是一座無盡的舊旅館。",
                                  "&e深色木門&r通往 Level 9；深入&e鍋爐房&r則會走進 Level 6（不建議）。",
                                  "", "樓梯回 Level 4，電梯回 Level 3。"]),
         ("Terror Hotel", "Welcome. Don't stay long.", ["&6Level 5&r is an endless old hotel.",
                                  "A &edark wooden door&r leads to Level 9; going deep into the &eboiler room&r leads to Level 6 (not recommended).",
                                  "", "The stairs lead back to Level 4, the elevators back to Level 3."])),
        ("level_6", 7.5, 3, "minecraft:black_concrete", ["level_5"], [("item", "minecraft:torch", 16)],
         ("熄燈之時", "這裡什麼都沒有。", ["&6Level 6&r 完全沒有光。帶上火把，理智會掉得很快。",
                                  "", "仔細聽：有微弱海浪聲的方向，有一道往下的&e樓梯間門&r。"]),
         ("Lights Out", "There is nothing here.", ["&6Level 6&r has no light at all. Bring torches; your sanity drains fast.",
                                  "", "Listen: where you hear faint waves, a &estairwell door&r leads down."])),
        ("level_7", 9, 3, "minecraft:water_bucket", ["level_6"], [("item", "minecraft:cod", 4)],
         ("深海恐懼症", "海沒有底。", ["&6Level 7&r 是天花板下的一片海，只有零星的岩石小島。",
                                  "有些島的&e水下側面&r嵌著一扇木門（通往 Level 9）。",
                                  "", "或者，一直往下潛……潛到最深處，你會掉進 Level 8 的岩洞。"]),
         ("Thalassophobia", "The sea has no bottom.", ["&6Level 7&r is a sea under a concrete ceiling, dotted with barren rock islands.",
                                  "Some islands hide a wooden door &eunderwater&r (to Level 9).",
                                  "", "Or keep diving... at the very bottom you fall into the caves of Level 8."])),
        ("level_8", 10.5, 3, "minecraft:glow_lichen", ["level_7"], [("item", "minecraft:torch", 16)],
         ("岩洞系統", "跟著道標走。", ["&6Level 8&r 是無盡的天然溶洞，寒冷又黑暗。",
                                  "找到「&e第九大道&r」——岩石逐漸變成柏油路的地方——就能走到 Level 9。",
                                  "", "洞頂偶爾有通風口格柵，通往 Level 2。"]),
         ("Cave System", "Follow the waymarkers.", ["&6Level 8&r is an endless natural cave system, cold and dark.",
                                  "Find &eNinth Avenue&r, where the rock slowly turns into asphalt, and follow it to Level 9.",
                                  "", "Vent grates in the cave ceiling lead back to Level 2."])),
        ("level_9", 12, 1.5, "minecraft:spruce_planks", ["level_5"], [("item", "minecraft:cooked_beef", 4)],
         ("郊區", "永遠的夜晚。", ["&6Level 9&r 是永夜下無盡的郊區。從 Level 5 的深色木門、Level 7 的水下木門或 Level 8 的第九大道都能來到這裡。",
                                  "", "沿著路一直走：一邊通往 &6Level 11&r，一邊通往麥田 &6Level 10&r（平滑閾界）。"]),
         ("The Suburbs", "Endless night.", ["&6Level 9&r is an endless suburb under a permanent night sky. Level 5's dark wooden doors, Level 7's underwater door and Level 8's Ninth Avenue all lead here.",
                                  "", "Keep following the roads: one way leads to &6Level 11&r, another to the wheat fields of &6Level 10&r (smooth thresholds)."])),
        ("level_10", 13.5, 3, "minecraft:wheat", ["level_9"], [("item", "minecraft:bread", 8)],
         ("豐裕", "麥子永遠是熟的。", ["&6Level 10&r 是陰天下無邊無際的麥田，非常安全。", "", "沿著小徑走很久，最終會到達 Level 11。"]),
         ("Field of Wheat", "The wheat is always ripe.", ["&6Level 10&r is an endless wheat field under an overcast sky. It is very safe.",
                                  "", "Follow a path for a long time and you will reach Level 11."])),
        ("level_11", 13.5, 0, "minecraft:light_blue_stained_glass", ["level_9"], [("item", "minecraft:golden_carrot", 4)],
         ("無垠城市", "一座沒有盡頭的城市。", ["&6Level 11&r 是後室裡最安全的地方之一。",
                                  "有些大樓的&e玻璃門&r會把你送回 Level 0～4。",
                                  "", "找到一座&e大公園&r，在草地上滾上幾個小時……據說會到泳池房。"]),
         ("The Endless City", "A city without end.", ["&6Level 11&r is one of the safest places in the Backrooms.",
                                  "The &eglass doors&r of some buildings send you back to Levels 0-4.",
                                  "", "Find a &elarge park&r and roll around on the grass for hours... they say it leads to the Poolrooms."])),
        ("level_37", 15, 0, "backrooms:pool_tile", ["level_11"], [("item", "minecraft:golden_apple", 1)],
         ("泳池房", "掉進一個很安靜的地方。", ["從 Level 11 的大公園走過去，景色會慢慢變成明亮、潮濕、白色的磁磚。",
                                  "", "&6Level 37&r 很安靜。太安靜了。", "", "&7這裡沒有回到現實的門。後室沒有出口。"]),
         ("The Poolrooms", "Somewhere very quiet.", ["Walk across the large park in Level 11 and the scenery slowly turns into bright, damp, white tiles.",
                                  "", "&6Level 37&r is quiet. Too quiet.", "", "&7There is no door back to reality here. The Backrooms have no way out."])),
    ]],
    *[Q(*args) for args in [
        ("level_12", 15, -1.5, "minecraft:verdant_froglight", ["level_11"], [("item", "minecraft:ender_pearl", 2)],
         ("矩陣", "以窗戶為導向標。", ["Level 11 某些大樓一樓的玻璃窗裡藏著&e切出裂縫&r，可以安全地切入&6Level 12「矩陣」&r。",
                                  "", "這裡有探險隊留下的&e逃生路線&r（平滑閾界），通往 Level 1、4、10、19。",
                                  "平淡無奇的木門則通往 Level 13。"]),
         ("Matrix", "Use the windows as a beacon.", ["Some ground-floor windows in Level 11 hide a &enoclip rift&r that safely leads to &6Level 12 - Matrix&r.",
                                  "", "The expedition's &eescape routes&r (smooth thresholds) lead to Levels 1, 4, 10 and 19.",
                                  "Plain wooden doors lead to Level 13."])),
        ("level_13", 16.5, -1.5, "minecraft:oak_door", ["level_12"], [("item", "minecraft:cooked_chicken", 6)],
         ("溫水煮青蛙", "這裡好舒服，舒服到不想走。", ["&6Level 13&r 是無盡的公寓，非常安全。從 Level 12 的木門或 Level 11 的公寓樓都能進來。",
                                  "", "但別待太久。單調、不顯眼的木門可以帶你回到 Level 0。"]),
         ("Boiling Frog", "So comfortable you never want to leave.", ["&6Level 13&r is an endless, very safe apartment complex. Level 12's wooden doors and Level 11's apartment buildings lead here.",
                                  "", "Don't stay too long. A plain, inconspicuous wooden door leads back to Level 0."])),
        ("level_19", 1.5, 1.5, "minecraft:shroomlight", ["level_1"], [("item", "minecraft:torch", 8)],
         ("閣樓", "別爬進那個發光的洞。", ["Level 1 天花板上有個發著&6橙光的洞&r。M.E.G. 刻意隱藏了它的資訊。",
                                  "", "&6Level 19&r 沒有出口的紀錄。只有極少數&e破損的門&r通往 Level 20。"]),
         ("The Attic", "Don't crawl into the glowing hole.", ["There is an &6orange-glowing hole&r in Level 1's ceiling. The M.E.G. hid its records on purpose.",
                                  "", "&6Level 19&r has no recorded exits. Only a few &ebroken doors&r lead to Level 20."])),
        ("level_20", 4.5, -3, "backrooms:blue_door", ["level_2"], [("item", "minecraft:glowstone_dust", 8)],
         ("玻瑞阿斯的建築", "寫著「娛樂區」的藍色門。", ["Level 2 裡寫著「娛樂區」的&9藍色門&r通往&6Level 20&r。",
                                  "", "等待廳裡的&e員工專用門&r（金屬門）是最推薦的出口，會帶你回 Level 2。",
                                  "不要在霓虹區輸掉遊戲。"]),
         ("Boreas' Building", "A blue door marked \"Recreation\".", ["A &9blue door&r marked \"Recreation\" in Level 2 leads to &6Level 20&r.",
                                  "", "The &estaff-only doors&r (metal doors) in the waiting hall are the recommended exit back to Level 2.",
                                  "Do not lose a game in the Neon Zone."])),
    ]],
]

TASK_NAMES = {
    "backrooms:level_0": {"zh_tw": "抵達 Level 0「大廳」", "zh_cn": "抵达 Level 0「大厅」", "en_us": "Reach Level 0 - The Lobby"},
    "backrooms:level_1": {"zh_tw": "抵達 Level 1「適居地帶」", "zh_cn": "抵达 Level 1「宜居地带」", "en_us": "Reach Level 1 - Habitable Zone"},
    "backrooms:level_2": {"zh_tw": "抵達 Level 2「管道夢境」", "zh_cn": "抵达 Level 2「管道梦境」", "en_us": "Reach Level 2 - Pipe Dreams"},
    **{f"backrooms:level_{n}": {"zh_tw": f"抵達 Level {n}「{tw}」", "zh_cn": f"抵达 Level {n}「{cn}」", "en_us": f"Reach Level {n} - {en}"}
       for n, tw, cn, en in [(3, "發電站", "发电站", "Electrical Station"), (4, "廢棄辦公室", "废弃办公室", "Abandoned Office"),
                             (5, "恐怖旅館", "恐怖旅馆", "Terror Hotel"), (6, "熄燈之時", "熄灯之时", "Lights Out"),
                             (7, "深海恐懼症", "深海恐惧症", "Thalassophobia"), (8, "岩洞系統", "岩洞系统", "Cave System"),
                             (9, "郊區", "郊区", "The Suburbs"), (10, "豐裕", "丰裕", "Field of Wheat"),
                             (11, "無垠城市", "无垠城市", "The Endless City"), (12, "矩陣", "矩阵", "Matrix"),
                             (13, "溫水煮青蛙", "温水煮青蛙", "Boiling Frog"), (19, "閣樓", "阁楼", "The Attic"),
                             (20, "玻瑞阿斯的建築", "玻瑞阿斯的建筑", "Boreas' Building")]},
    "backrooms:level_37": {"zh_tw": "抵達 Level 37「泳池房」", "zh_cn": "抵达 Level 37「泳池房」", "en_us": "Reach Level 37 - The Poolrooms"},
    "backrooms:almond_water": {"zh_tw": "喝下杏仁水", "zh_cn": "喝下杏仁水", "en_us": "Drink Almond Water"},
    "backrooms:escape": {"zh_tw": "從 Level 37 逃出", "zh_cn": "从 Level 37 逃出", "en_us": "Escape through Level 37"},
}

CHAPTER_TITLE = {"zh_tw": "後室生存指南", "zh_cn": "后室生存指南", "en_us": "Backrooms Survival Guide"}


def snbt_str(s):
    return '"' + s.replace("\\", "\\\\").replace('"', '\\"') + '"'


def task_snbt(key, i, t):
    tid = qid(f"task:{key}:{i}")
    if t[0] == "item":
        return f'{{ id: "{tid}", type: "item", item: {{ count: 1, id: "{t[1]}" }}, count: {t[2]}L }}'
    if t[0] == "dimension":
        return f'{{ id: "{tid}", type: "dimension", dimension: "{t[1]}" }}'
    if t[0] == "advancement":
        return f'{{ id: "{tid}", type: "advancement", advancement: "{t[1]}", criterion: "" }}'
    raise ValueError(t)


def reward_snbt(key, i, r):
    rid = qid(f"reward:{key}:{i}")
    if r[0] == "item":
        return f'{{ id: "{rid}", type: "item", item: {{ count: {r[2]}, id: "{r[1]}" }} }}'
    if r[0] == "xp":
        return f'{{ id: "{rid}", type: "xp", xp: {r[1]} }}'
    raise ValueError(r)


def main():
    os.makedirs(os.path.join(OUT, "chapters"), exist_ok=True)
    os.makedirs(os.path.join(OUT, "lang"), exist_ok=True)

    with open(os.path.join(OUT, "data.snbt"), "w", encoding="utf-8") as f:
        f.write("""{
\tdefault_autoclaim_rewards: "disabled"
\tdefault_consume_items: false
\tdefault_quest_shape: "circle"
\tdefault_reward_team: false
\tdisable_gui: false
\temergency_items_cooldown: 300
\tgrid_scale: 0.5d
\tpause_game: false
\tprogression_mode: "linear"
\tversion: 13
}
""")
    with open(os.path.join(OUT, "chapter_groups.snbt"), "w", encoding="utf-8") as f:
        f.write("{\n\tchapter_groups: [ ]\n}\n")

    quests = []
    for key, x, y, icon, deps, tasks, rewards, shape, _ in QUESTS:
        lines = [f'\t\t\tid: "{qid("quest:" + key)}"',
                 f'\t\t\ticon: {{ id: "{icon}" }}',
                 f'\t\t\tshape: "{shape}"',
                 f"\t\t\tx: {x}d", f"\t\t\ty: {y}d"]
        if deps:
            lines.append("\t\t\tdependencies: [" + ", ".join(f'"{qid("quest:" + d)}"' for d in deps) + "]")
        lines.append("\t\t\ttasks: [" + ", ".join(task_snbt(key, i, t) for i, t in enumerate(tasks)) + "]")
        lines.append("\t\t\trewards: [" + ", ".join(reward_snbt(key, i, r) for i, r in enumerate(rewards)) + "]")
        quests.append("\t\t{\n" + "\n".join(lines) + "\n\t\t}")

    with open(os.path.join(OUT, "chapters", "survival_guide.snbt"), "w", encoding="utf-8") as f:
        f.write(f"""{{
\tdefault_hide_dependency_lines: false
\tdefault_quest_shape: ""
\tfilename: "survival_guide"
\tgroup: ""
\ticon: {{ id: "backrooms:yellow_wallpaper" }}
\tid: "{CHAPTER}"
\torder_index: 0
\tquest_links: [ ]
\tquests: [
{chr(10).join(quests)}
\t]
}}
""")

    for lang in ("zh_tw", "zh_cn", "en_us"):
        out = [f"\tchapter.{CHAPTER}.title: {snbt_str(CHAPTER_TITLE[lang])}"]
        for key, *_, text in QUESTS:
            title, sub, desc = text[lang]
            q = qid("quest:" + key)
            out.append(f"\tquest.{q}.title: {snbt_str(title)}")
            out.append(f"\tquest.{q}.quest_subtitle: {snbt_str(sub)}")
            out.append(f"\tquest.{q}.quest_desc: [" + ", ".join(snbt_str(l) for l in desc) + "]")
        for key, x, y, icon, deps, tasks, *_ in QUESTS:
            for i, t in enumerate(tasks):
                name = TASK_NAMES.get(t[1])
                if t[0] != "item" and name:
                    out.append(f"\ttask.{qid(f'task:{key}:{i}')}.title: {snbt_str(name[lang])}")
        with open(os.path.join(OUT, "lang", f"{lang}.snbt"), "w", encoding="utf-8") as f:
            f.write("{\n" + "\n".join(out) + "\n}\n")
    print("quests ok:", len(QUESTS))


if __name__ == "__main__":
    main()
