package chargeduel.battle;

/**
 * 戰鬥計算。只負責「算」，不改任何角色的 HP。
 *
 * 分三個階段（規格書第三章）：
 *   階段 1 收集：每位玩家把自己的 AP 加到對手身上、算自己的 DP 和治療量。
 *   階段 2 計算：每位玩家算自己受到的傷害、擋下多少，並把反彈加給攻擊者。
 *   階段 3 結果：把最終傷害整理好，回傳 RoundResult。
 *
 * 因為階段 1 只「寫入」不「比較」，兩位玩家誰先處理都不影響結果。
 */
public class BattleSystem {

    public static final double ATTACK_RATE = 1.0;
    public static final double DEFEND_RATE = 1.0;
    /** 上回合也 Defend 時的防禦倍率。 */
    public static final double REPEAT_DEFEND_RATE = 0.5;
    public static final double HEAL_RATE = 0.5;
    /** 被擋下的傷害有多少比例反彈給攻擊者。 */
    public static final double REFLECT_RATE = 0.5;

    /**
     * 計算一回合。呼叫前兩位角色都應該已經 setEp()、setAction()。
     * 沒選行動（action 是 null）視為逾時，自動 Defend。
     */
    public RoundResult resolve(Character player1, Character player2) {
        Character[] players = { player1, player2 };
        RoundResult result = new RoundResult();

        // ===== 階段 1：收集 =====
        for (int i = 0; i < 2; i++) {
            Character me = players[i];
            PlayerResult mine = result.getPlayer(i);
            PlayerResult opponents = result.getPlayer(1 - i);

            Action action = (me.getAction() == null) ? Action.DEFEND : me.getAction();
            int ep = me.getEp();
            mine.action = action;
            mine.ep = ep;

            if (action == Action.ATTACK) {
                int base = (int) (ep * ATTACK_RATE);
                int ap = me.getPassiveSkill().modifyAttack(me, base);
                mine.attackPower = ap;
                mine.attackBoosted = ap != base;
                opponents.incomingDamage += ap;   // 用 +=，不用 =
            } else if (action == Action.DEFEND) {
                double rate = (me.getLastAction() == Action.DEFEND) ? REPEAT_DEFEND_RATE : DEFEND_RATE;
                mine.defensePower = (int) (ep * rate);
            } else { // HEAL
                int base = (int) (ep * HEAL_RATE);
                mine.heal = me.getPassiveSkill().modifyHeal(me, base);
            }
        }

        // ===== 階段 2：計算傷害與反彈 =====
        for (int i = 0; i < 2; i++) {
            PlayerResult mine = result.getPlayer(i);
            PlayerResult opponents = result.getPlayer(1 - i);

            int pierce = Math.max(0, mine.incomingDamage - mine.defensePower);
            mine.blocked = Math.min(mine.incomingDamage, mine.defensePower);
            mine.damageTaken += pierce;

            // 我擋下的傷害，一半反彈給對手（攻擊者）
            int reflect = (int) (mine.blocked * REFLECT_RATE);
            opponents.reflectReceived += reflect;
        }

        // ===== 階段 3：整理結果 =====
        for (int i = 0; i < 2; i++) {
            PlayerResult mine = result.getPlayer(i);
            mine.damageTaken += mine.reflectReceived;
        }

        return result;
    }
}
