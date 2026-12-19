package mobi.sr.game.res.loaders;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetLoaderParameters;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import mobi.sr.game.audio.music.SRMusic;

/* JADX INFO: loaded from: classes3.dex */
public class SRMusicLoader extends AsynchronousAssetLoader<SRMusic, SRMusicLoader.MusicParameter> {
    private SRMusic music;

    public static class MusicParameter extends AssetLoaderParameters<SRMusic> {
    }

    public SRMusicLoader(FileHandleResolver resolver) {
        super(resolver);
    }

    protected Music getLoadedMusic() {
        return this.music;
    }

    @Override // com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader
    public void loadAsync(AssetManager manager, String fileName, FileHandle file, MusicParameter parameter) {
        Music source = Gdx.audio.newMusic(file);
        this.music = source != null ? new SRMusic(source, fileName) : null;
    }

    @Override // com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader
    public SRMusic loadSync(AssetManager manager, String fileName, FileHandle file, MusicParameter parameter) {
        SRMusic music = this.music;
        this.music = null;
        return music;
    }

    @Override // com.badlogic.gdx.assets.loaders.AssetLoader
    public Array<AssetDescriptor> getDependencies(String fileName, FileHandle file, MusicParameter parameter) {
        return null;
    }
}
