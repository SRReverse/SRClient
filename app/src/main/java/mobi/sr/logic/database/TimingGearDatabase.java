package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BaseTimingGear;

/* JADX INFO: loaded from: classes3.dex */
public class TimingGearDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseTimingGear> database;

    static {
        $assertionsDisabled = !TimingGearDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseTimingGear get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseTimingGear> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.TimingGearDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseTimingGearProto> items = proto.getItemsList();
        for (Base.BaseTimingGearProto baseProto : items) {
            BaseTimingGear item = new BaseTimingGear(baseProto.getBase().getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.TimingGearDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.TimingGearDatabaseProto.Builder builder = Database.TimingGearDatabaseProto.newBuilder();
        Collection<BaseTimingGear> values = database.values();
        for (BaseTimingGear base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseTimingGear> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
