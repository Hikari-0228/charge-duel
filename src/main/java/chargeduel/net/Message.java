package chargeduel.net;

import chargeduel.battle.Action;
import chargeduel.battle.RoundResult;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

/**
 * 一筆網路訊息。送出時轉成一行 JSON，例如：
 *   {"type":"SUBMIT_ACTION","action":"ATTACK"}
 *
 * 所有訊息共用這一個類別，用 type 區分種類；
 * 用不到的欄位保持 null，Gson 轉 JSON 時會自動省略。
 * 下面的 static 方法是「建立某種訊息」的捷徑，讓呼叫端不用一個個欄位設定。
 */
public class Message {

    private static final Gson GSON = new Gson();

    public MessageType type;

    /** JOIN_ROOM：自己的名字；MATCH_START：自己的名字 */
    public String name;
    /** SELECT_CHARACTER / MATCH_START：角色 ID */
    public String characterId;
    /** MATCH_START：對手的名字與角色 */
    public String opponentName;
    public String opponentCharacterId;
    /** MATCH_START：你是 0 號還是 1 號玩家（看 RoundResult 時用） */
    public Integer playerIndex;

    /** PHASE_START */
    public Phase phase;
    public Integer round;
    public Integer seconds;

    /** EP_UPDATE */
    public Integer ep;

    /** SUBMIT_ACTION */
    public Action action;

    /** ROUND_RESULT */
    public RoundResult result;

    /** GAME_OVER：勝者 0 或 1，平手是 -1 */
    public Integer winner;
    /** GAME_OVER 的原因、ERROR 的錯誤訊息 */
    public String text;

    public Message(MessageType type) {
        this.type = type;
    }

    // ===== 轉換 JSON =====

    public String toJson() {
        return GSON.toJson(this);
    }

    /** 解析一行 JSON；格式錯誤時回傳 null。 */
    public static Message fromJson(String line) {
        try {
            Message m = GSON.fromJson(line, Message.class);
            return (m == null || m.type == null) ? null : m;
        } catch (JsonParseException e) {
            return null;
        }
    }

    // ===== Client → Server =====

    public static Message joinRoom(String name) {
        Message m = new Message(MessageType.JOIN_ROOM);
        m.name = name;
        return m;
    }

    public static Message selectCharacter(String characterId) {
        Message m = new Message(MessageType.SELECT_CHARACTER);
        m.characterId = characterId;
        return m;
    }

    public static Message ready() {
        return new Message(MessageType.READY);
    }

    public static Message chargeClick() {
        return new Message(MessageType.CHARGE_CLICK);
    }

    public static Message submitAction(Action action) {
        Message m = new Message(MessageType.SUBMIT_ACTION);
        m.action = action;
        return m;
    }

    // ===== Server → Client =====

    public static Message matchStart(int playerIndex, String name, String characterId,
                                     String opponentName, String opponentCharacterId) {
        Message m = new Message(MessageType.MATCH_START);
        m.playerIndex = playerIndex;
        m.name = name;
        m.characterId = characterId;
        m.opponentName = opponentName;
        m.opponentCharacterId = opponentCharacterId;
        return m;
    }

    public static Message phaseStart(Phase phase, int round, int seconds) {
        Message m = new Message(MessageType.PHASE_START);
        m.phase = phase;
        m.round = round;
        m.seconds = seconds;
        return m;
    }

    public static Message epUpdate(int ep) {
        Message m = new Message(MessageType.EP_UPDATE);
        m.ep = ep;
        return m;
    }

    public static Message roundResult(int round, RoundResult result) {
        Message m = new Message(MessageType.ROUND_RESULT);
        m.round = round;
        m.result = result;
        return m;
    }

    public static Message gameOver(int winner, String reason) {
        Message m = new Message(MessageType.GAME_OVER);
        m.winner = winner;
        m.text = reason;
        return m;
    }

    public static Message error(String text) {
        Message m = new Message(MessageType.ERROR);
        m.text = text;
        return m;
    }
}
