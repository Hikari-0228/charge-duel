package chargeduel.server;

import chargeduel.net.Message;

/**
 * 伺服器遊戲流程的「狀態」（State Pattern）。
 *
 * GameManager 只保存「目前狀態」這一個物件，收到訊息或時間到時都交給它處理。
 * 每個狀態自己決定：要處理哪些訊息、時間到要做什麼、下一個狀態是誰。
 * 這樣就不用在 GameManager 裡寫一大串 if (state == ...) else if ...。
 *
 * 流程：Waiting → CharacterSelect → RoundStart → Charging → ActionSelection → Resolving
 *        → （回到 RoundStart 或）GameOver
 *
 * 三個方法都有「什麼都不做」的預設，子類別只覆寫需要的。
 */
public abstract class GameState {

    /** 進入這個狀態時呼叫一次：通常是廣播 PHASE_START、開始計時。 */
    public void enter(GameManager game) {
    }

    /** 收到某位玩家（0 或 1）的訊息。這個狀態不處理的訊息就忽略。 */
    public void handleMessage(GameManager game, int player, Message message) {
    }

    /** 這個狀態用 game.startTimer() 設的時間到了。 */
    public void onTimeout(GameManager game) {
    }
}
