package chargeduel.battle;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CharacterFactoryTest {

    @Test
    void 三個角色配對正確的被動() {
        assertTrue(CharacterFactory.create("hizuki").getPassiveSkill() instanceof LowHealthAttackSkill);
        assertTrue(CharacterFactory.create("yukirin").getPassiveSkill() instanceof LastStandSkill);
        assertTrue(CharacterFactory.create("wakaba").getPassiveSkill() instanceof HealingBonusSkill);
    }

    @Test
    void 新角色滿血() {
        assertEquals(100, CharacterFactory.create("hizuki").getHp());
    }

    @Test
    void 每次都建立新的被動物件() {
        // 雙方選同一個角色時，最後防線的「用過了」不能共用
        Character a = CharacterFactory.create("yukirin");
        Character b = CharacterFactory.create("yukirin");
        assertNotSame(a.getPassiveSkill(), b.getPassiveSkill());
    }

    @Test
    void 驗證角色ID() {
        assertTrue(CharacterFactory.isAvailable("wakaba"));
        assertFalse(CharacterFactory.isAvailable("unknown"));
        assertFalse(CharacterFactory.isAvailable(null));
        assertThrows(IllegalArgumentException.class, () -> CharacterFactory.create("unknown"));
    }
}
