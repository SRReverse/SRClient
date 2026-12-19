package mobi.square.common.net.connector;

/* JADX INFO: loaded from: classes2.dex */
public abstract class ConnectorListener implements IConnectorListener {
    @Override // mobi.square.common.net.connector.IConnectorListener
    public abstract void onError(Exception exc);

    @Override // mobi.square.common.net.connector.IConnectorListener
    public void handleState(boolean isConnected) {
    }

    @Override // mobi.square.common.net.connector.IConnectorListener
    public void onConnecting() {
    }

    @Override // mobi.square.common.net.connector.IConnectorListener
    public void onConnected() {
    }

    @Override // mobi.square.common.net.connector.IConnectorListener
    public void onDisconnected() {
    }
}
