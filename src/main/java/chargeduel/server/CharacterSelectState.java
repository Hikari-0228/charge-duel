package chargeduel.server;

import chargeduel.battle.CharacterFactory;
import chargeduel.net.Message;
import chargeduel.net.MessageType;
import chargeduel.net.Phase;

import java.util.Random;

/**
 * 選角：30 秒內雙方各選一個角色（可以選同一個），逾時隨機。
 * 雙方都選好 → 送 MATCH_START → 等雙方 READY → 進入第一回合。
 */
public class CharacterSelectState extends GameState {

    private final String[] selected = new String[2];
    private final boolean[] ready = new boolean[2];
    /** 是否已經送出 MATCH_START（之後只等 READY）。 */
    private boolean matchStarted = false;
    private final Random random = new Random();

    @Override
    public void enter(GameManager game) {
        game.broadcast(Message.phaseStart(Phase.SELECT, 0, GameManager.SELECT_SECONDS));
        game.startTimer(GameManager.SELECT_SECONDS * 1000L + GameManager.GRACE_MILLIS);
    }

    @Override
    public void handleMessage(GameManager game, int player, Message message) {
        if (message.type == MessageType.SELECT_CHARACTER && !matchStarted && selected[player] == null) {
            if (!CharacterFactory.isAvailable(message.characterId)) {
                game.send(player, Message.error("這個角色不能選"));
                return;
            }
            selected[player] = message.characterId;
            if (selected[0] != null && selected[1] != null) {
                startMatch(game);
            }
        } else if (message.type == MessageType.READY && matchStarted) {
            ready[player] = true;
            if (ready[0] && ready[1]) {
                game.changeState(new RoundStartState());
            }
        }
    }

    @Override
    public void onTimeout(GameManager game) {
        if (!matchStarted) {
            // 選角時間到：沒選的人隨機給一個
            for (int i = 0; i < 2; i++) {
                if (selected[i] == null) {
                    String[] ids = CharacterFactory.AVAILABLE_IDS;
                    selected[i] = ids[random.nextInt(ids.length)];
                }
            }
            startMatch(game);
        } else {
            // 有人一直沒送 READY：不等了，直接開始
            game.changeState(new RoundStartState());
        }
    }

    private void startMatch(GameManager game) {
        matchStarted = true;
        game.setupCharacters(selected[0], selected[1]);
        for (int i = 0; i < 2; i++) {
            int opp = 1 - i;
            game.send(i, Message.matchStart(i, game.getName(i), selected[i],
                    game.getName(opp), selected[opp]));
        }
        game.startTimer(GameManager.READY_TIMEOUT_MILLIS);
    }
}
