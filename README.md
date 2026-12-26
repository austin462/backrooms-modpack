# Liminal Descent

**A single-player Minecraft modpack about getting lost in the Backrooms.** You fall in by accident, and there is no way home: only the next level.

**Source / 來源 Wiki:** [Backrooms Wiki CN: Normal Levels I](https://backrooms-wiki-cn.wikidot.com/normal-levels-i) · [Backrooms Wiki (English)](https://backrooms-wiki.wikidot.com/)

The levels, exits, entities and objects follow the wiki pages above. Wiki text is by its own authors under [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/). This is a fan project, not an official one.

![封面](docs/cover/cover.jpg)

Minecraft 1.21.1 NeoForge 模組包。核心是自製模組 **Backrooms Core**：無限程式生成的巨構層級，加上照後室 Wiki 寫法設計的層級連結圖。

## 內容

這個包的方向是**盡量還原後室 Wiki**，而不是「急著通關」：沒有通關畫面，也不必打贏任何東西，任務書是一本手冊加一本自己慢慢填滿的層級檔案。

**Level 0–999 全部都是可以去的維度**。Level 0–400 都有照 Wiki 原文與圖片寫的專屬巨構地形、出口、實體與理智設定（143、169、236、238、254、271、272、274、286、292、293、297 這十二層，以及 301–400 之中的 306、315、316、318、319、324、328、329、331、332、334、336、338、339、341、342、344、346–349、351、354、355、358、359、361、362、364、366、367、376–379、382–385、390–394、396、397、399 這四十七層，Wiki 上沒有頁面，先保留「尚無紀錄」；176 只有英文頁，照英文頁做）；Level 401–999 是**佔位層**：名稱、出口與機率由 `tools/parse_wiki.py` 從 Wiki 中文分部（沒有中文頁時用英文 Wiki）自動整理，地形依 Wiki 描述的關鍵字挑一種風格（辦公室、商場、醫院、倉庫、泳池、森林、海洋、城市……），之後再一層層換成專屬巨構；每 48 格一定有一扇綠色的門，回到上一個做好的層。Wiki 上還沒有頁面的層會顯示「尚無紀錄」。每個層級都是一個獨立的維度（自己的維度類型、生態域、地形生成器），所以可以各自有不同的光線、天空、霧、環境音、理智消耗。

Level 0 以外的層會偶爾發生只有你自己看得到的怪事（遠處的聲響、你停下後還在走的腳步、身後的燈一盞盞熄掉再亮、遠方站著的東西），一到數分鐘一次，理智越低越頻繁。測試用：`/backrooms dread <sound|steps|lights|watcher|knock|breath|run>`。

**溫水煮青蛙**（`Stages.java`）：有些層待得越久、或走得越遠就越糟，共四級，每升一級會有一句話，並掛上狀態效果。時間大約是 Wiki 的十分之一到十五分之一（兩小時 → 八分鐘）。

| 狀態 | 哪裡、看什麼 | 會怎樣 |
|---|---|---|
| 依戀 | Level 13，時間 | 理智反而回升，但手放在門把上卻不想出去（連試四次一定走得掉） |
| 腐化 | Level 33、38，走多遠 | 幻覺越來越密、暈眩、黑暗，最深處開始受傷；往回走會好 |
| 被注視 | Level 52、74 時間；Level 64 在黑暗裡多久 | 掉理智、遠處一直有東西站著 |
| 失真 | Level 12 離桌椅多遠；Level 19 時間 | 暈眩、短暫失明；杏仁水能治 |
| 深淵侵染 | Level 28 的黑色液體 | 快捷欄被打亂 → 虛弱 → 持續受傷；離開也不會好，要喝杏仁水 |
| 輻射病 | Level 92 的輻射區 | 症狀比劑量晚來；離開也不會馬上好，要喝杏仁水 |

其他事件：Level 74 八分鐘後全場觀眾同時消失、Level 31 教練催你離開、Level 79 機器每六分鐘敲一次、Level 93 待越久越可能火山爆發、Level 20 霓虹區越深越冷。測試用：`/backrooms stay <秒數>`。

**回家**（`Home.java`）：走過 15 個不同的層，口袋裡會多出一把`家門鑰匙`（丟了可以再做：鐵錠×2、電池、杏仁水）。在後室按住右鍵五秒，回到一個單獨的維度：41×41 的院子和一棟兩層的木屋，外面圍著畫了天空、挖不動的牆。裡面有食物、工具、藥、種子、菜園、工作台和能睡的床，食物櫃吃完每小時補一次。在家再用一次鑰匙、或走進牆上的綠門，回到剛才離開的地方；冷卻三分鐘，被 boss 追時不能用。房子由 `tools/build_home.py` 產生（結構檔 `structure/home.nbt`）。測試用：`/backrooms home`。

**死亡**：在後室裡死掉只留得住 25% 的東西（可疊的按數量、裝備每四件隨機一件，家門鑰匙一定留著），其餘掉在原地。比例用 `/gamerule backroomsDeathLoss <0–100>` 改。

**怎麼進去**：沒有傳送門，也不能合成任何東西進去，進入後室永遠是意外（照 Wiki「在錯誤的地方切出現實」）：

- **普通的日子突然斷掉**（`Slip.java`）：在現實裡過了 5 分鐘後，落地、撞到牆、挖開方塊、睡醒，任何普通的動作都可能讓地板消失，機率慢慢變高，最晚 15 分鐘。陰暗、看不到天空的地方時間過得快一倍。快發生時會聽到遠遠的日光燈聲。遊戲裡不會事先說明。
- 一直推著同一面牆走也會穿過去（最久 15 秒，陰暗處 8 秒），這個也不會教。
- 卡在牆裡窒息時有機率直接掉進去；掉進主世界底下的虛空也會。

第一次進世界會看到三句開場，手上多一本**流浪者手冊**：右鍵翻開，有「這裡」（層級、出口）、「接下來」（一次一個目標）、「活下去」（基本常識）三頁，按鈕可以直接翻到 FTB 任務和本層檔案。死了也不會弄丟。

不管用哪種方式，從主世界進去**一律醒在 Level 0**。

**在後室裡切出**（沒有發光方塊、不是碰到就傳）：

- **薄牆**：有些牆是「薄」的，看起來和旁邊一樣，十二格內每三秒會閃一下黑（暗處是閃亮）、掉碎屑、發出嗡鳴。**面對牆按住 W**，三秒後畫面會說「這面牆是實心的」（換一面）或「牆在往後退」（繼續推，最久五秒就穿過去）。這一層沒有切出的出口時也會直接告訴你。室外的層則是地面有薄的地方，蹲著不動會沉下去。
- **離開結構**：跑到屋頂上、挖進厚牆裡、掉進虛空，都會切出。範圍是依位置問生成器「這裡原本蓋了什麼」，所以多層樓、樓梯、挑空都算裡面。
- **牆很硬**：組成層級的牆、地板、天花板比照強化深板岩（不管用什麼工具都要約 82 秒一格，不掉東西，炸不開）。燈和家具照常可以拆。

**後室沒有出口**：沒有任何門通往現實。連死亡也不是——在後室裡死掉，會在家裡醒來，沒有家就在 Level 0 的某處醒來（床和重生錨在後室裡不能用）。只有在現實裡死掉才會照原版重生。

進入新的層級時畫面上只有層級名稱，**出口只寫在手冊的第一頁**（還沒做好的出口不列）。同一種方式通往不同地方時會標出機率（例如 Level 2 的出口門各約 33%）。Wiki 沒有寫數字，機率是依照「一般／通常」「有時」「極少」這類用詞換算成權重的。隨時可以用 `/backrooms info` 再看一次。

| 層級 | 地形 | 能走的出口（依後室 Wiki 中文分部） |
|---|---|---|
| 前廳（主世界） | — | 切出 → Level 0 |
| Level 0「大廳」 | 10 格高的巨大空間，照 Wiki 的文字與照片：散落的隔板與短走廊、樓梯、拱廊、柱廳、地洞、停電區、紅房間（進去就繞不出來）、馬尼拉房間；沒在看的地方會自己重排 | 切出 → Level 1 |
| Level 1「適居地帶」 | 七層樓（每層 14 格）混凝土倉庫，80×80、將近 100 格高的中庭、梯子、補給箱 | 平滑閾界（管道與儀表板漸漸出現）→ Level 2 |
| Level 2「管道夢境」 | 26 格高的維修峽谷，兩側疊滿管線架；160 格長的鐵軌拱頂大廳 | 有記號的出口門 → Level 1 / 3 / 4；閾界（走廊變白）→ Level 1 |
| Level 3「發電站」 | 釉面磚長走廊與監獄柵門、泥磚迷宮、銅管線、透出橘光的電力房；144×144、70 格高的發電機大廳 | 電梯 → Level 4 |
| Level 4「廢棄辦公室」 | 48 格寬、12 格高的空辦公室，塗黑的窗（沒塗黑的是陷阱）、飲水機、販賣機；六層樓高的中庭 | 樓梯間門 → Level 5 / 6；電梯 → Level 3 |
| Level 5「恐怖旅館」 | 12 格高的旅館走廊與客房；121×121 的主廳、56 格高的貝弗利舞廳、鍋爐房、十二層樓的天井 | 樓梯間門 → Level 4；電梯 → Level 3；深色木門 → Level 9；閾界（鍋爐房）→ Level 6 |
| Level 6「熄燈之時」 | 22 格高的黑色走廊，中間有 72 格高、完全沒有光的空洞；**帶進來的光源放不下去** | 樓梯間門 → Level 7；閾界 → Level 5 |
| Level 7「深海恐懼症」 | 天花板下的無底海、岩石小島 | 潛到最深處 → Level 8；水下木門 → Level 9 |
| Level 8「岩洞系統」 | 無盡的天然溶洞 | 閾界（第九大道）→ Level 9；洞頂通風口 → Level 2 |
| Level 9「郊區」 | 永夜、濕瀝青路、很久才一盞的冷白路燈、大小不一的兩層樓空房子、枯死的大樹 | 閾界 → Level 11 / Level 10 |
| Level 10「豐裕」 | 陰天下無盡的麥田，樹籬把田切成小塊，罕見的紅色大穀倉 | 閾界（小徑）→ Level 11 |
| Level 11「無垠城市」 | 22 格寬的空街道，兩旁是 28 到 200 多格高的大樓 | 大樓玻璃門 → Level 0–4；閾界 → Level 10 / Level 37（大公園） |
| Level 12「矩陣」 | 140 格高的純白虛空，中央一間有桌椅與上鎖木門的房間，越走越遠散落越多壞掉的家具 | 「矩陣」逃生步驟（見下）→ Level 1 / 4 / 10 / 19 / 23 / 25 / 34 / 287；外面平淡無奇的門 → Level 13 |
| Level 13「溫水煮青蛙」 | 八層樓（每層 12 格）的無盡公寓走廊、採光井、樓梯間、有家具的公寓 | 不顯眼的木門 → Level 0 |
| Level 14「天堂」 | 星空下的紫黑森林，50 格高的大樹、猩紅的地面、從岩台落下的瀑布、散落的骨頭 | 沒有已知的出入口 |
| Level 15「未來走廊」 | 27 格寬的白色拱頂長廊；從無底坑到天花板超過 90 格的引擎室、巨大數字房、實驗室、宿舍、控制室 | 沒有已開放的出口 |
| Level 16「地形轉變」 | 弱重力的晨霧雨林（26 到 55 格高的巨樹）與冰河期（高聳的冰川、鏡面冰）大片交錯 | 在冰雪上抬頭看天空 → Level 20；爬上覆沙的樹、站上覆沙的冰 → Level 46 |
| Level 17「平面 #17」 | 七層甲板（每層 12 格）的艦艇通道、橢圓水密門、貫穿甲板的貨艙 | 罕見的艙壁門 → Level 18 |
| Level 18「回憶」 | 18 格高的童年房間，家具大得不合比例；四層樓高的中庭 | 閾界（轉身離開）→ Level 19 |
| Level 19「閣樓」 | 47 格寬、34 格高的無盡閣樓，椽木、老虎窗、地板縫透出的橘光、蒙塵家具 | 極少數破損的門 → Level 20 |
| Level 20「玻瑞阿斯的建築」 | 24 格高的等待大廳，往下傾斜的霓虹區（彩色燈條、遊戲間） | 員工專用門 → Level 2；遊戲的門（極少）→ Level 4 |
| Level 37「泳池房」 | 96 格見方的白磁磚泳池廳：34 格高柱廳、52 格高圓頂、環狀隧道、深 24 格的深池 | 沒有已開放的出口（Wiki：130 / 43 / 233） |

Level 21–50 的設定集中在 `tools/levels_21_50.py`（出口、天空、霧、理智），地形在 `mod/.../gen/Twenties.java`、`Thirties.java`、`Forties.java`。
Level 51–100 在 `tools/levels_51_100.py`、`tools/blocks3.py`（方塊），地形在 `Fifties.java`～`Nineties.java`。Level 101–200 在 `tools/levels_101_200.py`，地形在 `Hundreds1.java`～`Hundreds8.java`，任務書介紹在 `tools/quest_lines_101_200.py`。`/backrooms census <level> <radius>` 會數出每種出口，並檢查室內層有沒有漏蓋屋頂。 Level 201 起在 `tools/levels_201_300.py`、`TwoHundreds*.java`、`tools/quest_lines_201_300.py`；Level 301 起在 `tools/levels_301_400.py`、`tools/blocks_300.py`、`ThreeHundreds*.java`、`tools/quest_lines_301_400.py`；`tools/regen.sh` 會重新產生全部資料並做檢查。

**特殊走法**（連結圖裡的 `special`）：有些出口不是門，而是照 Wiki 寫的方法——游到水底、掉進焦油、玩亮著的街機、走進號碼對的門、坐上車、被閃電劈中、走得夠遠……。

**Level 12「矩陣」**：坐上主房間的椅子等 1 分鐘（Wiki：15 分鐘）→ 試那扇鎖著的門 → 從角落走出去，走進一扇一模一樣的門 → 回到主房間等剛好 4 分鐘（Wiki：1 小時，前後可差 20 秒）→ 再開那扇門。

另外：Level 1 天花板的橙光洞（閾界，約 11%）→ Level 19；Level 2 寫著「娛樂區」的藍色門 → Level 20；Level 11 的公寓樓木門 → Level 13、「娛樂區」藍色門 → Level 20、某些窗戶（切出）→ Level 12。

※ 每層還有許多 Wiki 上的出口通往尚未加入的層級（例如 Level 3 的電梯也通往 Level 55），它們會出現在出口說明裡，等那些層做出來就會自動開通。

主線：Level 0 → 1 → 2 → 3／4 → 5 → 9（或 5 → 6 → 7 → 8 → 9）→ 11 → 12 → 13 → 0 …… 或 11 → 37（目前是死路）。

**自製方塊**：為了盡量還原，牆、地板、天花板、燈大多是模組自己的方塊與貼圖（黃色壁紙、潮濕地毯、倉庫混凝土、工業鋼板、煙燻磚、石膏板、公寓壁紙、油氈地板、實驗室牆板、艙壁鋼板、巧拼地墊、閣樓舊木板、霓虹燈……共 50 多種），原版方塊主要用在家具與小擺設。

**物品（Object）**：Wiki 上有紀錄的 98 件 Object 都做了（`tools/objects_def.py`，逐頁讀 wiki 正文整理，見 `docs/reference/objects.md`）。功能、副作用與獲取方式都照 Wiki；完整介紹寫在任務書的「物品檔案」，材料寫在「材料與其他」。例如：
- **Object 99 赫爾墨斯裝置**：缸裡的大腦想像目前層級前後 50 層，通電（電池或電源插座）就把你送過去；用液態痛苦調整範圍，大腦會退化要更換。箱子裡找不到，只能自己做。
- **Object 74 遷躍漿果**：吃下去回到「第一次找到它的地方」，跨層級也行；可以取籽種植，約五週結果。
- **帶不走的設施**（鏡子、王座、留聲機、回溯機器、自由電視、電源插座、光纖……）是真的方塊，長在 Wiki 說的層級裡，右鍵使用。
- **裝東西的包**：Object 51「一些口袋」（可翻頁）、布包 → 磨損的布袋（Object 77）、機械寵物的肚子。

**獲取方式**（不再全部塞進戰利品表）：
- 掉在地上、牆角、桌上，或嵌在牆裡：依 Wiki 寫的層級擺放（`PLACES`），右鍵撿起。一般補給箱只有原版物資。
- 攤位與人：B.N.T.G. 商人、M.E.G. 服務台（每天免費發放）、後室機器人科技終端機、後室裝修公司員工……用杏仁水付款（`SHOPS`）。
- 自己做：照 Wiki 寫的材料合成或加熱（`RECIPES`）。
- 從實體身上、用事件、或完成某件事得到。
- Wiki 沒寫地點、或遊戲裡辦不到的，才另外想辦法，任務書裡用「→」標明。

![物品貼圖](screenshots/objects.png)

![帶不走的設施](screenshots/objects_props.png)

**手電筒**：直線光源，不是燈籠——照到哪裡亮哪裡（沿視線放看不見的暫時光源），開著時霧也會退遠一點。右鍵開關，潛行右鍵用電池充電；耐久條就是電量（15 分鐘），沒電不會壞。手電筒（玻璃片＋紅石火把＋鐵錠）和電池（銅錠＋紅石＋銅錠）可以合成，補給箱裡也找得到。

![手電筒：開（左）與關（右）](screenshots/flashlight.png)

**有主人的層**（`BossEntity.java`、`Bosses.java`）：都照 Wiki 寫的方式應付，不必打贏，走遠了牠們就放棄；遇過一次之後十分鐘內不會再遇到。測試用：`/backrooms boss <編號>`。

| 層 | 誰 | 怎麼應付 |
|---|---|---|
| 5 貝弗莉室 | 第五層的野獸（18） | 先跟你談生意；握手＝成交（別信）。沒看著牠時會到你背後 |
| 7 | 七層之物（9007）、小小（9107） | 深處的怕光；淺處的靠聽覺，慢慢游，或用巨響震昏牠。各有各的水域 |
| 9 | 九層之靈（900） | 舉劍後直線衝鋒；讓他撞牆會昏三秒 |
| 29 | 克拉肯（299） | 離島約 520 格的漩渦，越近拉力越強 |
| 32 | 貝麗（9132）→ 骷髏女皇（9032） | 別跟著她走；跟了就跪下（蹲下），她會放你走。不敬就是樹根，然後是追逐 |
| 77 | Nguithr'xurh 女王（9077） | 吐絲前先閃開；受傷會叫幼體 |

**實體（Entity）**：Wiki 上的 實體頁與層級頁裡寫到的做了 205 個（`tools/entities_def.py`；沒有實體形態的概念、規則類條目跳過）。外型是原版風格的方塊模型，依體型分成人形、高瘦、四足、飛蛾、蜘蛛、蛇形、櫃子、看板……等 20 多種骨架，臉、配色、花紋各自不同，有些在黑暗裡眼睛會發光。

- **出現在哪**：照 Wiki 的層級頁面，只在對應的層自然生成（Level 0 沒有實體——那裡本來就該只有你一個人）。生成很節制：每 10 秒才判定一次，太久沒遇到東西機率會慢慢升高，附近最多 4 隻、敵對最多 2 隻，會在你看不見的地方出現，很多只在暗處出現。和平難度不會生成敵對實體。
- **行為依 Wiki**：
  - 獵犬、爬行者：追著你咬；被你盯著時獵犬會退後
  - 鈍人這類：你看著它就不動，一轉頭就靠近
  - 笑魘：在黑暗中不理你，但你拿著光源、奔跑或太靠近時會衝過來
  - 跟蹤者：保持距離跟著你，靠近會讓理智下降
  - 也有埋伏、自爆、成群、陷阱型，以及中立、會逃跑、友善的
- **攻擊效果**：中毒、凋零、緩速、失明、飢餓、著火、電擊，還有扣理智，或把你切出到別的層。
- **物品接上了**：驅笑劑會讓敵對實體避開你；抹了巴別潤唇膏才聽得懂臉人這類實體說的話（右鍵對話）。電梯實體右鍵會帶你去它能到的某一層。
- 每個實體都有生怪蛋（創造模式）。

- **專屬模型**：205 種各有自己的身體和貼圖（`tools/entity_models2.py`、`entity_bodies.py`，零件在 `entity_kit.py`；`python3 tools/entity_sheet.py out.png` 可以離線看圖）。
- **習性**：每一種照 Wiki 的描述掛上自己的行為（`tools/entity_traits.py` 列表，`entity/Traits.java` 執行）。例：竊皮者披著人皮走過來，殺了你就穿上你的皮、掛你的名字；娃娃臉收下杏仁水就跟著你走；追逐者只在你動的時候動；在巨蠕蟲頭上站太久會被頂飛；靠聲音找人的聽不到潛行。會說話的有自己的台詞。
- **遇敵節奏**：每一層照 Wiki 寫的實體數量，1.5～20 分鐘遇到一次敵對實體；剛到一層或剛遇過一次之後有一段喘息時間，出現前常會先聽到聲音。

![專屬模型](screenshots/entities_new.png)

![竊皮者](screenshots/skin_stealer.png)

![實體 1](screenshots/entities_1.png)
![實體 2](screenshots/entities_2.png)
![實體 3](screenshots/entities_3.png)
![實體 4](screenshots/entities_4.png)
![實體 5](screenshots/entities_5.png)
![實體 6](screenshots/entities_6.png)

系統：理智值（越暗掉越快，低時畫面變暗、出現幻聽）、杏仁水、補給箱（原版物資）、進度成就。

任務書（FTB Quests，繁中／簡中／英文，由 `tools/gen_quests.py` 產生）——不是通關清單，沒有前置條件也沒有獎勵（物資只能照原版方式拿）：

- **主線**：先留空（一格佔位），內容還沒決定。
- **M.E.G. 流浪者手冊**：講解機制，讀完按勾勾。這裡是後室、怎麼進來、理智、杏仁水、M.E.G. 紀錄（出口說明）、三種出口、C.L.I.P.P. 協議、補給、每一層都不一樣、死路。
- **層級檔案卡**：FTB 任務書的「層級檔案」有 Level 0–999 每層一張卡（生存難度、三個特徵、介紹），照 Wiki 頁首的樣子做，每 50 層一頁；去過的層才會出現。資料：`tools/parse_cards.py` → `tools/level_cards.json`，手寫補充在 `tools/card_fixes.py`，排版在 `tools/cards.py`。

搭配模組：FTB Quests、JEI、Jade（已設定不顯示切出方塊、閾界、出口門的名字，避免爆雷）、ModernFix、FerriteCore、Sound Physics Remastered（巨廳回音）。

優化、光影與氣氛（只裝在客戶端的會標 *）：
- 優化：Sodium*、Lithium、Entity Culling*、ImmediatelyFast*、Sodium Extra*、Reese's Sodium Options*
- 光影：Iris*＋Complementary Reimagined 光影包（**預設關閉**；在「選項 → 視訊設定 → 光影包」打開，吃顯卡）
- 真實黑暗：More Darkness*（沒光的地方是全黑，Level 2 這種層要帶光源）
- 動態光源：Sodium Dynamic Lights*（拿著火把、燈籠會照亮周圍）
- 腳步聲：The Sound of Walking*（依地面材質發出不同腳步聲）
- 第一人稱：First-person Model*＋Not Enough Animations*（低頭看得到自己的身體）。它的開關鍵預設不綁定（原本的 F6 太容易誤按，按到手就變回原版）
- 放大鏡：按住 C，滾輪調整倍率（Backrooms Core 內建，手感照 Zoomify；Zoomify 本身在 1.21.1 只有 Fabric 版）
- Mouse Tweaks：背包拖曳與滾輪搬物品
- 預設設定：第一次啟動時套用一次（音樂關閉、介面 3x、走路晃動關閉、亮度最高、視距 12……），之後不會蓋掉你自己改的設定

Sodium 固定在 0.8.13，因為 Iris 只支援這版；Sodium Extra 與 Reese's 也配合選了對應版本，升級前要先確認 Iris 有跟上。

## 修改層級連結圖

`mod/src/main/resources/data/backrooms/backrooms_levels/*.json`（由 `tools/gen_data.py` 產生，改那裡的 `GRAPH`）：

```json
{
  "dimension": "backrooms:level_5",
  "exits": [
    {"how": "door", "style": "dark_wood", "to": "backrooms:level_9", "desc": "打開一扇深色木門"},
    {"how": "threshold", "to": "backrooms:level_6", "desc": "深入鍋爐房"},
    {"how": "other", "to": "backrooms:level_63", "desc": "找到一扇顯現出森林景象的門"}
  ]
}
```

- **door 門**：樣式 `metal` / `wooden` / `white` / `glass` / `elevator` / `stairwell` / `dark_wood` / `vent` / `blue`。門的外觀決定目的地；這層沒設定（或目的地還沒做）的樣式就是鎖住的門。
- **threshold 平滑閾界**：一條越走越「故障」、慢慢變成目標層樣貌的走廊，走到底無縫進入。
- **noclip 切出**：穿過薄牆、離開結構、掉出地板（Level 7 是潛到海底）時只會去這些地方。
- **other**：只寫在出口說明裡、還沒有實作的方式。
- `desc` 是出口說明的文字；`weight` 是權重（預設 1）。目的地不存在的出口不會生成，也不會寫進手冊。

## 專案結構

- `mod/`：模組原始碼（Java，NeoForge 21.1）
- `pack/`：模組包（packwiz 格式）
- `tools/`：貼圖、音效、JSON 產生器（全部程式生成，沒有外部素材）
- `Liminal-Descent-0.1.0.zip`：匯出的模組包（CurseForge 格式），可直接匯入 CurseForge App / Prism / HMCL / PCL2
- `Liminal-Descent-0.1.0.mrpack`：同一個模組包的 Modrinth 格式，可匯入 Modrinth App / Prism

## 建置

```bash
cd mod && ./gradlew build          # 模組 jar → mod/build/libs/
pip install numpy pillow opencc-python-reimplemented   # 產生器需要（opencc 用來把繁中轉成簡中）
python3 tools/gen_textures.py      # 重新產生方塊貼圖
python3 tools/gen_object_textures.py   # 重新產生物品貼圖
python3 tools/parse_wiki.py <中文頁資料夾> <英文頁資料夾>   # 從下載的 Wiki 頁面整理佔位層（產生 tools/wiki_levels.json）
python3 tools/gen_data.py          # 重新產生 JSON（新方塊列在 tools/blocks2.json）
python3 tools/gen_quests.py          # 重新產生任務
cd pack && packwiz refresh && packwiz curseforge export && packwiz modrinth export
```

所有人都能用：`/backrooms info`（翻開手冊）。測試用指令（需 OP）：`/backrooms go <層>`、`/backrooms noclip`、`/backrooms sanity <0-100>`、`/backrooms map <層> <半徑> <y>`、`/backrooms objects <層> <區塊數>`（列出附近放了哪些物品與座標）、`/backrooms objects use <物品|all>`。

層級設定、名稱與出口說明來自 [Backrooms Wiki 中文分部](https://backrooms-wiki-cn.wikidot.com/) 與 [Backrooms Wiki](https://backrooms-wiki.wikidot.com/)（CC BY-SA 3.0）。

建議給遊戲 4 GB 記憶體：1000 個維度大約多吃 600 MB，沒有人在的層幾乎不耗效能。
