package mobi.sr.game.utils.cache;

import com.badlogic.gdx.utils.GdxRuntimeException;
import com.google.common.base.Preconditions;

/* JADX INFO: loaded from: classes3.dex */
public class DataCache implements IDataCache {
    private IDataCacheExceptionHandler exceptionHandler;
    private DataCacheService service;

    DataCache(String name, long ttl, long saveTime, int maxSize, IDataCacheExceptionHandler exceptionHandler) {
        this.service = new DataCacheService(name, ttl, saveTime, maxSize);
        this.exceptionHandler = exceptionHandler;
    }

    private void handleException(Exception ex) {
        if (this.exceptionHandler != null) {
            this.exceptionHandler.handleDataCacheException(ex);
            return;
        }
        throw new GdxRuntimeException(ex);
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public String getName() {
        return this.service.getName();
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public long getTtl() {
        return this.service.getTtl();
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public long getSaveTime() {
        return this.service.getSaveTime();
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public int getMaxSize() {
        return this.service.getMaxSize();
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public void update() {
        try {
            this.service.update();
        } catch (Exception ex) {
            handleException(ex);
        }
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public void putData(String key, byte[] data) {
        Preconditions.checkNotNull(key);
        Preconditions.checkNotNull(data);
        try {
            this.service.putData(key, data);
        } catch (Exception ex) {
            handleException(ex);
        }
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public boolean hasKey(String key) {
        try {
            return this.service.hasKey(key);
        } catch (Exception ex) {
            handleException(ex);
            return false;
        }
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public byte[] getData(String key) {
        try {
            return this.service.getData(key);
        } catch (Exception ex) {
            handleException(ex);
            return null;
        }
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public boolean removeData(String key) {
        try {
            return this.service.removeData(key);
        } catch (Exception ex) {
            handleException(ex);
            return false;
        }
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public void clearCache() {
        try {
            this.service.clearCache();
        } catch (Exception ex) {
            handleException(ex);
        }
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public int getSize() {
        try {
            return this.service.getSize();
        } catch (Exception ex) {
            handleException(ex);
            return 0;
        }
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        try {
            this.service.dispose();
        } catch (Exception ex) {
            handleException(ex);
        }
    }
}
