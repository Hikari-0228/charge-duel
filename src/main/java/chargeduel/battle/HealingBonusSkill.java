package chargeduel.battle;

/**
 * 花巫女「若葉」的被動：生命共鳴。
 * 選 Heal 時額外回復 4。
 */
public class HealingBonusSkill extends PassiveSkill {

    public static final int BONUS = 4;

    @Override
    public String getName() {
        return "生命共鳴";
    }

    @Override
    public String getDescription() {
        return "選 Heal 時額外回復 " + BONUS;
    }

    @Override
    public int modifyHeal(Character owner, int healAmount) {
        return healAmount + BONUS;
    }
}
