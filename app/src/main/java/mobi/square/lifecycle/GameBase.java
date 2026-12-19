package mobi.square.lifecycle;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.DelayedRemovalArray;
import com.google.common.base.Preconditions;
import java.util.Locale;
import mobi.square.res.IRequiredAssets;
import mobi.square.res.Resource;

/* JADX INFO: loaded from: classes2.dex */
public abstract class GameBase extends Game implements IRequiredAssets {
    private static final float MAX_DELTA_DEFAULT = 0.1f;
    private Locale locale;
    private ScreenBase screen;
    private float maxDelta = 0.1f;
    private final DelayedRemovalArray<GameBaseListener> listeners = new DelayedRemovalArray<>(0);
    private Array<AssetDescriptor<?>> requiredAssets = new Array<>();

    public abstract Resource getResource();

    @Override // com.badlogic.gdx.ApplicationListener
    public void create() {
    }

    @Override // com.badlogic.gdx.Game, com.badlogic.gdx.ApplicationListener
    public final void render() {
        float delta = Math.min(Gdx.graphics.getDeltaTime(), this.maxDelta);
        render(delta);
    }

    public void render(float delta) {
        if (this.screen != null) {
            this.screen.render(delta);
        }
    }

    public void setLocale(Locale locale) {
        this.locale = locale;
    }

    public Locale getLocale() {
        if (this.locale == null) {
            this.locale = new Locale("en");
        }
        return this.locale;
    }

    public String getLanguage() {
        return getLocale().getLanguage();
    }

    @Override // com.badlogic.gdx.Game
    public ScreenBase getScreen() {
        return this.screen;
    }

    @Override // com.badlogic.gdx.Game
    public void setScreen(Screen screen) {
        if (screen != null && !(screen instanceof ScreenBase)) {
            throw new IllegalArgumentException("screen must be a ScreenBase type");
        }
        super.setScreen(screen);
        this.screen = (ScreenBase) screen;
        notifyOnChangeScreen(this.screen);
    }

    @Override // mobi.square.res.IRequiredAssets
    public Array<AssetDescriptor<?>> getRequiredAssets() {
        return this.requiredAssets;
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

    public float getMaxDelta() {
        return this.maxDelta;
    }

    public void setMaxDelta(float maxDelta) {
        this.maxDelta = maxDelta;
    }

    protected void notifyOnChangeScreen(ScreenBase screen) {
        this.listeners.begin();
        for (int i = 0; i < this.listeners.size; i++) {
            this.listeners.get(i).onChangeScreen(this, screen);
        }
        this.listeners.end();
    }

    public boolean addListener(GameBaseListener listener) {
        Preconditions.checkNotNull(listener);
        if (this.listeners.contains(listener, true)) {
            return false;
        }
        this.listeners.add(listener);
        return true;
    }

    public void removeListener(GameBaseListener listener) {
        Preconditions.checkNotNull(listener);
        this.listeners.removeValue(listener, true);
    }

    public void clearListeners() {
        this.listeners.clear();
    }
}
