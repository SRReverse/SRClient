package mobi.sr.game.res.loaders;

import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetLoaderParameters;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import mobi.sr.game.graphics.CarAtlas;

/* JADX INFO: loaded from: classes3.dex */
public class CarAtlasLoader extends AsynchronousAssetLoader<CarAtlas, CarAtlasLoader.CarArlasLoaderParams> {
    private CarAtlas.CarAtlasInfo info;

    public static class CarArlasLoaderParams extends AssetLoaderParameters<CarAtlas> {
    }

    public CarAtlasLoader(FileHandleResolver resolver) {
        super(resolver);
    }

    @Override // com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader
    public void loadAsync(AssetManager manager, String fileName, FileHandle file, CarArlasLoaderParams parameter) {
    }

    @Override // com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader
    public CarAtlas loadSync(AssetManager manager, String fileName, FileHandle file, CarArlasLoaderParams parameter) {
        TextureAtlas atlas = (TextureAtlas) manager.get(file.parent().child(this.info.getAtlas()).path());
        return new CarAtlas(atlas, this.info);
    }

    @Override // com.badlogic.gdx.assets.loaders.AssetLoader
    public Array<AssetDescriptor> getDependencies(String fileName, FileHandle file, CarArlasLoaderParams parameter) {
        Array<AssetDescriptor> deps = new Array<>(1);
        Json json = new Json();
        this.info = (CarAtlas.CarAtlasInfo) json.fromJson(CarAtlas.CarAtlasInfo.class, file);
        deps.add(new AssetDescriptor(file.parent().child(this.info.getAtlas()), TextureAtlas.class));
        return deps;
    }
}
