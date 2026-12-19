package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BaseExhaust;

/* JADX INFO: loaded from: classes3.dex */
public class ExhaustDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseExhaust> database;

    static {
        $assertionsDisabled = !ExhaustDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseExhaust get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseExhaust> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.ExhaustDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseExhaustProto> items = proto.getItemsList();
        for (Base.BaseExhaustProto baseProto : items) {
            BaseExhaust item = new BaseExhaust(baseProto.getBase().getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.ExhaustDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.ExhaustDatabaseProto.Builder builder = Database.ExhaustDatabaseProto.newBuilder();
        Collection<BaseExhaust> values = database.values();
        for (BaseExhaust base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseExhaust> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
