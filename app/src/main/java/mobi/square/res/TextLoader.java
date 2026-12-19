package mobi.square.res;

import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetLoaderParameters;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;

/* JADX INFO: loaded from: classes2.dex */
public class TextLoader extends AsynchronousAssetLoader<String, TextLoader.TextLoaderParameters> {
    private String text;

    public static class TextLoaderParameters extends AssetLoaderParameters<String> {
    }

    public TextLoader(FileHandleResolver resolver) {
        super(resolver);
        this.text = null;
    }

    @Override // com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader
    public void loadAsync(AssetManager manager, String fileName, FileHandle file, TextLoaderParameters parameter) {
        this.text = file.readString();
    }

    @Override // com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader
    public String loadSync(AssetManager manager, String fileName, FileHandle file, TextLoaderParameters parameter) {
        String text = this.text;
        this.text = null;
        return text;
    }

    @Override // com.badlogic.gdx.assets.loaders.AssetLoader
    public Array<AssetDescriptor> getDependencies(String fileName, FileHandle file, TextLoaderParameters parameter) {
        return null;
    }
}
