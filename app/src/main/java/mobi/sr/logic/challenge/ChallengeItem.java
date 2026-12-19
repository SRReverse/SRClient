package mobi.sr.logic.challenge;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.enums.Day;
import mobi.sr.common.enums.DriveType;
import mobi.sr.common.proto.compiled.Challenge;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.database.ChallengeDatabase;
import mobi.sr.logic.garage.Garage;
import mobi.sr.logic.user.User;
import org.joda.time.DateTimeUtils;

/* JADX INFO: loaded from: classes3.dex */
public class ChallengeItem implements ProtoConvertor<Challenge.ChallengeItemProto> {
    private BaseChallenge base;
    private int baseId;
    private Map<Long, UserCar> cars;
    private int counter;
    private long resetTime;
    private long timer;
    private Map<Integer, ChallengeTrack> tracks;
    private User user;

    public ChallengeItem(int baseId) {
        this();
        this.baseId = baseId;
    }

    private ChallengeItem() {
        this.baseId = -1;
        this.tracks = null;
        this.counter = 0;
        this.timer = 0L;
        this.resetTime = 0L;
        this.base = null;
        this.user = null;
        this.cars = null;
        this.tracks = new HashMap();
        this.cars = new HashMap();
    }

    public static ChallengeItem valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            Challenge.ChallengeItemProto proto = Challenge.ChallengeItemProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static ChallengeItem newInstance(Challenge.ChallengeItemProto proto) {
        ChallengeItem instance = new ChallengeItem();
        instance.fromProto(proto);
        return instance;
    }

    public void updateTimers(long nextResetTime) {
        long time = DateTimeUtils.currentTimeMillis();
        if (this.resetTime < time) {
            this.counter = 0;
            this.timer = 0L;
            this.resetTime = nextResetTime;
        }
    }

    public void updateDelay() {
        long time = DateTimeUtils.currentTimeMillis();
        this.timer = 300000 + time;
    }

    public void updateCounter() {
        this.counter++;
    }

    void update(User user) {
        this.user = user;
        updateSuitableCars();
        Collection<ChallengeTrack> list = this.tracks.values();
        for (ChallengeTrack challengeTrack : list) {
            challengeTrack.update(user, this.cars);
        }
    }

    public boolean isActive() {
        return this.user != null && getBase().getDay() == this.user.getWorld().getCurrentDay();
    }

    public long getTimer() {
        long time = DateTimeUtils.currentTimeMillis();
        long result = this.timer - time;
        if (result > 0) {
            return result;
        }
        return 0L;
    }

    public int getTryes() {
        return 5 - this.counter;
    }

    public boolean isHasCar() {
        Garage garage = this.user.getGarage();
        if (garage.isEmpty()) {
            return false;
        }
        Collection<UserCar> cars = garage.getCars().values();
        for (UserCar car : cars) {
            if (checkCar(car)) {
                return true;
            }
        }
        return false;
    }

    public boolean isClassLimited() {
        return getCarClass() != null;
    }

    public String getCarClass() {
        if (getBase().getClasses().isEmpty()) {
            return null;
        }
        return getBase().getClasses().get(0);
    }

    public Day getDay() {
        return Day.getById(getBase().getDay());
    }

    public boolean isDriveLimited() {
        return getBase().getDriveType() != DriveType.ALL;
    }

    public DriveType getDrive() {
        return getBase().getDriveType();
    }

    public int getBaseId() {
        return this.baseId;
    }

    public void setBaseId(int baseId) {
        this.baseId = baseId;
    }

    public BaseChallenge getBase() {
        if (this.base == null) {
            this.base = ChallengeDatabase.get(this.baseId);
        }
        return this.base;
    }

    public void setBase(BaseChallenge base) {
        this.base = base;
    }

    public List<ChallengeTrack> getTrackList() {
        LinkedList<ChallengeTrack> result = new LinkedList<>(this.tracks.values());
        Collections.sort(result, new Comparator<ChallengeTrack>() { // from class: mobi.sr.logic.challenge.ChallengeItem.1
            @Override // java.util.Comparator
            public int compare(ChallengeTrack o1, ChallengeTrack o2) {
                if (o1.getBaseId() < o2.getBaseId()) {
                    return -1;
                }
                return o1.getBaseId() > o2.getBaseId() ? 1 : 0;
            }
        });
        return result;
    }

    public ChallengeTrack getTrackById(int trackId) {
        return this.tracks.get(Integer.valueOf(trackId));
    }

    public Map<Integer, ChallengeTrack> getTracks() {
        return this.tracks;
    }

    public void setTracks(Map<Integer, ChallengeTrack> tracks) {
        this.tracks = tracks;
    }

    private boolean checkClasses(String carClass) {
        if (getBase().getClasses().isEmpty()) {
            return true;
        }
        for (String string : getBase().getClasses()) {
            if (string.equals(carClass)) {
                return true;
            }
        }
        return false;
    }

    public boolean checkCar(UserCar car) {
        if (!isClassLimited() || checkClasses(car.getCarClass())) {
            return !isDriveLimited() || getDrive() == car.getDriveType();
        }
        return false;
    }

    private void updateSuitableCars() {
        this.cars.clear();
        Collection<UserCar> list = this.user.getGarage().getCars().values();
        for (UserCar userCar : list) {
            if (checkCar(userCar)) {
                this.cars.put(Long.valueOf(userCar.getId()), userCar);
            }
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Challenge.ChallengeItemProto proto) {
        reset();
        this.baseId = proto.getBaseId();
        List<Challenge.ChallengeTrackProto> list = proto.getTracksList();
        for (Challenge.ChallengeTrackProto challengeTrackProto : list) {
            ChallengeTrack instance = ChallengeTrack.newInstance(challengeTrackProto);
            if (instance.getBase() != null && instance.getBase().getChallengeId() == getBaseId()) {
                this.tracks.put(Integer.valueOf(instance.getBaseId()), instance);
            }
        }
        this.counter = proto.getCounter();
        this.timer = proto.getTimer();
        this.resetTime = proto.getResetTimer();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Challenge.ChallengeItemProto toProto() {
        Challenge.ChallengeItemProto.Builder builder = Challenge.ChallengeItemProto.newBuilder();
        builder.setBaseId(this.baseId);
        Collection<ChallengeTrack> list = this.tracks.values();
        for (ChallengeTrack challengeTrack : list) {
            builder.addTracks(challengeTrack.toProto());
        }
        builder.setCounter(this.counter);
        builder.setTimer(this.timer);
        builder.setResetTimer(this.resetTime);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.base = null;
        this.tracks.clear();
        this.user = null;
        this.cars.clear();
    }
}
