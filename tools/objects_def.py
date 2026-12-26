"""後室 Wiki 的物品（Object）資料。來源：docs/reference/objects.md（逐頁讀過 Wiki 正文整理）。

基本原則：功能與取得方式都照 Wiki；Wiki 沒寫、或遊戲裡做不到的才另外想辦法，並在「獲取」裡寫明。
O[n]   每一件 Object：名稱、一句話、功能 fn、副作用 side、獲取 get
M      材料與附屬物
P      不能帶走的物品與設施（方塊）
PLACES 直接放在世界裡的位置    SHOPS 攤販    LOOT 箱子（只有 Wiki 說在箱子裡的才放箱子）    RECIPES 做法
"""

O, M, P, PLACES = {}, {}, {}, []
EVERY = ["*"]
INDOOR = ["LIMINAL", "OFFICE", "HOTEL", "HOUSE", "HOSPITAL", "SCHOOL", "LIBRARY", "MALL"]


def o(n, tw, en, sprite, c1, c2, rarity, short, short_en, fn, side, get, fn_en, get_en, block=False, **kw):
    O[n] = dict(n=n, id=f"object_{n}", tw=tw, en=en, sprite=sprite, c1=c1, c2=c2, rarity=rarity, short=short, short_en=short_en,
                fn=fn, side=side, get=get, fn_en=fn_en, get_en=get_en, block=block, **kw)


def m(i, tw, en, sprite, c1, c2, short, short_en, rarity="c", **kw):
    M[i] = dict(n=0, id=i, tw=tw, en=en, sprite=sprite, c1=c1, c2=c2, rarity=rarity, short=short, short_en=short_en, **kw)


def put(what, spot, chance, levels=(), kinds=(), v=-1, lo=1, hi=1, lock=False):
    """放進世界：spot = floor 地上／corner 牆角／wall 牆上／table 桌面、箱頂／back 靠牆立著／embed 埋在牆裡；chance = 每區塊機率"""
    PLACES.append(dict(what=what, v=v, lo=lo, hi=hi, levels=[x if isinstance(x, str) else f"level_{x}" for x in levels],
                       kinds=list(kinds), spot=spot, chance=chance, lock=lock))


# =====================================================================================================
#  可以拿在手上的物品
# =====================================================================================================
o(1, "杏仁水", "Almond Water", "", 0, 0, "c", "", "",
  ["喝下去恢復理智與體力，一瓶大約等於一餐（600 大卡）。", "它也是後室的貨幣：攤販都收杏仁水。",
   "顏色變體：&7灰色&r最有飽足感；&a綠色&r含咖啡因，提神；&c紅色&r能治病，但會讓人疲倦。"],
  ["有些層級的杏仁水不乾淨（喝了會中毒）：先煮沸再喝。營火、熔爐，或丟一撮火鹽都行。", "紅色的八小時內最多喝一瓶。"],
  ["大多數層級都能找到散落的單瓶。Level 4 的噴泉與飲水機也有。"],
  "Restores sanity and food; one bottle is about a meal. It is also the currency of the Backrooms. Variants: grey fills you up, green has caffeine, red cures illness but tires you. On some levels it is tainted, so boil it first.",
  "Loose bottles on most levels.", vanilla="almond_water")
put("item:almond_water", "floor", 0.05, EVERY, hi=2)
put("item:almond_water_gray", "floor", 0.004, EVERY)
put("item:almond_water_green", "floor", 0.004, EVERY)
put("item:almond_water_red", "floor", 0.004, EVERY)

o(2, "層級鑰匙", "Level Keys", "key", 0xD0B060, 0x8A6A30, "r",
  "插進任何一扇門，轉三圈。門後就是這把鑰匙所屬的層級。", "Put it in any door and turn it three times. Behind the door is the level this key belongs to.",
  ["對著任何門按右鍵：通往鑰匙所屬的層級，不限次數。", "沒有門的層級：對著牆使用，牆面會浮現一扇門。", "拿著它站在水裡，它會指出自己屬於哪一層。"],
  ["來路不明的鑰匙可能通往危險的地方。"],
  ["一把鑰匙只會出現在它自己所屬的層級裡，而且極其罕見。", "Level 11 的「Stanley 鑰匙交易所」可以買賣，但你不能挑。"],
  "Use on any door to open it onto the key's own level, as often as you like. On levels without doors, use it on a wall. Hold it in water and it shows where it belongs.",
  "Extremely rare, and only ever on the level it belongs to. Stanley's Key Exchange on Level 11 buys and sells them.")
put("item:object_2", "corner", 0.0012, EVERY)

o(3, "驅笑劑", "Smiler Repellent", "flask", 0xE8F4FF, 0x5A8FD8, "r",
  "一小滴就能驅散二十米內的笑魘。", "One small drop drives off every Smiler within twenty metres.",
  ["右鍵灑一滴：20 米內的笑魘潰散、變得虛弱，一段時間內不敢靠近你。", "裝進滋水槍直接噴中笑魘：牠會永遠消失。"],
  ["對其他實體沒有用。"],
  ["極為稀少，零散出現在有笑魘的層級。", "黑市偶爾有貨。"],
  "Use it to scatter and weaken every Smiler within 20 metres. A direct hit from a squirt gun erases one for good. No effect on anything else.",
  "Very rare, on levels where Smilers live. Sometimes on the black market.", stack=8, drink=True, bottle=True)
put("item:object_3", "corner", 0.003, [1, 2, 3, 178, 500, 628])

o(4, "反歐幾里得裝置", "The Deuclidator", "device", 0x8A6A40, 0x40E0FF, "r",
  "扭曲空間，讓最遠五十米外的地方變得近在眼前。", "Bends space so that a place up to fifty metres away is right in front of you.",
  ["先裝燃料：副手拿鑽石（最好）、銅、史萊姆球（橡膠）、鐵或紙，按右鍵填入。", "對著遠處使用：你立刻到了那裡（最遠 50 米）。", "對準生物使用：把牠扭到半空或地下。"],
  ["每次都會噁心。一天用超過二十次會憂鬱，理智大幅下降。", "靠近現實清新劑時會失效。"],
  ["Level 5 的小型補給箱。"],
  "Load it with fuel from your off hand (diamond is best; copper, slimeballs, iron and paper also work). Aim far away to be there at once, or aim at a creature to fold it into the air or the ground. Causes nausea; over twenty uses a day causes despair.",
  "Small supply crates on Level 5.")

CANDY = [("銀舌頭", "Silver Tongue"), ("咀嚼子彈", "Chewing Bullets"), ("槍糖", "Gun Candy"), ("紙片人斯坦利", "Paper Stanley"),
         ("危害廢料", "Hazardous Waste"), ("天才糖", "Genius Candy"), ("杏仁薄荷糖", "Almond Mint")]
o(5, "糖果", "Candy", "candy", 0xFF8A20, 0x5A2A8A, "c",
  "B.N.T.G. 販售的一磅裝糖果。每一種的效果都不一樣。", "Candy sold by the pound by the B.N.T.G. Every kind does something different.",
  ["&6銀舌頭&r：說服力上升，攤販會算便宜一點。", "&6咀嚼子彈&r：失去觸覺，不會痛（畫面也不顯示你受了多少傷）。", "&6槍糖&r：手變成一把巧克力槍一分鐘，傷害極低。",
   "&6紙片人斯坦利&r：變成一張紙，可以鑽過縫隙。", "&6危害廢料&r：唾液變成強酸，近身攻擊會腐蝕對方。", "&6天才糖&r：你覺得自己變聰明了。其實沒有。", "&6杏仁薄荷糖&r：口氣清新。"],
  ["會上癮。", "紙片人效果結束時如果還在縫裡，會被擠死。危害廢料會先燙傷你自己。"],
  ["向 B.N.T.G. 商人購買（Level 10、Level 11）。"],
  "Silver Tongue: better prices. Chewing Bullets: no sense of touch. Gun Candy: your hand is a chocolate gun. Paper Stanley: fit through gaps, but be out in time. Hazardous Waste: acid spit. Genius Candy: you only feel clever. Almond Mint: fresh breath. Addictive.",
  "Buy it from B.N.T.G. traders on Levels 10 and 11.", stack=16, eat=True, variants=CANDY)

o(7, "記憶罐", "Memory Jars", "jar", 0xC8E0E8, 0xE0C080, "u",
  "空罐子打不開。當你身邊有人死去，它就會被記憶填滿。", "An empty jar will not open. When someone dies near you, it fills with their memories.",
  ["帶著空罐子，附近有生物死亡時會自動裝滿發光的記憶。", "顏色代表記憶：粉＝快樂、藍＝悲傷、紅＝暴力、綠＝淡然、紫＝膽怯、黃＝勇敢、黑＝實體。", "右鍵：在腦中播放這段記憶。拿在手上：周圍有威脅時，光球會撞擊玻璃警告你。"],
  ["暴力、悲傷和實體的記憶會傷害你的理智。"],
  ["Level 42；其他層級很罕見。", "用杏仁水跟 B.N.T.G. 交易，或在 Level 5 的拉霸機贏到。"],
  "Carry an empty jar and it fills when something dies near you. Pink is happy, blue sad, red violent, green calm, purple timid, yellow brave, black an entity's. Use it to relive the memory. Held in the hand, a full jar warns of nearby threats.",
  "Level 42; rarely elsewhere. Trade with the B.N.T.G., or win one at the Level 5 slot machines.", mem=True)
put("item:object_7", "floor", 0.02, [42])
put("item:object_7", "corner", 0.0006, EVERY)

o(8, "小檯燈", "Little Desk Lamp", "lamp", 0xF0E8B0, 0x4A5A6A, "u",
  "會自己走路的小檯燈，跟在你後面幫你照明。", "A little desk lamp that walks. It follows you and lights the way.",
  ["右鍵放下：它會跟著你走、照亮周圍。對它按右鍵收回。", "察覺到實體時，它會熄燈、站著不動，假裝自己是一盞普通的檯燈。", "被攻擊時會用強光致盲對方。"],
  ["燈裡有一個針孔攝影機。沒有人說過畫面傳去了哪裡。"],
  ["後室機器人科技批量發給 M.E.G.，再由 M.E.G. 在較低的層級分發。", "→ 到 M.E.G. 服務台（Level 1、4、11）領一盞，不用錢。"],
  "Put it down and it follows you, lighting the way. Near entities it goes dark and pretends to be an ordinary lamp; if attacked it blinds the attacker. There is a pinhole camera inside.",
  "Handed out free at M.E.G. desks (Levels 1, 4 and 11).")

o(9, "呆呆口香糖", "Gum-Gum", "gum", 0xFF9A30, 0xFFFFFF, "c",
  "強烈的柑橘味，非常好吃。千萬不要吃。", "A powerful citrus flavour. Delicious. Do not eat it.",
  ["嚼起來是強烈的柑橘味。就這樣。"],
  ["過一會兒喉嚨灼痛 → 手腳不聽使喚 → 昏厥，醒來後失去記憶（經驗與漿果記住的地點都會消失）。", "光暈抗病毒血清可以在發作前解掉。"],
  ["在 Level 201 的沙丘深處形成；Level 201 的自動販賣機也有賣。"],
  "Tastes of citrus. Later your throat burns, your limbs fail, and you black out and lose your memory. Halo Antiserum stops it.",
  "Forms deep in the dunes of Level 201.", stack=16, eat=True)
put("item:object_9", "floor", 0.03, [201], hi=3)

o(12, "告死裂片", "Death Shards", "shard", 0x2A2A30, 0xC0C0D0, "r",
  "感覺到你的恐懼，它就會碎裂，讓你看見自己的死亡。", "It shatters when it senses your fear, and shows you your own death.",
  ["帶在身上時，如果理智太低，它會自己碎裂。右鍵也會讓它碎掉。"],
  ["裂片飛進眼睛，你會看見自己怎麼死的。越害怕越嚴重。不會傷到身體。"],
  ["Wiki 沒有寫在哪裡能找到。", "→ 這裡改放在岩洞類層級的深處，極少見。"],
  "Shatters if your sanity is low, or when used. You see your own death; the more afraid you are, the worse it is. It does no physical harm.",
  "The wiki gives no location. Here it is placed, very rarely, in cave levels.")
put("item:object_12", "corner", 0.006, [8], ["CAVE"])

o(14, "聖甲蟲", "The Scarab", "scarab", 0x2A40A0, 0xE0C060, "r",
  "對著它低語，它會展開翅膀，亮起藍光整整一分鐘。", "Whisper to it and it opens its wings, shining blue for a full minute.",
  ["右鍵低語：展翅、嗡鳴、發出藍光一分鐘。喜歡黑暗的實體被照暈，其他實體被噪音趕走。", "再按一次：說聲謝謝，讓它休息。"],
  ["用過要休息兩小時（遊戲時間）。", "它屬於「失落一族」。外人使用是一種冒犯。"],
  ["從失落一族的屍體上取得（Level 8 等岩洞層級）。"],
  "Whisper to it (use): it shines and buzzes for one minute, stunning things that love the dark and driving off the rest. Then it must rest for two hours. It belongs to the Lost; outsiders using it is an insult.",
  "Found on the bodies of the Lost, in Level 8 and other caves.")

o(15, "火鹽", "Fire Salt", "shard", 0xFF8A30, 0xFFD080, "u",
  "擲出後碎裂燃燒。一小撮就能煮沸杏仁水。", "Throw it and it bursts into flame. A pinch boils almond water.",
  ["右鍵丟出：碎裂燃燒，造成燒傷。不會破壞後室的結構。", "丟進水裡會發熱：掉在那裡的杏仁水會被煮沸消毒。", "熔化後得到火油；多顆熔成大鹽錠，爆炸威力像 TNT。"],
  ["別放在自己腳邊。"],
  ["在後室最前面五個層級（Level 0～4）的角落自然形成，Level 0 比較少。", "大鹽錠與火油只能自己熔。"],
  "Throw it to start a fire; it never damages the structure. Throw it into water to boil almond water lying there. Melt it into fire oil, or fuse several into an ingot that explodes like TNT.",
  "Forms in corners of Levels 0 to 4, less often on Level 0.", stack=16)
put("item:object_15", "corner", 0.05, [1, 2, 3, 4], hi=3)
put("item:object_15", "corner", 0.012, [0], hi=2)

o(16, "皇家口糧", "Royal Rations", "ration", 0xC8A040, 0x7A2030, "e",
  "包著蠟的一小塊口糧。一口就完全飽足。", "A small wax-wrapped block. One bite fills you completely.",
  ["不管吃多少都會完全飽足，而且兩天內不會餓。省著吃，一塊可以吃很久（30 口）。", "吃的時候感到極度的幸福。"],
  ["極度上癮：身上還有的時候，你會忍不住再吃。", "之後好幾天，其他食物都不再讓你滿足。"],
  ["任何地方都可能有，在最不起眼的位置。真正的千載難逢。"],
  "Any amount fills you completely and you will not be hungry for two days. One block holds 30 bites. Violently addictive, and for days no other food satisfies.",
  "Could be anywhere, in the least noticeable spot. Once in a lifetime.", eat=True, dur=30)
put("item:object_16", "corner", 0.0003, EVERY)

o(17, "寂靜汁液", "Liquid Silence", "flask", 0x15131A, 0x3A3448, "r",
  "吸收並儲存聲音的黑色液體。通電就會一次放出來。", "A black liquid that absorbs and stores sound. Electricity lets it all out at once.",
  ["帶在身上：30 米內的實體感到恐懼、不敢靠近。", "蹲下右鍵丟出：驅散落點附近的實體。", "拿著它碰電源插座：所有聲音一次放出，威力等於手榴彈。", "可以做成無聲鞋。"],
  ["你自己也會感到恐懼，理智持續下降。不要喝。"],
  ["只能從「尖噬怪」（Entity 97，Level 93）身上取得。", "也可以跟 B.N.T.G. 交易。"],
  "Carrying it frightens everything within 30 metres, you included. Sneak-use to throw it. Touch it to a power outlet and it goes off like a grenade. Used to make silent boots.",
  "Only from Shriekers (Entity 97) on Level 93, or by trade with the B.N.T.G.", stack=16, drink=True, bottle=True)

o(19, "滋水槍", "The Squirt Gun", "squirt", 0x40A0FF, 0xFFD040, "u",
  "塑膠玩具水槍，可以裝任何液體。效果看你裝什麼。", "A plastic toy that takes any liquid. What it does depends on what you load.",
  ["副手拿液體按右鍵裝填；之後按右鍵發射。蹲著按＝射進自己嘴裡。", "水：只能滅火。&f杏仁水&r：傷害較弱的實體。&f腰果水&r：強化實體。&f驅笑劑&r：消滅笑魘。", "&f火油&r：點燃。&f液態痛苦&r：持續傷害。&f記憶汁&r：對別人沒用，喝到的人會失憶。"],
  ["別把腰果水射進自己嘴裡。"],
  ["Level 31 的拱廊、Level 33 的商店、Level 40 的儲藏室。"],
  "Hold a liquid in your off hand and use to fill, then use to fire; sneak-use squirts your own mouth. Almond water hurts weaker entities, cashew water strengthens them, repellent erases Smilers, fire oil ignites, liquid pain eats away.",
  "Arcades on Level 31, shops on Level 33, storage rooms on Level 40.")
put("item:object_19", "table", 0.02, [31, 33, 40])

o(20, "瑞薩毒氣", "Rixa Gas", "canister", 0xD86060, 0x3A3A3A, "r",
  "會追著熱源飄的致命毒氣。", "A lethal gas that drifts towards body heat.",
  ["右鍵丟出：噴成一團氣體，自動飄向最近的活物，持續造成致命傷害。"],
  ["最近的活物可能就是你。丟出去就跑。"],
  ["無羈者（B.N.T.G. 以外的武裝組織）專用，市面上買不到。", "傳言的配方：悲屍淤泥＋腰果水（或液態痛苦）。&7合成&r"],
  "Throw it to release a cloud that hunts the nearest warm body and kills it. That may be you, so run.",
  "Rumoured recipe: wretch sludge plus cashew water or liquid pain (craft).", stack=4)

o(23, "爆團彈", "Clumpshot", "shell", 0xC03020, 0xE0B040, "u",
  "霰彈。穿透之後才在體內起爆，專門用來對付肢團。", "Shotgun shells that detonate inside the target. Made for Clumps.",
  ["放在身上，用霰彈槍發射。", "對肢團（Entity 5）傷害極高，其他目標普通。"],
  ["需要霰彈槍。"],
  ["Level 11 的麥芽糖市場：1ℬ 買 24 包。", "Level 650 也找得到（發源地）。"],
  "Fire them from a shotgun. Devastating against Clumps (Entity 5), ordinary against the rest.",
  "The Maltose Market on Level 11, 24 packs for 1ℬ. Also Level 650.", stack=64)
put("item:object_23", "floor", 0.02, [650], lo=4, hi=12)

MASKS = [("科隆比納", "Colombina"), ("包塔", "Bauta"), ("潘塔隆", "Pantalone"), ("沃爾托", "Volto"), ("基茨訥", "Kitsune"), ("阿萊基諾", "Arlecchino"),
         ("巴斯金", "Buskin"), ("奧尼", "Oni"), ("薩科", "Sacco")]
o(24, "牆面具", "Wall Masks", "mask", 0xE8E0D0, 0x2A2A2A, "r",
  "拴在牆上的面具。戴上之後，它會貼住你的臉。", "Masks bolted to the walls. Put one on and it holds on to your face.",
  ["戴上：攻擊力與速度大幅上升。越高階的面具越強。", "&f初級&r：沃爾托、基茨訥、阿萊基諾。&b卓越&r：科隆比納、包塔、潘塔隆。&c禁忌&r：巴斯金、奧尼、薩科。"],
  ["產生殺戮的衝動，理智不斷下降，直到你殺死什麼東西為止。", "面具摘不下來。喝杏仁水可以遏制衝動、讓它鬆開；禁忌級的非常難摘。"],
  ["用螺絲拴在 Level 0、68、74、177 的牆上，要用鎬子或斧頭這類工具才能撬下來。"],
  "Wearing one makes you stronger and faster, with an urge to kill that eats your sanity until you do. It will not come off until you drink almond water. Forbidden masks (Buskin, Oni, Sacco) are the hardest to remove.",
  "Bolted to walls on Levels 0, 68, 74 and 177. Pry them off with a pickaxe or an axe.", equip="head", variants=MASKS)
put("item:object_24", "wall", 0.012, [68, 74, 177], lock=True)
put("item:object_24", "wall", 0.002, [0], lock=True)

o(25, "巴別潤唇膏", "Babel Balm", "balm", 0xD04040, 0xE8E0D0, "u",
  "塗在嘴唇上，聽你說話的人都能聽懂。", "Put it on your lips and whoever listens to you will understand.",
  ["右鍵塗抹：十分鐘到一小時內，能和說任何語言的人溝通——例如 Level 11 說外語的攤販。", "嘴唇會發出微光。也真的很滋潤。一條可以用八次。"],
  ["對實體無效。"],
  ["Level 0、3、4、11。"],
  "For ten minutes to an hour you can talk with anyone in any language, such as the foreign traders on Level 11. Does not work on entities. Eight uses.",
  "Levels 0, 3, 4 and 11.", dur=8)
put("item:object_25", "floor", 0.008, [3, 4, 11])
put("item:object_25", "corner", 0.003, [0])

o(26, "女郎的墨水", "Lady's Ink", "inkpot", 0x101018, 0x7A1F3A, "r",
  "用它寫下的字，會立刻消失。", "Anything written with it vanishes at once.",
  ["副手拿著有字的東西（成書、命名過的物品）按右鍵：上面的字會被刪除。成書變回空白的書。"],
  ["你自己也記不得剛才寫了什麼。"],
  ["Wiki 的這一頁被它自己刪空了，沒有地點。", "→ 這裡改放在圖書館類層級的書桌上，極少見。"],
  "Hold something with writing on it in your off hand and use the ink: the writing is gone, and so is your memory of it.",
  "The wiki page erased itself, so there is no location. Here it is placed, rarely, in library levels.")
put("item:object_26", "table", 0.01, [5], ["LIBRARY"])

o(27, "……各得所需", "...To Each According to Their Needs", "relic", 0xE0B840, 0xC03040, "r",
  "你完成了某件重要的事。口袋裡就多了它。", "You finished something important, and it was simply in your pocket.",
  ["右鍵閱讀背面的字。它不會給你任何力量，只是證明你做到了。"],
  [],
  ["完成重要的事情之後自己出現在身上（遊戲裡：達成進度時有機會得到）。"],
  "Use it to read the back. It gives you nothing but proof that you did it.",
  "Appears on you after you accomplish something (completing advancements).", stack=16)

MILK = [("原味", "Plain"), ("草莓", "Strawberry"), ("巧克力", "Chocolate"), ("抹茶", "Matcha"), ("香蕉", "Banana"), ("香蕉", "Banana")]
o(28, "幸運豆奶", "Lucky O' Milk", "milk", 0xF3EEDC, 0x3C9A48, "u",
  "扭蛋機裡掉出來的瓶裝豆奶。黃色的那瓶，最好先加熱。", "Bottled soy milk from a capsule machine. Heat the yellow one first.",
  ["&f原味&r：好喝。&d草莓&r：咖啡因。&6巧克力&r：緩解背痛。&a抹茶&r：鎮靜，治失眠。&e香蕉&r：好喝。",
   "&e運氣款&r：外表跟香蕉口味一模一樣。&c越熱越幸運，越冷越不幸&r。", "加熱：拿著它對營火、火或點燃的熔爐按右鍵。"],
  ["黃色的請一律加熱到 71℃ 再喝。機器供應的是冷的。"],
  ["Level 4 的扭蛋機。不用錢，也沒有插電。"],
  "Strawberry has caffeine, chocolate eases back pain, matcha calms. The luck flavour looks exactly like banana: hot brings luck, cold brings misfortune. Heat yellow bottles on a campfire, fire or lit furnace.",
  "The capsule machines on Level 4. Free.", stack=16, drink=True, bottle=True, nut=3, sat=0.5, variants=MILK)

o(29, "3D 視覺眼鏡", "3D Vision Glasses", "glasses", 0x2A2A2A, 0xD03030, "u",
  "戴上之後，你會從自己的身後看見自己。", "Put them on and you see yourself from behind.",
  ["戴在頭上：變成第三人稱視角，視野更廣、看得更清楚（黑暗中也是）。"],
  ["剛戴上和剛摘下時會頭暈。"],
  ["Level 290、68 的角落或椅子下；有時在 Level 25、40。"],
  "Worn on the head, you see in third person, wider and clearer, even in the dark. Dizzying when put on or taken off.",
  "Corners and under chairs on Levels 290 and 68; sometimes 25 and 40.", equip="head")
put("item:object_29", "corner", 0.02, [290, 68])
put("item:object_29", "corner", 0.006, [25, 40])

o(30, "油膩棉花糖", "Greasy Marshmallows", "marshmallow", 0xF4EEE0, 0xD8C8A0, "c",
  "融化後再吃。沒融化的會像水泥一樣沉在胃裡。", "Melt it before you eat it. Unmelted, it sits in your stomach like cement.",
  ["拿著它對火把、蠟燭、火或營火按右鍵，整疊一起融化，再吃：補充能量、動作變快。"],
  ["沒融化就吃：疲勞、變慢。香味會引來實體。", "短時間內吃超過 30 顆頭痛胃痛；50 顆皮膚變得鬆軟；100 顆，你就變成棉花糖了。"],
  ["任何層級都有。"],
  "Melt it on a fire first, then it gives energy; raw it makes you heavy and slow. The smell draws entities. Over 30 hurts, 50 softens your skin, and at 100 you become one.",
  "Any level.", stack=64, eat=True)
put("item:object_30", "floor", 0.006, EVERY, lo=2, hi=6)

o(31, "通靈板", "Ouija Board", "board", 0x2A2018, 0xE0D0A0, "r",
  "想著一位逝去的朋友，和他說話。", "Think of a friend who has died, and speak with them.",
  ["右鍵：指針會自己動起來，回答你。持續約十到十五分鐘，之後要等好幾個小時。", "對話能帶來一點安慰。"],
  ["回答你的不一定真的是他。"],
  ["Level 11「女神之饋贈」店鋪（地下室）。"],
  "Use it and the planchette answers for a while; then nobody answers for hours. It is comforting. It may not really be them.",
  "The Goddess's Gift shop on Level 11.")

o(32, "現實清新劑", "Reality Fresheners", "spray", 0x70D0C0, 0xF0F0F0, "u",
  "芒果味。插上電，附近流動的現實就會停下來。", "Mango scented. Plug it in and the shifting reality nearby holds still.",
  ["右鍵啟動（需要電池，或站在電源插座旁）：附近的實體暈眩、虛弱、走不動。", "同時讓附近的異常物品失效：反歐幾里得裝置、赫爾墨斯裝置、瓶裝閃電……"],
  ["你自己的異常物品也會失效。"],
  ["Level 3 的後室裝修公司員工腰帶上都掛著一罐。直接跟他要，他會給你。"],
  "Needs a battery or a nearby outlet. Entities close by turn dizzy, weak and slow, and anomalous objects stop working, yours included.",
  "On the belt of every Backrooms Remodeling Co. employee on Level 3. Just ask.")

PETS = [("鳥", "Bird"), ("貓", "Cat"), ("狗", "Dog"), ("壁虎", "Gecko"), ("倉鼠", "Hamster"), ("兔子", "Rabbit")]
o(33, "機械寵物", "Robotic Pets", "robopet", 0xB0B8C0, 0xFF5050, "u",
  "後室機器人科技的機械寵物。肚子裡還能放東西。", "Robot pets by Backrooms Robotics. There is storage in the belly.",
  ["右鍵放出來：跟著你走。空手右鍵：打開腹部的儲物格（9 格）。蹲下右鍵：收回。", "&f鳥&r：偵查，標出附近的實體。&f貓&r：給你夜視，分散實體的注意力。&f狗&r：聞出遠處的實體與物資。",
   "&f壁虎&r：貼牆蹲下能跟著爬牆。&f倉鼠&r：看著它讓人安心。&f兔子&r：讓你跳得更高。"],
  ["每三天要充一次電：拿電池對它按右鍵，或收回後插插座。"],
  ["在 Level 1、11 的後室機器人科技終端機訂購（用杏仁水付款）。"],
  "Put it down and it follows you. Empty hand opens its belly (9 slots); sneak-use picks it up. Birds scout, cats give night vision and distract, dogs sniff out entities and supplies, geckos climb, hamsters calm you, rabbits help you jump. Recharge every three days.",
  "Order from the Backrooms Robotics terminals on Levels 1 and 11.", variants=PETS)

o(34, "盒式錄音機", "Cassette Recorder", "radio", 0x3A3A40, 0xD8A040, "r",
  "播放的時候，三米內大多數實體都會安靜下來。", "While it plays, most entities within three metres grow calm.",
  ["右鍵播放／暫停。一首歌兩到五分鐘，期間 3 米內的實體變得溫順。"],
  ["對極端攻擊性的強大實體無效。"],
  ["「音樂家」（Entity 137，Level 128）會把它送給正在掙扎的流浪者：在你理智很低的時候去找它。"],
  "Use it to play or pause. Entities within three metres turn docile while the song lasts. The most violent ones do not care.",
  "A gift from the Musician (Entity 137, Level 128) to wanderers who are struggling. Visit when your sanity is low.")

VIALS = [("綠松石晶體", "Turquoise crystal"), ("紫色晶體", "Purple crystal"), ("寶石紅晶體", "Ruby crystal"), ("瑪瑙黑晶體", "Onyx crystal"),
         ("深海軍藍晶體", "Navy crystal"), ("石英白晶體", "Quartz crystal")]
o(35, "暗黑修復瓶", "Dark Restoration Vials", "vial", 0x0B0A0E, 0x6B4FA0, "r",
  "黑色液體裡沉著一塊晶體。喝之前，先看清楚它的顏色。", "There is a crystal in the black liquid. Look at its colour before you drink.",
  ["&3綠松石&r：抑制疾病、加速恢復。", "&5紫&r：撕裂內臟。", "&c寶石紅&r：體溫升高、恢復耐力。", "&8瑪瑙黑&r：傷口立刻癒合，然後開始結晶。會死。", "&9深海軍藍&r：暈眩、愉快、成癮。", "&f石英白&r：變成實體。"],
  ["除了綠松石和寶石紅，都不要喝。"],
  ["綠松石：Level 143。紫：Level 205、260、299。寶石紅：Level 158。深海軍藍：Level 197。", "瑪瑙黑：所有層級都有。石英白：極少。"],
  "Turquoise suppresses illness and speeds recovery. Purple tears you apart. Ruby restores stamina. Onyx heals, then crystallises you to death. Navy is pleasant and addictive. Quartz turns you into an entity.",
  "Turquoise: Level 143. Purple: 205, 260, 299. Ruby: 158. Navy: 197. Onyx: anywhere.", stack=8, drink=True, bottle=True, variants=VIALS)
for _lv, _v in ((143, 0), (205, 1), (260, 1), (299, 1), (158, 2), (197, 4)):
    put("item:object_35", "corner", 0.03, [_lv], v=_v)
put("item:object_35", "corner", 0.0015, EVERY, v=3)
put("item:object_35", "corner", 0.0001, EVERY, v=5)

o(36, "精神紐帶", "Mental Link", "scarab", 0xE8D8F0, 0xC070C0, "r",
  "一頂鑲著寶石的小帽子。是給刺劍水母戴的。", "A tiny jewelled hat. It is made for a Rapier Jelly.",
  ["對著野生的刺劍水母（Entity 600）按右鍵：替牠戴上，牠就會成為你的同伴，並在你腦中說話。", "帽子會隨情緒變色：粉＝快樂、藍＝悲傷、黃＝恐懼、紫＝激動。"],
  ["對人和其他實體都沒有用。"],
  ["石英象限，或隨機散落在 Level 3 以後的層級。"],
  "Use it on a wild Rapier Jelly (Entity 600) and it becomes your companion, speaking in your mind. The hat changes colour with its mood.",
  "Scattered at random from Level 3 onwards.")
put("item:object_36", "floor", 0.0012, [3, 4, 5, 6, 7, 8, 9, 11, 13], ["LIMINAL", "CONCRETE", "INDUSTRIAL", "OFFICE", "HOTEL"])

o(37, "星形糖", "Star Candy", "star", 0xFFD040, 0xFF70B0, "u",
  "夜裡會發光的糖。無面靈和獵犬都喜歡。", "Candy that glows at night. Facelings and Hounds love it.",
  ["吃：恢復體力、鎮靜、治一點輕傷。", "對無面靈或獵犬按右鍵餵食：牠會變得溫順。", "五顆加一瓶杏仁水可以煮成星形糖汁。"],
  ["經常過量會上癮。"],
  ["Level 1 的箱子裡。"],
  "Restores stamina, calms you and heals small wounds. Feed one to a Faceling or a Hound to tame its temper. Five plus almond water make star syrup. Addictive in excess.",
  "In the crates of Level 1.", stack=32, eat=True, nut=2, sat=0.6, light=True)

o(38, "紅白光", "Red-White Light", "lamp", 0xFF4040, 0xF0F0F0, "c",
  "碰一下食物：變紅就別吃。", "Touch it to food. If it turns red, do not eat it.",
  ["副手拿食物，按右鍵：有有害微生物時棒子會變紅。一次性。", "測不出毒素和輻射。"],
  ["野外撿到的不是真品，而是會散播病毒的「G9hS54」。別用。"],
  ["M.E.G. 服務台每天免費發放。"],
  "Hold food in your off hand and use the stick: red means harmful microbes. Single use; cannot detect toxins or radiation. Ones found in the wild are fakes that infect you.",
  "Free at M.E.G. desks, every day.", stack=64)
put("item:object_38", "floor", 0.002, [522, 1, 4], v=-2)

o(39, "無限之書", "The Infinite Book", "book", 0x2A3A6A, 0xE0C060, "e",
  "翻開它，書就不見了。因為你在書裡面。", "Open it and the book is gone, because you are inside it.",
  ["右鍵翻開：你被吸進書中的循環——一間接一間、一模一樣的閱覽室。書架上有書可以看。"],
  ["書會消失。大約三分鐘後，故事講到你走出去的地方，你才會離開。"],
  ["Level 190 走廊的桌上。"],
  "Open it and you are drawn into an endless run of identical reading rooms. You walk out when the story says so, after about three minutes. The book is gone.",
  "On tables in the hallways of Level 190.")
put("item:object_39", "table", 0.012, [190])

o(40, "後室 TCG", "Backrooms TCG", "cardpack", 0xF0C030, 0xD03030, "c",
  "後室主題的集換式卡牌。沒有人知道是誰印的。", "Backrooms trading cards. Nobody knows who prints them.",
  ["右鍵拆開：得到層級、實體或物品的卡片，有四種稀有度。"],
  [],
  ["到處都是。", "皇家口糧的盒子裡、屍體的公事包裡也有。"],
  "Open it for level, entity and object cards in four rarities.",
  "All over the place.", stack=16)
put("item:object_40", "floor", 0.006, EVERY)

BOLT = [("藍", "Blue"), ("人造", "Artificial"), ("黑", "Black")]
o(42, "瓶裝閃電", "Bottled Lightning", "bottle", 0xFFF6A0, 0x6FA8FF, "r",
  "裝在瓶子裡的閃電。會找上最近的導體。", "Lightning in a bottle. It goes for the nearest conductor.",
  ["右鍵丟出：打碎時劈向最近的生物。", "&9藍&r：最常見，致命。&f人造&r：會走金屬，也可以拿來安全地替裝置充電（副手拿裝置）。&8黑&r：十倍威力。"],
  ["蹲著使用＝自己拔掉瓶塞。最近的導體就是你。", "黑色的放在身上可能自己爆炸。"],
  ["大多數層級都有，但十分稀有。"],
  "Throw it and the bolt strikes the nearest living thing. Blue is lethal; artificial follows metal and can safely charge a device in your off hand; black is ten times stronger and may explode by itself.",
  "Most levels, very rare.", stack=4, variants=BOLT, light=True)
put("item:object_42", "corner", 0.0015, EVERY)

o(43, "塔羅牌組", "Tarot Cards", "tarot", 0x4A2A6A, 0xE0C060, "r",
  "自己洗牌的塔羅牌。抽到的那張，要大聲唸出來。", "A deck that shuffles itself. Read the card you draw aloud.",
  ["右鍵抽一張；20 秒內再按一次＝大聲唸出來，牌就會生效。", "22 張大牌各有不同效果。正位是好事，逆位是壞事。", "例：&f皇帝&r給你一把手槍；&f戰車&r十分鐘無敵；&f星星&r指出出口；&f死神&r把壞狀態變成好的；&f世界&r時間停止十秒。"],
  ["20 秒內沒唸出來，牌會燒起來。", "用過之後，牌盒四十八小時打不開。"],
  ["Level 11 等處的桌椅上。"],
  "Use it to draw, then use again within 20 seconds to read the card aloud. Each of the 22 major arcana does something different: good upright, bad reversed. Fail to read it and it burns. The deck then stays shut for 48 hours.",
  "On tables and chairs, on Level 11 and elsewhere.")
put("item:object_43", "table", 0.004, [11], ["CITY", "HOTEL"])

o(44, "腰果水", "Cashew Water", "bottle", 0xF0E6C8, 0xB8862F, "c",
  "看起來像杏仁水，但不是杏仁味。對人是劇毒。", "Looks like almond water but does not smell of almonds. Deadly to people.",
  ["蹲下右鍵丟出：氣味引來實體，可以當誘餌。", "對實體按右鍵餵食：牠會大幅增強——留著餵你的同伴。", "和杏仁水混合，會變成普通的水。"],
  ["喝下去幾乎必死：全身發冷、窒息。", "帶在身上，氣味也會引來實體。"],
  ["實體很少的層級，零散單瓶。", "也可以向 B.N.T.G. 購買。"],
  "Drinking it is almost certain death. Entities love it: throw it (sneak-use) as bait, or feed it to one to make it far stronger. Mixed with almond water it becomes plain water.",
  "Loose bottles on levels with few entities, or from the B.N.T.G.", stack=16, drink=True, bottle=True)
put("item:object_44", "floor", 0.012, [3, 4, 6, 10, 12, 13, 37], ["OFFICE", "HOUSE", "FIELD"])

o(45, "阿里阿德涅之弦", "Ariadne's String", "string", 0xD04040, 0x40A0D0, "e",
  "握著它，你就知道出口、基地和危險的方向。", "Hold it and you know the way to exits, bases and danger.",
  ["拿在手上：顯示最近的出口、基地與危害的方向和距離。", "丟不掉。它總會回到主人手裡。"],
  [],
  ["不能交易。製圖者共和國持有幾條。", "你也可能自己得到：在 Level 85 頭暈，或在 Level 313 睡著（遊戲裡：理智很低時）切出——醒來時手裡握著它。"],
  "Hold it to see the direction and distance of the nearest exit, base and hazard. It cannot be dropped.",
  "Cannot be traded. Grow dizzy on Level 85, or fall asleep on Level 313 (very low sanity there), and you may wake up elsewhere holding it.")

o(46, "銀舌", "Silver Tongue", "tongue", 0xD8D8E0, 0x8A8A98, "e",
  "含在口中，你就能說服任何人。", "Hold it in your mouth and you can persuade anyone.",
  ["右鍵含住：五分鐘內攤販給你極低的價格，附近會說話的實體也會相信你、不攻擊你。"],
  [],
  ["世上只有一件，由「七月先生」隨身攜帶。遊戲裡沒有七月先生。", "→ 這裡改成黑市以極高的價格出售，每天限一件。"],
  "For five minutes traders give you rock-bottom prices and entities that can speak will believe you.",
  "Unique, carried by Mr. July, who is not in the game. Here the black market sells it at a very high price.")

o(48, "液態痛苦", "Liquid Pain", "vial", 0x8A0F18, 0xD8D0C8, "r",
  "某個人的痛苦，濃縮成一小瓶。", "Someone's pain, distilled into a small vial.",
  ["裝進滋水槍當彈藥；蹲下右鍵可以整瓶丟出。", "藍凝膠電池的電解質。", "調整赫爾墨斯裝置的範圍：副手拿著它，對裝置按右鍵。", "混進杏仁水，就成了毒藥。"],
  ["喝下去，它會從內部侵蝕你，直到死亡。只有光暈抗病毒血清救得了你。"],
  ["Level 46、800、986 等少數層級。", "黑市也有。"],
  "Squirt gun ammunition, electrolyte for blue gel batteries, and the way to adjust a Hermes Device's range. Drinking it kills from the inside; only Halo Antiserum helps.",
  "Levels 46, 800 and 986, or the black market.", stack=8, drink=True, bottle=True)
put("item:object_48", "corner", 0.015, [46, 800, 986], hi=2)

o(49, "壓縮立方", "Compression Cube", "cube", 0x8A9098, 0x40C0E0, "r",
  "按住兩面，丟出去。一秒後，四米見方的東西都會被壓扁。", "Press two faces and throw. A second later, four cubic metres are crushed.",
  ["右鍵按下啟動，再按右鍵丟出：展開成 4×4×4 米，把裡面的一切壓成一塊再摺回來。", "壓到東西之後，按四次右鍵釋出殘骸，清空了才能再用。"],
  ["啟動後兩秒內沒丟出去，被壓扁的就是你。", "對笑魘這種沒有實體的東西、或大於四米的東西無效。"],
  ["後室機器人科技賣給 M.E.G. 與 B.N.T.G. 前哨（終端機可訂購）。", "也可以用 Level 2 的廢金屬自製。&7合成&r"],
  "Use once to arm, again to throw. It unfolds to 4×4×4 metres, crushes everything inside and folds back. Then use four times to empty it. If you do not throw it in time, it crushes you. No effect on Smilers or anything over four metres.",
  "Order from Backrooms Robotics, or craft it from Level 2 scrap steel.")

o(51, "一些口袋", "Some Pockets", "pocket", 0x80E0FF, 0x8A8A98, "e",
  "碰到什麼，就收進去什麼。裡面的時間是停止的。", "Whatever it touches goes inside. Time stands still in there.",
  ["右鍵打開：巨大的儲物空間，共四頁、每頁六排。蹲下右鍵翻頁。"],
  ["持有者不應該再踏進 Level 9。鄰里守望記得你。"],
  ["Level 9：窗子發光的屋子裡，保險箱或珠寶盒中。", "拿走之後會驚動「鄰里守望」——你有八分鐘逃到 Level 10。"],
  "Use it to open a huge store: four pages of six rows. Sneak-use turns the page. After you own it, never go back to Level 9.",
  "In a safe in a house with glowing windows on Level 9. Taking it alerts the Neighborhood Watch; you have eight minutes to reach Level 10.")

o(55, "信", "The Letter", "letter", 0xF0E8D8, 0x7A1A2A, "e",
  "右下角是你親人的名字。", "In the corner is the name of someone you love.",
  ["右鍵打開：一片白光，你聽見親人的聲音，然後在安全宜居的層級醒來（多半是 Level 48）。", "你會永久地好受一點（生命上限略增）。"],
  ["一生只有一次。"],
  ["沒有辦法去找它。當你陷入極度的痛苦時，它會自己出現在你的口袋裡。"],
  "Open it: white light, a loved one's voice, and you wake somewhere safe, usually Level 48. You feel better for good. Once in a lifetime.",
  "You cannot look for it. In your deepest despair it appears in your pocket.")

o(56, "後室終極食譜", "The Ultimate Cookbook", "book", 0xD84030, 0xF0E0C0, "u",
  "教你用後室的東西做出像樣的飯。", "How to make a proper meal out of what the Backrooms has.",
  ["右鍵閱讀食譜：皇家口糧奶昔、火鹽雞尾酒、記憶汁、豆奶冰淇淋、炸蜘蛛、星形糖汁。", "所有料理都能在工作台上製作。"],
  [],
  ["原本在 Level 3 的柵欄門後；後來複本散發到各個層級。"],
  "Read it for recipes: royal shake, fire salt cocktail, memory juice, milk ice cream, fried spider, star syrup. All can be crafted.",
  "Originally behind a barred door on Level 3; copies have spread everywhere.")
put("item:object_56", "table", 0.01, [3])
put("item:object_56", "table", 0.0015, EVERY)

o(57, "深紅地圖", "Crimson Map", "map", 0xA02030, 0xE8D8B0, "r",
  "畫著你所在的這一層。紅點是你。", "It shows the level you are on. The red dot is you.",
  ["拿在手上：顯示目前層級的平面圖與你的位置。換了層級會自己重畫。"],
  ["在少數層級完全無效（上面只寫著「你沒時間了」）。"],
  ["深紅大教堂的工法：深紅森林的樹皮 → 煮五分鐘 → 晾乾 → 用金屬刷刮平。", "&7營火煮深紅樹皮 → 熔爐或營火烘乾 → 和刷子合成&r", "樹皮：Level 77、65、39 等森林層級地上。"],
  "Hold it to see the floor plan of the current level and your position. It redraws itself on a new level, and fails on a few.",
  "Boil crimson bark on a campfire, dry it, then scrape it with a brush (craft). Bark lies on the ground of forest levels.")

o(59, "祈禱杯", "Prayer Glass", "cup", 0xC8E8F0, 0xE0C060, "e",
  "不是你喝它，是它喝你。", "You do not drink from it. It drinks from you.",
  ["右鍵：杯子會吸飲你的唾液與脊髓液。"],
  ["虛弱、口渴、疼痛，理智下降。杯子常常會碎。", "據說很多人同時使用很多只，能召喚「第一危險」。"],
  ["全後室只剩大約六只。極度罕見。"],
  "Use it and it sips your saliva and spinal fluid. That is all it does. It often breaks.",
  "About six are left in the whole of the Backrooms.")
put("item:object_59", "table", 0.00008, EVERY)

o(63, "鴨子拖鞋", "Duck Slippers", "slippers", 0xF0D040, 0xF08020, "u",
  "會不定時嘎嘎叫的拖鞋。在黑暗裡一定會叫。", "Slippers that quack now and then. In the dark they always do.",
  ["穿在腳上：很舒服，走路快一點。會呱呱叫。"],
  ["叫聲會引來實體，而且越來越讓人煩躁。"],
  ["鴨室的市集；Level 4 的 Omega 基地也有人擺攤賣。"],
  "Comfortable. They quack at random, and always in the dark, which draws entities and wears on your nerves.",
  "The duck stall on Level 4.", equip="feet")

o(64, "臨終低語", "Whispers of the Dying", "earpiece", 0x3A3A3A, 0xC02020, "u",
  "紅色掛繩的單邊耳機。裡面是一個流浪者最後的錄音。", "A single earpiece on a red cord, with a wanderer's last recording.",
  ["右鍵播放下一段錄音：從他剛到這裡，直到他死去。", "應該交給 M.E.G.：拿著它對服務台按右鍵，會得到酬謝。"],
  ["噁心、恐慌，還會讓你想去救那個早已死去的人。"],
  ["多數室內層級，尤其是 Level 5。"],
  "Use it to play the next recording, from arrival to death. Hand it in at an M.E.G. desk for a reward. Causes nausea, panic and an urge to save someone long dead.",
  "Indoor levels, especially Level 5.")
put("item:object_64", "floor", 0.006, [5])
put("item:object_64", "floor", 0.002, [1, 4, 13], INDOOR)

o(66, "利維坦之牙", "Leviathan's Tooth", "tooth", 0xE8E0C8, 0x8A2020, "e",
  "刻下自己和所愛之人的名字。", "Carve your own name, and the name of the one you love.",
  ["在鐵砧上把命名牌取名為你所愛的人，放在副手，按右鍵。", "如果你的愛足夠堅定（理智很高）：你會回家，而那個人代替你死去。"],
  ["如果不夠堅定，它會取走你最珍貴的東西。"],
  ["B.N.T.G. 的珍藏。只有抽選才有機會接近它：Level 226 的抽獎箱。"],
  "Name a name tag after the one you love on an anvil, hold it in your off hand and use the tablet. If your love is firm (high sanity) you go home and they die in your place. If not, it takes what you treasure most.",
  "A B.N.T.G. treasure. Only a raffle gets you near it (Level 226).")

CHOC = [("原味", "Plain"), ("摩卡", "Mocha"), ("超濃白巧", "Extra-rich White")]
o(67, "巧克力排", "Chocolate Bars", "bar", 0x6A3A1A, 0xE8C040, "c",
  "讓你快樂。所有甜蜜終將變苦。", "It makes you happy. All that is sweet turns bitter in the end.",
  ["吃：快樂、有精神，反應與動作變快。摩卡更快，白巧克力更快樂。"],
  ["一天吃太多就會反噬：噁心、痛苦、理智暴跌。"],
  ["校園類層級（Level 111、136）很容易找到。"],
  "Eat it for happiness, energy and speed. Eat too many in a day and it turns on you.",
  "Easy to find on school levels (111, 136).", stack=16, eat=True, nut=4, sat=0.5, variants=CHOC)
put("item:object_67", "floor", 0.06, [111, 136], hi=3)

o(68, "奧塔瓦靜謐燈", "Ottava Lamp", "lantern", 0xFFC870, 0x5A3A2A, "r",
  "撥開底部的金色開關，五米內就沒有任何聲音。", "Flick the golden switch and there is no sound within five metres.",
  ["右鍵開關：周圍一片寂靜，安定心神、緩解疼痛。實體也聽不見你。"],
  ["連續開太久會傷到你的耳朵和眼睛。這款產品已經被召回。"],
  ["斯拉姆城鑄造廠的抽獎（Level 226 的抽獎箱，一次兩瓶杏仁水）。"],
  "Toggle it for complete silence. It calms you and eases pain, and entities cannot hear you. Leaving it on too long does real harm. The product was recalled.",
  "The Slam City Foundry raffle on Level 226, two almond waters a go.", light=True)

o(69, "氙彈珠", "Xenon Marbles", "marble", 0xA0D8FF, 0x4060FF, "u",
  "發光的彈珠。打破它，會放出一隻微光嚮導。", "A glowing marble. Break it to release a glimmer guide.",
  ["右鍵丟出打破：微光嚮導會帶你去找最近的物資。", "拿在手上可以臨時照明。"],
  [],
  ["Level 6、16、170。", "B.N.T.G. 用 65 克火鹽收購 10 顆。"],
  "Throw it to break it: the guide inside leads you to nearby supplies. Held, it gives a little light.",
  "Levels 6, 16 and 170. The B.N.T.G. trades fire salt for ten of them.", stack=16, light=True)
put("item:object_69", "floor", 0.015, [6, 16, 170], hi=3)

o(71, "精靈槍", "The Pixie Gun", "gun", 0xD070E0, 0x40E0A0, "e",
  "十發子彈。每一發等於兩根炸藥。準度極差。", "Ten rounds, each worth two sticks of dynamite. Dreadful aim.",
  ["右鍵發射，每發要間隔五分鐘。打完之後大約五週會自己裝滿。"],
  ["隨時可能在你手中爆炸，直接致死。"],
  ["辦公室、摩天樓、學校這類室內層級，機率很低。"],
  "Fires an explosive round every five minutes, ten in all, then refills itself in about five weeks. It may explode in your hand and kill you.",
  "Offices, skyscrapers and schools, low odds.")
put("item:object_71", "floor", 0.0025, [4], ["OFFICE", "SCHOOL"])

APPLES = [("超級綠", "Super Green"), ("超強綠", "Ultra Green"), ("超凡綠", "Supreme Green")]
o(73, "超級綠色超級蘋果", "Super Green Super Apple", "apple", 0x60D040, 0x2A7A20, "u",
  "非常綠的蘋果。它的綠是有原因的。", "A very green apple. It is that green for a reason.",
  ["&a超級綠&r：精力充沛。", "&2超強綠&r：腎上腺素爆發，傷口癒合。", "&b超凡綠&r：短時間內擁有超人般的力量。"],
  ["每一顆都有輻射（10／100／1000 毫西弗），會累積。", "太多就是急性輻射病；超凡綠有 5% 的機率讓你死亡。"],
  ["Level 174 外圍的蘋果樹下。"],
  "Super gives energy, ultra heals, supreme makes you superhuman for a while. All are radioactive and it adds up; supreme kills one eater in twenty.",
  "Around the apple trees at the edge of Level 174.", stack=16, eat=True, nut=5, sat=0.6, variants=APPLES, light=True)
put("item:object_73", "floor", 0.05, [174], hi=2)

o(74, "遷躍漿果", "Warp Berries", "berries", 0xD02040, 0x40A030, "u",
  "吃下去，你會回到第一次找到它的地方。", "Eat one and you return to where you first found them.",
  ["吃：像被拉穿地板一樣，傳送到你&e第一次找到&r遷躍漿果的地方（跨層級也行）。", "永遠不會壞。可以取籽種植，大約五週（遊戲時間）結果。"],
  ["沒有副作用。"],
  ["許多層級都有，Level 1、2 比較多（箱子裡、地上）。", "B.N.T.G. 也會發放。"],
  "Eat it to be pulled back to the place where you first found one, even across levels. They never spoil and can be grown from seed. No side effects.",
  "Many levels, more often Levels 1 and 2. Also from the B.N.T.G.", stack=16, eat=True, nut=2, sat=0.3)
put("item:object_74", "floor", 0.012, [1, 2], lo=2, hi=5)
put("item:object_74", "floor", 0.0025, EVERY, lo=1, hi=4)

o(75, "契訶夫之槍", "Chekhov's Gun", "rifle", 0x6A4A2A, 0x3A3A3A, "e",
  "它既然出現了，就一定會開火。", "If it appears, it must be fired.",
  ["右鍵扣下扳機：不需要瞄準，沒有聲音。目標和槍一起消失。"],
  ["一分鐘內沒有開槍，它就不見了。"],
  ["無法尋找。只有在你被攻擊、快要死去的那一刻，它才可能出現在你腳邊。"],
  "Pull the trigger: no aiming, no sound. The target and the rifle both vanish. If you do not fire within a minute, it goes.",
  "You cannot find it. It appears at your feet when you are attacked and about to die.")

o(77, "全自主便攜式收音機", "Fully Autonomous Portable Radio", "radio", 0x5A6A4A, 0xE0E0D0, "u",
  "「歡迎回到『與藜麥聊天』。」", "\"Welcome back to Chatting with Quinoa.\"",
  ["拿在手上：播放「與藜麥聊天」，讓人安心一點。"],
  ["沒有人看著它的時候，它會消失，一段時間後在別的地方出現——通常是你身後。"],
  ["首次在 Level 2 被發現。之後可能在任何轉角。"],
  "Held in the hand it plays Chatting with Quinoa. When nobody is looking it disappears, and turns up again somewhere else, usually behind you.",
  "First seen on Level 2.")
put("item:object_77", "floor", 0.004, [2])

o(78, "藍凝膠", "Blue Gel", "gel", 0x60B0F0, 0xC0E8FF, "u",
  "會儲存電力的凝膠。後室電池的材料。", "A gel that stores electricity. What Backrooms batteries are made of.",
  ["副手拿需要充電的裝置（手電筒、P.D.C.、機械寵物、現實滯後機）按右鍵：充滿電。", "可以做成電池；加上火鹽與液態痛苦當電解質，能做更多。"],
  ["過充會爆炸：不要讓它碰到瓶裝閃電。"],
  ["藍漿（Level 614 的間歇泉）＋杏仁水。&7合成&r"],
  "Hold a device in your off hand and use the gel to charge it. Also makes batteries. Overcharging it with bottled lightning is explosive.",
  "Blue slurry from the geysers of Level 614 plus almond water (craft).", stack=16)

o(79, "有事將要發生", "Something Will Happen", "watch", 0x3A3A3A, 0x90A890, "e",
  "一只卡西歐錶，朝著 2029 年 9 月 7 日倒數。", "A Casio watch counting down to 7 September 2029.",
  ["右鍵查看倒數。它不會壞，也不能操作。沒有人知道那天會發生什麼。"],
  [],
  ["沒有寄件人的包裹，自己出現在 M.E.G. 的供給與通訊部。", "→ 走過八個以上的層級後，到 M.E.G. 服務台領你的包裹。"],
  "Use it to see the countdown to 2:38:13 on 7 September 2029. Nobody knows what happens then.",
  "A parcel with no sender. Visit eight levels, then collect it at an M.E.G. desk.")

o(80, "懲罰者", "The Retributor", "baton", 0xE0E0E8, 0x8A60D0, "e",
  "用精神召喚的火槍。你的意志有多強，它就有多強。", "A firearm called up by the mind. It is as strong as your will.",
  ["右鍵發射：理智越高，威力越大。"],
  ["對方有多痛，你也會感覺到幾分。每一發都消耗理智。", "用太多會留下慢性的虛弱，還會聽見褻瀆的低語。"],
  ["由阿爾戈斯之眼在儀式之後授予，外人無法取得。", "→ 遊戲裡：當你殺死足夠多的敵意實體，牆上會睜開一隻眼睛。靜下心（站著不動，維持高理智）就會得到它。"],
  "The higher your sanity, the harder it hits. You feel a share of the target's pain, every shot costs sanity, and overuse leaves you weak.",
  "Granted by the Eye of Argus. In game: after you have killed enough hostile entities an eye opens in the wall; stay calm and still.")

o(82, "聖晶", "Sage Crystal", "crystal", 0xF0F0FF, 0xB0C0E0, "u",
  "和石英幾乎一樣的晶體。傳說能治病，沒人證實過。", "Almost identical to quartz. Said to heal; nobody has proved it.",
  ["耐高溫、耐腐蝕：可以當石英用，燒成玻璃。", "帶著它，失落一族會對你比較友善。"],
  ["有些水晶被人附了咒。帶著它的人會失蹤。"],
  ["Level 8 蒙面教會的祭祀場所（岩壁裡的晶體）。"],
  "Works like quartz and can be smelted into glass. The Lost like people who carry it. Some crystals are cursed, and their owners go missing.",
  "In the rock of Level 8.", stack=64)

o(85, "亞格魯格亞果", "Agrugua Fruit", "fruit", 0xB060D0, 0x60A040, "u",
  "二十分鐘就能治好輕微的症狀。別一次吃太多。", "Cures minor ailments in twenty minutes. Do not eat too many.",
  ["吃：慢慢治癒你。", "蹲下右鍵：把果汁滴進眼睛，視力大幅增強。"],
  ["含有酒精。短時間超過五個會視線模糊、反應遲鈍。會上癮。"],
  ["Level 194。", "也有商人帶到 Level 10、11 販售（Level 11 的外國攤販要用巴別潤唇膏才能溝通）。"],
  "Heals you slowly. Sneak-use to drip the juice in your eyes and see far better. Contains alcohol: more than five and you are drunk. Addictive.",
  "Level 194, or from traders on Levels 10 and 11.", stack=16, eat=True, nut=4, sat=0.4)
put("item:object_85", "floor", 0.03, [194], hi=3)

o(86, "現實滯後機", "Reality Lagger", "device", 0x3A4A5A, 0xF0D040, "e",
  "刪除目標周圍的現實。牠會變得時停時續。", "Deletes the reality around a target, so that it stutters.",
  ["右鍵：錐形範圍內的所有東西時停時續八秒。", "滿電可以用十二次。用插座、藍凝膠或人造閃電充電。"],
  ["連續使用會過熱。過熱還繼續用，你周圍的現實會整塊被刪掉。"],
  ["後室機器人科技的機密原型。", "→ 遊戲裡：Level 800、988，固定在架上，要用工具拆，極少見。"],
  "Everything in a cone in front of you stutters in and out of time for eight seconds. Twelve shots per charge. Let it cool down: overheating it is a disaster.",
  "A secret Backrooms Robotics prototype. In game: Levels 800 and 988, bolted down, extremely rare.")
put("item:object_86", "corner", 0.003, [800, 988], lock=True)

o(87, "磨損的布袋", "The Worn Sack", "sack", 0x9A7A50, 0x6A5030, "r",
  "裡面有七百立方米，重量永遠是半磅。", "Seven hundred cubic metres inside. It always weighs half a pound.",
  ["右鍵打開：四頁、每頁六排的儲物空間——&e放物品最好用的包&r。", "蹲下右鍵：自己爬進去。空氣大約夠一小時（遊戲裡五分鐘）。"],
  ["裝過腰果水的包做不成。"],
  ["自己做：把布包用到磨損（打開 40 次），副手拿移動式吸塵器（Object 83）的碎屑倉，按右鍵縫進去。", "也可能在地上撿到（極少）。"],
  "Use it to open a huge store, or sneak-use to climb inside yourself, with about five minutes of air.",
  "Wear out a cloth bag (open it 40 times), then use it with a debris bin in your off hand. Very rarely found lying around.")
put("item:object_87", "corner", 0.001, [6, 11, 57, 178, 777])

o(88, "外典", "The Apocryphon", "baton", 0xC8A070, 0x7A5030, "e",
  "一支長笛。吹響它，回到童年那片晴朗的草地。", "A flute. Play it and return to the sunny meadow of your childhood.",
  ["右鍵吹奏：你會在草地上待一小段時間，理智迅速恢復。實體到不了那裡。"],
  ["結束得很突然。你會渴望再回去，現實變得索然無味。吹奏本身也消耗生命。"],
  ["Wiki 沒有寫確切地點。", "→ 這裡改放在田野類層級，極少見。"],
  "Play it to spend a short while in the meadow, where nothing can reach you and your mind mends. It ends abruptly, and you long to go back.",
  "The wiki gives no exact place. Here: very rarely on field levels.")
put("item:object_88", "floor", 0.003, (), ["FIELD"])

o(91, "無唱片機", "The Record-less Player", "phonograph", 0x6A4A2A, 0x202020, "r",
  "上緊發條，它會播放你認識的人的聲音。", "Wind it up and it plays the voice of someone you know.",
  ["右鍵上發條：聽見親人或朋友的聲音，理智恢復。"],
  ["偶爾會是一個小孩的聲音。那時候，請停手。"],
  ["Level 9 住宅的二樓。"],
  "Wind it to hear someone you love; it steadies you. Now and then it is a child's voice. When that happens, stop.",
  "Upstairs in the houses of Level 9.")
put("item:object_91", "table", 0.008, [9])

o(92, "仿衣", "Mimiclothes", "shirt", 0x5A6A5A, 0x8A9A8A, "r",
  "穿上很舒服。不要脫。", "Comfortable to wear. Do not take it off.",
  ["穿在身上：像第二層皮膚，提供防護。"],
  ["內層會黏住你的皮膚。脫下來的時候，皮膚會一起被撕掉。"],
  ["A.E.A. 的二月博士用竊皮者的皮膚製作。&7合成：竊皮者的皮 ×5&r", "黑市有賣。"],
  "Fits like a second skin. The lining bonds to you, and your skin comes off with it when you remove it.",
  "Made from Skin-Stealer hide (craft from five), or bought on the black market.", equip="chest")

o(93, "後室第一台便攜式計算機！（P.D.C.）", "P.D.C.", "laptop", 0x3A3A44, 0x60D0FF, "u",
  "後室裝修公司發的小筆電。連得上 Wi-Fi 的話。", "A little laptop from the Remodeling Co. If there is Wi-Fi.",
  ["右鍵：查詢資料庫，列出這一層的出口與介紹。", "裝上 Back OS™ 後，還能查實體紀錄、看 BackDoor 聊天。"],
  ["電池很短，用十次就要充電。危險的層級常常沒有訊號。"],
  ["後室裝修公司免費發放：到 Level 3 找員工拿。"],
  "Look up the current level: its exits and notes. With Back OS™ it also lists entities and shows chat. Ten uses per charge; signal is poor on dangerous levels.",
  "Free from Backrooms Remodeling Co. employees on Level 3.")

o(94, "Back OS™", "Back OS™", "floppy", 0xE8D040, 0x3A3A3A, "u",
  "裝在 P.D.C. 上，就能使用 BackNET。", "Install it on a P.D.C. to use BackNET.",
  ["副手拿 P.D.C.，按右鍵安裝：之後 P.D.C. 會顯示這一層的實體紀錄，並接上 BackDoor 聊天室。"],
  [],
  ["Level 4、11 的辦公室；Level 102、502。"],
  "Hold a P.D.C. in your off hand and use the disc to install it. Adds entity records and the BackDoor chat.",
  "Offices on Levels 4 and 11, and Levels 102 and 502.", stack=4)
put("item:object_94", "table", 0.006, [4, 11, 102, 502], ["OFFICE"])

o(95, "時之神格", "Apotheosis of Time", "watch", 0xE0C060, 0x3A3020, "e",
  "懷錶的背面正在倒數。歸零時，所有人的記憶都會改變。", "The back of the pocket watch is counting down. At zero, everyone's memory changes.",
  ["右鍵查看背面的倒數。", "歸零時：你記得的事情會變得不一樣（物品、位置、理智可能被改寫）。"],
  ["看著它會恐懼、感到末日將至。越接近歸零越嚴重。"],
  ["由 M.E.G. Beta 基地嚴密保管；傳聞在 Level 512、87 有人見過。"],
  "Use it to read the countdown. At zero, what you remember is rewritten. Looking at it fills you with dread.",
  "Locked away at Base Beta. Rumoured on Levels 512 and 87.")
put("item:object_95", "table", 0.002, [512, 87])

o(96, "Blanche 的禮物", "Blanche's Gifts", "book", 0xF0F0F0, 0x2A6AD0, "e",
  "一本簽了名的書。手指由左到右劃過簽名。", "A signed book. Run your finger across the signature, left to right.",
  ["右鍵劃過簽名：前往 Level 906，Blanche 的圖書館。", "見到 Blanche（Entity 140）時右鍵：她每天會送你一件禮物——月光吊墜、星光香水、小 Blanche、毯子或便當。"],
  [],
  ["書：散落在各層級的書架附近、Level 5 的桌上。", "其他禮物只有 Blanche 本人會送。"],
  "Use it to go to Level 906, Blanche's library. Meet Blanche (Entity 140) and she gives you one gift a day: a moonlight pendant, starlight perfume, a doll, a blanket or a bento.",
  "On tables on Level 5 and in library levels. The other gifts come only from Blanche herself.")
put("item:object_96", "table", 0.004, [5], ["LIBRARY"])

o(98, "致那些空洞的人", "To the Hollow Ones", "usb", 0x3060D0, 0xE0E0E0, "r",
  "一支隨身碟。裡面是一首還沒發生的詩。", "A USB stick holding a poem about things that have not happened yet.",
  ["戴著手套（放在身上），副手拿 P.D.C.，按右鍵：生成一首詩。&e最後一句會在兩三天內成真&r。"],
  ["不戴手套會割傷手。", "兩到四小時才能用一次，太早只會顯示「別來了」。複製裡面的檔案會毀掉它。"],
  ["Wiki 沒有寫確切地點。", "→ 這裡改放在辦公室類層級的桌上，極少見。"],
  "With gloves on you and a P.D.C. in your off hand, use it to read a poem. The last line comes true within a few days. Once every few hours.",
  "The wiki gives no exact place. Here: very rarely on office desks.")
put("item:object_98", "table", 0.003, [4], ["OFFICE"])

o(99, "赫爾墨斯裝置", "The Hermes Device", "device", 0xE8C060, 0xFFFFFF, "e",
  "缸裡的大腦想像著上下五十層。通電，你就在那裡了。", "The brain in the vat imagines fifty levels either way. Add current, and you are there.",
  ["右鍵（需要一顆電池，或站在電源插座旁）：傳送到目前層級&e前後 50 層以內&r的隨機層級。", "調整範圍：副手拿液態痛苦。範圍依序為 ±50、25、10、2、80。", "更換大腦：副手拿一顆新的大腦。"],
  ["每次使用大腦都會退化，大約八次後要換。", "載重上限 150 公斤：背包太滿時，有些東西會掉在原地。", "靠近現實清新劑時失效。"],
  ["不會出現在任何箱子裡。只能自己製作（Wiki 上只有 U.E.C. 會做）：", "一把層級鑰匙（熔進外殼）＋一顆大腦＋兩份高濃度記憶汁液＋玻璃＋鐵＋電池。&7合成&r"],
  "Costs one battery, or stand by an outlet. Sends you to a random level within 50 of this one. Liquid pain in your off hand changes the range; a fresh brain replaces a worn one after about eight jumps. Carry over 150 kg and some of it stays behind.",
  "Never found in a chest. Craft it from a level key, a brain, two memory juices, glass, iron and a battery.", dur=9)

o(100, "超級杏仁水", "Super Almond Water", "bottle", 0xFFF8E8, 0xE8B040, "r",
  "要每天喝，連續好幾週。效果會慢慢累積。", "Drink one every day for weeks. The effect builds up.",
  ["每天喝一瓶：恢復得越來越多。", "連續七天以上：內外傷都會好，碰到你的敵意實體會被消滅或灼傷。", "蹲下右鍵丟向敵意實體：直接消滅牠。"],
  ["中斷一天就要從頭開始。"],
  ["M.E.G. 分發：Level 1、4、11 的 M.E.G. 服務台，每天一瓶，免費。"],
  "Drink one daily; it heals more each day. After seven days in a row your wounds are gone and hostile entities that touch you burn. Thrown at one, it destroys it. Miss a day and you start again.",
  "Handed out by the M.E.G., one a day, at their desks on Levels 1, 4 and 11.", stack=16, drink=True, bottle=True, nut=4, sat=1.0)

o(101, "福友玉", "Friend Jade", "jade", 0x40B070, 0xE0F0E0, "r",
  "附近有實體時就會發出綠光。越亮，越危險。", "It glows green when an entity is near. The brighter, the more dangerous.",
  ["帶在身上：24 米內有實體時發光，從暗綠到近乎白色，代表危險程度。", "右鍵查看。人類不會觸發它。"],
  [],
  ["在 Level 8 這類岩洞的岩壁裡挖礦取得。"],
  "Glows when an entity is within 24 metres, from dull green to nearly white as the danger grows. People do not set it off.",
  "Mine it from the cave walls of Level 8.")

o(201, "光暈抗病毒血清", "Halo Antiserum", "vial", 0xBFE8FF, 0xF0F0FF, "r",
  "解一切的毒。用之前要先冷凍。", "Cures any poison. Freeze it before use.",
  ["喝下（注射）：清除所有負面狀態與正在發作的中毒——包括口香糖、液態痛苦、結晶。", "冷凍：拿著它對冰或雪按右鍵。"],
  ["沒冷凍就用：毒會解，但會產生幻覺。"],
  ["用藍環鹿（Entity 201，Level 33）的血合成。&7藍環鹿的血 ×2 ＋ 杏仁水&r", "黑市也有賣。"],
  "Clears every harmful effect and anything still working its way through you. Use it on ice or snow first; unfrozen, it causes hallucinations.",
  "Made from the blood of Blue-Ringed Deerlings (Entity 201, Level 33), or bought on the black market.", stack=8, drink=True, bottle=True)

o(216, "海魯姆神燈", "Heluum Lamp", "lantern", 0xFFB040, 0x6A4A30, "e",
  "相信它會亮，它就會亮。實體不敢靠近。", "Believe that it will light, and it does. Entities keep away.",
  ["右鍵點亮：4.5 米內的敵意實體被灼傷，9 米內不敢靠近。溫暖的香氣讓你平靜。", "熄滅之後，實體還會怕兩到四分鐘。"],
  ["靠信念維持：理智太低時點不起來，也會自己熄滅。"],
  ["昏暗層級的客廳，例如 Level 9 的屋子裡。"],
  "While lit, hostile entities within 4.5 metres burn and none come within 9. It calms you. It runs on belief: with low sanity it will not light.",
  "Living rooms on dark levels, such as Level 9.")
put("item:object_216", "table", 0.003, [9])

o(365, "知茶", "Seer Tea", "cup", 0x9A6A3A, 0xE8E0D0, "e",
  "用死去的盲知泡的茶。喝了，你會看見接下來的幾步。", "Tea brewed from a dead Blind Seer. You will see the next few steps.",
  ["喝：耐力、反應、專注、幸運都上升，看得見附近的實體，並知道這一層的出口。五分鐘內免疫精神攻擊。"],
  ["每次別超過兩撮。喝太多，你會看見太多。"],
  ["在 Level 365 等一隻盲知（Entity 365）枯死，磨成粉，用沸水沖泡（加杏仁水更好）。", "&7合成：盲知的殘骸 ＋ 煮沸的杏仁水&r"],
  "Raises stamina, reactions, focus and luck, shows nearby entities and this level's exits, and shields your mind for five minutes. Never more than two pinches at a time.",
  "The husk of a Blind Seer (Entity 365, Level 365) plus boiled almond water (craft).", stack=4, drink=True)

o(666, "命運之骰", "The Dice of Fate", "dice", 0xF0F0F0, 0xD02020, "e",
  "許個願，丟出去。結果往往不如你所願。", "Make a wish and roll. You rarely get what you meant.",
  ["右鍵許願並丟出：願望會以最糟糕的方式實現——想發財，就被金子壓垮。"],
  ["骰子可能停不下來，轉得越來越快，最後變成一顆炸彈。看到它不停就快跑。"],
  ["恐怖旅館賭場的紀念品，給一擲千金的客人：Level 5 的拉霸機，機率約百分之一。"],
  "Your wish comes true in the worst way: ask for riches and the gold crushes you. Sometimes the die does not stop spinning; if so, run.",
  "A souvenir for the Terror Hotel's biggest spenders: about one in a hundred on the Level 5 slot machines.")

# =====================================================================================================
#  不能拿走的物品（方塊）
# =====================================================================================================


def ob(n, tw, en, fn, side, get, fn_en, get_en, icon):
    o(n, tw, en, "", 0, 0, "r", "", "", fn, side, get, fn_en, get_en, block=True, icon=icon)


ob(21, "Wi-Fi", "Wi-Fi", ["窗戶上貼著 Wi-Fi 標誌的地方訊號最好。右鍵告示可以看到這一層的網路名稱。", "用 P.D.C.（Object 93）連線，就能查 M.E.G. 資料庫：目前層級的出口、實體。"],
   ["層級越不穩定，越容易斷線。"], ["大多數層級都有。告示貼在 Level 0、4、11、13 與辦公室、旅館、城市類層級的牆上。"],
   "Read the notice for this level's network name. With a P.D.C. (Object 93) you can reach the M.E.G. database. The less stable the level, the worse the connection.", "Most levels; notices on walls of Levels 0, 4, 11, 13 and others.", "wifi_sign")
ob(83, "移動式真空吸塵器", "Mobile Vacuum Cleaner", ["後室機器人科技做的小機器人，在走廊上自己跑來跑去，把地上掉落的東西吸走。", "裡面的碎屑倉有 1400 立方米的空間。把它打壞可以拿到碎屑倉，用來縫製「磨損的布袋」。", "它吸走的東西也會一起掉出來。"],
   ["掉在地上的物品別放著不管。", "被攻擊時會逃跑，逃不掉就撞你或朝你噴垃圾。"], ["所有室內層級。"],
   "A little robot that roams the halls and sucks up whatever is on the floor. Break one for its debris bin, and everything it swallowed. It runs when attacked, or rams you.", "All indoor levels.", "dust_bin")
PLACES.append(dict(what="entity:vacuum", v=-1, lo=1, hi=1, levels=[f"level_{x}" for x in (1, 2, 3, 4, 5, 11, 13, 17, 20)], kinds=INDOOR + ["WAREHOUSE"], spot="floor", chance=0.003, lock=False))
ob(6, "鏡子", "The Mirror", ["兩米多寬的牆鏡，上方有綠色的逃生標識。", "看久了，它會映出前廳裡你最想念的人事物。"],
   ["無法破壞。你打它，鏡中的你會打回來。"], ["不能帶走。Level 0 一個極其偏僻的房間裡。"],
   "A wide wall mirror under a green exit sign. Look long enough and it shows what you miss most. It cannot be broken, and it hits back.",
   "A very remote room on Level 0. Cannot be taken.", "object_6")
put("block:object_6", "back", 0.0009, [0])
ob(10, "稻草人", "The Scarecrow", ["守護著 Level 10 的麥田，實體不敢靠近它。", "拿食物對它按右鍵獻上一餐，隔天被吃掉就代表你得到了居住許可：在 Level 10 會慢慢恢復理智。"],
   ["攻擊它、不尊重土地的人會有厄運。"], ["不能帶走。Level 10 的麥田裡。"],
   "Guards the fields; entities stay away. Leave it food, and if it is eaten by the next day you may live here and slowly recover sanity on Level 10. Hurting it brings misfortune.",
   "The wheat fields of Level 10. Cannot be taken.", "object_10")
put("block:object_10", "floor", 0.02, [10])
ob(11, "幽鬼燈光", "Ghostlight", ["鐵架燈，照亮四米半。人形實體與獵犬不會走進它的光裡——是很好的避難所。"],
   ["光裡同時有三個以上的生物（包括人），燈泡會爆裂，所有人暈眩。", "待太久，你會夢見自己站在舞台上。"], ["太重了，搬不走。多在 Level 74，其他層級的陰暗角落偶爾也有。"],
   "An iron lamp stand. Humanoid entities and Hounds will not enter its light. Three or more beings in the light burst the bulb. Stay too long and you dream of a stage.",
   "Mostly Level 74; dark corners elsewhere. Too heavy to take.", "object_11")
put("block:object_11", "corner", 0.05, [74])
put("block:object_11", "corner", 0.0015, [1, 2, 3, 19], ["DARK", "CONCRETE"])
ob(18, "留聲機", "The Phonograph", ["播放著無盡的旋律。非常好聽。"],
   ["聽著聽著，你會失去時間感、走不快、不想走。附近的門打不開。最後，你會平靜地接受死亡。", "一聽見就離開房間。"], ["不能帶走。恐怖旅館（Level 5）的某些房間。"],
   "It plays an endless, lovely tune. The longer you listen, the slower you get; doors nearby will not open, and in the end you die content. Leave at once.",
   "Certain rooms of the Terror Hotel (Level 5).", "object_18")
put("block:object_18", "corner", 0.006, [5])
ob(22, "回溯機器", "Wayback Machine", ["舊式電腦，掃描放在旁邊的物品。", "拿著物品右鍵：恢復到全新的狀態（修復耐久、磨損的包變回新的）。", "蹲著右鍵：退回還沒被製造的時候，拿回原材料。"],
   ["很多台都已經壞了。"], ["不能帶走。Level 4 的一些房間、Level 13 高層的房間。"],
   "An old computer that scans an object. Use with an item to restore it to new; sneak-use to take it back to its raw materials. Many are broken.",
   "Rooms on Level 4 and Level 13.", "object_22")
put("block:object_22", "back", 0.012, [4])
put("block:object_22", "back", 0.006, [13])
ob(41, "電源插座", "Power Outlet", ["拿著裝置右鍵：充電（手電筒、P.D.C.、機械寵物、現實滯後機）。", "赫爾墨斯裝置、現實清新劑站在它旁邊就不用電池。", "用鎬子或斧頭拆下來：通常就沒電了，但極少數會變成&e無窮電源&r。"],
   ["接上去的裝置有時會收到奇怪的訊息。"], ["幾乎每一層的牆上都有。黑市也賣還有電的插座。"],
   "Use a device on it to charge it. Next to one, the Hermes Device and reality freshener need no battery. Pry it off with a tool: usually it dies, but a few are an endless power source.",
   "On walls almost everywhere. The black market sells live ones.", "object_41")
put("block:object_41", "back", 0.05, [1, 2, 3, 4, 5, 9, 11, 13, 17, 19, 20], INDOOR + ["CONCRETE", "INDUSTRIAL", "WAREHOUSE", "CITY"])
ob(47, "BackROM", "BackROM", ["一台舊遊戲機。拿著卡帶右鍵插進去。", "&fGAM&r、&fDEATH GUY!!&r、&fCLOWNS&r、&fTOTALLY FINISHED GAME&r——四片卡帶，四種體驗。"],
   ["沒有一片是正常的遊戲。CLOWNS 至少還有點好處。"], ["Level 40。卡帶也散落在附近。"],
   "An old console. Use a cartridge on it. There are four, and none of them is a normal game.", "Level 40, with cartridges scattered nearby.", "object_47")
put("block:object_47", "back", 0.03, [40])
ob(50, "虛空石", "Voidstone", ["純黑的石頭。無法破壞、無法移動、絕對光滑——你站不住。"], [],
   ["不能拿走。埋在各層級的牆和地面裡，牆破掉的地方才看得到。"], "Pure black stone, unbreakable, immovable and perfectly smooth. You cannot keep your footing on it.",
   "Buried in the walls and floors of every level.", "object_50")
put("block:object_50", "embed", 0.004, EVERY)
ob(52, "Y'an'Kụ 的使者", "Herald of Y'an'Kụ", ["懸在三米高的十四面體。據說古時候，它的光芒會讓人融化。現在它什麼都不做。"], [],
   ["不能帶走。Level 46 出土，現在在 Level 216 展出。"], "A fourteen-sided solid hanging three metres up. Its light once melted people. Now it does nothing.",
   "Unearthed on Level 46, on display on Level 216.", "object_52")
put("block:object_52", "floor", 0.003, [216])
ob(60, "王座", "The Throne", ["深綠色的鐵椅。右鍵坐下，偶爾會得到祝福：清醒、隱秘的知識（出口）、勇氣、心智，或是靈魂的延展。"], ["靠近時，你會莫名覺得它非常珍貴。"],
   ["無法破壞或移動。Level 4 的櫥櫃裡、Level 39、46，或任何層級的椅子之間。"], "A dark green iron chair. Sit, and now and then it blesses you: clarity, hidden knowledge, courage, mind or soul.",
   "Levels 4, 39 and 46, rarely elsewhere. Cannot be moved.", "object_60")
put("block:object_60", "back", 0.004, [4, 39, 46])
put("block:object_60", "back", 0.0002, EVERY)
ob(61, "鹽水中的流浪者", "Bryson's Boat", ["一艘自己在層級之間移動的帆船。右鍵兩次上船，會去到它的下一站（Level 4、5、8、10、11 之一）。"], ["乘客會被「消毒」：幾乎沒有人活下來。滿血才有機會撐過去。"],
   ["不能帶走。擱淺在 Level 4、5、8、10、11。"], "A sailing boat that drifts between levels. Board it (use twice) to reach its next stop. Passengers are disinfected; you need full health to survive.",
   "Stranded on Levels 4, 5, 8, 10 and 11.", "object_61")
put("block:object_61", "floor", 0.0015, [4, 5, 8, 10, 11])
ob(65, "麥迪遜大道的人體模型", "The Mannequin of Madison Avenue", ["看見它之後，你的眼角會一直看見它，持續好幾天。", "這段期間，它會替你擋下一次致命的攻擊。"], [],
   ["不能帶走。Level 11「守護者」商店的櫥窗。"], "Once you have seen it, it stays in the corner of your eye for days. In that time it takes one killing blow for you.",
   "The window of the Guardian shop on Level 11.", "object_65")
put("block:object_65", "back", 0.006, [11])
ob(70, "提公事包的屍體", "The Weary Corpse", ["面朝下的西裝男子，每一具都是同一張臉。右鍵翻找他的公事包：食物、文具、杏仁水、小雜物。"], [],
   ["許多層級都有。"], "A man in a suit, face down; every one has the same face. Search his briefcase for food, stationery and odds and ends.", "Many levels.", "object_70")
put("block:object_70", "floor", 0.004, EVERY)
ob(81, "是我們殺死了他", "\"We Killed Him\"", ["一個銀色、沒有任何裝飾的聖體龕。頂上少了一個十字架——雖然沒有人看過它。鎖著，沒有鑰匙。", "蹲下右鍵＝跪下祈禱：你會知道裡面裝著什麼（每個人的答案都不一樣），內心平靜。每三小時一次。"], [],
   ["不能帶走，也打不開。Wiki 上它存放在供給與通訊部的儲存區。", "→ 這裡改成極少數安靜的角落。"], "A plain silver tabernacle, locked, its cross missing. Kneel (sneak-use) and pray, and you know what is inside; everyone sees something different. Once every three hours.", "Kept in storage on the wiki; here, in a few quiet corners.", "object_81")
put("block:object_81", "corner", 0.0008, EVERY)
ob(84, "自由電視", "Free TV", ["靠近就會自動播放廣告。"], ["看著它會被催眠、動彈不得，理智下降。別直視它。", "外殼像剛出窯的陶土，碰到會燒傷。"], ["不能帶走。Level 19 的閣樓。"],
   "It plays adverts when you come near, and holds whoever watches still. Do not look at it, and do not touch it: it burns.", "The attic of Level 19.", "object_84")
put("block:object_84", "corner", 0.02, [19])
ob(89, "前任監督者 Kat", "Kat's Grave", ["M.E.G. 前任監督者 Kat 的墓：一塊長滿青苔、沒有標記的墓碑。看過它之後轉身離開，它就不在那裡了。"], [], ["Level 135。確切位置從未公布。"],
   "A mossy stone without a name. Walk away after visiting, and it is no longer there.", "Level 135.", "object_89")
put("block:object_89", "floor", 0.02, [135])
ob(90, "光纖", "Optical Fibres", ["&f半透明&r：聽得見別的層級傳來的訊息。", "&b藍色&r：切開會洩出致命的輻射，三米內勿近。", "&5曲空間&r：會把靠近的人吸進去，丟到未知的層級。"], ["別碰藍色的。"],
   ["附在牆上。主要在 Level 1。"], "Clear: carries messages from other levels. Blue: cutting it leaks deadly radiation. Curved-space: swallows you and drops you on an unknown level.", "On the walls of Level 1.", "object_90_blue")
put("block:object_90_clear", "back", 0.02, [1])
put("block:object_90_blue", "back", 0.012, [1])
put("block:object_90_curved", "back", 0.003, [1])
ob(97, "萬物機器", "The Everything Machine", ["拿著物品右鍵：把它變成性質相近的另一種東西（金屬變金屬、寶石變寶石、食物變食物……）。"], ["一天用六次就會耗盡，之後休眠一週。"],
   ["由 M.E.G. 掌控，不能帶走。Level 522。"], "Turns an item into something of a similar nature: metal to metal, gem to gem, food to food. After six uses in a day it sleeps for a week.", "Level 522, under M.E.G. control.", "object_97")
put("block:object_97", "floor", 0.01, [522])

# =====================================================================================================
#  材料與附屬物
# =====================================================================================================
m("almond_water_gray", "灰色杏仁水", "Grey Almond Water", "bottle", 0xC8C8CC, 0x8A8A90, "顏色變體。最有飽足感。", "A variant. The most filling.", stack=16, drink=True, bottle=True, nut=10, sat=0.8)
m("almond_water_green", "綠色杏仁水", "Green Almond Water", "bottle", 0xB8E0A8, 0x5AA048, "顏色變體。含咖啡因。", "A variant. Contains caffeine.", stack=16, drink=True, bottle=True, nut=3, sat=0.3)
m("almond_water_red", "紅色杏仁水", "Red Almond Water", "bottle", 0xF0A098, 0xC04038, "顏色變體。能治病，但會疲倦。八小時最多一瓶。", "A variant. Cures illness but tires you. One every eight hours at most.", stack=16, drink=True, bottle=True, nut=3, sat=0.3)
m("boiled_almond", "煮沸的杏仁水", "Boiled Almond Water", "bottle", 0xF8F0DC, 0xE8C890, "煮過了，在哪一層都能安心喝。", "Boiled. Safe to drink on any level.", stack=16, drink=True, bottle=True, nut=4, sat=0.5)
m("great_salt", "大鹽錠", "Great Salt Ingot", "shard", 0xFF5A20, 0xFFE0A0, "超過 50 克的火鹽。丟出去像 TNT 一樣爆炸，但炸不壞後室。", "Over 50 grams of fire salt. Explodes like TNT, but never harms the structure.", "u", stack=16)
m("fire_oil", "火油", "Fire Oil", "flask", 0xFF8020, 0xFFC060, "融化的火鹽。燃料，也能丟、能裝進滋水槍。", "Melted fire salt. Fuel; can be thrown or loaded in a squirt gun.", stack=16)
m("candy_gun", "巧克力槍", "Chocolate Gun", "gun", 0x6A3A1A, 0xE8C8A0, "槍糖的效果。一分鐘後消失。", "From Gun Candy. Gone in a minute.")
m("shotgun", "霰彈槍", "Shotgun", "rifle", 0x5A4030, 0x505058, "發射爆團彈。", "Fires clumpshot.", "u")
m("tarot_gun", "皇帝的手槍", "The Emperor's Pistol", "gun", 0xD0B060, 0x303038, "五發子彈。打完就消失。", "Five rounds, then it is gone.", "r")
m("scrap_steel", "廢金屬", "Scrap Steel", "relic", 0x7A8088, 0x5A4A40, "Level 2 地上的金屬碎片。可以做壓縮立方。", "Metal scraps from the floor of Level 2. Used for compression cubes.", stack=64)
put("item:scrap_steel", "floor", 0.05, [2], lo=2, hi=6)
m("dust_bin", "碎屑倉", "Debris Bin", "canister", 0x505860, 0x80C040, "拆開移動式吸塵器得到的收納倉，裡面大得不合理。副手拿著它，把它縫進磨損的布包。", "The bin from a cordless vacuum. Sew it into a worn-out bag and something odd happens.", "u")
m("cloth_bag", "布包", "Cloth Bag", "sack", 0x6A7A9A, 0x4A5A7A, "普通的背包，三排儲物。打開 40 次就會磨損。", "An ordinary bag with three rows of space. Wears out after 40 openings.")
m("worn_bag", "磨損的布包", "Worn-out Bag", "sack", 0x7A7A78, 0x5A5A58, "褪色、刮痕、補丁。副手拿碎屑倉按右鍵，可以縫成「磨損的布袋」。", "Faded, scratched, patched. Use it with a debris bin in your off hand to make the Worn Sack.")
m("gloves", "手套", "Work Gloves", "slippers", 0xB08040, 0xE0D0B0, "帶在身上，就不會被隨身碟割傷。", "Keep them on you and the USB stick will not cut you.")
m("brain", "大腦", "Brain", "fruit", 0xE8A8A8, 0xC06878, "從生物身上取得。赫爾墨斯裝置需要它，而且要定期更換。", "Taken from creatures. The Hermes Device needs one, and needs it replaced.", "u", stack=16)
m("memory_worm", "記憶蠕蟲", "Memory Worm", "string", 0xD8A0E0, 0x8A60A0, "Entity 42 的幼蟲。榨出來的汁裝滿了別人的記憶。", "Larva of Entity 42. Its juice is full of other people's memories.", "u", stack=16)
m("raw_memory", "生的記憶汁", "Raw Memory Juice", "flask", 0xC890D8, 0x7A4A90, "還沒煮過。喝了會忘掉一切。", "Not boiled yet. Drink it and you forget everything.", "u", stack=8, drink=True, bottle=True)
m("memory_juice", "記憶汁", "Memory Juice", "flask", 0xE8C0F0, 0xA070C0, "過濾、煮沸的高濃度記憶。適度飲用；赫爾墨斯裝置的缸裡也是它。", "Filtered, boiled memory. In moderation. It also fills the vat of a Hermes Device.", "r", stack=8, drink=True, bottle=True)
m("star_syrup", "星形糖汁", "Star Syrup", "flask", 0xFFD860, 0xFF90C0, "五顆星形糖和杏仁水煮成。治傷、安定心神。", "Five star candies simmered in almond water. Heals and calms.", "u", stack=8, drink=True, bottle=True, nut=6, sat=0.8)
m("pain_water", "摻了東西的杏仁水", "Laced Almond Water", "bottle", 0xF0D8C8, 0xB03038, "看起來是杏仁水。混了液態痛苦。", "Looks like almond water. Mixed with liquid pain.", "u", stack=16, drink=True, bottle=True)
m("royal_shake", "皇家口糧奶昔", "Royal Shake", "milk", 0xE8C070, 0x7A2030, "《終極食譜》第一道。一杯飽一整天。", "First in the Ultimate Cookbook. One glass lasts all day.", "r", stack=4, drink=True, bottle=True)
m("salt_cocktail", "火鹽雞尾酒", "Fire Salt Cocktail", "cup", 0xFF7040, 0xFFD080, "暫時不怕火。有點醉。", "Fire will not bother you for a while. Slightly drunk.", "u", stack=4, drink=True, nut=2, sat=0.2)
m("milk_icecream", "幸運豆奶冰淇淋", "Lucky Milk Ice Cream", "cup", 0xFFF4E0, 0xE8A0B8, "冰冰涼涼，讓人心情好。", "Cold and cheering.", stack=8, eat=True, nut=5, sat=0.6)
m("fried_spider", "炸蜘蛛", "Fried Spider", "scarab", 0x8A5A2A, 0xC08040, "酥脆。像洋芋片。", "Crisp. Tastes like potato chips.", stack=32, eat=True, nut=5, sat=0.6)
m("blanche_perfume", "星光香水", "Starlight Perfume", "spray", 0xC0D0FF, 0xF8F0C0, "Blanche 送的。人和實體聞了都會平靜。用不完。", "From Blanche. It calms people and entities alike, and never runs out.", "r")
m("blanche_doll", "小 Blanche", "Little Blanche", "mannequin", 0xF0F0F8, 0x5A80D0, "Blanche 親手縫的娃娃。看著它就沒那麼怕了。", "A doll Blanche sewed herself. You feel less afraid.", "r")
m("blanche_blanket", "Blanche 的毯子", "Blanche's Blanket", "pocket", 0xD0D8F0, 0x7090C8, "很暖。", "Warm.", "r")
m("blanche_bento", "Blanche 的便當", "Blanche's Bento", "package", 0x9A3030, 0xF0E0C0, "還是溫的。裡面有一張紙條。", "Still warm. There is a note inside.", "r", stack=4, eat=True, nut=14, sat=1.0)
m("blanche_pendant", "月光吊墜", "Moonlight Pendant", "pocket", 0xE0E8FF, 0xA0A8C0, "在黑暗裡發出柔和的光。", "It glows softly in the dark.", "r", light=True)
m("tcg_card", "TCG 卡片", "TCG Card", "tarot", 0xE8E0D0, 0xC04040, "後室 TCG 的單張卡片。", "A single Backrooms trading card.", stack=1)
m("warpberry_seeds", "遷躍漿果籽", "Warp Berry Seeds", "gel", 0xC0A060, 0x6A8A40, "種在泥土上，大約五週結果。", "Plant them on soil. They fruit in about five weeks.", stack=64)
m("crimson_bark", "深紅樹皮", "Crimson Bark", "board", 0x8A2030, 0x601020, "深紅森林的樹皮。先煮過，才能做成地圖。", "Bark from a crimson forest. Boil it first to make a map.", stack=64)
put("item:crimson_bark", "floor", 0.012, (), ["FOREST"], hi=2)
m("boiled_bark", "煮過的深紅樹皮", "Boiled Crimson Bark", "board", 0xB04050, 0x802838, "軟了。接下來要晾乾。", "Softened. Now dry it.", stack=64)
m("dried_bark", "乾燥的深紅樹皮", "Dried Crimson Bark", "board", 0xC86868, 0x984848, "用金屬刷刮平，就是一張深紅地圖。", "Scrape it flat with a metal brush and you have a Crimson Map.", stack=64)
m("blue_slurry", "藍漿", "Blue Slurry", "canister", 0x3070D0, 0x80C0F0, "Level 614 間歇泉噴出來的。加杏仁水做成藍凝膠。", "From the geysers of Level 614. Add almond water for blue gel.", stack=16)
put("item:blue_slurry", "floor", 0.05, [614], hi=3)
m("wretch_sludge", "悲屍淤泥", "Wretch Sludge", "gel", 0x5A6040, 0x3A4028, "悲屍（Entity 15）留下的淤泥。", "Left behind by Wretches (Entity 15).", stack=16)
m("stealer_skin", "竊皮者的皮", "Skin-Stealer Hide", "pocket", 0xD8B8A0, 0xA07860, "從竊皮者（Entity 10）身上取得。內側是黏的。", "From a Skin-Stealer (Entity 10). The inside is sticky.", stack=16)
m("deer_blood", "藍環鹿的血", "Deerling Blood", "vial", 0x5090F0, 0xE0F0FF, "可以合成光暈抗病毒血清。", "Used to make Halo Antiserum.", "u", stack=16)
m("seer_husk", "盲知的殘骸", "Seer Husk", "shard", 0xB09070, 0x705038, "枯死的盲知（Entity 365）。磨成粉泡茶。碰到水就毀了。", "A withered Blind Seer (Entity 365). Grind it for tea.", "r", stack=16)
m("power_outlet", "還有電的插座", "Live Power Outlet", "board", 0xF0ECE0, 0x3A3A3A, "沒有接任何線，但還有電。帶在身上＝無窮電源。", "Wired to nothing, and still live. Carry it for endless power.", "e")
CART = [("GAM", "GAM"), ("DEATH GUY!!", "DEATH GUY!!"), ("CLOWNS", "CLOWNS"), ("TOTALLY FINISHED GAME", "TOTALLY FINISHED GAME")]
m("cartridge", "BackROM 卡帶", "BackROM Cartridge", "floppy", 0x8A8A90, 0xC04040, "插進 Level 40 的 BackROM 遊戲機。", "Goes in the BackROM console on Level 40.", "u", variants=CART)
put("item:cartridge", "floor", 0.03, [40])
m("silent_boots", "無聲鞋", "Silent Shoes", "slippers", 0x2A2830, 0x4A4458, "鞋底浸過寂靜汁液。沒有腳步聲，實體很難聽見你。", "Soles soaked in liquid silence. No footsteps; entities struggle to hear you.", "r", equip="feet")

# =====================================================================================================
#  方塊：物品與設施。boxes = (x0,y0,z0,x1,y1,z1,材質)，朝北（-z）是正面
# =====================================================================================================


def p(i, tw, en, size, boxes, wall=False, shop="", base=False, light=0, hard=2.0, used=None):
    P[i] = dict(id=i, tw=tw, en=en, w=size[0], h=size[1], d=size[2], boxes=boxes, wall=wall, shop=shop, base=base, light=light, hard=hard, used=used)


def person(coat, trousers, skin="skin", hat=None, x=0):
    b = [(5 + x, 0, 6, 7.8 + x, 12, 10, trousers), (8.2 + x, 0, 6, 11 + x, 12, 10, trousers), (4 + x, 12, 5.5, 12 + x, 23, 10.5, coat),
         (1.5 + x, 12, 6, 4 + x, 22.5, 10, coat), (12 + x, 12, 6, 14.5 + x, 22.5, 10, coat), (4.5 + x, 23, 4.5, 11.5 + x, 30, 11.5, skin)]
    if hat:
        b += [(4 + x, 28.5, 4, 12 + x, 31.5, 12, hat), (4 + x, 28.5, 1.5, 12 + x, 29.2, 4, hat)]
    return b


def stall(top, cloth, goods):
    """攤位：桌子、布、棚頂和貨品"""
    b = [(-14, 0, 3, -12, 13, 5, "wood"), (28, 0, 3, 30, 13, 5, "wood"), (-14, 0, 13, -12, 30, 15, "wood"), (28, 0, 13, 30, 30, 15, "wood"),
         (-15, 13, 2, 31, 15, 16, top), (-15, 3, 2, 31, 13, 2.6, cloth), (-16, 29, 0, 32, 31, 16, cloth)]
    for k, g in enumerate(goods):
        x = -10 + k * 8
        b.append((x, 15, 5, x + 4.5, 15 + 3 + k * 2 % 5, 10, g))
    return b


p("object_6", "Object 6「鏡子」", "Object 6: The Mirror", (16, 28, 2),
  [(-8, 0, 14, 24, 26, 16, "brass"), (-6.5, 1.5, 13.6, 22.5, 24.5, 14.4, "mirror"), (0, 26, 14, 16, 31, 16, "exit_green")], wall=True, hard=-1, light=3)
p("object_10", "Object 10「稻草人」", "Object 10: The Scarecrow", (12, 32, 10),
  [(7, 0, 7, 9, 26, 9, "wood"), (-6, 19, 7.2, 22, 21, 8.8, "wood"), (3.5, 10, 5.5, 12.5, 22, 10.5, "cloth_brown"), (-3, 17.5, 6, 3.5, 22, 10, "cloth_brown"), (12.5, 17.5, 6, 19, 22, 10, "cloth_brown"),
   (-6, 18, 6.5, -3, 21.5, 9.5, "straw"), (19, 18, 6.5, 22, 21.5, 9.5, "straw"), (4.5, 22, 4.5, 11.5, 28, 11.5, "straw"), (2, 27, 2, 14, 28.2, 14, "cloth_dark"), (5, 28, 5, 11, 31.8, 11, "cloth_dark"),
   (6, 24.5, 4.2, 7, 25.5, 4.6, "black"), (9, 24.5, 4.2, 10, 25.5, 4.6, "black"), (4, 0, -3, 12, 0.8, 3, "bone")], hard=-1)
p("object_11", "Object 11「幽鬼燈光」", "Object 11: Ghostlight", (10, 32, 10),
  [(3, 0, 3, 13, 1.5, 13, "iron_dark"), (7.2, 1.5, 7.2, 8.8, 23, 8.8, "iron_dark"), (6, 22, 6, 10, 23.5, 10, "brass"), (5.8, 23.5, 5.8, 10.2, 29, 10.2, "bulb"),
   (4.8, 23, 4.8, 5.4, 30, 5.4, "iron_dark"), (10.6, 23, 4.8, 11.2, 30, 5.4, "iron_dark"), (4.8, 23, 10.6, 5.4, 30, 11.2, "iron_dark"), (10.6, 23, 10.6, 11.2, 30, 11.2, "iron_dark"), (4.6, 30, 4.6, 11.4, 31, 11.4, "iron_dark")],
  light=15, hard=-1, used={"bulb": "black"})
p("object_18", "Object 18「留聲機」", "Object 18: The Phonograph", (14, 26, 14),
  [(2, 0, 2, 4, 9, 4, "wood_dark"), (12, 0, 2, 14, 9, 4, "wood_dark"), (2, 0, 12, 4, 9, 14, "wood_dark"), (12, 0, 12, 14, 9, 14, "wood_dark"), (1, 9, 1, 15, 10.5, 15, "wood_dark"),
   (3, 10.5, 3, 13, 14, 13, "wood"), (4, 14, 4, 12, 14.6, 12, "black"), (7.5, 14.6, 7.5, 8.5, 15.2, 8.5, "brass"), (11, 14, 11, 12, 20, 12, "brass"), (7, 19, 8, 13, 24, 13, "brass"), (5, 17.5, 5, 13, 26, 8, "brass")], hard=-1)
p("object_22", "Object 22「回溯機器」", "Object 22: Wayback Machine", (16, 28, 14),
  [(0, 0, 2, 2, 11, 15, "wood"), (14, 0, 2, 16, 11, 15, "wood"), (-2, 11, 1, 18, 12.5, 15, "wood"), (1, 12.5, 6, 15, 16, 15, "plastic_beige"), (2, 16, 6.5, 14, 26, 15, "plastic_beige"),
   (3.2, 17.5, 6.1, 12.8, 24.8, 6.6, "screen_green"), (1.5, 12.5, 1.5, 11, 13.3, 5, "plastic_beige"), (12.5, 12.5, 2, 14, 13.2, 4.5, "plastic_beige")], light=5, hard=-1)
p("object_41", "Object 41「電源插座」", "Object 41: Power Outlet", (6, 10, 1),
  [(5, 2, 15.2, 11, 10, 16, "bone"), (7, 7, 15, 7.6, 8.6, 15.3, "black"), (8.4, 7, 15, 9, 8.6, 15.3, "black"), (7, 3.6, 15, 7.6, 5.2, 15.3, "black"), (8.4, 3.6, 15, 9, 5.2, 15.3, "black")],
  wall=True, hard=-1, used={"bone": "black"})
p("object_47", "Object 47「BackROM」", "Object 47: BackROM", (16, 24, 14),
  [(0, 0, 3, 16, 7, 16, "wood_dark"), (2, 7, 6, 14, 19, 16, "plastic_dark"), (3.2, 8.5, 5.6, 12.8, 17.5, 6.1, "screen_blue"), (3, 7, 1, 11, 9, 5, "plastic_grey"), (5, 9, 2, 9, 9.6, 4, "black"), (12, 7, 1.5, 15, 7.8, 4, "red")], light=6, hard=-1)
p("object_52", "Object 52「Y'an'Kụ 的使者」", "Object 52: Herald of Y'an'Kụ", (14, 32, 14),
  [(1, 0, 1, 15, 2, 15, "stone"), (2.5, 2, 2.5, 13.5, 3, 13.5, "stone"), (4, 20, 4, 12, 28, 12, "relic"), (3, 22, 6, 13, 26, 10, "relic"), (6, 22, 3, 10, 26, 13, "relic"), (6, 19, 6, 10, 29, 10, "relic")], hard=-1, light=2)
p("object_60", "Object 60「王座」", "Object 60: The Throne", (14, 26, 14),
  [(2, 0, 2, 3.5, 9, 3.5, "iron_green"), (12.5, 0, 2, 14, 9, 3.5, "iron_green"), (2, 0, 12.5, 3.5, 26, 14, "iron_green"), (12.5, 0, 12.5, 14, 26, 14, "iron_green"), (1.5, 9, 1.5, 14.5, 10.5, 14.5, "iron_green"),
   (3.5, 12, 13, 12.5, 13.5, 13.8, "iron_green"), (3.5, 22.5, 13, 12.5, 24.5, 13.8, "iron_green"), (5.2, 13.5, 13, 6.2, 22.5, 13.6, "iron_green"), (7.5, 13.5, 13, 8.5, 22.5, 13.6, "iron_green"), (9.8, 13.5, 13, 10.8, 22.5, 13.6, "iron_green"),
   (1.5, 15, 2, 3.2, 16.3, 13, "iron_green"), (12.8, 15, 2, 14.5, 16.3, 13, "iron_green"), (2, 10.5, 2, 3.2, 15, 3.2, "iron_green"), (12.8, 10.5, 2, 14, 15, 3.2, "iron_green")], hard=-1)
p("object_61", "Object 61「鹽水中的流浪者」", "Object 61: Bryson's Boat", (16, 20, 16),
  [(3, 0, -10, 13, 2, 26, "wood"), (0, 2, -12, 3, 7, 28, "wood"), (13, 2, -12, 16, 7, 28, "wood"), (2, 2, 26, 14, 8, 30, "wood"), (4, 2, -15, 12, 8, -11, "wood"), (3, 3.5, 14, 13, 4.5, 18, "wood_dark"),
   (7.2, 2, 5, 8.8, 32, 6.6, "wood_dark"), (7.6, 9, 7, 8.4, 29, 24, "cloth_white"), (7.4, 8, 6, 8.6, 9, 25, "wood_dark")], hard=-1)
p("object_65", "Object 65「麥迪遜大道的人體模型」", "Object 65: The Mannequin of Madison Avenue", (10, 32, 10),
  [(3, 0, 3, 13, 1, 13, "wood_dark"), (5, 1, 6.5, 7.5, 13, 9.5, "mannequin"), (8.5, 1, 6.5, 11, 13, 9.5, "mannequin"), (4.5, 13, 6, 11.5, 23.5, 10, "cloth_dark"), (2.5, 12, 6.7, 4.5, 23, 9.3, "mannequin"), (11.5, 12, 6.7, 13.5, 23, 9.3, "mannequin"),
   (7, 23.5, 7, 9, 25, 9, "mannequin"), (5.3, 25, 5, 10.7, 31.5, 11, "mannequin")], hard=-1)
_corpse = [(4, 0, -4, 12, 4, 9, "cloth_dark"), (4, 0, 9, 7.6, 3.5, 23, "cloth_dark"), (8.4, 0, 9, 12, 3.5, 23, "cloth_dark"), (1.2, 0, -3, 4, 3, 8, "cloth_dark"), (12, 0, -10, 14.6, 3, -1, "cloth_dark"),
           (5, 0, -11, 11, 5, -4.5, "hair"), (12.2, 0, -12.5, 14.4, 2.5, -10, "skin")]
p("object_70", "Object 70「提公事包的屍體」", "Object 70: The Weary Corpse", (14, 4, 14), _corpse + [(14, 0, -16, 24, 7, -13, "leather"), (18, 7, -15, 20, 8, -14, "brass")], hard=-1)
p("lost_corpse", "失落一族的屍體", "Body of the Lost", (14, 4, 14),
  [(4, 0, -4, 12, 4, 10, "cloth_blue"), (4, 0, 10, 7.6, 3, 22, "cloth_blue"), (8.4, 0, 10, 12, 3, 22, "cloth_blue"), (0.5, 0, -2, 4, 2.6, 7, "cloth_blue"), (12, 0, -2, 15.5, 2.6, 7, "cloth_blue"), (5, 0, -11, 11, 5, -4.5, "bone"), (6.5, 4, 1, 9.5, 5, 3, "crystal")], hard=-1)
put("block:lost_corpse", "floor", 0.012, [8], ["CAVE"])
p("object_81", "Object 81「是我們殺死了他」", "Object 81: \"We Killed Him\"", (12, 22, 10),
  [(3, 0, 4, 13, 7, 13, "stone"), (4, 7, 5, 12, 17, 12, "silver"), (5, 8, 4.7, 11, 15.5, 5.1, "silver"), (10, 11, 4.4, 10.6, 12.5, 4.8, "iron_dark"), (5, 17, 6, 11, 18.5, 11, "silver"), (6.2, 18.5, 7.2, 9.8, 20, 9.8, "silver"), (7.4, 20, 7.9, 8.6, 21.5, 9.1, "silver")], light=2, hard=-1)
p("object_84", "Object 84「自由電視」", "Object 84: Free TV", (14, 16, 12),
  [(1, 1, 3, 15, 14, 14, "clay"), (2.5, 3, 2.6, 11.5, 12.5, 3.2, "screen_static"), (12.3, 9, 2.4, 14, 10.7, 3.1, "clay_dark"), (12.3, 6, 2.4, 14, 7.7, 3.1, "clay_dark"), (2, 0, 4, 4, 1, 13, "clay_dark"), (12, 0, 4, 14, 1, 13, "clay_dark"),
   (6, 14, 8, 6.6, 21, 8.6, "clay_dark"), (9.4, 14, 8, 10, 21, 8.6, "clay_dark")], light=7, hard=-1)
p("object_89", "Object 89「前任監督者 Kat」", "Object 89: Kat's Grave", (12, 11, 6), [(2, 0, 5, 14, 9, 10.5, "stone_moss"), (3.5, 9, 5.5, 12.5, 11, 10, "stone_moss"), (0, 0, -8, 16, 1, 5, "dirt")], hard=-1)
_fib = lambda m: [(1, 3, 15.2, 15, 4, 16, m), (0, 6, 15.2, 16, 6.8, 16, m), (2, 9, 15, 16, 10, 16, m), (0, 12, 15.2, 12, 12.7, 16, m), (5, 3, 15, 6, 12.5, 16, m)]
p("object_90_clear", "Object 90「半透明光纖」", "Object 90: Clear Optical Fibre", (16, 14, 1), _fib("fiber_clear"), wall=True, light=3, hard=1)
p("object_90_blue", "Object 90「藍色光纖」", "Object 90: Blue Optical Fibre", (16, 14, 1), _fib("fiber_blue"), wall=True, light=6, hard=1)
p("object_90_curved", "Object 90「曲空間光纖」", "Object 90: Curved-space Fibre", (16, 14, 1), _fib("fiber_purple"), wall=True, light=4, hard=-1)
p("object_97", "Object 97「萬物機器」", "Object 97: The Everything Machine", (16, 32, 16),
  [(-12, 0, -4, 28, 4, 24, "plastic_dark"), (-10, 4, 0, 26, 26, 22, "plastic_white"), (-5, 9, -0.6, 7, 20, 0.2, "glass_pink"), (10, 15, -0.5, 22, 22, 0.2, "screen_blue"), (10, 8, -0.8, 13, 11, 0.2, "red"), (15, 8, -0.8, 18, 11, 0.2, "exit_green"),
   (-8, 26, 4, 0, 32, 12, "iron"), (6, 26, 6, 22, 29, 18, "iron"), (-13, 5, 6, -10, 9, 16, "iron_dark"), (26, 5, 6, 29, 9, 16, "iron_dark")], light=9, hard=-1)

p("wifi_sign", "無線網路告示", "Wi-Fi Notice", (10, 12, 1), [(3, 3, 15.4, 13, 14, 16, "paper"), (4.5, 11, 15.2, 11.5, 12, 15.5, "black"), (4.5, 8.5, 15.2, 10, 9.2, 15.5, "black"), (4.5, 6.5, 15.2, 11, 7.2, 15.5, "black")], wall=True, hard=0.5)
put("block:wifi_sign", "back", 0.006, [0, 4, 11, 13], ["OFFICE", "HOTEL", "CITY", "MALL"])
p("gashapon", "豆奶扭蛋機", "Soy Milk Capsule Machine", (14, 27, 14),
  [(1, 0, 1, 15, 11, 15, "red"), (4, 2, 0.4, 12, 7, 1.2, "black"), (6, 8, 0, 10, 10, 1, "plastic_grey"), (1.5, 11, 1.5, 14.5, 23, 14.5, "glass"), (3, 11, 3, 13, 17, 13, "candy"), (1, 23, 1, 15, 26, 15, "red")], light=8, hard=-1)
put("block:gashapon", "back", 0.012, [4])
p("slot_machine", "拉霸機", "Slot Machine", (14, 30, 12),
  [(1, 0, 3, 15, 12, 15, "red"), (1, 12, 6, 15, 24, 15, "wood_dark"), (2.5, 14, 5.4, 13.5, 21, 6.2, "bone"), (3, 15.5, 5, 6, 19.5, 5.6, "candy"), (6.5, 15.5, 5, 9.5, 19.5, 5.6, "brass"), (10, 15.5, 5, 13, 19.5, 5.6, "candy"),
   (0.5, 24, 5, 15.5, 29, 15, "neon"), (15, 13, 9, 16, 22, 10, "iron"), (14.8, 21, 8.6, 16.4, 23, 10.4, "red"), (3, 12, 3, 13, 12.6, 6, "brass")], light=10, hard=-1)
put("block:slot_machine", "back", 0.008, [5])
p("raffle_drum", "斯拉姆城鑄造廠抽獎箱", "Slam City Foundry Raffle", (16, 24, 14),
  [(0, 0, 2, 2, 14, 14, "iron_dark"), (14, 0, 2, 16, 14, 14, "iron_dark"), (2, 8, 3, 14, 20, 13, "glass_pink"), (4, 9, 5, 12, 13, 11, "paper"), (-1, 13, 7, 2, 15, 9, "brass"), (14, 13, 7, 18, 15, 9, "brass"), (0, 21, 6, 16, 27, 7, "neon")], light=8, hard=-1)
put("block:raffle_drum", "back", 0.02, [226])
p("fence_gate_safe", "保險箱", "Safe", (12, 12, 11), [(2, 0, 4, 14, 12, 15, "iron_dark"), (3, 1, 3.4, 13, 11, 4.2, "iron"), (6.5, 5, 2.6, 9.5, 8, 3.6, "brass"), (11, 4, 2.8, 12, 8, 3.6, "brass")], hard=-1)
put("block:fence_gate_safe", "corner", 0.004, [9])

# ---------- 攤位與商店 ----------
p("meg_desk", "M.E.G. 服務台", "M.E.G. Desk", (16, 32, 16),
  [(-14, 0, 2, 30, 13, 4, "cloth_blue"), (-15, 13, 1, 31, 14.5, 10, "wood"), (-10, 14.5, 4, -3, 15.2, 8, "paper"), (18, 14.5, 3, 26, 19.5, 8, "plastic_beige"), (-15, 26, 14.8, 31, 32, 16, "sign_meg")]
  + [(a, b, c + 6, d, e, f + 6, m2) for a, b, c, d, e, f, m2 in person("cloth_blue", "cloth_dark", hat="cloth_blue")], shop="meg_desk", base=True, light=7, hard=-1)
put("block:meg_desk", "floor", 0.004, [1, 4, 11])
p("shop_bntg", "B.N.T.G. 商人", "B.N.T.G. Trader", (16, 32, 16), stall("wood", "cloth_red", ["candy", "bone", "leather", "brass", "red"]), shop="bntg", base=True, light=7, hard=-1)
put("block:shop_bntg", "floor", 0.006, [10, 11])
p("shop_robotics", "後室機器人科技終端機", "Backrooms Robotics Terminal", (14, 28, 12),
  [(1, 0, 3, 15, 18, 14, "plastic_white"), (1, 18, 6, 15, 28, 14, "plastic_white"), (2.5, 19.5, 5.5, 13.5, 26.5, 6.3, "screen_blue"), (3, 18, 3.4, 13, 18.8, 6, "plastic_dark"), (4, 2, 2.4, 12, 8, 3.4, "black")], shop="robotics", light=8, hard=-1)
put("block:shop_robotics", "back", 0.004, [1, 11])
p("remodel_employee", "後室裝修公司員工", "Remodeling Co. Employee", (12, 32, 10),
  person("cloth_brown", "cloth_dark", hat="hardhat") + [(3.6, 11.5, 5.2, 12.4, 13, 10.8, "leather"), (11, 9, 4.6, 13, 13, 6.4, "spray")], base=True, light=6, hard=-1)
put("block:remodel_employee", "floor", 0.006, [3])
p("shop_stanley", "Stanley 鑰匙交易所", "Stanley's Key Exchange", (16, 32, 16), stall("wood_dark", "cloth_green", ["brass", "iron", "brass", "iron_dark", "brass"]), shop="stanley_keys", light=7, hard=-1)
put("block:shop_stanley", "floor", 0.003, [11])
p("shop_duck", "鴨子市集", "Duck Market", (16, 32, 16), stall("wood", "straw", ["duck", "duck", "duck", "orange", "duck"]), shop="duck_market", light=7, hard=-1)
put("block:shop_duck", "floor", 0.003, [4])
p("shop_goddess", "女神之饋贈", "The Goddess's Gift", (16, 32, 16), stall("wood_dark", "cloth_purple", ["wood", "bone", "crystal", "black", "paper"]), shop="goddess", light=7, hard=-1)
put("block:shop_goddess", "floor", 0.003, [11])
p("shop_maltose", "麥芽糖市場", "Maltose Market", (16, 32, 16), stall("wood", "orange", ["red", "red", "brass", "iron_dark", "red"]), shop="maltose", light=7, hard=-1)
put("block:shop_maltose", "floor", 0.003, [11])
p("shop_foreign", "外國攤販", "Foreign Trader", (16, 32, 16), stall("wood", "cloth_white", ["fruit", "fruit", "leather", "fruit", "bone"]), shop="foreign", light=7, hard=-1)
put("block:shop_foreign", "floor", 0.004, [10, 11])

# 礦石：耐高溫的聖晶、福友玉（Level 8 的岩壁）
put("block:jade_ore", "embed", 0.05, [8], ["CAVE"])
put("block:sage_ore", "embed", 0.08, [8])


# =====================================================================================================
#  攤販：(付出, 數量, 得到, 數量[, 款式, 每天限購, 第二樣付出, 數量])
# =====================================================================================================
AW = "almond_water"


def sell(a, an, out, n=1, v=-1, day=0, b=None, bn=0):
    return dict(a=a, an=an, b=b, bn=bn, out=out, n=n, v=v, day=day)


SHOPS = {
    "bntg": ("B.N.T.G. 商人", "B.N.T.G. Trader", False, [sell(AW, 2, "object_5"), sell(AW, 3, "object_74", 2, day=2), sell(AW, 12, "object_7", day=1), sell(AW, 2, "object_44"),
             sell("object_69", 10, "object_15", 6), sell(AW, 14, "object_17", day=2), sell(AW, 5, "cloth_bag"), sell("minecraft:gold_ingot", 1, AW, 4), sell("minecraft:emerald", 1, AW, 5)]),
    "meg_desk": ("M.E.G. 服務台", "M.E.G. Desk", False, [sell(AW, 1, "minecraft:bread", 3), sell(AW, 1, "minecraft:torch", 8), sell(AW, 2, "battery", 2), sell(AW, 6, "flashlight"), sell(AW, 3, "gloves"), sell("minecraft:paper", 8, AW, 1)]),
    "robotics": ("後室機器人科技", "Backrooms Robotics", False, [sell(AW, 10, "object_33", v=0), sell(AW, 15, "object_33", v=1), sell(AW, 15, "object_33", v=2), sell(AW, 10, "object_33", v=3), sell(AW, 8, "object_33", v=4), sell(AW, 8, "object_33", v=5),
                 sell(AW, 16, "object_49", day=1, b=AW, bn=8), sell(AW, 1, "battery", 1)]),
    "stanley_keys": ("Stanley 鑰匙交易所", "Stanley's Key Exchange", False, [sell(AW, 16, "object_2", day=1, b=AW, bn=16), sell("object_2", 1, AW, 16)]),
    "duck_market": ("鴨子市集", "Duck Market", False, [sell(AW, 6, "object_63"), sell("minecraft:bread", 2, AW, 1)]),
    "goddess": ("女神之饋贈", "The Goddess's Gift", False, [sell(AW, 14, "object_31", day=1), sell(AW, 3, "minecraft:candle", 4), sell(AW, 5, "minecraft:name_tag")]),
    "maltose": ("麥芽糖市場", "Maltose Market", False, [sell(AW, 1, "object_23", 24), sell(AW, 16, "shotgun", day=1), sell(AW, 1, "minecraft:honey_bottle", 2)]),
    "foreign": ("外國攤販", "Foreign Trader", True, [sell(AW, 2, "object_85", 2), sell(AW, 1, "minecraft:sweet_berries", 8), sell(AW, 4, "minecraft:cooked_beef", 6), sell(AW, 3, "minecraft:leather", 4)]),
    "black_market": ("黑市", "Black Market", False, [sell(AW, 12, "object_201", day=1), sell(AW, 10, "object_92", day=1), sell(AW, 16, "power_outlet", day=1, b=AW, bn=16), sell(AW, 8, "object_48", day=2), sell(AW, 14, "object_3", day=1),
                     sell("minecraft:diamond", 24, "object_46", day=1, b=AW, bn=16)]),
    "wanderer": ("以物易物", "Barter", False, [sell("minecraft:rotten_flesh", 8, AW, 1), sell("minecraft:bone", 8, "battery", 2), sell(AW, 1, "minecraft:cooked_beef", 3), sell(AW, 3, "object_74", 1, day=2),
                 sell("minecraft:iron_ingot", 4, AW, 2), sell(AW, 2, "minecraft:arrow", 12), sell(AW, 5, "minecraft:golden_carrot", 6, day=2)]),
    "memory_merchant": ("記憶商人", "Memory Merchant", False, [sell(AW, 6, "memory_juice", day=2), sell(AW, 5, "object_7", day=1), sell("memory_worm", 2, AW, 3), sell("brain", 1, AW, 2)]),
}

# 只有 Wiki 說放在箱子裡的，才放進箱子
LOOT = {"level_1": [("object_37", 14, 1, 5), ("object_74", 5, 1, 3), ("gloves", 3, 1, 1)], "level_5": [("object_4", 3, 1, 1)]}

# =====================================================================================================
#  做法
# =====================================================================================================
RECIPES = [
    # (類型, 材料, 成品, 數量[, 圖樣])
    ("shaped", {"G": "minecraft:glass", "K": "object_2", "M": "memory_juice", "B": "brain", "I": "minecraft:iron_ingot", "E": "battery"}, "object_99", 1, ["GKG", "MBM", "IEI"]),
    ("shapeless", ["blue_slurry", AW], "object_78", 2),
    ("shaped", {"C": "minecraft:copper_ingot", "G": "object_78"}, "battery", 4, ["C", "G", "C"]),
    ("shapeless", ["object_78", "object_15", "object_48", "minecraft:copper_ingot", "minecraft:copper_ingot"], "battery", 8),
    ("shaped", {"L": "minecraft:leather", "S": "minecraft:string", "W": "#minecraft:wool"}, "cloth_bag", 1, ["SLS", "WWW"]),
    ("shaped", {"S": "scrap_steel", "R": "minecraft:redstone"}, "object_49", 1, ["SSS", "SRS", "SSS"]),
    ("shapeless", ["memory_worm"] * 4 + [AW, "#minecraft:wool"], "raw_memory", 1),
    ("shapeless", ["object_37"] * 5 + [AW], "star_syrup", 1),
    ("shapeless", ["object_15"] * 6, "great_salt", 1),
    ("shapeless", ["dried_bark", "minecraft:brush"], "object_57", 1),
    ("shapeless", ["deer_blood", "deer_blood", AW], "object_201", 1),
    ("shapeless", ["wretch_sludge", "wretch_sludge", "object_44"], "object_20", 1),
    ("shapeless", ["wretch_sludge", "wretch_sludge", "object_48"], "object_20", 1),
    ("shaped", {"S": "stealer_skin"}, "object_92", 1, ["S S", "SSS"]),
    ("shapeless", ["seer_husk", "boiled_almond"], "object_365", 2),
    ("shapeless", ["object_74"], "warpberry_seeds", 2),
    ("shapeless", ["minecraft:leather_boots", "object_17", "object_17"], "silent_boots", 1),
    ("shapeless", [AW, "object_48"], "pain_water", 1),
    ("shaped", {"L": "minecraft:leather"}, "gloves", 1, ["L L"]),
    ("shapeless", ["object_16", "object_28", "minecraft:sugar"], "royal_shake", 2),
    ("shapeless", ["object_15", AW, "minecraft:sweet_berries"], "salt_cocktail", 1),
    ("shapeless", ["object_28", "minecraft:sugar", "minecraft:snowball"], "milk_icecream", 1),
    ("shapeless", ["minecraft:spider_eye", "fire_oil"], "fried_spider", 4),
    # 加熱：熔爐與營火都行
    ("shapeless", [AW] * 4 + ["object_15"], "boiled_almond", 4),   # 一撮火鹽就能煮沸
    ("heat", AW, "boiled_almond"), ("heat", "raw_memory", "memory_juice"), ("heat", "object_15", "fire_oil"),
    ("heat", "crimson_bark", "boiled_bark"), ("heat", "boiled_bark", "dried_bark"), ("heat", "minecraft:spider_eye", "fried_spider"),
    ("heat", "object_82", "minecraft:glass"), ("heat", "object_30", "object_30", {"melted": True}),
]
