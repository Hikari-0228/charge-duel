package chargeduel.client;

import chargeduel.net.Message;
import chargeduel.server.GameServer;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.io.IOException;

/**
 * Client 的主視窗：一個 JFrame 放五個畫面，用 CardLayout 切換。
 *
 * 它也是一個 GameModelListener，負責「什麼事件要切到哪個畫面」；
 * 各畫面自己的內容則由各畫面自己監聽 GameModel 更新。
 * 畫面要送訊息給伺服器時，呼叫這裡的 send()。
 */
public class MainFrame extends JFrame implements GameModelListener {

    static final String START = "start";
    static final String WAITING = "waiting";
    static final String SELECT = "select";
    static final String BATTLE = "battle";
    static final String RESULT = "result";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final GameModel model = new GameModel();
    private ServerConnection connection;

    private final StartPanel startPanel;
    private final WaitingPanel waitingPanel;

    public MainFrame() {
        super("Charge//Duel");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // 先註冊自己（切畫面），再讓各畫面註冊
        model.addListener(this);
        startPanel = new StartPanel(this);
        waitingPanel = new WaitingPanel();
        CharacterSelectPanel selectPanel = new CharacterSelectPanel(this, model);
        BattlePanel battlePanel = new BattlePanel(this, model);
        ResultPanel resultPanel = new ResultPanel(this, model);

        cards.add(startPanel, START);
        cards.add(waitingPanel, WAITING);
        cards.add(selectPanel, SELECT);
        cards.add(battlePanel, BATTLE);
        cards.add(resultPanel, RESULT);
        cards.setPreferredSize(new Dimension(1024, 720));

        setContentPane(cards);
        pack();
        // 視窗再小，戰鬥畫面的按鈕和角色就放不下了
        setMinimumSize(new Dimension(900, 640));
        setLocationRelativeTo(null);
        showCard(START);
    }

    void showCard(String name) {
        cardLayout.show(cards, name);
    }

    void showWaiting(String text) {
        waitingPanel.setMessage(text);
        showCard(WAITING);
    }

    /**
     * 連線到伺服器。連線可能要等幾秒，所以放到背景執行緒，畫面才不會卡住。
     * @param address 例如 "127.0.0.1" 或 "192.168.1.5:5000"
     */
    void connect(String playerName, String address) {
        String host = address.trim();
        int port = GameServer.DEFAULT_PORT;
        int colon = host.lastIndexOf(':');
        if (colon > 0) {
            try {
                port = Integer.parseInt(host.substring(colon + 1));
                host = host.substring(0, colon);
            } catch (NumberFormatException e) {
                startPanel.showError("Port 格式錯誤");
                return;
            }
        }
        final String finalHost = host.isEmpty() ? "127.0.0.1" : host;
        final int finalPort = port;
        startPanel.setBusy(true);

        new Thread(() -> {
            ServerConnection conn = new ServerConnection();
            try {
                conn.connect(finalHost, finalPort, model);
                SwingUtilities.invokeLater(() -> {
                    connection = conn;
                    startPanel.setBusy(false);
                    model.connected();
                    send(Message.joinRoom(playerName));
                });
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> {
                    startPanel.setBusy(false);
                    startPanel.showError("連不上伺服器 " + finalHost + ":" + finalPort);
                });
            }
        }, "connect").start();
    }

    void send(Message message) {
        if (connection != null) {
            connection.send(message);
        }
    }

    void backToStart() {
        closeConnection();
        showCard(START);
    }

    private void closeConnection() {
        if (connection != null) {
            connection.close();
            connection = null;
        }
    }

    @Override
    public void onModelChanged(GameModel model, ModelEvent event) {
        switch (event) {
            case CONNECTED:
                showWaiting("已連上伺服器，等待對手加入…");
                break;
            case SELECT_STARTED:
                showCard(SELECT);
                break;
            case MATCH_STARTED:
                showCard(BATTLE);
                break;
            case GAME_OVER:
                closeConnection();
                showCard(RESULT);
                break;
            case DISCONNECTED:
                closeConnection();
                startPanel.showError(model.getErrorText());
                showCard(START);
                break;
            case ERROR:
                System.err.println("伺服器錯誤：" + model.getErrorText());
                break;
            default:
                break;
        }
    }
}
