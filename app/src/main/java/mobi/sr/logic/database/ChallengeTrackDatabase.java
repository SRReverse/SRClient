package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.challenge.BaseChallengeTrack;

/* JADX INFO: loaded from: classes3.dex */
public class ChallengeTrackDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseChallengeTrack> database;

    static {
        $assertionsDisabled = !ChallengeTrackDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseChallengeTrack get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseChallengeTrack> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.ChallengeTrackDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseChallengeTrackProto> items = proto.getItemsList();
        for (Base.BaseChallengeTrackProto baseProto : items) {
            BaseChallengeTrack item = new BaseChallengeTrack(baseProto.getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.ChallengeTrackDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.ChallengeTrackDatabaseProto.Builder builder = Database.ChallengeTrackDatabaseProto.newBuilder();
        Collection<BaseChallengeTrack> values = database.values();
        for (BaseChallengeTrack base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseChallengeTrack> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
