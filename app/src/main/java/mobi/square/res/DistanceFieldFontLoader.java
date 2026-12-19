package mobi.square.res;

import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetLoaderParameters;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.assets.loaders.TextureLoader;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

/* JADX INFO: loaded from: classes2.dex */
public class DistanceFieldFontLoader extends AsynchronousAssetLoader<DistanceFieldFont, DistanceFieldFontLoader.DistanceFieldFontParameter> {
    private BitmapFont.BitmapFontData data;

    public DistanceFieldFontLoader(FileHandleResolver resolver) {
        super(resolver);
    }

    @Override // com.badlogic.gdx.assets.loaders.AssetLoader
    public Array<AssetDescriptor> getDependencies(String fileName, FileHandle file, DistanceFieldFontParameter parameter) {
        Array<AssetDescriptor> deps = new Array<>();
        this.data = new BitmapFont.BitmapFontData(file, false);
        for (int i = 0; i < this.data.getImagePaths().length; i++) {
            String path = this.data.getImagePath(i);
            FileHandle resolved = resolve(path);
            TextureLoader.TextureParameter textureParams = new TextureLoader.TextureParameter();
            textureParams.genMipMaps = false;
            textureParams.minFilter = Texture.TextureFilter.Nearest;
            textureParams.magFilter = Texture.TextureFilter.Linear;
            AssetDescriptor descriptor = new AssetDescriptor(resolved, Texture.class, textureParams);
            deps.add(descriptor);
        }
        return deps;
    }

    @Override // com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader
    public void loadAsync(AssetManager manager, String fileName, FileHandle file, DistanceFieldFontParameter parameter) {
    }

    @Override // com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader
    public DistanceFieldFont loadSync(AssetManager manager, String fileName, FileHandle file, DistanceFieldFontParameter parameter) {
        int n = this.data.getImagePaths().length;
        Array<TextureRegion> regs = new Array<>(n);
        for (int i = 0; i < n; i++) {
            regs.add(new TextureRegion((Texture) manager.get(this.data.getImagePath(i), Texture.class)));
        }
        DistanceFieldFont font = new DistanceFieldFont(this.data, regs, false);
        if (parameter != null) {
            font.setDistanceFieldSmoothing(parameter.distanceFieldSmoothing);
        } else {
            font.setDistanceFieldSmoothing(1.0f);
        }
        return font;
    }

    public static class DistanceFieldFontParameter extends AssetLoaderParameters<DistanceFieldFont> {
        public float distanceFieldSmoothing;

        public DistanceFieldFontParameter() {
            this(1.0f);
        }

        public DistanceFieldFontParameter(float distanceFieldSmoothing) {
            this.distanceFieldSmoothing = distanceFieldSmoothing;
        }
    }
}
