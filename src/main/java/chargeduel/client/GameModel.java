package chargeduel.client;

import chargeduel.battle.PlayerResult;
import chargeduel.battle.RoundResult;
import chargeduel.net.Message;
import chargeduel.net.Phase;

import java.util.ArrayList;
import java.util.List;

/**
 * Client 端的遊戲資料（Observer Pattern 的「被觀察者」）。
 *
 * 只保存「伺服器告訴我的狀態」，自己不做任何計算。
 * 每次收到伺服器訊息就更新資料，然後通知所有註冊的畫面。
 * 畫面不用知道網路，網路也不用知道畫面，兩邊只透過 GameModel 溝通。
 */
public class GameModel {

    private final List<GameModelListener> listeners = new ArrayList<>();

    private int myIndex;
    private String myName = "";
    private String myCharacterId;
    private String opponentName = "";
    private String opponentCharacterId;

    private Phase phase;
    private int round;
    private int phaseSeconds;
    private int myEp;
    private int myHp = 100;
    private int opponentHp = 100;

    private RoundResult lastResult;
    private boolean gameOver;
    private int winner;
    private String gameOverReason = "";
    private String errorText = "";

    // ===== Observer =====

    public void addListener(GameModelListener listener) {
        listeners.add(listener);
    }

    private void notifyListeners(ModelEvent event) {
        for (GameModelListener listener : listeners) {
            listener.onModelChanged(this, event);
        }
    }

    // ===== 收到伺服器訊息（ServerConnection 會在 EDT 上呼叫）=====

    public void handleServerMessage(Message m) {
        switch (m.type) {
            case PHASE_START:
                phase = m.phase;
                round = m.round;
                phaseSeconds = m.seconds;
                if (phase == Phase.SELECT) {
                    notifyListeners(ModelEvent.SELECT_STARTED);
                } else {
                    if (phase == Phase.CHARGE) {
                        myEp = 0;
                    }
                    notifyListeners(ModelEvent.PHASE_STARTED);
                }
                break;
            case MATCH_START:
                myIndex = m.playerIndex;
                myName = m.name;
                myCharacterId = m.characterId;
                opponentName = m.opponentName;
                opponentCharacterId = m.opponentCharacterId;
                myHp = 100;
                opponentHp = 100;
                notifyListeners(ModelEvent.MATCH_STARTED);
                break;
            case EP_UPDATE:
                myEp = m.ep;
                notifyListeners(ModelEvent.EP_UPDATED);
                break;
            case ROUND_RESULT:
                lastResult = m.result;
                round = m.round;
                myHp = getMyResult().getHpAfter();
                opponentHp = getOpponentResult().getHpAfter();
                notifyListeners(ModelEvent.ROUND_RESULT);
                break;
            case GAME_OVER:
                gameOver = true;
                winner = m.winner;
                gameOverReason = m.text;
                notifyListeners(ModelEvent.GAME_OVER);
                break;
            case ERROR:
                errorText = m.text;
                notifyListeners(ModelEvent.ERROR);
                break;
            default:
                // Client 不會收到其他種類
                break;
        }
    }

    /** 連上伺服器時呼叫。 */
    public void connected() {
        gameOver = false;
        lastResult = null;
        notifyListeners(ModelEvent.CONNECTED);
    }

    /** 連線斷掉時呼叫。遊戲已經正常結束的話就不用通知。 */
    public void connectionLost() {
        if (!gameOver) {
            errorText = "與伺服器的連線中斷";
            notifyListeners(ModelEvent.DISCONNECTED);
        }
    }

    // ===== getter =====

    public int getMyIndex() { return myIndex; }
    public String getMyName() { return myName; }
    public String getMyCharacterId() { return myCharacterId; }
    public String getOpponentName() { return opponentName; }
    public String getOpponentCharacterId() { return opponentCharacterId; }
    public Phase getPhase() { return phase; }
    public int getRound() { return round; }
    public int getPhaseSeconds() { return phaseSeconds; }
    public int getMyEp() { return myEp; }
    public int getMyHp() { return myHp; }
    public int getOpponentHp() { return opponentHp; }
    public RoundResult getLastResult() { return lastResult; }
    public boolean isGameOver() { return gameOver; }
    public String getGameOverReason() { return gameOverReason; }
    public String getErrorText() { return errorText; }

    public PlayerResult getMyResult() {
        return lastResult.getPlayer(myIndex);
    }

    public PlayerResult getOpponentResult() {
        return lastResult.getPlayer(1 - myIndex);
    }

    /** 我贏了嗎？ */
    public boolean isWin() {
        return winner == myIndex;
    }

    public boolean isDraw() {
        return winner == -1;
    }
}
