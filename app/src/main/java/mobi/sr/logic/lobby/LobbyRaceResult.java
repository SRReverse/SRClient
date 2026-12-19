package mobi.sr.logic.lobby;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.LobbyEventContainer;

/* JADX INFO: loaded from: classes3.dex */
public class LobbyRaceResult implements ProtoConvertor<LobbyEventContainer.LobbyRaceResultProto> {
    private Map<LobbyMemberInfo, MemberResult> results = new HashMap();

    public static LobbyRaceResult newInstance(LobbyEventContainer.LobbyRaceResultProto proto) {
        LobbyRaceResult instance = new LobbyRaceResult();
        instance.fromProto(proto);
        return instance;
    }

    public LobbyRaceResult addResult(LobbyMemberInfo memberInfo, LobbyEventContainer.MemberResultProto.FinishStatus finishStatus, float time) {
        this.results.put(memberInfo, new MemberResult(time, finishStatus));
        return this;
    }

    public LobbyMemberInfo getWinner() {
        for (Map.Entry<LobbyMemberInfo, MemberResult> entry : this.results.entrySet()) {
            if (entry.getValue().status.equals(LobbyEventContainer.MemberResultProto.FinishStatus.WINNER)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public MemberResult getWinnerResult() {
        return getResult(getWinner());
    }

    public MemberResult getResult(LobbyMemberInfo info) {
        return this.results.get(info);
    }

    public Set<LobbyMemberInfo> getMembers() {
        return this.results.keySet();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(LobbyEventContainer.LobbyRaceResultProto proto) {
        this.results.clear();
        for (LobbyEventContainer.LobbyRaceResultEntryProto entryProto : proto.getResultsList()) {
            this.results.put(LobbyMemberInfo.newInstance(entryProto.getInfo()), MemberResult.newInstance(entryProto.getResult()));
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public LobbyEventContainer.LobbyRaceResultProto toProto() {
        LobbyEventContainer.LobbyRaceResultProto.Builder builder = LobbyEventContainer.LobbyRaceResultProto.newBuilder();
        for (Map.Entry<LobbyMemberInfo, MemberResult> entry : this.results.entrySet()) {
            builder.addResults(LobbyEventContainer.LobbyRaceResultEntryProto.newBuilder().setInfo(entry.getKey().toProto()).setResult(entry.getValue().toProto()).build());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.results.clear();
    }

    public static class MemberResult implements ProtoConvertor<LobbyEventContainer.MemberResultProto> {
        private LobbyEventContainer.MemberResultProto.FinishStatus status;
        private float time;

        private MemberResult() {
        }

        public MemberResult(float time, LobbyEventContainer.MemberResultProto.FinishStatus status) {
            this.time = time;
            this.status = status;
        }

        public static MemberResult newInstance(LobbyEventContainer.MemberResultProto proto) {
            MemberResult instance = new MemberResult();
            instance.fromProto(proto);
            return instance;
        }

        public float getTime() {
            return this.time;
        }

        public LobbyEventContainer.MemberResultProto.FinishStatus getStatus() {
            return this.status;
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public void fromProto(LobbyEventContainer.MemberResultProto proto) {
            this.time = proto.getTime();
            this.status = proto.getStatus();
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public LobbyEventContainer.MemberResultProto toProto() {
            return LobbyEventContainer.MemberResultProto.newBuilder().setTime(this.time).setStatus(this.status).build();
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public void reset() {
            this.time = 0.0f;
            this.status = LobbyEventContainer.MemberResultProto.FinishStatus.DISQUALIFIED;
        }
    }
}
