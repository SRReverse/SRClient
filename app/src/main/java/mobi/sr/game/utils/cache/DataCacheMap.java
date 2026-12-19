package mobi.sr.game.utils.cache;

import com.google.common.base.Preconditions;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;

/* JADX INFO: loaded from: classes3.dex */
public class DataCacheMap {
    public static final int REVISION = 1;
    private HashMap<String, DataCacheEntry> map = new HashMap<>();

    public void put(DataCacheEntry value) {
        Preconditions.checkNotNull(value, "value cannot be null");
        Preconditions.checkNotNull(value.key, "value.key cannot be null");
        Preconditions.checkNotNull(value.name, "value.name cannot be null");
        Preconditions.checkArgument(value.timestamp > 0, "value.timestamp must be > 0");
        this.map.put(value.key, value);
    }

    public void clear() {
        this.map.clear();
    }

    public DataCacheEntry get(String key) {
        return this.map.get(key);
    }

    public int size() {
        return this.map.size();
    }

    public DataCacheEntry remove(String key) {
        return this.map.remove(key);
    }

    public boolean containsKey(String key) {
        return this.map.containsKey(key);
    }

    public Collection<DataCacheEntry> values() {
        return this.map.values();
    }

    public Iterator<DataCacheEntry> iterator() {
        return this.map.values().iterator();
    }

    public DataCacheEntry findOldest() {
        DataCacheEntry entry = null;
        for (DataCacheEntry e : this.map.values()) {
            if (entry == null || e.timestamp < entry.timestamp) {
                entry = e;
            }
        }
        return entry;
    }
}
