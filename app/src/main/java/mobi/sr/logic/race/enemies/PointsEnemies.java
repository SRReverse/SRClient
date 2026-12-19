package mobi.sr.logic.race.enemies;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;

/* JADX INFO: loaded from: classes3.dex */
public class PointsEnemies implements ProtoConvertor<mobi.sr.common.proto.compiled.Enemy.PointsEnemiesProto> {
    private boolean isNeedUpdate;
    private List<Enemy> list;
    private List<IPointsEnemiesListener> listeners;

    public interface IPointsEnemiesListener {
        void onListChanged(List<Enemy> list);
    }

    public static PointsEnemies valueOf(byte[] data) throws GameException {
        if (data == null) {
            return null;
        }
        try {
            mobi.sr.common.proto.compiled.Enemy.PointsEnemiesProto proto = mobi.sr.common.proto.compiled.Enemy.PointsEnemiesProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static PointsEnemies newInstance(mobi.sr.common.proto.compiled.Enemy.PointsEnemiesProto proto) throws GameException {
        PointsEnemies instance = new PointsEnemies();
        instance.fromProto(proto);
        return instance;
    }

    public PointsEnemies() {
        this.list = null;
        this.isNeedUpdate = true;
        this.listeners = null;
        this.list = new LinkedList();
        this.isNeedUpdate = true;
        this.listeners = new LinkedList();
    }

    public PointsEnemies(List<Enemy> enemies) {
        this.list = null;
        this.isNeedUpdate = true;
        this.listeners = null;
        this.list = enemies;
        this.isNeedUpdate = false;
        this.listeners = new LinkedList();
    }

    public List<Enemy> getList() {
        return this.list;
    }

    public void setList(List<Enemy> list) {
        this.list = list;
    }

    public Enemy getEnemyById(long id) {
        for (Enemy enemy : this.list) {
            if (enemy.getId() == id) {
                return enemy;
            }
        }
        return null;
    }

    public void removeEnemy(long id) {
        Iterator<Enemy> iterator = this.list.iterator();
        while (iterator.hasNext()) {
            Enemy enemy = iterator.next();
            if (enemy.getId() == id) {
                iterator.remove();
            }
        }
    }

    public void updateList(int place) {
        if (!this.isNeedUpdate && !this.list.isEmpty()) {
            boolean listChanged = false;
            Iterator<Enemy> iterator = this.list.iterator();
            while (iterator.hasNext()) {
                Enemy enemy = iterator.next();
                if (enemy.getPlaceInTop() <= place) {
                    iterator.remove();
                    listChanged = true;
                }
            }
            if (this.list.isEmpty()) {
                setNeedUpdate(true);
            }
            if (listChanged) {
                notifyListeners();
            }
        }
    }

    public boolean isNeedUpdate() {
        return this.isNeedUpdate;
    }

    public void setNeedUpdate(boolean isNeedUpdate) {
        this.isNeedUpdate = isNeedUpdate;
    }

    public void addListener(IPointsEnemiesListener listener) {
        this.listeners.add(listener);
    }

    public void removeListener(IPointsEnemiesListener listener) {
        this.listeners.remove(listener);
    }

    public void clearListeners() {
        this.listeners.clear();
    }

    private void notifyListeners() {
        for (IPointsEnemiesListener listener : this.listeners) {
            listener.onListChanged(getList());
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Enemy.PointsEnemiesProto proto) {
        reset();
        List<mobi.sr.common.proto.compiled.Enemy.EnemyProto> protoList = proto.getListList();
        for (mobi.sr.common.proto.compiled.Enemy.EnemyProto enemyProto : protoList) {
            this.list.add(Enemy.newInstance(enemyProto));
        }
        this.isNeedUpdate = proto.getIsNeedUpdate();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Enemy.PointsEnemiesProto toProto() {
        mobi.sr.common.proto.compiled.Enemy.PointsEnemiesProto.Builder builder = mobi.sr.common.proto.compiled.Enemy.PointsEnemiesProto.newBuilder();
        for (Enemy enemy : this.list) {
            builder.addList(enemy.toProto());
        }
        builder.setIsNeedUpdate(this.isNeedUpdate);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.list.clear();
        this.isNeedUpdate = true;
    }
}
