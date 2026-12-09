package chargeduel.server;

import chargeduel.net.Message;
import chargeduel.net.MessageType;
import chargeduel.net.Phase;

/**
 * 蓄能：5 秒內每次有效點擊 EP +1。
 * 每秒最多算 15 下，超過的忽略（EP 最多 75）。EP 由伺服器計算，Client 只負責送點擊。
 */
public class ChargingState extends GameState {

    private final int[] ep = new int[2];
    /** 每位玩家目前在第幾秒（0~4），以及這一秒已經算了幾下。 */
    private final int[] currentSecond = { -1, -1 };
    private final int[] clicksThisSecond = new int[2];
    private long startTime;

    @Override
    public void enter(GameManager game) {
        game.nextRound();
        startTime = game.now();
        game.broadcast(Message.phaseStart(Phase.CHARGE, game.getRound(), GameManager.CHARGE_SECONDS));
        game.startTimer(GameManager.CHARGE_SECONDS * 1000L + GameManager.GRACE_MILLIS);
    }

    @Override
    public void handleMessage(GameManager game, int player, Message message) {
        if (message.type != MessageType.CHARGE_CLICK) {
            return;
        }
        // 算出這下點擊落在第幾秒；寬限時間內的點擊算在最後一秒
        int second = (int) ((game.now() - startTime) / 1000);
        second = Math.min(second, GameManager.CHARGE_SECONDS - 1);

        if (second != currentSecond[player]) {
            currentSecond[player] = second;
            clicksThisSecond[player] = 0;
        }
        if (clicksThisSecond[player] >= GameManager.MAX_CLICKS_PER_SECOND) {
            return; // 這一秒點太多，忽略
        }
        clicksThisSecond[player]++;
        ep[player]++;
        game.send(player, Message.epUpdate(ep[player]));
    }

    @Override
    public void onTimeout(GameManager game) {
        // 鎖定雙方 EP，進入選行動
        game.getCharacter(0).setEp(ep[0]);
        game.getCharacter(1).setEp(ep[1]);
        game.changeState(new ActionSelectionState());
    }
}
