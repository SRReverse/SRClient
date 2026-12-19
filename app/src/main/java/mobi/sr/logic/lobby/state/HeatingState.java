package mobi.sr.logic.lobby.state;

import java.util.List;
import mobi.sr.common.proto.compiled.CarEvent;
import mobi.sr.common.proto.compiled.Online;
import mobi.sr.game.world.WorldEvent;
import mobi.sr.logic.lobby.OnlineMember;
import mobi.sr.logic.lobby.OnlineRace;
import mobi.sr.logic.lobby.OnlineRaceEvent;
import mobi.sr.logic.race.net.CarNetEvent;

/* JADX INFO: loaded from: classes3.dex */
public class HeatingState implements OnlineRaceState {
    private final OnlineRace race;

    public HeatingState(OnlineRace race) {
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
                ready &= member.getRaceStatus().equals(Online.OnlineMemberProto.MemberRaceStatus.READY_TO_RACE);
            }
        }
        if (ready) {
            CountDownState countDownState = new CountDownState(this.race);
            this.race.changeState(countDownState);
            OnlineRaceEvent event = new OnlineRaceEvent(this.race.getRaceId(), Online.OnlineRaceEventProto.RaceEventType.COUNTDOWN);
            this.race.sendEvent(event);
        }
    }

    @Override // mobi.sr.logic.lobby.state.OnlineRaceState
    public boolean processNetEvent(CarNetEvent event) {
        if (event.getType() == CarEvent.CarEventProto.CarEventTypeProto.EVENT) {
            WorldEvent worldEvent = event.getEvent();
            switch (worldEvent.getEventType()) {
                case READY_TO_START:
                    long memberId = findMemberId(worldEvent.getCarId());
                    updateMemberStatus(this.race.getMembers(), memberId, Online.OnlineMemberProto.MemberRaceStatus.READY_TO_RACE);
                    return false;
                case DISQUALIFIED:
                    long memberId2 = findMemberId(worldEvent.getCarId());
                    updateMemberStatus(this.race.getMembers(), memberId2, Online.OnlineMemberProto.MemberRaceStatus.DISQUALIFICATION);
                    return false;
            }
        }
        return true;
    }

    private synchronized long findMemberId(long carId) {
        long id;
        for (OnlineMember member : this.race.getMembers()) {
            if (member.getCar().getId() == carId) {
                id = member.getId();
            }
        }
        id = -1;
        return id;
    }

    @Override // mobi.sr.logic.lobby.state.OnlineRaceState
    public boolean isStarted() {
        return true;
    }
}
