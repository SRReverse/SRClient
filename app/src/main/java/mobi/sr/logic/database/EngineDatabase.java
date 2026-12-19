package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BaseEngine;

/* JADX INFO: loaded from: classes3.dex */
public class EngineDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseEngine> database;

    static {
        $assertionsDisabled = !EngineDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseEngine get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseEngine> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.EngineDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseEngineProto> items = proto.getItemsList();
        for (Base.BaseEngineProto baseProto : items) {
            BaseEngine item = new BaseEngine(baseProto.getBase().getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.EngineDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.EngineDatabaseProto.Builder builder = Database.EngineDatabaseProto.newBuilder();
        Collection<BaseEngine> values = database.values();
        for (BaseEngine base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseEngine> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
