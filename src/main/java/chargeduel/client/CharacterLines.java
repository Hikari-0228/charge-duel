package chargeduel.client;

import chargeduel.battle.CharacterFactory;

/** 選角時點角色會說的台詞。每點一次換下一句。 */
public final class CharacterLines {

    private static final String[] HIZUKI = {
        "燃起來了！這把劍可是比我還大喔！",
        "血越少，火越旺——這就是背水一戰！",
        "先下手為強，衝啊！",
    };

    private static final String[] YUKIRIN = {
        "有我在，誰都別想過去。",
        "這頂皇冠，是盾衛的榮耀。",
        "想一擊打倒我？再練練吧！",
    };

    private static final String[] WAKABA = {
        "嫩芽冒出來了～大家要健健康康喔！",
        "受傷了嗎？交給我來治療～",
        "慢慢長大的，才是最強的！",
    };

    private CharacterLines() {
    }

    /** 第 index 句台詞（超過就從頭循環）。 */
    public static String get(String characterId, int index) {
        String[] lines;
        switch (characterId) {
            case CharacterFactory.YUKIRIN: lines = YUKIRIN; break;
            case CharacterFactory.WAKABA: lines = WAKABA; break;
            default: lines = HIZUKI; break;
        }
        return lines[index % lines.length];
    }
}
