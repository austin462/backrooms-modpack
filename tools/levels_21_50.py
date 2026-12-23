"""Level 21–50 的設定：照 tools 裡讀過的 wikidot 層級頁一條一條寫，不用自動整理的版本。

L[n] = dict(kind, dtype, fog, far, drain, sky, water, grass, note, exits)
沒寫 drain 的照生存難度算。exits 用 gen_data 的 E / S。
「（Wiki 沒寫）」開頭的是 Wiki 沒有紀錄、為了不把人永遠關住而補的走法。
"""


def build(E, S):
    L = {}
    any_cab = "arcade_red,arcade_blue,arcade_yellow"

    L[21] = dict(kind="LIMINAL", fog=0xB8B0A0, far=130, exits=[
        E("door", "level_21", "沒有門牌的白門：多半只會出現在這一層的別處", "Unlabelled white doors: usually just elsewhere in this level", style="white"),
        E("door", "level_46", "一扇生鏽的門", "A rusty door", style="rusty"),
        E("door", "level_48", "紅黃漸層的門", "A door with a red-to-yellow gradient", style="wooden"),
        E("door", "anywhere", "「出口」霓虹後面、黑暗走廊裡重複的門（不值得信任）", "The repeating doors in the dark corridors behind the neon EXIT (not to be trusted)", style="dark_wood"),
        S("label:105", "level_0", "門牌 105", "Door labelled 105"),
        S("label:356", "level_356", "門牌 356", "Door labelled 356"),
        S("label:34", "level_669", "門牌 34", "Door labelled 34"),
        S("label:1000", "level_26", "畫著笑臉的門：一場 Party! =)", "The door with a smiley face: a Party! =)"),
        S("label:*", "anywhere", "門牌 8～20：通往對應號碼的層級", "Doors labelled 8-20 lead to the level with that number")])
    L[22] = dict(kind="CONCRETE", fog=0x161718, far=120, exits=[
        E("door", "level_21", "高樓層的樓梯間：通往 Level 21 地板上的洞", "Stairwells on the upper floors, up to the hole in Level 21's floor", style="stairwell"),
        S("fall", "level_23", "跳進貫穿整棟的深坑，掉進 Level 23 天花板的洞", "Jump into a pit that runs through every floor, into the hole above Level 23"),
        E("noclip", "level_817", "從汽車或瓦礫切出", "Noclip through a car or the rubble")])
    L[23] = dict(kind="FOREST", dtype="outdoor_day", fog=0x0E150C, far=90, grass=0x4E7A3A, water=0x2FA08A, exits=[
        S("swim:0-42", "level_7", "沿著深綠巨人的藤梯爬到最深處，潛進水之心", "Climb down a deep-green giant to the core and dive into the Heart of Water"),
        S("swim:0-42", "level_121", "沿著深綠巨人的藤梯爬到最深處，潛進水之心", "Climb down a deep-green giant to the core and dive into the Heart of Water"),
        S("swim:0-42", "level_43", "潛進水之心（有機會切入 Level 43 的展品裡）", "Dive into the Heart of Water (sometimes into an exhibit in Level 43)")])
    L[24] = dict(kind="DESERT", dtype="moon", fog=0x050506, far=200, drain=0, exits=[
        E("door", "level_11", "沿著路走到「藍洞」底下的 B.N.T.G. 塑膠工場正門（Wiki 只說礦工會指引出口，沒寫通往哪裡）", "Follow the road to the B.N.T.G. plastic works at the bottom of the Blue Hole (the wiki only says the miners show you out)", style="metal")])
    L[25] = dict(kind="DARK", fog=0x140A12, far=110, drain=0, exits=[
        S("use:" + any_cab, f"level_{n}", "還亮著的街機（右鍵玩）", "A cabinet that is still lit (right-click to play)") for n in (0, 5, 9, 11, 19, 24, 29, 37, 50, 90, 108, 120, 141, 150, 165, 188, 201, 790, 888)])
    L[26] = dict(kind="OCEAN", dtype="outdoor_day", fog=0x6E9A7E, far=90, sky=0x7CA88C, water=0x3E6A54, exits=[
        S("touch:party_poster_reversed", "anywhere", "觸摸一張反轉、模糊失焦的派對海報", "Touch a reversed, out-of-focus party poster"),
        S("swim:31-60", "anywhere", "直接跳船", "Jump ship")])
    L[27] = dict(kind="CAVE", fog=0x6A6850, far=80, drain=0, water=0x6FC8C0, exits=[
        S("touch:minecraft.black_concrete", "back", "走上瀑布旁的樓梯，沿著溪流穿過隧道", "Take the stairs by the waterfall and follow the stream through the tunnel")])
    L[28] = dict(kind="FIELD", dtype="gloom", fog=0x26246A, far=170, sky=0x38309A, grass=0x4A6A86, exits=[
        S("in:tar", "level_10_1", "墜入深淵池", "Fall into an abyss pool"),
        S("in:tar", "level_41", "墜入深淵池", "Fall into an abyss pool"),
        S("in:tar", "level_88", "墜入深淵池", "Fall into an abyss pool"),
        S("touch:minecraft.soul_lantern", "level_4", "嵐石要塞裡的檯燈", "A lamp in the stormstone fortress"),
        S("touch:minecraft.soul_lantern", "level_5", "嵐石要塞裡的檯燈", "A lamp in the stormstone fortress"),
        S("storm", "level_73", "被閃電劈中", "Get struck by lightning"),
        S("touch:minecraft.blast_furnace", "level_611", "爬進鐵匠鋪的鍛爐", "Climb into the forge at the smithy"),
        E("door", "level_381", "要塞裡鎖上的門", "The locked door in the fortress", style="dark_wood"),
        E("other", "level_9_3", "穿過這一層的森林", "Walk through this level's forest")])
    L[29] = dict(kind="OCEAN", dtype="sky_day", fog=0xC8B8C8, far=220, grass=0x6E9A4A, water=0x2A6E9A, drain=0.02, exits=[
        S("far:700", "level_114", "駕船離開島嶼，一直航行到這一層的盡頭（非常危險）", "Sail away from the island until the level ends (very dangerous)"),
        S("far:700", "level_284", "駕船離開島嶼，一直航行到這一層的盡頭（非常危險）", "Sail away from the island until the level ends (very dangerous)")])
    L[30] = dict(kind="FIELD", dtype="sky_day", fog=0xA8C8EC, far=230, sky=0x6AA2E8, grass=0x7EB04E, exits=[
        S("fall", "level_30", "掉下去：在另一座島上醒來", "Fall: you wake on another island"),
        S("far:900", "anywhere", "（Wiki 沒寫）一直走，直到從這場夢裡醒來", "(Not on the wiki) Keep walking until you wake from this dream")])

    L[31] = dict(kind="MALL", fog=0x180A24, far=130, drain=0, exits=[
        S("use:" + any_cab, "level_40", "切入遊戲廳裡任何一台運作中的遊戲機", "Any working machine in the arcade"),
        S("label:70", "level_70", "刻著數字 70 的白色門扉", "A white door carved with the number 70"),
        E("door", "level_232", "美食廣場標著「僅限員工！」的門", "The \"EMPLOYEES ONLY!\" door in the food court", style="metal")])
    L[32] = dict(kind="FOREST", dtype="outdoor_stars", fog=0x07080C, far=70, sky=0x05060A, grass=0x2A3426, exits=[
        S("kneel:bone_throne", f"level_{n}", "找到骷髏女皇的王座，恭敬地跪著（蹲下），直到她放你走", "Find the Skeleton Queen's throne and kneel (sneak) respectfully until she lets you go") for n in (14, 39, 47)])
    L[33] = dict(kind="MALL", fog=0x9A9A94, far=150, exits=[
        E("door", "level_11", "從 Level 11 進來的入口原路返回", "Back out through the Level 11 entrance", style="glass"),
        E("door", "level_22", "往下的樓梯", "The stairs back down", style="stairwell"),
        E("door", "level_45", "辦公室入口", "The office entrance", style="wooden")])
    L[34] = dict(kind="CONCRETE", fog=0x0A0904, far=60, water=0x8A8A2E, exits=[
        S("swim", "level_7", "在兩條隧道交會的連結室游下水", "Swim down in a junction room where two tunnels meet"),
        *[S("touch:sewer_grate", f"level_{n}", "從下水道柵爬上去", "Climb out through a storm grate", weight=wt) for n, wt in ((9, 6), (87, 6), (11, 6), (4, 1), (0, 1))],
        S("touch:false_window", "level_99", "穿過一扇窗戶（極小機率找到）", "Through a window (very rare)"),
        E("door", "level_138", "通往上方艙口的梯子", "The ladder to a hatch above", style="metal")])
    L[35] = dict(kind="CONCRETE", fog=0x040405, far=150, exits=[
        E("door", "anywhere", "眾多出口的其中之一（去哪裡沒有明確紀錄，建議遠離）", "One of the many exits (destination not documented; keep away)", style="stairwell"),
        S("touch:siren", "level_14", "爬進救護車", "Climb into the ambulance"),
        S("on:minecraft.green_terracotta", "level_49", "坐進軍用悍馬：瞬間昏迷", "Get into the military Humvee: you pass out at once")])
    L[36] = dict(kind="MALL", fog=0xD6CCB0, far=190, drain=0, exits=[
        S("label:*", "anywhere", "登機門：號碼就是目的地層級，等航班廣播後登機", "Boarding gates: the gate number is the destination level; wait for your flight")])
    L[38] = dict(kind="DARK", fog=0x0A0908, far=100, exits=[
        S("far:220", "below_38", "繼續走，直到周圍穩定成 Level 0～37 的其中一層", "Keep going until the surroundings settle into one of Levels 0-37")])
    L[39] = dict(kind="FOREST", dtype="dusk", fog=0x2C3C78, far=130, sky=0x3448A0, grass=0x55684A, drain=0, exits=[
        E("noclip", "level_63", "切出山丘", "Noclip out of a hill"),
        E("noclip", "level_170", "切出樹木", "Noclip out of a tree"),
        E("noclip", "level_192", "切出地面", "Noclip out of the ground"),
        E("door", "level_280", "路邊小屋的門", "The door of a cabin", style="wooden"),
        S("on:minecraft.oak_planks", "level_300", "站在小徑上憑空出現的木板上", "Stand on the planks that appear on some paths"),
        S("in:minecraft.water", "level_466", "掉進水坑", "Fall into a puddle"),
        S("on:minecraft.snow_block", "level_129", "邊界區域下起雪的地方", "Where it starts to snow at the border", weight=3),
        S("on:minecraft.snow_block", "level_420", "邊界區域罕見的暴風雪", "A rare blizzard at the border"),
        S("far:900", "level_448", "沿著小徑走到外面的泥土平原", "Follow a path out to the dirt plains"),
        E("other", "level_63_3", "邊界區域的橋", "The bridge at the border")])
    L[40] = dict(kind="MALL", fog=0x1A1030, far=110, drain=0, exits=[
        *[E("door", f"level_{n}", "旋轉門", "The revolving door", style="glass") for n in (9, 10, 11)],
        E("door", "level_0", "僅供職員使用的區域", "The employees-only area", style="white"),
        E("door", "level_5", "生鏽的舊樓梯，通往 Level 5 的鍋爐房", "Rusty old stairs to Level 5's boiler room", style="stairwell"),
        E("door", "level_1", "生鏽的金屬門", "A rusty metal door", style="rusty"),
        S("touch:minecraft.composter", "level_98", "走進垃圾桶", "Climb into a trash can"),
        S("near:minecraft.barrel:60", "level_176", "在儲藏室待太久", "Stay too long in the storage room"),
        S("use:arcade_zoo", "level_81", "玩「動物飼養員」街機", "Play the \"Zookeeper\" cabinet"),
        S("use:arcade_blue", "level_302", "玩那台沒有名字、有土路和湖的街機", "Play the unnamed game with a dirt road and a lake"),
        S("use:arcade_vine", "level_121", "被藤蔓和污漬覆蓋的遊戲機", "The machine covered in vines and stains")])

    L[41] = dict(kind="DESERT", dtype="outdoor_day", fog=0x6E6E6E, far=75, sky=0x6E6E6E, drain=0.09, exits=[
        E("door", "level_500", "爬進海軍軍艦艦橋上的破窗", "Climb through the broken window on a Navy ship's bridge", style="glass"),
        E("door", "level_515", "倒置太空梭的助推器噴嘴", "The booster nozzle of an upturned space shuttle", style="vent"),
        E("door", "level_612", "石頭底座上奇怪的穀倉門", "A strange barn door on a stone base", style="wooden"),
        S("use:minecraft.beacon", "level_626", "擺弄被淹沒的燈塔裡閃爍的信標（右鍵）", "Fiddle with the beacon in the sunken lighthouse (right-click)")])
    L[42] = dict(kind="FIELD", dtype="gloom", fog=0x2A2434, far=190, sky=0x1C1626, grass=0x8A8260, exits=[
        E("other", "unknown", "沒有任何出口的紀錄", "No exits on record"),
        S("far:700", "anywhere", "（Wiki 沒寫）朝著遠處的白光一直走", "(Not on the wiki) Keep walking toward the white light")])
    L[43] = dict(kind="FIELD", dtype="outdoor_day", fog=0xB8C8D0, far=130, sky=0x9CC0DC, grass=0x7AA04A, water=0x2A8AB0, exits=[
        S("far:500", "level_62", "在公園區的灌木叢裡走上很久", "Walk through the park's bushes for a long time"),
        S("far:500", "level_9", "在公園區的灌木叢裡走上很久", "Walk through the park's bushes for a long time"),
        S("on:minecraft.purple_concrete", "level_58", "某些廢棄的遊樂設施", "Some of the abandoned rides"),
        E("door", "level_65", "主樓的電梯", "The elevator in the main building", style="elevator"),
        E("door", "level_33", "主樓深處的玻璃門", "Glass doors deep in the main building", style="glass"),
        E("door", "level_72", "主樓深處的玻璃門", "Glass doors deep in the main building", style="glass"),
        S("use:" + any_cab, "level_40", "玩一台正常運作的街機", "Play a working arcade machine"),
        E("door", "level_2", "穿過員工大廳", "Through the staff halls", style="metal"),
        E("door", "level_4", "穿過員工大廳", "Through the staff halls", style="metal"),
        E("door", "level_34", "艙門", "A hatch", style="vent"),
        S("touch:ship_hull", "level_85", "找到開闊水邊的那艘船", "Find the ship by the open water")])
    L[44] = dict(kind="MALL", fog=0x8A8058, far=100, exits=[
        E("door", "level_11", "和入口相似的金屬門", "A metal door like the one you came through", style="metal"),
        E("door", "level_9", "和入口相似的金屬門", "A metal door like the one you came through", style="metal")])
    L[45] = dict(kind="CITY", dtype="outdoor_stars", fog=0x020204, far=230, sky=0x000002, drain=0, exits=[
        E("door", "anywhere", "從「帝國大廈」的正門離開，回到樞紐（樞紐還沒做，先通往任意一層）", "Leave by the front door of the \"Empire State Building\" to the Hub (not built yet: leads anywhere)", style="glass")])
    L[46] = dict(kind="DESERT", dtype="cycle", fog=0xC2CEDC, far=190, sky=0x4C86D0, exits=[
        E("door", "level_4", "廢墟裡的一道辦公室門", "An office door in the ruins", style="wooden"),
        S("touch:minecraft.jungle_log", "level_48", "切入一棵隨機出現的棕櫚樹", "Noclip into a palm tree"),
        S("far:900", "level_149", "走到重力明顯變低的地方", "Reach the places where gravity is lower"),
        E("other", "level_alpha", "跳入綠洲（最簡單的方法）", "Jump into an oasis (the easiest way)")])
    L[47] = dict(kind="FOREST", dtype="cycle_fog", fog=0x9AA49C, far=75, sky=0x8A948E, grass=0x5A7A48, exits=[
        E("noclip", "anywhere", "切出（這一層比別處容易得多）", "Noclip out (far easier here than elsewhere)"),
        S("on:minecraft.stripped_spruce_wood", "anywhere", "站進枯樹的空樹幹裡", "Stand inside a hollow dead trunk"),
        S("on:minecraft.warped_wart_block", "level_23", "樹皮翠綠、特別巨大的空心樹", "The huge hollow tree with bright green bark")])
    L[48] = dict(kind="OCEAN", dtype="sunset", fog=0xE0A070, far=200, sky=0xE8905A, grass=0x6EA83E, water=0x3AA0B8, drain=0, exits=[
        E("door", "level_581", "酒店大廳深處的玻璃門", "Glass doors deep in a hotel lobby", style="glass"),
        S("swim:0-18", "level_121", "游到小湖的湖底", "Swim to the bottom of a small lake"),
        E("door", "level_10", "森林裡隨機出現的農舍", "A farmhouse in the forest", style="wooden"),
        E("other", "level_100", "在海灘上被影子拖走（未證實）", "Dragged off the beach by a shadow (unconfirmed)")])
    L[49] = dict(kind="FIELD", dtype="outdoor_day", fog=0x7A766A, far=95, sky=0x8A8A84, grass=0x6A6A48, exits=[
        *[E("door", f"level_{n}", "地堡中生鏽的門", "Rusty doors in the bunkers", style="rusty") for n in (14, 65, 50)],
        S("storm", "level_3", "在暴雨中被閃電擊中", "Get struck by lightning in the storm"),
        S("swim", "level_6", "沿著淹滿水的隧洞游", "Swim along a flooded tunnel"),
        E("other", "level_666", "殺死另一名流浪者", "Kill another wanderer")])
    L[50] = dict(kind="DESERT", dtype="outdoor_day", fog=0x9CA0CC, far=300, sky=0x6E78BE, grass=0x7E8A4A, exits=[
        E("other", "unknown", "那條路是否有盡頭？", "Does the road end?"),
        S("far:1200", "level_51", "（Wiki 沒寫）沿著筆直的路一直走", "(Not on the wiki) Follow the perfectly straight road")])
    return L


# 頁面沒寫、或寫著沒有實體的層，由 gen_entities 用 CLASS_RATE 決定
