package mobi.sr.logic.race;

import com.google.protobuf.ByteString;
import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.RaceEnums;
import mobi.sr.logic.race.behavior.Behavior;

/* JADX INFO: loaded from: classes3.dex */
public class FinishParams implements ProtoConvertor<mobi.sr.common.proto.compiled.Race.FinishParamsProto> {
    static final /* synthetic */ boolean $assertionsDisabled;
    private RaceType type = RaceType.NONE;
    private long enemyId = -1;
    private byte[] enemySig = null;
    private byte[] userSig = null;
    private float enemyTime = -1.0f;
    private float userTime = -1.0f;
    private float enemyBreak = -1.0f;
    private float userBreak = -1.0f;
    private int userDistance = -1;
    private Behavior playerBehavior = null;

    static {
        $assertionsDisabled = !FinishParams.class.desiredAssertionStatus();
    }

    public static FinishParams valueOf(byte[] data) throws InvalidProtocolBufferException, GameException {
        if (!$assertionsDisabled && data == null) {
            throw new AssertionError();
        }
        FinishParams instance = new FinishParams();
        instance.fromProto(mobi.sr.common.proto.compiled.Race.FinishParamsProto.parseFrom(data));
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

    public float getEnemyTime() {
        return this.enemyTime;
    }

    public void setEnemyTime(float enemyTime) {
        this.enemyTime = enemyTime;
    }

    public float getUserTime() {
        return this.userTime;
    }

    public void setUserTime(float userTime) {
        this.userTime = userTime;
    }

    public float getEnemyBreak() {
        return this.enemyBreak;
    }

    public void setEnemyBreak(float enemyBreak) {
        this.enemyBreak = enemyBreak;
    }

    public float getUserBreak() {
        return this.userBreak;
    }

    public void setUserBreak(float userBreak) {
        this.userBreak = userBreak;
    }

    public int getUserDistance() {
        return this.userDistance;
    }

    public void setUserDistance(int userDistance) {
        this.userDistance = userDistance;
    }

    public Behavior getPlayerBehavior() {
        return this.playerBehavior;
    }

    public void setPlayerBehavior(Behavior playerBehavior) {
        this.playerBehavior = playerBehavior;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Race.FinishParamsProto proto) {
        reset();
        this.type = RaceType.valueOf(proto.getType().toString());
        this.enemyId = proto.getEnemyId();
        this.enemySig = proto.getEnemySig().toByteArray();
        this.userSig = proto.getUserSig().toByteArray();
        this.enemyTime = proto.getEnemyTime();
        this.userTime = proto.getUserTime();
        this.enemyBreak = proto.getEnemyBreak();
        this.userBreak = proto.getUserBreak();
        this.userDistance = proto.getUserDistance();
        if (proto.hasBehavior()) {
            this.playerBehavior = Behavior.newInstance(proto.getBehavior());
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Race.FinishParamsProto toProto() {
        mobi.sr.common.proto.compiled.Race.FinishParamsProto.Builder builder = mobi.sr.common.proto.compiled.Race.FinishParamsProto.newBuilder();
        builder.setType(RaceEnums.RaceType.valueOf(this.type.toString()));
        builder.setEnemyId(this.enemyId);
        if (this.enemySig != null) {
            builder.setEnemySig(ByteString.copyFrom(this.enemySig));
        }
        builder.setUserSig(ByteString.copyFrom(this.userSig));
        builder.setEnemyTime(this.enemyTime);
        builder.setUserTime(this.userTime);
        builder.setEnemyBreak(this.enemyBreak);
        builder.setUserBreak(this.userBreak);
        builder.setUserDistance(this.userDistance);
        if (this.playerBehavior != null) {
            builder.setBehavior(this.playerBehavior.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.type = RaceType.NONE;
        this.enemyId = -1L;
        this.enemySig = null;
        this.userSig = null;
        this.enemyTime = -1.0f;
        this.userTime = -1.0f;
        this.enemyBreak = -1.0f;
        this.userBreak = -1.0f;
        this.userDistance = -1;
        this.playerBehavior = null;
    }
}
