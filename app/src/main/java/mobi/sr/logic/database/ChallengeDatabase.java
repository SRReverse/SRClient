package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.logic.challenge.BaseChallenge;

/* JADX INFO: loaded from: classes3.dex */
public class ChallengeDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseChallenge> database;

    static {
        $assertionsDisabled = !ChallengeDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseChallenge get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseChallenge> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.ChallengeDatabaseProto proto) {
        database = new HashMap<>();
        List<Base.BaseChallengeProto> items = proto.getItemsList();
        for (Base.BaseChallengeProto baseProto : items) {
            BaseChallenge item = new BaseChallenge(baseProto.getBaseId());
            item.fromProto(baseProto);
            database.put(Integer.valueOf(item.getBaseId()), item);
        }
    }

    public static Database.ChallengeDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.ChallengeDatabaseProto.Builder builder = Database.ChallengeDatabaseProto.newBuilder();
        Collection<BaseChallenge> values = database.values();
        for (BaseChallenge base : values) {
            builder.addItems(base.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseChallenge> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
