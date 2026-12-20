"""物品（Object）的資料：給模組讀的設定檔、物品模型、補給箱戰利品表、三種語言。由 gen_data.py 呼叫。"""
import json
import os
import re

from opencc import OpenCC

from objects_def import O

T2S = OpenCC("t2s").convert
NS = "backrooms"
RES = os.path.join(os.path.dirname(__file__), "..", "mod", "src", "main", "resources")
RARITY_W = {"c": 8, "u": 4, "r": 2, "e": 1}

# 會說話的物品：每次使用隨機挑一句
LINES = {
    7: [("一個女孩在生日派對上吹熄蠟燭，蛋糕上寫著你不認識的名字。", "A girl blows out birthday candles; the cake bears a name you do not know."),
        ("下雨的週日早上，廚房裡有煎蛋的味道。", "A rainy Sunday morning, and the smell of eggs frying in the kitchen."),
        ("有人在醫院走廊上奔跑，手裡緊握著一張照片。", "Someone runs down a hospital corridor, clutching a photograph."),
        ("一隻狗在門口等著一個再也沒有回家的人。", "A dog waits at the door for someone who never came home."),
        ("黃色的牆，嗡嗡作響的燈。這段記憶是你自己的。", "Yellow walls, buzzing lights. This memory is your own.")],
    39: [("……於是她轉過身，發現走廊比剛才長了一點……", "...and so she turned around and found the hallway a little longer than before..."),
         ("第 4,812 頁：主角讀著一本無限之書。", "Page 4,812: the protagonist is reading an infinite book."),
         ("這一頁寫著你剛才做過的事。下一頁是空白的。", "This page describes what you just did. The next one is blank."),
         ("「不要相信看起來太像出口的門。」", "\"Do not trust doors that look too much like exits.\""),
         ("頁邊有人用鉛筆寫著：救命。", "Someone has pencilled in the margin: help.")],
    88: [("「在那片牧草上，時間不再往前走。」", "\"On that pasture, time no longer moves forward.\""),
         ("「我們都曾躺下，也都必須起身。」", "\"We have all lain down, and we must all rise.\""),
         ("「風從沒有窗的地方吹進來。」", "\"The wind blows in from where there are no windows.\""),
         ("這一段被墨水塗掉了。", "This passage has been blacked out with ink.")],
    64: [("「向左轉。不，另一個左邊。」", "\"Turn left. No, the other left.\""),
         ("「前方的燈會熄滅。繼續走。」", "\"The lights ahead will go out. Keep walking.\""),
         ("「別回頭。它就在你後面。」", "\"Don't look back. It is right behind you.\""),
         ("「導覽到此結束。感謝您的參觀。」", "\"This concludes the tour. Thank you for visiting.\""),
         ("「你已經走了很久了，對嗎？」", "\"You have been walking for a long time, haven't you?\"")],
    77: [("……沙沙……M.E.G. 廣播：Level 0 第 47 區的燈光恢復正常……", "...static... M.E.G. broadcast: lights in Level 0, sector 47 are back to normal..."),
         ("……一首五十年代的老歌，唱到一半就斷了……", "...an old song from the fifties, cut off halfway..."),
         ("……「有人聽得到嗎？我們在泳池房，水在上升——」……", "...\"Can anyone hear me? We're in the Poolrooms, the water's rising—\"..."),
         ("……只有嗡嗡聲。跟天花板的燈一模一樣的嗡嗡聲……", "...nothing but a hum. The same hum as the lights in the ceiling..."),
         ("……一個聲音在唸數字：零、一、二、三……", "...a voice reads out numbers: zero, one, two, three...")],
    84: [("畫面裡是一條黃色的走廊。鏡頭慢慢轉向你。", "The screen shows a yellow hallway. The camera slowly turns toward you."),
         ("一個沒有臉的主持人在播報天氣：「後室今天沒有天氣。」", "A faceless host reads the weather: \"There is no weather in the Backrooms today.\""),
         ("雪花畫面。雪花裡好像有人在揮手。", "Static. Someone seems to be waving inside the static."),
         ("一段廣告：「杏仁水，流浪者的最佳夥伴！」", "An advert: \"Almond Water, every wanderer's best friend!\"")],
    98: [("「黃色的海終將退去，留下乾燥的地毯。」", "\"The yellow sea will recede and leave the carpet dry.\""),
         ("「你會在第三扇門後找到你要的東西，但不是你想要的。」", "\"Behind the third door you will find what you need, not what you want.\""),
         ("「燈會熄滅兩次。第二次時，跑。」", "\"The lights will go out twice. The second time, run.\""),
         ("「有人正在找你。讓他找到。」", "\"Someone is looking for you. Let them find you.\""),
         ("別來了。", "Stop coming back.")],
}

MESSAGES = {
    "vanish": ("You write something down. The ink is gone before you finish the sentence.", "你寫下了一些字。句子還沒寫完，墨水就消失了。"),
    "ouija.none": ("The planchette does not move. There is no way out of here.", "乩板一動也不動。這裡沒有出路。"),
    "ouija.points": ("The planchette slides... it spells out: %s", "乩板緩緩滑動……拼出了：%s"),
    "tcg.card": ("You pull a card: %s (%s)", "你抽到一張卡：%s（%s）"),
    "tcg.rarity.0": ("Common", "普通"), "tcg.rarity.1": ("Rare", "稀有"), "tcg.rarity.2": ("Holo", "閃卡"),
    "tcg.rarity.3": ("Secret Rare", "隱藏稀有"),
    "tarot.0": ("The Star. Fortune smiles on you.", "星星。好運眷顧著你。"),
    "tarot.1": ("Death. Something in you withers.", "死神。你身上的某些東西枯萎了。"),
    "tarot.2": ("Strength.", "力量。"),
    "tarot.3": ("The Moon. Nothing here is what it seems.", "月亮。這裡沒有一樣東西是它看起來的樣子。"),
    "tarot.4": ("The Sun. For a moment, you feel warm.", "太陽。有那麼一瞬間，你覺得很溫暖。"),
    "tarot.5": ("The Fool. The floor tilts beneath you.", "愚者。地板在你腳下傾斜。"),
    "tarot.6": ("The Chariot. Nothing can stop you.", "戰車。沒有東西攔得住你。"),
    "tarot.7": ("The Tower. Something falls on you.", "高塔。有東西砸在你身上。"),
    "tarot.8": ("The Wheel of Fortune. Reality turns.", "命運之輪。現實轉動了。"),
    "tarot.9": ("The Hermit. You see clearly in the dark.", "隱者。你在黑暗中看得很清楚。"),
    "dice": ("The die stops on: %s", "骰子停在：%s"),
    "surprise.0": ("It explodes.", "它爆炸了。"),
    "surprise.1": ("Supplies! Someone packed this with care.", "是補給品！有人很用心地打包了這些。"),
    "surprise.2": ("Something flutters out of the box.", "有東西從盒子裡飛了出來。"),
    "surprise.3": ("It is empty. You cannot shake the feeling that something has happened.", "裡面是空的。你總覺得有什麼事已經發生了。"),
    "surprise.4": ("Nothing happens. Yet.", "什麼都沒發生。暫時。"),
    "machine": ("The machine whirs and drops: %s. You feel something taken from you.", "機器嗡嗡作響，吐出了：%s。你覺得有東西被拿走了。"),
    "string.tied": ("You tie the string here.", "你把線綁在這裡。"),
    "string.back": ("You follow the string back.", "你順著線走了回去。"),
    "sticky": ("You try to put the radio down. Your hand will not let go.", "你試著放下收音機，手卻不肯鬆開。"),
    "key.bound": ("Opens onto: %s", "通往：%s"),
    "key.unbound": ("Not yet known where it leads", "還不知道通往哪裡"),
    "light": ("Light source while held", "拿在手上可以照明"),
}

# 鑰匙會綁定的層級（Wiki 上提到的、模組裡已經有的層）
KEY_LEVELS = ["level_0", "level_1", "level_2", "level_4", "level_5", "level_9", "level_11", "level_17", "level_24", "level_37",
              "level_77", "level_80", "level_102", "level_116"]


def wrap_cjk(s, n=20):
    out, cur = [], ""
    for ch in s:
        cur += ch
        if len(cur) >= n and ch in "，。！？、；：」）…" or len(cur) >= n + 6:
            out.append(cur)
            cur = ""
    if cur:
        out.append(cur)
    return out[:4]


def wrap_en(s, n=40):
    out, cur = [], ""
    for word in s.split():
        if len(cur) + len(word) + 1 > n and cur:
            out.append(cur)
            cur = word
        else:
            cur = f"{cur} {word}".strip()
    if cur:
        out.append(cur)
    return out[:4]


def spec(d):
    """objects_def 的寫法 → 模組讀的設定。"""
    j = {"n": d["n"], "rarity": d["rarity"], "stack": d.get("stack", 1)}
    if "food" in d:
        j["nutrition"], j["saturation"] = d["food"]
        j["eat"] = not d.get("drink", False)
    if d.get("drink"):
        j["drink"] = True
    for k in ("bottle", "sanity", "heal", "action", "cd", "keep", "light", "equip", "worn", "weapon", "throw", "heavy", "sticky"):
        if k in d:
            j[k] = d[k]
    if "fx" in d:
        j["fx"] = [list(x) for x in d["fx"]]
    if d["n"] in LINES:
        j["lines"] = len(LINES[d["n"]])
    if d.get("equip") or "throw" in d:
        j["keep"] = d.get("keep", False) or bool(d.get("equip"))
    return j


def write(w, supply_pool):
    specs = [spec(O[n]) for n in sorted(O)]
    with open(os.path.join(RES, "backrooms_objects.json"), "w", encoding="utf-8") as f:
        json.dump(specs, f, ensure_ascii=False, separators=(",", ":"))

    for n in O:
        w(f"assets/{NS}/models/item/object_{n}.json", {"parent": "minecraft:item/handheld" if O[n].get("weapon") or
                                                       O[n]["sprite"] in ("gun", "rifle", "baton", "squirt") else "minecraft:item/generated",
                                                       "textures": {"layer0": f"{NS}:item/object_{n}"}})

    def entry(n, weight):
        e = {"type": "minecraft:item", "name": f"{NS}:object_{n}", "weight": weight}
        if O[n].get("stack", 1) > 1:
            e["functions"] = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 3}}]
        return e

    def entries(n, weight):
        if O[n].get("action") == "key":   # 每把鑰匙綁一個層級
            return [dict(entry(n, max(1, weight)), functions=[{"function": "minecraft:set_custom_data",
                                                               "tag": f"{{level:\"{lv}\"}}"}]) for lv in KEY_LEVELS]
        return [entry(n, weight)]

    # 所有層級都找得到的物品 → 一般補給箱
    anywhere = [e for n in sorted(O) if O[n].get("anywhere") for e in entries(n, O[n]["anywhere"] * RARITY_W[O[n]["rarity"]])]
    any_pool = {"rolls": 1, "entries": anywhere + [{"type": "minecraft:empty", "weight": 160}]}
    w(f"data/{NS}/loot_table/chests/supply.json", {"type": "minecraft:chest", "pools": [supply_pool, any_pool]})

    # 指定層級的物品 → 那一層專屬的補給箱
    by_level = {}
    for n in sorted(O):
        for lv in O[n].get("levels", []):
            by_level.setdefault(f"level_{lv}", []).append(n)
    for lid, ns in by_level.items():
        pool = {"rolls": 1, "entries": [e for n in ns for e in entries(n, RARITY_W[O[n]["rarity"]] * 3)] +
                [{"type": "minecraft:empty", "weight": 30}]}
        w(f"data/{NS}/loot_table/chests/levels/{lid}.json", {"type": "minecraft:chest", "pools": [supply_pool, any_pool, pool]})
    with open(os.path.join(RES, "backrooms_object_loot.json"), "w", encoding="utf-8") as f:
        json.dump(sorted(by_level), f)

    # 語言
    langs = [{}, {}, {}]
    for n, d in O.items():
        base = f"item.{NS}.object_{n}"
        langs[0][base] = f"Object {n}: \"{d['en']}\""
        langs[1][base] = f"Object {n}「{d['tw']}」"
        langs[2][base] = f"Object {n}「{T2S(d['tw'])}」"
        en, tw = wrap_en(d["desc_en"]), wrap_cjk(d["desc_tw"])
        for i in range(4):   # 每種語言都寫滿 4 行（空字串不顯示），避免缺的行退回英文
            langs[0][f"{base}.desc.{i}"] = en[i] if i < len(en) else ""
            langs[1][f"{base}.desc.{i}"] = tw[i] if i < len(tw) else ""
            langs[2][f"{base}.desc.{i}"] = T2S(tw[i]) if i < len(tw) else ""
        for i, (tw, en) in enumerate(LINES.get(n, [])):
            langs[0][f"{base}.line.{i}"], langs[1][f"{base}.line.{i}"], langs[2][f"{base}.line.{i}"] = en, tw, T2S(tw)
    for k, (en, tw) in MESSAGES.items():
        langs[0][f"{NS}.obj.{k}"], langs[1][f"{NS}.obj.{k}"], langs[2][f"{NS}.obj.{k}"] = en, tw, T2S(tw)
    for eid, names in {"repellent": ("Repellent", "驅笑", "驱笑"), "babel": ("Babel", "巴別", "巴别"),
                       "sight": ("Second Sight", "看穿", "看穿")}.items():
        for i in range(3):
            langs[i][f"effect.{NS}.{eid}"] = names[i]
    langs[0][f"entity.{NS}.object_projectile"] = "Thrown Object"
    langs[1][f"entity.{NS}.object_projectile"] = "丟出的物品"
    langs[2][f"entity.{NS}.object_projectile"] = "丢出的物品"
    return langs
