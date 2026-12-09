package chargeduel.server;

import chargeduel.net.Message;
import chargeduel.net.MessageType;

/** 等兩位玩家都送出 JOIN_ROOM（名字）。 */
public class WaitingState extends GameState {

    private static final int MAX_NAME_LENGTH = 12;

    private final boolean[] joined = new boolean[2];

    @Override
    public void handleMessage(GameManager game, int player, Message message) {
        if (message.type != MessageType.JOIN_ROOM || joined[player]) {
            return;
        }
        String name = (message.name == null) ? "" : message.name.trim();
        if (name.isEmpty()) {
            name = "玩家" + (player + 1);
        }
        if (name.length() > MAX_NAME_LENGTH) {
            name = name.substring(0, MAX_NAME_LENGTH);
        }
        game.setName(player, name);
        joined[player] = true;

        if (joined[0] && joined[1]) {
            game.changeState(new CharacterSelectState());
        }
    }
}
