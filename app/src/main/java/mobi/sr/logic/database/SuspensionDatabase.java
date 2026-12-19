package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BaseSuspension;

/* JADX INFO: loaded from: classes3.dex */
public class SuspensionDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseSuspension> database;

    static {
        $assertionsDisabled = !SuspensionDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseSuspension get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseSuspension> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.SuspensionDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseSuspensionProto> items = proto.getItemsList();
        for (Base.BaseSuspensionProto baseProto : items) {
            BaseSuspension item = new BaseSuspension(baseProto.getBase().getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.SuspensionDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.SuspensionDatabaseProto.Builder builder = Database.SuspensionDatabaseProto.newBuilder();
        Collection<BaseSuspension> values = database.values();
        for (BaseSuspension base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseSuspension> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
