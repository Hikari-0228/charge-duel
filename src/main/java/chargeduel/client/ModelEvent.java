package chargeduel.client;

/** GameModel 通知畫面時，告訴畫面「發生了什麼事」。 */
public enum ModelEvent {
    /** 已連上伺服器，等對手 */
    CONNECTED,
    /** 開始選角（30 秒） */
    SELECT_STARTED,
    /** 雙方角色確定 */
    MATCH_STARTED,
    /** 蓄能或選行動階段開始 */
    PHASE_STARTED,
    /** 自己的 EP 改變 */
    EP_UPDATED,
    /** 收到一回合的結算 */
    ROUND_RESULT,
    /** 遊戲結束 */
    GAME_OVER,
    /** 伺服器送來錯誤訊息 */
    ERROR,
    /** 連線中斷（不是正常結束） */
    DISCONNECTED
}
