package chargeduel.net;

/** PHASE_START 訊息裡的階段，Client 依此切換畫面和倒數。 */
public enum Phase {
    /** 選角（30 秒） */
    SELECT,
    /** 回合開始前倒數（3 秒），這段時間點擊不算 */
    COUNTDOWN,
    /** 蓄能（5 秒） */
    CHARGE,
    /** 選行動（5 秒） */
    ACTION
}
