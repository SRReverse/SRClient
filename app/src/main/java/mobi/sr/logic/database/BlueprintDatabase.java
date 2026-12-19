package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.items.base.BaseBlueprint;

/* JADX INFO: loaded from: classes3.dex */
public class BlueprintDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseBlueprint> database;

    static {
        $assertionsDisabled = !BlueprintDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseBlueprint get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseBlueprint> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.BlueprintDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseBlueprintProto> items = proto.getItemsList();
        for (Base.BaseBlueprintProto baseProto : items) {
            BaseBlueprint item = new BaseBlueprint(baseProto.getBase().getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.BlueprintDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.BlueprintDatabaseProto.Builder builder = Database.BlueprintDatabaseProto.newBuilder();
        Collection<BaseBlueprint> values = database.values();
        for (BaseBlueprint base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseBlueprint> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
