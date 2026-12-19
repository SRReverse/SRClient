package mobi.sr.game.lobby;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.ArrayList;
import java.util.List;
import mobi.square.common.net.IDataListener;
import mobi.square.common.net.Pack;
import mobi.square.common.net.connector.Connector;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.lobby.Endpoint;
import mobi.sr.logic.race.net.CarNetEvent;

/* JADX INFO: loaded from: classes3.dex */
public class ConnectorEndpoint implements Endpoint, IDataListener {
    private Connector connector;
    List<Endpoint.CarNetEventListener> listeners = new ArrayList();

    public ConnectorEndpoint(Connector connector) {
        this.connector = connector;
        this.connector.addListener(this);
    }

    @Override // mobi.sr.lobby.Endpoint
    public void send(CarNetEvent event) {
        Pack pack = Pack.newInstance(Methods.sendCarEvent.getId());
        pack.writeBytes(event.toProto().toByteArray());
        this.connector.sendPackWithFlush(pack);
    }

    @Override // mobi.sr.lobby.Endpoint
    public void addListener(Endpoint.CarNetEventListener listener) {
        synchronized (listener) {
            this.listeners.add(listener);
        }
    }

    @Override // mobi.sr.lobby.Endpoint
    public void removeListener(Endpoint.CarNetEventListener listener) {
        synchronized (this.listeners) {
            this.listeners.remove(listener);
        }
    }

    @Override // mobi.square.common.net.IDataListener
    public void onData(Pack pack) {
        if (pack != null && pack.isOk()) {
            try {
                int method = pack.getMethod();
                if (method == Methods.onCarEvent.getId()) {
                    handleCarNetEvent(CarNetEvent.valueOf(pack.readBytes()));
                }
            } catch (InvalidProtocolBufferException e) {
                e.printStackTrace();
            }
        }
    }

    @Override // mobi.square.common.net.IDataListener
    public int getMethod() {
        return 0;
    }

    @Override // mobi.square.common.net.IDataListener
    public int getSequence() {
        return 0;
    }

    private void handleCarNetEvent(CarNetEvent event) {
        synchronized (this.listeners) {
            for (Endpoint.CarNetEventListener listener : this.listeners) {
                listener.onCarNetEvent(event);
            }
        }
    }
}
