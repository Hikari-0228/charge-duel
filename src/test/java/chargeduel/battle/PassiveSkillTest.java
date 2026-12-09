package chargeduel.battle;

import static chargeduel.battle.TestHelper.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PassiveSkillTest {

    // ===== 背水一戰 =====

    @Test
    void 背水一戰_HP剛好50觸發() {
        Character c = hizuki();
        setHp(c, 50);
        assertEquals(52, c.getPassiveSkill().modifyAttack(c, 40));
    }

    @Test
    void 背水一戰_HP51不觸發() {
        Character c = hizuki();
        setHp(c, 51);
        assertEquals(40, c.getPassiveSkill().modifyAttack(c, 40));
    }

    @Test
    void 背水一戰_無條件捨去() {
        Character c = hizuki();
        setHp(c, 30);
        assertEquals(14, c.getPassiveSkill().modifyAttack(c, 11)); // 11 × 1.3 = 14.3
    }

    // ===== 最後防線 =====

    private PlayerResult damage(int amount, int heal) {
        PlayerResult r = new PlayerResult();
        r.action = Action.DEFEND;
        r.damageTaken = amount;
        r.heal = heal;
        return r;
    }

    @Test
    void 最後防線_回合開始HP35受50傷剩1() {
        // 規格書第五章算例
        Character c = yukirin();
        setHp(c, 35);
        PlayerResult r = damage(50, 0);
        c.applyResult(r);
        assertTrue(c.isAlive());
        assertEquals(1, c.getHp());
        assertTrue(r.isLastStandTriggered());
    }

    @Test
    void 最後防線_回合開始HP25直接死亡() {
        Character c = yukirin();
        setHp(c, 25);
        PlayerResult r = damage(50, 0);
        c.applyResult(r);
        assertFalse(c.isAlive());
        assertFalse(r.isLastStandTriggered());
    }

    @Test
    void 最後防線_HP剛好30觸發() {
        Character c = yukirin();
        setHp(c, 30);
        c.applyResult(damage(99, 0));
        assertTrue(c.isAlive());
    }

    @Test
    void 最後防線_每場只能用一次() {
        Character c = yukirin();
        c.startRound();
        c.applyResult(damage(150, 0));   // 第一次：鎖血
        assertEquals(1, c.getHp());

        LastStandSkill skill = (LastStandSkill) c.getPassiveSkill();
        assertTrue(skill.isUsed());
        assertFalse(skill.onLethalDamage(c));
    }

    @Test
    void 最後防線_已用過後再受致命傷會死() {
        Character c = yukirin();
        c.startRound();
        c.applyResult(damage(150, 0));   // 用掉
        // 把 HP 回到 80（用治療），再受一次致命傷
        c.applyResult(damage(0, 79));
        c.startRound();
        assertEquals(80, c.getRoundStartHp());
        c.applyResult(damage(200, 0));
        assertFalse(c.isAlive());
    }

    @Test
    void 最後防線_鎖血當回合治療照常生效() {
        Character c = yukirin();
        c.startRound();
        c.applyResult(damage(150, 10));
        assertEquals(11, c.getHp());
    }

    // ===== 生命共鳴 =====

    @Test
    void 生命共鳴_治療加4() {
        Character c = wakaba();
        assertEquals(22, c.getPassiveSkill().modifyHeal(c, 18));
    }

    @Test
    void 其他角色的被動不影響治療和攻擊() {
        Character h = hizuki();
        Character y = yukirin();
        assertEquals(18, h.getPassiveSkill().modifyHeal(h, 18));
        assertEquals(40, y.getPassiveSkill().modifyAttack(y, 40));
    }
}
