package chargeduel.server;

import chargeduel.net.Message;

/**
 * GameManager 對「一位玩家」說話的方式。
 *
 * 真正連線時是 ClientHandler（透過 Socket 送出）；
 * 測試時可以換成假的實作，把收到的訊息存進 List 檢查，完全不用開網路。
 */
public interface PlayerConnection {

    void send(Message message);
}
