"""Level 301–400 的設定：照 wikidot 層級頁一條一條寫（沒有頁面的 47 層不在這裡，維持佔位）。格式同 levels_101_200.py。"""


def build(E, S):
    L = {}

    def many(trigger, ns, zh, en): return [S(trigger, f"level_{n}", zh, en) for n in ns]

    unknown = E("other", "unknown", "沒有任何出口的紀錄", "No exits on record")

    L[301] = dict(kind="CONCRETE", fog=0x1C1A16, far=70, drain=0.2, exits=[
        E("door", "level_300", "大廳盡頭還沒被酸蝕穿的那扇木門", "The one wooden door at the end of the hall the acid has not reached", style="wooden"),
        E("other", "unknown", "窗戶間的窗外是巴黎。知道它的人越多，這一層就壞得越快；窗已經打不開了", "The window looks onto Paris. The more people know of it, the faster this place rots; it no longer opens")])
    L[302] = dict(kind="FOREST", dtype="cycle", fog=0xB4C8D4, far=256, sky=0x6AA8DC, grass=0x4A8A3A, water=0x2A8AA8, drain=0.02, exits=[
        S("touch:cave_mouth", "level_8", "爬進山壁隧道旁的岩洞", "Climb into the cave beside the mountain tunnel"), S("on:minecraft.snow_block", "level_93", "登上山頂，發現自己站在另一座山頂", "Reach the summit and find yourself on a different one"),
        E("door", "level_998", "隧道盡頭那扇像電梯的金屬雙開門", "Metal double doors like a lift at the end of the tunnel", style="elevator")])
    L[303] = dict(kind="OCEAN", dtype="sunset", fog=0xE4B890, far=250, sky=0x7AA0D0, grass=0x5AB84A, water=0x1A9AC0, drain=-0.05, exits=[
        S("on:carrier_deck", "level_103", "爬上那艘航空母艦的甲板", "Climb onto the deck of the aircraft carrier"), E("noclip", "level_149", "切進固化的海水", "Noclip into the solid water"), E("noclip", "level_945", "切進固化的海水", "Noclip into the solid water"),
        S("sit:lifeguard_chair:4", "level_353", "坐上綠洲裡的救生員座椅", "Sit in the lifeguard chair in the oasis")])
    pan = "右鍵吃掉"
    L[304] = dict(kind="HOUSE", fog=0x2A1810, far=60, drain=0.1, exits=[
        S("use:cursed_pan_a", "level_158", f"{pan}暗麵包店裡的起司火腿火雞麵包（最安全的一種）", "Eat the cheese, ham and turkey pastry in the dark bakery (the safest one)"), S("use:cursed_pan_b", "level_18", f"{pan}暗麵包店裡的起司麵包", "Eat the plain cheese pastry in the dark bakery"),
        *[S("use:cursed_pan_c", f"level_{n}", f"{pan}沒有標籤的麵包，去哪裡全看運氣", "Eat the unlabelled pastry and hope", weight=k) for n, k in ((11, 3), (4, 3), (67, 1), (458, 1), (404, 1))],
        E("door", "level_11", "傳聞中的一扇門", "A door people only talk about", style="metal")])
    L[305] = dict(kind="FOREST", dtype="outdoor_night", fog=0x101214, far=46, sky=0x040406, grass=0x2A2E24, drain=0.35, exits=[
        S("near:hut_oven:4", "level_304", "小屋裡還溫著的烤爐，聞得到麵包香", "An oven still warm in one of the shacks; it smells of bread"), S("touch:vein_bark", "level_1", "黑藤整個鑽進樹皮裡的那種樹，用身體貼上去", "A tree whose black veins have grown into the bark; lean into it"), S("touch:vein_bark", "level_11", "黑藤整個鑽進樹皮裡的那種樹，用身體貼上去", "A tree whose black veins have grown into the bark; lean into it")])
    L[307] = dict(kind="LIMINAL", fog=0x24361E, far=80, water=0x4A8A3A, drain=0.2, exits=[S("in:strip_curtain", "back", "穿過最後一間展廳的塑膠門簾，回到進來的地方", "Through the plastic strip curtain in the last hall, back where you came from")])
    L[308] = dict(kind="DESERT", dtype="cycle", fog=0xE4C880, far=256, sky=0x88BCE0, grass=0x5AA83A, water=0x3AA0A8, drain=0.04, exits=[S("far:560", "level_169", "離開綠洲，一直往沙漠深處走", "Leave the oasis and keep walking into the desert")])
    L[309] = dict(kind="FOREST", dtype="gloom", fog=0x9AAAA8, far=70, sky=0x8A9A9C, grass=0x5A8A5A, drain=0.05, exits=[
        *[S("walk:path_plank:90", f"level_{n}", "一直走在木板路上，走得夠遠就會換地方", "Stay on the plank path long enough and it leads elsewhere", weight=k) for n, k in ((46, 4), (10, 3), (2, 2), (474, 1))],
        S("on:tree_nest", "level_39", "爬上掛著向上箭頭的那棵樹", "Climb the tree with the upward arrow")])
    L[310] = dict(kind="CITY", dtype="moon", fog=0xB08A3A, far=256, sky=0xA8823A, drain=0.12, exits=[E("noclip", "level_255", "碎磚堆裡踩起來不太穩的地方", "An unstable patch among the rubble"), S("on:manhole", "level_34", "路口的人孔蓋", "A manhole at a crossroads"), S("on:manhole", "level_76", "路口的人孔蓋", "A manhole at a crossroads")])
    L[311] = dict(kind="LIMINAL", fog=0x7A6C24, far=48, drain=0.02, exits=[S("touch:level311_sign,minecraft.red_concrete", "level_1", "全速衝進那塊大得離譜的標誌", "Run headlong into the absurdly large sign")])
    L[312] = dict(kind="HOSPITAL", dtype="lit", fog=0xD4DCDC, far=30, drain=0.08, exits=[E("door", "back", "從進來的那扇門回去", "Leave by the door you came in", style="metal")])
    L[313] = dict(kind="FIELD", dtype="cycle_fog", fog=0xE4ECE8, far=110, sky=0xE4ECE8, grass=0x5AA050, drain=0.03, exits=[*many("time:300-200", (474, 911), "待到昏倒為止", "Stay until you faint")])
    L[314] = dict(kind="DARK", fog=0x000000, far=16, drain=0.5, exits=[unknown])
    L[317] = dict(kind="INDUSTRIAL", fog=0x04060E, far=170, drain=0.06, exits=[*[E("door", f"level_{n}", "大廳的電梯，會停在任何一個有電梯的層級", "The lobby lift stops at any level that has a lift", style="elevator") for n in (1, 4, 5, 25)], S("touch:pentagram_mirror", "level_158", "洗手間裡畫著倒五芒星的鏡子", "The washroom mirror with an inverted pentagram")])
    L[320] = dict(kind="DESERT", dtype="sunset", fog=0xE4C8A0, far=230, sky=0x7AACD8, water=0x2A7A9A, drain=0.05, exits=[S("far:300", "level_11", "背對大門一直走，直到看不見樂園", "Walk away from the gate until the park is out of sight")])
    L[321] = dict(kind="SCHOOL", fog=0xC8B48A, far=60, drain=0.03, exits=[E("door", "level_184", "刻著麥穗和鎚子的門", "A door carved with a wheat sheaf and a hammer", style="wooden"), S("touch:art_easel", "level_57", "切進畫架上的風景", "Noclip into the landscape on an easel"), S("use:magnet_fridge", "level_6_1", "打開冰箱，裡面比外面大", "Open the fridge; it is bigger inside")])
    L[322] = dict(kind="LIMINAL", fog=0x0A0A14, far=60, drain=0.35, exits=[S("time:240-120", "level_109", "被閃到昏倒", "Pass out from the flashing"), *many("touch:led_green", (0, 1), "碰任何綠色的東西", "Touch anything green")])
    L[323] = dict(kind="OCEAN", dtype="cycle", fog=0xA8D4E4, far=256, sky=0x5AB0E4, grass=0x4AB03A, water=0x1AA0B4, drain=0.02, exits=[*many("far:480", (48, 422), "往外海一直航行", "Sail out into open sea"), S("storm", "level_711", "在海上被暴風雨追上", "Be caught at sea by the storm")])
    L[325] = dict(kind="CITY", dtype="gloom", fog=0xA09C90, far=200, sky=0x9A9A94, drain=0.1, exits=[E("door", "level_2", "鷹架大樓地下室的門", "The door in the basement of a scaffolded tower", style="metal", weight=6), E("door", "level_71", "鷹架大樓地下室的門（很少見）", "The same door, rarely", style="metal"),
        S("touch:icecream_truck", "level_9", "還在放音樂的冰淇淋車", "The ice cream truck that is still playing music"), S("touch:car_cabin", "level_69", "坐進路邊的廢車", "Get into an abandoned car")])
    L[326] = dict(kind="HOSPITAL", fog=0x141C16, far=44, drain=0.22, exits=[unknown])
    L[327] = dict(kind="HOUSE", dtype="lit", fog=0xD8D6CE, far=60, drain=0.06, exits=[*[S("touch:underbed", t, "爬進床底下", "Crawl under a bed") for t in ("back", "level_162")]])
    door = "跟房子連在一起的門"
    L[330] = dict(kind="FIELD", dtype="blank", fog=0x7AB8F0, far=190, sky=0x6CB2F0, drain=0.07, exits=[
        *[E("door", f"level_{n}", door + "，每一扇都通往固定的地方", "A door joined to a building; each always leads to the same place", style=s) for n, s in ((7, "blue"), (43, "blue"), (130, "wooden"), (173, "wooden"), (1, "white"), (9, "white"), (11, "metal"))],
        E("door", "anywhere", "獨自立在草地上的門", "A door standing alone on the grass", style="dark_wood")])
    L[333] = dict(kind="LIMINAL", dtype="blank", fog=0xECECEC, far=40, drain=0.1, exits=[S("time:420-120", "back", "待夠久就會被放回去", "Stay long enough and you are put back")])
    L[335] = dict(kind="FIELD", dtype="cycle_fog", fog=0xC8CCC8, far=70, sky=0xC8CCC8, grass=0x6A8A4A, drain=0.12, exits=[unknown])
    L[337] = dict(kind="HOTEL", fog=0xA88E48, far=40, drain=0.18, exits=[S("kneel:old_mattress", "level_45", "蹲在舊床墊邊，睡著為止", "Curl up by an old mattress until you fall asleep")])
    L[340] = dict(kind="FIELD", dtype="cycle", fog=0xB8C8D0, far=256, sky=0x7AAEDC, grass=0x5AA040, water=0x2A6A9A, drain=0.05, exits=[E("other", "unknown", "這個層級不存在，所以也沒有出口", "This level does not exist, and so has no exits")])
    L[343] = dict(kind="DESERT", dtype="gloom", fog=0x9C9C9A, far=256, sky=0xA4A4A2, drain=0.14, exits=[S("time:480-240", "back", "活下去。來過這裡的人都活著回去了", "Survive. Everyone who has been here came back alive")])
    L[345] = dict(kind="FOREST", dtype="outdoor_night", fog=0x1E2630, far=100, sky=0x0A0E16, grass=0x3A5A3A, drain=0.14, exits=[S("use:toy_engine", "level_148", "偷走猜重量攤位的獎品，被趕出樂園", "Steal the prize from the guess-your-weight stall and be thrown out")])
    L[350] = dict(kind="FIELD", dtype="gloom", fog=0xB0B0B0, far=210, sky=0xC4C4C4, grass=0xA0A0A0, water=0x606060, drain=0.1, exits=[S("use:old_computer", "level_4", "黑盒子屋裡還開著的電腦", "A computer still running in one of the black houses"), S("near:glow_waste:5", "level_174", "站在放射性物質旁邊", "Stand near the radioactive matter"),
        S("in:dark_nap", "level_133", "在完全黑暗的角落睡著", "Fall asleep in an absolutely dark corner"), S("touch:chalkboard_grey", "level_117", "學校裡的黑板", "The chalkboard in the school"), S("in:grey_quicksand", "unknown", "沉進流沙。紀錄上寫著 Level 4402", "Sink into the quicksand. The record says Level 4402")])
    L[352] = dict(kind="WAREHOUSE", dtype="lit", fog=0x9AA0A4, far=90, drain=0.16, exits=[S("touch:small_vent", "level_96", "擠進牆腳那個 38 × 29 公分的通風口", "Squeeze into the 38 × 29 cm vent by the floor")])
    L[353] = dict(kind="FIELD", dtype="sunset", fog=0xF0D0A0, far=110, sky=0x86B4DC, grass=0x5AA040, water=0x3AB4D0, drain=0, exits=[E("door", "level_167", "別墅的正門", "The front door of the villa", style="dark_wood"), S("use:villa_fence", "level_167", "翻過圍籬（規則不准）", "Climb the fence (against the rules)"), S("use:pool_ring", "level_119", "把泳圈帶走", "Walk off with a pool ring")])
    L[356] = dict(kind="LIMINAL", fog=0x8A8474, far=70, drain=0.1, exits=[unknown])
    L[357] = dict(kind="HOUSE", fog=0x0C1024, far=60, drain=0.02, exits=[E("door", "level_5", "走廊另一頭，回飯店的門", "The other end of the corridor: back to the hotel", style="dark_wood")])
    L[360] = dict(kind="CONCRETE", fog=0x2A2230, far=120, drain=0.2, exits=[*[E("door", f"level_{n}", "嵌在柱子之間的金屬門", "A metal door set between two columns", style="metal") for n in (5, 922, 95)]])
    L[363] = dict(kind="LIMINAL", fog=0x000000, far=30, drain=0.3, exits=[E("other", "unknown", "穿牆只會回到同一個房間。這次你沒辦法作弊", "Noclipping only brings you back to the same room. You cannot cheat this time")])
    L[365] = dict(kind="LIMINAL", fog=0xA8B0B4, far=36, drain=0.25, exits=[S("touch:faint_mirror", "level_1", "照不出你的那面鏡子", "The mirror that does not show you"), S("in:liquid_mirror", "level_725", "表面像水一樣的鏡子，穿過去", "Step through a mirror whose surface is liquid"), S("touch:copper_mirror", "level_148", "那面高高的銅鏡", "The tall bronze mirror"), S("touch:carnival_mirror", "level_345", "傳出嘉年華音樂的哈哈鏡", "The funhouse mirror with carnival music")])
    L[368] = dict(kind="HOUSE", fog=0x3A1808, far=60, drain=0.12, exits=[S("on:grass_window", "level_73", "屋頂塌掉的地方長出來的草地", "Grass where the roof has fallen in"), S("on:charred_step", "level_92", "燒焦的樓梯，走到最上面", "The top of a burnt staircase"), S("in:red_spotlight", "level_940", "站進紅色的聚光燈", "Stand in the red spotlight")])
    L[369] = dict(kind="POOL", dtype="lit", fog=0xF0DCB0, far=80, grass=0x6AB04A, drain=-0.08, exits=[S("in:soft_drape", "level_165", "穿過軟得像窗簾的牆", "Walk through the wall that is soft as a curtain"), S("in:vine_arch", "level_414", "藤蔓拱門", "The vine arch"), *many("in:dark_nap", (194, 260, 302), "全黑的死路", "The pitch-black dead end")])
    L[370] = dict(kind="HOTEL", fog=0x6A3A22, far=60, drain=0.05, exits=[
        S("touch:neon_door_grey", "level_11", "灰色的霓虹門", "The grey neon door"), S("touch:neon_door_black", "level_64", "黑色的霓虹門", "The black neon door"), S("touch:neon_door_white", "level_218", "白色的霓虹門", "The white neon door"), S("touch:neon_door_yellow", "level_410", "黃色的霓虹門", "The yellow neon door"),
        S("on:billiard_step", "level_54", "往上的樓梯", "The stairs up"), E("door", "level_215", "生鏽的鐵櫃", "The rusty cabinet", style="rusty"), S("touch:neon_cabinet", "level_808", "霓虹櫃子", "The neon cabinet"), E("door", "level_224", "嵌在牆上的商場玻璃門", "Shopping-mall doors set in the wall", style="glass"),
        S("touch:tree_window", "level_309", "看得到樹的窗", "The window with trees"), S("touch:suburb_window", "level_995", "看得到郊區的窗", "The window with a suburb"), *many("touch:island_bookcase", (423, 480), "房間中央的書櫃", "A bookcase standing in the middle of the room")])
    L[371] = dict(kind="OFFICE", dtype="lit", fog=0xB8D0E8, far=170, grass=0x6AB04A, drain=0.12, exits=[S("touch:skirting_vent", "level_96", "牆腳的通風口", "A vent in the skirting"), S("on:upper_step", "level_280", "往上一層的樓梯", "The stairs to the next floor"), *many("on:sky_grass", (149, 756), "走過鐵橋，踏上大洞中央的草島", "Cross the bridge to the grass island in the big hole"), S("fall", "level_371", "掉進地板的洞：穿過天空，又掉回來", "Fall through a hole in the floor: past the sky and back in again")])
    L[372] = dict(kind="DESERT", dtype="crescent", fog=0x0A0A10, far=220, sky=0x020206, grass=0x4A5A3A, drain=0.15, exits=[S("far:560", "level_124", "離開夢境，往白色沙漠一直走", "Leave the dream and keep walking into the white desert")])
    L[373] = dict(kind="FOREST", dtype="gloom", fog=0x8A98A2, far=64, sky=0x8A98A2, grass=0x5A6A4A, water=0x4A6070, drain=0.14, exits=[S("touch:jet_black_tree", "level_39", "漆黑的樹", "The jet-black tree"), S("swim", "level_230", "從渡船上跳進河裡", "Jump from the ferry into the river"), S("in:outhouse_pit", "level_118", "樹林深處的茅廁", "The outhouse deep in the woods")])
    L[374] = dict(kind="INDUSTRIAL", fog=0x26382C, far=120, grass=0x5AA84A, drain=0.05, exits=[S("in:train_open_door", "level_34", "走進開著的車門", "Step through the open train door"), E("door", "level_141", "藍色的維修門", "The blue maintenance door", style="blue"), E("door", "level_5", "紅鏽色的維修門", "The rust-red maintenance door", style="rusty"),
        S("in:thick_bush", "level_990", "茂密的灌木叢", "The dense bushes"), S("in:glow_vine_hole", "level_414", "長滿發光藤蔓的洞", "The hole full of glowing vines"), E("noclip", "level_182", "切出地板", "Noclip through the floor")])
    L[375] = dict(kind="FIELD", dtype="sky_day", fog=0xBCDCF0, far=256, sky=0x5AAAF0, grass=0x6ABA3A, drain=-0.1, exits=[E("door", "back", "用泥土和馬鈴薯當門框的門", "A door framed in mud and potatoes", style="wooden")])
    L[380] = dict(kind="FOREST", dtype="cycle", fog=0xA8B8B8, far=200, sky=0x8AB0CC, grass=0x4A7A3A, drain=0.08, exits=[E("door", "level_3", "過路者營地的變電所", "The substation at the road-crossers' camp", style="metal")])
    L[381] = dict(kind="CONCRETE", fog=0x2A1C12, far=44, drain=0.02, exits=[E("door", "level_5", "走廊盡頭的木門", "The wooden door at the end of a corridor", style="wooden")])
    L[386] = dict(kind="CITY", dtype="outdoor_night", fog=0x141420, far=90, sky=0x080810, drain=0.12, exits=[E("door", "level_387", "掛著雕刻木牌的門", "A door with a carved wooden sign", style="wooden"), E("door", "level_9", "掛著雕刻木牌的門", "A door with a carved wooden sign", style="dark_wood")])
    L[387] = dict(kind="CITY", dtype="cycle_fog", fog=0xC4CCD0, far=90, sky=0xC4CCD0, grass=0x6A7A5A, drain=0.08, exits=[E("noclip", "level_388", "切進公寓的牆", "Noclip into a wall of the apartment block"), S("touch:bright_locked_door", "level_13", "某一間套房的門（很少成功）", "The door of a certain suite (rarely works)"), E("door", "level_15", "地下室裡積了灰、卻新得不像話的門", "A dusty but oddly futuristic door in the basement", style="metal"),
        S("kneel:sleepy_road", "level_80", "在馬路中央睡著", "Fall asleep in the middle of the road"), S("in:fog_wall", "anywhere", "走進霧牆。沒有人回來說過那邊是哪裡", "Walk into the wall of fog. Nobody has come back to say where it goes")])
    L[388] = dict(kind="FOREST", dtype="dusk", fog=0x8A3A22, far=200, sky=0xC46A2A, grass=0x8A3A2A, drain=0.1, exits=[S("far:620", "level_309", "一直往楓林深處走", "Keep walking into the maples"), E("door", "level_4", "白色大盒子裡的門", "The door inside the big white box", style="white")])
    L[389] = dict(kind="MALL", fog=0x141216, far=120, drain=0.08, exits=[unknown])
    L[395] = dict(kind="HOTEL", fog=0x1A0A08, far=30, drain=0.35, exits=[S("touch:yellow_bed_gap", "level_6", "粉紅色房間裡，躲到黃色的床底下", "In the pink room, hide under the yellow bed")])
    L[398] = dict(kind="FOREST", dtype="cycle", fog=0xC4D4D8, far=256, sky=0x7AB4E4, grass=0x6AB04A, drain=-0.08, exits=[unknown])
    L[400] = dict(kind="WAREHOUSE", fog=0x14182A, far=230, drain=0.12, exits=[S("in:glitch_wall", "anywhere", "切進故障的牆", "Noclip into the glitching wall"), S("use:brain_terminal", "anywhere", "打開金字塔裡的電腦，找到你自己的檔案", "Open the computers in the pyramid and find your own file")])
    return L
