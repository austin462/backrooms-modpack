# 後室：閾限下沉（Backrooms: Liminal Descent）

Minecraft 1.21.1 NeoForge 模組包。核心是自製模組 **Backrooms Core**：無限程式生成的巨構層級，加上照後室 Wiki 寫法設計的層級連結圖。

## 內容

Level 0–20 加上 Level 37 都已經可以走。Level 3 以後的層級目前是**佔位版本**：地形簡單（巨構之後再做），但連結已經照 Wiki 接好。每個層級都是一個獨立的維度（自己的維度類型、生態域、地形生成器），所以可以各自有不同的光線、天空、霧、環境音、理智消耗。

**後室沒有出口**：沒有任何門通往現實。

每次進入一個層級，聊天欄會列出這一層的**出口說明**（像 Wiki 的「出口」段落）：綠色是能走的，灰色是目的地還沒做、標成「尚未開放」。同一種方式通往不同地方時會標出機率（例如 Level 2 的出口門各約 33%）。Wiki 沒有寫數字，機率是依照「一般／通常」「有時」「極少」這類用詞換算成權重的。隨時可以用 `/backrooms info` 再看一次。

| 層級 | 地形 | 能走的出口（依後室 Wiki 中文分部） |
|---|---|---|
| 前廳（主世界） | — | 切出 → Level 0（大多數）或 Level 2 |
| Level 0「大廳」 | 無限黃色房間：一般房間／密集迷宮／柱廳／挑高 24 格巨廳 | 切出 → Level 1 |
| Level 1「適居地帶」 | 六層樓混凝土倉庫，60 格高中庭、梯子、補給箱 | 平滑閾界（管道與儀表板漸漸出現）→ Level 2 |
| Level 2「管道夢境」 | 窄走廊網、鍋爐大廳（管線森林） | 有記號的出口門 → Level 1 / 3 / 4；閾界（走廊變白）→ Level 1 |
| Level 3「發電站」 | 磚牆走廊、管線、機房 | 電梯 → Level 4 |
| Level 4「廢棄辦公室」 | 開放式辦公室、辦公桌 | 樓梯間門 → Level 5 / 6；電梯 → Level 3 |
| Level 5「恐怖旅館」 | 深紅壁紙的走廊與房間 | 樓梯間門 → Level 4；電梯 → Level 3；深色木門 → Level 9；閾界（鍋爐房）→ Level 6 |
| Level 6「熄燈之時」 | 完全的黑暗 | 樓梯間門 → Level 7；閾界 → Level 5 |
| Level 7「深海恐懼症」 | 天花板下的無底海、岩石小島 | 潛到最深處 → Level 8；水下木門 → Level 9 |
| Level 8「岩洞系統」 | 無盡的天然溶洞 | 閾界（第九大道）→ Level 9；洞頂通風口 → Level 2 |
| Level 9「郊區」 | 永夜的郊區街道與房子 | 閾界 → Level 11 / Level 10 |
| Level 10「豐裕」 | 陰天下的麥田、小徑、穀倉、湖 | 閾界（小徑）→ Level 11 |
| Level 11「無垠城市」 | 城市街區與高樓 | 大樓玻璃門 → Level 0–4；閾界 → Level 10 / Level 37（大公園） |
| Level 12「矩陣」 | 黑色空間、綠光（佔位） | 逃生路線（閾界）→ Level 1 / 4 / 10 / 19；木門 → Level 13 |
| Level 13「溫水煮青蛙」 | 無盡的公寓（佔位） | 不顯眼的木門 → Level 0 |
| Level 14「天堂」 | 陰暗的森林（佔位） | 沒有已知的出入口 |
| Level 15「未來走廊」 | 白色科幻走廊（佔位） | 沒有已開放的出口 |
| Level 16「地形轉變」 | 寒冷沙地、覆沙枯樹（佔位） | 切出（天冷時看天空）→ Level 20 |
| Level 17「平面 #17」 | 艦艇走廊（佔位） | 罕見的艙壁門 → Level 18 |
| Level 18「回憶」 | 童年的房子（佔位） | 閾界（轉身離開）→ Level 19 |
| Level 19「閣樓」 | 低矮的閣樓（佔位） | 極少數破損的門 → Level 20 |
| Level 20「玻瑞阿斯的建築」 | 等待廳與霓虹區（佔位） | 員工專用門 → Level 2；遊戲的門（極少）→ Level 4 |
| Level 37「泳池房」 | 白磁磚房間、泳池、28 格高大泳池廳 | 沒有已開放的出口（Wiki：130 / 43 / 233） |

另外：Level 1 天花板的橙光洞（閾界，約 11%）→ Level 19；Level 2 寫著「娛樂區」的藍色門 → Level 20；Level 11 的公寓樓木門 → Level 13、「娛樂區」藍色門 → Level 20、某些窗戶（切出）→ Level 12。

※ 每層還有許多 Wiki 上的出口通往尚未加入的層級（例如 Level 3 的電梯也通往 Level 55），它們會出現在出口說明裡，等那些層做出來就會自動開通。

主線：Level 0 → 1 → 2 → 3／4 → 5 → 9（或 5 → 6 → 7 → 8 → 9）→ 11 → 12 → 13 → 0 …… 或 11 → 37（目前是死路）。

系統：理智值（越暗掉越快，低時畫面變暗、出現幻聽）、杏仁水、補給箱（原版物資）、進度成就。

任務：FTB Quests「後室生存指南」任務線（繁中／簡中／英文），獎勵都是原版物資。任務檔由 `tools/gen_quests.py` 產生。

搭配模組：FTB Quests、JEI、Jade（已設定不顯示切出方塊、閾界、出口門的名字，避免爆雷）、ModernFix、FerriteCore、Sound Physics Remastered（巨廳回音）。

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
- **noclip 切出**：切出方塊、掉出地板（Level 7 是潛到海底）時只會去這些地方。
- **other**：只寫在出口說明裡、還沒有實作的方式。
- `desc` 是出口說明的文字；`weight` 是權重（預設 1）。目的地不存在的出口不會生成，只會顯示「尚未開放」。

## 專案結構

- `mod/`：模組原始碼（Java，NeoForge 21.1）
- `pack/`：模組包（packwiz 格式）
- `tools/`：貼圖、音效、JSON 產生器（全部程式生成，沒有外部素材）
- `Backrooms-Liminal-Descent-0.1.0.zip`：匯出的模組包（CurseForge 格式），可直接匯入 CurseForge App / Prism / HMCL / PCL2

## 建置

```bash
cd mod && ./gradlew build          # 模組 jar → mod/build/libs/
pip install numpy pillow opencc-python-reimplemented   # 產生器需要（opencc 用來把繁中轉成簡中）
python3 tools/gen_data.py          # 重新產生 JSON
python3 tools/gen_quests.py          # 重新產生任務
cd pack && packwiz refresh && packwiz curseforge export
```

所有人都能用：`/backrooms info`（再看一次這層的出口說明）。測試用指令（需 OP）：`/backrooms go <層>`、`/backrooms noclip`、`/backrooms sanity <0-100>`、`/backrooms map <層> <半徑> <y>`。

層級設定參考 [Backrooms Wiki 中文分部](https://backrooms-wiki-cn.wikidot.com/)（CC BY-SA 3.0）。
