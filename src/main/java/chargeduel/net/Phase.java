package chargeduel.net;

/** PHASE_START 訊息裡的階段，Client 依此切換畫面和倒數。 */
public enum Phase {
    /** 選角（30 秒） */
    SELECT,
    /** 蓄能（5 秒） */
    CHARGE,
    /** 選行動（5 秒） */
    ACTION
}
