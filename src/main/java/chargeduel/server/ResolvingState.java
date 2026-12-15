package chargeduel.server;

import chargeduel.battle.Character;
import chargeduel.battle.RoundResult;
import chargeduel.net.Message;

/**
 * 結算：叫 BattleSystem 算、叫 Character 套用、把結果送給雙方。
 * 等 4.5 秒讓 Client 播動畫（EP 特寫 + 行動揭曉），再決定進下一回合（RoundStartState）還是結束。
 */
public class ResolvingState extends GameState {

    @Override
    public void enter(GameManager game) {
        Character c0 = game.getCharacter(0);
        Character c1 = game.getCharacter(1);

        RoundResult result = game.getBattleSystem().resolve(c0, c1);
        c0.applyResult(result.getPlayer(0));
        c1.applyResult(result.getPlayer(1));

        game.broadcast(Message.roundResult(game.getRound(), result));
        game.startTimer(GameManager.RESULT_DELAY_MILLIS);
    }

    @Override
    public void onTimeout(GameManager game) {
        GameOverState over = checkGameOver(game);
        if (over != null) {
            game.changeState(over);
        } else {
            game.changeState(new RoundStartState());
        }
    }

    /** 判斷勝負（規格書第二章）。還沒結束就回傳 null。 */
    static GameOverState checkGameOver(GameManager game) {
        Character c0 = game.getCharacter(0);
        Character c1 = game.getCharacter(1);

        if (!c0.isAlive() && !c1.isAlive()) {
            return new GameOverState(GameOverState.DRAW, "雙方同時倒下");
        }
        if (!c0.isAlive()) {
            return new GameOverState(1, "HP 歸零");
        }
        if (!c1.isAlive()) {
            return new GameOverState(0, "HP 歸零");
        }
        if (game.getRound() >= GameManager.MAX_ROUNDS) {
            String reason = GameManager.MAX_ROUNDS + " 回合結束，比剩餘 HP";
            if (c0.getHp() > c1.getHp()) {
                return new GameOverState(0, reason);
            } else if (c1.getHp() > c0.getHp()) {
                return new GameOverState(1, reason);
            } else {
                return new GameOverState(GameOverState.DRAW, reason);
            }
        }
        return null;
    }
}
