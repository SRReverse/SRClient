package mobi.sr.game.utils.loader;

import com.badlogic.gdx.assets.AssetDescriptor;
import mobi.square.res.AssetException;
import mobi.square.res.IRequiredAssets;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRResource;

/* JADX INFO: loaded from: classes3.dex */
public class LoadScreenStrategy extends AbstractLoadingStrategy {
    private static final String OPERATION_LOAD_ASSETS = "OPERATION_LOAD_ASSETS";
    private IRequiredAssets assets;
    private boolean loaded;

    public LoadScreenStrategy(IRequiredAssets assets) {
        if (assets == null) {
            throw new IllegalArgumentException("screen cannot be null");
        }
        this.assets = assets;
    }

    @Override // mobi.sr.game.utils.loader.AbstractLoadingStrategy, mobi.sr.game.utils.loader.ILoadingStrategy
    public void prepare() {
        super.prepare();
        SRGame game = SRGame.getInstance();
        SRResource resource = game.getResource();
        for (AssetDescriptor<?> desc : this.assets.getRequiredAssets()) {
            resource.load(desc);
        }
        notifyStartOperation(OPERATION_LOAD_ASSETS);
    }

    @Override // mobi.sr.game.utils.loader.ILoadingStrategy
    public void update(float delta) {
        if (isLoading()) {
            int count = 0;
            int full = this.assets.getRequiredAssets().size;
            if (full > 0) {
                SRGame game = SRGame.getInstance();
                SRResource resource = game.getResource();
                for (AssetDescriptor<?> desc : this.assets.getRequiredAssets()) {
                    if (resource.isLoaded(desc.fileName)) {
                        count++;
                    }
                }
                setProgress(count / full);
                if (count == full) {
                    this.loaded = true;
                    return;
                }
                return;
            }
            setProgress(1.0f);
            this.loaded = true;
        }
    }

    @Override // mobi.sr.game.utils.loader.AbstractLoadingStrategy, mobi.sr.game.utils.loader.ILoadingStrategy
    public void cancel() {
        super.cancel();
        this.loaded = false;
        SRGame game = SRGame.getInstance();
        SRResource resource = game.getResource();
        for (AssetDescriptor<?> desc : this.assets.getRequiredAssets()) {
            if (resource.isLoaded(desc.fileName)) {
                resource.unload(desc.fileName);
            }
        }
    }

    @Override // mobi.sr.game.utils.loader.AbstractLoadingStrategy
    protected void failed(Exception ex) {
        super.failed(ex);
        this.loaded = false;
        SRGame game = SRGame.getInstance();
        SRResource resource = game.getResource();
        for (AssetDescriptor<?> desc : this.assets.getRequiredAssets()) {
            if (resource.isLoaded(desc.fileName)) {
                resource.unload(desc.fileName);
            }
        }
    }

    @Override // mobi.sr.game.utils.loader.AbstractLoadingStrategy, mobi.square.res.IAssetExceptionHandler
    public boolean handleAssetError(AssetDescriptor<?> asset, AssetException ex) {
        if (!this.assets.containsAsset(asset.fileName)) {
            return false;
        }
        if (!isFailed() && (isLoading() || isLoaded())) {
            failed(ex);
        }
        return true;
    }

    @Override // mobi.sr.game.utils.loader.ILoadingStrategy
    public boolean isLoaded() {
        return this.loaded;
    }
}
