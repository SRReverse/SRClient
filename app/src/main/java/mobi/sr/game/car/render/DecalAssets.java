package mobi.sr.game.car.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.IntArray;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.logic.GameController;
import mobi.sr.game.res.AssetCache;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.content.FileSystemUtils;
import mobi.sr.logic.car.paint.Decal;

/* JADX INFO: loaded from: classes3.dex */
public class DecalAssets implements Disposable {
    private Map<String, AssetCache.Asset<Texture>> assets;
    private final AssetCache cache;
    private IntArray requests = new IntArray();

    public interface LoadCallback {
        void onImageLoaded(String str);
    }

    public DecalAssets(AssetCache cache) {
        if (cache == null) {
            throw new IllegalArgumentException("cache cannot be null");
        }
        this.cache = cache;
        this.assets = new HashMap();
    }

    public void freeAll() {
        for (int i = 0; i < this.requests.size; i++) {
            SRGame.getInstance().getController().removeListener(this.requests.get(i));
        }
        this.requests.clear();
        for (AssetCache.Asset<Texture> asset : this.assets.values()) {
            this.cache.free(asset);
        }
        this.assets.clear();
    }

    private void reload(List<Decal> decals, final boolean async, long userCarId, final LoadCallback callback) {
        freeAll();
        for (final Decal decal : decals) {
            final String image = decal.isUserDecal() ? decal.getFileName() : decal.getBase().getImage();
            if (!this.assets.containsKey(image)) {
                if (decal.isUserDecal()) {
                    String path = FileSystemUtils.resolveUserDecal(image);
                    boolean exists = Gdx.files.local(path).exists();
                    if (exists) {
                        addAsset(decal, async);
                    } else {
                        final GameController controller = SRGame.getInstance().getController();
                        int request = controller.getUserDecal(userCarId, image, new GdxPackListener() { // from class: mobi.sr.game.car.render.DecalAssets.1
                            @Override // mobi.square.net.IGdxPackListener
                            public void onReceive(Pack pack) {
                                DecalAssets.this.requests.removeValue(pack.getSequence());
                                if (pack.isHasBytes()) {
                                    byte[] data = controller.handleGetUserDecal(pack);
                                    FileSystemUtils.writeUserDecalFile(image, data);
                                    Gdx.app.postRunnable(new Runnable() { // from class: mobi.sr.game.car.render.DecalAssets.1.1
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            DecalAssets.this.addAsset(decal, async);
                                            if (callback != null) {
                                                callback.onImageLoaded(image);
                                            }
                                        }
                                    });
                                }
                            }
                        });
                        this.requests.add(request);
                    }
                } else {
                    addAsset(decal, async);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addAsset(Decal decal, boolean async) {
        String filename;
        String image = decal.isUserDecal() ? decal.getFileName() : decal.getBase().getImage();
        if (decal.isUserDecal()) {
            filename = FileSystemUtils.resolveUserDecal(decal.getFileName());
        } else {
            filename = SRUtils.fixImageName(decal.getBase().getImage());
        }
        AssetCache.Asset<Texture> asset = async ? this.cache.getAsync(filename, Texture.class) : this.cache.getSync(filename, Texture.class);
        this.assets.put(image, asset);
    }

    public void reloadSync(List<Decal> decals, long userCarId, LoadCallback callback) {
        reload(decals, false, userCarId, callback);
    }

    public void reloadAsync(List<Decal> decals, long userCarId, LoadCallback callback) {
        reload(decals, true, userCarId, callback);
    }

    public boolean isLoaded() {
        if (this.requests.size > 0) {
            return false;
        }
        for (AssetCache.Asset<Texture> asset : this.assets.values()) {
            if (!asset.isLoaded()) {
                return false;
            }
        }
        return true;
    }

    public AssetCache.Asset<Texture> getDecalImage(String image) {
        return this.assets.get(image);
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        freeAll();
    }
}
