package chargeduel.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * 伺服器主程式：每連進兩位玩家就配成一場，交給一個新的 GameManager。
 * 所以同一台伺服器可以同時跑很多場。
 */
public class GameServer {

    public static final int DEFAULT_PORT = 5000;

    public static void main(String[] args) throws IOException {
        int port = (args.length > 0) ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        new GameServer().run(port);
    }

    public void run(int port) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Charge//Duel 伺服器啟動，port " + port);
            int matchCount = 0;
            while (true) {
                ClientHandler first = accept(serverSocket);
                System.out.println("玩家 1 已連線，等待玩家 2...");
                ClientHandler second = accept(serverSocket);
                System.out.println("玩家 2 已連線，開始第 " + (++matchCount) + " 場");

                GameManager game = new GameManager(first, second);
                first.attach(game, 0);
                second.attach(game, 1);
                game.start();
                new Thread(first, "match" + matchCount + "-p1").start();
                new Thread(second, "match" + matchCount + "-p2").start();
            }
        }
    }

    private ClientHandler accept(ServerSocket serverSocket) throws IOException {
        Socket socket = serverSocket.accept();
        socket.setTcpNoDelay(true); // 點擊訊息很小，不要等湊滿再送
        return new ClientHandler(socket);
    }
}
