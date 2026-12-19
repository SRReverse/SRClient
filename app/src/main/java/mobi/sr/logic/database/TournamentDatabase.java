package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.tournament.base.BaseTournament;

/* JADX INFO: loaded from: classes3.dex */
public class TournamentDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseTournament> database;

    static {
        $assertionsDisabled = !TournamentDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseTournament get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseTournament> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.TournamentDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseTournamentProto> items = proto.getItemsList();
        for (Base.BaseTournamentProto baseProto : items) {
            BaseTournament item = new BaseTournament(baseProto.getId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getId()), item);
        }
    }

    public static Database.TournamentDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.TournamentDatabaseProto.Builder builder = Database.TournamentDatabaseProto.newBuilder();
        Collection<BaseTournament> values = database.values();
        for (BaseTournament base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseTournament> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
