package mobi.sr.game.utils.cache;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;

/* JADX INFO: loaded from: classes3.dex */
public class DataCacheEntrySerializer extends Serializer<DataCacheEntry> {
    @Override // com.esotericsoftware.kryo.Serializer
    public void write(Kryo kryo, Output output, DataCacheEntry object) {
        output.writeString(object.key);
        output.writeString(object.name);
        output.writeLong(object.timestamp);
    }

    @Override // com.esotericsoftware.kryo.Serializer
    public DataCacheEntry read(Kryo kryo, Input input, Class<DataCacheEntry> type) {
        DataCacheEntry instance = new DataCacheEntry();
        instance.key = input.readString();
        instance.name = input.readString();
        instance.timestamp = input.readLong();
        return instance;
    }
}
