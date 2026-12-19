package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import mobi.sr.bank.ExchangeItem;

/* JADX INFO: loaded from: classes3.dex */
public class ExchangeDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<String, ExchangeItem> database;

    static {
        $assertionsDisabled = !ExchangeDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static ExchangeItem get(String purchaseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(purchaseId);
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<String, ExchangeItem> items) {
        database = new HashMap<>(items);
    }

    public static Collection<ExchangeItem> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
