package mobi.sr.game.res;

import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Timer;
import com.google.common.base.MoreObjects;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import mobi.square.res.Resource;
import mobi.sr.game.SRGame;

/* JADX INFO: loaded from: classes3.dex */
public class AssetCache implements Disposable {
    public static final int MAX_ASSET_CACHED_DEFAULT = 3;
    public static final float TIME_FLUSH = 10.0f;
    public static final float TIME_LIFE_DEFAULT = 180.0f;
    private HashMap<String, Asset<?>> assets;
    private LinkedList<Asset<?>> cached;
    private int maxAssetCached;
    private final Resource resource;
    private float timeLife;
    private Timer.Task taskFlush = new Timer.Task() { // from class: mobi.sr.game.res.AssetCache.1
        @Override // com.badlogic.gdx.utils.Timer.Task, java.lang.Runnable
        public void run() {
            AssetCache.this.flush();
        }
    };

    public AssetCache(Resource resource) {
        if (resource == null) {
            throw new IllegalArgumentException("resource cannot be null");
        }
        this.resource = resource;
        this.assets = new HashMap<>();
        this.cached = new LinkedList<>();
        this.timeLife = 180.0f;
        this.maxAssetCached = 3;
        Timer.schedule(this.taskFlush, 10.0f, 10.0f);
    }

    private Asset<?> pullCachedAsset(String fileName) {
        Iterator<Asset<?>> iterator = this.cached.descendingIterator();
        while (iterator.hasNext()) {
            Asset<?> next = iterator.next();
            if (next.fileName.equals(fileName)) {
                iterator.remove();
                return next;
            }
        }
        return null;
    }

    public <T> Asset<T> getAsync(String fileName, Class<T> clazz) {
        return get(fileName, clazz, false);
    }

    public <T> Asset<T> getSync(String fileName, Class<T> clazz) {
        return get(fileName, clazz, true);
    }

    /* JADX WARN: Multi-variable type inference failed */
    private <T> Asset<T> get(String str, Class<T> cls, boolean z) {
        Asset<?> asset;
        if (this.assets.containsKey(str)) {
            Asset<T> asset2 = (Asset) this.assets.get(str);
            ((Asset) asset2).refCount++;
            if (z && !asset2.isLoaded()) {
                this.resource.finishLoadingAsset(asset2.fileName);
                return asset2;
            }
            return asset2;
        }
        Asset<T> asset3 = (Asset<T>) pullCachedAsset(str);
        if (asset3 == 0) {
            if (z) {
                asset = new Asset<>(str, this.resource.loadAndGet(str, cls));
            } else {
                asset = new Asset<>(str);
                this.resource.load(str, cls);
            }
            this.assets.put(str, asset);
            if (this.assets.size() + this.cached.size() > this.maxAssetCached && !this.cached.isEmpty()) {
                Asset<?> assetRemoveFirst = this.cached.removeFirst();
                ((Asset) assetRemoveFirst).disposed = true;
                this.resource.unload(assetRemoveFirst.fileName);
            }
            return asset;
        }
        ((Asset) asset3).refCount = 1;
        this.assets.put(str, (Asset<?>) asset3);
        return asset3;
    }

    public void free(Asset<?> asset) {
        if (asset.hasRequest()) {
            SRGame.getInstance().getController().removeListener(asset.getRequest());
            asset.removeRequest();
        }
        free(asset.fileName);
    }

    public void free(String fileName) {
        if (fileName == null) {
            throw new IllegalArgumentException("fileName cannot be null");
        }
        Asset<?> asset = this.assets.get(fileName);
        if (asset == null) {
            throw new IllegalArgumentException(String.format("Asset %s not found!", fileName));
        }
        ((Asset) asset).refCount--;
        if (((Asset) asset).refCount != 0) {
            return;
        }
        ((Asset) asset).removeTime = System.currentTimeMillis();
        this.assets.remove(fileName);
        if (this.assets.size() + this.cached.size() < this.maxAssetCached) {
            this.cached.addLast(asset);
            return;
        }
        if (this.assets.size() + this.cached.size() == this.maxAssetCached && !this.cached.isEmpty()) {
            Asset<?> removed = this.cached.removeFirst();
            ((Asset) removed).disposed = true;
            this.resource.unload(removed.fileName);
            this.cached.addLast(asset);
            return;
        }
        ((Asset) asset).disposed = true;
        this.resource.unload(asset.fileName);
    }

    public void flush() {
        long time = System.currentTimeMillis();
        Iterator<Asset<?>> iterator = this.cached.iterator();
        while (iterator.hasNext()) {
            Asset<?> asset = iterator.next();
            float timeLife = (time - ((Asset) asset).removeTime) / 1000.0f;
            if (timeLife >= 10.0f) {
                iterator.remove();
                ((Asset) asset).disposed = true;
                this.resource.unload(asset.fileName);
            } else {
                return;
            }
        }
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        for (Asset<?> asset : this.assets.values()) {
            ((Asset) asset).disposed = true;
            this.resource.unload(asset.fileName);
        }
        this.assets.clear();
        for (Asset<?> asset2 : this.cached) {
            ((Asset) asset2).disposed = true;
            this.resource.unload(asset2.fileName);
        }
        this.cached.clear();
        this.taskFlush.cancel();
    }

    public float getTimeLife() {
        return this.timeLife;
    }

    public void setTimeLife(float timeLife) {
        this.timeLife = timeLife;
    }

    public int getMaxAssetCached() {
        return this.maxAssetCached;
    }

    public void setMaxAssetCached(int maxAssetCached) {
        if (maxAssetCached < 1) {
            throw new IllegalArgumentException("maxAssetCached must be >= 1");
        }
        this.maxAssetCached = maxAssetCached;
        if (this.assets.size() + this.cached.size() > this.maxAssetCached) {
            if (this.assets.size() >= this.maxAssetCached) {
                for (Asset<?> asset : this.cached) {
                    ((Asset) asset).disposed = true;
                    this.resource.unload(asset.fileName);
                }
                this.cached.clear();
                return;
            }
            int redundant = this.cached.size() - (this.maxAssetCached - this.assets.size());
            for (int i = 0; i < redundant; i++) {
                Asset<?> asset2 = this.cached.removeFirst();
                ((Asset) asset2).disposed = true;
                this.resource.unload(asset2.fileName);
            }
        }
    }

    public String toString() {
        return MoreObjects.toStringHelper(this).add("assets", this.assets.values()).add("cached", this.cached).toString();
    }

    public static <T> Asset<T> reloadSync(AssetCache cache, Asset<T> oldAsset, String fileName, Class<T> clazz) {
        if (oldAsset != null) {
            if (!oldAsset.fileName.equals(fileName)) {
                cache.free((Asset<?>) oldAsset);
            } else {
                return oldAsset;
            }
        }
        if (fileName != null) {
            Asset<T> asset = cache.getSync(fileName, clazz);
            return asset;
        }
        return null;
    }

    public static <T> Asset<T> reloadAsync(AssetCache cache, Asset<T> oldAsset, String fileName, Class<T> clazz) {
        if (oldAsset != null) {
            if (!oldAsset.fileName.equals(fileName)) {
                cache.free((Asset<?>) oldAsset);
            } else {
                return oldAsset;
            }
        }
        if (fileName != null) {
            Asset<T> asset = cache.getAsync(fileName, clazz);
            return asset;
        }
        return null;
    }

    public static boolean isLoaded(Asset<?> asset, boolean nullIsLoaded) {
        if (asset == null) {
            return nullIsLoaded;
        }
        boolean nullIsLoaded2 = asset.isLoaded();
        return nullIsLoaded2;
    }

    public class Asset<T> {
        private T asset;
        private boolean disposed;
        public final String fileName;
        private int refCount;
        private long removeTime;
        private int request;

        private Asset(AssetCache this$0, String fileName) {
            this(fileName, (Object) null);
        }

        private Asset(String fileName, T asset) {
            this.request = -1;
            this.fileName = fileName;
            this.asset = asset;
            this.refCount = 1;
            this.removeTime = 0L;
            this.disposed = false;
        }

        public boolean hasRequest() {
            return getRequest() > -1;
        }

        public void removeRequest() {
            setRequest(-1);
        }

        public int getRequest() {
            return this.request;
        }

        public void setRequest(int request) {
            this.request = request;
        }

        public boolean isLoaded() {
            if (this.disposed) {
                throw new IllegalStateException("Asset was disposed!");
            }
            return this.asset != null || AssetCache.this.resource.isLoaded(this.fileName);
        }

        public T getAsset() {
            if (this.disposed) {
                throw new IllegalStateException("Asset was disposed!");
            }
            if (this.asset == null && AssetCache.this.resource.isLoaded(this.fileName)) {
                this.asset = (T) AssetCache.this.resource.get(this.fileName);
            }
            return this.asset;
        }

        public void free() {
            AssetCache.this.free((Asset<?>) this);
        }

        public boolean isDisposed() {
            return this.disposed;
        }

        public String toString() {
            return String.format("%s (%d)", this.fileName, Integer.valueOf(this.refCount));
        }
    }
}
