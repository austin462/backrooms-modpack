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

    ("level_37", 4.5, 0, "backrooms:pool_tile", ["level_2"],
     [("dimension", "backrooms:level_37")],
     [("item", "minecraft:golden_apple", 1)], "circle",
     {"zh_tw": ("泳池房", "掉進一個很安靜的地方。", [
         "在 Level 2 找到&e錯掉的牆面&r切出去，偶爾會醒在一個明亮、潮濕、白色的地方。",
         "", "&6Level 37&r 很安靜。太安靜了。",
         "", "&7（這條路是模組包暫時的連結。Wiki 上 Level 37 的入口在 Level 58、119、233、130。）"]),
      "zh_cn": ("泳池房", "掉进一个很安静的地方。", [
         "在 Level 2 找到&e错掉的墙面&r切出去，偶尔会醒在一个明亮、潮湿、白色的地方。",
         "", "&6Level 37&r 很安静。太安静了。",
         "", "&7（这条路是整合包暂时的连结。Wiki 上 Level 37 的入口在 Level 58、119、233、130。）"]),
      "en_us": ("The Poolrooms", "Somewhere very quiet.", [
         "Noclip through a &ewrong-looking wall&r in Level 2 and you may wake somewhere bright, damp and white.",
         "", "&6Level 37&r is quiet. Too quiet.",
         "", "&7(This route is a temporary modpack link. On the wiki, Level 37 is entered from Levels 58, 119, 233 and 130.)"])}),

    ("escape", 6, 0, "backrooms:white_door", ["level_37"],
     [("advancement", "backrooms:escape")],
     [("item", "minecraft:golden_apple", 2), ("xp", 500)], "gear",
     {"zh_tw": ("回到現實？", "純白的木門。", [
         "泳池房的牆上，偶爾有一扇&f純白木門&r。", "推開它。", "", "你醒了過來。那一切都是夢嗎？"]),
      "zh_cn": ("回到现实？", "纯白的木门。", [
         "泳池房的墙上，偶尔有一扇&f纯白木门&r。", "推开它。", "", "你醒了过来。那一切都是梦吗？"]),
      "en_us": ("Back to Reality?", "A pure white door.", [
         "Somewhere on the poolroom walls is a &fpure white wooden door&r.", "Open it.", "",
         "You wake up. Was it all a dream?"])}),
]

TASK_NAMES = {
    "backrooms:level_0": {"zh_tw": "抵達 Level 0「大廳」", "zh_cn": "抵达 Level 0「大厅」", "en_us": "Reach Level 0 - The Lobby"},
    "backrooms:level_1": {"zh_tw": "抵達 Level 1「適居地帶」", "zh_cn": "抵达 Level 1「宜居地带」", "en_us": "Reach Level 1 - Habitable Zone"},
    "backrooms:level_2": {"zh_tw": "抵達 Level 2「管道夢境」", "zh_cn": "抵达 Level 2「管道梦境」", "en_us": "Reach Level 2 - Pipe Dreams"},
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
