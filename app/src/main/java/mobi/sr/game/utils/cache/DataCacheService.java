package mobi.sr.game.utils.cache;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.google.common.base.Preconditions;
import java.util.Iterator;
import mobi.square.common.hash.FAQ6;

/* JADX INFO: loaded from: classes3.dex */
class DataCacheService implements IDataCache {
    private static final int BUFFER_SIZE = 16384;
    private static final String MAP_FILE_NAME = "map.kryobin";
    private static final String ROOT_DIR = "data_cache_v2";
    private FileHandle fileHandleDir;
    private FileHandle fileHandleMap;
    private long lastSaveTime;
    private DataCacheMap map;
    private int maxSize;
    private String name;
    private boolean needsSave;
    private DataCacheEntry oldest;
    private long saveTime;
    private long ttl;
    private static final String TAG = DataCacheService.class.getSimpleName();
    private boolean loaded = false;
    private Kryo kryo = new Kryo();

    DataCacheService(String name, long ttl, long saveTime, int maxSize) {
        this.name = name;
        this.ttl = ttl;
        this.saveTime = saveTime;
        this.maxSize = maxSize;
        this.kryo.register(DataCacheMap.class, new DataCacheMapSerializer());
        this.kryo.register(DataCacheEntry.class, new DataCacheEntrySerializer());
        this.fileHandleDir = Gdx.files.local(ROOT_DIR).child(this.name);
        this.fileHandleMap = this.fileHandleDir.child(MAP_FILE_NAME);
        this.needsSave = false;
        this.lastSaveTime = 0L;
        this.oldest = null;
    }

    private void checkLoaded() throws Exception {
        if (!this.loaded) {
            this.loaded = true;
            readMap();
            update();
        }
    }

    /* JADX WARN: Code duplicated, block: B:35:0x008e A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:40:0x0099 A[Catch: Exception -> 0x0064, all -> 0x006b, TRY_LEAVE, TryCatch #6 {Exception -> 0x0064, blocks: (B:7:0x0017, B:12:0x0046, B:28:0x0082, B:18:0x0060, B:36:0x0090, B:40:0x0099, B:39:0x0095, B:37:0x0093), top: B:57:0x0017, outer: #5 }] */
    /* JADX WARN: Code duplicated, block: B:54:0x0090 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:62:? A[Catch: Exception -> 0x0064, all -> 0x006b, SYNTHETIC, TRY_ENTER, TryCatch #6 {Exception -> 0x0064, blocks: (B:7:0x0017, B:12:0x0046, B:28:0x0082, B:18:0x0060, B:36:0x0090, B:40:0x0099, B:39:0x0095, B:37:0x0093), top: B:57:0x0017, outer: #5 }] */
    private void readMap() {
        Throwable th;
        if (Gdx.app != null) {
            Gdx.app.debug(TAG, "readMap");
        }
        try {
            if (!this.fileHandleMap.exists()) {
                this.map = new DataCacheMap();
                this.oldest = null;
                this.lastSaveTime = System.currentTimeMillis();
                this.needsSave = false;
                return;
            }
            try {
                Input input = new Input(this.fileHandleMap.read(16384));
                Throwable th2 = null;
                try {
                    this.map = (DataCacheMap) this.kryo.readObject(input, DataCacheMap.class);
                    this.oldest = this.map.findOldest();
                    this.lastSaveTime = System.currentTimeMillis();
                    this.needsSave = false;
                    if (input != null) {
                        if (0 != 0) {
                            try {
                                input.close();
                            } catch (Throwable th3) {
                                th2.addSuppressed(th3);
                            }
                        } else {
                            input.close();
                        }
                    }
                    if (this.map == null) {
                        this.map = new DataCacheMap();
                        this.oldest = null;
                        this.lastSaveTime = System.currentTimeMillis();
                        this.needsSave = false;
                    }
                } catch (Throwable th4) {
                    th = th4;
                    th = null;
                    if (input != null) {
                        throw th;
                    }
                    if (th == null) {
                        input.close();
                        throw th;
                    }
                    input.close();
                    throw th;
                }
            } catch (Exception ex) {
                try {
                    this.fileHandleDir.deleteDirectory();
                } catch (Exception e) {
                    ex.addSuppressed(e);
                }
                throw ex;
            }
        } catch (Throwable th5) {
            if (this.map == null) {
                this.map = new DataCacheMap();
                this.oldest = null;
                this.lastSaveTime = System.currentTimeMillis();
                this.needsSave = false;
            }
            throw th5;
        }
    }

    /* JADX WARN: Code duplicated, block: B:26:0x0048 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:31:0x0053 A[Catch: Exception -> 0x0030, TRY_LEAVE, TryCatch #1 {Exception -> 0x0030, blocks: (B:5:0x000d, B:10:0x0027, B:19:0x003c, B:13:0x002c, B:27:0x004a, B:31:0x0053, B:30:0x004f, B:28:0x004d), top: B:39:0x000d, inners: #0, #3 }] */
    /* JADX WARN: Code duplicated, block: B:42:0x004a A[EXC_TOP_SPLITTER, SYNTHETIC] */
    private void saveMap() throws Exception {
        Throwable th;
        if (Gdx.app != null) {
            Gdx.app.debug(TAG, "saveMap");
        }
        try {
            Output output = new Output(this.fileHandleMap.write(false, 16384));
            Throwable th2 = null;
            try {
                this.kryo.writeObject(output, this.map);
                if (output != null) {
                    if (0 == 0) {
                        output.close();
                        return;
                    }
                    try {
                        output.close();
                    } catch (Throwable th3) {
                        th2.addSuppressed(th3);
                    }
                }
            } catch (Throwable th4) {
                try {
                    throw th4;
                } catch (Throwable th5) {
                    th2 = th4;
                    th = th5;
                    if (output != null) {
                        if (th2 != null) {
                            output.close();
                        } else {
                            output.close();
                        }
                    }
                    throw th;
                }
            }
        } catch (Exception ex) {
            this.map.clear();
            try {
                this.fileHandleDir.deleteDirectory();
            } catch (Exception e) {
                ex.addSuppressed(e);
            }
            throw ex;
        }
    }

    private void checkOldest(DataCacheEntry entry) {
        if (this.oldest == null) {
            this.oldest = entry;
        } else if (entry.timestamp < this.oldest.timestamp) {
            this.oldest = entry;
        }
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public String getName() {
        return this.name;
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public long getTtl() {
        return this.ttl;
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public long getSaveTime() {
        return this.saveTime;
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public int getMaxSize() {
        return this.maxSize;
    }

    private void checkDisposed() {
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public void update() throws Exception {
        checkDisposed();
        checkLoaded();
        long time = System.currentTimeMillis();
        if (this.map.size() > this.maxSize) {
            while (this.map.size() > this.maxSize) {
                if (this.oldest == null) {
                    this.oldest = this.map.findOldest();
                }
                if (this.oldest == null) {
                    break;
                }
                String key = this.oldest.key;
                String name = this.oldest.name;
                this.map.remove(key);
                this.oldest = this.map.findOldest();
                this.needsSave = true;
                this.fileHandleDir.child(name).deleteDirectory();
            }
        }
        if (this.oldest != null && (this.oldest.timestamp > time || this.oldest.timestamp + this.ttl < time)) {
            this.oldest = null;
            Iterator<DataCacheEntry> iterator = this.map.iterator();
            while (iterator.hasNext()) {
                DataCacheEntry entry = iterator.next();
                if (entry.timestamp + this.ttl < time) {
                    FileHandle handle = this.fileHandleDir.child(entry.name);
                    if (handle.exists()) {
                        handle.deleteDirectory();
                        iterator.remove();
                        this.needsSave = true;
                    } else {
                        iterator.remove();
                        this.needsSave = true;
                    }
                } else {
                    if (entry.timestamp > time) {
                        entry.timestamp = time;
                        this.needsSave = true;
                    }
                    if (this.oldest == null) {
                        this.oldest = entry;
                    } else if (entry.timestamp < this.oldest.timestamp) {
                        this.oldest = entry;
                    }
                }
            }
        }
        if (this.needsSave && this.lastSaveTime + this.saveTime < time) {
            saveMap();
            this.needsSave = false;
            this.lastSaveTime = System.currentTimeMillis();
        }
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public void putData(String key, byte[] data) throws Exception {
        Preconditions.checkNotNull(key);
        Preconditions.checkNotNull(data);
        checkDisposed();
        checkLoaded();
        removeData(key);
        if (this.map.size() >= this.maxSize) {
            if (this.oldest == null) {
                this.oldest = this.map.findOldest();
            }
            if (this.oldest != null) {
                String oldestKey = this.oldest.key;
                String oldestName = this.oldest.name;
                this.map.remove(oldestKey);
                this.oldest = this.map.findOldest();
                this.needsSave = true;
                FileHandle oldest = this.fileHandleDir.child(oldestName);
                oldest.deleteDirectory();
            }
        }
        DataCacheEntry entry = new DataCacheEntry();
        entry.key = key;
        entry.name = FAQ6.hashFAQ6String(key);
        entry.timestamp = System.currentTimeMillis();
        FileHandle handle = this.fileHandleDir.child(entry.name);
        handle.writeBytes(data, false);
        this.map.put(entry);
        checkOldest(entry);
        this.needsSave = true;
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public boolean hasKey(String key) throws Exception {
        if (key == null) {
            return false;
        }
        checkDisposed();
        checkLoaded();
        return this.map.containsKey(key);
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public byte[] getData(String key) throws Exception {
        if (key == null) {
            return null;
        }
        checkDisposed();
        checkLoaded();
        DataCacheEntry entry = this.map.get(key);
        if (entry == null) {
            return null;
        }
        FileHandle handle = this.fileHandleDir.child(entry.name);
        if (handle.exists()) {
            if (handle.isDirectory()) {
                this.map.remove(key);
                if (this.oldest == entry) {
                    this.oldest = this.map.findOldest();
                }
                this.needsSave = true;
                handle.deleteDirectory();
                return null;
            }
            long time = System.currentTimeMillis();
            if (entry.timestamp + this.ttl < time) {
                this.map.remove(key);
                if (this.oldest == entry) {
                    this.oldest = this.map.findOldest();
                }
                this.needsSave = true;
                handle.deleteDirectory();
                return null;
            }
            entry.timestamp = System.currentTimeMillis();
            if (this.oldest == entry) {
                this.oldest = this.map.findOldest();
            }
            this.needsSave = true;
            return handle.readBytes();
        }
        this.map.remove(key);
        if (this.oldest == entry) {
            this.oldest = this.map.findOldest();
        }
        this.needsSave = true;
        return null;
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public boolean removeData(String key) throws Exception {
        if (key == null) {
            return false;
        }
        checkDisposed();
        checkLoaded();
        DataCacheEntry entry = this.map.remove(key);
        if (entry == null) {
            return false;
        }
        if (this.oldest == entry) {
            this.oldest = this.map.findOldest();
        }
        this.needsSave = true;
        FileHandle handle = this.fileHandleDir.child(entry.name);
        handle.deleteDirectory();
        return true;
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public void clearCache() throws Exception {
        checkDisposed();
        checkLoaded();
        this.map.clear();
        this.oldest = null;
        this.needsSave = true;
        this.fileHandleDir.deleteDirectory();
    }

    @Override // mobi.sr.game.utils.cache.IDataCache
    public int getSize() throws Exception {
        checkDisposed();
        checkLoaded();
        return this.map.size();
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() throws Exception {
        checkDisposed();
        if (this.loaded && this.needsSave) {
            saveMap();
            this.needsSave = false;
            this.lastSaveTime = System.currentTimeMillis();
        }
    }
}
