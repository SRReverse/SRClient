package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BaseBrakePad;

/* JADX INFO: loaded from: classes3.dex */
public class BrakePadDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseBrakePad> database;

    static {
        $assertionsDisabled = !BrakePadDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseBrakePad get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseBrakePad> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.BrakePadDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseBrakePadProto> items = proto.getItemsList();
        for (Base.BaseBrakePadProto baseProto : items) {
            BaseBrakePad item = new BaseBrakePad(baseProto.getBase().getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.BrakePadDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.BrakePadDatabaseProto.Builder builder = Database.BrakePadDatabaseProto.newBuilder();
        Collection<BaseBrakePad> values = database.values();
        for (BaseBrakePad base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseBrakePad> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
