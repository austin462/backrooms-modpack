# 後室：閾限下沉（Backrooms: Liminal Descent）

Minecraft 1.21.1 NeoForge 模組包。核心是自製模組 **Backrooms Core**：無限程式生成的巨構層級，加上照後室 Wiki 寫法設計的層級連結圖。

## 內容

| 層級 | 特色 | 出口（依後室 Wiki 中文分部） |
|---|---|---|
| 前廳（主世界） | — | 切出 → Level 0（大多數）或 Level 2 |
| Level 0「大廳」 | 無限黃色房間：一般房間／密集迷宮／柱廳／挑高 24 格巨廳 | 只能切出 → Level 1（沒有門） |
| Level 1「適居地帶」 | 六層樓混凝土倉庫，60 格高中庭、梯子、補給箱 | 平滑閾界（管道與儀表板漸漸出現）→ Level 2 |
| Level 2「管道夢境」 | 窄走廊網、鍋爐大廳（管線森林） | 金屬門、平滑閾界（走廊變白）→ Level 1；切出 → Level 37 ※ |
| Level 37「泳池房」 | 白磁磚房間、泳池、28 格高大泳池廳 | 純白木門 → 現實（逃出）※ |

※ 非 Wiki 的暫時連結：Wiki 上 Level 37 只和 Level 58、119、233、130、43 相連。等這些層加入後就改回來。逃出現實是模組包自己的結局設計。

系統：理智值（越暗掉越快，低時畫面變暗、出現幻聽）、杏仁水、補給箱（原版物資）、進度成就。

任務：FTB Quests「後室生存指南」任務線（繁中／簡中／英文），獎勵都是原版物資。任務檔由 `tools/gen_quests.py` 產生。

搭配模組：FTB Quests、JEI、Jade（已設定不顯示切出方塊、閾界、出口門的名字，避免爆雷）、ModernFix、FerriteCore、Sound Physics Remastered（巨廳回音）。

## 修改層級連結圖

`mod/src/main/resources/data/backrooms/backrooms_levels/*.json`（由 `tools/gen_data.py` 產生，改那裡的 `GRAPH`）：

```json
{
  "dimension": "backrooms:level_1",
  "doors":      [ {"style": "metal", "to": "backrooms:level_2", "weight": 1} ],
  "thresholds": [ {"to": "backrooms:level_37", "weight": 1} ],
  "noclip":     [ {"to": "backrooms:level_0", "weight": 1} ]
}
```

- **doors 門**：樣式 `metal` / `wooden` / `white` / `glass` / `elevator`。門的外觀決定目的地；這層沒設定的樣式就是鎖住的門。
- **thresholds 平滑閾界**：一條越走越「故障」、慢慢變成目標層樣貌的走廊，走到底無縫進入。
- **noclip 切出**：切出方塊、掉出地板時只會去這些地方。列表留空 = 這層無法用這種方式離開。

## 專案結構

- `mod/`：模組原始碼（Java，NeoForge 21.1）
- `pack/`：模組包（packwiz 格式）
- `tools/`：貼圖、音效、JSON 產生器（全部程式生成，沒有外部素材）
- `Backrooms-Liminal-Descent-0.1.0.zip`：匯出的模組包（CurseForge 格式），可直接匯入 CurseForge App / Prism / HMCL / PCL2

## 建置

```bash
cd mod && ./gradlew build          # 模組 jar → mod/build/libs/
python3 tools/gen_data.py          # 重新產生 JSON
python3 tools/gen_quests.py          # 重新產生任務
cd pack && packwiz refresh && packwiz curseforge export
```

測試用指令（需 OP）：`/backrooms go <層>`、`/backrooms noclip`、`/backrooms sanity <0-100>`、`/backrooms map <層> <半徑> <y>`。

層級設定參考 [Backrooms Wiki 中文分部](https://backrooms-wiki-cn.wikidot.com/)（CC BY-SA 3.0）。
