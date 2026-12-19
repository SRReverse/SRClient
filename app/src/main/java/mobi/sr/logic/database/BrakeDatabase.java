package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BaseBrake;

/* JADX INFO: loaded from: classes3.dex */
public class BrakeDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseBrake> database;

    static {
        $assertionsDisabled = !BrakeDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseBrake get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseBrake> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.BrakeDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseBrakeProto> items = proto.getItemsList();
        for (Base.BaseBrakeProto baseProto : items) {
            BaseBrake item = new BaseBrake(baseProto.getBase().getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.BrakeDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.BrakeDatabaseProto.Builder builder = Database.BrakeDatabaseProto.newBuilder();
        Collection<BaseBrake> values = database.values();
        for (BaseBrake base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseBrake> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
