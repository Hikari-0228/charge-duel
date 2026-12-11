package chargeduel.server;

import static org.junit.jupiter.api.Assertions.*;

import chargeduel.battle.Action;
import chargeduel.net.Message;
import chargeduel.net.MessageType;
import chargeduel.net.Phase;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * 不開網路、不等真的時間，用假的玩家跑完整個流程（規格書第九章第 3 步）。
 */
class GameManagerTest {

    /** 假的玩家連線：把伺服器送來的訊息存起來。 */
    static class FakePlayer implements PlayerConnection {
        final List<Message> received = new ArrayList<>();

        @Override
        public void send(Message message) {
            // 先轉成 JSON 再轉回來，順便測試訊息可以正確序列化
            received.add(Message.fromJson(message.toJson()));
        }

        Message last() {
            return received.get(received.size() - 1);
        }

        Message lastOfType(MessageType type) {
            for (int i = received.size() - 1; i >= 0; i--) {
                if (received.get(i).type == type) {
                    return received.get(i);
                }
            }
            return null;
        }
    }

    /** 不啟動真的計時器、時間由測試控制的 GameManager。 */
    static class TestGameManager extends GameManager {
        long fakeNow = 0;
        long lastTimerMillis = -1;

        TestGameManager(PlayerConnection p1, PlayerConnection p2) {
            super(p1, p2);
        }

        @Override
        protected synchronized void startTimer(long millis) {
            lastTimerMillis = millis;
        }

        @Override
        protected long now() {
            return fakeNow;
        }
    }

    private FakePlayer p1;
    private FakePlayer p2;
    private TestGameManager game;

    @BeforeEach
    void setUp() {
        p1 = new FakePlayer();
        p2 = new FakePlayer();
        game = new TestGameManager(p1, p2);
        game.start();
    }

    private void joinAndSelect(String id1, String id2) {
        game.handleMessage(0, Message.joinRoom("小明"));
        game.handleMessage(1, Message.joinRoom("小華"));
        game.handleMessage(0, Message.selectCharacter(id1));
        game.handleMessage(1, Message.selectCharacter(id2));
        game.handleMessage(0, Message.ready());
        game.handleMessage(1, Message.ready());
        assertTrue(game.getState() instanceof RoundStartState);
        game.timeout();                       // 回合前倒數結束
    }

    private void click(int player, int times) {
        for (int i = 0; i < times; i++) {
            game.handleMessage(player, Message.chargeClick());
        }
    }

    /** 跑一回合：蓄能 → 鎖定 → 選行動 → 結算 → 等動畫。 */
    private void playRound(int clicks1, Action a1, int clicks2, Action a2) {
        assertTrue(game.getState() instanceof ChargingState);
        click(0, clicks1);
        click(1, clicks2);
        game.timeout();                       // 蓄能時間到
        assertTrue(game.getState() instanceof ActionSelectionState);
        if (a1 != null) game.handleMessage(0, Message.submitAction(a1));
        if (a2 != null) game.handleMessage(1, Message.submitAction(a2));
        if (game.getState() instanceof ActionSelectionState) {
            game.timeout();                   // 有人沒選，等到時間到
        }
        assertTrue(game.getState() instanceof ResolvingState);
        game.timeout();                       // 動畫時間到
        if (game.getState() instanceof RoundStartState) {
            game.timeout();                   // 下一回合的倒數結束
        }
    }

    @Test
    void 雙方加入後進入選角() {
        assertTrue(game.getState() instanceof WaitingState);
        game.handleMessage(0, Message.joinRoom("小明"));
        assertTrue(game.getState() instanceof WaitingState);
        game.handleMessage(1, Message.joinRoom("小華"));
        assertTrue(game.getState() instanceof CharacterSelectState);
        assertEquals(Phase.SELECT, p1.last().phase);
    }

    @Test
    void 選角後送出MATCH_START() {
        game.handleMessage(0, Message.joinRoom("小明"));
        game.handleMessage(1, Message.joinRoom("小華"));
        game.handleMessage(0, Message.selectCharacter("hizuki"));
        game.handleMessage(1, Message.selectCharacter("hizuki"));   // 可以選同一個

        Message m = p2.lastOfType(MessageType.MATCH_START);
        assertEquals(1, m.playerIndex);
        assertEquals("hizuki", m.characterId);
        assertEquals("小明", m.opponentName);
    }

    @Test
    void 不能選不存在的角色() {
        game.handleMessage(0, Message.joinRoom("小明"));
        game.handleMessage(1, Message.joinRoom("小華"));
        game.handleMessage(0, Message.selectCharacter("unknown"));
        assertEquals(MessageType.ERROR, p1.last().type);
    }

    @Test
    void 選角逾時隨機選() {
        game.handleMessage(0, Message.joinRoom("小明"));
        game.handleMessage(1, Message.joinRoom("小華"));
        game.handleMessage(0, Message.selectCharacter("wakaba"));
        game.timeout();
        assertNotNull(game.getCharacter(1));
        assertNotNull(p2.lastOfType(MessageType.MATCH_START).characterId);
    }

    @Test
    void 回合前倒數時點擊不算() {
        game.handleMessage(0, Message.joinRoom("小明"));
        game.handleMessage(1, Message.joinRoom("小華"));
        game.handleMessage(0, Message.selectCharacter("hizuki"));
        game.handleMessage(1, Message.selectCharacter("yukirin"));
        game.handleMessage(0, Message.ready());
        game.handleMessage(1, Message.ready());
        assertEquals(Phase.COUNTDOWN, p1.last().phase);
        assertEquals(1, p1.last().round);
        click(0, 10);
        assertNull(p1.lastOfType(MessageType.EP_UPDATE));
        game.timeout();
        assertTrue(game.getState() instanceof ChargingState);
        assertEquals(Phase.CHARGE, p1.last().phase);
    }

    @Test
    void 每秒最多15下() {
        joinAndSelect("hizuki", "yukirin");
        click(0, 20);                 // 第 0 秒點 20 下，只算 15
        game.fakeNow = 1000;
        click(0, 3);                  // 第 1 秒點 3 下
        assertEquals(18, p1.lastOfType(MessageType.EP_UPDATE).ep);
        game.timeout();
        assertEquals(18, game.getCharacter(0).getEp());
    }

    @Test
    void 對手看不到我的EP() {
        joinAndSelect("hizuki", "yukirin");
        click(0, 5);
        assertNull(p2.lastOfType(MessageType.EP_UPDATE));
    }

    @Test
    void 一回合攻擊對防禦() {
        joinAndSelect("hizuki", "yukirin");
        click(0, 10);
        click(1, 10);
        game.timeout();
        game.handleMessage(0, Message.submitAction(Action.ATTACK));
        game.handleMessage(1, Message.submitAction(Action.DEFEND));

        Message m = p1.lastOfType(MessageType.ROUND_RESULT);
        assertEquals(1, m.round);
        assertEquals(95, m.result.getPlayer(0).getHpAfter());  // 被反彈 5
        assertEquals(100, m.result.getPlayer(1).getHpAfter());
    }

    @Test
    void 逾時沒選行動自動防禦() {
        joinAndSelect("hizuki", "yukirin");
        click(0, 10);
        click(1, 10);
        game.timeout();
        game.handleMessage(0, Message.submitAction(Action.ATTACK));
        game.timeout();
        Message m = p1.lastOfType(MessageType.ROUND_RESULT);
        assertEquals(Action.DEFEND, m.result.getPlayer(1).getAction());
    }

    @Test
    void 行動選了就不能改() {
        joinAndSelect("hizuki", "yukirin");
        game.timeout();
        game.handleMessage(0, Message.submitAction(Action.HEAL));
        game.handleMessage(0, Message.submitAction(Action.ATTACK));
        assertEquals(Action.HEAL, game.getCharacter(0).getAction());
    }

    @Test
    void 擊倒對手獲勝() {
        joinAndSelect("hizuki", "wakaba");
        // 玩家 1 每回合點 15 下攻擊，玩家 2 只點 1 下治療
        for (int i = 0; i < 10 && !(game.getState() instanceof GameOverState); i++) {
            playRound(15, Action.ATTACK, 1, Action.HEAL);
        }
        Message over = p1.lastOfType(MessageType.GAME_OVER);
        assertNotNull(over);
        assertEquals(0, over.winner);
        assertEquals("HP 歸零", over.text);
    }

    @Test
    void 十回合後比HP() {
        joinAndSelect("hizuki", "yukirin");
        for (int i = 0; i < 10; i++) {
            playRound(1, Action.ATTACK, 1, Action.HEAL);   // 每回合 A 打 1、B 回 0
        }
        Message over = p1.lastOfType(MessageType.GAME_OVER);
        assertEquals(0, over.winner);
        assertEquals(10, game.getRound());
    }

    @Test
    void 雙方都不動十回合平手() {
        joinAndSelect("hizuki", "yukirin");
        for (int i = 0; i < 10; i++) {
            playRound(0, null, 0, null);
        }
        assertEquals(GameOverState.DRAW, p1.lastOfType(MessageType.GAME_OVER).winner);
    }

    @Test
    void 斷線對手獲勝() {
        joinAndSelect("hizuki", "yukirin");
        game.onDisconnect(1);
        Message over = p1.lastOfType(MessageType.GAME_OVER);
        assertEquals(0, over.winner);
        assertEquals("對手斷線", over.text);
    }

    @Test
    void 結束後斷線不會再送訊息() {
        joinAndSelect("hizuki", "yukirin");
        game.onDisconnect(1);
        int count = p1.received.size();
        game.onDisconnect(0);
        assertEquals(count, p1.received.size());
    }
}
