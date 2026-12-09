package chargeduel.net;

/** 所有網路訊息的種類（規格書第七章）。 */
public enum MessageType {
    // Client → Server
    JOIN_ROOM,
    SELECT_CHARACTER,
    READY,
    CHARGE_CLICK,
    SUBMIT_ACTION,

    // Server → Client
    MATCH_START,
    PHASE_START,
    /** 新增：告訴點擊的玩家伺服器算到的 EP（對手看不到）。 */
    EP_UPDATE,
    ROUND_RESULT,
    GAME_OVER,
    ERROR
}
