package mobi.sr.logic.tournament;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.ArrayList;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.logic.database.TournamentDatabase;
import mobi.sr.logic.tournament.base.BaseTournament;

/* JADX INFO: loaded from: classes3.dex */
public class Tournament implements ProtoConvertor<mobi.sr.common.proto.compiled.Tournament.TournamentProto> {
    private BaseTournament base;
    private int baseId;
    private long endTime;
    private long id;
    private String name;
    private TournamentStatus status;
    private long taskTime;
    private List<TournamentTopItem> top;

    public static Tournament valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            return newInstance(mobi.sr.common.proto.compiled.Tournament.TournamentProto.parseFrom(data));
        } catch (InvalidProtocolBufferException e) {
            return null;
        }
    }

    public static Tournament newInstance(mobi.sr.common.proto.compiled.Tournament.TournamentProto proto) {
        Tournament instance = new Tournament();
        instance.fromProto(proto);
        return instance;
    }

    public static Tournament getCopy(Tournament tournament) throws GameException {
        return newInstance(tournament.toProto());
    }

    private Tournament() {
        this.id = -1L;
        this.name = null;
        this.baseId = -1;
        this.base = null;
        this.status = TournamentStatus.NONE;
        this.taskTime = -1L;
        this.endTime = -1L;
        this.top = null;
        this.top = new ArrayList();
    }

    public Tournament(long id, int baseId) {
        this.id = -1L;
        this.name = null;
        this.baseId = -1;
        this.base = null;
        this.status = TournamentStatus.NONE;
        this.taskTime = -1L;
        this.endTime = -1L;
        this.top = null;
        this.id = id;
        this.baseId = baseId;
        this.top = new ArrayList();
    }

    public long getId() {
        return this.id;
    }

    public int getBaseId() {
        return this.baseId;
    }

    public String getNameKey() {
        return "TOURNAMENT_" + getBaseId();
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BaseTournament getBase() {
        if (this.base == null) {
            this.base = TournamentDatabase.get(getBaseId());
        }
        return this.base;
    }

    public TournamentStatus getStatus() {
        return this.status;
    }

    public void setStatus(TournamentStatus status) {
        this.status = status;
    }

    public long getTaskTime() {
        return this.taskTime;
    }

    public void setTaskTime(long taskTime) {
        this.taskTime = taskTime;
    }

    public long getEndTime() {
        return this.endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public List<TournamentTopItem> getTop() {
        return this.top;
    }

    public void setTop(List<TournamentTopItem> top) {
        this.top = top;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Tournament.TournamentProto proto) {
        reset();
        this.id = proto.getId();
        if (proto.hasName()) {
            this.name = proto.getName();
        }
        this.baseId = proto.getBaseId();
        this.status = TournamentStatus.valueOf(proto.getStatus().toString());
        this.taskTime = proto.getTaskTime();
        this.endTime = proto.getEndTime();
        List<mobi.sr.common.proto.compiled.Tournament.TournamentTopItemProto> list = proto.getTopList();
        for (mobi.sr.common.proto.compiled.Tournament.TournamentTopItemProto tournamentTopItemProto : list) {
            this.top.add(TournamentTopItem.newInstance(tournamentTopItemProto));
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Tournament.TournamentProto toProto() {
        mobi.sr.common.proto.compiled.Tournament.TournamentProto.Builder builder = mobi.sr.common.proto.compiled.Tournament.TournamentProto.newBuilder();
        builder.setId(this.id);
        if (this.name != null) {
            builder.setName(this.name);
        }
        builder.setBaseId(this.baseId);
        builder.setStatus(mobi.sr.common.proto.compiled.Tournament.TournamentProto.TournamentStatus.valueOf(this.status.toString()));
        builder.setTaskTime(this.taskTime);
        builder.setEndTime(this.endTime);
        for (TournamentTopItem tournamentTopItem : this.top) {
            builder.addTop(tournamentTopItem.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.top.clear();
    }
}
