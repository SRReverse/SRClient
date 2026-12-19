package mobi.square.res;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetLoaderParameters;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.utils.Array;

/* JADX INFO: loaded from: classes2.dex */
public class ShaderProgramLoader extends AsynchronousAssetLoader<ShaderProgram, ShaderProgramLoader.ShaderProgramParameter> {
    private static final String TAG = ShaderProgramLoader.class.getSimpleName();

    public static class ShaderProgramParameter extends AssetLoaderParameters<ShaderProgram> {
    }

    public ShaderProgramLoader(FileHandleResolver resolver) {
        super(resolver);
    }

    @Override // com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader
    public void loadAsync(AssetManager manager, String fileName, FileHandle file, ShaderProgramParameter parameter) {
    }

    @Override // com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader
    public ShaderProgram loadSync(AssetManager manager, String fileName, FileHandle file, ShaderProgramParameter parameter) {
        String vertexShader = (String) manager.get(fileName.concat(".vs"));
        String fragmentShader = (String) manager.get(fileName.concat(".fs"));
        ShaderProgram shaderProgram = new ShaderProgram(vertexShader, fragmentShader);
        if (!shaderProgram.isCompiled()) {
            Gdx.app.error(TAG, String.format("shader %s not compiled!", fileName));
            Gdx.app.error(TAG, shaderProgram.getLog());
            throw new IllegalStateException("shader not compiled! " + shaderProgram.getLog());
        }
        return shaderProgram;
    }

    @Override // com.badlogic.gdx.assets.loaders.AssetLoader
    public Array<AssetDescriptor> getDependencies(String fileName, FileHandle file, ShaderProgramParameter parameter) {
        Array<AssetDescriptor> deps = new Array<>(2);
        deps.add(new AssetDescriptor(fileName + ".vs", String.class));
        deps.add(new AssetDescriptor(fileName + ".fs", String.class));
        return deps;
    }
}
