package chargeduel.battle;

/**
 * 一位玩家在一回合裡的結算資料。
 *
 * 前半部（action ~ heal）由 BattleSystem 填入；
 * 後半部（lastStandTriggered、hpAfter、alive）由 Character.applyResult() 填入。
 *
 * 欄位不加 public / private（同一個 package 才能改），
 * 外面的程式只能用 getter 讀，避免畫面端不小心改到結果。
 */
public class PlayerResult {

    // ---- BattleSystem 填 ----
    Action action;
    int ep;
    /** 攻擊力 AP（沒攻擊就是 0），已套被動。 */
    int attackPower;
    /** 防禦值 DP（沒防禦就是 0），已套連續防禦減半。 */
    int defensePower;
    /** 對手打過來的原始傷害。 */
    int incomingDamage;
    /** 實際擋下的傷害 = min(incomingDamage, DP)。 */
    int blocked;
    /** 被對手防禦反彈回來的傷害。 */
    int reflectReceived;
    /** 本回合最終受到的傷害 = 穿透傷害 + 被反彈的傷害。 */
    int damageTaken;
    /** 本回合治療量，已套被動。 */
    int heal;
    /** 背水一戰這回合有沒有生效。 */
    boolean attackBoosted;

    // ---- Character.applyResult() 填 ----
    boolean lastStandTriggered;
    int hpAfter;
    boolean alive;

    public Action getAction() { return action; }
    public int getEp() { return ep; }
    public int getAttackPower() { return attackPower; }
    public int getDefensePower() { return defensePower; }
    public int getIncomingDamage() { return incomingDamage; }
    public int getBlocked() { return blocked; }
    public int getReflectReceived() { return reflectReceived; }
    public int getDamageTaken() { return damageTaken; }
    public int getHeal() { return heal; }
    public boolean isAttackBoosted() { return attackBoosted; }
    public boolean isLastStandTriggered() { return lastStandTriggered; }
    public int getHpAfter() { return hpAfter; }
    public boolean isAlive() { return alive; }
}
