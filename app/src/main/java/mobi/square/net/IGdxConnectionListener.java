package mobi.square.net;

import mobi.square.common.net.Pack;

/* JADX INFO: loaded from: classes2.dex */
public interface IGdxConnectionListener {
    void onConnected();

    void onDisconnected();

    void onError(Exception exc);

    void onReceive(Pack pack);
}
