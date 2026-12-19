package mobi.sr.game.utils.cache;

import com.google.common.base.Preconditions;
import mobi.sr.game.utils.IBuilder;

/* JADX INFO: loaded from: classes3.dex */
public class DataCacheBuilder implements IBuilder<DataCache> {
    private String name = "data_cache";
    private long ttl = 86400000;
    private long saveTime = 60000;
    private int maxSize = 100;
    private IDataCacheExceptionHandler exceptionHandler = null;

    private DataCacheBuilder() {
    }

    public static DataCacheBuilder newBuilder() {
        DataCacheBuilder builder = new DataCacheBuilder();
        return builder;
    }

    public String getName() {
        return this.name;
    }

    public DataCacheBuilder setName(String name) {
        this.name = name;
        return this;
    }

    public long getTtl() {
        return this.ttl;
    }

    public DataCacheBuilder setTtl(long ttl) {
        this.ttl = ttl;
        return this;
    }

    public long getSaveTime() {
        return this.saveTime;
    }

    public DataCacheBuilder setSaveTime(long saveTime) {
        this.saveTime = saveTime;
        return this;
    }

    public int getMaxSize() {
        return this.maxSize;
    }

    public DataCacheBuilder setMaxSize(int maxSize) {
        this.maxSize = maxSize;
        return this;
    }

    public IDataCacheExceptionHandler getExceptionHandler() {
        return this.exceptionHandler;
    }

    public DataCacheBuilder setExceptionHandler(IDataCacheExceptionHandler exceptionHandler) {
        this.exceptionHandler = exceptionHandler;
        return this;
    }

    @Override // mobi.sr.game.utils.IBuilder
    public DataCache build() {
        Preconditions.checkNotNull(this.name, "config.name cannot be null");
        Preconditions.checkArgument(!this.name.isEmpty(), "config.name cannot be empty");
        Preconditions.checkArgument(this.ttl > 0, "ttl must be > 0");
        Preconditions.checkArgument(this.saveTime > 0, "saveTime must be > 0");
        Preconditions.checkArgument(this.maxSize > 0, "maxSize must be > 0");
        return new DataCache(this.name, this.ttl, this.saveTime, this.maxSize, this.exceptionHandler);
    }
}
