package chargeduel.client;

/**
 * 想知道 GameModel 變化的畫面要實作這個介面（Observer Pattern 的「觀察者」）。
 */
public interface GameModelListener {

    /**
     * GameModel 的資料改變了。需要什麼資料就自己向 model 拿。
     * 一定在 Swing 的事件執行緒（EDT）上呼叫，可以直接改畫面元件。
     */
    void onModelChanged(GameModel model, ModelEvent event);
}
