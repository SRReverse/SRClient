package mobi.sr.logic.tournament;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;

/* JADX INFO: loaded from: classes3.dex */
public class UserTournaments implements ProtoConvertor<mobi.sr.common.proto.compiled.Tournament.UserTournamentsProto> {
    static final /* synthetic */ boolean $assertionsDisabled;
    private HashMap<Long, UserTournament> activeTournaments;
    private ArrayList<Tournament> finishedTournaments;
    private List<ITournamentListener> listeners;

    static {
        $assertionsDisabled = !UserTournaments.class.desiredAssertionStatus();
    }

    public static UserTournaments valueOf(byte[] data) throws GameException {
        if (data == null) {
            return null;
        }
        try {
            return newInstance(mobi.sr.common.proto.compiled.Tournament.UserTournamentsProto.parseFrom(data));
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static UserTournaments newInstance(mobi.sr.common.proto.compiled.Tournament.UserTournamentsProto proto) throws GameException {
        UserTournaments instance = new UserTournaments();
        instance.fromProto(proto);
        return instance;
    }

    public static UserTournaments getCopyToSave(UserTournaments object) throws GameException {
        UserTournaments instance = newInstance(object.toProto());
        instance.finishedTournaments.clear();
        Iterator<UserTournament> iterator = instance.activeTournaments.values().iterator();
        while (iterator.hasNext()) {
            UserTournament userTournament = iterator.next();
            if (userTournament.getStatus() != TournamentStatus.IN_PROGRESS) {
                iterator.remove();
            }
        }
        return instance;
    }

    public UserTournaments() {
        this.activeTournaments = null;
        this.finishedTournaments = null;
        this.listeners = null;
        this.activeTournaments = new HashMap<>();
        this.finishedTournaments = new ArrayList<>();
        this.listeners = new LinkedList();
    }

    public synchronized void updateActiveTournaments(Collection<Tournament> tournaments) throws GameException {
        for (Tournament tournament : tournaments) {
            updateActiveTournament(tournament);
        }
        List<Long> keys = new LinkedList<>(this.activeTournaments.keySet());
        for (Long tournamentId : keys) {
            boolean finded = false;
            for (Tournament tournament2 : tournaments) {
                if (tournament2.getId() == tournamentId.longValue()) {
                    finded = true;
                }
            }
            if (!finded) {
                this.activeTournaments.remove(tournamentId);
            }
        }
    }

    public synchronized void updateActiveTournament(Tournament tournament) throws GameException {
        if (!this.activeTournaments.containsKey(Long.valueOf(tournament.getId()))) {
            this.activeTournaments.put(Long.valueOf(tournament.getId()), new UserTournament(tournament));
        } else {
            UserTournament userTournament = this.activeTournaments.get(Long.valueOf(tournament.getId()));
            userTournament.getTournament().fromProto(tournament.toProto());
        }
    }

    public void updateFinishedTournament(Tournament finished) {
        this.activeTournaments.remove(Long.valueOf(finished.getId()));
        this.finishedTournaments.add(finished);
    }

    public void updateFinishedTournaments(List<Tournament> finishedList) {
        this.finishedTournaments.clear();
        this.finishedTournaments.addAll(finishedList);
    }

    public UserTournament getTournament(long tournamentId) {
        if ($assertionsDisabled || this.activeTournaments != null) {
            return this.activeTournaments.get(Long.valueOf(tournamentId));
        }
        throw new AssertionError();
    }

    public List<UserTournament> getScheduledTournaments() {
        return getTournamentsList(TournamentStatus.SCHEDULED);
    }

    public List<UserTournament> getActiveTournaments() {
        return getTournamentsList(TournamentStatus.IN_PROGRESS);
    }

    private List<UserTournament> getTournamentsList(TournamentStatus status) {
        List<UserTournament> result = new LinkedList<>();
        for (UserTournament userTournament : this.activeTournaments.values()) {
            if (userTournament.getStatus() == status) {
                result.add(userTournament);
            }
        }
        Collections.sort(result, new Comparator<UserTournament>() { // from class: mobi.sr.logic.tournament.UserTournaments.1
            @Override // java.util.Comparator
            public int compare(UserTournament o1, UserTournament o2) {
                if (o1.getTournament().getTaskTime() > o2.getTournament().getTaskTime()) {
                    return 1;
                }
                if (o1.getTournament().getTaskTime() < o2.getTournament().getTaskTime()) {
                    return -1;
                }
                if (o1.getTournament().getId() <= o2.getTournament().getId()) {
                    return o1.getTournament().getId() < o2.getTournament().getId() ? -1 : 0;
                }
                return 1;
            }
        });
        return result;
    }

    public void addListener(ITournamentListener listener) {
        this.listeners.add(listener);
    }

    public void removeListener(ITournamentListener listener) {
        this.listeners.remove(listener);
    }

    public void clearListeners() {
        this.listeners.clear();
    }

    void notifyStart(Tournament tournament) {
        for (ITournamentListener listener : this.listeners) {
            listener.onTournamentStart(tournament);
        }
    }

    void notifyFinish(Tournament tournament) {
        for (ITournamentListener listener : this.listeners) {
            listener.onTournamentFinish(tournament);
        }
    }

    void notifySchedule(Tournament tournament) {
        for (ITournamentListener listener : this.listeners) {
            listener.onTournamentSchedule(tournament);
        }
    }

    public List<Tournament> getFinishedTournaments() {
        Collections.sort(this.finishedTournaments, new Comparator<Tournament>() { // from class: mobi.sr.logic.tournament.UserTournaments.2
            @Override // java.util.Comparator
            public int compare(Tournament o1, Tournament o2) {
                if (o1.getEndTime() > o2.getEndTime()) {
                    return -1;
                }
                return o1.getEndTime() < o2.getEndTime() ? 1 : 0;
            }
        });
        return this.finishedTournaments;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Tournament.UserTournamentsProto proto) {
        reset();
        List<mobi.sr.common.proto.compiled.Tournament.UserTournamentProto> list = proto.getActiveTournamentsList();
        for (mobi.sr.common.proto.compiled.Tournament.UserTournamentProto userTournamentProto : list) {
            this.activeTournaments.put(Long.valueOf(userTournamentProto.getTournamentId()), UserTournament.newInstance(userTournamentProto));
        }
        List<mobi.sr.common.proto.compiled.Tournament.TournamentProto> finishedList = proto.getFinishedTournamentsList();
        for (mobi.sr.common.proto.compiled.Tournament.TournamentProto tournamentProto : finishedList) {
            this.finishedTournaments.add(Tournament.newInstance(tournamentProto));
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Tournament.UserTournamentsProto toProto() {
        mobi.sr.common.proto.compiled.Tournament.UserTournamentsProto.Builder builder = mobi.sr.common.proto.compiled.Tournament.UserTournamentsProto.newBuilder();
        Collection<UserTournament> values = this.activeTournaments.values();
        for (UserTournament userTournament : values) {
            builder.addActiveTournaments(userTournament.toProto());
        }
        for (Tournament tournament : this.finishedTournaments) {
            builder.addFinishedTournaments(tournament.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.activeTournaments.clear();
        this.finishedTournaments.clear();
    }
}
