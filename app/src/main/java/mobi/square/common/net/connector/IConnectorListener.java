package mobi.square.common.net.connector;

/* JADX INFO: loaded from: classes2.dex */
public interface IConnectorListener {
    void handleState(boolean z);

    void onConnected();

    void onConnecting();

    void onDisconnected();

    void onError(Exception exc);
}
