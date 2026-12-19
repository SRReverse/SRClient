package mobi.sr.logic.race.enemies;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.ArrayList;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.errors.Error;

/* JADX INFO: loaded from: classes3.dex */
public class UserEnemies implements ProtoConvertor<mobi.sr.common.proto.compiled.Enemy.UserEnemiesProto> {
    static final /* synthetic */ boolean $assertionsDisabled;
    private long carId;
    private List<Enemy> list;

    static {
        $assertionsDisabled = !UserEnemies.class.desiredAssertionStatus();
    }

    public static UserEnemies valueOf(byte[] data) throws InvalidProtocolBufferException, GameException {
        if (data == null) {
            return newInstance();
        }
        UserEnemies instance = newInstance();
        instance.fromProto(mobi.sr.common.proto.compiled.Enemy.UserEnemiesProto.parseFrom(data));
        return instance;
    }

    public static UserEnemies newInstance() {
        UserEnemies instance = new UserEnemies(-1L);
        return instance;
    }

    public static UserEnemies newInstance(long carId) {
        if (!$assertionsDisabled && carId <= 0) {
            throw new AssertionError();
        }
        UserEnemies instance = new UserEnemies(carId);
        return instance;
    }

    private UserEnemies(long carId) {
        this.carId = 0L;
        this.list = null;
        this.carId = carId;
        this.list = new ArrayList();
    }

    public List<Enemy> getList() {
        return this.list;
    }

    public boolean isNeedUpdate(long carId) throws GameException {
        boolean result = true;
        if (this.carId < 0) {
            return true;
        }
        if (carId <= 0) {
            throw new GameException(Error.INVALID_CAR_ID);
        }
        if (carId != getCarId()) {
            return true;
        }
        for (Enemy enemy : this.list) {
            if (enemy.isCanRace()) {
                result = false;
            }
        }
        return this.list.isEmpty() || result;
    }

    public Enemy getEnemyById(long id) {
        for (Enemy enemy : this.list) {
            if (enemy.getId() == id) {
                return enemy;
            }
        }
        return null;
    }

    public synchronized void updateEnemies(List<Enemy> newList) {
        if (this.list == null) {
            throw new IllegalArgumentException("list не должен быть null");
        }
        this.list.clear();
        if (newList.size() > 3) {
            this.list.addAll(newList.subList(0, 3));
        } else {
            this.list.addAll(newList);
        }
    }

    public synchronized void updateEnemy(Enemy enemy) {
        if (enemy != null) {
            for (Enemy _enemy : this.list) {
                if (_enemy.getId() == enemy.getId()) {
                    _enemy.fromProto(enemy.toProto());
                }
            }
        }
    }

    public long getCarId() {
        return this.carId;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Enemy.UserEnemiesProto proto) {
        reset();
        List<mobi.sr.common.proto.compiled.Enemy.EnemyProto> protoList = proto.getListList();
        this.carId = proto.getCarId();
        for (mobi.sr.common.proto.compiled.Enemy.EnemyProto enemyProto : protoList) {
            this.list.add(Enemy.newInstance(enemyProto));
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Enemy.UserEnemiesProto toProto() {
        mobi.sr.common.proto.compiled.Enemy.UserEnemiesProto.Builder builder = mobi.sr.common.proto.compiled.Enemy.UserEnemiesProto.newBuilder();
        builder.setCarId(this.carId);
        for (Enemy enemy : this.list) {
            builder.addList(enemy.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.carId = -1L;
        this.list.clear();
    }
}
