package mobi.sr.game.stages;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.utils.Array;
import mobi.square.common.exception.ErrorLevel;
import mobi.square.common.exception.GameException;
import mobi.square.lifecycle.ScreenBase;
import mobi.square.res.AssetException;
import mobi.sr.common.errors.Error;
import mobi.sr.game.SRGame;
import mobi.sr.game.screens.LoginScreen;
import mobi.sr.game.screens.SRScreenBase;
import mobi.sr.game.statistics.Statistics;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.windows.ErrorWindow;
import mobi.sr.game.ui.windows.RetryErrorWindow;
import mobi.sr.game.utils.loader.ContentUpdateStrategy;
import mobi.sr.game.utils.loader.ILoadingResultHandler;
import mobi.sr.game.utils.loader.ILoadingStrategy;
import mobi.sr.game.utils.loader.ILoadingStrategyCallback;
import mobi.sr.game.utils.loader.LoadGameAssetsStrategy;
import mobi.sr.game.utils.loader.LoadScreenStrategy;

/* JADX INFO: loaded from: classes3.dex */
public class LoadingStage extends LoadingStageBase implements ILoadingStrategyCallback {
    private boolean cancelled;
    private Exception exception;
    private boolean finished;
    private ILoadingResultHandler handler;
    private boolean notified;
    private State state;
    private Array<ILoadingStrategy> strategies;
    private int strategyIndex;

    public enum State {
        IDLE,
        LOADING,
        CANCELLED,
        FAILED,
        DONE
    }

    public LoadingStage(ScreenBase parent) {
        super(parent);
        this.strategies = new Array<>();
        this.strategyIndex = 0;
        this.state = State.IDLE;
        this.exception = null;
        this.notified = false;
        this.cancelled = false;
        this.finished = false;
    }

    @Override // mobi.sr.game.stages.LoadingStageBase, mobi.sr.game.stages.SRStageBase, com.badlogic.gdx.scenes.scene2d.Stage
    public void act(float delta) {
        super.act(delta);
        if (this.state == State.LOADING) {
            ILoadingStrategy strategy = getCurrent();
            if (strategy != null) {
                if (!strategy.isPrepared()) {
                    strategy.prepare();
                    return;
                }
                if (strategy.isLoading()) {
                    strategy.update(delta);
                    setTargetPercent(strategy.getProgress());
                    setProgressInfo(strategy.getProgressInfo());
                    return;
                } else if (strategy.isLoaded() && isAnimationFinished()) {
                    this.strategyIndex++;
                    return;
                } else {
                    if (strategy.isCancelled() || strategy.isFailed()) {
                    }
                    return;
                }
            }
            if (this.strategies.size > 0 && this.strategyIndex >= this.strategies.size) {
                finishAll();
                this.state = State.DONE;
                notifyHandler();
            }
        }
    }

    private void clearStrategies() {
        cancelAll();
        this.strategies.clear();
        this.strategyIndex = 0;
        this.state = State.IDLE;
    }

    public void addStrategy(ILoadingStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("strategy cannot be null");
        }
        if (strategy == this) {
            throw new IllegalArgumentException("strategy cannot be this");
        }
        if (this.strategies.contains(strategy, true)) {
            throw new IllegalArgumentException("strategy already in batch");
        }
        strategy.setLoadingStrategyCallback(this);
        this.strategies.add(strategy);
    }

    public void load(ILoadingResultHandler handler, ILoadingStrategy... strategies) {
        if (strategies == null) {
            throw new IllegalArgumentException("strategies cannot be null");
        }
        if (strategies.length == 0) {
            throw new IllegalArgumentException("strategies len must be > 0");
        }
        clearWindows();
        clearStrategies();
        for (ILoadingStrategy strategy : strategies) {
            addStrategy(strategy);
        }
        this.state = State.LOADING;
        setPercent(0.0f);
        setOperationName("");
        setProgressInfo("");
        this.handler = handler;
        this.notified = false;
        this.cancelled = false;
        this.finished = false;
    }

    public void loadScreen(final SRScreenBase screen) {
        load(new ILoadingResultHandler() { // from class: mobi.sr.game.stages.LoadingStage.1
            @Override // mobi.sr.game.utils.loader.ILoadingResultHandler
            public void onSuccess() {
                screen.init();
                SRGame.getInstance().setScreen(screen);
            }

            @Override // mobi.sr.game.utils.loader.ILoadingResultHandler
            public void onFailed(Exception ex) {
                if (ex instanceof AssetException) {
                    Statistics.assetsError();
                    Gdx.app.exit();
                } else {
                    SRGame.getInstance().loadScreen(new LoginScreen(LoadingStage.this.getGame()));
                }
            }

            @Override // mobi.sr.game.utils.loader.ILoadingResultHandler
            public void onCancelled() {
                SRGame.getInstance().loadScreen(new LoginScreen(LoadingStage.this.getGame()));
            }
        }, new LoadScreenStrategy(screen));
    }

    public void loadGame(SRGame game, SRScreenBase firstScreen, ILoadingResultHandler handler) {
        Statistics.loadGame();
        load(handler, new ContentUpdateStrategy(), new LoadGameAssetsStrategy(game, firstScreen));
    }

    @Override // mobi.sr.game.utils.loader.ILoadingStrategyCallback
    public void onPrepared() {
    }

    @Override // mobi.sr.game.utils.loader.ILoadingStrategyCallback
    public void onFinished() {
    }

    @Override // mobi.sr.game.utils.loader.ILoadingStrategyCallback
    public void onCancelled() {
        if (this.state != State.CANCELLED) {
            cancelAll();
            this.state = State.CANCELLED;
            notifyHandler();
        }
    }

    @Override // mobi.sr.game.utils.loader.ILoadingStrategyCallback
    public void onFailed(Exception ex) {
        if (this.state == State.LOADING) {
            this.state = State.FAILED;
            this.exception = ex;
            final ILoadingStrategy strategy = getCurrent();
            if (strategy != null && strategy.isCanRetry()) {
                final RetryErrorWindow errorWindow = new RetryErrorWindow();
                errorWindow.setErrorMessage(ex);
                errorWindow.setListener(new RetryErrorWindow.RetryErrorWindowListener() { // from class: mobi.sr.game.stages.LoadingStage.2
                    @Override // mobi.sr.game.ui.windows.RetryErrorWindow.RetryErrorWindowListener
                    public void retryClicked() {
                        errorWindow.hide(new CompleteHandler() { // from class: mobi.sr.game.stages.LoadingStage.2.1
                            @Override // mobi.sr.game.ui.base.CompleteHandler
                            public void onComplete() {
                                errorWindow.remove();
                                if (!LoadingStage.this.cancelled) {
                                    LoadingStage.this.state = State.LOADING;
                                    LoadingStage.this.exception = null;
                                    strategy.retry();
                                }
                            }
                        });
                    }

                    @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
                    public void closeClicked() {
                        errorWindow.hide(new CompleteHandler() { // from class: mobi.sr.game.stages.LoadingStage.2.2
                            @Override // mobi.sr.game.ui.base.CompleteHandler
                            public void onComplete() {
                                errorWindow.remove();
                                if (!LoadingStage.this.cancelled) {
                                    LoadingStage.this.cancelAll();
                                }
                                if (!LoadingStage.this.notified) {
                                    LoadingStage.this.notifyHandler();
                                }
                            }
                        });
                    }
                });
                errorWindow.setVisible(false);
                addActor(errorWindow);
                errorWindow.show();
                return;
            }
            cancelAll();
            final ErrorWindow errorWindow2 = new ErrorWindow();
            errorWindow2.setErrorMessage(ex);
            errorWindow2.setListener(new ErrorWindow.ErrorWindowListener() { // from class: mobi.sr.game.stages.LoadingStage.3
                @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
                public void closeClicked() {
                    errorWindow2.hide(new CompleteHandler() { // from class: mobi.sr.game.stages.LoadingStage.3.1
                        @Override // mobi.sr.game.ui.base.CompleteHandler
                        public void onComplete() {
                            errorWindow2.remove();
                            if (!LoadingStage.this.notified) {
                                LoadingStage.this.notifyHandler();
                            }
                        }
                    });
                }
            });
            errorWindow2.setVisible(false);
            addActor(errorWindow2);
            errorWindow2.show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancelAll() {
        if (!this.cancelled) {
            for (ILoadingStrategy strategy : this.strategies) {
                strategy.setLoadingStrategyCallback(null);
                if (strategy.isCanCancel()) {
                    strategy.cancel();
                }
            }
            this.cancelled = true;
        }
    }

    private void finishAll() {
        if (!this.finished) {
            for (ILoadingStrategy strategy : this.strategies) {
                strategy.setLoadingStrategyCallback(null);
                strategy.finish();
            }
            this.finished = true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyHandler() {
        if (!this.notified && this.state != State.LOADING) {
            if (this.state == State.CANCELLED) {
                this.notified = true;
                if (this.handler != null) {
                    this.handler.onCancelled();
                    return;
                }
                return;
            }
            if (this.state == State.FAILED) {
                this.notified = true;
                if (this.handler != null) {
                    this.handler.onFailed(this.exception);
                    return;
                }
                return;
            }
            if (this.state == State.DONE) {
                this.notified = true;
                if (this.handler != null) {
                    this.handler.onSuccess();
                }
            }
        }
    }

    @Override // mobi.sr.game.utils.loader.ILoadingStrategyCallback
    public void onStartOperation(String name) {
        setOperationName(SRGame.getInstance().getBaseString(name));
    }

    @Override // mobi.sr.game.stages.SRStageBase, mobi.square.net.IGdxConnectionListener
    public void onDisconnected() {
        super.onDisconnected();
        GameException exception = new GameException(Error.DISCONNECTED);
        exception.setErrorLevel(ErrorLevel.CRITICAL);
        handleGameException(exception, false);
    }

    @Override // mobi.sr.game.stages.SRStageBase, mobi.sr.game.utils.ISRExceptionHandler
    public boolean handleException(Exception ex, boolean isCritical) {
        boolean result = super.handleException(ex);
        if (result && isCritical && this.state == State.LOADING) {
            this.state = State.CANCELLED;
            cancelAll();
        }
        return result;
    }

    @Override // mobi.sr.game.stages.SRStageBase, mobi.sr.game.utils.ISRExceptionHandler
    public boolean handleGameException(GameException ex, boolean isServer) {
        boolean result = super.handleGameException(ex, isServer);
        if (result && ex.isCritical() && this.state == State.LOADING) {
            this.state = State.CANCELLED;
            cancelAll();
        }
        return result;
    }

    @Override // mobi.sr.game.stages.SRStageBase, mobi.square.res.IAssetExceptionHandler
    public boolean handleAssetError(AssetDescriptor<?> asset, AssetException ex) {
        ILoadingStrategy strategy = getCurrent();
        if (strategy != null && strategy.handleAssetError(asset, ex)) {
            return true;
        }
        if (super.handleAssetError(asset, ex)) {
            if (this.state != State.LOADING) {
                return true;
            }
            this.state = State.CANCELLED;
            cancelAll();
            return true;
        }
        return false;
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public void handlePostError(Exception ex) {
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public void handlePostError(GameException ex) {
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public void handlePostCriticalError(Exception ex) {
        if (this.state == State.CANCELLED || this.state == State.FAILED) {
            if (!this.cancelled) {
                cancelAll();
            }
            if (!this.notified) {
                notifyHandler();
            }
        }
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public void handlePostCriticalError(GameException ex) {
        if (this.state == State.CANCELLED || this.state == State.FAILED) {
            if (!this.cancelled) {
                cancelAll();
            }
            if (!this.notified) {
                notifyHandler();
            }
        }
    }

    @Override // mobi.sr.game.stages.SRStageBase, com.badlogic.gdx.scenes.scene2d.Stage, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        super.dispose();
        clearStrategies();
    }

    private ILoadingStrategy getCurrent() {
        if (this.strategyIndex < this.strategies.size) {
            return this.strategies.get(this.strategyIndex);
        }
        return null;
    }
}
