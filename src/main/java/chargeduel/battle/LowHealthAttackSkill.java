package chargeduel.battle;

/**
 * 劍姬「緋月」的被動：背水一戰。
 * 回合開始時 HP ≤ 最大 HP 的 50%，這回合攻擊力 ×1.3（無條件捨去）。
 */
public class LowHealthAttackSkill extends PassiveSkill {

    @Override
    public String getName() {
        return "背水一戰";
    }

    @Override
    public String getDescription() {
        return "回合開始 HP ≤ 50% 時，攻擊 ×1.3";
    }

    @Override
    public int modifyAttack(Character owner, int attackPower) {
        // 用「回合開始的 HP」判斷，不是用當下 HP，
        // 這樣兩位玩家誰先被計算都不會影響結果。
        // 寫成 ×2 比較，避免小數誤差：HP ≤ 50% 等同 HP × 2 ≤ 最大 HP
        if (owner.getRoundStartHp() * 2 <= owner.getMaxHp()) {
            return (int) (attackPower * 1.3);
        }
        return attackPower;
    }
}
