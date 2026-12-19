package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BaseTurbo2;

/* JADX INFO: loaded from: classes3.dex */
public class Turbo2Database {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseTurbo2> database;

    static {
        $assertionsDisabled = !Turbo2Database.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseTurbo2 get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseTurbo2> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.Turbo2DatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseTurbo2Proto> items = proto.getItemsList();
        for (Base.BaseTurbo2Proto baseProto : items) {
            BaseTurbo2 item = new BaseTurbo2(baseProto.getBase().getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.Turbo2DatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.Turbo2DatabaseProto.Builder builder = Database.Turbo2DatabaseProto.newBuilder();
        Collection<BaseTurbo2> values = database.values();
        for (BaseTurbo2 base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseTurbo2> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
