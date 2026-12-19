package mobi.sr.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetDescriptor;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.IDataListener;
import mobi.square.common.net.Pack;
import mobi.square.common.net.connector.IConnectorListener;
import mobi.square.lifecycle.ScreenBase;
import mobi.square.net.GdxConnectionListener;
import mobi.square.net.IGdxConnectionListener;
import mobi.square.res.AssetException;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.game.utils.ISRExceptionHandler;

/* JADX INFO: loaded from: classes3.dex */
public abstract class SRScreenBase extends ScreenBase implements IGdxConnectionListener, ISRExceptionHandler {
    private boolean connectionListenersAdded;
    private final SRGame game;
    private final GdxConnectionListener listener;
    private boolean manuallyAddConnectionListeners;

    @Override // mobi.square.lifecycle.ScreenBase
    public abstract SRStageBase getStage();

    public SRScreenBase(SRGame parent) {
        this(parent, false);
    }

    public SRScreenBase(SRGame parent, boolean manuallyAddConnectionListeners) {
        super(parent);
        this.listener = new GdxConnectionListener(this);
        this.manuallyAddConnectionListeners = manuallyAddConnectionListeners;
        this.game = parent;
    }

    @Override // mobi.square.lifecycle.ScreenBase
    public SRGame getParent() {
        return this.game;
    }

    @Override // mobi.square.lifecycle.ScreenBase
    public void init() {
        super.init();
        if (!this.manuallyAddConnectionListeners && !this.connectionListenersAdded) {
            addConnectionListeners();
        }
    }

    @Override // mobi.square.lifecycle.ScreenBase, com.badlogic.gdx.Screen
    public void dispose() {
        super.dispose();
        if (!this.manuallyAddConnectionListeners && this.connectionListenersAdded) {
            removeConnectionListeners();
        }
    }

    public void setDirectListener(IGdxConnectionListener directListener) {
        this.listener.setDirectListener(directListener);
    }

    public final boolean isConnectionListenersAdded() {
        return this.connectionListenersAdded;
    }

    public final void addConnectionListeners() {
        if (this.connectionListenersAdded) {
            throw new IllegalArgumentException("listeners already added");
        }
        Gdx.app.debug(getClass().getSimpleName(), "addConnectionListeners");
        this.connectionListenersAdded = true;
        SRGame.getInstance().getConnector().addListener((IConnectorListener) this.listener);
        SRGame.getInstance().getConnector().addListener((IDataListener) this.listener);
    }

    public final void removeConnectionListeners() {
        if (!this.connectionListenersAdded) {
            throw new IllegalArgumentException("listeners already removed");
        }
        this.connectionListenersAdded = false;
        Gdx.app.debug(getClass().getSimpleName(), "removeConnectionListeners");
        SRGame.getInstance().getConnector().removeListener((IConnectorListener) this.listener);
        SRGame.getInstance().getConnector().removeListener((IDataListener) this.listener);
    }

    @Override // mobi.square.net.IGdxConnectionListener
    public void onConnected() {
        if (!isDisposed()) {
            getStage().onConnected();
        }
    }

    @Override // mobi.square.net.IGdxConnectionListener
    public void onReceive(Pack pack) {
        if (!isDisposed()) {
            getStage().onReceive(pack);
        }
    }

    @Override // mobi.square.net.IGdxConnectionListener
    public void onError(Exception e) {
        if (!isDisposed()) {
            getStage().onError(e);
        }
    }

    @Override // mobi.square.net.IGdxConnectionListener
    public void onDisconnected() {
        if (!isDisposed()) {
            getStage().onDisconnected();
        }
    }

    public boolean handleException(Exception ex) {
        return handleException(ex, true);
    }

    @Override // mobi.sr.game.utils.ISRExceptionHandler
    public boolean handleException(Exception ex, boolean isCritical) {
        if (isDisposed()) {
            return false;
        }
        return getStage().handleException(ex, isCritical);
    }

    @Override // mobi.sr.game.utils.ISRExceptionHandler
    public boolean handleGameException(GameException ex, boolean isServer) {
        if (isDisposed()) {
            return false;
        }
        return getStage().handleGameException(ex, isServer);
    }

    @Override // mobi.square.res.IAssetExceptionHandler
    public boolean handleAssetError(AssetDescriptor<?> asset, AssetException ex) {
        if (isDisposed()) {
            return false;
        }
        return getStage().handleAssetError(asset, ex);
    }
}
