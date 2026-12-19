package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BasePart;

/* JADX INFO: loaded from: classes3.dex */
public class PartDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BasePart> database;

    static {
        $assertionsDisabled = !PartDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BasePart get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BasePart> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.PartsDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BasePartsProto> items = proto.getItemsList();
        for (Base.BasePartsProto baseProto : items) {
            BasePart item = new BasePart(baseProto.getBase().getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.PartsDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.PartsDatabaseProto.Builder builder = Database.PartsDatabaseProto.newBuilder();
        Collection<BasePart> values = database.values();
        for (BasePart base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BasePart> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
