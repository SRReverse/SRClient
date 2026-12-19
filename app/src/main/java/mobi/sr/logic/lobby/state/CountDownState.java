package mobi.sr.logic.lobby.state;

import java.util.List;
import mobi.sr.common.proto.compiled.CarEvent;
import mobi.sr.common.proto.compiled.Online;
import mobi.sr.game.world.WorldManager;
import mobi.sr.game.world.handler.NetCountdownHandler;
import mobi.sr.logic.lobby.OnlineMember;
import mobi.sr.logic.lobby.OnlineRace;
import mobi.sr.logic.lobby.OnlineRaceEvent;
import mobi.sr.logic.race.net.CarNetEvent;

/* JADX INFO: loaded from: classes3.dex */
public class CountDownState implements OnlineRaceState {
    private final OnlineRace race;

    public CountDownState(OnlineRace race) {
        this.race = race;
        if (race.getConfig().isServerWorld()) {
            WorldManager.getInstance().addHandler(race.getWorkerId(), new NetCountdownHandler(race.getCars().get(0).getPid(), race.getCars().get(1).getPid(), race.getEndpoint()));
        }
    }

    @Override // mobi.sr.logic.lobby.state.OnlineRaceState
    public void updateMemberStatus(List<OnlineMember> members, long memberId, Online.OnlineMemberProto.MemberRaceStatus status) {
        for (OnlineMember member : members) {
            if (member.getId() == memberId) {
                member.setRaceStatus(status);
            }
            if (member.getType() != Online.OnlineMemberProto.OnlineMemberType.TEST && member.getType() == Online.OnlineMemberProto.OnlineMemberType.HOST && status == Online.OnlineMemberProto.MemberRaceStatus.DISCONNECTED) {
                this.race.setBreakState();
                return;
            }
        }
    }

    @Override // mobi.sr.logic.lobby.state.OnlineRaceState
    public boolean processNetEvent(CarNetEvent event) {
        if (event.getType() == CarEvent.CarEventProto.CarEventTypeProto.EVENT) {
            event.getEvent();
            switch (worldEvent.getEventType()) {
                case START_COUNTDOWN:
                    OnlineRaceEvent onlineRaceEvent = new OnlineRaceEvent(this.race.getRaceId(), Online.OnlineRaceEventProto.RaceEventType.COUNTDOWN_START);
                    this.race.sendEvent(onlineRaceEvent);
                    return false;
                case GO:
                    raceState();
                    return false;
            }
        }
        return true;
    }

    private void raceState() {
        RaceState raceState = new RaceState(this.race);
        this.race.changeState(raceState);
        OnlineRaceEvent event = new OnlineRaceEvent(this.race.getRaceId(), Online.OnlineRaceEventProto.RaceEventType.RACE);
        this.race.sendEvent(event);
    }

    @Override // mobi.sr.logic.lobby.state.OnlineRaceState
    public boolean isStarted() {
        return true;
    }
}
