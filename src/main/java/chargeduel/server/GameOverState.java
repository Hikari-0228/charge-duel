package chargeduel.server;

import chargeduel.net.Message;

/** 遊戲結束：通知雙方勝負，停止計時。 */
public class GameOverState extends GameState {

    public static final int DRAW = -1;

    private final int winner;
    private final String reason;

    /** @param winner 0、1，或 DRAW（平手） */
    public GameOverState(int winner, String reason) {
        this.winner = winner;
        this.reason = reason;
    }

    @Override
    public void enter(GameManager game) {
        game.broadcast(Message.gameOver(winner, reason));
        game.shutdown();
    }

    public int getWinner() {
        return winner;
    }

    public String getReason() {
        return reason;
    }
}
