package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BaseTransmission;

/* JADX INFO: loaded from: classes3.dex */
public class TransmissionDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseTransmission> database;

    static {
        $assertionsDisabled = !TransmissionDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseTransmission get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseTransmission> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.TransmissionDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseTransmissionProto> items = proto.getItemsList();
        for (Base.BaseTransmissionProto baseProto : items) {
            BaseTransmission item = new BaseTransmission(baseProto.getBase().getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.TransmissionDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.TransmissionDatabaseProto.Builder builder = Database.TransmissionDatabaseProto.newBuilder();
        Collection<BaseTransmission> values = database.values();
        for (BaseTransmission base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseTransmission> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
