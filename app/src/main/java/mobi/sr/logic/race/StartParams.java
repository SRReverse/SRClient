package mobi.sr.logic.race;

import com.google.protobuf.ByteString;
import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.RaceEnums;

/* JADX INFO: loaded from: classes3.dex */
public class StartParams implements ProtoConvertor<mobi.sr.common.proto.compiled.Race.StartParamsProto> {
    static final /* synthetic */ boolean $assertionsDisabled;
    private RaceType type = RaceType.NONE;
    private long enemyId = -1;
    private long tournamentId = -1;
    private int trackId = -1;
    private int challengeId = -1;
    private long carId = -1;
    private byte[] enemySig = null;
    private byte[] userSig = null;

    static {
        $assertionsDisabled = !StartParams.class.desiredAssertionStatus();
    }

    public static StartParams valueOf(byte[] data) throws InvalidProtocolBufferException, GameException {
        if (!$assertionsDisabled && data == null) {
            throw new AssertionError();
        }
        StartParams instance = new StartParams();
        instance.fromProto(mobi.sr.common.proto.compiled.Race.StartParamsProto.parseFrom(data));
        return instance;
    }

    public RaceType getType() {
        return this.type;
    }

    public void setType(RaceType type) {
        this.type = type;
    }

    public long getEnemyId() {
        return this.enemyId;
    }

    public void setEnemyId(long enemyId) {
        this.enemyId = enemyId;
    }

    public long getTournamentId() {
        return this.tournamentId;
    }

    public void setTournamentId(long tournamentId) {
        this.tournamentId = tournamentId;
    }

    public int getTrackId() {
        return this.trackId;
    }

    public void setTrackId(int trackId) {
        this.trackId = trackId;
    }

    public int getChallengeId() {
        return this.challengeId;
    }

    public void setChallengeId(int challengeId) {
        this.challengeId = challengeId;
    }

    public long getCarId() {
        return this.carId;
    }

    public void setCarId(long carId) {
        this.carId = carId;
    }

    public byte[] getEnemySig() {
        return this.enemySig;
    }

    public void setEnemySig(byte[] enemySig) {
        this.enemySig = enemySig;
    }

    public byte[] getUserSig() {
        return this.userSig;
    }

    public void setUserSig(byte[] userSig) {
        this.userSig = userSig;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Race.StartParamsProto proto) {
        reset();
        this.type = RaceType.valueOf(proto.getType().toString());
        this.enemyId = proto.getEnemyId();
        this.enemySig = proto.getEnemySig().toByteArray();
        this.userSig = proto.getUserSig().toByteArray();
        this.tournamentId = proto.getTournamentId();
        this.trackId = proto.getTrackId();
        this.challengeId = proto.getChallengeId();
        this.carId = proto.getCarId();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Race.StartParamsProto toProto() {
        mobi.sr.common.proto.compiled.Race.StartParamsProto.Builder builder = mobi.sr.common.proto.compiled.Race.StartParamsProto.newBuilder();
        builder.setType(RaceEnums.RaceType.valueOf(this.type.toString()));
        builder.setEnemyId(this.enemyId);
        if (this.enemySig != null) {
            builder.setEnemySig(ByteString.copyFrom(this.enemySig));
        }
        builder.setUserSig(ByteString.copyFrom(this.userSig));
        builder.setTournamentId(this.tournamentId);
        builder.setTrackId(this.trackId);
        builder.setChallengeId(this.challengeId);
        builder.setCarId(this.carId);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.type = RaceType.NONE;
        this.enemyId = -1L;
        this.tournamentId = -1L;
        this.trackId = -1;
        this.challengeId = -1;
        this.carId = -1L;
        this.enemySig = null;
        this.userSig = null;
    }
}
