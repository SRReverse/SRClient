package mobi.sr.logic.database;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import mobi.sr.bank.BankItem;

/* JADX INFO: loaded from: classes3.dex */
public class ProjectBankDatabase {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static HashMap<String, BankItem> database;

    static {
        $assertionsDisabled = !ProjectBankDatabase.class.desiredAssertionStatus();
        database = null;
    }

    public static BankItem get(String purchaseId) {
        if ($assertionsDisabled || database != null) {
            return database.get(purchaseId);
        }
        throw new AssertionError();
    }

    public static synchronized void initDatabase(Map<String, BankItem> items) {
        database = new HashMap<>(items);
    }

    public static Collection<BankItem> getCollection() {
        if ($assertionsDisabled || database != null) {
            return database.values();
        }
        throw new AssertionError();
    }
}
