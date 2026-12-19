package mobi.sr.game.res;

import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetLoaderParameters;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import mobi.square.res.IRequiredAssets;
import mobi.square.res.Resource;
import mobi.sr.game.audio.music.SRMusic;
import mobi.sr.game.audio.sound.SRSound;
import mobi.sr.game.graphics.CarAtlas;
import mobi.sr.game.res.loaders.CarAtlasLoader;
import mobi.sr.game.res.loaders.SRMusicLoader;
import mobi.sr.game.res.loaders.SRSoundLoader;

/* JADX INFO: loaded from: classes3.dex */
public class SRResource extends Resource {
    public SRResource() {
        this(new InternalFileHandleResolver());
    }

    public SRResource(FileHandleResolver resolver) {
        super(resolver);
        setLoader(CarAtlas.class, new CarAtlasLoader(getFileHandleResolver()));
        setLoader(SRSound.class, new SRSoundLoader(getFileHandleResolver()));
        setLoader(SRMusic.class, new SRMusicLoader(getFileHandleResolver()));
    }

    private void checkType(Class<?> type) {
        if (type == Sound.class) {
            throw new IllegalArgumentException("type is Sound");
        }
        if (type == Music.class) {
            throw new IllegalArgumentException("type is Music");
        }
    }

    @Override // mobi.square.res.Resource
    public void load(AssetDescriptor<?> desc) {
        checkType(desc.type);
        super.load(desc);
    }

    @Override // mobi.square.res.Resource
    public <T> void load(String fileName, Class<T> type) {
        checkType(type);
        super.load(fileName, type);
    }

    @Override // mobi.square.res.Resource
    public <T> void load(String fileName, Class<T> type, AssetLoaderParameters<T> parameter) {
        checkType(type);
        super.load(fileName, type, parameter);
    }

    @Override // mobi.square.res.Resource
    public void loadSync(IRequiredAssets requiredAssets) {
        for (AssetDescriptor<?> desc : requiredAssets.getRequiredAssets()) {
            checkType(desc.type);
        }
        super.loadSync(requiredAssets);
    }

    @Override // mobi.square.res.Resource
    public <T> T loadAndGet(String str, Class<T> cls) {
        checkType(cls);
        return (T) super.loadAndGet(str, cls);
    }
}
