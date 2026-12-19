package mobi.sr.logic.race.enemies;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.RaceEnums;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.race.RaceResult;
import mobi.sr.logic.race.RaceType;
import mobi.sr.logic.race.behavior.Behavior;
import mobi.sr.logic.race.enemies.type.IEnemyType;
import mobi.sr.logic.race.enemies.type.PointsType;
import mobi.sr.logic.race.enemies.type.TournamentType;
import mobi.sr.logic.user.UserInfo;

/* JADX INFO: loaded from: classes3.dex */
public class Enemy implements ProtoConvertor<mobi.sr.common.proto.compiled.Enemy.EnemyProto> {
    private Behavior behavior;
    private UserCar car;
    private IEnemyType enemyTypeInstance;
    private long id;
    private UserInfo info;
    private RaceType type;

    protected Enemy(RaceType type) {
        this.id = 0L;
        this.enemyTypeInstance = null;
        this.type = RaceType.NONE;
        this.behavior = null;
        this.type = type;
        applyType(type);
    }

    public static Enemy valueOf(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        try {
            return newInstance(mobi.sr.common.proto.compiled.Enemy.EnemyProto.parseFrom(bytes));
        } catch (InvalidProtocolBufferException e) {
            return null;
        }
    }

    public static Enemy newInstance(mobi.sr.common.proto.compiled.Enemy.EnemyProto proto) {
        RaceType type = RaceType.valueOf(proto.getType().toString());
        Enemy instance = new Enemy(type);
        instance.car = new UserCar(0L, 0);
        instance.info = new UserInfo(-1L);
        instance.fromProto(proto);
        return instance;
    }

    public Enemy getCopy() {
        return newInstance(toProto());
    }

    public Enemy(long id, UserInfo info, UserCar car, RaceType type) {
        this(type);
        if (info == null) {
            throw new IllegalArgumentException("info cannot be null");
        }
        if (car == null) {
            throw new IllegalArgumentException("car cannot be null");
        }
        this.id = id;
        this.info = info;
        this.car = car;
    }

    public long getId() {
        return this.id;
    }

    public UserInfo getInfo() {
        return this.info;
    }

    public Enemy setInfo(UserInfo info) {
        this.info = info;
        return this;
    }

    public UserCar getCar() {
        return this.car;
    }

    public Enemy setCar(UserCar car) {
        this.car = car;
        return this;
    }

    public RaceType getType() {
        return this.type;
    }

    public List<RaceResult> getRaceLog() {
        return this.enemyTypeInstance.getRaceLog();
    }

    public void addRaceResult(RaceResult result) throws GameException {
        if (result == null || result == RaceResult.NONE) {
            throw new IllegalArgumentException("Неверный тип результата: " + result);
        }
        this.enemyTypeInstance.add(result);
    }

    public List<CarUpgrade> getLoot() {
        return this.enemyTypeInstance.getLoot();
    }

    public void setLoot(List<CarUpgrade> loot) {
        this.enemyTypeInstance.setLoot(loot);
    }

    public boolean isCanRace() {
        return this.enemyTypeInstance.isCanRace();
    }

    public int getRaceCount() {
        return this.enemyTypeInstance.getRaceCount();
    }

    public void setRaceCount(int raceCount) {
        this.enemyTypeInstance.setRaceCount(raceCount);
    }

    public int getPlaceInTop() {
        return this.enemyTypeInstance.getPlaceInTop();
    }

    public void setPlaceInTop(int place) {
        this.enemyTypeInstance.setPlaceInTop(place);
    }

    public void setBehavior(Behavior behavior) {
        this.behavior = behavior;
    }

    public Behavior getBehavior() {
        return this.behavior;
    }

    protected void applyType(RaceType type) {
        switch (type) {
            case RACE:
                this.enemyTypeInstance = new mobi.sr.logic.race.enemies.type.RaceType();
                return;
            case TOURNAMENT:
                this.enemyTypeInstance = new TournamentType();
                return;
            case POINTS:
                this.enemyTypeInstance = new PointsType();
                return;
            default:
                throw new IllegalArgumentException("Противники с таким типом гонок не определены: " + type);
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Enemy.EnemyProto proto) {
        reset();
        this.id = proto.getId();
        this.info.fromProto(proto.getInfo());
        this.car.fromProto(proto.getCar());
        this.type = RaceType.valueOf(proto.getType().toString());
        applyType(this.type);
        this.enemyTypeInstance.fromProto(proto.getEnemyType());
        if (proto.hasBehavior()) {
            this.behavior = Behavior.newInstance(proto.getBehavior());
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Enemy.EnemyProto toProto() {
        mobi.sr.common.proto.compiled.Enemy.EnemyProto.Builder builder = mobi.sr.common.proto.compiled.Enemy.EnemyProto.newBuilder();
        builder.setId(this.id);
        builder.setInfo(this.info.toProto());
        builder.setCar(this.car.toProto());
        builder.setType(RaceEnums.RaceType.valueOf(this.type.toString()));
        builder.setEnemyType(this.enemyTypeInstance.toProto());
        if (this.behavior != null) {
            builder.setBehavior(this.behavior.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.behavior = null;
    }
}
