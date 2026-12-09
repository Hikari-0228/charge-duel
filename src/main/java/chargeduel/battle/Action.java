package chargeduel.battle;

/**
 * 玩家每回合可以選的三種行動。
 * 用 enum 而不是字串，打錯字時編譯器會直接報錯。
 */
public enum Action {
    ATTACK,
    DEFEND,
    HEAL
}
