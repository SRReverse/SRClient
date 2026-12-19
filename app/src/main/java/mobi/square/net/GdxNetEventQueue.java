package mobi.square.net;

import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Queue;
import mobi.square.common.net.Pack;

/* JADX INFO: loaded from: classes2.dex */
public class GdxNetEventQueue implements Disposable, IGdxConnectionListener {
    private final Queue<GdxNetEvent> queue = new Queue<>();

    public boolean hasNext() {
        return this.queue.size > 0;
    }

    public void handleNext(IGdxConnectionListener handler) {
        if (!hasNext()) {
            throw new IllegalStateException("queue is empty");
        }
        GdxNetEvent event = this.queue.removeFirst();
        switch (event.type) {
            case ON_CONNECTED:
                handler.onConnected();
                return;
            case ON_DATA:
                handler.onReceive(event.pack);
                if (event.pack != null) {
                    event.pack.release();
                    return;
                }
                return;
            case ON_DISCONNECTED:
                handler.onDisconnected();
                return;
            case ON_ERROR:
                handler.onError(event.exception);
                return;
            default:
                return;
        }
    }

    public void handleAll(IGdxConnectionListener handler) {
        while (hasNext()) {
            handleNext(handler);
        }
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        int size = this.queue.size;
        for (int i = 0; i < size; i++) {
            GdxNetEvent event = this.queue.get(i);
            if (event.type == GdxNetEventType.ON_DATA && event.pack != null) {
                event.pack.release();
            }
        }
        this.queue.clear();
    }

    @Override // mobi.square.net.IGdxConnectionListener
    public void onConnected() {
        GdxNetEvent event = new GdxNetEvent();
        event.type = GdxNetEventType.ON_CONNECTED;
        this.queue.addLast(event);
    }

    @Override // mobi.square.net.IGdxConnectionListener
    public void onReceive(Pack pack) {
        GdxNetEvent event = new GdxNetEvent();
        event.type = GdxNetEventType.ON_DATA;
        event.pack = pack;
        if (pack != null) {
            pack.retain();
        }
        this.queue.addLast(event);
    }

    @Override // mobi.square.net.IGdxConnectionListener
    public void onError(Exception e) {
        GdxNetEvent event = new GdxNetEvent();
        event.type = GdxNetEventType.ON_ERROR;
        event.exception = e;
        this.queue.addLast(event);
    }

    @Override // mobi.square.net.IGdxConnectionListener
    public void onDisconnected() {
        GdxNetEvent event = new GdxNetEvent();
        event.type = GdxNetEventType.ON_DISCONNECTED;
        this.queue.addLast(event);
    }
}
