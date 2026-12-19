package mobi.square.res;

import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.utils.Array;

/* JADX INFO: loaded from: classes2.dex */
public class RequiredAssets implements IRequiredAssets {
    private final Array<AssetDescriptor<?>> assets = new Array<>();

    @Override // mobi.square.res.IRequiredAssets
    public void addRequiredAsset(AssetDescriptor<?> descriptor) {
        this.assets.add(descriptor);
    }

    public void addRequiredAsset(Array<AssetDescriptor<?>> descriptor) {
        this.assets.addAll(descriptor);
    }

    @Override // mobi.square.res.IRequiredAssets
    public boolean containsAsset(String fileName) {
        for (AssetDescriptor<?> desc : this.assets) {
            if (desc.fileName.equals(fileName)) {
                return true;
            }
        }
        return false;
    }

    @Override // mobi.square.res.IRequiredAssets
    public Array<AssetDescriptor<?>> getRequiredAssets() {
        return this.assets;
    }

    public void clear() {
        this.assets.clear();
    }
}
