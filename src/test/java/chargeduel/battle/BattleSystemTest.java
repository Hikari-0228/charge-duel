package chargeduel.battle;

import static chargeduel.battle.TestHelper.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** 規格書第五章的算例，每個都寫成一個測試。 */
class BattleSystemTest {

    private final BattleSystem battle = new BattleSystem();

    /** 算一回合並讓兩位角色套用結果。 */
    private RoundResult play(Character a, Character b) {
        RoundResult r = battle.resolve(a, b);
        a.applyResult(r.getPlayer(0));
        b.applyResult(r.getPlayer(1));
        return r;
    }

    @Test
    void 攻擊撞上防禦_全擋並反彈一半() {
        Character a = plain(), b = plain();
        prepare(a, 40, Action.ATTACK);
        prepare(b, 40, Action.DEFEND);
        RoundResult r = play(a, b);

        assertEquals(0, r.getPlayer(1).getDamageTaken());
        assertEquals(40, r.getPlayer(1).getBlocked());
        assertEquals(20, r.getPlayer(0).getDamageTaken());
        assertEquals(80, a.getHp());
        assertEquals(100, b.getHp());
    }

    @Test
    void 攻擊較多_穿透防禦() {
        Character a = plain(), b = plain();
        prepare(a, 45, Action.ATTACK);
        prepare(b, 38, Action.DEFEND);
        RoundResult r = play(a, b);

        assertEquals(7, r.getPlayer(1).getDamageTaken());
        assertEquals(19, r.getPlayer(0).getDamageTaken());
    }

    @Test
    void 連續防禦_DP減半() {
        Character a = plain(), b = plain();
        // 第一回合 B 防禦（A 沒攻擊）
        prepare(a, 0, Action.HEAL);
        prepare(b, 40, Action.DEFEND);
        play(a, b);
        // 第二回合 B 又防禦
        prepare(a, 40, Action.ATTACK);
        prepare(b, 40, Action.DEFEND);
        RoundResult r = play(a, b);

        assertEquals(20, r.getPlayer(1).getDefensePower());
        assertEquals(20, r.getPlayer(1).getDamageTaken());
        assertEquals(10, r.getPlayer(0).getDamageTaken());
    }

    @Test
    void 攻擊打在若葉的治療上() {
        Character a = plain(), b = wakaba();
        prepare(a, 40, Action.ATTACK);
        prepare(b, 36, Action.HEAL);
        RoundResult r = play(a, b);

        assertEquals(40, r.getPlayer(1).getDamageTaken());
        assertEquals(22, r.getPlayer(1).getHeal());   // 36 × 0.5 + 4
        assertEquals(82, b.getHp());                   // 淨損失 18
    }

    @Test
    void 背水一戰_HP45攻擊EP40得52() {
        Character a = hizuki(), b = plain();
        setHp(a, 45);
        prepare(a, 40, Action.ATTACK);
        prepare(b, 0, Action.HEAL);
        RoundResult r = play(a, b);

        assertEquals(52, r.getPlayer(0).getAttackPower());
        assertTrue(r.getPlayer(0).isAttackBoosted());
        assertEquals(48, b.getHp());
    }

    @Test
    void 雪凜被一大招打中鎖血() {
        Character a = plain(), b = yukirin();
        setHp(b, 35);
        prepare(a, 50, Action.ATTACK);
        prepare(b, 0, Action.HEAL);
        RoundResult r = play(a, b);

        assertTrue(b.isAlive());
        assertEquals(1, b.getHp());
        assertTrue(r.getPlayer(1).isLastStandTriggered());
    }

    @Test
    void 同歸於盡() {
        Character a = plain(), b = plain();
        setHp(a, 30);
        setHp(b, 30);
        prepare(a, 40, Action.ATTACK);
        prepare(b, 40, Action.ATTACK);
        play(a, b);

        assertFalse(a.isAlive());
        assertFalse(b.isAlive());
    }

    @Test
    void 沒選行動視為防禦() {
        Character a = plain(), b = plain();
        prepare(a, 30, Action.ATTACK);
        prepare(b, 30, null);
        RoundResult r = play(a, b);

        assertEquals(Action.DEFEND, r.getPlayer(1).getAction());
        assertEquals(0, r.getPlayer(1).getDamageTaken());
        assertEquals(Action.DEFEND, b.getLastAction());
    }

    @Test
    void 雙方都防禦_互不受傷() {
        Character a = plain(), b = plain();
        prepare(a, 40, Action.DEFEND);
        prepare(b, 40, Action.DEFEND);
        RoundResult r = play(a, b);

        assertEquals(0, r.getPlayer(0).getDamageTaken());
        assertEquals(0, r.getPlayer(1).getDamageTaken());
    }

    @Test
    void 交換玩家順序結果相同() {
        Character a1 = hizuki(), b1 = yukirin();
        Character a2 = hizuki(), b2 = yukirin();
        setHp(a1, 40);
        setHp(a2, 40);
        prepare(a1, 33, Action.ATTACK);
        prepare(b1, 27, Action.DEFEND);
        prepare(a2, 33, Action.ATTACK);
        prepare(b2, 27, Action.DEFEND);

        RoundResult r1 = battle.resolve(a1, b1);
        RoundResult r2 = battle.resolve(b2, a2);

        assertEquals(r1.getPlayer(0).getDamageTaken(), r2.getPlayer(1).getDamageTaken());
        assertEquals(r1.getPlayer(1).getDamageTaken(), r2.getPlayer(0).getDamageTaken());
    }

    @Test
    void resolve不會改HP() {
        Character a = plain(), b = plain();
        prepare(a, 40, Action.ATTACK);
        prepare(b, 40, Action.ATTACK);
        battle.resolve(a, b);
        assertEquals(100, a.getHp());
        assertEquals(100, b.getHp());
    }
}
