# Charge//Duel

物件導向程式設計（二）期末專案：雙人線上回合制蓄能對戰遊戲。

每回合先限時狂點蓄能（EP），再秘密選 Attack / Defend / Heal，雙方都提交後同時公開並結算。
Java Swing 畫面、TCP Socket 連線、伺服器權威（計時、EP、戰鬥計算、勝負都在伺服器）。

![選角](docs/screenshots/select.png)
![戰鬥](docs/screenshots/battle.png)

## 怎麼玩

需要 JDK 17 以上、Maven 3.8 以上（IntelliJ IDEA 內建的 Maven 也可以）。

```bash
mvn package                               # 編譯、跑測試、產生 target/charge-duel.jar
java -jar target/charge-duel.jar server   # 開伺服器（port 5000）
java -jar target/charge-duel.jar          # 開遊戲視窗，開兩個就能對打
```

- 同一台電腦測試：伺服器 IP 填 `127.0.0.1`。
- 兩台電腦：其中一台開伺服器，另一台填那台的 IP（Windows 用 `ipconfig` 查）。第一次開伺服器時 Windows 防火牆會問，要按「允許」。
- 想換 port：`java -jar target/charge-duel.jar server 6000`，Client 的 IP 欄填 `127.0.0.1:6000`。
- 在 IntelliJ 裡也可以直接執行 `chargeduel.server.GameServer` 和 `chargeduel.client.ClientMain` 的 main。

## 只跑測試

```bash
mvn test
```

## 美術素材

目前角色是程式畫的色塊佔位圖。正式素材的放法和尺寸寫在 [src/main/resources/art/README.md](src/main/resources/art/README.md)，放進去重新編譯就會自動換掉。

## 設計模式

| 模式 | 用在哪 | 類別 |
|---|---|---|
| State | 伺服器遊戲流程 | `GameState` 和六個子類別 |
| Strategy | 角色被動技能 | `PassiveSkill`、`LowHealthAttackSkill`、`LastStandSkill`、`HealingBonusSkill` |
| Observer | Client 資料更新畫面 | `GameModel`、`GameModelListener`、各 Panel |
| Factory Method | 依 ID 建立角色 | `CharacterFactory` |

## 程式結構

```
chargeduel/
  Main.java                  jar 進入點：帶 server 參數開伺服器，否則開視窗
  battle/                    純遊戲規則（伺服器用，不碰網路和畫面）
    Action                   三種行動
    Character                角色：HP、EP、行動，套用回合結果
    PassiveSkill + 3 子類別   被動技能（Strategy）
    CharacterFactory         依 ID 建角色（Factory Method）
    BattleSystem             三階段戰鬥計算，只算不改 HP
    PlayerResult/RoundResult 一回合的結算資料（也直接轉成 JSON 送給 Client）
  net/                       伺服器和 Client 共用的訊息格式
    Message                  一筆訊息 = 一行 JSON（Gson）
    MessageType, Phase       訊息種類、階段
  server/
    GameServer               開 ServerSocket，每兩人配成一場
    ClientHandler            一位玩家的連線（一條讀取執行緒）
    PlayerConnection         GameManager 對玩家說話的介面（測試可換成假的）
    GameManager              一場對戰：保存狀態、計時器、轉交訊息給目前狀態
    GameState + 7 個狀態      Waiting → CharacterSelect → RoundStart（3 秒倒數）→ Charging
                             → ActionSelection → Resolving →（回到 RoundStart 或）GameOver
  client/
    ClientMain, MainFrame    視窗與 CardLayout 切換五個畫面
    ServerConnection         連線、背景讀取，收到訊息丟回 EDT
    GameModel                Client 端資料（Observer 的被觀察者）
    StartPanel, WaitingPanel, CharacterSelectPanel, BattlePanel, ResultPanel
    ArenaPanel, HpBar, CountdownLabel
    art/                     SpriteAnimator、PortraitView、素材讀取、色塊佔位圖
```

## 一回合的資料流

1. 伺服器 `RoundStartState` 廣播 `PHASE_START(COUNTDOWN)`，畫面正中央倒數 3、2、1；接著 `ChargingState` 廣播 `PHASE_START(CHARGE)`，開始 5 秒計時。
2. 玩家按「蓄能！」→ Client 送 `CHARGE_CLICK` → 伺服器檢查每秒 15 下上限、EP +1 → 回 `EP_UPDATE` 給那位玩家。
3. 時間到 → 伺服器鎖定 EP，換到 `ActionSelectionState`，廣播 `PHASE_START(ACTION)`。
4. 玩家按行動 → `SUBMIT_ACTION`。雙方都選好或時間到（沒選的當 Defend）→ `ResolvingState`。
5. `BattleSystem.resolve()` 算出 `RoundResult` → 兩個 `Character.applyResult()` 改 HP → 廣播 `ROUND_RESULT`。
6. Client 的 `GameModel` 收到後通知 `BattlePanel`，播動畫、更新 HP 條。
7. 3 秒後伺服器判斷勝負：結束就 `GAME_OVER`，否則回到第 1 步。

畫面特效（入場滑入 + VS、正中央大字倒數、揭曉行動大字、受擊震動、飄字）都在 `ArenaPanel`，只負責表演伺服器送來的結果。

## 網路訊息

TCP，每行一筆 JSON，用 `BufferedReader.readLine()` 讀。

| 訊息 | 方向 | 內容 |
|---|---|---|
| JOIN_ROOM | C→S | 名字 |
| SELECT_CHARACTER | C→S | characterId |
| READY | C→S | 看完 VS 畫面 |
| CHARGE_CLICK | C→S | 一次點擊 |
| SUBMIT_ACTION | C→S | ATTACK / DEFEND / HEAL |
| PHASE_START | S→C | 階段（SELECT / COUNTDOWN / CHARGE / ACTION）、回合、秒數 |
| MATCH_START | S→C | 自己是幾號、雙方名字和角色 |
| EP_UPDATE | S→C | 只給點擊者自己的 EP |
| ROUND_RESULT | S→C | 雙方行動、EP、傷害、反彈、治療、新 HP、被動是否觸發 |
| GAME_OVER | S→C | 勝者（0 / 1 / -1 平手）、原因 |
| ERROR | S→C | 錯誤訊息 |
