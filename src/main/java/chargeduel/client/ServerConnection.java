package chargeduel.client;

import chargeduel.net.Message;

import javax.swing.SwingUtilities;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Client 端的連線。
 *
 * 送：send() 把 Message 轉成一行 JSON 送出。
 * 收：在背景執行緒一直 readLine()，收到後丟回 Swing 的事件執行緒（EDT）交給 GameModel。
 *     這樣 GameModel 和畫面永遠只在 EDT 上被改，不用擔心多執行緒問題。
 */
public class ServerConnection {

    private static final int CONNECT_TIMEOUT_MILLIS = 3000;

    private final Socket socket = new Socket();
    private PrintWriter out;
    private volatile boolean closedByMe = false;

    /** 連線到伺服器，失敗會丟出 IOException。 */
    public void connect(String host, int port, GameModel model) throws IOException {
        socket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MILLIS);
        socket.setTcpNoDelay(true);
        out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

        Thread reader = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    Message message = Message.fromJson(line);
                    if (message != null) {
                        SwingUtilities.invokeLater(() -> model.handleServerMessage(message));
                    }
                }
            } catch (IOException e) {
                // 連線中斷
            }
            if (!closedByMe) {
                SwingUtilities.invokeLater(model::connectionLost);
            }
        }, "server-reader");
        reader.setDaemon(true);
        reader.start();
    }

    public void send(Message message) {
        if (out != null) {
            out.println(message.toJson());
        }
    }

    public void close() {
        closedByMe = true;
        try {
            socket.close();
        } catch (IOException e) {
            // 已經關了
        }
    }
}
