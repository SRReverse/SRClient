package mobi.square.lifecycle;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Array;
import mobi.square.res.IRequiredAssets;

/* JADX INFO: loaded from: classes2.dex */
public abstract class ScreenBase implements Screen, IRequiredAssets {
    private GameBase parent;
    private Color clearColor = new Color(0.0f, 0.0f, 0.0f, 1.0f);
    private Array<AssetDescriptor<?>> requiredAssets = new Array<>();
    private boolean disposed = false;

    public abstract StageBase getStage();

    public ScreenBase(GameBase parent) {
        this.parent = parent;
    }

    public void init() {
    }

    @Override // com.badlogic.gdx.Screen
    public void show() {
        Gdx.input.setInputProcessor(getInputProcessor());
        getStage().onShow();
    }

    @Override // com.badlogic.gdx.Screen
    public void render(float delta) {
        getStage().act(delta);
        Gdx.gl.glClearColor(this.clearColor.r, this.clearColor.g, this.clearColor.b, this.clearColor.a);
        Gdx.gl.glClear(16640);
        getStage().draw();
    }

    @Override // com.badlogic.gdx.Screen
    public void resize(int width, int height) {
        getStage().getViewport().update(width, height, true);
        getStage().onResize();
    }

    @Override // com.badlogic.gdx.Screen
    public void pause() {
    }

    @Override // com.badlogic.gdx.Screen
    public void resume() {
    }

    @Override // com.badlogic.gdx.Screen
    public void hide() {
        getStage().onHide();
    }

    public boolean isDisposed() {
        return this.disposed;
    }

    @Override // com.badlogic.gdx.Screen
    public void dispose() {
        getStage().dispose();
        this.disposed = true;
    }

    public GameBase getParent() {
        return this.parent;
    }

    @Override // mobi.square.res.IRequiredAssets
    public void addRequiredAsset(AssetDescriptor<?> descriptor) {
        this.requiredAssets.add(descriptor);
    }

    @Override // mobi.square.res.IRequiredAssets
    public boolean containsAsset(String fileName) {
        for (AssetDescriptor<?> desc : this.requiredAssets) {
            if (desc.fileName.equals(fileName)) {
                return true;
            }
        }
        return false;
    }

    @Override // mobi.square.res.IRequiredAssets
    public Array<AssetDescriptor<?>> getRequiredAssets() {
        return this.requiredAssets;
    }

    public InputProcessor getInputProcessor() {
        return getStage();
    }

    public Color getClearColor() {
        return this.clearColor;
    }

    public void setClearColor(Color color) {
        this.clearColor.set(color);
    }
}
