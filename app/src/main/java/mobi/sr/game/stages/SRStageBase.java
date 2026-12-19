package mobi.sr.game.stages;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Event;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Timer;
import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.sr.common.proto.compiled.GException;
import mobi.square.lifecycle.ScreenBase;
import mobi.square.lifecycle.StageBase;
import mobi.square.net.IGdxConnectionListener;
import mobi.square.res.AssetException;
import mobi.sr.common.proto.compiled.User;
import mobi.sr.game.SRGame;
import mobi.sr.game.logic.GameController;
import mobi.sr.game.statistics.Statistics;
import mobi.sr.game.ui.LoadingWidget;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.game.ui.help.HelpManager;
import mobi.sr.game.ui.windows.ErrorWindow;
import mobi.sr.game.ui.windows.WindowBase;
import mobi.sr.game.utils.ISRExceptionHandler;

/* JADX INFO: loaded from: classes3.dex */
public abstract class SRStageBase extends StageBase implements IGdxConnectionListener, ISRExceptionHandler, EventListener {
    public static final float DEFAULT_SLEEP_TIME = 3.0f;
    private boolean applySleepTimer;
    private Array<FrameBuffer> buffers;
    private HelpManager helpManager;
    private LoadingWidget loadingWidget;
    private float sleepTime;
    private Array<Object> subscribers;
    private Timer.Task task;
    private static final String TAG = SRStageBase.class.getSimpleName();

    public abstract void handlePostCriticalError(Exception exc);

    public abstract void handlePostCriticalError(GameException gameException);

    public abstract void handlePostError(Exception exc);

    public abstract void handlePostError(GameException gameException);

    public SRStageBase(ScreenBase parent) {
        super(parent);
        this.buffers = new Array<>(false, 16);
        this.subscribers = new Array<>(false, 16);
        this.sleepTime = 0.0f;
        this.applySleepTimer = false;
        this.loadingWidget = LoadingWidget.newInstance();
        this.loadingWidget.setVisible(false);
        this.loadingWidget.setFillParent(true);
        addActor(this.loadingWidget);
        this.helpManager = new HelpManager();
        this.helpManager.bind(this);
        addCaptureListener(this);
    }

    protected void clearWindows() {
        Array<Actor> children = getRoot().getChildren();
        int i = 0;
        int size = children.size;
        while (i < size) {
            if (children.get(i) instanceof WindowBase) {
                children.removeIndex(i);
                i--;
                size--;
            }
            i++;
        }
    }

    protected void schedule(Timer.Task task, float delay) {
        this.task = Timer.schedule(task, delay);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.EventListener
    public boolean handle(Event event) {
        if (this.applySleepTimer || !Gdx.graphics.isContinuousRendering()) {
            updateSleepTime();
            return true;
        }
        return true;
    }

    protected float getSleepTime() {
        return 3.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Stage
    public void act(float delta) {
        if (this.applySleepTimer) {
            this.sleepTime -= delta;
            if (this.sleepTime <= 0.0f) {
                this.applySleepTimer = false;
            }
            Gdx.graphics.setContinuousRendering(this.applySleepTimer);
        }
        super.act(delta);
    }

    private void updateSleepTime() {
        this.sleepTime = getSleepTime();
        this.applySleepTimer = true;
    }

    @Override // mobi.square.lifecycle.StageBase
    public SRGame getGame() {
        return (SRGame) super.getGame();
    }

    public synchronized void showLoading(String string) {
        this.loadingWidget.toFront();
        this.loadingWidget.show(string);
    }

    public void hideLoading() {
        this.loadingWidget.hide();
        handle(null);
    }

    public boolean isLoading() {
        return this.loadingWidget.isVisible();
    }

    public void onConnected() {
        Gdx.app.debug(TAG, "onConnected");
    }

    public void onReceive(Pack pack) {
        if (pack.isError()) {
            handleError(pack);
        }
    }

    public void onDisconnected() {
        Gdx.app.debug(TAG, "onDisconnected");
    }

    public void onError(Exception e) {
        Gdx.app.debug(TAG, "onError");
        handleException(e);
    }

    public final void handleError(Pack pack) {
        if (pack == null) {
            throw new IllegalArgumentException("pack cannot be null");
        }
        if (pack.isOk()) {
            throw new IllegalArgumentException("pack is ok!");
        }
        try {
            GException.GameExceptionProto exceptionProto = GException.GameExceptionProto.parseFrom(pack.readBytes());
            GameException exception = new GameException();
            exception.fromProto(exceptionProto);
            GameController controller = SRGame.getInstance().getController();
            if (pack.isHasBytes() && controller != null) {
                try {
                    User.UserProto proto = User.UserProto.parseFrom(pack.readBytes());
                    controller.updateUser(proto);
                } catch (InvalidProtocolBufferException ex) {
                    handleException(ex);
                }
            }
            if (exception != null) {
                handleGameException(exception, true);
            }
        } catch (Exception ex2) {
            handleException(ex2);
        }
    }

    public final void handleGameException(GameException ex) {
        handleGameException(ex, false);
    }

    public boolean handleGameException(final GameException ex, boolean isServer) {
        if (ex == null) {
            throw new IllegalArgumentException("ex cannot be null");
        }
        if (isLoading()) {
            hideLoading();
        }
        final ErrorWindow errorWindow = new ErrorWindow();
        if (isServer) {
            errorWindow.setErrorMessageServer(ex);
        } else {
            errorWindow.setErrorMessageClient(ex);
        }
        errorWindow.setVisible(false);
        errorWindow.setListener(new ErrorWindow.ErrorWindowListener() { // from class: mobi.sr.game.stages.SRStageBase.1
            @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
            public void closeClicked() {
                errorWindow.hide(new CompleteHandler() { // from class: mobi.sr.game.stages.SRStageBase.1.1
                    @Override // mobi.sr.game.ui.base.CompleteHandler
                    public void onComplete() {
                        errorWindow.remove();
                        if (ex.isCritical()) {
                            SRStageBase.this.handlePostCriticalError(ex);
                        } else {
                            SRStageBase.this.handlePostError(ex);
                        }
                    }
                });
            }
        });
        addActor(errorWindow);
        handle(null);
        errorWindow.show();
        return true;
    }

    public final boolean handleException(Exception ex) {
        return handleException(ex, true);
    }

    public boolean handleException(final Exception ex, final boolean isCritical) {
        if (ex == null) {
            throw new IllegalArgumentException("ex cannot be null");
        }
        if (isLoading()) {
            hideLoading();
        }
        final ErrorWindow errorWindow = new ErrorWindow();
        errorWindow.setErrorMessage(ex);
        errorWindow.setVisible(false);
        errorWindow.setListener(new ErrorWindow.ErrorWindowListener() { // from class: mobi.sr.game.stages.SRStageBase.2
            @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
            public void closeClicked() {
                errorWindow.hide(new CompleteHandler() { // from class: mobi.sr.game.stages.SRStageBase.2.1
                    @Override // mobi.sr.game.ui.base.CompleteHandler
                    public void onComplete() {
                        errorWindow.remove();
                        if (isCritical) {
                            SRStageBase.this.handlePostCriticalError(ex);
                        } else {
                            SRStageBase.this.handlePostError(ex);
                        }
                    }
                });
            }
        });
        addActor(errorWindow);
        handle(null);
        errorWindow.show();
        return true;
    }

    public boolean handleAssetError(final AssetDescriptor<?> asset, final AssetException ex) {
        final ErrorWindow errorWindow = new ErrorWindow();
        errorWindow.setErrorMessage(ex);
        errorWindow.setVisible(false);
        errorWindow.setListener(new ErrorWindow.ErrorWindowListener() { // from class: mobi.sr.game.stages.SRStageBase.3
            @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
            public void closeClicked() {
                errorWindow.hide(new CompleteHandler() { // from class: mobi.sr.game.stages.SRStageBase.3.1
                    @Override // mobi.sr.game.ui.base.CompleteHandler
                    public void onComplete() {
                        errorWindow.remove();
                        SRStageBase.this.handlePostAssetError(asset, ex);
                    }
                });
            }
        });
        addActor(errorWindow);
        handle(null);
        errorWindow.show();
        return true;
    }

    public void handlePostAssetError(AssetDescriptor<?> asset, AssetException ex) {
        Statistics.assetsError();
        Gdx.app.exit();
    }

    @Override // mobi.square.lifecycle.StageBase
    public void onShow() {
        super.onShow();
    }

    public HelpManager getHelpManager() {
        return this.helpManager;
    }

    public void post(Object event) {
        SRGame.getInstance().getGlobalBus().post(event).now();
    }

    public void postAsync(Object event) {
        SRGame.getInstance().getGlobalBus().post(event).asynchronously();
    }

    public void subscribe(Object listener) {
        if (!this.subscribers.contains(listener, true)) {
            this.subscribers.add(listener);
            SRGame.getInstance().getGlobalBus().subscribe(listener);
        }
    }

    public void unsubscribe(Object listener) {
        if (this.subscribers.removeValue(listener, true)) {
            SRGame.getInstance().getGlobalBus().unsubscribe(listener);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Stage, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        super.dispose();
        removeCaptureListener(this);
        for (Object subscriber : this.subscribers) {
            SRGame.getInstance().getGlobalBus().unsubscribe(subscriber);
        }
        this.subscribers.clear();
        Array<Actor> actors = getActors();
        for (Actor actor : actors) {
            dispose(actor);
        }
        for (int i = 0; i < this.buffers.size; i++) {
            this.buffers.get(i).dispose();
        }
        this.buffers.clear();
        if (this.helpManager != null) {
            this.helpManager.dispose();
            this.helpManager = null;
        }
        if (this.task != null) {
            this.task.cancel();
        }
        Gdx.graphics.setContinuousRendering(true);
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void dispose(Actor actor) {
        if (actor instanceof Group) {
            Array<Actor> actors = ((Group) actor).getChildren();
            for (int i = 0; i < actors.size; i++) {
                dispose(actors.get(i));
            }
        }
        if (actor instanceof Disposable) {
            ((Disposable) actor).dispose();
        }
    }

    public FrameBuffer newFrameBuffer(Pixmap.Format format, int width, int height) {
        FrameBuffer buffer = SRGame.getInstance().newFrameBuffer(format, width, height);
        this.buffers.add(buffer);
        return buffer;
    }

    public void disposeFrameBuffer(FrameBuffer buffer) {
        this.buffers.removeValue(buffer, true);
        SRGame.getInstance().disposeFrameBuffer(buffer);
    }

    public String getName() {
        return "";
    }

    public void setScrollingDisabled(boolean disable) {
        setScrollingDisabled(getRoot(), disable);
    }

    private void setScrollingDisabled(Actor actor, boolean disable) {
        if (actor instanceof SRScrollPane) {
            ((SRScrollPane) actor).setEnabled(!disable);
        }
        if (actor instanceof Group) {
            Array<Actor> children = ((Group) actor).getChildren();
            for (int i = 0; i < children.size; i++) {
                setScrollingDisabled(children.get(i), disable);
            }
        }
    }
}
