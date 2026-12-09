# 美術素材放這裡

放進來重新編譯後，遊戲會自動改用這些圖；沒放的角色會繼續顯示程式畫的色塊佔位圖。

| 檔案 | 尺寸 | 說明 |
|---|---|---|
| `portraits/hizuki.png`、`portraits/yukirin.png`、`portraits/wakaba.png` | 128×256 | 立繪，選角畫面和結果畫面用，背景透明 |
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
