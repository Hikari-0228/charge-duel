package chargeduel.battle;

/**
 * 被動技能的共同父類別（Strategy Pattern 的「策略」介面）。
 *
 * 每個角色持有一個 PassiveSkill 物件。BattleSystem 和 Character
 * 只會在三個固定時機呼叫它，不需要知道是哪個角色：
 *   1. modifyAttack   ── 算出攻擊力 AP 之後
 *   2. modifyHeal     ── 算出治療量之後
 *   3. onLethalDamage ── 扣血後 HP ≤ 0 時
 *
 * 這裡提供「什麼都不改」的預設寫法，子類別只要覆寫自己需要的那一個方法。
 */
public abstract class PassiveSkill {

    /** 技能名稱，例如「背水一戰」，選角畫面會顯示。 */
    public abstract String getName();

    /** 技能效果說明，選角畫面會顯示在角色格子底下。 */
    public abstract String getDescription();

    /**
     * 調整攻擊力。
     * @param owner 擁有這個技能的角色（可以讀它的 HP 等資料）
     * @param attackPower 套被動前的攻擊力
     * @return 套被動後的攻擊力（預設不變）
     */
    public int modifyAttack(Character owner, int attackPower) {
        return attackPower;
    }

    /**
     * 調整治療量。
     * @param owner 擁有這個技能的角色
     * @param healAmount 套被動前的治療量
     * @return 套被動後的治療量（預設不變）
     */
    public int modifyHeal(Character owner, int healAmount) {
        return healAmount;
    }

    /**
     * 角色受到致命傷害（扣血後 HP ≤ 0）時呼叫。
     * @param owner 擁有這個技能的角色
     * @return true 代表「鎖血成功」，Character 會把 HP 設成 1；預設 false
     */
    public boolean onLethalDamage(Character owner) {
        return false;
    }
}
