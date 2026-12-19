package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BaseTuning;

/* JADX INFO: loaded from: classes3.dex */
public class TuningDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseTuning> database;

    static {
        $assertionsDisabled = !TuningDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseTuning get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseTuning> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.TuningDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseTuningProto> items = proto.getItemsList();
        for (Base.BaseTuningProto baseProto : items) {
            BaseTuning item = new BaseTuning(baseProto.getBase().getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.TuningDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.TuningDatabaseProto.Builder builder = Database.TuningDatabaseProto.newBuilder();
        Collection<BaseTuning> values = database.values();
        for (BaseTuning base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseTuning> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
