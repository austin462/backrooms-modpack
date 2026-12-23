"""Level 201–300 的設定：照 wikidot 層級頁一條一條寫。格式同 levels_101_200.py。"""


def build(E, S):
    L = {}

    def many(ns, zh, en, style=None, how="door"):
        return [E(how, f"level_{n}", zh, en, **({"style": style} if style else {})) for n in ns]

    unknown = E("other", "unknown", "沒有任何出口的紀錄", "No exits on record")

    L[201] = dict(kind="DESERT", dtype="sunset", fog=0xE080B0, far=250, sky=0x7A3AB0, grass=0xB08A60, water=0x4A3AB0, drain=0, exits=[
        S("touch:static_tv", "anywhere", "在城市裡找到電視櫃，切進顯示著目的地的頻道", "Find a TV cabinet in the city and noclip into the channel you want"),
        S("touch:arcade_blue", "level_25", "切入一台街機", "Noclip into an arcade cabinet"), S("touch:arcade_red", "level_40", "切入一台街機", "Noclip into an arcade cabinet")])
    L[202] = dict(kind="SCHOOL", fog=0x8A908C, far=20, drain=0.12, exits=[
        *[S("touch:chalk_frame", f"level_{n}", "切進木框圍起來的黑板，掉到另一個有黑板的層級", "Noclip into a chalkboard inside a wooden frame: another level with chalkboards") for n in (117, 321)]])
    L[203] = dict(kind="DESERT", dtype="sky_day", fog=0xC8D4DC, far=256, sky=0x2A6AC0, drain=0.2, exits=[unknown])
    L[204] = dict(kind="FOREST", dtype="cycle", fog=0xCCDCC8, far=190, sky=0x8AC0DC, grass=0x3E9A34, water=0x4A7A5A, drain=0.05, exits=[
        S("touch:minecraft.packed_ice", "level_129", "切入湖上的冰山", "Noclip into the iceberg on the lake"),
        S("touch:mercury", "level_75", "切進洞穴裡那灘液體鎵", "Noclip into the pool of liquid gallium in a hot cave"),
        S("far:900", "level_40", "走到叢林慢慢變回遊戲畫面為止", "Walk until the jungle turns back into the game")])
    L[205] = dict(kind="FOREST", dtype="outdoor_night", fog=0x2A1C10, far=70, sky=0x3A2412, grass=0x3A4A2A, drain=0.18, exits=[
        S("near:electric_box:20", "back", "剪斷燈柱和電箱之間的電線，被慢慢拉向那盞燈", "Cut the wire between the lamp post and its box, and be drawn slowly into the light"),
        S("touch:bone_well", "level_206", "鐵絲網圍牆附近的那口井", "The well near the wire fence")])
    L[206] = dict(kind="CAVE", fog=0x1C1812, far=60, water=0x2A3A5A, drain=0.16, exits=[
        S("touch:bone_well", "level_205", "十字路口左邊的那口井", "The well to the left of the crossroads"),
        S("swim:0-60", "unknown", "被水淹沒的房間裡還有另一口井，沒人知道通往哪裡", "Another well, in the flooded room; nobody knows where it leads")])
    L[207] = dict(kind="FIELD", dtype="cycle", fog=0xB8B4A8, far=200, sky=0x8AA0B4, grass=0x8A9A4A, drain=0.08, exits=[
        E("door", "level_11", "走出五十英里，進到「紐約」的建築廢墟裡", "Fifty miles on, enter a ruined building in \"New York\"", style="metal"),
        E("door", "level_9", "一棟在夜裡還保持完好的房子", "A house that is still intact at night", style="wooden"), E("door", "level_990", "一棟雜草叢生的建築", "A building swallowed by weeds", style="rusty")])
    L[208] = dict(kind="CITY", dtype="cycle", fog=0xB8C0C8, far=240, sky=0x8AB0D4, drain=0.05, exits=[
        *many((225, 365), "電梯門", "Lift doors", "elevator"), *many((432, 853), "木門", "A wooden door", "wooden"), *many((35,), "多層停車場的門", "The door in the car park", "metal"),
        *many((71, 175), "巨大的空房間", "A huge empty room", "glass"), *many((145,), "狹窄的隔間", "Cramped partitions", "white"), *many((233, 37), "被水淹沒的房間", "A flooded room", "blue"),
        *many((70, 102), "凌亂的房間", "A cluttered room", "rusty"), *many((369, 374), "雜草叢生的房間", "An overgrown room", "dark_wood")])
    L[209] = dict(kind="CITY", dtype="outdoor_night", fog=0x3A424A, far=70, sky=0x141A24, drain=0.03, exits=[
        S("on:manhole", "level_34", "街角盡頭的檢查井", "The manhole at the end of the street"), E("door", "level_20", "儲藏區架子頂上的通風管", "The vent above the storeroom shelves", style="vent"),
        S("walk:anti_slip:12", "level_69", "霧散開時，跟著路上的防滑標誌走", "When the fog lifts, follow the anti-slip marks")])
    L[210] = dict(kind="HOUSE", dtype="moon", fog=0x080A10, far=200, sky=0x05070C, grass=0x4A7A3A, water=0x3A9AC0, drain=0, exits=[
        S("time:360-90", "anywhere", "等。待滿六小時（遊戲裡是六分鐘）就會睡著，醒來已經在別的地方", "Wait. After six hours (six minutes in game) you fall asleep and wake elsewhere"),
        S("near:dinner_table:150", "level_0", "和「我們」吃晚餐時，讓「我們」不高興兩次", "Offend \"us\" twice over dinner"), S("touch:minecraft.barrier", "level_11", "（危險）弄壞外圍那道看不見的屏障", "(Dangerous) Break the invisible barrier around the place")])
    L[211] = dict(kind="CAVE", dtype="cycle", fog=0x6A5A5E, far=150, sky=0x90A4B0, grass=0x5A8A3A, water=0x3A6A8A, drain=0.1, exits=[
        S("walk:minecraft.sand:60", "level_62", "繞著島的海灘走", "Walk around the island's beach"), S("walk:minecraft.podzol:90", "level_10", "探索洞穴外面的森林", "Explore the forest outside the caves")])
    L[212] = dict(kind="CONCRETE", dtype="gloom", fog=0x5A5C60, far=140, sky=0x7A8088, drain=0.12, exits=[
        S("near:plane_floor:20", "anywhere", "坐上一架飛機，等它起飛", "Board a plane and wait for take-off"), E("door", "level_11", "航廈的門（Wiki：Level 11.3，還沒做）", "A terminal door (wiki: Level 11.3, not built yet)", style="white"),
        S("fall", "anywhere", "從停機坪外的懸崖跳進藍色通道", "Jump off the cliff past the apron, into the Blue Channel")])
    L[213] = dict(kind="MALL", dtype="lit", fog=0x6A5A3A, far=60, drain=0, exits=[
        E("door", "anywhere", "來時的那扇門，通往樞紐（樞紐還沒做，先隨機）", "The door you came in by: the Hub (not built yet, so a random level)", style="glass"), E("door", "level_11", "同一扇門，偶爾會走進 Level 11", "The same door, now and then: Level 11", style="glass")])
    L[214] = dict(kind="FIELD", dtype="dusk", fog=0xD8C890, far=250, sky=0xB0B890, grass=0x5A8A3A, drain=0, exits=[
        *many((369, 165, 10, 84), "走進來時的那扇花園大門", "The garden gate you came in by", "metal"), S("fall", "level_371", "從花園邊緣跳進天空盒", "Jump off the edge into the skybox")])
    L[215] = dict(kind="CITY", dtype="gloom", fog=0xB4B8BC, far=80, sky=0xB4B8BC, grass=0x6A7A5A, water=0x4A5A60, drain=0.1, exits=[
        *many((9, 11), "離開「多快好省」雜貨店", "Leave the grocery store", "white"), *many((1, 52), "沒有名字的房子", "An unnamed house", "wooden"), *many((109,), "沒有名字的房子", "An unnamed house", "dark_wood"),
        *many((167,), "港畔球場的大門", "The gate of the ball park", "metal"), *many((974,), "港畔酒店的房間", "A room of the Harbourview Hotel", "elevator"), *many((13,), "港畔酒店的房間", "A room of the Harbourview Hotel", "stairwell"),
        S("swim:0-60", "level_100", "（傳言）跳進港口的水裡", "(Rumour) Jump into the harbour")])
    L[216] = dict(kind="LIBRARY", dtype="dusk", fog=0x8A6238, far=150, sky=0xE09050, drain=0, exits=[
        *many((222, 226, 11, 1), "大堂的雙開門，櫃檯人員可以切換通往哪裡", "The double doors in the lobby; the desk decides where they lead", "dark_wood")])
    L[217] = dict(kind="INDUSTRIAL", dtype="moon", fog=0x04060C, far=250, sky=0x02030A, drain=0.12, exits=[
        E("door", "level_78", "走進太空站的另一個艙段", "Step into another section of the station", style="metal"), S("time:180-300", "anywhere", "時空異常：待久了，會突然被丟到別的層級", "A space-time anomaly may throw you out if you stay long enough"),
        S("fall", "unknown", "掉向行星。沒有人知道怎麼降落", "Fall towards the planet. Nobody knows how to land")])
    L[218] = dict(kind="CONCRETE", dtype="cycle", fog=0x4A4C44, far=120, sky=0x90A0A0, grass=0x4A8A34, drain=0.14, exits=[
        S("walk:minecraft.grass_block:60", "level_990", "走進地面上的森林", "Walk into the forest on the surface"), S("time:420-300", "level_215", "在這裡失蹤的人，通常會出現在 Level 215", "Those who go missing here usually turn up in Level 215")])
    L[219] = dict(kind="SCHOOL", dtype="gloom", fog=0x9AA0A4, far=70, sky=0x9AA0A4, grass=0x6A8A4A, drain=0.14, exits=[unknown])
    L[220] = dict(kind="CAVE", fog=0x181008, far=50, drain=0.16, exits=[S("on:dirt_hatch", "anywhere", "地上的活板門，每一扇都通往不同的地方", "A trapdoor in the floor; each one leads somewhere else")])
    L[221] = dict(kind="SCHOOL", dtype="gloom", fog=0xD8DCE0, far=150, sky=0xE4E8EC, grass=0x7ABA6A, drain=0.04, exits=[
        S("fall", "level_101", "靠近虛空的任何地方切出", "Noclip anywhere near the Void"), E("door", "level_994", "刻著「存在」的鐵門", "An iron door carved with the word \"Existence\"", style="metal")])
    L[222] = dict(kind="LIBRARY", dtype="lit", fog=0xC8CCCC, far=130, drain=0, exits=[S("touch:museum_map", "anywhere", "攤開李奧的傳單，用手指碰地圖", "Open Leo's leaflet and touch the map")])
    L[223] = dict(kind="POOL", dtype="cycle_fog", fog=0x9AD8C0, far=200, sky=0x7AC8B0, drain=0.12, exits=[S("fall", "anywhere", "穿過凝膠，從方塊底部掉出去", "Get through the gel and fall out of the bottom of the cube")])
    L[224] = dict(kind="MALL", dtype="cycle", fog=0xA0B0A8, far=130, sky=0x9AC0D8, drain=0.02, exits=[
        E("door", "anywhere", "停在樓層之間的電梯", "The lift: any floor it has ever contained", style="elevator"), *many((35, 102), "購物中心的前門", "The front doors of the mall", "glass")])
    L[225] = dict(kind="HOSPITAL", dtype="lit", fog=0xF0F2F4, far=90, drain=0.06, exits=[
        E("door", "level_4", "跟著「出口」標誌走，貼著綠色寬標籤的門", "Follow the EXIT signs to the door with a wide green label", style="stairwell"), E("door", "level_60", "第七次循環才會出現的米色門", "A beige door that only shows up in the seventh cycle", style="white"),
        S("time:900-300", "unknown", "待超過十五分鐘，它會「治好」你", "Stay more than fifteen minutes and it will \"cure\" you"), E("door", "back", "你進來的那扇門", "The door you came in by", style="metal")])
    L[226] = dict(kind="CITY", dtype="moon", fog=0x6A6460, far=230, sky=0x201C1A, drain=0.02, exits=[E("door", "anywhere", "位點之間的門戶，會自己換位置", "A portal between loci; they keep moving", style="metal")])
    L[227] = dict(kind="FOREST", dtype="gloom", fog=0x9AAAA0, far=130, sky=0xB8C4C0, grass=0x3A7A3A, drain=0.08, exits=[S("time:240-240", "anywhere", "待上一天到一年，會突然被切到別的層級", "After a day to a year, you suddenly noclip somewhere else")])
    L[228] = dict(kind="MALL", dtype="lit", fog=0x203A3A, far=70, drain=0, exits=[
        S("touch:marked_mirror_11", "level_11", "標著 11 的鏡子，又快又安全", "The mirror marked 11: quick and safe"), S("touch:marked_mirror_196", "level_196", "標著 196 的鏡子，去補給", "The mirror marked 196: for supplies")])
    L[229] = dict(kind="DESERT", dtype="sky_day", fog=0xE8CC94, far=240, sky=0x4A98D0, drain=0.1, exits=[E("door", "level_9", "任意房屋裡的深色門", "A dark door inside any house", style="dark_wood")])
    L[230] = dict(kind="CITY", dtype="outdoor_night", fog=0x1A1E24, far=90, sky=0x0C1016, water=0x1A2A30, drain=0.06, exits=[
        E("door", "level_8", "寫著「鹹味 Sal 的洞穴探險」的門", "The door reading \"Salty Sal's Spelunking\"", style="blue"), E("door", "level_90", "寫著「生鏽 Rick 的房間改造」的門", "The door reading \"Rusty Rick's Room Renovations\"", style="rusty")])
    L[231] = dict(kind="CITY", dtype="cycle", fog=0xD0C8B8, far=240, sky=0xA8B8C4, drain=0.05, exits=[unknown])
    L[232] = dict(kind="LIBRARY", dtype="lit", fog=0x3A2814, far=60, drain=0.08, exits=[E("door", "level_5", "走進那條什麼都沒賣的走廊，盡頭的保險庫", "The vault at the end of the one aisle with nothing on its shelves", style="metal")])
    L[233] = dict(kind="POOL", dtype="lit", fog=0x8AB8A0, far=100, water=0x2A9A78, drain=-0.05, exits=[E("door", "anywhere", "接待櫃檯後面，一扇「化掉」了的門", "A half-melted door behind the front desk", style="white")])
    L[234] = dict(kind="FOREST", dtype="outdoor_night", fog=0x3A4238, far=80, sky=0x1A2018, grass=0x4A5A34, water=0x3A4A3A, drain=0.2, exits=[
        S("touch:green_portal", "anywhere", "趁綠光亮著時穿過傳送門，由「庇護所」的人帶往其他層級", "Get through the portal while it glows green; the people of Sanctuary guide you on"),
        S("on:knot_ladder", "level_710", "從長繩梯爬下去", "Climb down the long rope ladder"), S("walk:knot_bridge:2", "level_414", "走過濃霧裡的繩橋", "Cross the rope bridge through the fog"), S("on:knot_ferry", "level_422", "拉著繩結渡口過水面", "Pull yourself across on the rope ferry")])
    L[235] = dict(kind="MALL", dtype="lit", fog=0x4A5A3A, far=100, drain=0.1, exits=[
        S("walk:bare_trampoline:3", "level_34", "在一張沒有彈簧的蹦床上跳", "Jump on a trampoline with no springs"), S("touch:vending_machine_old", "level_6", "切入一台自動販賣機（Wiki：Level 6.1，還沒做）", "Noclip into a vending machine (wiki: Level 6.1, not built yet)"), E("door", "level_236", "出口門", "An exit door", style="metal")])
    L[237] = dict(kind="DESERT", dtype="sky_day", fog=0xD8B090, far=250, sky=0x2A62B8, drain=0.12, exits=[S("sit:seat_green:25", "anywhere", "趁司機還看得見你，搭上列車", "Board the train while the driver can still see you")])
    L[239] = dict(kind="DARK", fog=0x080204, far=40, drain=0.2, exits=[E("other", "unknown", "到處都是「出口」標誌，沒有一個是真的", "EXIT signs everywhere, and none of them is real")])
    L[240] = dict(kind="FOREST", dtype="cycle", fog=0xB8D0C8, far=170, sky=0x8AC0E0, grass=0x5AAA3A, water=0x2A6A8A, drain=-0.05, exits=[E("door", "back", "刻著火柴人的純白色門（Wiki 只寫了它是入口）", "The pure white door carved with stick figures (the wiki only names it as the way in)", style="white")])
    L[241] = dict(kind="HOSPITAL", dtype="cycle", fog=0xC8D0C8, far=110, sky=0x9AC8E0, grass=0x5A9A3A, drain=-0.05, exits=[
        *many((726, 1), "領養中心門廳裡標著「出口」的門", "The door marked EXIT in the lobby", "glass"), S("time:720-60", "back", "待滿十二小時（遊戲裡十二分鐘）會被送回原來的層級", "After twelve hours (twelve minutes in game) you are put back where you came from")])
    L[242] = dict(kind="CAVE", dtype="gloom", fog=0x3A0A14, far=130, sky=0x5A0C18, drain=0.3, exits=[E("door", "anywhere", "藏在城堡某處的出口", "An exit hidden somewhere in the castle", style="metal")])
    L[243] = dict(kind="DARK", fog=0x000000, far=60, drain=0.2, exits=[unknown])
    L[244] = dict(kind="LIBRARY", dtype="lit", fog=0xC8C4BC, far=110, drain=0.05, exits=[
        E("door", "anywhere", "「空無間」裡的出口，會帶你去想去的地方", "The exit in an empty room takes you where you want to go", style="white"), S("time:180-240", "back", "由這層決定你值不值得離開", "The level decides whether you deserve to leave")])
    L[245] = dict(kind="OCEAN", dtype="gloom", fog=0x6A7880, far=200, sky=0x7A8890, water=0x1A3A4A, drain=0.12, exits=[E("other", "unknown", "2002 年之後沒有已知的出口；最大的閾界只有兩毫米寬", "No known exit since 2002; the largest threshold is two millimetres wide")])
    L[246] = dict(kind="FIELD", dtype="cycle", fog=0xC8D890, far=250, sky=0xA8D850, grass=0x5AA030, water=0x1A2A4A, drain=0.08, exits=[S("near:henge_stone:20", "anywhere", "在夜裡從外圈的巨石柱切出", "Noclip out of the outer ring of standing stones at night")])
    L[247] = dict(kind="FOREST", dtype="cycle", fog=0x5A7A4A, far=80, sky=0x8AA87A, grass=0x3A8A2A, drain=0.1, exits=[
        E("door", "level_11", "建築裡一扇格格不入的現代門", "A modern door that does not belong in the building", style="glass"), *many((901, 159), "建築裡一扇沉重而損壞的鋼鐵門", "A heavy broken steel door", "metal"), *[S("touch:tree_hollow", f"level_{n}", "鑽進樹洞", "Climb into a tree hollow") for n in (14, 797)]])
    L[248] = dict(kind="HOTEL", dtype="lit", fog=0x6A6458, far=70, drain=0.12, exits=[E("door", "level_5", "走廊裡某一扇可以切出的門", "One of the doors can be noclipped through", style="dark_wood"), E("door", "level_0", "電梯裡沒有標數字的按鈕", "The unnumbered button in the lift", style="elevator")])
    L[249] = dict(kind="FIELD", dtype="gloom", fog=0x7A8084, far=100, sky=0x7A8084, grass=0x5A6A4A, drain=0.05, exits=[S("late:shed_floor:180", "back", "等下葬結束，再回到棚屋裡", "Once the burial is over, go back into the shed")])
    L[250] = dict(kind="FIELD", dtype="outdoor_night", fog=0x141C30, far=250, sky=0x0A1024, grass=0x4A7A4A, water=0x1A2A4A, drain=-0.1, exits=[S("leap", "back", "抬頭看著雙星，往上跳", "Look up at the twin stars and jump")])
    L[251] = dict(kind="POOL", dtype="lit", fog=0x141014, far=50, water=0x3A4A34, drain=0.18, exits=[
        E("door", "level_890", "有機率出現在門廳的出口門", "The exit door that sometimes appears in a foyer", style="metal"), S("touch:vine_pillar", "level_58", "觸摸一根跟植株相似的支柱", "Touch a pillar that looks like a plant"), E("noclip", "level_33", "從地面切出", "Noclip through the floor")])
    L[252] = dict(kind="LIBRARY", dtype="outdoor_night", fog=0x0C0E1C, far=220, sky=0x05060E, drain=0.2, exits=[E("other", "unknown", "離開過的人都解釋不了自己是怎麼出去的", "Nobody who left can explain how they did it")])
    L[253] = dict(kind="MALL", fog=0x2A2420, far=50, drain=0.2, exits=[
        S("touch:till", "level_3", "在「路邊小店」的櫃檯拿走大筆錢", "Take the money from the till in the Roadside Shop"), E("door", "level_11", "逃出「兒童天地」", "Escape Children's World", style="blue")])
    L[255] = dict(kind="INDUSTRIAL", dtype="gloom", fog=0x5A5450, far=110, sky=0x6A625C, drain=0.15, exits=[
        S("touch:truck_door", "level_238", "鑽進停在空地上的卡車", "Climb into a parked truck"), *many((2, 3), "進入工廠裡的房間", "Enter a room inside the factory", "metal")])
    L[256] = dict(kind="LIMINAL", fog=0x05050C, far=60, drain=0.25, exits=[E("other", "unknown", "「肯定有出口之類的東西」", "\"There must be an exit or something\"")])
    L[257] = dict(kind="FIELD", dtype="gloom", fog=0x9AA89E, far=180, sky=0x8A9A90, grass=0x6A7A5A, drain=0.12, exits=[unknown])
    L[258] = dict(kind="DARK", fog=0x1A0204, far=20, drain=0.35, exits=[E("other", "unknown", "天花板上寫著「出口」的洞，沒有人從那裡出去過", "The hole marked EXIT in the ceiling; nobody has left through it")])
    L[259] = dict(kind="CAVE", fog=0x3A1014, far=60, drain=0.2, exits=[S("time:240-120", "back", "器官置換結束後，在睡著的地方醒來", "Once your organs have been replaced, you wake where you fell asleep")])
    L[260] = dict(kind="SNOW", dtype="outdoor_night", fog=0x0C2A1E, far=240, sky=0x04140E, drain=-0.05, exits=[S("low:80", "level_93", "從高原邊緣跳下去", "Jump off the edge of the plateau")])
    L[261] = dict(kind="OCEAN", dtype="sunset", fog=0xC88A50, far=230, sky=0x8A5A3A, water=0x1A4A5A, drain=0.05, exits=[unknown])
    L[262] = dict(kind="DARK", dtype="moon", fog=0x02030C, far=170, sky=0x01020A, drain=0.1, exits=[
        S("late:concept_punish:25", "level_52", "在「懲罰」的概念裡睡著", "Fall asleep in the concept of Punishment"), S("late:concept_privacy:25", "level_12", "在「隱私」的概念裡睡著", "Fall asleep in the concept of Privacy"),
        S("late:concept_space:25", "level_78", "在「空間」的概念裡睡著", "Fall asleep in the concept of Space"), S("late:concept_peace:25", "level_63", "在「和平」的概念裡睡著", "Fall asleep in the concept of Peace")])
    L[263] = dict(kind="HOTEL", dtype="lit", fog=0x5A1454, far=150, drain=-0.05, exits=[S("touch:static_door", "back", "轉身，走進雜訊構成的門", "Turn around and walk through the door of static")])
    L[264] = dict(kind="MALL", fog=0x0A0406, far=45, drain=0.25, exits=[E("door", "back", "搭你來時的那部電梯", "The lift that brought you here", style="elevator"), E("door", "back", "電梯不開門時，門衛室", "The guard room, if the lift will not open", style="metal")])
    L[265] = dict(kind="FOREST", dtype="outdoor_night", fog=0x141C2C, far=150, sky=0x0A1426, grass=0x3A5A3A, drain=0.12, exits=[E("other", "unknown", "不管往哪走，前面都還是同一個村子", "Whichever way you walk, the same village is ahead")])
    L[266] = dict(kind="FOREST", dtype="gloom", fog=0x9AA0A0, far=100, sky=0xA0A6A6, drain=0.18, exits=[
        E("door", "level_11", "向下的電梯，從一棟公寓裡出來", "A lift going down, out into an apartment block", style="elevator"), S("touch:dirty_mirror", "level_148", "從層級中心附近不潔的壁鏡切出", "Noclip through the unclean mirror near the centre")])
    L[267] = dict(kind="FIELD", dtype="cycle", fog=0xB8CCD4, far=220, sky=0x7AB4DC, grass=0x4AA83A, water=0x2A7AB4, drain=-0.1, exits=[unknown])
    L[268] = dict(kind="LIMINAL", dtype="lit", fog=0x4A360C, far=45, drain=0.08, exits=[E("other", "unknown", "沒有人進去過，所以也沒有人出來過", "Nobody has ever got in, so nobody has ever come out")])
    L[269] = dict(kind="FOREST", dtype="moon", fog=0x1C222C, far=110, sky=0x0C1018, grass=0x4A5A4A, drain=0.12, exits=[S("far:170", "anywhere", "穿過樹林；它通往大多數的其他層級", "Walk through the woods; they lead to most other levels")])
    L[270] = dict(kind="DESERT", dtype="dusk", fog=0x7A0C0C, far=240, sky=0x5A0808, water=0xA01010, drain=0.15, exits=[S("near:steel_breach:12", "anywhere", "河底的鋼鐵缺口：在電腦前解開密碼（待十二秒）", "The steel breach under a river: solve its cipher (stay twelve seconds)")])
    L[273] = dict(kind="CAVE", fog=0x040404, far=36, water=0x2A2E2A, drain=0.2, exits=[
        S("swim", "level_7", "跳進水坑", "Jump into a puddle"), S("touch:mine_key_a", "level_850", "照編號路線找到層級密鑰", "Follow the numbered route to a Level Key"), S("touch:mine_key_b", "level_159", "危險路線上的層級密鑰", "The Level Key on the dangerous route")])
    L[275] = dict(kind="LIMINAL", dtype="lit", fog=0x4A4A44, far=70, drain=0.1, exits=[S("time:180-180", "anywhere", "過了一段說不準的時間，你會穿過電梯的地板", "After an uncertain time you fall through the lift floor")])
    L[276] = dict(kind="CAVE", fog=0x5A1406, far=130, drain=0.35, exits=[E("other", "unknown", "主要入口自 1980 年起封閉；那三個出來的人是守衛救出去的", "The main entrance has been sealed since 1980; the three who left were pulled out by the guards")])
    L[277] = dict(kind="INDUSTRIAL", fog=0x4A4430, far=110, drain=0.18, exits=[E("other", "unknown", "刻意去找的出口全部失效", "Every exit you look for on purpose fails")])
    L[278] = dict(kind="LIMINAL", fog=0x4A2E16, far=90, drain=0.3, exits=[S("time:180-120", "back", "經受過這裡的效應之後，你會回到出事前的地方", "Once it has had its effect on you, you are put back where you were")])
    L[279] = dict(kind="LIBRARY", dtype="lit", fog=0x20362C, far=110, drain=0.22, exits=[E("door", "level_57", "綠色「出口」標誌下面的門", "The doors under the green EXIT signs", style="metal")])
    L[280] = dict(kind="CONCRETE", dtype="gloom", fog=0x3A3E44, far=90, sky=0x42464C, drain=0.2, exits=[S("in:cave_mouth", "level_8", "底部平台前哨旁邊的小山洞", "The little cave by the outpost on the lower platform")])
    L[281] = dict(kind="FIELD", dtype="gloom", fog=0x8A8A84, far=210, sky=0x9A9A94, grass=0x7A7A66, drain=0.08, exits=[S("touch:mesh_fence", "level_205", "翻過包圍麥田的鋼絲網柵欄", "Climb the wire mesh fence around the fields")])
    L[282] = dict(kind="CONCRETE", fog=0x0A1218, far=110, water=0x0C2A3A, drain=0.18, exits=[S("swim:0-28", "level_711", "在水流深處切出", "Noclip out deep in the current"), S("swim:0-28", "level_182", "在水流深處切出，掉進一條河裡", "Noclip out deep in the current, into a river")])
    L[283] = dict(kind="MALL", dtype="lit", fog=0x6A5A6A, far=120, drain=0.12, exits=[
        S("in:fun_door", "level_26", "休息區那扇寫著 FUN! 的門 =)", "The doors marked FUN! in the rest area =)"), E("door", "level_0", "堡壘裡一扇散發霉味的木門", "A musty, undecorated wooden door in the fortress", style="wooden"),
        S("touch:worried_clown", "level_57", "挪動那幅憂慮小丑的畫", "Move the portrait of the worried clown"), S("in:cave_mouth", "level_8", "在管道裡一直爬，直到四周變成岩洞", "Crawl through the tubes until they turn to jagged rock"),
        S("low:15", "level_4", "沉到海洋球池底下", "Sink to the bottom of the ball pit"), E("noclip", "level_1", "從休息區的地板直接切出", "Noclip through the rest area floor")])
    L[284] = dict(kind="CITY", dtype="outdoor_night", fog=0x1A1C34, far=230, sky=0x10122A, water=0x1A2A4A, drain=-0.05, exits=[S("time:300-180", "back", "在這裡安睡一夜，醒來就回到之前的層級", "Sleep the night through here and wake in the level before")])
    L[285] = dict(kind="DESERT", dtype="gloom", fog=0x2A2434, far=200, sky=0x342C40, drain=0.15, exits=[E("other", "unknown", "「現在，窗簾被拉上了。讓我們從裂谷中離去。」", "\"Now the curtains are drawn. Let us leave the Rift.\"")])
    L[287] = dict(kind="HOTEL", dtype="lit", fog=0x8A8A8A, far=110, drain=0.15, exits=[*[S("touch:black_door", f"level_{n}", "任選一扇黑色的門", "Pick any black door") for n in (289, 0, 484, 2)]])
    L[288] = dict(kind="OCEAN", dtype="gloom", fog=0x04060C, far=170, sky=0x020308, grass=0x2A4A34, water=0x0A1826, drain=-0.05, exits=[unknown])
    L[289] = dict(kind="POOL", fog=0x10140E, far=36, water=0x3A4A2E, drain=0.28, exits=[E("other", "unknown", "該條目已被清除", "This entry has been purged")])
    L[290] = dict(kind="MALL", fog=0x1C080C, far=110, drain=0.08, exits=[E("door", "level_74", "紅色的門", "A red door", style="rusty"), S("touch:cinema_screen", "level_104", "銀幕正在播放跟 Level 104 有關的電影時，穿過銀幕", "Step through the screen while it shows a film about Level 104"), E("door", "level_142", "放映廳裡的一扇門", "A door in one of the screening rooms", style="dark_wood")])
    L[291] = dict(kind="OCEAN", dtype="cycle", fog=0xA8B8C4, far=250, sky=0x8AB4D4, water=0x1A4A62, drain=0.1, exits=[S("touch:ship_hatch", "level_17", "甲板地上的艙門", "A hatch in the deck"), S("touch:corrugated_rust", "level_37", "切入一個打不開的貨櫃", "Noclip into a container that will not open"), S("touch:confetti_container", "level_26", "切入貼滿彩紙屑的貨櫃 =)", "Noclip into the container covered in confetti =)")])
    L[294] = dict(kind="CITY", dtype="dusk", fog=0x6A5A4A, far=230, sky=0x7A5A50, drain=0.12, exits=[E("door", "level_68", "拿一張傳單，從正門離開劇院", "Take a flyer and leave by the front door", style="glass"), S("touch:art_city", "level_11", "穿過畫著大型城市的油畫", "Step through the painting of a great city"), E("noclip", "level_74", "切出觀眾席最下層的地板", "Noclip through the floor of the lowest seats"), E("noclip", "level_1", "切出主廳的牆面", "Noclip through the wall of the main hall"), E("noclip", "level_4", "切出主廳的牆面", "Noclip through the wall of the main hall")])
    L[295] = dict(kind="FOREST", dtype="gloom", fog=0x2A6AB4, far=110, sky=0x3A7AC4, grass=0x4A6A7A, water=0x1A4A9A, drain=0.2, exits=[E("door", "anywhere", "嵌在樹幹裡的門", "A door set into a tree trunk", style="wooden")])
    L[296] = dict(kind="DESERT", dtype="moon", fog=0x04040C, far=256, sky=0x020208, drain=0.08, exits=[S("time:300-180", "back", "陷入昏迷，然後醒來", "Fall into a coma, then wake up")])
    L[298] = dict(kind="SNOW", dtype="outdoor_night", fog=0x4A2810, far=170, sky=0x5A300E, drain=0.15, exits=[S("far:170", "back", "跑回家去。祈願壁爐仍舊溫暖", "Run home. Pray the hearth is still warm")])
    L[299] = dict(kind="CITY", dtype="outdoor_night", fog=0x14120E, far=230, sky=0x080808, drain=0.12, exits=[S("on:tower_hatch", "anywhere", "鐘樓底部的活板門；大約兩百扇已經打開", "The trapdoor at the foot of a clock tower; about two hundred are open")])
    L[300] = dict(kind="FOREST", dtype="cycle", fog=0xA8C8A4, far=256, sky=0x8ACAD4, grass=0x3EA02E, water=0x2A7A6A, drain=-0.1, exits=[S("in:thick_bush", "anywhere", "踏進茂密的灌木叢，從另一個層級的灌木叢走出來", "Step into a dense thicket and out of another in some other level")])
    return L
