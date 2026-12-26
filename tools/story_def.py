"""主線的文字、任務、資料檔。流程與數字在 mod 的 story/Story.java，設計理由在 docs/story-beta.md。
文字的規矩：短。一頁紙十行以內，玩家隨時看得到「現在該做什麼」，不猜謎。"""

PAGE = {
1: ("""第 9 天。

燈會在我抬頭的前一秒才亮。
走廊會在我決定往左之後，才長出左邊。

有東西在配合我。

撿到的東西別只拿來用，拿來看。一張桌子、一張紙、幾片木板就夠了。

（工作台可以做「研究桌」。）""",
"""Day 9.

The lights come on one second before I look up. The left turn is only there after I decide to go left.

Something is playing along with me.

Don't just use the things you pick up. Study them. A table, a sheet of paper and some planks will do.

(You can now craft a Research Desk.)"""),
2: ("""第 23 天。

我做的小盒子會咬住一個方向。本來是拿來找出口的，結果它找到更多的是紙。

我不記得自己寫過這麼多張。

今天起我隨身帶著一盞很亮的燈。不是為了看東西，是因為牠們討厭突然被看見。""",
"""Day 23.

The little box I built locks on to a direction. It was meant to find exits. Mostly it finds paper.

I don't remember writing this many pages.

From today I carry a very bright lamp. Not to see with. They hate being seen all of a sudden."""),
3: ("""第 41 天。

它知道我知道了。

先是心跳，不是我的。然後它會看過來。

它只看得見會動的東西。心跳一開始就停下來，可以轉頭，不能走。數到五。

我數到五，它就過去了。
跟我一起的那個人沒有停。""",
"""Day 41.

It knows that I know.

First comes a heartbeat, and it isn't mine. Then it looks this way.

It only sees what moves. When the heartbeat starts, stop. You may turn your head, but do not walk. Count to five.

I counted to five and it passed.
The one who was with me didn't stop."""),
4: ("""第 58 天。

它看過來的時候，世界會鬆一下，像布被拎起來。

所以把一小塊地方釘住，它的眼睛就會滑過去。材料很普通：鐵、電池、杏仁水。

釘住的那五分鐘，我第一次睡著了。
我夢到一條街，每一棟房子都亮著燈。""",
"""Day 58.

When it looks, the world goes slack for a moment, like cloth being lifted.

So pin one small piece of it down and its eye slides past. Nothing special is needed: iron, batteries, almond water.

I slept for the first time in those five minutes.
I dreamed of a street where every house had its lights on."""),
5: ("""第 ?? 天。

門不通往任何地方。門是它眨眼的時候留下的縫。

那就自己立一個框，逼它眨眼。

它肚子裡有四條根，接著整座迷宮。別打它，打不死的。站到根旁邊，一條一條拔掉就好。

如果你看到這張，代表我沒有回來。
或者我回來了，只是不記得。

（這個字跡有點眼熟。）""",
"""Day ??.

A door doesn't lead anywhere. A door is the gap it leaves when it blinks.

So put up a frame and make it blink.

Four roots inside it feed the whole maze. Don't fight it; it can't be killed. Stand next to each root and pull it out.

If you are reading this, I didn't come back.
Or I did, and I don't remember.

(You feel you have seen this handwriting before.)"""),
6: ("""第 1 天。

我回家了。房子都在，天氣很好。

只是每一棟都一樣，連面對牆壁的那張椅子都一樣。走遠一點，房子就忘了長門。

我買了一本新的手冊，打算從頭記起。以前的那些頁我撕下來，丟在路上，也許有人用得上。

地下室的門在嗡嗡響。我知道那是什麼聲音。

　　　　　　——%s""",
"""Day 1.

I'm home. The houses are all here and the weather is lovely.

It's just that they are all the same, even the chair that faces the wall. Walk far enough and the houses forget to have doors.

I bought a new handbook, to write everything down from the start. I tore out the old pages and dropped them along the way. Someone may need them.

The basement door is humming. I know that sound.

        — %s"""),
}

NAMES = {   # 名稱、說明
    "locator": ("Exit Locator", "出口定位器", "Use: points to the nearest exit, or to a hidden page. Sneak + use: new battery.", "右鍵：指出最近的出口，或藏起來的紙頁。潛行＋右鍵：換電池。"),
    "flash_unit": ("Flash Unit", "閃光器", "Use: whatever is in front of you freezes for five seconds, then forgets you. Does no harm. Sneak + use: new battery.", "右鍵：前方的東西會呆住五秒，然後暫時忘了你。不會傷害牠們。潛行＋右鍵：換電池。"),
    "reality_anchor": ("Reality Anchor", "現實錨", "Use: for five minutes your sanity does not drain and the Will looks past you. Sneak + use: new battery.", "右鍵：五分鐘內理智不會下降，後室意志也看不見你。潛行＋右鍵：換電池。"),
    "door_frame": ("Folding Door Frame", "折疊門框", "Use inside the Backrooms: makes the Will blink. It explains the rules before you step in.", "在後室裡右鍵：逼它眨眼。進去之前會先把規則說清楚。"),
}

MSG = {
    "log.story": ("Main story", "主線"), "log.journey": ("The journey", "旅程"), "log.tab.3": ("Pages", "紙頁"), "log.tab.4": ("Levels", "層級"),
    "story.pocket": ("Pages tucked into the handbook", "夾在手冊裡的紙"),
    "story.pocket.none": ("Nothing here yet.", "還沒有任何東西。"),
    "story.note.title": ("Notes on %s levels", "%s 層的紙"),
    "story.note.how": ("Every level has one sheet someone left behind. It falls near you soon after you arrive. Pick it up and it goes in here.", "每一層都有一張前人留下的紙，到那一層不久就會落在附近。撿起來就會夾在這裡。"),
    "story.note.near": ("Nearest way out: %s", "最近的出口：%s"),
    "story.note.none": ("No known way out.", "沒有已知的出口。"),
    "story.note.blank": ("The sheet is blank.", "紙上什麼都沒寫。"),
    "story.note.tucked": ("You tuck the sheet into your handbook. (Fifth tab.)", "你把紙夾進手冊裡。（第五個頁籤）"),
    "story.studied": ("Studied: %s. You now understand %s things.", "研究完成：%s。你弄懂了 %s 種東西。"),
    "story.studied.already": ("You have already studied this.", "這個已經研究過了。"),
    "story.ready": ("That is enough to build the %s.", "弄懂這些，就做得出「%s」了。"),
    "story.recharge": ("(Sneak + use to change the battery.)", "（潛行＋右鍵換電池。）"),
    "story.charges": ("Charge: %s/%s", "電量：%s/%s"),
    "story.not_here": ("Nothing happens here.", "在這裡沒有反應。"),
    "story.desk.studied": ("Studied: %s", "研究過：%s 種"),
    "story.desk.how": ("Use the desk with an item in hand to study it. It is not used up.", "拿著後室的東西對桌子按右鍵就能研究，東西不會消失。"),
    "story.desk.locked": ("Find page %s first.", "要先找到第 %s 張紙。"),
    "story.desk.need": ("Different things studied: %s/%s", "研究過的種類：%s/%s"),
    "story.desk.build": ("Build", "製作"),
    "story.made.locator": ("The needle turns twice, then stops. It is not pointing north.", "指針轉了兩圈，停住。它指的不是北方。"),
    "story.made.flash_unit": ("You test it once. Something in the next room stops moving.", "你試閃了一下。隔壁有什麼東西停住了。"),
    "story.made.reality_anchor": ("The hum of the lights sounds farther away.", "燈管的嗡嗡聲好像變遠了。"),
    "story.made.door_frame": ("It is only an empty frame. Even so, you walk around it, not through it.", "它只是一個空的框。但你還是繞過去，沒有穿過它。"),
    # 目標：手冊第二頁
    "story.goal.levels": ("Keep going. Levels seen: %s/%s", "再往前走。走過的層：%s/%s"),
    "story.goal.first": ("A sheet of paper has fallen somewhere near you. Look for the faint sparkle and pick it up.", "有張紙落在你附近。找地上微微發亮的地方，把它撿起來。"),
    "story.goal.desk": ("Craft a Research Desk (five planks and one sheet of paper), place it and use it.", "做一張研究桌（五片木板、一張紙），放下來用用看。"),
    "story.goal.study": ("Study different things from the Backrooms at the desk: %s/%s. Then build the %s.", "在研究桌研究不同的後室物品：%s/%s。之後就能做「%s」。"),
    "story.goal.build": ("Build the %s at the Research Desk.", "在研究桌製作「%s」。"),
    "story.goal.locate": ("Another page is on this level. Use the Exit Locator and follow the arrow.", "這一層還有一張紙。用出口定位器，跟著箭頭走。"),
    "story.goal.gaze": ("It will look this way soon. When you hear the heartbeat, stand still until it passes.", "它很快會看過來。聽見心跳就停下來，等它過去。"),
    "story.goal.door": ("Use the Folding Door Frame when you are ready. Dying in there costs you nothing.", "準備好了就使用折疊門框。在裡面倒下不會失去任何東西。"),
    "story.goal.table": ("Read the page on the table.", "看看桌上的那張紙。"),
    "story.goal.done": ("It no longer looks at you. The door frame still opens onto that street.", "它不再看你了。折疊門框還是通往那條街。"),
    "story.tucked": ("You tuck the page into your handbook. (Fourth tab.)", "你把紙夾進手冊裡。（第四個頁籤）"),
    "story.paper": ("Paper lands on the floor somewhere close by.", "很近的地方，有紙落地的聲音。"),
    "story.locator.clicks": ("The locator is clicking in your bag. Use it.", "定位器在背包裡喀喀作響。拿出來用用看。"),
    "story.locator.page": ("Page %s", "紙頁 %s"), "story.locator.exit": ("Exit %s", "出口 %s"), "story.locator.root": ("Root %s", "根 %s"), "story.locator.door": ("Door %s", "門 %s"),
    "story.locator.none": ("The needle only spins. Try again a little farther on.", "指針一直轉。換個地方再試。"),
    "story.flash.hit": ("%s of them froze.", "%s 個東西停住了。"),
    "story.anchor.on": ("This spot is pinned down. Five minutes.", "這裡被釘住了。五分鐘。"),
    "story.anchor.off": ("The anchor has gone quiet.", "現實錨安靜下來了。"),
    "story.anchor.will": ("In here it can only stop one hit. Twenty seconds.", "在這裡面，它只擋得住一次。二十秒。"),
    # 注視
    "story.gaze.warn.first": ("A heartbeat. Stop. Do not move.", "有心跳聲。停下來，別動。"),
    "story.gaze.warn": ("Do not move.", "別動。"),
    "story.gaze.past": ("It has looked away.", "它移開了視線。"),
    "story.gaze.seen": ("It saw you.", "它看見你了。"),
    "story.gaze.anchor": ("Its eye slides past you.", "它的視線從你身上滑過去了。"),
    # 後室意志
    "story.frame.dark": ("Only an empty frame. You do not know how to use it yet.", "只是一個空的框。你還不知道怎麼用。"),
    "story.frame.ask.0": ("Pull out four roots at the edges of the room: stand beside each one for three seconds.", "房間邊緣有四條根。站在旁邊三秒，就能拔掉一條。"),
    "story.frame.ask.1": ("When the eye opens, stand still or keep a pillar between you and it.", "眼睛張開的時候，停下來，或是躲到柱子後面。"),
    "story.frame.ask.2": ("If you fall, you are thrown back here. You lose nothing and can try again.", "倒下會被丟回這裡，什麼都不會掉，可以再來。"),
    "story.frame.ask.3": ("Use the frame once more to go in.", "再使用一次門框，就會進去。"),
    "story.will": ("The Will of the Backrooms", "後室意志"),
    "story.will.enter": ("You are inside it.", "你在它的裡面。"),
    "story.will.how": ("The locator points to the nearest root.", "定位器會指向最近的根。"),
    "story.will.warn": ("The eye is opening.", "眼睛要張開了。"),
    "story.will.cutting": ("Pulling the root %s", "正在拔 %s"),
    "story.will.floor": ("The floor is turning red. Move.", "地板變紅了，快離開。"),
    "story.will.anchor": ("The anchor took the hit for you.", "現實錨替你擋了一次。"),
    "story.will.cut.1": ("Something climbs out of the wall. They could not leave, either.", "有東西從牆裡爬出來。牠們也沒能離開。"),
    "story.will.cut.2": ("The floor no longer wants to hold you.", "地板不想再撐著你了。"),
    "story.will.cut.3": ("The lights go out. One root is left.", "燈滅了。只剩一條根。"),
    "story.will.win": ("It has closed its eye.", "它閉上眼睛了。"),
    "story.will.door": ("There is a white door at the foot of the tower.", "塔底多了一扇白色的門。"),
    "story.will.spit": ("It spits you out.", "它把你吐了出來。"),
    "story.will.again": ("You still have everything. Rest, then use the frame to try again.", "你的東西都還在。休息一下，再用門框進去。"),
    # 前廳
    "story.front.0": ("You wake up in a bed.", "你在床上醒來。"),
    "story.front.1": ("Birds are singing outside.", "窗外有鳥叫聲。"),
    "story.front.2": ("There is a sheet of paper on the table.", "桌上有一張紙。"),
    "story.front.back": ("The lights still come on one second before you look up.", "燈還是在你抬頭的前一秒才亮。"),
    "story.front.early": ("You left without reading it.", "你沒有看那張紙就走了。"),
}

# 進度（FTB 任務用，不跳通知）
ADV = ["page_1", "page_2", "page_3", "page_4", "page_5", "desk", "locator", "flash_unit", "reality_anchor", "door_frame", "gaze", "will", "end"]

# 任務：(key, x, y, 大小, 圖示, 進度, 前置, 經驗, 繁中(標題, 副標, 內文), 英文(…))
# 上排是技術，下排是意志，交錯卡住，最後併成一條。
A, B, MID = -1.5, 1.5, 0
QUESTS = [
    ("p1", 0, MID, 2, "backrooms:torn_page", "page_1", [], 20,
     ("有人在你前面", "撿起第一張紙。", ["走過&e兩個不同的層&r之後，附近會有紙落地的聲音。找地上微微發亮的地方。", "", "不撿也沒關係。不撿的話，這條主線不會打擾你。", "", "&8手冊第二頁隨時寫著下一步。&r"]),
     ("Someone Was Here Before You", "Pick up the first page.", ["After you have seen &etwo different levels&r you will hear paper fall nearby. Look for a faint sparkle on the floor.", "", "You may ignore it. If you do, this story will leave you alone.", "", "&8Page two of your handbook always shows the next step.&r"])),
    ("desk", 2, A, 1.5, "backrooms:research_desk", "desk", ["p1"], 20,
     ("一張桌子就夠了", "放下研究桌，用用看。", ["研究桌：&e五片木板、一張紙&r。木板可以拆木桶或箱子。", "拿著後室的東西對它按右鍵就是研究，&a東西不會消失&r。什麼都能研究，不必找特定的。"]),
     ("A Desk Is Enough", "Place a Research Desk and use it.", ["Research Desk: &efive planks and one sheet of paper&r. Take barrels or chests apart for planks.", "Use it with something from the Backrooms in your hand to study it. &aNothing is used up&r, and anything counts."])),
    ("locator", 4, A, 1.5, "backrooms:locator", "locator", ["desk"], 40,
     ("它指的不是北方", "做出出口定位器。", ["研究 &e3&r 種東西。手電筒、電池、杏仁水都算。", "做好之後，它會指出最近的出口。以後每一層都用得到。"]),
     ("Not Pointing North", "Build the Exit Locator.", ["Study &e3&r different things. Your flashlight, a battery and almond water all count.", "It points to the nearest exit, and it will be useful on every level from now on."])),
    ("p2", 6, B, 1.5, "backrooms:torn_page", "page_2", ["locator"], 40,
     ("藏起來的紙", "用定位器找到第二張。", ["走過 &e4&r 層之後，定位器會喀喀作響。使用它，跟著箭頭走。"]),
     ("Hidden Paper", "Find page two with the locator.", ["Once you have seen &e4&r levels the locator starts clicking. Use it and follow the arrow."])),
    ("flash", 8, A, 1.5, "backrooms:flash_unit", "flash_unit", ["p2"], 60,
     ("牠們討厭被看見", "做出閃光器。", ["研究 &e5&r 種東西。", "它不會傷害任何東西，只會讓牠們停住五秒。五秒夠你走掉了。"]),
     ("They Hate Being Seen", "Build the Flash Unit.", ["Study &e5&r different things.", "It harms nothing. It only stops them for five seconds, which is enough to walk away."])),
    ("p3", 10, B, 1.5, "backrooms:torn_page", "page_3", ["flash"], 60,
     ("它知道我知道了", "找到第三張。", ["走過 &e6&r 層。", "&c讀完這一張，它就會開始注意你。&r"]),
     ("It Knows That I Know", "Find page three.", ["See &e6&r levels.", "&cOnce you have read this one, it will start to notice you.&r"])),
    ("gaze", 12, B, 1.5, "minecraft:ender_eye", "gaze", ["p3"], 80,
     ("數到五", "撐過一次注視。", ["聽見心跳就&e停下來&r。可以轉頭，不能走。", "動了會掉理智，還會引來東西，但不會要你的命。它過幾分鐘會再來一次。", "有東西正在追你的時候，它不會看過來。"]),
     ("Count to Five", "Survive its gaze once.", ["When you hear the heartbeat, &estop&r. You may turn your head, but do not walk.", "Moving costs sanity and attracts something, but will not kill you. It will look again after a few minutes.", "It never looks while something is chasing you."])),
    ("p4", 14, B, 1.5, "backrooms:torn_page", "page_4", ["gaze"], 80,
     ("像布被拎起來", "找到第四張。", ["走過 &e8&r 層。"]),
     ("Like Cloth Being Lifted", "Find page four.", ["See &e8&r levels."])),
    ("anchor", 16, A, 1.5, "backrooms:reality_anchor", "reality_anchor", ["p4"], 100,
     ("釘住一小塊地方", "做出現實錨。", ["研究 &e7&r 種東西。", "開著的五分鐘裡，理智不會下降，它也看不見你。"]),
     ("Pin Down One Small Piece", "Build the Reality Anchor.", ["Study &e7&r different things.", "For five minutes your sanity does not drain and it cannot see you."])),
    ("p5", 18, B, 1.5, "backrooms:torn_page", "page_5", ["anchor"], 100,
     ("有點眼熟的字跡", "找到第五張。", ["走過 &e10&r 層。"]),
     ("Familiar Handwriting", "Find page five.", ["See &e10&r levels."])),
    ("frame", 20, A, 1.5, "backrooms:door_frame", "door_frame", ["p5"], 120,
     ("一個空的框", "做出折疊門框。", ["研究 &e9&r 種東西。這是最後一件。"]),
     ("An Empty Frame", "Build the Folding Door Frame.", ["Study &e9&r different things. This is the last device."])),
    ("will", 22, MID, 2.5, "backrooms:red_wallpaper", "will", ["frame", "p5"], 200,
     ("後室意志", "讓它閉上眼睛。", ["準備好：食物、滿電的&e閃光器&r和&e現實錨&r、&e出口定位器&r。", "", "- 站在根旁邊三秒，拔掉四條根。", "- 眼睛張開時停下來，或躲到柱子後面。", "- 地板變紅就離開。", "", "&a倒下不會死，也不會掉東西。&r隨時可以再來。"]),
     ("The Will of the Backrooms", "Make it close its eye.", ["Bring food, a charged &eFlash Unit&r and &eReality Anchor&r, and the &eExit Locator&r.", "", "- Stand beside a root for three seconds to pull it out. There are four.", "- When the eye opens, stand still or hide behind a pillar.", "- When the floor turns red, leave it.", "", "&aFalling does not kill you or cost you items.&r Try as often as you like."])),
    ("end", 25, MID, 2, "minecraft:white_bed", "end", ["will"], 100,
     ("第 1 天", "看看桌上的紙。", ["你回家了。", "", "&8從現在起，理智下降的速度減半。它不再看你了。&r"]),
     ("Day 1", "Read the page on the table.", ["You are home.", "", "&8From now on your sanity drains at half speed. It no longer looks at you.&r"])),
]


def write(w, NS):
    """資料檔：配方、進度、模型。貼圖在 gen_object_textures.py（STORY）。"""
    w(f"data/{NS}/recipe/research_desk.json", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": [" P ", "###", "# #"],
      "key": {"P": {"item": "minecraft:paper"}, "#": {"tag": "minecraft:planks"}}, "result": {"id": f"{NS}:research_desk", "count": 1}})
    w(f"data/{NS}/loot_table/blocks/research_desk.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:research_desk"}],
      "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    for a in ADV:
        w(f"data/{NS}/advancement/story/{a}.json", {"criteria": {"done": {"trigger": "minecraft:impossible"}}})
    for i in [*NAMES, "torn_page"]:
        w(f"assets/{NS}/models/item/{i}.json", {"parent": "minecraft:item/generated" if i in ("torn_page", "door_frame") else "minecraft:item/handheld", "textures": {"layer0": f"{NS}:item/{i}"}})

    def box(a, b, tex, up=None):
        f = {k: {"texture": tex} for k in ("north", "south", "east", "west", "up", "down")}
        if up: f["up"] = {"uv": [0, 0, 16, 16], "texture": up}
        return {"from": a, "to": b, "faces": f}
    el = [box([0, 11, 0], [16, 13, 16], "#wood"), box([1, 0, 2], [3, 11, 14], "#dark"), box([10, 1, 2], [15, 11, 14], "#wood"),
          box([11, 7, 1], [14, 10, 2], "#dark"), box([11, 2, 1], [14, 6, 2], "#dark"),
          box([5, 13, 3], [12, 13.2, 11], "#paper", "#plan"), box([1, 13, 10], [5, 15, 15], "#book"), box([13, 13, 11], [15, 14, 13], "#metal"),
          box([13.5, 14, 11.5], [14.5, 19, 12.5], "#metal"), box([10.5, 18, 10], [15, 20, 14], "#metal")]
    w(f"assets/{NS}/models/block/research_desk.json", {"parent": "minecraft:block/block", "ambientocclusion": False, "elements": el,
      "textures": {"wood": "minecraft:block/spruce_planks", "dark": "minecraft:block/dark_oak_planks", "paper": f"{NS}:block/blueprint", "plan": f"{NS}:block/blueprint",
                   "book": "minecraft:block/brown_terracotta", "metal": "minecraft:block/polished_blackstone", "particle": "minecraft:block/spruce_planks"}})
    w(f"assets/{NS}/models/item/research_desk.json", {"parent": f"{NS}:block/research_desk"})
    w(f"assets/{NS}/blockstates/research_desk.json", {"variants": {f"facing={f}": {"model": f"{NS}:block/research_desk", "y": y} if y else {"model": f"{NS}:block/research_desk"}
      for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})


def lang(L, idx, NS, T2S):
    pick = lambda en, zh: (en, zh, T2S(zh))[idx]
    for k, (en, zh) in MSG.items(): L[f"{NS}.{k}"] = pick(en, zh)
    for n, (zh, en) in PAGE.items(): L[f"{NS}.story.page.{n}"] = pick(en, zh)
    for i, (en, zh, ten, tzh) in NAMES.items():
        L[f"item.{NS}.{i}"] = pick(en, zh); L[f"item.{NS}.{i}.tip"] = pick(ten, tzh)
    L[f"item.{NS}.torn_page"] = pick("Torn Page", "撕下來的紙"); L[f"item.{NS}.torn_page.n"] = pick("Torn Page %s", "撕下來的紙・%s")
    L[f"block.{NS}.research_desk"] = pick("Research Desk", "研究桌")
