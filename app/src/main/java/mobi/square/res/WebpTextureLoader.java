package mobi.square.res;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.assets.loaders.TextureLoader;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import mobi.sr.game.SRGame;

/* JADX INFO: loaded from: classes2.dex */
public class WebpTextureLoader extends TextureLoader {
    public WebpTextureLoader(FileHandleResolver resolver) {
        super(resolver);
    }

    @Override // com.badlogic.gdx.assets.loaders.TextureLoader, com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader
    public void loadAsync(AssetManager manager, String fileName, FileHandle file, TextureLoader.TextureParameter parameter) {
    }

    @Override // com.badlogic.gdx.assets.loaders.TextureLoader, com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader
    public Texture loadSync(AssetManager manager, String fileName, FileHandle file, TextureLoader.TextureParameter parameter) {
        if (SRGame.getInstance().getPlatformApi().getContentApi() == null) {
            return new Texture(new Pixmap(1, 1, Pixmap.Format.RGBA8888));
        }
        Texture texture = SRGame.getInstance().getPlatformApi().getContentApi().getTextureFromWebP(file);
        if (parameter != null) {
            texture.setFilter(parameter.minFilter, parameter.magFilter);
            texture.setWrap(parameter.wrapU, parameter.wrapV);
            return texture;
        }
        return texture;
    }
}
