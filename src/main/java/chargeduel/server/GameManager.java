package chargeduel.server;

import chargeduel.battle.BattleSystem;
import chargeduel.battle.Character;
import chargeduel.battle.CharacterFactory;
import chargeduel.net.Message;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * 一場對戰的管理者（一個房間、兩位玩家）。
 *
 * 職責：保存兩位玩家的連線、名字、角色、回合數，以及「目前狀態」。
 * 收到的訊息和計時器到期都轉交給目前狀態處理（State Pattern）。
 *
 * 執行緒注意：兩位玩家各有一條讀取執行緒，計時器又是另一條執行緒，
 * 所以會改動資料的方法都加上 synchronized，同一時間只有一條執行緒能進來。
 */
public class GameManager {

    // ===== 規則常數（規格書第二章）=====
    public static final int SELECT_SECONDS = 300;  // 5 分鐘，方便 demo 時講解
    /** 每回合開始前的倒數秒數。 */
    public static final int ROUND_COUNTDOWN_SECONDS = 3;
    public static final int CHARGE_SECONDS = 5;
    public static final int ACTION_SECONDS = 5;
    public static final int MAX_ROUNDS = 10;
    public static final int MAX_CLICKS_PER_SECOND = 15;
    /** 網路有延遲，計時多等一下，避免最後一下點擊被吃掉。 */
    public static final int GRACE_MILLIS = 300;
    /** 公布結果後等多久進下一回合（讓 Client 播動畫）。 */
    public static final int RESULT_DELAY_MILLIS = 4500;
    /** 選好角色後最多等 READY 多久。 */
    public static final int READY_TIMEOUT_MILLIS = 10000;

    private final PlayerConnection[] players;
    private final String[] names = { "玩家1", "玩家2" };
    private final String[] characterIds = new String[2];
    private final Character[] characters = new Character[2];
    private final BattleSystem battleSystem = new BattleSystem();
    private int round = 0;

    private GameState state;

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private ScheduledFuture<?> pendingTimer;

    public GameManager(PlayerConnection player1, PlayerConnection player2) {
        this.players = new PlayerConnection[] { player1, player2 };
    }

    /** 開始這一場：進入等待狀態。 */
    public synchronized void start() {
        changeState(new WaitingState());
    }

    // ===== 狀態切換與事件轉交 =====

    /** 切換到下一個狀態。舊狀態的計時器會先取消。 */
    public synchronized void changeState(GameState next) {
        cancelTimer();
        state = next;
        next.enter(this);
    }

    /** ClientHandler 收到訊息時呼叫。 */
    public synchronized void handleMessage(int player, Message message) {
        if (state != null) {
            state.handleMessage(this, player, message);
        }
    }

    /** 玩家斷線：對手直接獲勝（規格書：不做重連）。 */
    public synchronized void onDisconnect(int player) {
        if (state instanceof GameOverState) {
            return;
        }
        changeState(new GameOverState(1 - player, "對手斷線"));
    }

    /** 讓目前狀態處理「時間到」。測試裡也直接呼叫它來模擬時間經過。 */
    synchronized void timeout() {
        if (state != null) {
            state.onTimeout(this);
        }
    }

    // ===== 計時 =====

    /** 幾毫秒後呼叫目前狀態的 onTimeout()。同時只會有一個計時器。 */
    protected synchronized void startTimer(long millis) {
        cancelTimer();
        final GameState expected = state;
        pendingTimer = scheduler.schedule(() -> {
            synchronized (GameManager.this) {
                // 若狀態已經換掉（例如雙方提早選完），這個舊計時器就作廢
                if (state == expected) {
                    timeout();
                }
            }
        }, millis, TimeUnit.MILLISECONDS);
    }

    protected synchronized void cancelTimer() {
        if (pendingTimer != null) {
            pendingTimer.cancel(false);
            pendingTimer = null;
        }
    }

    /** 目前時間（毫秒）。獨立成方法，測試時可以覆寫成假時間。 */
    protected long now() {
        return System.currentTimeMillis();
    }

    /**
     * 遊戲結束：停止計時器。
     * 連線不在這裡關：Client 收到 GAME_OVER 後會自己斷線，
     * 這樣可以確定最後一筆訊息有送到。
     */
    void shutdown() {
        cancelTimer();
        scheduler.shutdown();
    }

    // ===== 給各個狀態用的工具 =====

    public void send(int player, Message message) {
        players[player].send(message);
    }

    public void broadcast(Message message) {
        players[0].send(message);
        players[1].send(message);
    }

    /** 選角完成：用 Factory 建立雙方角色。 */
    void setupCharacters(String id0, String id1) {
        characterIds[0] = id0;
        characterIds[1] = id1;
        characters[0] = CharacterFactory.create(id0);
        characters[1] = CharacterFactory.create(id1);
    }

    /** 進入下一回合：回合數 +1，雙方角色記下回合開始 HP。 */
    void nextRound() {
        round++;
        characters[0].startRound();
        characters[1].startRound();
    }

    public void setName(int player, String name) {
        names[player] = name;
    }

    public String getName(int player) {
        return names[player];
    }

    public String getCharacterId(int player) {
        return characterIds[player];
    }

    public Character getCharacter(int player) {
        return characters[player];
    }

    public BattleSystem getBattleSystem() {
        return battleSystem;
    }

    public int getRound() {
        return round;
    }

    public synchronized GameState getState() {
        return state;
    }
}
