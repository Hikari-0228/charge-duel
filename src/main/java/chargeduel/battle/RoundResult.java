package chargeduel.battle;

/**
 * 一回合的結算結果：兩位玩家各一份 PlayerResult。
 * 編號 0 是玩家 1，編號 1 是玩家 2。
 */
public class RoundResult {

    private final PlayerResult[] players = { new PlayerResult(), new PlayerResult() };

    /** @param index 0 或 1 */
    public PlayerResult getPlayer(int index) {
        return players[index];
    }
}
