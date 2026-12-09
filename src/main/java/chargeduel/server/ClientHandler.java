package chargeduel.server;

import chargeduel.net.Message;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * 伺服器端的一條玩家連線。
 *
 * 在自己的執行緒裡一直 readLine()，每讀到一行 JSON 就轉成 Message 交給 GameManager。
 * 讀到結尾（對方關掉）或出錯，就通知 GameManager 這位玩家斷線。
 */
public class ClientHandler implements PlayerConnection, Runnable {

    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;
    private GameManager game;
    private int playerIndex;

    public ClientHandler(Socket socket) throws IOException {
        this.socket = socket;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
    }

    /** 配對完成後設定：屬於哪一場、是幾號玩家。 */
    public void attach(GameManager game, int playerIndex) {
        this.game = game;
        this.playerIndex = playerIndex;
    }

    @Override
    public void run() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                Message message = Message.fromJson(line);
                if (message == null) {
                    send(Message.error("看不懂的訊息"));
                    continue;
                }
                game.handleMessage(playerIndex, message);
            }
        } catch (IOException e) {
            // 連線中斷，往下走到斷線處理
        }
        game.onDisconnect(playerIndex);
        close();
    }

    @Override
    public synchronized void send(Message message) {
        out.println(message.toJson());
    }

    public void close() {
        try {
            socket.close();
        } catch (IOException e) {
            // 已經關了，不用處理
        }
    }
}
