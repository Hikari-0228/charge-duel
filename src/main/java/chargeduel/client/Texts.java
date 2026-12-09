package chargeduel.client;

import chargeduel.battle.Action;

/** 把程式裡的值轉成畫面上顯示的中文。 */
public final class Texts {

    private Texts() {
    }

    public static String action(Action action) {
        if (action == null) {
            return "未選";
        }
        switch (action) {
            case ATTACK: return "攻擊";
            case DEFEND: return "防禦";
            case HEAL: return "治療";
            default: return "?";
        }
    }
}
