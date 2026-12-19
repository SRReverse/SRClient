package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BaseDecal;

/* JADX INFO: loaded from: classes3.dex */
public class DecalDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseDecal> database;

    static {
        $assertionsDisabled = !DecalDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseDecal get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseDecal> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.DecalDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseDecalProto> items = proto.getItemsList();
        for (Base.BaseDecalProto baseProto : items) {
            BaseDecal item = new BaseDecal(baseProto.getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.DecalDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.DecalDatabaseProto.Builder builder = Database.DecalDatabaseProto.newBuilder();
        Collection<BaseDecal> values = database.values();
        for (BaseDecal base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseDecal> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
