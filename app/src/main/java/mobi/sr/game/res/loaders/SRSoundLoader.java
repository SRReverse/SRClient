package mobi.sr.game.res.loaders;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetLoaderParameters;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import mobi.sr.game.audio.sound.SRSound;

/* JADX INFO: loaded from: classes3.dex */
public class SRSoundLoader extends AsynchronousAssetLoader<SRSound, SRSoundLoader.SoundParameter> {
    private SRSound sound;

    public static class SoundParameter extends AssetLoaderParameters<SRSound> {
    }

    public SRSoundLoader(FileHandleResolver resolver) {
        super(resolver);
    }

    protected Sound getLoadedSound() {
        return this.sound;
    }

    @Override // com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader
    public void loadAsync(AssetManager manager, String fileName, FileHandle file, SoundParameter parameter) {
        Sound source = Gdx.audio.newSound(file);
        this.sound = source != null ? new SRSound(source, fileName) : null;
    }

    @Override // com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader
    public SRSound loadSync(AssetManager manager, String fileName, FileHandle file, SoundParameter parameter) {
        SRSound sound = this.sound;
        this.sound = null;
        return sound;
    }

    @Override // com.badlogic.gdx.assets.loaders.AssetLoader
    public Array<AssetDescriptor> getDependencies(String fileName, FileHandle file, SoundParameter parameter) {
        return null;
    }
}
