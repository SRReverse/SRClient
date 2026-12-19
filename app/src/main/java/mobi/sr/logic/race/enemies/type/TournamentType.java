package mobi.sr.logic.race.enemies.type;

import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.sr.common.proto.compiled.Enemy;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.race.RaceResult;

/* JADX INFO: loaded from: classes3.dex */
public class TournamentType implements IEnemyType {
    @Override // mobi.sr.logic.race.enemies.type.IEnemyType
    public List<RaceResult> getRaceLog() {
        return null;
    }

    @Override // mobi.sr.logic.race.enemies.type.IEnemyType
    public void add(RaceResult result) throws GameException {
    }

    @Override // mobi.sr.logic.race.enemies.type.IEnemyType
    public boolean isCanRace() {
        return true;
    }

    @Override // mobi.sr.logic.race.enemies.type.IEnemyType
    public void setRaceCount(int raceCount) {
    }

    @Override // mobi.sr.logic.race.enemies.type.IEnemyType
    public int getRaceCount() {
        return 0;
    }

    @Override // mobi.sr.logic.race.enemies.type.IEnemyType
    public List<CarUpgrade> getLoot() {
        return null;
    }

    @Override // mobi.sr.logic.race.enemies.type.IEnemyType
    public void setLoot(List<CarUpgrade> loot) {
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
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Enemy.EnemyTypeProto toProto() {
        Enemy.EnemyTypeProto.Builder builder = Enemy.EnemyTypeProto.newBuilder();
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }
}
