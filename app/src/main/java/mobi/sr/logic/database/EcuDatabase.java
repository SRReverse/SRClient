package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BaseECU;

/* JADX INFO: loaded from: classes3.dex */
public class EcuDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseECU> database;

    static {
        $assertionsDisabled = !EcuDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseECU get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseECU> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.EcuDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseECUProto> items = proto.getItemsList();
        for (Base.BaseECUProto baseProto : items) {
            BaseECU item = new BaseECU(baseProto.getBase().getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.EcuDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.EcuDatabaseProto.Builder builder = Database.EcuDatabaseProto.newBuilder();
        Collection<BaseECU> values = database.values();
        for (BaseECU base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseECU> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
