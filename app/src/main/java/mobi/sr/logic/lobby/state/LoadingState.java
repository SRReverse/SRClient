package mobi.sr.logic.lobby.state;

import java.util.List;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.common.proto.compiled.Online;
import mobi.sr.logic.lobby.OnlineMember;
import mobi.sr.logic.lobby.OnlineRace;
import mobi.sr.logic.lobby.OnlineRaceEvent;
import mobi.sr.logic.race.net.CarNetEvent;

/* JADX INFO: loaded from: classes3.dex */
public class LoadingState implements OnlineRaceState {
    private final OnlineRace race;

    public LoadingState(OnlineRace race) {
        this.race = race;
    }

    @Override // mobi.sr.logic.lobby.state.OnlineRaceState
    public void updateMemberStatus(List<OnlineMember> members, long memberId, Online.OnlineMemberProto.MemberRaceStatus status) {
        boolean ready = true;
        for (OnlineMember member : members) {
            if (member.getId() == memberId) {
                member.setRaceStatus(status);
            }
            if (member.getType() != Online.OnlineMemberProto.OnlineMemberType.TEST) {
                if (member.getType() == Online.OnlineMemberProto.OnlineMemberType.HOST && status == Online.OnlineMemberProto.MemberRaceStatus.DISCONNECTED) {
                    this.race.setBreakState();
                    return;
                }
                ready &= member.getRaceStatus().equals(Online.OnlineMemberProto.MemberRaceStatus.LOADED);
            }
        }
        if (members.size() == 0) {
            this.race.setBreakState();
        } else if (ready) {
            setHeatingState();
        }
    }

    private void setHeatingState() {
        HeatingState heatingState = new HeatingState(this.race);
        this.race.changeState(heatingState);
        OnlineRaceEvent event = new OnlineRaceEvent(this.race.getRaceId(), Online.OnlineRaceEventProto.RaceEventType.HEATING);
        this.race.sendEvent(event);
        this.race.setRaceStartTime(System.currentTimeMillis());
        for (OnlineMember member : this.race.getMembers()) {
            this.race.sendControlEvent(CarDataContainer.CarControlProto.CarControlType.START_ENGINE, member.getCar().getId(), 0.0f);
        }
    }

    @Override // mobi.sr.logic.lobby.state.OnlineRaceState
    public boolean processNetEvent(CarNetEvent event) {
        return true;
    }

    @Override // mobi.sr.logic.lobby.state.OnlineRaceState
    public boolean isStarted() {
        return false;
    }
}
