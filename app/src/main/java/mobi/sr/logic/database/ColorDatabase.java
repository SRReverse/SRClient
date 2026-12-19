package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BaseColor;

/* JADX INFO: loaded from: classes3.dex */
public class ColorDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseColor> database;

    static {
        $assertionsDisabled = !ColorDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseColor get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseColor> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.ColorDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseColorProto> items = proto.getItemsList();
        for (Base.BaseColorProto baseCarProto : items) {
            BaseColor item = new BaseColor(baseCarProto.getBaseId());
            item.fromProto(baseCarProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.ColorDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.ColorDatabaseProto.Builder builder = Database.ColorDatabaseProto.newBuilder();
        Collection<BaseColor> values = database.values();
        for (BaseColor baseCar : values) {
            builder.addItems(baseCar.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseColor> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
