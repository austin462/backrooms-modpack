"""Level 51–100 的設定：照 wikidot 層級頁一條一條寫。格式同 levels_21_50.py。

時間以遊戲時間換算（1 天 = 20 分鐘）：「待上一週」= 8400 秒，「兩小時後」= 100 秒。
"""


def build(E, S):
    L = {}

    def many(ns, zh, en, style=None, how="door"):
        return [E(how, f"level_{n}", zh, en, **({"style": style} if style else {})) for n in ns]

    unknown = E("other", "unknown", "沒有任何出口的紀錄", "No exits on record")

    L[51] = dict(kind="CAVE", fog=0x2A2018, far=170, water=0x4A9AA8, drain=0.02, exits=[
        S("touch:black_ooze", "level_10", "爬進迷宮天花板上滲著黑色黏液的洞", "Climb into a hole in the maze ceiling, dripping with black ooze"),
        S("touch:black_ooze", "level_20", "爬進迷宮天花板上滲著黑色黏液的洞", "Climb into a hole in the maze ceiling, dripping with black ooze"),
        *many((197, 906, 555, 404), "神殿圓桌大廳裡沒上鎖的門", "Unlocked doors behind the thrones in the temple hall", "dark_wood")])
    L[52] = dict(kind="CAVE", fog=0x030202, far=40, drain=0.14, exits=[
        unknown, S("far:900", "level_445", "（Wiki 沒寫）遺骸是在 Level 445 的入口外被找到的……", "(Not on the wiki) The remains were found outside an entrance to Level 445...")])
    L[53] = dict(kind="LIMINAL", fog=0x8A8478, far=110, drain=0.02, exits=[
        E("door", "level_53", "前門：走出去，你還是在這間屋子裡", "The front door: you step out, back into this house", style="white"),
        S("time:2400-1200", "anywhere", "（Wiki 沒寫）待得夠久，某天醒來就不在這裡了", "(Not on the wiki) Stay long enough and one day you wake up elsewhere")])
    L[54] = dict(kind="LIMINAL", fog=0x4A5C68, far=130, water=0x1A3A7A, exits=[
        *many((1, 4, 5, 9, 17, 21, 34, 43, 58, 280), "走廊裡上鎖的門", "The locked doors in the corridors", "wooden"),
        S("touch:shop_sign", "level_33", "觸碰灰塵覆蓋的舊商店招牌", "Touch the dusty old shop sign"),
        S("touch:train_front", "level_61", "走進撞穿牆壁的火車", "Enter the train that has crashed through a wall")])
    L[55] = dict(kind="MALL", fog=0x9A8A72, far=110, drain=0, exits=[
        S("time:45-3900", "back", "隨機一段時間後，你會被切回原本的層級（最短約 53 分鐘，平均 3 日 7 小時，遊戲時間）", "After a random time you noclip back to where you came from (53 in-game minutes at least, about 3 days on average)"),
        E("door", "level_11", "走出正門", "Walk out of the front door", style="glass"),
        S("touch:red_freezer", "level_666", "爬進紅色冰櫃", "Climb into a red freezer"),
        S("touch:gold_freezer", "anywhere", "爬進金色冰櫃，到達樞紐（樞紐還沒做，先通往任意一層）", "Climb into a golden freezer to the Hub (not built yet: leads anywhere)"),
        S("touch:minecraft.blue_ice", "level_56", "冷凍庫深處的冰洞入口", "The ice cave at the back of the cold store")])
    L[56] = dict(kind="CAVE", fog=0x1E6E8C, far=95, drain=0.03, water=0x5AD0E8, exits=[
        S("on:minecraft.powder_snow,minecraft.snow_block", "level_57", "變寬的洞穴，地上覆蓋白雪", "A widening cave with snow on the ground"),
        E("door", "level_78", "像氣閘一樣的門", "A door like an airlock", style="metal")])
    arts = {"art_yellow": 0, "art_garage": 1, "art_pool": 37, "art_field": 10, "art_ocean": 7, "art_temple": 51, "art_city": 11, "art_island": 91}
    L[57] = dict(kind="LIMINAL", fog=0xD8D2C6, far=150, drain=0, exits=[
        *[S(f"near:{a}:8", f"level_{n}", "靠近畫作，聚精會神，就會被吸進它描繪的層級", "Stand close to a painting and concentrate: you are drawn into the level it shows") for a, n in arts.items()],
        E("door", "level_21", "向畫家問路，她會帶你到一扇門前", "Ask the painter: she shows you to a door", style="white")])
    L[58] = dict(kind="LIMINAL", fog=0xA8B4B0, far=130, water=0x3FA0A8, exits=[
        S("touch:minecraft.black_glazed_terracotta", "level_58_1", "切入黑色的水滑梯", "Noclip into the black water slide"),
        S("use:red_one_box", "level_1", "打開塗著紅色「1」的物資箱", "Open the supply box painted with a red \"1\""),
        E("noclip", "level_4", "廊道裡外露的管道：通往辦公區 EL3A", "An exposed pipe in the corridors: to office area EL3A")])
    L[59] = dict(kind="OCEAN", dtype="moonsea", fog=0x2A2838, far=190, sky=0x1A1828, water=0x1A2238, exits=[
        S("drown:0-60", "level_60", "沉下去", "Let yourself sink"),
        S("far:700", "level_60", "（Wiki 沒寫）沿著沙灘一直走", "(Not on the wiki) Keep walking along the sand")])
    L[60] = dict(kind="OCEAN", dtype="outdoor_night", fog=0x050608, far=95, sky=0x030406, water=0x080C12, exits=[
        S("swim", "level_7", "跳入「海」，有機會到達 Level 7", "Jump into the \"sea\": it may take you to Level 7"),
        S("sit:seat_wood:30", "level_61", "在上層步道的長椅上睡著（未證實）", "Fall asleep on a bench on the upper walk (unconfirmed)")])
    L[61] = dict(kind="FIELD", dtype="sky_day", fog=0xBCD4DC, far=220, sky=0x78B0E8, grass=0x6CC040, water=0x4A8AB0, drain=0, exits=[
        E("other", "unknown", "這裡沒有出口，一個真正的出口也沒有", "There is no way out, not a real one"),
        S("use:member_kiosk", "anywhere", "成為會員？「是」。你從地面切了出去，沒有人知道會去哪", "Become a member? \"Yes.\" You fall through the ground; nobody knows where to")])
    L[62] = dict(kind="FOREST", dtype="cycle", fog=0x4A6A40, far=85, sky=0x7AA0B8, grass=0x58A030, exits=[
        S("time:8400-1", "level_445", "在這片森林裡待滿一週", "Spend a whole week in the forest"),
        S("near:shed_wall:15", "level_4", "走進棚屋，面對牆壁，再轉過身", "Walk into the shed, face the wall, then turn around"),
        S("near:shed_wall:15", "level_10", "走進棚屋，面對牆壁，再轉過身", "Walk into the shed, face the wall, then turn around"),
        S("touch:bush_hole", "level_84", "灌木叢裡一個人形大小的洞", "A person-sized hole in the bushes")])
    L[63] = dict(kind="FIELD", dtype="sky_day", fog=0xA8CCF0, far=260, sky=0x5AA0F0, drain=0, exits=[
        S("fall", f"level_{n}", "掉進虛空：醒來時會在另一個安全的層級", "Fall into the void: you wake up in another safe level") for n in (797, 39, 30)])
    L[64] = dict(kind="DARK", fog=0x020202, far=36, drain=0.16, exits=[
        E("door", "level_9", "安全階段的玻璃門：通往一間房屋的院子", "The glass door of the safe phase, to a yard", style="glass"),
        E("other", "unknown", "走出前門就能回家（前廳還沒做）", "Step out of the front door and you are home (not built yet)"),
        S("on:void_white", "level_0", "充滿光亮的房間", "The room full of light"),
        S("near:art_field:5", "level_57", "切入油畫", "Noclip into an oil painting"),
        S("touch:wall_hole", "level_8", "牆上的一個洞", "A hole in the wall")])
    L[65] = dict(kind="FOREST", dtype="dusk", fog=0x5A1814, far=80, sky=0x6A1410, grass=0x5A3A20, water=0x5A0A0A, drain=0.08, exits=many((32, 14, 499, 23), "森林裡的木門", "Wooden doors in the forest", "wooden"))
    L[66] = dict(kind="DARK", fog=0x04101C, far=90, water=0x1A5A8A, exits=[
        E("door", "anywhere", "唯一可用的應急出口（很多都被磚牆堵死或上了鎖）", "The one emergency exit that works (many are bricked up or locked)", style="metal")])
    L[67] = dict(kind="MALL", fog=0xC8A880, far=110, drain=0, exits=[
        *[S("use:pastry_odd", f"level_{n}", "吃下一份你最討厭的麵點", "Eat the pastry you like least") for n in (11, 31, 57, 98)],
        E("door", "level_11", "直接離開店面", "Simply leave the shop", style="glass"),
        E("door", "level_122", "直接離開店面", "Simply leave the shop", style="glass"),
        E("door", "level_98", "向傑里問路，他會帶你到員工後台", "Ask Jerry: he shows you to the back room", style="white"),
        S("use:origin_book", "level_153", "帶著《起源》走出去", "Walk out with the book \"The Origin\"")])
    L[68] = dict(kind="LIMINAL", fog=0x140806, far=130, exits=[
        S("touch:cinema_screen", "level_94", "切入銀幕", "Noclip into the screen"),
        E("door", "level_74", "走廊拐角的紅色門", "The red doors at the corners", style="dark_wood")])
    L[69] = dict(kind="CITY", dtype="outdoor_night", fog=0x1A1C20, far=80, sky=0x0C0E12, exits=[
        S("walk:tunnel_road:25", "level_11", "垂直於公路的單線道隧道：燈會慢慢亮起來", "The single-lane tunnel across the highway: its lamps slowly come on"),
        E("noclip", "level_22", "切入高大的水泥牆", "Noclip into the tall concrete walls"),
        E("noclip", "level_4", "切入高大的水泥牆（傳聞）", "Noclip into the tall concrete walls (rumoured)")])
    L[70] = dict(kind="SNOW", dtype="outdoor_day", fog=0xB8C4D0, far=130, sky=0xA8B8C8, grass=0x9AAA8A, exits=[
        *many((2, 3, 31, 208, 729, 9, 39, 234), "白色的門", "White doors", "white"),
        *many((0, 13, 37, 120, 427), "建築物裡的某些門", "Certain doors inside the buildings", "wooden"),
        S("near:minecraft.short_grass:20", "level_369", "在鋪滿草的辦公室裡睡著", "Fall asleep in an office whose floor is grass"),
        E("door", "level_571", "金屬門", "A metal door", style="metal"),
        E("door", "level_859", "餐館的門", "The door of a restaurant", style="glass"),
        S("touch:minecraft.stripped_spruce_log", "level_540", "切入結冰的樹", "Noclip into a frozen tree")])
    L[71] = dict(kind="DARK", fog=0x000000, far=28, drain=0.12, exits=[
        unknown, S("far:600", "anywhere", "（Wiki 沒寫）一直走，直到連自己都忘記", "(Not on the wiki) Keep walking until you forget even yourself")])
    L[72] = dict(kind="CAVE", fog=0x0C1410, far=60, water=0x5A8A9A, drain=0.12, exits=[
        S("touch:temple_stone", "level_51", "「擠壓」盡頭懸崖上方的平台：通往奉祀寺院（還沒做，先通往 Level 51 的神殿）", "The ledge above the cliff past the Squeeze: to the temple (not built yet: leads to Level 51)"),
        S("swim:0-20", "level_7", "泥沼中的隧道：通往深淵水境（還沒做，先通往 Level 7）", "The tunnel in the mire: to the abyssal waters (not built yet: leads to Level 7)")])
    L[73] = dict(kind="FOREST", dtype="moonsea", fog=0x3A1016, far=120, sky=0x2A080E, grass=0x5A2A20, water=0x1A1018, drain=0.10, exits=[
        unknown, S("far:800", "anywhere", "（Wiki 沒寫）划船離開這座島", "(Not on the wiki) Take a boat away from the island")])
    L[74] = dict(kind="LIMINAL", fog=0x1A0A08, far=120, exits=[
        S("late:stage_trap:100", "anywhere", "舞台上的活板門，進來兩小時後才會開", "The trapdoor on the stage; it only opens two hours after you arrive")])
    L[75] = dict(kind="LIMINAL", fog=0xC8AC7C, far=130, drain=0, exits=[
        E("door", "anywhere", "所在房間地上沒有沙子的門：通往你原本要去的地方", "A door in a room without sand: on to wherever you were going", style="white"),
        S("touch:false_window", "back", "翻過一扇窗戶", "Climb through a window")])
    L[76] = dict(kind="FIELD", dtype="cycle", fog=0xC0CCC4, far=170, sky=0x9CBCCC, grass=0x68A848, water=0x4A8A80, drain=0, exits=[
        S("walk:minecraft.gravel:40", "level_10", "丘陵深處的礫石小徑，沿著走一段時間", "Follow the gravel path deep in the hills for a while"),
        S("touch:minecraft.weathered_copper", "level_607", "生鏽的金屬拱門（極不建議）", "The rusty metal arch (strongly advised against)"),
        *[S("touch:saola_horn", f"level_{n}", "觸摸中南大羚雕像的角：前往一個安全的層級", "Touch the horns of a saola statue: on to a safe level") for n in (4, 27, 39, 63, 48)]])
    L[77] = dict(kind="FIELD", dtype="sky_day", fog=0xB4C4BC, far=120, sky=0x88B4D8, grass=0x5A9A3C, drain=0.02, exits=[
        S("far:600", f"level_{n}", "在永夜的密林裡走上六公里（縮小為 600 格）", "Walk six kilometres through the forest (600 blocks here)") for n in (32, 48, 249, 415)])
    L[78] = dict(kind="LIMINAL", fog=0x101418, far=110, water=0x3A6A9A, exits=[
        S("touch:airlock_street", "level_11", "舷窗裡看得到 Level 11 街道的氣閘", "The airlock whose porthole shows a street in Level 11")])
    L[79] = dict(kind="LIMINAL", fog=0x4A5048, far=90, drain=0.05, exits=[
        E("door", "back", "主廊道開端的那扇門", "The door at the start of the main corridor", style="wooden")])
    L[80] = dict(kind="FOREST", dtype="gloom", fog=0x2A3230, far=85, sky=0x343C3A, grass=0x4A5236, water=0x2E3426, drain=0.06, exits=[
        E("door", "level_11", "從泥地裡拔起的樓梯，頂端那扇生鏽、寫著「救」的金屬門", "The stair rising from the mud, and the rusty door marked \"Save\" at its top", style="rusty")])
    L[81] = dict(kind="LIMINAL", fog=0x5A3818, far=90, drain=0, exits=[
        unknown, S("sit:seat_orange:40", "back", "（Wiki 沒寫）在毯子裡睡著", "(Not on the wiki) Fall asleep among the blankets")])
    L[82] = dict(kind="MALL", fog=0xC8CCC0, far=160, drain=0, exits=[
        E("door", "level_159", "牆邊的大型旋轉門", "The large revolving door by the wall", style="glass"),
        E("door", "level_241", "領養中心的門", "The door of the adoption centre", style="wooden"),
        E("door", "level_532", "刻著圓形的石門", "The stone door with a circle", style="metal"),
        E("door", "level_84", "一扇爬著葉子的門", "A door with leaves growing on it", style="blue")])
    L[83] = dict(kind="LIMINAL", fog=0x02060E, far=60, water=0x0A1E38, drain=0.05, exits=[
        S("swim:0-120", "level_7", "打開頂部的逃生艙門，游進海裡", "Open the escape hatch on top and swim out into the sea")])
    L[84] = dict(kind="FOREST", dtype="outdoor_day", fog=0xA8B4A8, far=75, sky=0xB4C0B8, grass=0x5A9A40, exits=[
        E("noclip", "level_10", "試圖穿過樹籬的牆壁", "Push through the hedge walls"),
        E("noclip", "level_118", "試圖穿過樹籬的牆壁", "Push through the hedge walls"),
        E("door", "level_85", "破舊的藍色金屬門", "A battered blue metal door", style="blue"),
        E("door", "level_46", "通往迷宮外沙漠的門", "The door to the desert outside the maze", style="wooden"),
        S("touch:party_poster", "level_26", "房間區域裡的派對帽 =)", "The party hat in a room =)"),
        *[S("touch:minecraft.purple_glazed_terracotta", f"level_{n}", "特殊公園裡震動的物體", "The vibrating things in the noclip park") for n in (0, 1, 2)]])
    L[85] = dict(kind="FIELD", dtype="outdoor_day", fog=0xA8B8C0, far=170, sky=0x5C9CE0, grass=0x5ACA2A, water=0x1A1A10, drain=0.07, exits=[
        E("noclip", "anywhere", "只有無意之間的切出才會成功", "Only an accidental noclip works")])
    L[86] = dict(kind="LIMINAL", fog=0x6A5A44, far=140, drain=0, exits=[
        E("door", "level_11", "從進來的路出去", "Leave the way you came", style="glass"),
        E("door", "level_4", "少數的門", "A few of the doors", style="wooden")])
    L[87] = dict(kind="LIMINAL", fog=0x6A6236, far=140, exits=[
        E("door", "anywhere", "少見的情況下，一些門會通往其他層級", "Very rarely, one of the doors leads elsewhere", style="white"),
        E("noclip", "level_119", "切過一扇門（有人這麼聲稱）", "Noclip through a door (or so some claim)")])
    L[88] = dict(kind="OCEAN", dtype="gloom", fog=0x101418, far=120, sky=0x24282E, grass=0x1E261E, water=0x04060A, drain=0.16, exits=[
        unknown, S("far:600", "level_445", "（Wiki 沒寫）它是 Level 445 的一部分：離開湖邊", "(Not on the wiki) It is part of Level 445: walk away from the lake")])
    L[89] = dict(kind="FOREST", dtype="outdoor_night", fog=0x100E0A, far=70, sky=0x0C0A08, grass=0x6A5A28, water=0x5A4020, drain=0.14, exits=[
        E("door", "back", "小隊進來的地方", "The place where the team came in", style="metal")])
    L[90] = dict(kind="FIELD", dtype="sky_day", fog=0xB8D0E0, far=200, sky=0x78B4EC, grass=0x5EB038, drain=0, exits=[
        S("near:minecraft.stripped_oak_log:4", "anywhere", "後院的老橡樹旁", "By the old oak in the back yard")])
    L[91] = dict(kind="OCEAN", dtype="sky_day", fog=0xB8DCEC, far=230, sky=0x68B4F0, grass=0x74B848, water=0x2A90C0, drain=0, exits=[
        S("sit:seat_blue:25", "anywhere", "在客廳的沙發上坐下，然後睡著", "Sit down on the living-room sofa and fall asleep")])
    L[92] = dict(kind="CONCRETE", fog=0x14140E, far=90, exits=[
        *many((2, 3), "長長的隧道", "The long tunnels", "metal"),
        S("touch:void_white", "level_170", "隧道牆上透著光的開口", "An opening in the tunnel wall with light behind it")])
    L[93] = dict(kind="SNOW", dtype="outdoor_day", fog=0xC8D4E4, far=170, sky=0x8AA8D0, exits=[
        unknown, S("low:20", "level_135", "一直往下走（只成功過一次）", "Keep walking down (it worked once)")])
    L[94] = dict(kind="FIELD", dtype="cycle", fog=0xBCD4EC, far=180, sky=0x5AA0E8, grass=0x6AA83C, water=0x7AB0C0, exits=[
        S("kneel:clay_throne", "anywhere", "通過「王」的考驗：到城堡的王座前跪下", "Pass the King's test: kneel before the throne in the castle"),
        *many((7, 9, 53), "鎮上某些房子的門", "The doors of some houses in town", "wooden")])
    L[95] = dict(kind="DARK", fog=0x3A2A1A, far=150, drain=0.12, water=0x0A0806, exits=[
        unknown, S("kneel:sapphire_throne", "anywhere", "（Wiki 沒寫）在祂的王座前跪下", "(Not on the wiki) Kneel before Their throne")])
    L[96] = dict(kind="CITY", dtype="dusk", fog=0xB89870, far=130, sky=0xC8A080, grass=0x8A9A4A, drain=0.02, exits=[
        unknown, S("sit:seat_red:40", "anywhere", "（Wiki 沒寫）坐在家裡，閉上眼睛", "(Not on the wiki) Sit down at home and close your eyes")])
    L[97] = dict(kind="OCEAN", dtype="crescent", fog=0x10141E, far=190, sky=0x0A0E16, grass=0x3A4A34, water=0x0C1624, exits=[
        S("touch:wall_hole", "level_100", "沉船上的某些牆壁", "Certain walls of the shipwreck"),
        E("door", "level_372", "沉船上的門", "The door on the shipwreck", style="wooden"),
        S("touch:minecraft.vine", "level_84", "撥開島上的藤葉", "Part the leaves on the island")])
    L[98] = dict(kind="CITY", dtype="outdoor_night", fog=0x0C0A0C, far=120, sky=0x06060A, drain=0, exits=[
        S("touch:wall_hole", "level_6", "街道盡頭的巷子", "The alley at the far end of the street"),
        E("door", "level_5", "你來時的那扇門", "The door you came through", style="metal"),
        E("door", "level_11", "你來時的那扇門", "The door you came through", style="metal"),
        E("door", "level_103", "小餐館的洗手間", "The restroom of the diner", style="white")])
    L[99] = dict(kind="DESERT", dtype="dusk", fog=0xB85A28, far=110, sky=0xC8682C, grass=0x8A5A2A, exits=[
        *many((4, 11), "進來時的同一扇門", "The same door you came through", "rusty"),
        E("door", "level_7", "鎮子西北方標著「游泳池」的門：直接把你丟進水裡", "The door marked \"Swimming Pool\" north-west of town: straight into deep water", style="blue"),
        E("door", "level_85", "鎮子南方標著「塵土」的門", "The door marked \"Dust\" south of town", style="wooden"),
        E("door", "level_389", "鎮子東方標著「遊戲廳！！！」的門", "The door marked \"ARCADE!!!\" east of town", style="metal")])
    L[100] = dict(kind="OCEAN", dtype="sunset", fog=0xD8C8C0, far=210, sky=0xB8B8D0, grass=0x8AA05A, water=0x4A7A98, drain=0, exits=[
        unknown, S("use:graffiti_mailbox", "anywhere", "（Wiki 沒寫）打開路邊畫滿塗鴉的信箱", "(Not on the wiki) Open the graffiti-covered mailbox by the road")])
    return L
