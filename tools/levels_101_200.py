"""Level 101–200 的設定：照 wikidot 層級頁一條一條寫。格式同 levels_51_100.py。

`say:一句話|另一種寫法` = 在聊天欄說出這句話（標點、空白不計）。
"""


def build(E, S):
    L = {}

    def many(ns, zh, en, style=None, how="door"):
        return [E(how, f"level_{n}", zh, en, **({"style": style} if style else {})) for n in ns]

    unknown = E("other", "unknown", "沒有任何出口的紀錄", "No exits on record")

    L[101] = dict(kind="FIELD", dtype="sky_day", fog=0xC4D8E4, far=250, sky=0x7AB4EC, grass=0x6AB83C, water=0x3A86B8, drain=0, exits=[
        S("say:我準備好回去了|我准备好回去了|I'm ready to go back", "level_0", "在聊天欄說出「我準備好回去了」：你會昏過去，在 Level 0 醒來", "Say \"I'm ready to go back\" in chat: you pass out and wake up in Level 0")])
    L[102] = dict(dtype="lit", kind="LIMINAL", fog=0x4A4234, far=120, water=0x7A5A78, grass=0x6A9A4A, exits=[
        unknown, S("walk:minecraft.white_concrete:25", "anywhere", "（Wiki 沒寫）走完五個房間，在最後那間什麼都沒有的白色房間裡接受它", "(Not on the wiki) Pass all five rooms and accept it in the last, empty white one")])
    L[103] = dict(dtype="lit", kind="LIMINAL", fog=0x5A1A2C, far=75, drain=0.08, exits=[
        E("door", "back", "你進來時的那扇門", "The same door you came in by", style="wooden")])
    L[104] = dict(kind="FIELD", dtype="gloom", fog=0x5C6E4A, far=130, sky=0x7A8A64, grass=0x5A6A34, water=0x4C7A2A, drain=0.08, exits=[
        E("door", "level_73", "避世所裡一扇帶有「🜛」標誌的門，通往銀色城堡", "A door marked with \"🜛\" in the fortress, to the silver castle", style="dark_wood"),
        S("near:minecraft.hay_block:10", "level_183", "在避世所裡比較乾淨的外院待一會", "Linger in the cleaner outer yard of the fortress"),
        S("swim:33-38", "anywhere", "沉進沼澤裡，有機會漂到另一個濕地層級", "Sink into the marsh: you may drift to another wetland level")])
    L[105] = dict(kind="LIMINAL", fog=0xC8B896, far=230, drain=0, exits=[
        E("door", "level_11", "穿過主門", "Walk out through the main door", style="dark_wood"),
        S("touch:font_water", "level_7", "把手伸進小噴泉，伸得太深", "Reach too deep into the small fountain"),
        E("noclip", "anywhere", "切入牆中，可能來到較安寧的層級", "Noclip into the wall: it may lead somewhere calmer")])
    L[106] = dict(kind="CONCRETE", fog=0x0C0D10, far=150, drain=0.1, exits=[
        E("door", "level_107", "殘存的牆上一扇特定的門", "A certain door in one of the remaining walls", style="metal")])
    L[107] = dict(dtype="lit", kind="HOSPITAL", fog=0x4E3E22, far=80, drain=0.1, exits=[
        S("touch:wall_hole", "level_68", "每三十五個房間左右，天花板上會有一個能爬上去的洞", "About one room in thirty-five has a hole in the ceiling you can climb into"),
        E("noclip", "level_108", "從地板切出", "Noclip through the floor")])
    L[108] = dict(kind="FOREST", dtype="gloom", fog=0x26382E, far=120, sky=0x4A6A5A, grass=0x3E6A34, drain=0.08, exits=[
        S("on:minecraft.purple_glazed_terracotta", "anywhere", "跟著紫色的踪跡一直走到底", "Follow the purple trail to its end")])
    L[109] = dict(kind="HOSPITAL", fog=0xA89C80, far=150, exits=[
        E("door", "level_114", "走廊裡標著出口記號的門", "A corridor door marked as an exit", style="metal")])
    L[110] = dict(kind="LIMINAL", dtype="outdoor_night", fog=0x02040C, far=300, sky=0x000004, drain=0.06, exits=[
        E("door", "level_78", "隔艙牆上的氣閘", "The airlock in the bulkhead", style="metal"),
        E("noclip", "back", "你可以回到原來的層級；但是，得留下另一半", "You can go back to where you were, but the other half must stay")])
    L[111] = dict(kind="SCHOOL", fog=0xD8D8D2, far=150, exits=[
        E("door", "level_52", "聽得見模型火車嘰喳聲的門", "A door behind which you hear model trains chattering", style="wooden"),
        E("door", "level_9", "一扇特別大的門", "One very large door", style="dark_wood")])
    L[112] = dict(kind="LIMINAL", fog=0xB8B8A8, far=34, water=0xD8C890, drain=0.08, exits=[
        S("time:900-400", "anywhere", "待得太久，就會被帶走（終點還沒做，先通往任意一層）", "Stay too long and you are taken (The End is not built yet: leads anywhere)")])
    L[113] = dict(kind="INDUSTRIAL", dtype="outdoor_night", fog=0x0E1016, far=230, sky=0x080A12, exits=[
        E("door", "level_11", "區域 א 廠房裡的出口門", "An exit door in the plants of area א", style="metal"),
        S("fall", "level_110", "從區域 ב 的邊緣跳下去", "Jump off the edge of area ב")])
    L[114] = dict(kind="HOUSE", dtype="lit", fog=0x020203, far=90, sky=0x000000, drain=0.05, exits=[
        S("late:minecraft.light_blue_wool:60", "level_9", "爬上藍色的床睡著", "Climb into the blue bed and fall asleep"),
        S("say:我好無聊|我好无聊|I'm bored", "level_25", "用沉悶的聲音說「我好無聊……」（打在聊天欄）", "Say \"I'm bored...\" in a dull voice (type it in chat)")])
    L[115] = dict(dtype="lit", kind="LIBRARY", fog=0x5A5040, far=120, exits=[
        *many((1, 4, 11, 57, 80, 168), "消防通道", "Fire exits", "stairwell"),
        E("noclip", "level_162", "在大部分區域切出", "Noclip out in most areas")])
    L[116] = dict(kind="CITY", dtype="gloom", fog=0xA88A80, far=170, sky=0xD0B4A4, water=0xB01226, drain=0.06, exits=[
        S("touch:cave_painting", "level_117", "爬上聖山，走進山頂的洞", "Climb the holy hill and enter the hole at its top")])
    L[117] = dict(kind="CAVE", dtype="gloom", fog=0x7A684E, far=130, sky=0xC0A888, water=0x2A5A66, drain=0.08, exits=[
        E("noclip", "level_116", "切入刻滿故事的岩壁，回到小鎮", "Noclip into the carved walls, back to the town"),
        S("touch:wall_hole", "anywhere", "哭泣洞穴最深處：「峽谷都」（還沒做，先通往任意一層）", "The deepest part of the Weeping Cave: the \"Canyon City\" (not built yet: leads anywhere)")])
    L[118] = dict(kind="FOREST", dtype="outdoor_night", fog=0x000000, far=36, sky=0x000000, drain=0.22, exits=[
        E("door", "anywhere", "森林裡格格不入的東西：一扇立著的門", "Something out of place in the woods: a door standing alone", style="wooden"),
        E("door", "anywhere", "森林裡格格不入的東西：一座電梯", "Something out of place in the woods: an elevator", style="elevator"),
        S("near:minecraft.hay_block:4", "anywhere", "森林裡格格不入的東西：幾株玉米", "Something out of place in the woods: a few cornstalks")])
    slide = [("light_blue", "anywhere", "淺藍色的滑梯：藍色通道（還沒做，先通往任意一層）", "The light blue slide: the Blue Channel (not built yet: leads anywhere)"),
             ("red", "level_26", "紅色的滑梯：派對客那邊", "The red slide: to the Partygoers"),
             ("yellow", "level_0", "黃色的滑梯", "The yellow slide"),
             ("orange", "level_2", "橙色的滑梯", "The orange slide"), ("orange", "level_276", "橙色的滑梯", "The orange slide"),
             ("pink", "anywhere", "粉紅色的滑梯：會引來派對客", "The pink slide: it calls the Partygoers"),
             ("gray", "anywhere", "灰色、滿是污物的滑梯", "The grey, filthy slide"),
             ("brown", "anywhere", "米色的滑梯：終點（還沒做，先通往任意一層）", "The beige slide: The End (not built yet: leads anywhere)"),
             ("black", "level_6", "黑色的滑梯：微笑者的房間（還沒做，先通往 Level 6）", "The black slide: the Smiler Room (not built yet: leads to Level 6)")]
    L[119] = dict(kind="POOL", fog=0x7A9AA0, far=140, water=0x4A8A78, exits=[
        *[S(f"touch:minecraft.{c}_glazed_terracotta", to, zh, en) for c, to, zh, en in slide],
        E("door", "level_11", "極遠處的玻璃門", "A glass door, very far away", style="glass")])
    L[120] = dict(kind="OFFICE", fog=0x0A1014, far=70, drain=0.08, exits=[
        E("door", "level_4", "機房或黑走廊裡的門：回到 Level 4.3（還沒做，先通往 Level 4）", "Doors in the server rooms or black halls: to Level 4.3 (not built yet: leads to Level 4)", style="metal"),
        E("noclip", "level_70", "從伺服器機房的牆壁切出", "Noclip out through a server room wall")])
    L[121] = dict(kind="OCEAN", dtype="cycle_fog", fog=0x8AA4AC, far=190, sky=0x8AB0C8, water=0x1E4E62, grass=0x4A7A44, exits=[
        S("touch:bush_hole", "level_23", "島邊緣一棵奇怪的空心原木", "A strange hollow log near the edge of the island"),
        S("swim:0-58", "level_85", "潛入深海：Level 85 的船體附近", "Dive deep: near the hull of Level 85"), S("swim:0-58", "level_97", "潛入深海：Level 97 的島嶼附近", "Dive deep: near the islands of Level 97"),
        S("far:900", "level_125", "橫渡海洋，最終會來到 Level 125 的海岸", "Cross the ocean: you reach the shore of Level 125")])
    L[122] = dict(dtype="lit", kind="MALL", fog=0x5A3A5C, far=130, water=0x40D8D0, exits=[
        E("door", "anywhere", "「出口門就在那邊。」", "\"Yeah, the exit door's over there.\"", style="glass")])
    L[123] = dict(kind="HOUSE", dtype="outdoor_night", fog=0x1C1610, far=60, sky=0x000000, drain=0.12, exits=[
        *[S("say:我原諒自己|我原谅自己|I forgive myself", f"level_{n}", "原諒自己（在聊天欄說「我原諒自己」）：會來到一個安全的層級", "Forgive yourself (say \"I forgive myself\" in chat): you reach a safe level") for n in (1, 11, 14)]])
    L[124] = dict(kind="DESERT", dtype="sky_day", fog=0xE0CDA4, far=190, sky=0x9CC0DC, drain=0.05, exits=[
        unknown, S("far:900", "anywhere", "（Wiki 沒寫）一直走，直到你忘了自己在找什麼", "(Not on the wiki) Keep walking until you forget what you were looking for")])
    L[125] = dict(kind="DESERT", dtype="sky_day", fog=0xC0D0DA, far=260, sky=0x7AB0E0, exits=[
        S("west:170", "level_121", "翻過西邊的雪山，從起點出海：Level 121", "Cross the snowy mountains to the west and sail from the start: Level 121"),
        S("west:170", "level_100", "翻過西邊的雪山，從起點出海：Level 100", "Cross the snowy mountains to the west and sail from the start: Level 100"),
        E("door", "level_10", "「道路的盡頭」之後，扭曲的農舍", "The twisted farmhouse past the \"ROAD ENDS\" sign", style="wooden"),
        S("far:1500", "level_135", "在建築開始扭曲的地方之後，繼續往前走太遠", "Walk too far past the point where the buildings distort")])
    L[126] = dict(dtype="lit", kind="LIMINAL", fog=0x3A2A20, far=130, drain=0.02, exits=[
        E("door", "back", "回到入口的白色小房間，從那扇門離開", "Go back to the small white entrance room and leave by its door", style="white")])
    L[127] = dict(kind="OFFICE", fog=0xB8A878, far=90, drain=0.12, exits=[
        E("door", "level_4", "少數幾扇門通往 Level 4 的空置辦公室", "A few of the doors lead to empty offices in Level 4", style="metal"),
        S("touch:wall_hole", "level_11", "從紅色走廊那一層的吊頂掉下去：Level 11 的紅燈區", "Fall through the ceiling of the red hallway floor: the red-light district of Level 11")])
    L[128] = dict(kind="FIELD", dtype="gloom", fog=0x4A6472, far=230, sky=0x3A5A7A, grass=0x4C7A54, exits=[
        S("touch:wall_hole", "anywhere", "爬上懸在空中的房間，穿過牆上的破口：會到那個房間原本所屬的層級", "Climb to a floating room and go through the hole in its wall: you reach the level the room came from")])
    L[129] = dict(kind="SNOW", dtype="sky_day", fog=0xE6ECF0, far=160, sky=0xE0E8EE, exits=[
        E("door", "level_130", "一扇奇怪的黑門（有風險）", "A strange black door (risky)", style="metal"),
        S("on:soft_black_snow", "level_11", "找到一片柔軟的黑雪跳進去：Level 11.1（還沒做，先通往 Level 11）", "Jump into a patch of soft black snow: Level 11.1 (not built yet: leads to Level 11)")])
    L[130] = dict(kind="HOSPITAL", fog=0x7A6844, far=110, drain=0.04, exits=[
        S("time:300-900", "back", "出院與否完全隨緣：過了一段隨機的時間，你會在入院前的地方醒來", "Discharge is pure luck: after a random time you wake up where you were before being admitted")])
    L[131] = dict(kind="HOUSE", dtype="gloom", fog=0x55626C, far=130, sky=0x8A98A4, grass=0x4A5C40, drain=0, exits=[
        E("door", "back", "你轉過身，朝來時的路回去", "You turn around and leave the way you came", style="white")])
    L[132] = dict(kind="FIELD", dtype="cycle", fog=0xE4E8EC, far=250, sky=0x86BCEC, grass=0x5CB03C, drain=0, exits=[
        S("touch:bush_hole", "level_10", "魯米利亞中心廣場的巨大空心樹幹", "The giant hollow trunk in Lumilia's central square"), S("touch:bush_hole", "level_121", "魯米利亞中心廣場的巨大空心樹幹", "The giant hollow trunk in Lumilia's central square"),
        E("door", "anywhere", "公爵府邸裡的出口，沒有人知道通往哪裡", "An exit in the Duke's manor; nobody knows where it leads", style="dark_wood")])
    L[133] = dict(kind="CONCRETE", fog=0x0C0A06, far=60, drain=0.14, exits=[
        unknown, S("far:1100", "anywhere", "（Wiki 沒寫）走到連影子都離開你為止", "(Not on the wiki) Walk until even your shadow leaves you")])
    L[134] = dict(kind="OCEAN", dtype="cycle", fog=0xB4D8EC, far=250, sky=0x5AA8EC, water=0x3FB4E0, drain=0, exits=[
        S("swim:0-39", "level_121", "潛進比較深的坑洞裡", "Dive into one of the deeper holes"),
        S("on:minecraft.light_gray_glazed_terracotta", "level_233", "水裡一座還在運作的手扶梯，順著它走到頂", "An escalator still running in the sea: ride it to the top"),
        S("touch:wall_hole", "level_499", "海床上的開口", "An opening in the sea floor")])
    L[135] = dict(kind="LIMINAL", dtype="sunset", fog=0xF6C2D4, far=200, sky=0xF0A8C8, grass=0x9AD07A, water=0x8AD0F0, drain=0, exits=[
        *many((221, 303), "夢屋裡的白門", "The white door in a dreamhouse", "white"), *many((37, 18), "夢屋裡的藍門", "The blue door in a dreamhouse", "blue"),
        *many((63, 345), "夢屋裡的木門", "The wooden door in a dreamhouse", "wooden"), *many((365, 11), "夢屋裡映著你的玻璃門", "The glass door that mirrors you in a dreamhouse", "glass")])
    L[136] = dict(kind="DARK", fog=0x000000, far=12, drain=0.3, exits=[
        E("door", "anywhere", "從那扇門出去：關上它，它就會移到別的地方", "Out through the door: once closed, it moves somewhere else", style="dark_wood")])
    L[137] = dict(dtype="lit", kind="LIBRARY", fog=0x6A4A28, far=90, drain=0.02, exits=[
        *many((19, 24), "研究室之間的某一扇舊木門", "One of the old wooden doors between the studies", "wooden")])
    L[138] = dict(dtype="blank", kind="LIMINAL", fog=0xF4F4F4, far=140, drain=0, exits=[
        S("touch:sunset_canvas", "anywhere", "把手伸進唯一一幅有顏色的畫", "Reach into the only painting that has colour")])
    L[139] = dict(kind="FOREST", dtype="cycle", fog=0xA8C8D4, far=240, sky=0x6AB0E8, grass=0x4CA838, water=0x2A5A8C, exits=[
        *[S("on:lava_mouth", f"level_{n}", "完成勇者的試煉：爬到火山頂，跳進火山口", "Finish the brave one's trial: reach the summit and step into the crater") for n in (11, 1)],
        E("noclip", "back", "拒絕試煉：你會回到來時的層級，以及來時的處境", "Refuse the trial: you go back to the level, and the trouble, you came from")])
    L[140] = dict(kind="FIELD", dtype="cycle", fog=0xF0D8A8, far=230, sky=0x8AB8E8, grass=0x7CB83C, drain=0, exits=[
        unknown, S("near:hydrangea:10", "anywhere", "（Wiki 沒寫）靠近那朵嗡嗡作響的繡球花，聽一會", "(Not on the wiki) Stay by the humming hydrangea and listen")])
    L[141] = dict(kind="INDUSTRIAL", fog=0x5A2E10, far=95, water=0x3A6A60, drain=0.08, exits=[
        *many((1, 2, 3), "鍋爐房裡的樓梯", "Stairs in the boiler rooms", "stairwell"), *many((4, 5, 6, 65), "鍋爐房裡的電梯", "Elevators in the boiler rooms", "elevator"),
        *many((102, 401, 11, 40), "隧道裡旁邊帶有數字的門", "Doors in the tunnel with a number beside them", "metal"),
        S("touch:propane_pipe", "level_5", "員工休息室裡一根開放的管道", "An open pipe in a staff room"),
        S("touch:minecraft.blue_ice", "level_40", "冷卻鍋爐的冰階：Level -5（還沒做，先通往 Level 40）", "The ice steps of a cooled boiler: Level -5 (not built yet: leads to Level 40)")])
    L[142] = dict(kind="FIELD", dtype="gloom", fog=0x8A9A80, far=140, sky=0xA8B4A8, grass=0x6A9A48, drain=0.02, exits=[
        S("on:minecraft.sand", "anywhere", "（Wiki 沒寫）在沙坑裡坐下來，直到有人喊你回家", "(Not on the wiki) Sit in the sandpit until somebody calls you home"),
        S("near:playground_swing:12", "back", "再盪一次吧。閉上眼睛", "Swing one more time. Close your eyes")])
    L[144] = dict(kind="DESERT", dtype="gloom", fog=0x3A424A, far=130, sky=0x3E4650, grass=0x4A5040, drain=0.1, exits=[
        E("door", "anywhere", "十座廢墟裡，只有不到一座還留著能用的出口", "Fewer than one ruin in ten still has a working exit", style="dark_wood"),
        S("storm", "anywhere", "（Wiki 沒寫）被連續不斷的閃電打中", "(Not on the wiki) Be struck by the unending lightning")])
    L[145] = dict(kind="CONCRETE", fog=0x0A0C0E, far=40, drain=0.16, exits=[
        E("door", "anywhere", "極少見：牢房裡多了第三扇門，木頭做的", "Very rare: a cell with a third door, made of wood", style="wooden")])
    L[146] = dict(kind="SNOW", dtype="outdoor_night", fog=0x2A3038, far=80, sky=0x1A2028, drain=0, exits=[
        E("door", "level_129", "旅館後門：走進暴風雪裡", "The back door of the inn, into the blizzard", style="wooden")])
    L[147] = dict(kind="CITY", dtype="gloom", fog=0x5A3A86, far=100, sky=0x4A3470, drain=0.08, exits=[
        *many((4, 0), "玻璃板搭成的摩天大樓：穿過裡面的走道迷宮", "The skyscraper of glass panes: cross the maze of aisles inside", "glass")])
    L[148] = dict(kind="LIMINAL", fog=0x1E1A16, far=70, water=0x0A1218, drain=0.14, exits=[
        S("fall", "level_166", "掉進虛空裡", "Fall into its void"),
        S("touch:copper_mirror", "level_365", "切入一面高大的銅鏡", "Noclip into a tall copper mirror"),
        S("time:1800-900", "anywhere", "在這裡切不出去；只有「意外」才能讓你離開", "You cannot choose to noclip here; only an accident gets you out")])
    L[149] = dict(kind="FOREST", dtype="moon", fog=0x1C2A4A, far=250, sky=0x142444, grass=0x5AA848, drain=0, exits=[
        S("far:1000", "level_37", "一直走到最外圈的屏障深處（機率很低）", "Go deep into the barrier at the edge (a slim chance)"), S("fall", "level_149", "掉下去：底下的強風會把你送回某座島", "Fall: the wind below carries you back to an island")])
    L[150] = dict(kind="FOREST", dtype="outdoor_night", fog=0x5A1230, far=150, sky=0x7A1238, grass=0x3E4A2A, drain=0.12, exits=[
        E("door", "anywhere", "受鑄者帶你走過鑄造廠，到一扇他們守著的門", "The Casted lead you through the Foundry to a door they guard", style="rusty"),
        E("noclip", "level_151", "從樹木切出", "Noclip through the trees")])
    L[151] = dict(kind="HOUSE", dtype="lit", fog=0xE8DCC8, far=130, drain=0.05, exits=[
        S("walk:minecraft.sculk:1", "anywhere", "密道盡頭藏著的活板門（書櫃其實推得開）", "The hidden trapdoor at the end of a secret passage (some bookcases give way)")])
    L[152] = dict(kind="DARK", fog=0x000002, far=22, drain=0.18, exits=[
        unknown, S("sit:minecraft.black_concrete:240", "anywhere", "（Wiki 沒寫）在終端機前坐著等一封回信", "(Not on the wiki) Sit at the terminal and wait for an answer")])
    L[153] = dict(kind="LIBRARY", dtype="cycle", fog=0xD8CCB4, far=130, sky=0x9CB8CC, drain=0, exits=[
        S("near:blanche_book:4", "anywhere", "找到布蘭奇簽名的那本書，用食指從左到右劃過簽名", "Find the book Blanche signed and trace the signature from left to right")])
    L[154] = dict(kind="LIMINAL", dtype="lit", fog=0x060408, far=75, drain=0.12, exits=[
        S("touch:hung_flag", "level_1", "走過光束房間，碰到並取下正中央的掛旗", "Cross the laser room and take down the flag in the middle")])
    L[155] = dict(kind="LIMINAL", dtype="blank", fog=0xF2F4F6, far=250, drain=0, exits=[
        S("near:minecraft.red_concrete:3", "level_11", "跟著遠處的紅點走，那是通往 Level 11 的共用出口", "Walk to the distant red dot: the shared way to Level 11"),
        S("touch:fire_salt_wall", "level_174", "切入用火鹽同種材料砌成的牆（很危險）", "Noclip into the wall built of fire salt (very dangerous)")])
    L[156] = dict(kind="SCHOOL", dtype="lit", fog=0x1C1814, far=80, drain=0.03, exits=[
        *many((52, 52, 52, 117), "更衣室對面、帶出口標誌的黑色門", "The black door with an exit sign, across from the dressing rooms", "stairwell")])
    L[157] = dict(kind="LIMINAL", dtype="moon", fog=0x0A1024, far=250, sky=0x0A1028, drain=0.04, exits=[
        S("near:table_chess:3", "back", "坐下來，下完初等挑戰的那盤棋（贏或輸都能走）", "Sit down and finish the first challenge (win or lose, you may leave)")])
    L[158] = dict(kind="CONCRETE", dtype="lit", fog=0x3A3E44, far=110, drain=0.05, exits=[
        E("door", "level_11", "雙魚站的樓梯", "The stairs of Pisces station", style="stairwell"),
        *[S("walk:minecraft.sculk:1", f"level_{n}", "走進地鐵隧道的深處", "Walk deep into the subway tunnel") for n in (2, 59)],
        S("touch:washroom_mirror", "level_317", "在洗手間的鏡子上畫一個鑽石", "Draw a diamond on the washroom mirror"),
        S("touch:sound_kiosk", "level_714", "使用資訊亭的「聲音測試」", "Use the kiosk's \"sound test\"")])
    L[159] = dict(kind="CITY", dtype="outdoor_night", fog=0x7A4414, far=95, sky=0x5A3010, drain=0.05, exits=[
        E("door", "level_11", "走進一家甜品店", "Walk into a sweet shop", style="white"),
        E("door", "level_40", "招牌寫著「Roller Rockin' Pizza!」的遊藝場", "The arcade under the \"Roller Rockin' Pizza!\" sign", style="glass"),
        S("walk:manhole:1", "level_34", "路中央的人孔", "A manhole in the road"),
        S("touch:mall_shutter", "level_164", "廢棄商場裡糖果店的後門", "The back door of the candy shop in the abandoned mall")])
    L[160] = dict(kind="FIELD", dtype="gloom", fog=0x3A1410, far=150, sky=0x4A120C, grass=0x5A5A56, water=0x303438, drain=0.06, exits=[
        unknown, S("far:900", "anywhere", "（Wiki 沒寫）離開那棟房子，一直走，不要回頭看", "(Not on the wiki) Leave the house, keep walking and do not look back")])
    L[161] = dict(kind="HOUSE", dtype="lit", fog=0x2A1814, far=70, drain=0.12, exits=[
        S("touch:dark_washer", "level_41", "黑暗洗衣房裡，其中一台洗衣機", "One of the machines in a dark laundry room")])
    L[162] = dict(kind="CONCRETE", dtype="lit", fog=0xB0B2B4, far=160, drain=0.05, exits=[
        *many((0, 1), "辦公間平台上的一扇門", "A door on an office platform", "metal"), S("fall", "level_162", "往下掉：灰色的空無裡沒有墜落傷害，會再落到另一座平台", "Fall: the grey nothing does no harm and drops you on another platform")])
    L[163] = dict(kind="CITY", dtype="gloom", fog=0x26283C, far=110, sky=0x202236, drain=0.14, exits=[
        S("late:minecraft.cut_copper:600", "anywhere", "（Wiki 沒寫）待在空調機組旁邊等。墜落的電梯偶爾會再上來一次", "(Not on the wiki) Wait by the air-conditioning units. Now and then the fallen lift comes back up"),
        S("fall", "anywhere", "Wiki：墜入虛空者的結局無人知曉", "Wiki: nobody knows what becomes of those who fall into the void")])
    L[164] = dict(kind="MALL", dtype="lit", fog=0x4A1A4A, far=120, drain=0.02, exits=[
        E("door", "level_159", "糖果店的後門", "The back door of the candy shop", style="glass"),
        S("time:2400-1800", "level_130", "玩到不省人事，醒來就在 Level 130", "Party until you drop, and wake up in Level 130")])
    L[165] = dict(kind="FIELD", dtype="sky_day", fog=0xBCDCF0, far=250, sky=0x4AA8F8, grass=0x5AE03A, drain=0.1, exits=[
        E("door", "anywhere", "找到地標：公路盡頭的穀倉。景象在那裡會露出破綻", "Find a landmark: the barn at the end of the road, where the vision slips", style="wooden")])
    L[166] = dict(kind="CITY", dtype="outdoor_night", fog=0x050302, far=120, sky=0x020204, grass=0x2E3A20, drain=0.12, exits=[
        S("walk:manhole:1", "level_183", "主要道路上打開了的檢修孔", "The open manhole in the main road"),
        S("near:static_tv:3", "level_104", "房裡電視一直是雪花畫面的那一棟", "The house where a television shows nothing but static"),
        S("fall", "unknown", "掉進黑暗的虛空裡：會消失", "Fall into the dark void: you vanish")])
    L[167] = dict(kind="CITY", dtype="sky_day", fog=0xC4CCD0, far=230, sky=0x9CB4C4, grass=0x8A8A6A, drain=0.02, exits=[
        *[S("far:420", f"level_{n}", "離開棒球場足夠遠", "Get far enough away from the ballpark") for n in (11, 9, 94, 147, 159, 167)]])
    L[168] = dict(kind="FOREST", dtype="sky_day", fog=0xC4D8E8, far=250, sky=0x6AA8E4, grass=0x6AA848, drain=0, exits=[
        S("far:330", "level_227", "徒步翻過環繞這裡的群山", "Climb over the mountains that ring this place"),
        S("touch:cave_mouth", "level_8", "山壁上的某些洞穴", "Some of the caves in the cliffs"), S("walk:minecraft.snow_block:1200", "level_93", "在雪崩中切出", "Noclip during an avalanche")])
    L[170] = dict(kind="FIELD", dtype="sky_day", fog=0xC8DCEC, far=240, sky=0x7AB0E4, grass=0xBCA860, exits=[
        S("near:minecraft.oak_leaves:200", "level_10", "走進兩側森林的深處", "Go deep into the forest on either side"),
        *[S("touch:damp_concrete", f"level_{n}", "某些水泥箱最裡面的潮濕牆面", "The damp wall at the back of certain boxes") for n in (162, 162, 181, 174)]])
    L[171] = dict(kind="HOTEL", dtype="lit", fog=0x141A12, far=95, drain=0.16, exits=[
        unknown, S("time:3600-1200", "anywhere", "（Wiki：放棄吧，沒有出去的機會了。）待到它忘記你為止", "(Wiki: give up, there is no chance of leaving.) Stay until it forgets you")])
    L[172] = dict(kind="SNOW", dtype="gloom", fog=0xB4BCC4, far=70, sky=0xB4BCC4, drain=0.06, exits=[
        S("fall", "anywhere", "從纜椅上跳下去（唯一的辦法，而且越快越好）", "Jump off the chairlift (the only way, and the sooner the better)")])
    L[173] = dict(kind="CAVE", dtype="lit", fog=0x6A5C38, far=110, water=0x2A6A6A, drain=0.08, exits=[
        *[S("touch:falls_bright", f"level_{n}", "穿過瀑布", "Walk through a waterfall") for n in (66, 76, 140, 2, 6, 994, 998)],
        *[S("touch:falls_deep", f"level_{n}", "瀑布後面的深坑", "A pit behind a waterfall") for n in (666, 899, 532, 6)],
        S("touch:cave_end", "level_174", "洞窟的終點", "The end of the caves")])
    L[174] = dict(kind="DESERT", dtype="sunset", fog=0xE07A20, far=250, sky=0xD84A10, grass=0x8A6A30, drain=0.12, exits=[
        *[S("far:900", f"level_{n}", "抵達本層級的邊界", "Reach the boundary of the level") for n in (140, 494, 648)],
        S("near:minecraft.magma_block:900", "unknown", "一直待在爆炸的正下方", "Stay right beneath the blast")])
    L[175] = dict(kind="CITY", dtype="sky_day", fog=0xE8C48A, far=220, sky=0xE4BC80, grass=0xC8A060, water=0xB08A50, drain=0.04, exits=[
        S("touch:mine_dark", "anywhere", "從好萊塢大道與藤街口的樓梯往下，穿過走廊、再穿過礦坑，走到最暗的地方", "Down the stairs at Hollywood and Vine, through the corridors and the mine, to where it is darkest")])
    L[176] = dict(kind="DESERT", dtype="cycle", fog=0xE8B888, far=220, sky=0x6AACE0, grass=0xB08A50, drain=0, exits=[
        S("touch:narrow_cave", "level_490", "（英文 Wiki）崖壁房間深處的窄洞，通往錫安", "The narrow cave behind a cliff room, back towards Zion"),
        S("touch:minecraft.decorated_pot", "level_162", "（英文 Wiki）浴室區的那個洞", "The hole in the bathing area")])
    L[177] = dict(kind="LIBRARY", dtype="lit", fog=0x2A0A0A, far=250, drain=0.06, exits=[
        E("door", "anywhere", "每隔一千排座位，就有一處明確標記的出口", "A clearly marked exit, one every thousand rows", style="dark_wood"),
        S("touch:seat_gap", "unknown", "座位之間的出口：進去的人再也沒有音訊", "The exits between the seats: nobody who used one was heard from again")])
    L[178] = dict(kind="HOUSE", dtype="lit", fog=0x3A2A1C, far=100, drain=0, exits=[
        *[S("near:onsen_water:45", f"level_{n}", "在溫泉裡泡到睡著", "Stay in the hot spring until you fall asleep") for n in (66, 132)],
        S("touch:dark_wall_spot", "back", "切入一面看起來更暗的牆", "Noclip into a wall that looks darker than the rest"),
        S("far:900", "level_138", "走上好幾週，找到標著出口的小房間", "Walk for weeks until you find the little room marked as an exit")])
    L[179] = dict(kind="MALL", dtype="lit", fog=0xB8B0A0, far=130, drain=0.01, exits=[
        E("door", "back", "漆成和牆壁同一種顏色的門：原路走出去", "The door painted the same colour as the wall: back the way you came", style="wooden")])
    L[180] = dict(kind="OCEAN", dtype="cycle", fog=0xB8CCD4, far=250, sky=0x86AECC, grass=0x6AA04A, water=0x2E6E9E, drain=0.02, exits=[
        *[E("door", f"level_{n}", "莫提港的船運公司：照海圖搭船到別的層級", "The shipping office in Port Morty: sail on, by the charts", style="wooden") for n in (37, 7, 11, 134)]])
    L[181] = dict(kind="CAVE", fog=0x1A2024, far=90, water=0x2A5A6A, drain=0.05, exits=[
        S("swim", "level_43", "找到一個水坑，跳進去", "Find a puddle and jump in"), S("time:1080-120", "back", "待滿 18 個小時（遊戲裡是 18 分鐘），就會回到來時的層級", "Stay for 18 hours (18 minutes in game) and you are sent back")])
    L[182] = dict(kind="FOREST", dtype="cycle", fog=0xB4D0C4, far=200, sky=0x86B8D0, grass=0x4C9A3C, water=0x8AB8A0, drain=0.04, exits=[
        E("door", "level_4", "溫室穹頂的出口門", "The exit door of the dome", style="glass"), S("far:420", "level_32", "在森林裡朝任何一個方向走得夠遠", "Walk far enough through the forest in any direction")])
    L[183] = dict(kind="POOL", dtype="lit", fog=0xC4DCE0, far=110, water=0x9AD8E8, drain=0.02, exits=[
        S("touch:clean_ceiling", "back", "在一樓的天花板切出", "Noclip through the ceiling of the first floor"),
        S("near:spotless_toilet:20", "level_37", "（Wiki：在這裡吃垃圾會到 183.1，還沒做）守在乾淨得可疑的馬桶旁邊", "(Wiki: eat rubbish to reach 183.1, not built yet) Linger by a suspiciously clean toilet")])
    L[184] = dict(kind="FIELD", dtype="sky_day", fog=0xCCE0EE, far=240, sky=0x78B4EC, grass=0x86B048, drain=0, exits=[
        S("near:field_signpost:3", "level_11", "跟著路標，順著同一條路走到底", "Follow the signposts along one road to the end"),
        *many((11, 10, 168, 170), "進到廢棄的房子裡，再推門離開", "Go into an abandoned building and leave by its door", "wooden")])
    L[185] = dict(kind="CITY", dtype="sky_day", fog=0xA89878, far=220, sky=0xB4B8BC, drain=0.01, exits=[
        E("door", "level_90", "出廳大門", "The way out of the hall", style="wooden"), E("door", "level_159", "出廳大門", "The way out of the hall", style="glass"),
        S("near:train_seat:20", "anywhere", "搭上一班列車，等它開（終點看指路牌）", "Board a train and wait for it to leave (the boards show where to)")])
    L[186] = dict(kind="FIELD", dtype="cycle", fog=0xC4DCEC, far=250, sky=0x70B0EC, grass=0x74B44C, water=0x3A86B4, drain=0, exits=[
        S("near:valley_express:12", "level_60", "在火車站搭「山谷快車」", "Take the Valley Express from the station"),
        S("far:2600", "level_999", "太靠近山谷的「邊緣」", "Go too near the valley's Edge")])
    L[187] = dict(kind="FIELD", dtype="cycle", fog=0xF0D8A0, far=250, sky=0x5AA0E8, grass=0xB8B040, drain=0.05, exits=[
        *[S("near:edible_temple:90", f"level_{n}", "把一座異常建築整個吃下去（唯一的出口）", "Eat one of the anomalous buildings, all of it (the only exit)") for n in (52, 172)]])
    L[188] = dict(kind="CONCRETE", dtype="lit", fog=0xB8BCC0, far=120, drain=0.16, exits=[
        S("touch:vacant_window", "level_1", "空置的窗戶：Level 1.5（還沒做，先通往 Level 1）", "A vacant window: Level 1.5 (not built yet: leads to Level 1)"),
        S("time:150-60", "back", "你切進來的那扇窗，兩三分鐘內還開著", "The window you came through stays open for two or three minutes")])
    L[189] = dict(kind="MALL", dtype="lit", fog=0xD0D4D4, far=140, drain=0.02, exits=[
        E("door", "level_11", "前門的雙開門", "The double doors at the front", style="glass"), *many((3, 141), "儲存點的消防出口", "A fire exit in the stockroom", "metal")])
    L[190] = dict(kind="SCHOOL", dtype="cycle", fog=0xB4B8AC, far=110, sky=0x9CC0DC, grass=0x6A9A4A, drain=0.03, exits=[
        E("door", "level_807", "隨機出現的緊急逃生門：走出學校的大門", "An emergency exit that turns up at random: out through the school gates", style="metal")])
    L[191] = dict(kind="INDUSTRIAL", dtype="lit", fog=0x1C241C, far=120, drain=0.06, exits=[
        E("door", "anywhere", "用一把「??? 鑰匙」打開任何一扇鎖住的門", "Open any locked door with a \"??? key\"", style="metal")])
    L[192] = dict(kind="FOREST", dtype="cycle_fog", fog=0x2E382C, far=80, sky=0x46543E, grass=0x3E5A30, drain=0.16, exits=[
        S("far:600", "level_170", "低著頭走直線，離開森林", "Keep your head down, walk in a straight line and leave the forest")])
    L[193] = dict(kind="FIELD", dtype="gloom", fog=0x9AA49C, far=75, sky=0xA8B0A8, grass=0x5A8A48, drain=0.1, exits=[
        S("time:900-600", "back", "和失去的人和解（多喝杏仁水，保持清醒）", "Make peace with your loss (almond water helps you keep your head)"),
        S("near:empty_place:15", "unknown", "來地下與我們團聚吧。這裡很安全", "Come below and be with us. It is safe here")])
    L[194] = dict(kind="FOREST", dtype="cycle", fog=0xB4D4C8, far=230, sky=0x78BCE0, grass=0x44A03C, water=0x3AB0B8, drain=0, exits=[
        *[S("far:380", f"level_{n}", "在森林裡徘徊得夠久", "Wander the forest long enough") for n in (128, 9, 37, 10)]])
    L[195] = dict(kind="FOREST", dtype="cycle", fog=0xA4A8AC, far=190, sky=0x9A9EA2, grass=0x8A948C, water=0xB8BCC4, drain=0.1, exits=[
        S("touch:golden_nest", "level_46", "觸摸金子做的鳥巢", "Touch a nest made of gold"), S("touch:gallium_cave", "level_75", "走進由鎵組成的洞穴", "Enter a cave made of gallium")])
    L[196] = dict(kind="HOTEL", dtype="lit", fog=0x6A5A48, far=110, drain=0.03, exits=[
        *many((725, 7, 157, 202, 197), "門牌上畫著特別記號的門（箭頭、平靜的水面、奇怪的棋子、粉筆、空白）", "Doors with a special sign: arrows, still water, an odd chess piece, chalk, or nothing at all", "dark_wood")])
    L[197] = dict(kind="CAVE", dtype="lit", fog=0x1C2A34, far=130, drain=0.03, exits=[
        S("near:amethyst_crystal:180", "level_108", "（傳言）從第一區外一條昏暗的路出去", "(Rumour) A dim path out of the first zone"), S("near:onyx_crystal:240", "anywhere", "（三個流浪者這麼說）在區域 4 待得夠久，就會到你想去的地方", "(So three wanderers say) Stay in zone 4 long enough and you go where you wish")])
    L[198] = dict(kind="FIELD", dtype="gloom", fog=0x6A6A54, far=150, sky=0x565C4C, grass=0x8A8A3A, drain=0.03, exits=[
        S("touch:wind_wall", "anywhere", "走進風牆裡。風暴給過你一次和解的機會了", "Walk into the wall of wind. The storm gave you a chance to make amends")])
    L[199] = dict(kind="FOREST", dtype="cycle", fog=0xC8D8F0, far=250, sky=0x9AB4F0, grass=0x4CC07A, water=0x6AB8F0, drain=0, exits=[
        S("near:dream_pillow:12", "back", "醒來。（廢墟中央，夢最薄的地方）", "Wake up. (In the middle of a ruin, where the dream is thinnest)")])
    L[200] = dict(kind="CITY", dtype="cycle", fog=0xD8E0E4, far=210, sky=0x86BCE8, grass=0x6CB050, drain=0, exits=[
        S("time:1200-600", "anywhere", "你關心這個幹嘛？", "Why do you care about that?"),
        S("touch:basement_door", "unknown", "學校的地下室", "The basement of the school")])
    return L
