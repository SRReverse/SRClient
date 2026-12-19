package mobi.sr.game.world;

/* JADX INFO: loaded from: classes3.dex */
public interface WorldHandler {
    void create(WorldWorker worldWorker);

    void destroy();

    void onDataReceived(Object obj);

    boolean update(float f);
}
