package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BaseDifferential;

/* JADX INFO: loaded from: classes3.dex */
public class DifferentialDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseDifferential> database;

    static {
        $assertionsDisabled = !DifferentialDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseDifferential get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseDifferential> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.DifferentialDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseDifferentialProto> items = proto.getItemsList();
        for (Base.BaseDifferentialProto baseProto : items) {
            BaseDifferential item = new BaseDifferential(baseProto.getBase().getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.DifferentialDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.DifferentialDatabaseProto.Builder builder = Database.DifferentialDatabaseProto.newBuilder();
        Collection<BaseDifferential> values = database.values();
        for (BaseDifferential base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseDifferential> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
