package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BaseCamshaft;

/* JADX INFO: loaded from: classes3.dex */
public class CamshaftDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseCamshaft> database;

    static {
        $assertionsDisabled = !CamshaftDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseCamshaft get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseCamshaft> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.CamshaftDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseCamshaftProto> items = proto.getItemsList();
        for (Base.BaseCamshaftProto baseProto : items) {
            BaseCamshaft item = new BaseCamshaft(baseProto.getBase().getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.CamshaftDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.CamshaftDatabaseProto.Builder builder = Database.CamshaftDatabaseProto.newBuilder();
        Collection<BaseCamshaft> values = database.values();
        for (BaseCamshaft base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseCamshaft> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
