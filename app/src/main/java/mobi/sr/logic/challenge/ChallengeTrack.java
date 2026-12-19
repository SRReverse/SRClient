package mobi.sr.logic.challenge;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Challenge;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.database.ChallengeTrackDatabase;
import mobi.sr.logic.database.LootDatabase;
import mobi.sr.logic.loot.LootList;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class ChallengeTrack implements ProtoConvertor<Challenge.ChallengeTrackProto> {
    private BaseChallengeTrack base;
    private int baseId;
    private float bestTime;
    private long carId;
    private Map<Long, UserCar> cars;
    private User user;

    public ChallengeTrack(int baseId) {
        this.baseId = -1;
        this.base = null;
        this.carId = -1L;
        this.bestTime = -1.0f;
        this.user = null;
        this.cars = null;
        this.baseId = baseId;
        this.cars = new HashMap();
    }

    private ChallengeTrack() {
        this.baseId = -1;
        this.base = null;
        this.carId = -1L;
        this.bestTime = -1.0f;
        this.user = null;
        this.cars = null;
        this.cars = new HashMap();
    }

    public static ChallengeTrack valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            Challenge.ChallengeTrackProto proto = Challenge.ChallengeTrackProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static ChallengeTrack newInstance(Challenge.ChallengeTrackProto proto) {
        ChallengeTrack instance = new ChallengeTrack();
        instance.fromProto(proto);
        return instance;
    }

    void update(User user, Map<Long, UserCar> cars) {
        this.user = user;
        this.cars = cars;
        UserCar car = getCar();
        if (car != null) {
            this.carId = car.getId();
        }
    }

    public int getBaseId() {
        return this.baseId;
    }

    public void setBaseId(int baseId) {
        this.baseId = baseId;
    }

    public BaseChallengeTrack getBase() {
        if (this.base == null) {
            this.base = ChallengeTrackDatabase.get(this.baseId);
        }
        return this.base;
    }

    public void setBase(BaseChallengeTrack base) {
        this.base = base;
    }

    public long getCarId() {
        return this.carId;
    }

    public void setCarId(long carId) {
        this.carId = carId;
    }

    public float getBestTime() {
        return this.bestTime;
    }

    public void setBestTime(float bestTime) {
        this.bestTime = bestTime;
    }

    public boolean isLocked() {
        return getBase().getLevel() > this.user.getLevel();
    }

    public boolean isCompleted() {
        return isHasResult() && getBestTime() <= getTime();
    }

    public boolean isHasResult() {
        return getBestTime() > 0.0f;
    }

    public int getDistance() {
        return getBase().getDistance();
    }

    public float getTime() {
        return getBase().getTime();
    }

    public Money getAward() {
        return getBase().getAward();
    }

    public LootList getLoot() {
        return LootDatabase.get(getBase().getLootId());
    }

    public UserCar getCar() {
        if (this.cars.isEmpty()) {
            return null;
        }
        UserCar car = this.cars.get(Long.valueOf(getCarId()));
        if (car == null) {
            UserCar car2 = this.cars.get(Long.valueOf(this.user.getGarage().getCurrentCarId()));
            if (car2 == null) {
                return this.cars.values().iterator().next();
            }
            return car2;
        }
        return car;
    }

    public List<UserCar> getCarList() {
        return new LinkedList(this.cars.values());
    }

    public Map<Long, UserCar> getCars() {
        return this.cars;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Challenge.ChallengeTrackProto proto) {
        reset();
        this.baseId = proto.getBaseId();
        this.carId = proto.getCarId();
        this.bestTime = proto.getBestTime();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Challenge.ChallengeTrackProto toProto() {
        Challenge.ChallengeTrackProto.Builder builder = Challenge.ChallengeTrackProto.newBuilder();
        builder.setBaseId(this.baseId);
        builder.setCarId(this.carId);
        builder.setBestTime(this.bestTime);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.base = null;
        this.carId = -1L;
        this.bestTime = -1.0f;
        this.cars.clear();
    }
}
