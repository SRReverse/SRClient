package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BaseIntake;

/* JADX INFO: loaded from: classes3.dex */
public class IntakeDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseIntake> database;

    static {
        $assertionsDisabled = !IntakeDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseIntake get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseIntake> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.IntakeDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseIntakeProto> items = proto.getItemsList();
        for (Base.BaseIntakeProto baseProto : items) {
            BaseIntake item = new BaseIntake(baseProto.getBase().getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.IntakeDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.IntakeDatabaseProto.Builder builder = Database.IntakeDatabaseProto.newBuilder();
        Collection<BaseIntake> values = database.values();
        for (BaseIntake base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseIntake> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
