"""後室 Wiki 的物品（Object）定義：外觀、取得的層級、用途。

名稱與描述改寫自後室中文維基／英文維基的 Object 頁面（CC BY-SA 3.0）。
欄位：
  sprite/c1/c2  貼圖樣式與兩個主色
  rarity        c 常見 / u 少見 / r 稀有 / e 傳說（決定名字顏色與補給箱權重）
  levels        會出現在哪些層級的補給箱；anywhere 是在所有層級出現的權重
  food=(飢餓, 飽和) drink=飲用動畫  bottle=喝完還你玻璃瓶
  sanity/heal   理智、生命變化   fx=[(效果, 秒, 等級)]
  action        右鍵的特殊用途（見 ObjectItem.java）
  throw         丟出去的投擲物：dmg 傷害、explode 爆炸、fire、lightning 閃電、cloud 毒雲、water 擊退、flash 致盲
  cd 冷卻秒數  keep=用了不會消失  light=拿在手上算光源  equip=可以穿戴（head/chest/feet）  worn=穿著時的效果
  weapon        近戰傷害
"""

O = {}


def o(n, tw, en, sprite, c1, c2, rarity, desc_tw, desc_en, **kw):
    O[n] = dict(n=n, tw=tw, en=en, sprite=sprite, c1=c1, c2=c2, rarity=rarity, desc_tw=desc_tw, desc_en=desc_en, **kw)


# ---------- 飲料 ----------
o(3, "驅笑劑", "Smiler Repellent", "flask", 0xE8F4FF, 0x5A8FD8, "r",
  "極其稀少的液體，能讓笑魘退避。成分與來源都還是謎。", "An extremely rare liquid that drives Smilers away. Nobody knows what it is made of.",
  levels=[1, 178, 500, 628], drink=True, bottle=True, fx=[("backrooms:repellent", 600, 0)], sanity=5)
o(17, "寂靜汁液", "Liquid Silence", "flask", 0x15131A, 0x3A3448, "r",
  "由尖噬怪殘骸組成的黑色黏稠液體。喝下後周圍的聲音會消失，你也不再發出聲音。", "A black, viscous liquid made from the remains of Screechers. Drink it and the world goes quiet, and so do you.",
  levels=[93], drink=True, bottle=True, fx=[("invisibility", 90, 0)], sanity=-8)
o(26, "女郎的墨水", "Maiden's Ink", "inkpot", 0x101018, 0x7A1F3A, "r",
  "寫進這個條目的內容都會在發布後立刻被刪除。", "Everything written into this entry is deleted the moment it is published.",
  anywhere=1, action="vanish")
o(28, "幸運豆奶", "Lucky O' Milk", "milk", 0xF3EEDC, 0x3C9A48, "u",
  "杏仁水的絕佳替代品，適合對堅果過敏的人。瓶身上的標籤印著四葉草。", "A soy drink and a great substitute for almond water if you are allergic to nuts. The label shows a four-leaf clover.",
  anywhere=3, drink=True, bottle=True, sanity=25, fx=[("luck", 300, 0)])
o(35, "暗黑修復瓶", "Dark Reparation Vial", "vial", 0x0B0A0E, 0x6B4FA0, "r",
  "裝著黑色液體的小瓶，鈍器打不破。能讓傷口迅速癒合，代價是心裡的某些東西。", "A small vial of black liquid that blunt force cannot break. Wounds close fast; something in your mind does not.",
  levels=[205], drink=True, bottle=True, heal=20, sanity=-30)
o(42, "瓶裝閃電", "Lightning in a Bottle", "bottle", 0xFFF6A0, 0x6FA8FF, "u",
  "儲存在玻璃瓶裡、大約十億焦耳的電荷。千萬別摔破它——除非你就是想摔破。", "About a billion joules of charge stored in a glass bottle. Do not drop it, unless you mean to.",
  anywhere=2, throw=dict(lightning=True), stack=4)
o(44, "腰果水", "Cashew Water", "bottle", 0xF0E6C8, 0xB8862F, "c",
  "外表很像杏仁水，非常危險。喝之前看清楚標籤。", "Looks a lot like almond water and is very dangerous. Read the label before you drink.",
  levels=[3, 4, 6, 8, 11], anywhere=3, drink=True, bottle=True, sanity=-20, fx=[("poison", 12, 1), ("nausea", 15, 0)])
o(48, "液態痛苦", "Liquid Pain", "vial", 0x8A0F18, 0xD8D0C8, "r",
  "金髮、藍瞳、白膚、有雀斑。喝下去的人會分到某個人的痛。", "Blond hair, blue eyes, pale skin, freckles. Whoever drinks it gets a share of someone else's pain.",
  levels=[3, 800, 986], drink=True, bottle=True, fx=[("wither", 8, 0), ("strength", 60, 1)], sanity=-15)
o(59, "祈禱杯", "Prayer Glass", "cup", 0xC8E8F0, 0xE0C060, "r",
  "用一種名字早已失傳的古老晶體鍛造的酒杯。倒進去的水會變得能夠療傷。", "A goblet forged from an ancient crystal whose name has been lost. Water poured into it heals.",
  anywhere=1, drink=True, keep=True, cd=120, heal=8, fx=[("regeneration", 10, 0)])
o(66, "利維坦之牙", "Leviathan's Tooth", "tooth", 0xE8E0C8, 0x8A2020, "e",
  "警告：血液、身體恐怖、非法器官交易。碾碎服下的人會暫時獲得不屬於人類的力量。", "Warning: blood, body horror, illegal organ trade. Ground up and swallowed, it lends strength that is not human.",
  anywhere=1, food=(1, 0.1), fx=[("strength", 120, 1), ("hunger", 60, 2)], sanity=-15)
o(100, "超級杏仁水", "Super Almond Water", "bottle", 0xFFF8E8, 0xE8B040, "e",
  "比杏仁水更濃、更純的版本，傳說能讓人完全清醒過來。", "A denser, purer form of almond water, said to bring a wanderer fully back to their senses.",
  levels=[4, 18, 135, 532, 718], drink=True, bottle=True, sanity=100, heal=10, fx=[("regeneration", 20, 1)])
o(201, "光暈抗病毒血清", "Halo Antiserum", "vial", 0xBFE8FF, 0xF0F0FF, "r",
  "不透明的虹彩液體，光照下像碎鑽一樣閃爍。能清除身上幾乎所有的異常狀態。", "An opaque, iridescent liquid that glitters like crushed diamond. Clears almost any affliction.",
  anywhere=1, drink=True, bottle=True, action="cure", sanity=10)
o(365, "知茶", "Seer Tea", "cup", 0x9A6A3A, 0xE8E0D0, "e",
  "用某種實體研碎後泡成的茶。喝下的人會「看見」這一層的出口，也看見牆後的東西。", "Brewed from a ground-up entity. Whoever drinks it sees this level's exits, and what is behind the walls.",
  anywhere=1, drink=True, action="reveal", fx=[("backrooms:sight", 60, 0)], sanity=-10)
o(61, "鹽水中的流浪者", "Vagrants in Saltwater", "can", 0x7AA0B8, 0xD0D8E0, "c",
  "B.N.T.G. 食品部的一系列罐頭食品，以已故的部門負責人命名。可以放很久。", "A line of B.N.T.G. canned food named after the late head of its food department. Keeps for a very long time.",
  levels=[4, 5, 7, 8, 10], anywhere=4, food=(7, 0.8))

# ---------- 食物 ----------
o(5, "糖果", "Candy", "candy", 0xFF8A20, 0x5A2A8A, "c",
  "B.N.T.G. 在萬聖節期間生產的各種糖果。每一顆的效果都不太一樣。", "Assorted candy made by the B.N.T.G. for Halloween. No two pieces do quite the same thing.",
  levels=[532], anywhere=4, food=(2, 0.2), action="candy", stack=16)
o(9, "呆呆口香糖", "Dumb Gum", "gum", 0xFF9A30, 0xFFFFFF, "c",
  "嚼了會讓人變得遲鈍、放鬆。常在販賣機裡找到。", "Chewing it makes you slow and relaxed. Often found in vending machines.",
  levels=[201], anywhere=3, food=(1, 0.1), sanity=12, fx=[("slowness", 30, 0), ("nausea", 6, 0)], stack=16)
o(16, "皇家口糧", "Royal Rations", "ration", 0xC8A040, 0x7A2030, "r",
  "不會變質的食物，在整個後室都很罕見。是最受歡迎的營養來源，也是很好的交易籌碼。", "Food that never spoils, rare anywhere in the Backrooms. A favourite source of nutrition and a valuable trade good.",
  anywhere=2, food=(10, 1.2), sanity=10)
o(30, "油膩棉花糖", "Greasy Marshmallows", "marshmallow", 0xF4EEE0, 0xD8C8A0, "c",
  "又甜又軟，吃了能補充體力。流浪者很喜歡它們。", "Sweet and soft, and good for a quick burst of energy. Wanderers love them.",
  levels=[0], anywhere=4, food=(4, 0.4), sanity=5, fx=[("speed", 30, 0)], stack=16)
o(37, "星形糖", "Star Candy", "star", 0xFFD040, 0xFF70B0, "u",
  "來源不明的彩色糖果，通常在 Level 1 找到。吃下去會平靜下來。", "Colourful candy of unknown origin, usually found in Level 1. Eating it calms you down.",
  levels=[1, 6], anywhere=1, food=(2, 0.3), sanity=18, action="calm", stack=16)
o(56, "後室終極食譜", "Ultimate Backrooms Cookbook", "book", 0xD84030, 0xF0E0C0, "u",
  "一本 15 頁的小冊子，被影印分發到各個層級。照著做，至少不會餓死。", "A 15-page booklet copied and handed out across the levels. Follow it and at least you will not starve.",
  levels=[6, 11, 66, 800], action="lore", keep=True)
o(67, "巧克力排", "ChocoBytes", "bar", 0x6A3A1A, 0xE8C040, "c",
  "歡迎來到巧克力革命的世界！這款能量棒會徹底顛覆你的期待。", "Welcome to the chocolate revolution! This energy bar will blow your expectations away.",
  anywhere=3, food=(5, 0.6), fx=[("speed", 60, 0)], stack=16)
o(73, "超級綠色超級蘋果！", "SuperGreen SuperApples!", "apple", 0x60D040, 0x2A7A20, "u",
  "酸甜刺激，回味無窮；喚醒味蕾，更喚醒你！（副作用請參閱背面說明）", "Sweet, sour, thrilling! Wakes up your taste buds, and you! (See back for side effects.)",
  levels=[174], anywhere=2, food=(4, 0.5), fx=[("speed", 45, 1), ("haste", 45, 1), ("nausea", 8, 0)])
o(74, "遷躍漿果", "Warpberries", "berries", 0xD02040, 0x40A030, "u",
  "外形和味道都跟前廳的草莓一樣。吃下去之後，你不會待在原地。", "They look and taste just like Frontrooms strawberries. Eat one and you will not stay where you are.",
  levels=[1, 2], anywhere=2, food=(3, 0.3), action="warp", stack=16)
o(85, "亞格魯格亞果", "Yagrugya Fruit", "fruit", 0xB060D0, 0x60A040, "r",
  "（呀－咕嚕－嗝－呀）只在後室少數地方生長的水果，吃完會打嗝。", "(Ya-gru-gyah.) A fruit that grows in only a few places in the Backrooms. It makes you burp.",
  levels=[10, 11, 194], food=(5, 0.6), fx=[("regeneration", 6, 0)], action="burp")
o(25, "巴別潤唇膏", "Babel Balm", "balm", 0xD04040, 0xE8E0D0, "u",
  "裝在無標籤紅色膠囊裡的潤唇膏。塗上之後，你能聽懂、也能說出任何語言。", "A lip balm found in unlabelled red capsules. Put it on and you can understand and speak any language.",
  levels=[0, 2, 3, 4, 11], fx=[("backrooms:babel", 600, 0)], sanity=5)

# ---------- 光源 ----------
o(8, "小檯燈", "Lamp", "lamp", 0xF0E8B0, 0x4A5A6A, "u",
  "後室機器人科技研發的小檯燈，會自己走路。拿著它就有光——但它上面好像有針孔攝影機。", "A little desk lamp from Backrooms Robotics that walks on its own. It gives you light, though it seems to have pinhole cameras.",
  anywhere=2, light=True, keep=True, action="lore")
o(11, "幽鬼燈光", "Ghost Light", "lantern", 0x90F0E0, 0x3A4A48, "u",
  "常出現在層級陰暗角落的提燈，大多在 Level 74 被發現。它的光會引誘人往深處走。", "A lantern often found in dark corners, mostly in Level 74. Its light lures people deeper in.",
  levels=[74], anywhere=1, light=True, keep=True, sanity=-2, cd=5, action="lore")
o(38, "紅白光", "Red Light White Light", "lamp", 0xFF4040, 0xF0F0F0, "r",
  "後室機器人科技設計的提燈，「絕對安全」。紅光亮起的時候不要動。", "A lamp designed by Backrooms Robotics and \"absolutely safe\". When it glows red, do not move.",
  levels=[522], light=True, keep=True, action="lore")
o(68, "奧塔瓦靜謐燈", "Ottava Lamp", "lantern", 0xFFC870, 0x5A3A2A, "r",
  "希望是將靈魂與存在綁定的紐帶。拿著它的人會覺得一切都會好起來。", "Hope is the bond that ties a soul to existence. Whoever holds it feels everything will be all right.",
  anywhere=1, light=True, keep=True, sanity=10, cd=60)
o(90, "光纖", "Light Wire", "wire", 0x80E0FF, 0x2A3A4A, "c",
  "後室裡的幾種電纜線，透過發射或接收光來運作。拿著它，前面的路會亮一點。", "A kind of cable found in the Backrooms that works by emitting or receiving light. Hold it and the way ahead looks a little brighter.",
  anywhere=3, light=True, keep=True)
o(216, "海魯姆神燈", "Heluum Lamp", "lantern", 0xFFB040, 0x6A4A30, "r",
  "外觀酷似 70 年代油燈：鏽蝕的金屬底座與提把，薄玻璃燈罩圍著不會熄滅的火焰。", "Looks like a 1970s oil lamp: a rusted metal base and handle, and a thin glass shade around a flame that never goes out.",
  levels=[9], light=True, keep=True)

# ---------- 武器與投擲物 ----------
o(15, "火鹽", "Fire Salt", "shard", 0xFF8A30, 0xFFD080, "u",
  "具有揮發性的橙色半透明晶體碎片。用力丟出去會爆燃。", "Volatile, translucent orange crystal shards. Throw one hard and it bursts into flame.",
  anywhere=2, throw=dict(explode=1.6, fire=True), stack=16)
o(19, "滋水槍", "Squirt Gun", "squirt", 0x40A0FF, 0xFFD040, "c",
  "普通水槍的樣子，綁著一個儲罐。射出去的水足以把東西推開。", "An ordinary-looking water gun strapped to a tank. The jet is strong enough to push things back.",
  anywhere=2, throw=dict(water=True), keep=True, cd=1)
o(20, "瑞薩毒氣", "Rixa Gas", "canister", 0xD86060, 0x3A3A3A, "r",
  "極其危險的生化武器，淺紅色的氣體，無羈常在衝突中使用。", "An extremely dangerous biochemical weapon. The pale red gas is often used by the Unbounded in their conflicts.",
  levels=[4, 11, 76], throw=dict(cloud=True), stack=4)
o(23, "爆團彈", "Clumpshot", "shell", 0xC03020, 0xE0B040, "r",
  "「如果有竊賊，我會用我最信任的霰彈槍、裝上爆團彈，把他們統統打包送走。」", "\"If thieves ever show up, I send them packing with my trusted shotgun, loaded with clumpshot.\"",
  anywhere=1, throw=dict(dmg=4, pellets=6), stack=8)
o(49, "壓縮立方", "Compression Cube", "cube", 0x8A9098, 0x40C0E0, "u",
  "後室機器人科技製造的防身用投擲武器，由加固鋼材製成。", "A throwable self-defence weapon made by Backrooms Robotics from reinforced steel.",
  anywhere=2, throw=dict(dmg=9), stack=8)
o(69, "氙彈珠", "Xenon Marble", "marble", 0xA0D8FF, 0x4060FF, "u",
  "平均 2.5 公分的小水晶球，裡面封著氙氣。摔碎時會爆出刺眼的閃光。", "Small crystal balls about 2.5 cm across with xenon sealed inside. They burst into a blinding flash when smashed.",
  levels=[6, 16], anywhere=1, throw=dict(flash=True), stack=16)
o(71, "精靈槍", "Pixie Gun", "gun", 0xD070E0, 0x40E0A0, "r",
  "形似槍枝的不穩定物品，沒人知道下一發會射出什麼。", "An unstable gun-shaped object. Nobody knows what the next shot will be.",
  levels=[8, 11], throw=dict(pixie=True), keep=True, cd=3)
o(75, "契訶夫之槍", "Chekhov's Gun", "rifle", 0x6A4A2A, 0x3A3A3A, "e",
  "如果第一幕牆上掛著一把槍，第三幕它就一定要開火。它只在該開的時候開。", "If a gun hangs on the wall in the first act, it must fire by the third. It only fires when it is time.",
  levels=[1], throw=dict(dmg=30), keep=True, cd=600)
o(80, "懲罰者", "Retributor", "baton", 0xE0E0E8, 0x8A60D0, "r",
  "只在阿爾戈斯之眼內部使用的精神裝置。它會傷人，也會傷到心懷不軌的使用者。", "A psychic device used only inside the Eye of Argos. It hurts its target, and it hurts a user with ill intent.",
  anywhere=1, weapon=7)

# ---------- 裝置 ----------
o(4, "反歐幾里得裝置", "Deuclidator", "device", 0x8A6A40, 0x40E0FF, "r",
  "最初在 Level 5 的補給箱裡發現的小型機械，又叫經緯織線機。能讓你穿過眼前的牆。", "A small machine first found in supply crates in Level 5, also called a warp-weaver. It lets you pass through the wall in front of you.",
  levels=[5, 145], action="blink", keep=True, cd=8)
o(18, "留聲機", "The Phonograph", "phonograph", 0x8A5A2A, 0xD8B040, "r",
  "可以在旅館的某個房間找到。播的歌讓人想家。", "Found in a certain room of the hotel. The songs it plays make you homesick.",
  levels=[5], action="music", keep=True, cd=150, sanity=8)
o(22, "回溯機器", "Wayback Machine", "computer", 0xD8D0B8, 0x30A050, "r",
  "稀有的老式電腦，能把物品恢復到它過去的樣子。對著你自己用的話……", "A rare vintage computer that can restore an object to an earlier state. Used on yourself...",
  anywhere=1, action="rewind", keep=True, cd=60)
o(32, "現實清新劑", "Reality Freshener", "spray", 0x70D0C0, 0xF0F0F0, "u",
  "後室裝修公司的常用設備。噴一下，附近的現實會穩定一點。", "Standard equipment of the Backrooms Renovation Company. One spray and reality nearby steadies a little.",
  anywhere=2, action="cure", sanity=15, stack=4)
o(33, "機械寵物", "RoboPet", "robopet", 0xB0B8C0, 0xFF5050, "u",
  "「我們是後室機器人科技。我們想要獲取您的資訊，並且我們需要它。」", "\"We are Backrooms Robotics. We want your information, and we need it.\"",
  levels=[800, 988], action="lore", keep=True, sanity=6, cd=30)
o(34, "盒式錄音機", "Cassette Recorder", "radio", 0x3A3A40, 0xD8A040, "u",
  "比較罕見的東西。「音樂家」如果對某人有好感，會送他一台。", "Fairly rare. When the Musician takes a liking to someone, they give them one.",
  anywhere=1, action="music", keep=True, cd=150, sanity=6)
o(77, "全自主便攜式收音機", "Involuntarily Portable Radio", "radio", 0x5A6A4A, 0xE0E0D0, "u",
  "一台普通的便攜式收音機，右側印著字母 Q。它不會讓你丟下它。", "An ordinary portable radio with the letter Q on its right side. It will not let you leave it behind.",
  levels=[2], action="radio", keep=True, cd=20, sticky=True)
o(84, "自由電視", "LiberTV", "tv", 0x4A3A2A, 0x80C0E0, "r",
  "一台古老的電視，讓人想起二十世紀的電視型號。它總是在播別人的畫面。", "An ancient television reminiscent of early 20th-century sets. It always shows someone else's picture.",
  levels=[19], action="radio", keep=True, cd=20)
o(86, "現實滯後機", "Reality Lag Machine", "device", 0x3A4A5A, 0xF0D040, "r",
  "（以下內容高度虛構。）啟動後，周圍的一切都會慢下來，只有你不會。", "(The following is highly fictional.) Switch it on and everything around you slows down, except you.",
  anywhere=1, action="slow_near", keep=True, cd=90)
o(91, "無唱片機", "The Recordless Player", "phonograph", 0x6A4A2A, 0x202020, "r",
  "在 Level 9 發現的木質發條留聲機，裡面沒有唱片，卻還是會播出聲音。", "A wooden wind-up phonograph found in Level 9. There is no record inside, yet it still plays.",
  levels=[9], action="music", keep=True, cd=150, sanity=-4)
o(93, "後室第一台便攜式計算機！", "The Backrooms' First Portable Computer!", "laptop", 0x3A3A44, 0x60D0FF, "r",
  "後室裝修公司研發的輕便筆記型電腦，又稱 P.D.C.。內建層級資料庫。", "A lightweight laptop developed by the Backrooms Renovation Company, also called the P.D.C. It has a level database built in.",
  anywhere=1, action="reveal", keep=True, cd=30)
o(94, "Back OS™", "Back OS™", "floppy", 0xE8D040, 0x3A3A3A, "u",
  "跟 Windows 95 的 logo 一模一樣，只是全部都是黃色的。也許是我們之中某人的傑作。", "Identical to the Windows 95 logo, except that it is all yellow. Maybe one of us made it.",
  levels=[0, 102, 400, 502], action="lore", keep=True)
o(95, "時之神格", "Temporal Apotheosis", "watch", 0xE0C060, 0x3A3020, "e",
  "正面看就是十九世紀的歐洲懷錶，但背後的電池艙藏著一個時間顯示器。按下去，時間會往回走。", "From the front it is a 19th-century European pocket watch, but the battery compartment hides a time display. Press it and time runs back.",
  levels=[0, 1, 9, 103, 906], action="rewind", keep=True, cd=120)
o(97, "萬物機器", "The Everything Machine", "device", 0xE0E0E0, 0xFF60A0, "e",
  "目前對它的本質有極大的誤解。它能給你任何東西，但每一次都要付出代價。", "Its nature is widely misunderstood. It can give you anything, but every time there is a price.",
  levels=[389], action="random_item", keep=True, cd=600, sanity=-25)
o(99, "赫爾墨斯裝置", "Hermes Device", "device", 0xE8C060, 0xFFFFFF, "r",
  "以腳程飛快、替眾神傳令的赫爾墨斯為名。裝上它，你會跑得飛快。", "Named after Hermes, swift of foot and messenger of the gods. Strap it on and you run like the wind.",
  levels=[6, 56], fx=[("speed", 90, 2), ("jump_boost", 90, 1)], keep=True, cd=180, action="use")
o(98, "致那些空洞的人", "To the Hollow Ones", "usb", 0x3060D0, 0xE0E0E0, "r",
  "一個寫著「P.P.S.」的藍色 USB。插上電腦會生成詩，最後一行通常是對未來的預言。", "A blue USB stick marked \"P.P.S.\". Plugged in, it writes a poem; the last line is usually a prophecy.",
  anywhere=1, action="prophecy", keep=True, cd=300)

# ---------- 紙、書、卡 ----------
o(31, "通靈板", "Ouija Board", "board", 0x2A2018, 0xE0D0A0, "r",
  "燒焦的木製通靈板，用黑漆寫著字母、數字與「是」「否」「再見」。問它出口在哪裡。", "A charred wooden Ouija board painted with letters, numbers, YES, NO and GOODBYE. Ask it where the exit is.",
  levels=[11, 532, 613], action="ouija", keep=True, cd=60, sanity=-6)
o(36, "精神紐帶", "Spirit Link", "photo", 0xE0D8C8, 0x8A60C0, "r",
  "一張還沒用過的精神紐帶的相片，M.E.G. 正在研究。", "A photograph of an unused spirit link, held by the M.E.G. for study.",
  anywhere=1, action="lore", keep=True)
o(39, "無限之書", "The Infinite Book", "book", 0x2A3A6A, 0xE0C060, "e",
  "「你是否曾經全心投入一個故事，覺得自己就是其中的一部分？」這本書永遠讀不完。", "\"Have you ever lost yourself so deeply in a story that you felt part of it?\" This book never ends.",
  levels=[190, 906], action="book", keep=True, cd=4, sanity=-2)
o(40, "The Backrooms TCG", "The Backrooms TCG!", "cardpack", 0xF0C030, 0xD03030, "c",
  "以大家最喜歡的地獄——後室為題材的集換式卡牌遊戲！收集你最喜歡的層級與實體！", "A trading card game themed on everyone's favourite hell, the Backrooms! Collect your favourite levels and entities!",
  levels=[1], anywhere=3, action="tcg", stack=16)
o(43, "塔羅牌組", "Tarot Deck", "tarot", 0x4A2A6A, 0xE0C060, "u",
  "外形像一般的塔羅牌包，但每一張牌都會應驗。", "Looks like an ordinary pack of tarot cards, but every card comes true.",
  anywhere=2, action="tarot", keep=True, cd=45)
o(55, "親愛的，請活下去", "Dear, Please Live", "letter", 0xF0E8D8, 0x7A1A2A, "r",
  "一個破舊的信封，綁著酒紅色的線。裡面的字讓人想繼續走下去。", "A battered envelope tied with wine-red string. The words inside make you want to keep going.",
  levels=[48], action="use", keep=True, cd=300, sanity=30, fx=[("regeneration", 15, 0)])
o(57, "深紅地圖", "Crimson Map", "map", 0xA02030, 0xE8D8B0, "r",
  "冒險家與十字軍部門的寶物。它會標出這一層所有已知的出口。", "A treasure of the Adventurers and Crusaders. It marks every known exit of the level you are in.",
  anywhere=1, action="reveal", keep=True, cd=20)
o(79, "有事將要發生", "Something Is Going to Happen", "package", 0xC8A070, 0x7A5030, "u",
  "一個透過郵政服務送來的包裹，監視器沒拍到任何人送它來。打開它？", "A parcel delivered by the postal service; no camera saw anyone bring it. Open it?",
  anywhere=2, action="surprise")
o(88, "外典", "The Apocrypha", "book", 0x5A4030, 0xC0A060, "r",
  "「也或許是緩慢地站起來，本希望能永遠躺倒在這愜意的牧草上。」", "\"Or perhaps slowly rising, though one had hoped to lie forever in this pleasant pasture.\"",
  anywhere=1, action="book", keep=True, cd=4, sanity=3)
o(96, "Blanche 的禮物", "Blanche's Gift", "book", 0xF0F0F0, 0x2A6AD0, "e",
  "Blanche 女士送給訪客的書。用手指由左至右劃過扉頁的簽名，就會被帶到她的檔案館。", "A book Ms. Blanche gives her visitors. Run a finger across the signature from left to right and you are taken to her archive.",
  levels=[11, 906], action="travel:level_906", cd=10)

# ---------- 寶石、礦物、遺物 ----------
o(12, "告死裂片", "Mortality Shard", "shard", 0x2A2A30, 0xC0C0D0, "r",
  "握著它的人會在一瞬間看見自己的死亡。", "Whoever holds it glimpses their own death, for an instant.",
  anywhere=1, action="use", keep=True, cd=30, sanity=-20, fx=[("wither", 5, 0), ("strength", 60, 2)])
o(14, "聖甲蟲", "Scaraback", "scarab", 0x2A40A0, 0xE0C060, "r",
  "外表粗糙、形似蜣螂的雕塑，顏色比天青石深很多。帶著它的人好像比較好運。", "A rough statuette shaped like a dung beetle, much darker than lapis lazuli. Those who carry one seem luckier.",
  anywhere=1, action="use", keep=True, cd=120, fx=[("luck", 600, 1)])
o(46, "銀舌", "Silver Tongue", "tongue", 0xD8D8E0, 0x8A8A98, "r",
  "一個口袋大小、完全由銀製成的舌頭。含著它說話，沒有人能拒絕你。", "A pocket-sized tongue made entirely of silver. Speak with it in your mouth and no one can refuse you.",
  levels=[11], action="use", keep=True, cd=120, fx=[("hero_of_the_village", 300, 0)])
o(50, "虛空石", "Void Stone", "stone", 0x101014, 0x3A3A48, "r",
  "無法被破壞的物質。無論施加多大的力，都不能讓它變形，也不能讓它移動分毫。", "An indestructible substance. No amount of force bends, breaks or even moves it.",
  anywhere=1, action="lore", keep=True, heavy=True)
o(52, "Y'an'Kụ 的使者", "Herald of Y'an'Kụ", "relic", 0x5A6A7A, 0x40F0C0, "e",
  "由未知金屬構成的截角八面體，有十四個面。靠近它的人會聽見遠方的聲音。", "A truncated octahedron of unknown metal with fourteen faces. Those near it hear distant voices.",
  levels=[46, 216], action="use", keep=True, cd=120, sanity=-10, fx=[("night_vision", 120, 0), ("backrooms:sight", 30, 0)])
o(82, "聖晶", "Sage Crystal", "crystal", 0xF0F0FF, 0xB0C0E0, "u",
  "外觀與物理性質都跟石英極其相似的晶體。握著它，思緒會清晰起來。", "Crystals nearly identical to quartz in look and properties. Holding one clears your mind.",
  levels=[8], anywhere=1, action="use", keep=True, cd=60, sanity=12)
o(101, "福友玉", "Frvyo Jade", "jade", 0x40B070, 0xE0F0E0, "r",
  "剛被發現時看起來就像普通的軟玉。帶著它的人，壞事好像總會擦身而過。", "When first found it looked like ordinary nephrite. Bad things just seem to pass by whoever carries it.",
  anywhere=1, action="use", keep=True, cd=180, fx=[("luck", 600, 0), ("resistance", 60, 0)])
o(666, "命運之骰", "The Dice of Destiny", "dice", 0xF0F0F0, 0xD02020, "e",
  "看起來是普通的立方體骰子，卻有無限種點數，也就是無限種可能。", "It looks like an ordinary cube, yet it has infinitely many faces, and so infinitely many outcomes.",
  levels=[5], action="dice", keep=True, cd=60)
o(78, "藍凝膠", "Blue Gel", "gel", 0x60B0F0, 0xC0E8FF, "u",
  "淺藍色的異常凝膠。抹在傷口上，傷口會被封起來。", "A pale blue anomalous gel. Spread it on a wound and the wound seals over.",
  levels=[11, 314, 614, 650], anywhere=1, heal=6, fx=[("absorption", 60, 0)], stack=8, action="use")

# ---------- 容器 ----------
o(7, "記憶罐", "Memory Jar", "jar", 0xC8E0E8, 0xE0C080, "u",
  "外形像前廳的空玻璃罐，蓋子蓋得很緊。打開它，會流出某個人的記憶。", "Looks like an empty Frontrooms glass jar with a lid screwed on tight. Open it and someone's memories spill out.",
  levels=[5], anywhere=1, action="memory", sanity=15, fx=[("nausea", 5, 0)])
o(45, "阿里阿德涅之弦", "Ariadne's String", "string", 0xD04040, 0x40A0D0, "r",
  "只有製圖者共和國才有的繩線。第一次使用時綁在原地，之後它會帶你回到那裡。", "A cord kept only by the Cartographers' Republic. Use it once to tie it where you stand; later it leads you back.",
  levels=[6, 7, 70, 85, 313], action="anchor", keep=True, cd=5)
o(51, "一些口袋", "Pockets", "pocket", 0x80E0FF, 0x8A8A98, "r",
  "由水晶和金屬製成的小型人工製品，打開後是一個不屬於任何地方的儲物空間。", "A small artefact of crystal and metal. Open it and there is storage space that belongs to nowhere.",
  levels=[9], action="ender", keep=True)
o(87, "磨損的布袋", "Worn Sack", "sack", 0x9A7A50, 0x6A5030, "u",
  "用便攜式真空吸塵器的集塵袋做成的袋子，裡面比外面大。", "A sack made from the dust bag of a portable vacuum cleaner. It is bigger on the inside.",
  levels=[6, 11, 57, 178, 777], action="ender", keep=True)

# ---------- 穿戴 ----------
o(24, "牆面具", "Wall Mask", "mask", 0xE8E0D0, 0x2A2A2A, "u",
  "掛在某些層級牆上的戲劇面具，大多在 Level 0、68 和 74 發現。戴上它，你會看見它們看見的東西。", "Theatre masks hung on the walls of some levels, mostly 0, 68 and 74. Wear one and you see what they see.",
  levels=[0, 68, 74], equip="head", worn="glow_near", sanity=-1)
o(29, "3D 視覺眼鏡", "3D Vision Glasses", "glasses", 0x2A2A2A, 0xD03030, "u",
  "跟電影院發的 3D 眼鏡一模一樣。戴上後，牆的後面多了一層深度。", "Identical to the 3D glasses handed out at cinemas. Put them on and the walls gain an extra layer of depth.",
  levels=[25, 40, 290], equip="head", worn="glow_near")
o(63, "吵個不停的拖鞋", "Slippers That Won't Shut Up", "slippers", 0xF0D040, 0xF08020, "u",
  "你難道不討厭這種事嗎？失蹤了一年再回來，還穿著一雙吵個不停的鴨子拖鞋？", "Don't you hate it when you go missing for a year, then come back wearing duck slippers that won't shut up?",
  levels=[0, 4], equip="feet", worn="speed")
o(92, "仿衣", "Mimiclothes", "shirt", 0x5A6A5A, 0x8A9A8A, "r",
  "七月先生穿過的那種衣服。蹲下來的時候，它會變成周圍的樣子。", "The kind of clothes Mr. July wore. When you crouch, they turn into whatever is around you.",
  levels=[11], equip="chest", worn="invis_sneak")
o(65, "麥迪遜大道的人體模型", "Madison Street Mannequin", "mannequin", 0xB08860, 0x3A3A3A, "r",
  "破舊的塑膠人體模型，古銅色皮膚。你一轉身，它的頭就轉了過來。", "A worn plastic mannequin with bronze skin. The moment you turn away, its head turns toward you.",
  anywhere=1, sanity=-5, action="use", keep=True, cd=30)
o(64, "臨終低語", "Whisperer", "earpiece", 0x3A3A3A, 0x80C080, "u",
  "單向的無線語音導覽耳機。它會在你耳邊輕聲說話。", "A one-way wireless audio guide earpiece. It whispers in your ear.",
  levels=[800], action="whisper", keep=True, cd=30, sanity=-3)

# ---------- 鑰匙 ----------
o(2, "層級鑰匙", "Level Key", "key", 0xD0B060, 0x8A6A30, "r",
  "與某個層級有本質連結的鑰匙。插進任何一扇門的鎖、順時針轉三圈，門就會通往它的來源層級。", "A key bound to a particular level. Put it in the lock of any door and turn it three full times clockwise: the door opens onto that level.",
  levels=[0, 17, 24, 77, 79, 80, 102, 103, 108, 116], anywhere=1, action="key", keep=True)

# 不做成物品：Object 6 鏡子、10 稻草人、41 電源插座、60 王座（之後做成家具方塊）；
# 21 Wi-Fi、27、70 屍體、81、83、89（抽象概念、屍體或其實是實體）、47（沒有名稱）。
FURNITURE_LATER = [6, 10, 41, 60]
