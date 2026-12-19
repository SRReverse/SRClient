package mobi.sr.logic.lobby;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.ArrayList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Online;
import mobi.sr.logic.race.award.RaceAward;
import mobi.sr.logic.race.track.Track;

/* JADX INFO: loaded from: classes3.dex */
public class OnlineRaceEvent implements ProtoConvertor<Online.OnlineRaceEventProto> {
    private RaceAward award;
    private List<OnlineMember> members;
    private long raceId;
    private Track track;
    private Online.OnlineRaceEventProto.RaceEventType type;
    private float value;

    public static OnlineRaceEvent valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            Online.OnlineRaceEventProto proto = Online.OnlineRaceEventProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static OnlineRaceEvent newInstance(Online.OnlineRaceEventProto proto) {
        if (proto == null) {
            return null;
        }
        OnlineRaceEvent instance = new OnlineRaceEvent();
        instance.fromProto(proto);
        return instance;
    }

    private OnlineRaceEvent() {
        this.type = Online.OnlineRaceEventProto.RaceEventType.LOADING;
        this.track = null;
        this.value = 0.0f;
        this.members = new ArrayList();
        this.award = null;
    }

    public OnlineRaceEvent(long raceId, Online.OnlineRaceEventProto.RaceEventType type) {
        this.type = Online.OnlineRaceEventProto.RaceEventType.LOADING;
        this.track = null;
        this.value = 0.0f;
        this.members = new ArrayList();
        this.award = null;
        this.raceId = raceId;
        this.type = type;
    }

    public Online.OnlineRaceEventProto.RaceEventType getType() {
        return this.type;
    }

    public long getRaceId() {
        return this.raceId;
    }

    public Track getTrack() {
        return this.track;
    }

    public void setTrack(Track track) {
        this.track = track;
    }

    public float getValue() {
        return this.value;
    }

    public void setValue(float value) {
        this.value = value;
    }

    public List<OnlineMember> getMembers() {
        return this.members;
    }

    public void setMembers(List<OnlineMember> members) {
        this.members = members;
    }

    public RaceAward getAward() {
        return this.award;
    }

    public void setAward(RaceAward award) {
        this.award = award;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Online.OnlineRaceEventProto proto) {
        reset();
        this.raceId = proto.getRaceId();
        this.type = proto.getType();
        this.value = proto.getValue();
        if (proto.hasTrack()) {
            this.track = Track.valueOf(proto.getTrack());
        }
        if (proto.hasAward()) {
            this.award = RaceAward.valueOf(proto.getAward());
        }
        List<Online.OnlineMemberProto> list = proto.getMembersList();
        for (Online.OnlineMemberProto onlineMemberProto : list) {
            this.members.add(OnlineMember.valueOf(onlineMemberProto));
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Online.OnlineRaceEventProto toProto() {
        Online.OnlineRaceEventProto.Builder builder = Online.OnlineRaceEventProto.newBuilder();
        builder.setRaceId(this.raceId);
        builder.setType(this.type);
        builder.setValue(this.value);
        if (this.track != null) {
            builder.setTrack(this.track.toProto());
        }
        if (this.award != null) {
            builder.setAward(this.award.toProto());
        }
        for (OnlineMember member : this.members) {
            builder.addMembers(member.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.track = null;
        this.award = null;
        this.members.clear();
    }

    public String toString() {
        return "OnlineRaceEvent{raceId=" + this.raceId + ", type=" + this.type + ", track=" + this.track + ", members=" + this.members + '}';
    }
}
