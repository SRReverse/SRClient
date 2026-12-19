package mobi.sr.logic.lobby.state;

import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import mobi.sr.common.proto.compiled.CarEvent;
import mobi.sr.common.proto.compiled.Online;
import mobi.sr.game.world.WorldEvent;
import mobi.sr.game.world.WorldManager;
import mobi.sr.game.world.handler.NetRaceTimerHandler;
import mobi.sr.game.world.handler.NetStartRaceHandler;
import mobi.sr.logic.lobby.OnlineMember;
import mobi.sr.logic.lobby.OnlineRace;
import mobi.sr.logic.lobby.OnlineRaceEvent;
import mobi.sr.logic.race.RaceResult;
import mobi.sr.logic.race.RaceType;
import mobi.sr.logic.race.award.RaceAward;
import mobi.sr.logic.race.net.CarNetEvent;

/* JADX INFO: loaded from: classes3.dex */
public class RaceState implements OnlineRaceState {
    private static final float DELAY_RESULT = 3.0f;
    private OnlineRace race;

    public RaceState(OnlineRace race) {
        this.race = race;
        if (race.getConfig().isServerWorld()) {
            String player = race.getCars().get(0).getPid();
            String enemy = race.getCars().get(1).getPid();
            WorldManager.getInstance().addHandler(race.getWorkerId(), new NetStartRaceHandler(player, enemy));
            WorldManager.getInstance().addHandler(race.getWorkerId(), new NetRaceTimerHandler(player, enemy, race.getEndpoint()));
        }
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
                ready &= member.getRaceStatus().equals(Online.OnlineMemberProto.MemberRaceStatus.FINIHED);
            }
        }
        if (ready) {
            sendAward(members);
        }
    }

    @Override // mobi.sr.logic.lobby.state.OnlineRaceState
    public boolean processNetEvent(CarNetEvent event) {
        if (event.getType() == CarEvent.CarEventProto.CarEventTypeProto.EVENT) {
            WorldEvent worldEvent = event.getEvent();
            OnlineMember member = findMember(worldEvent.getCarId());
            switch (worldEvent.getEventType()) {
                case FINISH:
                    if (member != null) {
                        member.setFinishTime(worldEvent.getValue());
                        this.race.sendEvent(member, new OnlineRaceEvent(this.race.getRaceId(), Online.OnlineRaceEventProto.RaceEventType.FINISH));
                        updateMemberStatus(this.race.getMembers(), member.getId(), Online.OnlineMemberProto.MemberRaceStatus.FINIHED);
                    }
                    return false;
            }
        }
        return true;
    }

    private synchronized OnlineMember findMember(long carId) {
        OnlineMember member;
        Iterator<OnlineMember> it = this.race.getMembers().iterator();
        while (it.hasNext()) {
            member = it.next();
            if (member.getCar().getId() == carId) {
            }
        }
        member = null;
        return member;
    }

    private void sendAward(List<OnlineMember> members) {
        OnlineMember winner;
        OnlineMember looser;
        this.race.destroyWorld();
        OverState overState = new OverState(this.race);
        this.race.changeState(overState);
        synchronized (members) {
            Collections.sort(members, new Comparator<OnlineMember>() { // from class: mobi.sr.logic.lobby.state.RaceState.1
                @Override // java.util.Comparator
                public int compare(OnlineMember o1, OnlineMember o2) {
                    if (o1.getFinishTime() < o2.getFinishTime()) {
                        return -1;
                    }
                    return o1.getFinishTime() > o2.getFinishTime() ? 1 : 0;
                }
            });
            winner = members.get(0);
            looser = members.get(1);
        }
        if (winner != null) {
            RaceAward award = new RaceAward(RaceType.ONLINE);
            award.setResult(RaceResult.WIN);
            award.setUserTime(winner.getFinishTime());
            sendAward(winner, award);
        }
        if (looser != null) {
            RaceAward award2 = new RaceAward(RaceType.ONLINE);
            award2.setResult(RaceResult.LOST);
            award2.setUserTime(looser.getFinishTime());
            sendAward(looser, award2);
        }
    }

    private void sendAward(OnlineMember member, RaceAward raceAward) {
        OnlineRaceEvent event = new OnlineRaceEvent(this.race.getRaceId(), Online.OnlineRaceEventProto.RaceEventType.RESULT);
        event.setAward(raceAward);
        event.setValue(3.0f);
        this.race.sendEvent(member, event);
    }

    @Override // mobi.sr.logic.lobby.state.OnlineRaceState
    public boolean isStarted() {
        return true;
    }
}
