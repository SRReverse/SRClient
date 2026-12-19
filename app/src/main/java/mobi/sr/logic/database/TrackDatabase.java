package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.square.common.exception.GameException;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.race.track.BaseTrack;

/* JADX INFO: loaded from: classes3.dex */
public class TrackDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseTrack> database;

    static {
        $assertionsDisabled = !TrackDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseTrack get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseTrack> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.TrackDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseTrackProto> items = proto.getItemsList();
        for (Base.BaseTrackProto baseProto : items) {
            try {
                BaseTrack item = BaseTrack.newInstance(baseProto);
                database.put(Integer.valueOf(item.getBaseId()), item);
            } catch (GameException e) {
                e.printStackTrace();
            }
        }
    }

    public static Database.TrackDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.TrackDatabaseProto.Builder builder = Database.TrackDatabaseProto.newBuilder();
        Collection<BaseTrack> values = database.values();
        for (BaseTrack base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseTrack> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
