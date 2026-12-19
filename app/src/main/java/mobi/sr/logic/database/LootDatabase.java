package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.common.proto.compiled.Loot;
import mobi.sr.logic.loot.LootList;

/* JADX INFO: loaded from: classes3.dex */
public class LootDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, LootList> database;

    static {
        $assertionsDisabled = !LootDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static LootList get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return !database.containsKey(Integer.valueOf(baseId)) ? new LootList(baseId) : database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, LootList> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.LootDatabaseProto proto) {
        database = new HashMap<>();
        List<Loot.LootListProto> items = proto.getItemsList();
        for (Loot.LootListProto baseProto : items) {
            LootList item = new LootList(baseProto.getId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getId()), item);
        }
    }

    public static Database.LootDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.LootDatabaseProto.Builder builder = Database.LootDatabaseProto.newBuilder();
        Collection<LootList> values = database.values();
        for (LootList base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<LootList> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
