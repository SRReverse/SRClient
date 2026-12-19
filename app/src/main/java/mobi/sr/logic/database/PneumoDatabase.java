package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.car.base.BasePneumo;

/* JADX INFO: loaded from: classes3.dex */
public class PneumoDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BasePneumo> database;

    static {
        $assertionsDisabled = !PneumoDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BasePneumo get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BasePneumo> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.PneumoDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BasePneumoProto> items = proto.getItemsList();
        for (Base.BasePneumoProto baseProto : items) {
            BasePneumo item = new BasePneumo(baseProto.getBase().getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.PneumoDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.PneumoDatabaseProto.Builder builder = Database.PneumoDatabaseProto.newBuilder();
        Collection<BasePneumo> values = database.values();
        for (BasePneumo base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BasePneumo> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
