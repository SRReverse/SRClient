package mobi.sr.game.utils.cache;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import java.util.Collection;

/* JADX INFO: loaded from: classes3.dex */
public class DataCacheMapSerializer extends Serializer<DataCacheMap> {
    @Override // com.esotericsoftware.kryo.Serializer
    public void write(Kryo kryo, Output output, DataCacheMap object) {
        output.writeInt(object.size());
        Collection<DataCacheEntry> values = object.values();
        for (DataCacheEntry entry : values) {
            kryo.writeObject(output, entry);
        }
    }

    @Override // com.esotericsoftware.kryo.Serializer
    public DataCacheMap read(Kryo kryo, Input input, Class<DataCacheMap> type) {
        DataCacheMap instance = new DataCacheMap();
        int size = input.readInt();
        for (int i = 0; i < size; i++) {
            DataCacheEntry entry = (DataCacheEntry) kryo.readObject(input, DataCacheEntry.class);
            instance.put(entry);
        }
        return instance;
    }
}
