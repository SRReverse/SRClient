package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.items.base.BaseTools;

/* JADX INFO: loaded from: classes3.dex */
public class ToolsDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseTools> database;

    static {
        $assertionsDisabled = !ToolsDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseTools get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseTools> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.ToolsDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseToolsProto> items = proto.getItemsList();
        for (Base.BaseToolsProto baseProto : items) {
            BaseTools item = new BaseTools(baseProto.getBase().getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.ToolsDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.ToolsDatabaseProto.Builder builder = Database.ToolsDatabaseProto.newBuilder();
        Collection<BaseTools> values = database.values();
        for (BaseTools base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseTools> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
