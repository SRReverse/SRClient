package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BaseTurbo1;

/* JADX INFO: loaded from: classes3.dex */
public class Turbo1Database {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseTurbo1> database;

    static {
        $assertionsDisabled = !Turbo1Database.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseTurbo1 get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseTurbo1> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.Turbo1DatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseTurbo1Proto> items = proto.getItemsList();
        for (Base.BaseTurbo1Proto baseProto : items) {
            BaseTurbo1 item = new BaseTurbo1(baseProto.getBase().getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.Turbo1DatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.Turbo1DatabaseProto.Builder builder = Database.Turbo1DatabaseProto.newBuilder();
        Collection<BaseTurbo1> values = database.values();
        for (BaseTurbo1 base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseTurbo1> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
