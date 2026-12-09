package chargeduel.battle;

/**
 * 依角色 ID 建立角色（Factory Method）。
 *
 * 其他程式只要知道 ID（例如 "hizuki"），不需要知道要配哪個被動技能類別。
 * 以後要加新角色，只改這個類別就好。
 */
public class CharacterFactory {

    public static final String HIZUKI = "hizuki";
    public static final String YUKIRIN = "yukirin";
    public static final String WAKABA = "wakaba";

    /** 選角畫面上可以選的角色，依格子順序排列。 */
    public static final String[] AVAILABLE_IDS = { HIZUKI, YUKIRIN, WAKABA };

    public static final int MAX_HP = 100;

    /**
     * 建立一個全新的角色（滿血、被動未使用）。
     * @throws IllegalArgumentException ID 不存在時
     */
    public static Character create(String id) {
        switch (id) {
            case HIZUKI:
                return new Character("緋月", MAX_HP, new LowHealthAttackSkill());
            case YUKIRIN:
                return new Character("雪凜", MAX_HP, new LastStandSkill());
            case WAKABA:
                return new Character("若葉", MAX_HP, new HealingBonusSkill());
            default:
                throw new IllegalArgumentException("沒有這個角色：" + id);
        }
    }

    /** 伺服器用來驗證 Client 送來的角色 ID。 */
    public static boolean isAvailable(String id) {
        if (id == null) {
            return false;
        }
        for (String available : AVAILABLE_IDS) {
            if (available.equals(id)) {
                return true;
            }
        }
        return false;
    }

    /** 含稱號的完整名稱，例如「劍姬 緋月」。 */
    public static String displayName(String id) {
        switch (id) {
            case HIZUKI: return "劍姬 緋月";
            case YUKIRIN: return "盾姬 雪凜";
            case WAKABA: return "花巫女 若葉";
            default: return "?";
        }
    }

    /** 角色定位：攻擊 / 防禦 / 治療。 */
    public static String role(String id) {
        switch (id) {
            case HIZUKI: return "攻擊";
            case YUKIRIN: return "防禦";
            case WAKABA: return "治療";
            default: return "?";
        }
    }
}
