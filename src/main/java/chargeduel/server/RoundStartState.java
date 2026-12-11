package chargeduel.server;

import chargeduel.net.Message;
import chargeduel.net.Phase;

/**
 * 每回合開始前的 3 秒倒數。
 * 回合數 +1、雙方記下回合開始 HP，倒數結束才進入蓄能，
 * 讓兩位玩家同時開始點，這段時間的點擊不算（本狀態不處理 CHARGE_CLICK）。
 */
public class RoundStartState extends GameState {

    @Override
    public void enter(GameManager game) {
        game.nextRound();
        game.broadcast(Message.phaseStart(Phase.COUNTDOWN, game.getRound(),
                GameManager.ROUND_COUNTDOWN_SECONDS));
        game.startTimer(GameManager.ROUND_COUNTDOWN_SECONDS * 1000L);
    }

    @Override
    public void onTimeout(GameManager game) {
        game.changeState(new ChargingState());
    }
}
