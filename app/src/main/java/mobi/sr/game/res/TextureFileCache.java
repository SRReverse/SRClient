package mobi.sr.game.res;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ObjectMap;
import com.google.common.base.MoreObjects;
import mobi.square.utils.IFreeable;
import mobi.square.utils.TimeConst;
import mobi.sr.game.graphics.OnGLThread;
import mobi.sr.game.utils.cache.DataCache;
import mobi.sr.game.utils.cache.DataCacheBuilder;
import mobi.sr.game.utils.cache.IDataCacheExceptionHandler;

/* JADX INFO: loaded from: classes3.dex */
@OnGLThread
public class TextureFileCache implements Disposable, IDataCacheExceptionHandler {
    private static final String DATA_CACHE_NAME = "avatars";
    private ObjectMap<String, CachedTexture> avatars;
    private DataCache cache;
    private ObjectMap<String, CachedTexture> cached;
    private int maxTextures;
    private long timeCachedLife;
    private static final String TAG = TextureFileCache.class.getSimpleName();

    public TextureFileCache(int maxTextures, int maxDatas) {
        if (maxTextures < 1) {
            throw new IllegalArgumentException("maxTextures must be > 0");
        }
        if (maxDatas < 1) {
            throw new IllegalArgumentException("maxDatas must be > 0");
        }
        this.maxTextures = maxTextures;
        this.cache = DataCacheBuilder.newBuilder().setName("textures").setTtl(259200000L).setSaveTime(300000L).setMaxSize(maxDatas).setExceptionHandler(this).build();
        this.avatars = new ObjectMap<>();
        this.cached = new ObjectMap<>();
        this.timeCachedLife = TimeConst.HALF_HOUR_MS;
    }

    private static void validateKey(String key) {
        if (key == null) {
            throw new IllegalArgumentException("key cannot be null");
        }
    }

    private static void validateData(byte[] data) {
        if (data == null) {
            throw new IllegalArgumentException("data cannot be null");
        }
    }

    public void update() {
        this.cache.update();
        long time = System.currentTimeMillis();
        ObjectMap.Values<CachedTexture> iterator = this.cached.values();
        while (iterator.hasNext()) {
            CachedTexture texture = iterator.next();
            if (time > texture.timeCached + this.timeCachedLife) {
                iterator.remove();
                if (texture.texture == null) {
                    Gdx.app.error(TAG, "update: texture.texture already disposed");
                } else {
                    texture.texture.dispose();
                    texture.texture = null;
                }
            }
        }
    }

    private CachedTexture findRemoveCandidate() {
        CachedTexture texture = null;
        ObjectMap.Values<CachedTexture> it = this.cached.values().iterator();
        while (it.hasNext()) {
            CachedTexture t = it.next();
            if (texture == null) {
                texture = t;
            } else if (t.timeCached < texture.timeCached) {
                texture = t;
            }
        }
        return texture;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void free(CachedTexture texture) {
        texture.refCount--;
        if (texture.refCount > 0) {
            return;
        }
        texture.refCount = 0;
        this.avatars.remove(texture.getKey());
        if (this.avatars.size + this.cached.size >= this.maxTextures) {
            CachedTexture candidate = findRemoveCandidate();
            if (candidate != null) {
                this.cached.remove(candidate.getKey());
                if (candidate.texture == null) {
                    Gdx.app.error(TAG, "free: candidate.texture already disposed");
                } else {
                    candidate.texture.dispose();
                    candidate.texture = null;
                }
                texture.timeCached = System.currentTimeMillis();
                this.cached.put(texture.getKey(), texture);
                return;
            }
            if (texture.texture == null) {
                Gdx.app.error(TAG, "free: texture.texture already disposed");
                return;
            } else {
                texture.texture.dispose();
                texture.texture = null;
                return;
            }
        }
        texture.timeCached = System.currentTimeMillis();
        this.cached.put(texture.getKey(), texture);
    }

    public CachedTexture getTexture(String key) {
        if (key == null) {
            return null;
        }
        CachedTexture texture = this.avatars.get(key);
        if (texture == null) {
            CachedTexture texture2 = this.cached.remove(key);
            if (texture2 == null) {
                byte[] bytes = this.cache.getData(key);
                if (bytes == null) {
                    return null;
                }
                try {
                    CachedTexture texture3 = new CachedTexture(key, bytes);
                    try {
                        this.avatars.put(key, texture3);
                        return texture3;
                    } catch (Exception e) {
                        ex = e;
                        Gdx.app.error(TAG, "getTexture", ex);
                        this.cache.removeData(key);
                        return null;
                    }
                } catch (Exception e2) {
                    ex = e2;
                }
            } else {
                texture2.refCount = 1;
                this.avatars.put(key, texture2);
                return texture2;
            }
        } else {
            texture.refCount++;
            return texture;
        }
    }

    public CachedTexture newTexture(String key, byte[] data) {
        CachedTexture texture;
        validateKey(key);
        validateData(data);
        if (this.avatars.containsKey(key)) {
            texture = getTexture(key);
        } else {
            CachedTexture cached = this.cached.remove(key);
            if (cached != null) {
                cached.refCount = 0;
                if (cached.texture == null) {
                    Gdx.app.error(TAG, "newTexture: cached.texture already disposed");
                } else {
                    cached.texture.dispose();
                    cached.texture = null;
                }
            }
            try {
                texture = new CachedTexture(key, data);
                this.avatars.put(key, texture);
            } catch (Exception ex) {
                Gdx.app.error(TAG, "newTexture", ex);
                return getTexture(key);
            }
        }
        try {
            this.cache.putData(key, data);
            return texture;
        } catch (Exception ex2) {
            Gdx.app.error(TAG, "newTexture", ex2);
            return texture;
        }
    }

    public void putData(String key, byte[] data) {
        validateKey(key);
        validateData(data);
        this.cache.putData(key, data);
    }

    public void setTimeCachedLife(long timeCachedLife) {
        if (timeCachedLife <= 0) {
            throw new IllegalArgumentException("timeCachedLife must be > 0");
        }
        this.timeCachedLife = timeCachedLife;
    }

    public long getTimeCachedLife() {
        return this.timeCachedLife;
    }

    public void disposeAllTextures() {
        ObjectMap.Values<CachedTexture> it = this.avatars.values().iterator();
        while (it.hasNext()) {
            CachedTexture texture = it.next();
            texture.refCount = 0;
            texture.texture.dispose();
            texture.texture = null;
        }
        ObjectMap.Values<CachedTexture> it2 = this.cached.values().iterator();
        while (it2.hasNext()) {
            CachedTexture texture2 = it2.next();
            texture2.texture.dispose();
            texture2.texture = null;
        }
        this.avatars.clear();
        this.cached.clear();
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        disposeAllTextures();
        this.cache.dispose();
    }

    @Override // mobi.sr.game.utils.cache.IDataCacheExceptionHandler
    public void handleDataCacheException(Throwable throwable) {
        Gdx.app.error(TAG, "DataCache exception", throwable);
    }

    public class CachedTexture implements IFreeable {
        private String key;
        private int refCount;
        private Texture texture;
        private long timeCached;

        private CachedTexture(String key, byte[] data) throws Throwable {
            if (key == null) {
                throw new IllegalArgumentException("key cannot be null");
            }
            if (data == null) {
                throw new IllegalArgumentException("data cannot be null");
            }
            this.key = key;
            Pixmap pixmap = null;
            try {
                Pixmap pixmap2 = new Pixmap(data, 0, data.length);
                try {
                    this.texture = new Texture(pixmap2, true);
                    this.texture.setFilter(Texture.TextureFilter.MipMap, Texture.TextureFilter.Linear);
                    this.refCount = 1;
                    if (pixmap2 != null) {
                        pixmap2.dispose();
                    }
                } catch (Throwable th) {
                    th = th;
                    pixmap = pixmap2;
                    if (pixmap != null) {
                        pixmap.dispose();
                    }
                    throw th;
                }
            } catch (Throwable th2) {
                th = th2;
            }
        }

        public String getKey() {
            return this.key;
        }

        public Texture getTexture() {
            return this.texture;
        }

        @Override // mobi.square.utils.IFreeable
        public void free() {
            TextureFileCache.this.free(this);
        }

        public boolean isDisposed() {
            return this.texture == null;
        }

        public String toString() {
            return MoreObjects.toStringHelper(this).add("key", this.key).add("refCount", this.refCount).add("timeCached", this.timeCached).toString();
        }
    }
}
