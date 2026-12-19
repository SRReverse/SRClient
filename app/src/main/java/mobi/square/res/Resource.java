package mobi.square.res;

import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetErrorListener;
import com.badlogic.gdx.assets.AssetLoaderParameters;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.AssetLoader;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.assets.loaders.TextureLoader;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ObjectSet;
import java.util.Locale;
import mobi.sr.game.SRConfig;
import mobi.sr.game.graphics.CarAtlas;

/* JADX INFO: loaded from: classes2.dex */
public class Resource implements Disposable {
    private Locale locale;
    private AssetManager manager;
    private static final String TAG = Resource.class.getSimpleName();

    public Resource() {
        this(new InternalFileHandleResolver());
    }

    public Resource(FileHandleResolver resolver) {
        this.locale = null;
        this.manager = new AssetManager(resolver);
        this.manager.setLoader(DistanceFieldFont.class, new DistanceFieldFontLoader(this.manager.getFileHandleResolver()));
        this.manager.setLoader(ShaderProgram.class, new ShaderProgramLoader(this.manager.getFileHandleResolver()));
        this.manager.setLoader(String.class, new TextLoader(this.manager.getFileHandleResolver()));
        this.manager.setLoader(Texture.class, "webp", new WebpTextureLoader(this.manager.getFileHandleResolver()));
        Locale def = Locale.getDefault();
        if (def.getLanguage().equals("ru")) {
            this.locale = new Locale("ru", "RU");
        } else {
            this.locale = new Locale("en", "US");
        }
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (this.manager != null) {
            this.manager.dispose();
            this.manager = null;
        }
        this.locale = null;
    }

    public void finishLoadingAsset(String fileName) {
        this.manager.finishLoadingAsset(fileName);
    }

    public void loadSync(IRequiredAssets requiredAssets) {
        for (AssetDescriptor<?> descriptor : requiredAssets.getRequiredAssets()) {
            this.manager.load(descriptor);
            this.manager.finishLoadingAsset(descriptor.fileName);
        }
    }

    public Array<String> getAssetNames() {
        return this.manager.getAssetNames();
    }

    public boolean isLoaded(String fileName) {
        return this.manager.isLoaded(fileName);
    }

    public boolean isLoaded(String fileName, Class<?> type) {
        return this.manager.isLoaded(fileName, type);
    }

    public <T> void load(String fileName, Class<T> type) {
        this.manager.load(fileName, type);
    }

    public <T> void load(String fileName, Class<T> type, AssetLoaderParameters<T> parameter) {
        this.manager.load(fileName, type, parameter);
    }

    public void load(AssetDescriptor<?> desc) {
        this.manager.load(desc);
    }

    public <T> T loadAndGet(String str, Class<T> cls) {
        if (!getManager().isLoaded(str)) {
            if (cls == Texture.class) {
                TextureLoader.TextureParameter textureParameter = new TextureLoader.TextureParameter();
                textureParameter.minFilter = SRConfig.FILTER_MIN;
                textureParameter.magFilter = SRConfig.FILTER_MAG;
                getManager().load(str, Texture.class, textureParameter);
            } else {
                getManager().load(str, cls);
            }
            getManager().finishLoadingAsset(str);
        } else {
            getManager().setReferenceCount(str, getManager().getReferenceCount(str) + 1);
        }
        return (T) getManager().get(str);
    }

    public boolean update() {
        return this.manager.update();
    }

    public boolean update(int millis) {
        return this.manager.update(millis);
    }

    public void unload(IRequiredAssets requiredAssets) {
        for (AssetDescriptor<?> descriptor : requiredAssets.getRequiredAssets()) {
            this.manager.unload(descriptor.fileName);
        }
    }

    public void unload(String fileName) {
        this.manager.unload(fileName);
    }

    private static void fixFilter(Object res) {
        if (res instanceof TextureAtlas) {
            ObjectSet.ObjectSetIterator<Texture> it = ((TextureAtlas) res).getTextures().iterator();
            while (it.hasNext()) {
                Texture texture = it.next();
                texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            }
            return;
        }
        if (res instanceof Texture) {
            ((Texture) res).setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        } else if (res instanceof CarAtlas) {
            ObjectSet.ObjectSetIterator<Texture> it2 = ((CarAtlas) res).getTextures().iterator();
            while (it2.hasNext()) {
                Texture texture2 = it2.next();
                texture2.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            }
        }
    }

    public <T> T get(AssetDescriptor<T> assetDescriptor) {
        if (assetDescriptor == null) {
            return null;
        }
        return (T) getManager().get(assetDescriptor.fileName, assetDescriptor.type);
    }

    public <T> T get(String str) {
        return (T) getManager().get(str);
    }

    public <T> T get(String str, Class<T> cls) {
        return (T) getManager().get(str, cls);
    }

    public <T> Array<T> getAll(Class<T> type, Array<T> out) {
        return getManager().getAll(type, out);
    }

    public void free(String name) {
        int count = getManager().getReferenceCount(name);
        if (count > 1) {
            getManager().setReferenceCount(name, count - 1);
        } else {
            getManager().unload(name);
        }
    }

    protected AssetManager getManager() {
        return this.manager;
    }

    public Locale getLocale() {
        return this.locale;
    }

    public <T, P extends AssetLoaderParameters<T>> void setLoader(Class<T> type, AssetLoader<T, P> loader) {
        this.manager.setLoader(type, loader);
    }

    public <T, P extends AssetLoaderParameters<T>> void setLoader(Class<T> type, String suffix, AssetLoader<T, P> loader) {
        this.manager.setLoader(type, suffix, loader);
    }

    public FileHandleResolver getFileHandleResolver() {
        return this.manager.getFileHandleResolver();
    }

    public void setErrorListener(AssetErrorListener listener) {
        this.manager.setErrorListener(listener);
    }

    public static <T> AssetDescriptor<T> newAsset(String name, Class<T> clazz) {
        return new AssetDescriptor<>(name, clazz);
    }

    public static <T> AssetDescriptor<T> newAsset(String name, Class<T> clazz, AssetLoaderParameters<T> params) {
        return new AssetDescriptor<>(name, clazz, params);
    }

    public static <T> AssetDescriptor<T> newAsset(AssetDescriptor<T> descriptor, AssetLoaderParameters<T> params) {
        return new AssetDescriptor<>(descriptor.fileName, descriptor.type, params);
    }
}
