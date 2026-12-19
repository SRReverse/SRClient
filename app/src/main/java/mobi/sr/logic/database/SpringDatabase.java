package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BaseSpring;

/* JADX INFO: loaded from: classes3.dex */
public class SpringDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseSpring> database;

    static {
        $assertionsDisabled = !SpringDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseSpring get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseSpring> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.SpringDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseSpringProto> items = proto.getItemsList();
        for (Base.BaseSpringProto baseProto : items) {
            BaseSpring item = new BaseSpring(baseProto.getBase().getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.SpringDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.SpringDatabaseProto.Builder builder = Database.SpringDatabaseProto.newBuilder();
        Collection<BaseSpring> values = database.values();
        for (BaseSpring base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseSpring> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
