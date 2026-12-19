package mobi.sr.game.utils.loader;

import com.badlogic.gdx.assets.AssetDescriptor;
import mobi.square.res.AssetException;
import mobi.square.res.RequiredAssets;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRResource;
import mobi.sr.game.screens.SRScreenBase;

/* JADX INFO: loaded from: classes3.dex */
public class LoadGameAssetsStrategy extends AbstractLoadingStrategy {
    private static final String OPERATION_LOAD_GAME = "OPERATION_LOAD_GAME";
    private boolean assetsLoaded;
    private boolean assetsLoading;
    private SRScreenBase firstScreen;
    private SRGame game;
    private RequiredAssets requiredAssets;

    public LoadGameAssetsStrategy(SRGame game, SRScreenBase firstScreen) {
        if (game == null) {
            throw new IllegalArgumentException("game cannot be null");
        }
        this.game = game;
        this.firstScreen = firstScreen;
        this.assetsLoaded = false;
        this.assetsLoading = false;
    }

    @Override // mobi.sr.game.utils.loader.AbstractLoadingStrategy, mobi.sr.game.utils.loader.ILoadingStrategy
    public void prepare() {
        super.prepare();
        SRResource resource = this.game.getResource();
        this.requiredAssets = new RequiredAssets();
        this.requiredAssets.addRequiredAsset(this.game.getRequiredAssets());
        this.requiredAssets.addRequiredAsset(this.firstScreen.getRequiredAssets());
        for (AssetDescriptor<?> desc : this.requiredAssets.getRequiredAssets()) {
            resource.load(desc);
        }
        this.assetsLoading = true;
        notifyStartOperation(OPERATION_LOAD_GAME);
        setProgress(0.0f);
    }

    @Override // mobi.sr.game.utils.loader.ILoadingStrategy
    public void update(float delta) {
        if (isLoading() && this.assetsLoading) {
            int count = 0;
            int full = this.requiredAssets.getRequiredAssets().size;
            if (full > 0) {
                SRGame game = SRGame.getInstance();
                SRResource resource = game.getResource();
                for (AssetDescriptor<?> desc : this.requiredAssets.getRequiredAssets()) {
                    if (resource.isLoaded(desc.fileName)) {
                        count++;
                    }
                }
                setProgress(count / full);
                if (count == full) {
                    this.assetsLoading = false;
                    this.assetsLoaded = true;
                    return;
                }
                return;
            }
            setProgress(1.0f);
            this.assetsLoading = false;
            this.assetsLoaded = true;
        }
    }

    @Override // mobi.sr.game.utils.loader.AbstractLoadingStrategy, mobi.sr.game.utils.loader.ILoadingStrategy
    public void cancel() {
        super.cancel();
        if (this.assetsLoaded || this.assetsLoading) {
            this.assetsLoading = false;
            this.assetsLoaded = false;
            SRResource resource = this.game.getResource();
            for (AssetDescriptor<?> desc : this.requiredAssets.getRequiredAssets()) {
                if (resource.isLoaded(desc.fileName)) {
                    resource.unload(desc.fileName);
                }
            }
        }
    }

    @Override // mobi.sr.game.utils.loader.AbstractLoadingStrategy
    protected void failed(Exception ex) {
        super.failed(ex);
        if (this.assetsLoaded || this.assetsLoading) {
            this.assetsLoaded = false;
            this.assetsLoaded = false;
            SRResource resource = this.game.getResource();
            for (AssetDescriptor<?> desc : this.requiredAssets.getRequiredAssets()) {
                if (resource.isLoaded(desc.fileName)) {
                    resource.unload(desc.fileName);
                }
            }
        }
    }

    @Override // mobi.sr.game.utils.loader.AbstractLoadingStrategy, mobi.square.res.IAssetExceptionHandler
    public boolean handleAssetError(AssetDescriptor<?> asset, AssetException ex) {
        if (!this.requiredAssets.containsAsset(asset.fileName)) {
            return false;
        }
        if (!isFailed() && (isLoading() || isLoaded())) {
            failed(ex);
        }
        return true;
    }

    @Override // mobi.sr.game.utils.loader.ILoadingStrategy
    public boolean isLoaded() {
        return this.assetsLoaded;
    }
}
