package mobi.sr.logic.lobby;

import java.util.ArrayList;
import java.util.List;
import mobi.square.common.net.Pack;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.common.proto.compiled.CarEvent;
import mobi.sr.common.proto.compiled.Online;
import mobi.sr.lobby.Endpoint;
import mobi.sr.logic.race.net.CarNetEvent;

/* JADX INFO: loaded from: classes3.dex */
public class OnlineRaceEndpoint implements Endpoint {
    private List<OnlineMember> members;
    private OnlineRace race;
    private List<Endpoint.CarNetEventListener> listeners = new ArrayList();

    public OnlineRaceEndpoint(OnlineRace race, List<OnlineMember> members) {
        this.members = new ArrayList();
        this.race = null;
        this.race = race;
        this.members = members;
    }

    @Override // mobi.sr.lobby.Endpoint
    public void send(CarNetEvent event) {
        if (this.race.isStarted()) {
            long gameTime = System.currentTimeMillis() - this.race.getRaceStartTime();
            long delay = event.getType() == CarEvent.CarEventProto.CarEventType.CONTROL ? this.race.getConfig().getCarEventDelay() : this.race.getConfig().getCarDataDelay();
            event.setTimestamp(delay + gameTime);
        } else {
            event.setTimestamp(0L);
        }
        if (event.isProcessed() || !event.getType().equals(CarEvent.CarEventProto.CarEventType.EVENT) || this.race.getCurrentState().processNetEvent(event)) {
            for (OnlineMember member : this.members) {
                if (member.getType() != Online.OnlineMemberProto.OnlineMemberType.TEST && member.getRaceStatus() != Online.OnlineMemberProto.MemberRaceStatus.DISCONNECTED) {
                    if (member.getChannel() == null || !member.getChannel().isOpen()) {
                        member.setRaceStatus(Online.OnlineMemberProto.MemberRaceStatus.DISCONNECTED);
                    } else {
                        Pack pack = Pack.newInstance(Methods.onCarEvent.getId());
                        pack.writeBytes(event.toProto().toByteArray());
                        member.getChannel().writeAndFlush(pack.toByteBuff());
                    }
                }
            }
        }
    }

    List<Endpoint.CarNetEventListener> getListeners() {
        return this.listeners;
    }

    @Override // mobi.sr.lobby.Endpoint
    public void addListener(Endpoint.CarNetEventListener listener) {
        synchronized (this.listeners) {
            this.listeners.add(listener);
        }
    }

    @Override // mobi.sr.lobby.Endpoint
    public void removeListener(Endpoint.CarNetEventListener listener) {
        synchronized (this.listeners) {
            this.listeners.remove(listener);
        }
    }

    public void handleCarNetEvent(CarNetEvent event) {
        synchronized (this.listeners) {
            for (Endpoint.CarNetEventListener listener : this.listeners) {
                listener.onCarNetEvent(event);
            }
        }
    }
}
