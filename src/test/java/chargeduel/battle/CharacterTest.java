package chargeduel.battle;

import static chargeduel.battle.TestHelper.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CharacterTest {

    private PlayerResult result(Action action, int damage, int heal) {
        PlayerResult r = new PlayerResult();
        r.action = action;
        r.damageTaken = damage;
        r.heal = heal;
        return r;
    }

    @Test
    void 新角色滿血且活著() {
        Character c = plain();
        assertEquals(100, c.getHp());
        assertTrue(c.isAlive());
        assertNull(c.getLastAction());
    }

    @Test
    void 先扣血再治療() {
        Character c = plain();
        c.applyResult(result(Action.HEAL, 30, 10));
        assertEquals(80, c.getHp());
    }

    @Test
    void 治療不超過最大HP() {
        Character c = plain();
        setHp(c, 95);
        c.applyResult(result(Action.HEAL, 0, 20));
        assertEquals(100, c.getHp());
    }

    @Test
    void 同回合受到致命傷不能靠治療復活() {
        Character c = plain();
        setHp(c, 10);
        c.applyResult(result(Action.HEAL, 15, 50));
        assertFalse(c.isAlive());
        assertEquals(0, c.getHp());
    }

    @Test
    void 套用結果後記錄行動並清空EP() {
        Character c = plain();
        c.setEp(40);
        PlayerResult r = result(Action.DEFEND, 0, 0);
        c.applyResult(r);
        assertEquals(Action.DEFEND, c.getLastAction());
        assertEquals(0, c.getEp());
        assertEquals(100, r.getHpAfter());
        assertTrue(r.isAlive());
    }

    @Test
    void startRound記下回合開始HP() {
        Character c = plain();
        setHp(c, 60);
        assertEquals(60, c.getRoundStartHp());
        assertNull(c.getAction());
    }
}
