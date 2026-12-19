package mobi.sr.logic.lobby.state;

import java.util.List;
import mobi.sr.common.proto.compiled.Online;
import mobi.sr.logic.lobby.OnlineMember;
import mobi.sr.logic.lobby.OnlineRace;
import mobi.sr.logic.race.net.CarNetEvent;

/* JADX INFO: loaded from: classes3.dex */
public class OverState implements OnlineRaceState {
    private OnlineRace race;

    public OverState(OnlineRace race) {
        this.race = race;
    }

    @Override // mobi.sr.logic.lobby.state.OnlineRaceState
    public void updateMemberStatus(List<OnlineMember> members, long memberId, Online.OnlineMemberProto.MemberRaceStatus status) {
    }

    @Override // mobi.sr.logic.lobby.state.OnlineRaceState
    public boolean processNetEvent(CarNetEvent event) {
        return true;
    }

    @Override // mobi.sr.logic.lobby.state.OnlineRaceState
    public boolean isStarted() {
        return true;
    }
}
