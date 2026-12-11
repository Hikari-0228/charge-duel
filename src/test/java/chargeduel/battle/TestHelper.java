package chargeduel.battle;

/** 測試用小工具：建立角色、把 HP 調到指定值、設定這回合的 EP 和行動。 */
class TestHelper {

    static Character hizuki() {
        return new Character("炎丸", 100, new LowHealthAttackSkill());
    }

    static Character yukirin() {
        return new Character("雪丸", 100, new LastStandSkill());
    }

    static Character wakaba() {
        return new Character("芽丸", 100, new HealingBonusSkill());
    }

    /** 沒有被動技能的普通角色，方便單純測公式。 */
    static Character plain() {
        return new Character("測試", 100, new PassiveSkill() {
            @Override public String getName() { return "無"; }
            @Override public String getDescription() { return "無"; }
        });
    }

    /** 直接扣血把 HP 調到 hp（不經過戰鬥），並開始新回合。 */
    static void setHp(Character c, int hp) {
        PlayerResult r = new PlayerResult();
        r.damageTaken = c.getHp() - hp;
        c.applyResult(r);
        c.startRound();
    }

    /** 開始新回合，設定 EP 和行動。 */
    static void prepare(Character c, int ep, Action action) {
        c.startRound();
        c.setEp(ep);
        c.setAction(action);
    }
}
