package mobi.sr.logic.challenge;

import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class BaseChallengeTrack implements ProtoConvertor<Base.BaseChallengeTrackProto> {
    private Money award;
    private int baseId;
    private int challengeId;
    private int distance;
    private String image;
    private int level;
    private int lootId;
    private float time;
    private int trackId;

    public BaseChallengeTrack(int baseId) {
        this.baseId = 0;
        this.challengeId = 0;
        this.trackId = 0;
        this.level = 0;
        this.time = 0.0f;
        this.award = Money.newInstance();
        this.lootId = 0;
        this.image = null;
        this.distance = 0;
        this.baseId = baseId;
    }

    private BaseChallengeTrack() {
        this.baseId = 0;
        this.challengeId = 0;
        this.trackId = 0;
        this.level = 0;
        this.time = 0.0f;
        this.award = Money.newInstance();
        this.lootId = 0;
        this.image = null;
        this.distance = 0;
    }

    public static BaseChallengeTrack valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            Base.BaseChallengeTrackProto proto = Base.BaseChallengeTrackProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        } catch (GameException e2) {
            e2.printStackTrace();
            return null;
        }
    }

    public static BaseChallengeTrack newInstance(Base.BaseChallengeTrackProto proto) throws GameException {
        BaseChallengeTrack instance = new BaseChallengeTrack();
        instance.fromProto(proto);
        return instance;
    }

    public int getBaseId() {
        return this.baseId;
    }

    public void setBaseId(int baseId) {
        this.baseId = baseId;
    }

    public int getChallengeId() {
        return this.challengeId;
    }

    public void setChallengeId(int challengeId) {
        this.challengeId = challengeId;
    }

    public int getTrackId() {
        return this.trackId;
    }

    public void setTrackId(int trackId) {
        this.trackId = trackId;
    }

    public float getTime() {
        return this.time;
    }

    public void setTime(float time) {
        this.time = time;
    }

    public int getLevel() {
        return this.level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public Money getAward() {
        return this.award;
    }

    public void setAward(Money award) {
        this.award = award;
    }

    public int getLootId() {
        return this.lootId;
    }

    public void setLootId(int lootId) {
        this.lootId = lootId;
    }

    public String getImage() {
        return this.image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public int getDistance() {
        return this.distance;
    }

    public void setDistance(int distance) {
        this.distance = distance;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseChallengeTrackProto proto) {
        reset();
        this.baseId = proto.getBaseId();
        this.challengeId = proto.getChallengeId();
        this.trackId = proto.getTrackId();
        this.time = proto.getTime();
        this.level = proto.getLevel();
        this.award.fromProto(proto.getAward());
        this.lootId = proto.getLootId();
        this.distance = proto.getDistance();
        this.image = proto.getImage();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseChallengeTrackProto toProto() {
        Base.BaseChallengeTrackProto.Builder builder = Base.BaseChallengeTrackProto.newBuilder();
        builder.setBaseId(this.baseId);
        builder.setChallengeId(this.challengeId);
        builder.setTrackId(this.trackId);
        builder.setTime(this.time);
        builder.setLevel(this.level);
        builder.setAward(this.award.toProto());
        builder.setLootId(this.lootId);
        builder.setDistance(this.distance);
        builder.setImage(this.image);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.award = Money.newInstance();
    }
}
