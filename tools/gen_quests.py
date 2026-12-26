import json
#!/usr/bin/env python3
"""產生 FTB Quests 任務書（SNBT）。輸出到 pack/config/ftbquests/quests/。

設計：第一章「從這裡開始」是真的要去做的事（START），只給經驗值，物資照原版方式取得。
- 「主線」：兩條線交錯、最後會合（story_def.py）。整條線一開始就看得到，玩家知道有多長、卡在哪。
- 「M.E.G. 流浪者手冊」：講解機制的參考資料，做到對應的事才出現（HB_AFTER）。
- 「層級檔案」群組：0～999 每層一張檔案卡（生存難度、三個特徵、介紹；cards.py），每 50 層一頁。抵達過才會出現。
- 「物品檔案」：每件 Object 一條，拿到（設施是看到）之後才出現，寫明功能、副作用與獲取方式（objects_def.py）。
- 「材料與其他」：做東西會用到的材料。
- 只有「從這裡開始」和「主線」完成時會跳通知；其餘都是收集與參考，安靜地記下來。
外觀（背景、面板、層級檔案的編號格）在 gen_quest_art.py。
"""
import hashlib
import os

from opencc import OpenCC

import cards
import gen_quest_art
from story_def import QUESTS as STORY
from objects_def import M, O, PLACES, RECIPES, SHOPS

T2S = OpenCC("t2s").convert
OUT = os.path.join(os.path.dirname(__file__), "..", "pack", "config", "ftbquests", "quests")


def qid(name):
    """由名字產生固定的 16 位 ID，重跑腳本 ID 不會變（玩家進度不會掉）。"""
    # 最高位元要是 0：FTB 把 ID 當成有號 long，負數 ID 的翻譯對不上（標題會變成任務名稱）。
    return "%016X" % (int(hashlib.sha1(name.encode()).hexdigest()[:16], 16) & 0x7FFFFFFFFFFFFFFF)


def text(zh_title, zh_sub, zh_lines, en_title, en_sub, en_lines):
    return {"zh_tw": (zh_title, zh_sub, zh_lines),
            "zh_cn": (T2S(zh_title), T2S(zh_sub), [T2S(l) for l in zh_lines]),
            "en_us": (en_title, en_sub, en_lines)}


# ---------- 第一章：從這裡開始 ----------
# (key, x, y, size, icon, 任務, 前置, 經驗, text)
DIM = lambda d: f'type: "dimension", dimension: "{d}"'
ITEM = lambda i: f'type: "item", item: {{ count: 1, id: "{i}" }}'
START = [
    ("welcome", 0, 0, 2.5, "backrooms:field_log", DIM("minecraft:overworld"), [], 5, text(
        "你手上有一本手冊", "封面上的名字被刮掉了。", [
            "你不記得是在哪裡撿到的。前面寫的都是普通的日子，最後一頁停在一半。", "",
            "- &e右鍵翻開它&r：現在在哪、接下來做什麼。", "- 這一頁會跟著你走過的地方，慢慢多出內容。", "", "封底的夾層裡塞著一些東西：麵包、火把、一支手電筒、兩顆電池。&e點右上角的獎勵領走&r。"],
        "You Are Holding a Handbook", "The name on the cover is scratched off.", [
            "You don't remember picking it up. The early pages are ordinary days. The last one stops halfway.", "",
            "- &eRight-click to open it&r: where you are, what to do next.", "- This page fills in as you go.", "", "Something is stuffed inside the back cover: bread, torches, a flashlight and two batteries. &eClick the rewards at the top right to take them.&r"])),
    ("enter", 3, 0, 1.5, "minecraft:bread", DIM("backrooms:level_0"), ["welcome"], 10, text(
        "普通的一天", "過你的日子。", ["找點吃的，做幾支火把，隨身帶著。", "", "&8你不需要去找什麼。&r"],
        "An Ordinary Day", "Go about your day.", ["Find some food, make a few torches, keep them on you.", "", "&8There is nothing you need to look for.&r"])),
    ("leave", 5, 0, 1.5, "backrooms:fluorescent_light", DIM("backrooms:level_1"), ["enter"], 20, text(
        "會嗡嗡響的牆", "離開大廳，抵達 Level 1。", [
            "大廳沒有門可以走。有些牆會&e閃一下黑、掉碎屑、發出嗡鳴&r。", "循著聲音走過去，按住前進鍵。推三秒後畫面會說：", "- 「實心」：換一面。", "- 「牆在往後退」：繼續推，約五秒就過去了。", "", "&c死在後室會掉四分之三的東西&r，留在死掉的地方，可以回去撿。"],
        "The Wall That Hums", "Leave the lobby and reach Level 1.", [
            "No door leads out of the lobby. Some walls &eflicker black, shed crumbs and hum&r.", "Follow the sound and hold forward. After three seconds the screen tells you:", "- Solid: try another.", "- It gives way: keep pushing, about five seconds.", "", "&cDying in the Backrooms drops three quarters of what you carry&r. It stays where you died; you can go back for it."])),
    ("water", 7, -1.5, 1, "backrooms:almond_water", ITEM("backrooms:almond_water"), ["leave"], 20, text(
        "後室裡唯一可靠的東西", "找到杏仁水。", ["打開 Level 1 的補給箱找找。喝一瓶回復 35 點理智。"],
        "The Only Thing You Can Trust", "Find almond water.", ["Search the supply crates on Level 1. One bottle restores 35 sanity."])),
    ("light", 7, 1.5, 1, "backrooms:flashlight", ITEM("backrooms:flashlight"), ["leave"], 20, text(
        "直線的光", "做一支手電筒。", ["下面會越來越暗，&e待在黑暗裡理智掉得更快&r。", "滑鼠停在手電筒上按 R，可以看到配方。電池用銅錠和紅石做。"],
        "A Straight Line of Light", "Make a flashlight.", ["It gets darker from here, and &edarkness drains sanity faster&r.", "Hover over the flashlight and press R for the recipe. Batteries take copper and redstone."])),
    ("pipes", 7, 0, 1.5, "backrooms:rusty_pipes", DIM("backrooms:level_2"), ["leave"], 30, text(
        "牆上開始有管子", "抵達 Level 2。", ["不是每個出口都是門。", "走廊如果&e越走越像另一個地方&r，一直走到底，你就在那裡了。"],
        "Pipes on the Walls", "Reach Level 2.", ["Not every exit is a door.", "If a hallway &eslowly turns into somewhere else&r, walk to the end and you are there."])),
    ("office", 9, 0, 1.5, "backrooms:office_carpet", DIM("backrooms:level_4"), ["pipes"], 40, text(
        "喘口氣", "抵達 Level 4。", ["門的&e樣子&r決定它通往哪裡，&e碰到就會進去&r。", "廢棄辦公室幾乎沒有東西住在裡面，是整理背包的好地方。", "&c沒塗黑的窗戶別靠近。&r"],
        "Catch Your Breath", "Reach Level 4.", ["A door's &elooks&r decide where it leads, and &etouching it is enough&r.", "Almost nothing lives in the abandoned office. A good place to sort your bag.", "&cStay away from windows that are not blacked out.&r"])),
    ("key", 11, 0, 1.5, "backrooms:home_key", ITEM("backrooms:home_key"), ["office"], 80, text(
        "口袋裡多了一把鑰匙", "走過 15 個不同的層。", ["第十五層的時候，你會發現它。", "&e按住右鍵五秒&r就能用。先別問它是誰的。"],
        "A Key in Your Pocket", "See 15 different levels.", ["You will notice it on the fifteenth.", "&eHold right-click for five seconds&r to use it. Don't ask whose it is."])),
    ("home", 13, 0, 2, "minecraft:red_bed", DIM("backrooms:home"), ["key"], 100, text(
        "家", "你一直可以回來的地方。", ["從這裡開始，沒有人能告訴你下一步了。", "每一個新的層都是手冊的一頁。&6寫下去。&r"],
        "Home", "Somewhere you can always return to.", ["From here on, nobody can tell you what comes next.", "Every new level is a page. &6Keep writing.&r"])),
]
# 參考資料什麼時候出現：做完第一章的哪一件事
HB_AFTER = {"welcome": "enter", "entering": "enter", "controls": "enter", "sanity": "enter", "exits": "enter", "records": "enter", "supplies": "enter",
            "almond_water": "water", "clipp": "leave", "rules": "leave", "stages": "pipes", "masters": "office", "dead_ends": "office", "bags": "office", "home": "key"}

# ---------- 第二章：手冊 ----------
# (key, x, y, icon, text)
HANDBOOK = [
    ("welcome", 0, 0, "backrooms:yellow_wallpaper", text(
        "這裡是後室", "沒有終點的地方。", [
            "這個模組包盡量照著&6後室 Wiki&r 還原：每一層的樣子、怎麼進去、怎麼離開。",
            "這裡沒有通關畫面，也&c沒有回到現實的門&r。有些層住著打不贏也沒關係的東西——見「它們的主人」。",
            "", "慢慢走、仔細看。你能做的，就是活下去，然後記下你看到的地方。",
            "", "這裡是參考資料，讀不讀都可以。走得越遠，出現的條目越多。"],
        "This Is the Backrooms", "A place with no ending.", [
            "This modpack tries to stay true to the &6Backrooms Wiki&r: what each level looks like, how you get in and how you leave.",
            "There is no credits screen, and &cno door back to reality&r. Some levels have a master; you do not have to win. See 'Their Masters'.",
            "", "Walk slowly and look closely. All you can do is survive and record the places you see.",
            "", "These entries are reference only. More appear the farther you go."])),
    ("entering", 1.5, 0, "minecraft:stone", text(
        "如果你不小心……", "……在錯誤的地方切出了現實。", [
            "沒有人是自願進來的。沒有傳送門，也沒有儀式，永遠是&e意外&r。",
            "你只是落地、碰到一面牆、挖開一塊石頭，或是睡醒。然後地板不在那裡了。",
            "在&e錯誤的地方&r，看不見天空又很暗，會更早發生。", "", "不管怎麼掉進來，都會醒在 &eLevel 0&r。",
            ],
        "If You're Not Careful...", "...and noclip out of reality in the wrong areas.", [
            "Nobody comes here by choice. There is no portal and no ritual. It is always an &eaccident&r.",
            "You land from a step, brush a wall, break a stone or wake up, and the floor is not there.",
            "In the &ewrong places&r, dark and without sky, it happens sooner.", "", "However you fall in, you wake up in &eLevel 0&r.",
            ])),
    ("sanity", 3, 0, "minecraft:clock", text(
        "理智", "你確定你剛剛有聽到什麼嗎？", [
            "在後室裡，&e理智值&r（飢餓條上方）會慢慢下降。每一層下降的速度都不一樣，&eWiki 上安全穩定的層（如 Level 1、4、10、11）不會掉&r。",
            "待在&e黑暗&r中掉得更快。",
            "", "理智太低時，你會聽見不存在的聲音、眼前發黑；歸零時開始受傷。",
            "回到現實會慢慢恢復。"],
        "Sanity", "Are you sure you heard something?", [
            "In the Backrooms your &esanity&r (above the hunger bar) slowly drains. Every level drains at a different rate, and &elevels the wiki calls safe and stable (such as 1, 4, 10 and 11) do not drain it&r.",
            "It drains faster in the &edark&r.",
            "", "When it is low you hear things that are not there and your vision darkens; at zero you start taking damage.",
            "It slowly recovers in reality."])),
    ("almond_water", 4.5, 0, "backrooms:almond_water", text(
        "杏仁水", "後室裡唯一可靠的東西。", [
            "喝一瓶恢復 35 點理智。",
            "在補給箱裡找得到，也可以用&e玻璃瓶＋可可豆＋糖&r自己調。"],
        "Almond Water", "The only thing you can trust.", [
            "One bottle restores 35 sanity.",
            "Find it in supply crates, or mix a &eglass bottle, cocoa beans and sugar&r."])),
    ("records", 0, 1.5, "minecraft:writable_book", text(
        "前人的紀錄", "每到一層，先翻手冊。", [
            "到了新的地方，沒有人會告訴你出口在哪。&e翻開手冊的第一頁&r，前一個主人把他知道的都記在那裡：怎麼走 → 到哪裡。",
            "他沒寫的，就是他也不知道。",
            "", "後室裡有些物品和終端機查得到更細的紀錄，連機率都有。", "去過的層級會自動記進「&6層級檔案&r」。"],
        "What Others Wrote", "Open the handbook in every new level.", [
            "Nobody will tell you where the exits are. &eOpen the first page of your handbook&r; its last owner wrote down what they knew: how to go, and where it leads.",
            "What is not there, they did not know either.",
            "", "Some objects and terminals in the Backrooms hold finer records, chances included.", "Every level you reach is added to the &6Level Archive&r."])),
    ("exits", 1.5, 1.5, "backrooms:exit_door", text(
        "三種出口", "門、閾界、切出。", [
            "&e門&r：&e碰到&r就會進去，不用按任何鍵。門的&e外觀&r決定它通往哪裡；這一層沒有記錄的門是鎖著的。",
            "&e平滑閾界&r：走廊會越走越像另一個地方——材質、燈光一點一點換掉。走到底就無縫進入下一層。",
            "&e切出&r：薄弱的牆會&e閃一下黑、掉碎屑、發出低沉的嗡鳴&r（十二格內，每三秒一次），循著聲音找到它，面對它&e按住 W 五秒&r就會穿過去。推三秒後畫面會告訴你：「實心」就換一面牆，「牆在往後退」就繼續推。也可以掉出地板或跑到結構外面（Level 7 是潛到海底）。只會去這一層記錄過的地方；沒有記錄的話，你只會在同一層的別處醒來。"],
        "Three Kinds of Exits", "Doors, thresholds, noclips.", [
            "&eDoors&r: &etouch a door&r and you go through, no button needed. Its &elooks&r decide where it leads. Doors this level has no record of are locked.",
            "&eSmooth thresholds&r: a hallway slowly turns into somewhere else, its materials and lights changing bit by bit. Walk to the end and you are in the next level.",
            "&eNoclips&r: thin walls &eflicker black, shed crumbs and hum&r (within twelve blocks, every three seconds). Follow the sound, then &ehold W into it for five seconds&r. After three seconds the screen tells you: if it is solid, try another wall; if it is giving way, keep pushing. You can also fall through the floor, or get outside the structure (in Level 7, diving to the bottom). They only lead where this level's records say; if there are none, you just wake up elsewhere in the same level."])),
    ("home", 7.5, 0, "backrooms:home_key", text(
        "家", "一個你可以一直回去的地方。", [
            "&e走過 15 個不同的層&r之後，你的口袋裡會多出一把&e家門鑰匙&r。在後室任何一層&e按住右鍵五秒&r，就會回到家：一棟只屬於你的房子，和一個被牆圍起來的院子。牆挖不動。",
            "家裡有食物、工具、菜園、工作台和床。食物櫃吃完，每隔一小時會自己補滿。待在家裡理智會回升，睡一覺就全滿。",
            "在家再用一次鑰匙，或走進牆上那扇&e綠色的門&r，會回到剛才離開的地方。冷卻三分鐘，被追殺時不能用。",
            "鑰匙丟了可以再做：鐵錠×2、電池×1、杏仁水×1。",
            "", "&e死在後室&r：身上的東西只留得住四分之一，其餘的掉在原地。有家的人在家裡醒來，沒有家的人醒在 Level 0。"],
        "Home", "Somewhere you can always go back to.", [
            "After &efifteen different levels&r a &eHouse Key&r turns up in your pocket. &eHold use for five seconds&r on any Backrooms level to go home: a house of your own in a walled garden. The walls cannot be broken.",
            "It has food, tools, a vegetable patch, workstations and a bed. An empty pantry refills itself every hour. Sanity recovers at home, and a night's sleep restores it all.",
            "Use the key again at home, or walk into the &egreen door&r in the wall, to return to where you were. Three-minute cooldown; useless while something is hunting you.",
            "Lost the key? 2 iron ingots, 1 battery, 1 almond water.",
            "", "&eDying in the Backrooms&r: you keep a quarter of what you carry, the rest drops where you fell. If you have a home you wake up there, otherwise on Level 0."])),
    ("stages", 7.5, 1.5, "minecraft:candle", text(
        "溫水煮青蛙", "它不會一開始就告訴你。", [
            "有些層&e待得越久、或走得越遠，就越糟&r：",
            "- &e依戀&r：很舒服，理智還會回升。然後你會打不開門（多試幾次）。",
            "- &e腐化&r：越深入越嚴重，回頭走就會好。",
            "- &e被注視&r、&e失真&r：離開那裡，或打開燈。杏仁水能治失真。",
            "- &e深淵侵染&r、&e輻射病&r：離開之後也不會好，要喝杏仁水。輻射的症狀比劑量晚來。"],
        "Boiled Frogs", "It will not tell you at the start.", [
            "Some levels get worse &ethe longer you stay or the farther you go&r:",
            "- &eAttachment&r: comfortable, even good for your sanity. Then you cannot make yourself open the door (keep trying).",
            "- &eCorruption&r: worse the deeper you go. Turn back and it fades.",
            "- &eWatched&r, &eUnreality&r: leave, or turn on a light. Almond water cures unreality.",
            "- &eAbyssal Infection&r, &eRadiation Sickness&r: leaving does not cure them, almond water does. Radiation shows later than the dose."])),
    ("masters", 7.5, 3, "minecraft:wither_skeleton_skull", text(
        "它們的主人", "你不必贏。", [
            "&eLevel 5&r 貝弗莉室：牠會先跟你談生意。別握手。",
            "&eLevel 7&r：深處的怕光，淺處的怕吵。牠們不會離開自己的水域。",
            "&eLevel 9&r：聽見馬蹄聲就找一面牆。",
            "&eLevel 29&r：外海的漩渦下面睡著什麼。別靠近。",
            "&eLevel 32&r：別跟著橙裙子的女人走。如果跟了，就跪下。",
            "&eLevel 77&r 的林子：女王吐絲前會停一下。",
            "", "走得夠遠，牠們就會放棄。"],
        "Their Masters", "You do not have to win.", [
            "&eLevel 5&r, the Beverly Room: it will offer you a deal. Do not shake on it.",
            "&eLevel 7&r: the deep one fears light, the shallow one fears noise. Neither leaves its own water.",
            "&eLevel 9&r: when you hear hooves, find a wall.",
            "&eLevel 29&r: something sleeps under the whirlpool offshore. Stay away.",
            "&eLevel 32&r: do not follow the woman in orange. If you did, kneel.",
            "&eLevel 77&r's woods: the queen pauses before she spits.",
            "", "Get far enough away and they give up."])),
    ("clipp", 3, 1.5, "minecraft:compass", text(
        "C.L.I.P.P. 協議", "進入陌生層級時。", [
            "Wiki 上 Level 1 的流浪者們建議，到了陌生的地方要照這五步做：",
            "&eC&r 評估環境：有沒有危險？周圍是什麼結構？",
            "&eL&r 找尋出口：門、窗、閾界，或反向切出。",
            "&eI&r 查資料：翻手冊，確認這是哪一層、哪個出口安全。",
            "&eP&r 準備裝備：照明、食物、杏仁水。",
            "&eP&r 觀察四周：建立一個臨時的安全區。"],
        "The C.L.I.P.P. Protocol", "When you arrive somewhere unfamiliar.", [
            "Wanderers on the wiki's Level 1 page recommend these five steps in a new place:",
            "&eC&rheck your environment: any threats? What kind of structure is around you?",
            "&eL&rocate an exit: doors, windows, thresholds, or noclipping back.",
            "&eI&rnspect the database: read your handbook to confirm the level and which exit is safe.",
            "&eP&rrepare your equipment: light, food, almond water.",
            "&eP&rerimeter your environment: set up a temporary safe zone."])),
    ("supplies", 4.5, 1.5, "minecraft:chest", text(
        "補給", "前人留下的東西。", [
            "後室幾乎沒有礦、大多數實體不會掉東西，也沒有太陽。",
            "&e裝備可以就地取材&r：把箱子或木桶拆成木板，做出鎬子，再去拆機器和柱子上的&e鐵塊、金塊、銅、鐵欄杆&r。",
            "能用的只有你帶進來的東西，和散落在各層的&e補給箱&r（原版物資：食物、火把、工具……）。",
            "&eObject（後室物品）不在一般的箱子裡&r：Wiki 說它在哪裡，它就在哪裡——地上、牆角、攤位、某個人手上，或是得自己做。看「物品檔案」。",
            "", "有些層比較富饒（Level 3），有些幾乎什麼都沒有。"],
        "Supplies", "Left behind by those before you.", [
            "The Backrooms have almost no ores, few drops and no sun.",
            "&eYou can scavenge for gear&r: break a chest or barrel into planks, make a pickaxe, then strip &eiron, gold, copper and iron bars&r from machines and pillars.",
            "All you have is what you brought and the &esupply crates&r scattered across the levels (vanilla supplies: food, torches, tools...).",
            "&eObjects are not in ordinary crates&r: they are where the wiki says they are. On the floor, in a corner, at a stall, in someone's hands, or yours to make. See the Object Archive.",
            "", "Some levels are rich (Level 3); some have almost nothing."])),
    ("controls", 6, 0, "minecraft:spyglass", text(
        "看清楚一點", "放大鏡與身體。", [
            "按住 &eC&r：放大鏡，把遠處拉近。按著時用滾輪調整倍率（最多 20 倍）。",
            "你看得到自己的身體和手，這是「第一人稱模型」模組。想改回原版的手，到「控制」裡替它設一個開關鍵。",
            "後室裡沒有背景音樂。聽到的都是這一層本來就有的聲音。"],
        "A Closer Look", "Zoom and your body.", [
            "Hold &eC&r to zoom in on the distance; scroll while holding to adjust it (up to 20x).",
            "You can see your own body and hands (First-person Model). To switch back to vanilla hands, bind its toggle key in Controls.",
            "There is no background music in the Backrooms. Whatever you hear belongs to the level."])),
    ("bags", 6, 1.5, "backrooms:object_51", text(
        "東西太多怎麼辦", "一些口袋，與磨損的布袋。", [
            "&eObject 51「一些口袋」&r：可以翻頁的隨身儲物空間。",
            "&e布包&r（三排）可以自己做，也能向 B.N.T.G. 買。打開 40 次後會磨損；副手拿移動式吸塵器的碎屑倉縫進去，就變成深得多的「磨損的布袋」。",
            "&eObject 33「機械寵物」&r的肚子裡也有儲物格，而且會跟著你走。"],
        "Too Much to Carry", "Some Pockets and the Worn Sack.", [
            "&eObject 51: Some Pockets&r is a carried storage space with pages.",
            "A &ecloth bag&r (three rows) can be crafted or bought from the B.N.T.G. It wears out after 40 openings; sew in the debris bin of a mobile vacuum from your off hand and it becomes the much deeper Worn Sack.",
            "&eObject 33: Robotic Pets&r have storage in the belly too, and they follow you."])),
    ("rules", 0, 3, "minecraft:spyglass", text(
        "每一層都不一樣", "物理、光線、聲音。", [
            "每一個層級都是獨立的空間，有自己的光線、霧、天空、聲音，和理智消耗速度。",
            "有些層還有自己的規則：",
            "- &6Level 6&r：帶進去的光源會失去作用。",
            "- &6Level 7&r：海沒有底。",
            "", "到了新的地方，先觀察，再行動。"],
        "Every Level Is Different", "Physics, light, sound.", [
            "Every level is its own space, with its own light, fog, sky, sounds and sanity drain.",
            "Some levels have rules of their own:",
            "- &6Level 6&r: light sources you bring in stop working.",
            "- &6Level 7&r: the sea has no bottom.",
            "", "In a new place, observe first, then act."])),
    ("dead_ends", 1.5, 3, "minecraft:barrier", text(
        "死路", "有些地方進得去，出不來。", [
            "照 Wiki 的記錄，有些層級&c沒有已知的出口&r（例如 Level 14、15），或出口通往還沒被記錄的地方（例如 Level 37）。",
            "進去之前，先看清楚手冊。",
            "", "死亡也不是出口：在後室裡死去的人，會在 &6Level 0&r 潮濕的地毯上醒來。"],
        "Dead Ends", "Some places let you in and never out.", [
            "According to the wiki, some levels have &cno known exits&r (such as Levels 14 and 15), or their exits lead somewhere not yet recorded (such as Level 37).",
            "Read your handbook carefully before you go in.",
            "", "Death is not an exit either: those who die in the Backrooms wake up on the damp carpet of &6Level 0&r."])),
]

# ---------- 第二章：層級檔案 ----------
# (level, nickname zh / en, icon, zh lines, en lines)
ARCHIVE = [
    (0, ("大廳", "The Lobby"), "backrooms:yellow_wallpaper",
     ["單調的黃色壁紙、潮濕的地毯、嗡嗡作響的日光燈。房間無止境地重複，空曠得令人不安。",
      "偶爾會走進挑高的巨大廳室。", "", "離開的唯一方式是&e切出&r。"],
     ["Monotone yellow wallpaper, damp carpet, buzzing fluorescent lights. The rooms repeat forever, unsettlingly empty.",
      "Now and then you walk into a huge, high-ceilinged hall.", "", "The only way out is to &enoclip&r."]),
    (1, ("適居地帶", "Habitable Zone"), "backrooms:fluorescent_light",
     ["巨大的混凝土倉庫，一層疊一層，中庭深不見底。有補給，也有人。",
      "", "沿著管道與儀表板漸漸出現的方向走，就會進入 Level 2。"],
     ["A vast concrete warehouse, storey upon storey, its atriums too deep to see the bottom. There are supplies, and people.",
      "", "Walk where pipes and gauges start to appear and you will reach Level 2."]),
    (2, ("管道夢境", "Pipe Dreams"), "backrooms:rusty_pipes",
     ["又熱、又窄、又暗的維修走廊，天花板塞滿管線。偶爾通往巨大的鍋爐大廳。",
      "", "牆上留有記號的未上鎖出口門通往 Level 1、3、4。"],
     ["Hot, narrow, dark maintenance corridors with pipes crammed along the ceiling. Sometimes they open into huge boiler halls.",
      "", "Unlocked exit doors with marks on the wall lead to Levels 1, 3 and 4."]),
    (3, ("發電站", "Electrical Station"), "minecraft:mud_bricks",
     ["布滿灰塵的棕色磚牆、灰色地磚、金屬天花板。走廊又長又暗又曲折，到處是機器的轟鳴。",
      "鏽蝕的監獄鐵欄後面，好像有什麼在看著你。黑暗的電力房裡，發電機自己運轉著。",
      "巨大的發電機大廳裡，高架走道懸在半空。", "", "物資豐富，但很危險。搭電梯到 Level 4。"],
     ["Dusty brown brick walls, grey floor tiles, a metal ceiling. Long, dark, winding corridors full of the roar of machines.",
      "Something seems to watch you from behind the rusted prison bars. In dark electrical rooms, generators run on their own.",
      "In the huge generator halls, catwalks hang in mid-air.", "", "Rich in supplies, but dangerous. Take an elevator to Level 4."]),
    (4, ("廢棄辦公室", "Abandoned Office"), "backrooms:office_carpet",
     ["空置的辦公大樓，幾乎沒有家具。窗戶大多被塗黑——&c沒塗黑的窗戶被認為是陷阱&r。",
      "散落著飲水機、自動販賣機和裝著杏仁水的噴水池。偶爾有挑高四層的中庭。",
      "", "相對安全，是補給的好地方。樓梯間通往 Level 5、6。"],
     ["An empty office building with almost no furniture. Most windows are blacked out; &cthe ones that aren't are believed to be traps&r.",
      "Water coolers, vending machines and fountains of almond water are scattered around. Sometimes there is a four-storey atrium.",
      "", "Relatively safe and a good place to resupply. Stairwells lead to Levels 5 and 6."]),
    (5, ("恐怖旅館", "Terror Hotel"), "backrooms:hotel_wallpaper",
     ["近乎無限的 1930 年代旅館。紅金色壁紙、深色木牆裙，乾淨得不自然。",
      "主廳有大理石地板、書架與吊燈；貝弗莉室的牆、地板和天花板上有數百扇門；鍋爐房又熱又雜亂。",
      "", "&e深色木門&r通往 Level 9；深入鍋爐房會走進 Level 6。"],
     ["A near-infinite 1930s hotel. Red-and-gold wallpaper, dark wood panelling, unnaturally clean.",
      "The Main Hall has marble floors, bookshelves and chandeliers; the Beverly Room has hundreds of doors on its walls, floor and ceiling; the Boiler Room is hot and cluttered.",
      "", "A &edark wooden door&r leads to Level 9; going deep into the boiler room leads to Level 6."]),
    (6, ("熄燈之時", "Lights Out"), "minecraft:black_concrete",
     ["完全的黑暗與寂靜。狹窄的走廊由光滑冰冷的材料構成。", "&c帶進來的光源會失去作用。&r",
      "", "這裡沒有任何東西。這就是它危險的地方。留意微弱的海浪聲。"],
     ["Total darkness and silence. Narrow corridors of some smooth, cold material.", "&cLight sources you bring in stop working.&r",
      "", "There is nothing here. That is what makes it dangerous. Listen for faint waves."]),
    (7, ("深海恐懼症", "Thalassophobia"), "minecraft:water_bucket",
     ["混凝土天花板下一望無際的海，只有零星荒涼的岩石小島。", "", "海沒有底。潛到最深處，你會進入 Level 8 的岩洞。"],
     ["An endless sea under a concrete ceiling, dotted with barren rock islands.", "", "The sea has no bottom. Dive to the very bottom and you enter the caves of Level 8."]),
    (8, ("岩洞系統", "Cave System"), "minecraft:glow_lichen",
     ["無盡的天然溶洞，寒冷又黑暗，空間與重力都不連續。", "", "跟著第九大道走，可以抵達 Level 9。"],
     ["Endless natural caves, cold and dark, where space and gravity do not quite connect.", "", "Follow Ninth Avenue to reach Level 9."]),
    (9, ("郊區", "The Suburbs"), "minecraft:spruce_planks",
     ["永夜下無盡的郊區，一模一樣的房子，路燈稀疏。", "", "沿著箭頭路牌走很久，會抵達 Level 11。"],
     ["An endless suburb under a permanent night, identical houses, sparse streetlights.", "", "Follow the arrow signs for a very long time and you reach Level 11."]),
    (10, ("豐裕", "Field of Wheat"), "minecraft:wheat",
     ["陰天下無邊無際的麥田，非常安全。偶爾有穀倉和湖泊。", "", "沿著小徑走很久，會到 Level 11。"],
     ["An endless wheat field under an overcast sky. Very safe. Now and then a barn or a lake.", "", "Follow a path for a long time to reach Level 11."]),
    (11, ("無垠城市", "The Endless City"), "minecraft:light_blue_stained_glass",
     ["無限延伸的城市，是後室裡最安全的地方之一。", "", "許多建築通往其他層級：Level 0～4、Level 13、Level 20……大公園的草地通往泳池房。"],
     ["An endless city, one of the safest places in the Backrooms.", "", "Many buildings lead to other levels: Levels 0-4, 13, 20... The grass of a large park leads to the Poolrooms."]),
    (12, ("矩陣", "Matrix"), "backrooms:void_white",
     ["一片看不到盡頭的純白。中央有一間擺著桌椅的小房間，門是鎖著的。", "越往外走，散落的壞家具越多。", "", "很少人知道怎麼進來。Level 11 的窗戶可以當作導向標。探險隊留下了逃生路線。"],
     ["An endless expanse of white. In the middle stands a small room with a table and a chair; its door is locked.", "The further out you walk, the more broken furniture lies scattered around.", "", "Few know how to get in. The windows of Level 11 can serve as a beacon. An expedition left behind escape routes."]),
    (13, ("溫水煮青蛙", "Boiling Frog"), "minecraft:oak_door",
     ["無盡的公寓，安全又舒適——舒適到很多人再也不想離開。", "", "單調、不顯眼的門通往 Level 0。"],
     ["An endless apartment complex, safe and comfortable — so comfortable that many never want to leave.", "", "Plain, inconspicuous doors lead to Level 0."]),
    (14, ("天堂", "Paradise"), "minecraft:dark_oak_sapling",
     ["「你現在知道怎麼過來。」", "「你不會擔心這個的。」"],
     ["\"You know how to get here now.\"", "\"You won't worry about that.\""]),
    (15, ("未來走廊", "Future Hallways"), "minecraft:quartz_block",
     ["進出都非常困難，只記錄過兩種方式。", "雷達般的螢幕上，形狀不斷移動、相撞。"],
     ["Very hard to enter or leave; only two ways have ever been recorded.", "On radar-like screens, shapes keep moving and colliding."]),
    (16, ("地形轉變", "Terrain Shift"), "minecraft:sand",
     ["這個層級以前應該被探索過，但看起來完全不一樣了。氣溫下降得很快。"],
     ["This level should have been explored before, but it looks nothing like the records. The temperature drops fast."]),
    (17, ("平面 #17", "Plane #17"), "minecraft:iron_block",
     ["一條條二十世紀中期的艦艇通道與隔間。", "&c不建議與居民互動。&r"],
     ["Row upon row of mid-20th-century naval corridors and compartments.", "&cInteracting with the occupants is not recommended.&r"]),
    (18, ("回憶", "Memories"), "minecraft:birch_planks",
     ["當你回想過去的記憶時，就會出現在這裡。", "", "轉身離開就好。"],
     ["You end up here when you dwell on old memories.", "", "Just turn around and leave."]),
    (19, ("閣樓", "The Attic"), "minecraft:shroomlight",
     ["骯髒低矮的閣樓，橙色的光。M.E.G. 刻意隱藏了這裡的資料。", "", "「溫暖的光芒將會是你的出口。」"],
     ["A filthy, low attic in an orange glow. The M.E.G. deliberately hid its records.", "", "\"The warm glow will be your exit.\""]),
    (20, ("玻瑞阿斯的建築", "Boreas' Building"), "backrooms:blue_door",
     ["等待廳與霓虹區。", "", "員工專用門是最推薦的出口。&c不要在霓虹區輸掉遊戲。&r"],
     ["The waiting hall and the Neon Zone.", "", "The staff-only doors are the recommended exit. &cDo not lose a game in the Neon Zone.&r"]),
    (37, ("泳池房", "The Poolrooms"), "backrooms:pool_tile",
     ["明亮、潮濕、白色的磁磚房間與泳池。很安靜。太安靜了。", "", "Wiki 上的出口通往 Level 130、43、233。"],
     ["Bright, damp, white-tiled rooms and pools. Quiet. Too quiet.", "", "On the wiki, its exits lead to Levels 130, 43 and 233."]),
]


# Level 21–100：一句描述＋從連結圖整理的出口（unlock 後才看得到，見 invisible）
MORE_LEVELS = {
    21: ("backrooms:striped_carpet", "極長的走廊，兩側全是門。門牌上的號碼會告訴你它通往哪裡。中央的小廣場永遠沒有實體。", "Endless corridors lined with doors; the number above a door tells you where it goes. Nothing ever enters the central plaza."),
    22: ("backrooms:corrugated_rust", "垮掉的多層停車場，碎石與鏽車。有些坑一路通到底。", "A collapsed parking garage of rubble and rusted cars. Some pits go all the way down."),
    23: ("minecraft:moss_block", "幾乎不透光的密林，底下是發光的洞穴；最深處是「水之心」。", "A forest that lets in almost no light, glowing caves beneath it, and the Heart of Water at the very bottom."),
    24: ("backrooms:moon_paint", "塑膠做的月球模型，表面是一層厚厚的油漆。唯一的出口在藍洞底下。", "A plastic scale model of the Moon under a thick coat of paint. The only way out is at the bottom of the Blue Hole."),
    25: ("backrooms:arcade_red", "積灰的街機廳。絕大多數都壞了，還亮著的那幾台能送你去別的層。", "Dusty arcade halls. Nearly every cabinet is smashed; the few still lit can send you elsewhere."),
    26: ("backrooms:party_wall", "綠霧裡的遊輪，船艙下是無邊無際的派對。&c不要相信他們。=)&r", "A cruise ship in green fog, with an endless party below deck. &cDo not trust them. =)&r"),
    27: ("backrooms:limestone", "一座小小的石灰岩溫泉，沒有任何實體。沿著溪流就會回到你來的地方。", "A small limestone hot spring with no entities. Follow the stream back to where you came from."),
    28: ("minecraft:soul_lantern", "陰天下的藍色草原、群山、嵐石要塞。沒有雨，只有閃電。", "A blue prairie under a dark sky, ringed by mountains around a stormstone fortress. No rain, only lightning."),
    29: ("minecraft:dark_oak_planks", "汪洋裡的島國，山脈圍著農田與小鎮。離開島嶼非常危險。", "An island nation whose mountains shelter farms and a town. Leaving the island is very dangerous."),
    30: ("minecraft:grass_block", "漂在白天天空裡的草島。這是夢嗎？", "Grass islands adrift in a daytime sky. Is this a dream?"),
    31: ("backrooms:rink_wood", "無盡的環狀旱冰場、遊戲廳、美食廣場。這裡是安全的。", "An endless looping roller rink with an arcade and a food court. It is safe here."),
    32: ("backrooms:bone_throne", "樹上掛滿骷髏的永夜森林。找到她，跪下，不要失禮。", "A forest of endless night hung with skeletons. Find her, kneel, and mind your manners."),
    33: ("backrooms:mall_shutter", "購物中心。離入口越遠，腐化得越嚴重。", "A shopping mall that rots the further you go from the entrance."),
    34: ("backrooms:sewer_brick", "低矮漆黑的下水道。看見笑魘就關掉手電筒。", "Low, pitch-black sewers. Switch off your flashlight if you see a Smiler."),
    35: ("backrooms:tire", "被黑暗深淵包圍的六層停車場。別碰靈車。", "A six-storey car park surrounded by a black abyss. Leave the hearse alone."),
    36: ("backrooms:plane_sign", "無限的航廈。登機門號碼就是目的地，等廣播再登機。", "An infinite terminal. The gate number is the destination; board when it is called."),
    38: ("backrooms:bulkhead_steel", "Level 0～37 互相重疊的地方。", "Where Levels 0 to 37 overlap."),
    39: ("minecraft:oak_log", "永恆黃昏的橡樹林與蜿蜒的泥路。沒有任何實體。", "An oak forest in everlasting dusk with winding dirt paths. No entities at all."),
    40: ("backrooms:arcade_carpet", "搖滾披薩！八〇年代的太空主題遊戲廳。", "Rockin' Pizza! A space-themed arcade out of the eighties."),
    41: ("backrooms:black_sand", "灰霧下的焦油湖與黑沙小島。&c別掉下去。&r", "A tar lake dotted with black sand islands under grey fog. &cDo not fall in.&r"),
    42: ("minecraft:dead_bush", "暗紫色天空下的枯草平原，飄浮的石柱全都朝向遠方的白光。", "A plain of dead grass under a dim purple sky, where floating pillars all lean toward a distant white light."),
    43: ("minecraft:tube_coral_block", "廢棄的水上主題公園與它的巨大水族館。", "An abandoned water park and its enormous aquarium."),
    44: ("backrooms:black_acid", "正在被腐蝕的零售店。別踩黑色的液體。", "A retail store that is being eaten away. Keep off the black liquid."),
    45: ("backrooms:plastic_white", "漂在黑暗裡的三十三棟樓。裡面的東西全是塑膠做的。", "Thirty-three buildings adrift in the dark. Everything inside is made of plastic."),
    46: ("minecraft:cut_sandstone", "白天酷熱、夜晚酷寒的沙漠與遠古廢墟。", "A desert of ancient ruins, scorching by day and freezing by night."),
    47: ("minecraft:spruce_log", "苔蘚覆蓋的森林，白天起霧。看看那些空心的樹。", "A mossy forest, foggy by day. Look into the hollow trees."),
    48: ("minecraft:sand", "永遠停在日落的海灘。", "A beach where the sun never finishes setting."),
    49: ("backrooms:sandbag", "無盡的戰壕。&c離開戰壕的人都瞬間死亡。&r", "Endless trenches. &cAnyone who leaves them dies at once.&r"),
    50: ("backrooms:asphalt", "一條筆直的沙漠公路，停著一輛輛沒有主人的車。", "A perfectly straight desert road lined with ownerless cars."),
    51: ("backrooms:gold_zigzag", "刻著金色鋸齒紋的地下迷宮，深處是一座失落的城。&c留意黑色的黏液。&r", "An underground maze banded in gold, and a lost city beyond it. &cMind the black ooze.&r"),
    52: ("backrooms:cave_painting", "時寬時窄的漆黑洞穴，壁上有人畫過畫。", "Black caves, now vast, now barely passable. Someone painted on the walls."),
    53: ("minecraft:oak_planks", "一間普通的屋子。走出前門，還是這間屋子。", "An ordinary house. Walk out the front door and you are back in it."),
    54: ("backrooms:rotten_planks", "剝落的藍色壁紙、腐爛的木板，還有永遠往下的樓梯。", "Peeling blue wallpaper, rotting boards and a staircase that never stops going down."),
    55: ("backrooms:gold_freezer", "超市與加油站。&c紅色和金色的冰櫃是兩回事。&r", "A supermarket and gas station. &cThe red freezer and the gold freezer are not the same thing.&r"),
    56: ("minecraft:blue_ice", "越靠近中心越冷的冰洞。&c核心是絕對零度。&r", "Ice caves that grow colder toward the middle. &cThe core is at absolute zero.&r"),
    57: ("backrooms:art_yellow", "明亮的美術館。靠近一幅畫，聚精會神地看。", "A sunlit gallery. Step up to a painting and concentrate."),
    58: ("backrooms:red_one_box", "巨大的室內水上樂園與滑水道。", "A colossal indoor water park of slides."),
    59: ("minecraft:prismarine", "沒有盡頭的夜海，水底有歌聲。", "An endless sea at night, with singing underneath."),
    60: ("minecraft:spruce_fence", "黑色海灣上的木棧道。笑魘很多，待在上層。", "Boardwalks over a black bay. Smilers are common; stay on the upper walk."),
    61: ("backrooms:member_kiosk", "高爾夫鄉村俱樂部。球童會偷你的東西。", "A golf country club. The caddies steal."),
    62: ("backrooms:bush_hole", "森林、小屋，樹上有抓痕。", "A forest, a cabin, and claw marks on the trees."),
    63: ("minecraft:short_grass", "寧靜的高原草地。這裡什麼都沒有，這就是它的好處。", "Quiet high meadows. There is nothing here, which is the point."),
    64: ("backrooms:wall_clock", "漆黑而錯亂的豪宅。潛伏者怕光，也聽不見聲音。", "A dark mansion gone wrong. Lurkers hate light and cannot hear."),
    65: ("backrooms:blood_leaves", "血紅色的森林。", "A blood-red forest."),
    66: ("backrooms:flesh", "什麼都藏不住的地方。", "A place where nothing stays hidden."),
    67: ("backrooms:pastry_shelf", "欲望烘焙坊。要排隊。", "The Bakery of Desires. There is a queue."),
    68: ("backrooms:cinema_screen", "電影院。&c不要坐下。&r", "A cinema. &cDo not sit down.&r"),
    69: ("backrooms:tunnel_road", "霧裡的公路。待在車子旁邊。", "A road through the fog. Stay close to a car."),
    70: ("minecraft:snow_block", "結霜的小鎮。夜裡別待在空屋。", "A town under frost. Avoid empty houses at night."),
    71: ("minecraft:black_concrete", "地下的虛空。", "The void beneath."),
    72: ("backrooms:glow_shroom", "岩縫、鹹水池與發光的蘑菇。", "Squeezes, brine pools and glowing mushrooms."),
    73: ("backrooms:red_soil", "紅色的土地。幾乎所有實體這裡都有。", "Red soil. Nearly every kind of entity lives here."),
    74: ("backrooms:stage_trap", "空的劇院。表演還沒結束。", "An empty theatre. The show is not over."),
    75: ("backrooms:false_window", "閾限空間。實體絕跡，此處安寧。", "Liminal space. No entities; all is calm."),
    76: ("backrooms:saola_horn", "雲霧山林與大角的動物。", "Misty mountain forest and long-horned animals."),
    77: ("minecraft:oak_leaves", "仙納度河谷。森林裡是 Nguithr'xurh 的巢。", "Shenandoah. The woods are a Nguithr'xurh nest."),
    78: ("backrooms:station_console", "幾乎沒有重力的太空站。", "A space station with almost no gravity."),
    79: ("backrooms:clock_machine", "機器裡的鬼魂。", "The ghost in the machine."),
    80: ("backrooms:lace_wall", "被遺忘的念頭堆成的城市。", "A city heaped up from forgotten thoughts."),
    81: ("backrooms:seat_orange", "下著雨的客廳。坐一會兒吧。", "A living room on a rainy day. Sit for a while."),
    82: ("backrooms:market_iron", "沒有盡頭的維多利亞式市集。", "A Victorian market without end."),
    83: ("backrooms:sub_hull", "擱在海溝上的潛艇。窗外有東西在看你。", "A submarine resting on a trench. Something is looking in."),
    84: ("minecraft:dark_oak_leaves", "會移動的樹籬迷宮。公園是安全的。", "A shifting hedge maze. The parks are safe."),
    85: ("backrooms:plastic_grass", "塑膠草、禿山與黑色的污水。沒有任何活物。", "Plastic grass, bare hills and black sewage. Nothing here is alive."),
    86: ("backrooms:lobby_marble", "三十一層的水門塔。越往上越寬敞。", "The thirty-one floors of Watergate Tower. It gets roomier as you climb."),
    87: ("backrooms:empty_frame", "綿延數哩的走廊。如果遇見自己，別碰。", "Miles of hallway. If you meet yourself, keep away."),
    88: ("minecraft:spruce_leaves", "沒有聲音的湖。", "A lake with no sound."),
    89: ("minecraft:dead_bush", "驚懼公園。&c別喝棕色的杏仁水。&r", "Dread Park. &cDo not drink the brown almond water.&r"),
    90: ("minecraft:bricks", "一棟新房。", "A new house."),
    91: ("backrooms:seat_blue", "陽光下的小島與小屋。只是一段回憶。", "A sunlit island and a cottage. It is only a memory."),
    92: ("backrooms:blast_door", "扭曲相連的冷戰掩體。塌掉的那些有輻射。", "Cold War bunkers joined by twisting tunnels. The collapsed ones are hot."),
    93: ("minecraft:powder_snow_bucket", "沒有山腳的雪山。&c所有實體都死在了這裡。&r", "A peak without a foot. &cEvery entity that came here died.&r"),
    94: ("backrooms:clay_cream", "黏土動畫小鎮。&c天黑以後不要外出。&r", "A claymation town. &cStay in after dark.&r"),
    95: ("backrooms:gear_plate", "機械之神的教堂，永遠還在建。", "The cathedral of the Machine God, forever under construction."),
    96: ("backrooms:golden_stone", "金色石屋與散落的舊照片。", "A house of golden stone, strewn with old photographs."),
    97: ("minecraft:sea_lantern", "永夜裡的燈塔。&c別被那道光照到。&r船上是安全的。", "A lighthouse in endless night. &cKeep out of the beam.&r The ship is safe."),
    98: ("backrooms:seat_red", "深夜裡唯一亮著燈的餐館。", "The only diner with its lights on."),
    99: ("backrooms:rust_sand", "鐵鏽沙漠裡的食屍鬼鎮。戴個頭盔再出門，居民很和善。", "Ghoultown, in a desert of rust. Wear a helmet outdoors; the locals are kind."),
    100: ("backrooms:graffiti_mailbox", "海邊的小鎮，片刻平靜。", "A seaside town, and a moment of peace."),
}

from quest_lines_101_200 import LINES as _HUNDREDS  # noqa: E402
MORE_LEVELS.update(_HUNDREDS)
from quest_lines_201_300 import LINES as _TWO  # noqa: E402
MORE_LEVELS.update(_TWO)
from quest_lines_301_400 import LINES as _THREE  # noqa: E402
MORE_LEVELS.update(_THREE)


def more_levels():
    here = os.path.dirname(os.path.abspath(__file__))
    res = os.path.join(here, "..", "mod", "src", "main", "resources")
    lang = [json.load(open(os.path.join(res, "assets/backrooms/lang", x + ".json"), encoding="utf-8")) for x in ("zh_tw", "en_us")]
    for n, (icon, zh, en) in MORE_LEVELS.items():
        node = json.load(open(os.path.join(res, f"data/backrooms/backrooms_levels/level_{n}.json"), encoding="utf-8"))
        zh_name, en_name = (x[f"backrooms.level.level_{n}"] for x in lang)
        zh_name = zh_name.split("「", 1)[-1].rstrip("」")
        en_name = en_name.split("—", 1)[-1].strip()
        ways = list(dict.fromkeys(e["desc"] for e in node["exits"]))
        yield (n, (zh_name, en_name), icon, [zh, "", "&a&l紀錄過的走法&r", *["・" + x for x in ways]], [en])


PER_PAGE = 50
GROUP = qid("group:archive")
PAGE_ICON = ["backrooms:yellow_wallpaper", "backrooms:exit_sign", "backrooms:fluorescent_light", "backrooms:pool_tile"]
# 還沒蓋好的層級，用 Wiki 頁面的類型挑圖示
KIND_ICON = {"CONCRETE": "minecraft:light_gray_concrete", "LIMINAL": "backrooms:yellow_wallpaper", "DARK": "minecraft:black_concrete",
             "CITY": "minecraft:stone_bricks", "FOREST": "minecraft:oak_sapling", "OCEAN": "minecraft:water_bucket", "HOUSE": "minecraft:oak_door",
             "FIELD": "minecraft:grass_block", "INDUSTRIAL": "backrooms:rusty_pipes", "CAVE": "minecraft:pointed_dripstone", "LIBRARY": "minecraft:bookshelf",
             "MALL": "backrooms:mall_shutter", "DESERT": "minecraft:sand", "OFFICE": "backrooms:office_carpet", "HOTEL": "minecraft:red_carpet",
             "HOSPITAL": "minecraft:white_bed", "SNOW": "minecraft:snow_block", "WAREHOUSE": "minecraft:barrel", "SCHOOL": "minecraft:lectern", "POOL": "backrooms:pool_tile"}


def page_id(start):
    return qid(f"chapter:archive:{start}")


def snbt_str(s):
    return '"' + s.replace("\\", "\\\\").replace('"', '\\"') + '"'


def chapter_file(fname, cid, icon, order, quests, group="", quiet=False, image=None):
    images = ""
    if image:
        g = gen_quest_art.GRID
        images = f'\timages: [{{ x: {g["x"]}d, y: {g["y"]}d, width: {g["width"]}d, height: {g["height"]}d, rotation: 0.0d, image: "{image}", order: -1 }}]\n'
    if quiet:
        images = "\tdisable_toast: true\n" + images
    with open(os.path.join(OUT, "chapters", f"{fname}.snbt"), "w", encoding="utf-8") as f:
        f.write(f"""{{
\tdefault_hide_dependency_lines: false
\tdefault_quest_shape: ""
{images}\tfilename: "{fname}"
\tgroup: "{group}"
\ticon: {{ id: "{icon}" }}
\tid: "{cid}"
\torder_index: {order}
\tquest_links: [ ]
\tquests: [
{chr(10).join(quests)}
\t]
}}
""")


# 任務送的東西：(物品, 數量)
GIFTS = {"st:welcome": [("minecraft:bread", 16), ("minecraft:torch", 32), ("backrooms:flashlight", 1), ("backrooms:battery", 2)],
         "st:enter": [("backrooms:almond_water", 3)]}


def quest_snbt(key, x, y, icon, task, shape, extra=(), xp=0):
    rs = [f'{{ id: "{qid("reward:" + key)}", type: "xp", xp: {xp} }}'] if xp else []
    rs += [f'{{ id: "{qid(f"reward:{key}:{i}")}", type: "item", item: {{ count: 1, id: "{i}" }}, count: {n} }}' for i, n in GIFTS.get(key, [])]
    reward = "\t\t\trewards: [" + (", ".join(rs) or " ") + "]"
    lines = [f'\t\t\tid: "{qid("quest:" + key)}"', f'\t\t\ticon: {{ id: "{icon}" }}', f'\t\t\tshape: "{shape}"',
             f"\t\t\tx: {x}d", f"\t\t\ty: {y}d", *extra, f"\t\t\ttasks: [{task}]", reward]
    return "\t\t{\n" + "\n".join(lines) + "\n\t\t}"


# 沒有配方、也不在地上或攤位的材料
SOURCE = {
    "candy_gun": ("吃下「槍糖」（Object 5）。", "Eat gun candy (Object 5)."),
    "tarot_gun": ("塔羅牌（Object 43）的「皇帝」正位。", "The upright Emperor of the tarot deck (Object 43)."),
    "dust_bin": ("打壞在走廊上亂跑的移動式吸塵器（Object 83）。", "Break a mobile vacuum cleaner (Object 83)."),
    "worn_bag": ("布包打開 40 次。", "Open a cloth bag 40 times."),
    "brain": ("動物、村民與部分有大腦的實體，被打倒時有機會留下。", "Sometimes left by animals, villagers and entities that have one."),
    "memory_worm": ("Entity 42 身上。", "From Entity 42."),
    "tcg_card": ("打開後室 TCG 卡包。", "Open a Backrooms TCG pack."),
    "wretch_sludge": ("悲屍（Entity 15），不是每次都有。", "Wretches (Entity 15), not every time."),
    "stealer_skin": ("竊皮者（Entity 10）。", "Skin-Stealers (Entity 10)."),
    "deer_blood": ("藍環鹿（Entity 201），在 Level 33。", "The blue-ringed deer (Entity 201) on Level 33."),
    "seer_husk": ("盲知（Entity 365）。", "The Blind Seer (Entity 365)."),
    **{k: ("Blanche 每天送你一份禮物。", "One of Blanche's daily gifts.") for k in M if k.startswith("blanche_")},
}


def sources(i):
    """材料從哪裡來：由配方、攤位、世界擺放自動整理。"""
    zh, en = [], []
    if i in SOURCE:
        zh.append(SOURCE[i][0]); en.append(SOURCE[i][1])
    kinds = {r[0] for r in RECIPES if r[2] == i}
    if kinds & {"shaped", "shapeless"}:
        zh.append("工作台合成（JEI 看配方）。"); en.append("Crafted; see JEI.")
    if "heat" in kinds:
        zh.append("用熔爐或營火加熱。"); en.append("Heated in a furnace or on a campfire.")
    for tw, name, _, offers in SHOPS.values():
        if any(o["out"] == i for o in offers):
            zh.append(f"{tw}。"); en.append(f"Sold at: {name}.")
    lv = [p for p in PLACES if p["what"] == "item:" + i]
    names = sorted({x for p in lv for x in p["levels"] if x != "*"}, key=lambda x: int(x[6:]))
    if any("*" in p["levels"] or (p["kinds"] and len(names) < 3) for p in lv):
        zh.append("散落在許多層級的地上。"); en.append("Lying around on many levels.")
    if names:
        t = "、".join(x.replace("level_", "Level ") for x in names[:8])
        zh.append(f"{t} 的地上找得到。"); en.append(f"Found on {t.replace('、', ', ')}.")
    return zh, en


def object_quests():
    """(key, icon, task, text)"""
    objs, mats = [], []
    for n, d in sorted(O.items()):
        icon = "backrooms:" + (d.get("icon") or d["id"])
        if d.get("vanilla"):
            icon = "backrooms:" + d["vanilla"]
        tid = qid(f"task:ob:{n}")
        # 帶不走的設施：看到它就算解鎖
        seen = {21: ("block", "backrooms:wifi_sign"), 90: ("block_tag", "backrooms:object_90")}.get(n, ("block", f"backrooms:object_{n}"))
        task = f'{{ id: "{tid}", type: "observation", timer: 5L, observe_type: "{seen[0]}", to_observe: "{seen[1]}" }}' if d["block"] and n != 83 else f'{{ id: "{tid}", type: "item", item: {{ count: 1, id: "{icon}" }} }}'
        zh = ["&6&l功能&r", *["・" + x for x in d["fn"]]]
        if d["side"]:
            zh += ["", "&c&l副作用與限制&r", *["・" + x for x in d["side"]]]
        zh += ["", "&a&l獲取方式&r", *["・" + x for x in d["get"]]]
        en = ["&6&lWhat it does&r", d["fn_en"], "", "&a&lWhere it comes from&r", d["get_en"]]
        objs.append((f"ob:{n}", icon, task, d["block"], text(
            f"Object {n}「{d['tw']}」", d["short"] or "不能帶走的設施。", zh, f"Object {n}: {d['en']}", d["short_en"] or "A fixture; it cannot be taken.", en)))
    for i, d in M.items():
        zh, en = sources(i)
        assert zh, i
        tid = qid(f"task:mt:{i}")
        mats.append((f"mt:{i}", "backrooms:" + i, f'{{ id: "{tid}", type: "item", item: {{ count: 1, id: "backrooms:{i}" }} }}', False, text(
            d["tw"], "", [d["short"], "", "&a&l獲取方式&r", *["・" + x for x in zh]], d["en"], "", [d["short_en"], "", "&a&lWhere it comes from&r", *["- " + x for x in en]])))
    return objs, mats


def main():
    ARCHIVE.extend(more_levels())
    ARCHIVE.sort(key=lambda q: q[0])
    os.makedirs(os.path.join(OUT, "chapters"), exist_ok=True)
    os.makedirs(os.path.join(OUT, "lang"), exist_ok=True)
    for old in os.listdir(os.path.join(OUT, "chapters")):
        os.remove(os.path.join(OUT, "chapters", old))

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
\tprogression_mode: "flexible"
\tversion: 13
}
""")
    with open(os.path.join(OUT, "chapter_groups.snbt"), "w", encoding="utf-8") as f:
        f.write('{\n\tchapter_groups: [{ id: "%s" }]\n}\n' % GROUP)

    hb_id = qid("chapter:handbook")
    wiki = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "wiki_levels.json"), encoding="utf-8"))
    kinds = {v["n"]: v["kind"] for v in wiki.values() if v["lang"] != "none"}
    res = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "mod", "src", "main", "resources", "assets", "backrooms", "lang")
    hb = [quest_snbt("hb:" + k, x, y, icon, f'{{ id: "{qid("task:hb:" + k)}", type: "checkmark" }}', "square",
                     [f'\t\t\tdependencies: ["{qid("quest:st:" + HB_AFTER[k])}"]', "\t\t\thide_until_deps_complete: true", "\t\t\tdisable_toast: true"])
          for i, (k, x, y, icon, _) in enumerate(HANDBOOK)]
    chapter_file("handbook", hb_id, "minecraft:writable_book", 2, hb, quiet=True)
    st_id = qid("chapter:start")
    st = [quest_snbt("st:" + k, x, y, icon, f'{{ id: "{qid("task:st:" + k)}", {task} }}', "hexagon" if size > 1.5 else "rsquare" if size > 1 else "circle",
                     [f"\t\t\tsize: {size}d", "\t\t\tmin_width: 260"] + ([f"\t\t\tdependencies: [{', '.join(chr(34) + qid('quest:st:' + d) + chr(34) for d in deps)}]"] if deps else []), xp)
          for k, x, y, size, icon, task, deps, xp, _ in START]
    chapter_file("start", st_id, "backrooms:field_log", 0, st)

    mn_id = qid("chapter:main")
    chapter_file("main", mn_id, "backrooms:torn_page", 1, [
        quest_snbt("mn:" + k, x, y, icon, f'{{ id: "{qid("task:mn:" + k)}", type: "advancement", advancement: "backrooms:story/{adv}", criterion: "" }}',
                   "hexagon" if size >= 2 else "rsquare",
                   [f"\t\t\tsize: {size}d", "\t\t\tmin_width: 260"] + ([f"\t\t\tdependencies: [{', '.join(chr(34) + qid('quest:mn:' + d) + chr(34) for d in deps)}]", "\t\t\thide_until_deps_complete: true" if k == "end" else "\t\t\thide_details_until_startable: true"] if deps else []), xp)
        for k, x, y, size, icon, adv, deps, xp, _, _ in STORY])

    cards.reset()
    known = {q[0]: q for q in ARCHIVE}
    for start in range(0, 1000, PER_PAGE):
        ar = []
        for i in range(PER_PAGE):
            n = start + i
            icon = known[n][2] if n in known else KIND_ICON.get(kinds.get(n), "backrooms:exit_sign")
            ar.append(quest_snbt(f"ar:{n}", (i % 10) * gen_quest_art.GRID["dx"], (i // 10) * gen_quest_art.GRID["dy"], icon,
                                 f'{{ id: "{qid(f"task:ar:{n}")}", type: "dimension", dimension: "backrooms:level_{n}" }}',
                                 "circle", ["\t\t\tinvisible: true", "\t\t\tdisable_toast: true"]))
        chapter_file(f"archive_{start:03d}", page_id(start), PAGE_ICON[start // PER_PAGE % len(PAGE_ICON)], start // PER_PAGE, ar, GROUP, True, f"backrooms:textures/gui/quests/archive_{start:03d}.png")

    objs, mats = object_quests()
    ob_id, mt_id = qid("chapter:objects"), qid("chapter:materials")
    for fname, cid, icon, order, qs, cols in (("objects", ob_id, "backrooms:object_99", 3, objs, 12), ("materials", mt_id, "backrooms:object_82", 4, mats, 7)):
        chapter_file(fname, cid, icon, order, [quest_snbt(k, (i % cols) * 1.5, (i // cols) * 1.5, ic, task, "square" if blk else "circle", ["\t\t\tinvisible: true", "\t\t\tdisable_toast: true"]) for i, (k, ic, task, blk, _) in enumerate(qs)], quiet=True)

    for lang in ("zh_tw", "zh_cn", "en_us"):
        out = [f"\tchapter.{ob_id}.title: {snbt_str({'zh_tw': '物品檔案（Object）', 'zh_cn': '物品档案（Object）', 'en_us': 'Object Archive'}[lang])}",
               f"\tchapter.{mt_id}.title: {snbt_str({'zh_tw': '材料與其他', 'zh_cn': '材料与其他', 'en_us': 'Materials'}[lang])}",
               f"\tchapter.{st_id}.title: {snbt_str({'zh_tw': '從這裡開始', 'zh_cn': '从这里开始', 'en_us': 'Start Here'}[lang])}",
               f"\tchapter.{mn_id}.title: {snbt_str({'zh_tw': '主線', 'zh_cn': '主线', 'en_us': 'Main Story'}[lang])}",
               f"\tchapter.{hb_id}.title: {snbt_str({'zh_tw': 'M.E.G. 流浪者手冊', 'zh_cn': 'M.E.G. 流浪者手册', 'en_us': 'M.E.G. Wanderer Handbook'}[lang])}",
               f"\tchapter_group.{GROUP}.title: {snbt_str({'zh_tw': '層級檔案', 'zh_cn': '层级档案', 'en_us': 'Level Archive'}[lang])}"]
        out += [f'\tchapter.{page_id(s)}.title: "Level {s}–{s + PER_PAGE - 1}"' for s in range(0, 1000, PER_PAGE)]
        for k, *_, zh, en in STORY:
            title, sub, desc = text(*zh, *en)[lang]
            q = qid("quest:mn:" + k)
            out += [f"\tquest.{q}.title: {snbt_str(title)}", f"\tquest.{q}.quest_subtitle: {snbt_str(sub)}",
                    f"\tquest.{q}.quest_desc: [" + ", ".join(snbt_str(l) for l in desc) + "]", f"\ttask.{qid('task:mn:' + k)}.title: {snbt_str(sub)}"]
        for k, *_, t in START:
            title, sub, desc = t[lang]
            q = qid("quest:st:" + k)
            out += [f"\tquest.{q}.title: {snbt_str(title)}", f"\tquest.{q}.quest_subtitle: {snbt_str(sub)}",
                    f"\tquest.{q}.quest_desc: [" + ", ".join(snbt_str(l) for l in desc) + "]", f"\ttask.{qid('task:st:' + k)}.title: {snbt_str(sub)}"]
        for k, *_, t in HANDBOOK:
            title, sub, desc = t[lang]
            q = qid("quest:hb:" + k)
            out += [f"\tquest.{q}.title: {snbt_str(title)}", f"\tquest.{q}.quest_subtitle: {snbt_str(sub)}",
                    f"\tquest.{q}.quest_desc: [" + ", ".join(snbt_str(l) for l in desc) + "]",
                    f"\ttask.{qid('task:hb:' + k)}.title: {snbt_str({'zh_tw': '讀完了', 'zh_cn': '读完了', 'en_us': 'Read it'}[lang])}"]
        names = json.load(open(os.path.join(res, lang + ".json"), encoding="utf-8"))
        for n in range(1000):
            q = qid(f"quest:ar:{n}")
            name = names[f"backrooms.level.level_{n}"].replace(" —「", "「")
            desc = cards.page(n, lang)
            if n in known:
                _, _, _, zl, el = known[n]
                desc += [""] + {"zh_tw": zl, "zh_cn": [T2S(l) for l in zl], "en_us": el}[lang]
            desc += ["", {"zh_tw": "&8整理自後室 Wiki（CC BY-SA 3.0）&r", "zh_cn": "&8整理自后室 Wiki（CC BY-SA 3.0）&r", "en_us": "&8From the Backrooms Wiki (CC BY-SA 3.0)&r"}[lang]]
            out += [f"\tquest.{q}.title: {snbt_str(name)}",
                    f"\tquest.{q}.quest_subtitle: {snbt_str({'zh_tw': 'M.E.G. 層級檔案', 'zh_cn': 'M.E.G. 层级档案', 'en_us': 'M.E.G. level file'}[lang])}",
                    f"\tquest.{q}.quest_desc: [" + ", ".join(snbt_str(l) for l in desc) + "]",
                    f"\ttask.{qid(f'task:ar:{n}')}.title: {snbt_str({'zh_tw': f'抵達 Level {n}', 'zh_cn': f'抵达 Level {n}', 'en_us': f'Reach Level {n}'}[lang])}"]
        for k, _, _, blk, t in objs + mats:
            title, sub, desc = t[lang]
            q = qid("quest:" + k)
            out += [f"\tquest.{q}.title: {snbt_str(title)}", f"\tquest.{q}.quest_desc: [" + ", ".join(snbt_str(l) for l in desc) + "]"]
            if sub:
                out.append(f"\tquest.{q}.quest_subtitle: {snbt_str(sub)}")
            if blk:
                out.append(f"\ttask.{qid('task:' + k)}.title: {snbt_str({'zh_tw': '見過了', 'zh_cn': '见过了', 'en_us': 'Seen it'}[lang])}")
        with open(os.path.join(OUT, "lang", f"{lang}.snbt"), "w", encoding="utf-8") as f:
            f.write("{\n" + "\n".join(out) + "\n}\n")
    print("quests ok:", len(HANDBOOK), "handbook,", len(ARCHIVE), "built levels, 1000 cards,", len(objs), "objects,", len(mats), "materials")


if __name__ == "__main__":
    main()
