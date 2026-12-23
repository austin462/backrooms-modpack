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
    return L
