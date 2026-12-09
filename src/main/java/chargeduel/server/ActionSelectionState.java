package chargeduel.server;

import chargeduel.battle.Character;
import chargeduel.net.Message;
import chargeduel.net.MessageType;
import chargeduel.net.Phase;

/**
 * 選行動：5 秒內秘密選 Attack / Defend / Heal。
 * 選了就不能改，也不會告訴對手。雙方都選好或時間到 → 結算。
 * 時間到還沒選的人，BattleSystem 會當成 Defend。
 */
public class ActionSelectionState extends GameState {

    @Override
    public void enter(GameManager game) {
        game.broadcast(Message.phaseStart(Phase.ACTION, game.getRound(), GameManager.ACTION_SECONDS));
        game.startTimer(GameManager.ACTION_SECONDS * 1000L + GameManager.GRACE_MILLIS);
    }

    @Override
    public void handleMessage(GameManager game, int player, Message message) {
        if (message.type != MessageType.SUBMIT_ACTION || message.action == null) {
            return;
        }
        Character me = game.getCharacter(player);
        if (me.getAction() != null) {
            return; // 已經選過
        }
        me.setAction(message.action);

        if (game.getCharacter(0).getAction() != null && game.getCharacter(1).getAction() != null) {
            game.changeState(new ResolvingState());
        }
    }

    @Override
    public void onTimeout(GameManager game) {
        game.changeState(new ResolvingState());
    }
}
