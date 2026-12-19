package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.square.common.exception.GameException;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.common.proto.compiled.Quest;
import mobi.sr.logic.quests.base.BaseQuest;

/* JADX INFO: loaded from: classes3.dex */
public class QuestDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<Integer, BaseQuest> database;

    static {
        $assertionsDisabled = !QuestDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BaseQuest get(int baseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(Integer.valueOf(baseId));
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<Integer, BaseQuest> items) {
        database = new HashMap<>(items);
    }

    public static synchronized void initDatabase(Database.QuestDatabaseProto proto) {
        database = new HashMap<>();
        List<Quest.BaseQuestProto> items = proto.getItemsList();
        for (Quest.BaseQuestProto protoItem : items) {
            try {
                BaseQuest item = BaseQuest.newInstance(protoItem);
                database.put(Integer.valueOf(item.getId()), item);
            } catch (GameException e) {
                e.printStackTrace();
            }
        }
    }

    public static Database.QuestDatabaseProto toProto() {
        if (!$assertionsDisabled && database == null) {
            throw new AssertionError();
        }
        Database.QuestDatabaseProto.Builder builder = Database.QuestDatabaseProto.newBuilder();
        Collection<BaseQuest> values = database.values();
        for (BaseQuest baseQuest : values) {
            builder.addItems(baseQuest.toProto());
        }
        return builder.build();
    }

    public static Collection<BaseQuest> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
