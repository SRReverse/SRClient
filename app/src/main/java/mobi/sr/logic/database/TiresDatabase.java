package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BaseTires;

/* JADX INFO: loaded from: classes3.dex */
public class TiresDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseTires> database;

    static {
        $assertionsDisabled = !TiresDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseTires get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseTires> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.TiresDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseTiresProto> items = proto.getItemsList();
        for (Base.BaseTiresProto baseProto : items) {
            BaseTires item = new BaseTires(baseProto.getBase().getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.TiresDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.TiresDatabaseProto.Builder builder = Database.TiresDatabaseProto.newBuilder();
        Collection<BaseTires> values = database.values();
        for (BaseTires base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseTires> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
