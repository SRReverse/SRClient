package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BaseCar;

/* JADX INFO: loaded from: classes3.dex */
public class CarDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseCar> database;

    static {
        $assertionsDisabled = !CarDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseCar get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseCar> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.CarDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseCarProto> items = proto.getItemsList();
        for (Base.BaseCarProto baseCarProto : items) {
            BaseCar item = new BaseCar(baseCarProto.getBaseId());
            item.fromProto(baseCarProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.CarDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.CarDatabaseProto.Builder builder = Database.CarDatabaseProto.newBuilder();
        Collection<BaseCar> values = database.values();
        for (BaseCar baseCar : values) {
            builder.addItems(baseCar.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseCar> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
