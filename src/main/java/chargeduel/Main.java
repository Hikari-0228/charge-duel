package chargeduel;

import chargeduel.client.ClientMain;
import chargeduel.server.GameServer;

import java.util.Arrays;

/**
 * jar 的進入點。
 *   java -jar charge-duel.jar          → 開遊戲視窗（Client）
 *   java -jar charge-duel.jar server   → 開伺服器（預設 port 5000）
 *   java -jar charge-duel.jar server 6000
 */
public class Main {

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equalsIgnoreCase("server")) {
            GameServer.main(Arrays.copyOfRange(args, 1, args.length));
        } else {
            ClientMain.main(args);
        }
    }
}
