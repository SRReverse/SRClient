package mobi.sr.logic.race.enemies;

import com.google.protobuf.InvalidProtocolBufferException;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.race.RaceType;
import mobi.sr.logic.user.UserInfo;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class NetEnemy extends Enemy {
    private NetEnemy(RaceType type) {
        super(type);
    }

    public NetEnemy(long id, UserInfo info, UserCar car, RaceType type) {
        super(id, info, car, type);
    }

    public static NetEnemy valueOf(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        try {
            return newInstance(mobi.sr.common.proto.compiled.Enemy.EnemyProto.parseFrom(bytes));
        } catch (InvalidProtocolBufferException e) {
            return null;
        }
    }

    public static NetEnemy newInstance(mobi.sr.common.proto.compiled.Enemy.EnemyProto proto) {
        RaceType type = RaceType.valueOf(proto.getType().toString());
        NetEnemy instance = new NetEnemy(type);
        instance.setCar(new UserCar(0L, 0));
        instance.setInfo(new UserInfo(-1L));
        instance.fromProto(proto);
        return instance;
    }

    @Override // mobi.sr.logic.race.enemies.Enemy
    public NetEnemy getCopy() {
        return newInstance(toProto());
    }
}
