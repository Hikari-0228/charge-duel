# 美術素材放這裡

放進來重新編譯後，遊戲會自動改用這些圖；沒放的角色會繼續顯示程式畫的色塊佔位圖。

| 檔案 | 尺寸 | 說明 |
|---|---|---|
| `portraits/hizuki.png`、`portraits/yukirin.png`、`portraits/wakaba.png` | 每格 128×256 | 立繪，選角畫面和結果畫面用，背景透明。可以是單張（128×256）或橫排動畫（例如 4 格就是 512×256），程式會自動循環播放 |
| `sprites/hizuki.png`、`sprites/yukirin.png`、`sprites/wakaba.png` | 每格 48×48 | 戰鬥 sprite sheet，角色面向右，背景透明 |

sprite sheet 一行一個動作，由上到下：

| 行 | 動作 | 格數 |
|---|---|---|
| 0 | Idle | 4 |
| 1 | Charge（蓄能） | 4 |
| 2 | Attack | 6 |
| 3 | Defend | 4 |
| 4 | Heal | 6 |
| 5 | Hurt | 3 |
| 6 | Dead | 4 |

所以整張圖是 288×336（寬 6 格 × 高 7 行），格數不滿 6 的行右邊留空。

## 目前的角色素材

三隻原創像素小生物，立繪就是戰鬥小人放大 4 倍的待機動畫，兩邊外觀一致：

| ID | 名稱 | 外觀 |
|---|---|---|
| hizuki | 劍士 炎丸 | 紅色，火焰呆毛，拿劍 |
| yukirin | 盾衛 雪丸 | 銀藍色，小皇冠，十字塔盾 |
| wakaba | 芽巫 芽丸 | 綠色，頭上嫩芽和小花，葉杖 |

（ID 沿用舊名字，只是程式內部用的代號，畫面上顯示的是名稱。）

素材是用 Python 腳本 `tools/art/critters.py` 產生的（需要 Pillow）。改腳本後執行 `python3 tools/art/critters.py 輸出資料夾`，再把 portraits/、sprites/ 複製到這裡就能更新。
