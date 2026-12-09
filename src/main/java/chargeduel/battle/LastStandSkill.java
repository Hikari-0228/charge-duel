package chargeduel.battle;

/**
 * 盾姬「雪凜」的被動：最後防線。
 * 每場一次，受到致命傷害時改為剩 1 HP。
 * 但回合開始時 HP 必須 ≥ 最大 HP 的 30% 才會觸發
 * （保護「被一大招秒殺」，而不是殘血對拚）。
 */
public class LastStandSkill extends PassiveSkill {

    /** 這場是否已經用過。每個角色有自己的技能物件，所以不會互相影響。 */
    private boolean used = false;

    @Override
    public String getName() {
        return "最後防線";
    }

    @Override
    public String getDescription() {
        return "每場一次，受到致命傷時改為 HP 1（回合開始 HP ≥ 30% 才觸發）";
    }

    @Override
    public boolean onLethalDamage(Character owner) {
        if (used) {
            return false;
        }
        // HP ≥ 30% 寫成 HP × 10 ≥ 最大 HP × 3，避免小數
        if (owner.getRoundStartHp() * 10 < owner.getMaxHp() * 3) {
            return false;
        }
        used = true;
        return true;
    }

    public boolean isUsed() {
        return used;
    }
}
