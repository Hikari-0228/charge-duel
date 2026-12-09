# Charge//Duel

物件導向程式設計（二）期末專案：雙人線上回合制蓄能對戰遊戲。

每回合先限時狂點蓄能（EP），再秘密選 Attack / Defend / Heal，雙方都提交後同時公開並結算。
使用 Java Swing 做畫面、TCP Socket 連線，伺服器權威。

## 開發進度

| 階段 | 內容 | 狀態 |
|---|---|---|
| 1 | Character、PassiveSkill（三個被動）、BattleSystem + JUnit 測試 | ✅ |
| 2 | CharacterFactory | ⬜ |
| 3 | 伺服器 State 流程 + 計時器 | ⬜ |
| 4 | TCP Socket 與 JSON 訊息（Gson） | ⬜ |
| 5 | Client GameModel + Observer + 五個畫面（色塊佔位） | ⬜ |
| 6 | 像素立繪、sprite sheet、SpriteAnimator | ⬜ |
| 7 | 兩台電腦實際對戰試玩、微調數值 | ⬜ |

## 需要的環境

- JDK 17 以上
- Maven 3.8 以上（IntelliJ IDEA / VS Code 內建的 Maven 也可以）

## 跑測試

```bash
mvn test
```

## 程式結構

```
src/main/java/chargeduel/battle/
  Action.java               三種行動（ATTACK / DEFEND / HEAL）
  Character.java            角色：保存 HP、EP、行動，套用回合結果
  PassiveSkill.java         被動技能父類別（Strategy Pattern）
  LowHealthAttackSkill.java 緋月：背水一戰
  LastStandSkill.java       雪凜：最後防線
  HealingBonusSkill.java    若葉：生命共鳴
  BattleSystem.java         三階段戰鬥計算（只算、不改 HP）
  PlayerResult.java         一位玩家一回合的結算資料
  RoundResult.java          一回合的結算結果（兩位玩家）
```
