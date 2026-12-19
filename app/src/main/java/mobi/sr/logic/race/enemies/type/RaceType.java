package mobi.sr.logic.race.enemies.type;

import java.util.ArrayList;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.common.proto.compiled.Enemy;
import mobi.sr.common.proto.compiled.RaceEnums;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.race.RaceResult;

/* JADX INFO: loaded from: classes3.dex */
public class RaceType implements IEnemyType {
    private int raceCount = 0;
    private List<RaceResult> raceLog = new ArrayList();
    private List<CarUpgrade> loot = new ArrayList();

    @Override // mobi.sr.logic.race.enemies.type.IEnemyType
    public List<RaceResult> getRaceLog() {
        return this.raceLog;
    }

    @Override // mobi.sr.logic.race.enemies.type.IEnemyType
    public void add(RaceResult result) throws GameException {
        if (!isCanRace()) {
            throw new GameException(Error.CANT_RACE);
        }
        this.raceCount++;
        this.raceLog.add(result);
    }

    @Override // mobi.sr.logic.race.enemies.type.IEnemyType
    public boolean isCanRace() {
        return this.raceCount < 3;
    }

    @Override // mobi.sr.logic.race.enemies.type.IEnemyType
    public void setRaceCount(int raceCount) {
        this.raceCount = raceCount;
    }

    @Override // mobi.sr.logic.race.enemies.type.IEnemyType
    public int getRaceCount() {
        return this.raceCount;
    }

    @Override // mobi.sr.logic.race.enemies.type.IEnemyType
    public List<CarUpgrade> getLoot() {
        return this.loot;
    }

    @Override // mobi.sr.logic.race.enemies.type.IEnemyType
    public void setLoot(List<CarUpgrade> loot) {
        this.loot = loot;
    }

    @Override // mobi.sr.logic.race.enemies.type.IEnemyType
    public int getPlaceInTop() {
        return -1;
    }

    @Override // mobi.sr.logic.race.enemies.type.IEnemyType
    public void setPlaceInTop(int place) {
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Enemy.EnemyTypeProto proto) {
        reset();
        this.raceCount = proto.getRaceCount();
        List<RaceEnums.RaceResultProto> races = proto.getRacesList();
        for (RaceEnums.RaceResultProto raceResultProto : races) {
            this.raceLog.add(RaceResult.valueOf(raceResultProto.toString()));
        }
        List<mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto> lootList = proto.getLootList();
        for (mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto carUpgradeProto : lootList) {
            this.loot.add(CarUpgrade.newInstance(carUpgradeProto));
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Enemy.EnemyTypeProto toProto() {
        Enemy.EnemyTypeProto.Builder builder = Enemy.EnemyTypeProto.newBuilder();
        builder.setRaceCount(this.raceCount);
        for (CarUpgrade carUpgrade : this.loot) {
            builder.addLoot(carUpgrade.toProto());
        }
        for (RaceResult result : this.raceLog) {
            builder.addRaces(RaceEnums.RaceResultProto.valueOf(result.toString()));
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.raceCount = 0;
        this.raceLog.clear();
    }
}
