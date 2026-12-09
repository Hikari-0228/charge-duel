package chargeduel.battle;

/**
 * 伺服器上的一名角色（每位玩家一個）。
 *
 * 職責：保存 HP、EP、行動等狀態，並在回合結束時「套用」BattleSystem 算好的結果。
 * Character 自己不計算傷害，傷害一律由 BattleSystem 算。
 *
 * 一回合的資料流：
 *   startRound() → setEp() / setAction() → BattleSystem.resolve() → applyResult()
 */
public class Character {

    private final String name;
    private final int maxHp;
    private final PassiveSkill passiveSkill;

    private int hp;
    private boolean alive = true;

    /** 本回合的蓄能值，蓄能結束由伺服器鎖定。 */
    private int ep;
    /** 本回合選的行動；還沒選是 null。 */
    private Action action;
    /** 上回合的行動，給「連續防禦減半」判斷用。第一回合是 null。 */
    private Action lastAction;
    /** 回合開始時的 HP，給被動技能判斷門檻用。 */
    private int roundStartHp;

    public Character(String name, int maxHp, PassiveSkill passiveSkill) {
        this.name = name;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.roundStartHp = maxHp;
        this.passiveSkill = passiveSkill;
    }

    /** 每回合開始時呼叫：記下目前 HP、清掉上回合的 EP 和行動。 */
    public void startRound() {
        roundStartHp = hp;
        ep = 0;
        action = null;
    }

    /**
     * 套用這回合的結果，順序依規格書第三章：
     *   1. 扣傷害
     *   2. HP ≤ 0 時問被動技能要不要鎖血
     *   3. 判定死亡
     *   4. 活著才治療，不超過最大 HP
     *   5. 記錄本回合行動、EP 歸零
     *
     * 套用後會把新 HP 等資訊寫回 result，之後送給 Client 顯示。
     */
    public void applyResult(PlayerResult result) {
        // 1. 扣傷害
        hp -= result.getDamageTaken();

        // 2. 致命傷：讓被動技能決定是否鎖血
        if (hp <= 0 && passiveSkill.onLethalDamage(this)) {
            hp = 1;
            result.lastStandTriggered = true;
        }

        // 3. 判定死亡（死了 HP 就顯示 0，不顯示負數）
        alive = hp > 0;
        if (!alive) {
            hp = 0;
        }

        // 4. 活著才治療
        if (alive) {
            hp = Math.min(maxHp, hp + result.getHeal());
        }

        // 5. 記錄行動、EP 歸零
        lastAction = result.getAction();
        ep = 0;

        result.hpAfter = hp;
        result.alive = alive;
    }

    // ===== getter / setter =====

    public String getName() {
        return name;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getHp() {
        return hp;
    }

    public boolean isAlive() {
        return alive;
    }

    public int getEp() {
        return ep;
    }

    public void setEp(int ep) {
        this.ep = ep;
    }

    public Action getAction() {
        return action;
    }

    public void setAction(Action action) {
        this.action = action;
    }

    public Action getLastAction() {
        return lastAction;
    }

    public int getRoundStartHp() {
        return roundStartHp;
    }

    public PassiveSkill getPassiveSkill() {
        return passiveSkill;
    }
}
