package mobi.sr.game.ui.windows;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.google.common.base.Preconditions;
import mobi.square.lifecycle.StageBase;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.ui.base.BackgroundTable;
import mobi.sr.game.ui.base.CompleteHandler;

/* JADX INFO: loaded from: classes3.dex */
public class WindowBase extends BackgroundTable {
    private Widget background;
    private boolean isAutoHide;
    private boolean isAutoRemove;
    private boolean isBackgroundClose;
    private Actor lastFocus;
    private Actor lastKeyboardFocus;
    private WindowBaseListener listener;
    private boolean shown;
    private Sound soundHide;
    private Sound soundShow;
    private static final String TAG = WindowBase.class.getSimpleName();
    public float deltaY = 0.5f;

    public interface WindowBaseListener {
        void closeClicked();
    }

    public WindowBase() {
        TextureAtlas atlasBase = SRGame.getInstance().getAtlasBase();
        this.soundShow = SRGame.getInstance().getSound(SRSounds.SHOW_USUAL_WINDOW);
        this.soundHide = null;
        this.background = new Widget();
        addActorAt(0, this.background);
        setVisible(false);
        NinePatch patch = atlasBase.createPatch("window_bg");
        setPatch(patch);
        Table root = getRoot();
        root.setTouchable(Touchable.enabled);
        root.pad(patch.getPadTop(), patch.getPadLeft(), patch.getPadBottom(), patch.getPadRight());
        this.lastFocus = null;
        this.lastKeyboardFocus = null;
        this.shown = false;
        this.isBackgroundClose = true;
        this.isAutoHide = true;
        this.isAutoRemove = false;
        addListeners();
    }

    private void addListeners() {
        addListener(new InputListener() { // from class: mobi.sr.game.ui.windows.WindowBase.1
            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean keyDown(InputEvent event, int keycode) {
                switch (keycode) {
                    case 4:
                    case 131:
                        WindowBase.this.closeClicked();
                        event.stop();
                        return true;
                    default:
                        return false;
                }
            }
        });
        this.background.addListener(new ClickListener() { // from class: mobi.sr.game.ui.windows.WindowBase.2
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (WindowBase.this.isBackgroundClose) {
                    WindowBase.this.closeClicked();
                }
            }
        });
    }

    protected void closeClicked() {
        if (this.isAutoHide) {
            hide();
        }
        if (this.listener != null) {
            this.listener.closeClicked();
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void validate() {
        super.validate();
        if (getParent() != null) {
            this.background.setX(-getX());
            this.background.setY(-getY());
            this.background.setWidth(getStage().getWidth());
            this.background.setHeight(getStage().getHeight());
        }
    }

    public final void showInStage(Stage stage) {
        showInStage(stage, null);
    }

    public final void showInStage(Stage stage, CompleteHandler handler) {
        Preconditions.checkNotNull(stage);
        if (getStage() != stage) {
            stage.addActor(this);
        }
        show(handler);
    }

    public final void show() {
        show(null);
    }

    public void show(final CompleteHandler handler) {
        if (this.shown) {
            Gdx.app.error(TAG, "window already shown");
        }
        if (this.soundShow != null) {
            this.soundShow.play();
        }
        this.shown = true;
        pack();
        StageBase stage = (StageBase) getStage();
        setX((getStage().getWidth() - getWidth()) * 0.5f);
        setY(getStage().getHeight());
        this.lastFocus = stage.getActorFocus();
        this.lastKeyboardFocus = stage.getKeyboardFocus();
        stage.setActorFocus(this);
        stage.setKeyboardFocus(this);
        stage.getShading().setVisible(true);
        stage.getShading().toFront();
        toFront();
        setVisible(true);
        setTouchable(Touchable.disabled);
        onShowStart();
        addAction(Actions.sequence(Actions.moveTo((stage.getWidth() - getWidth()) * 0.5f, (stage.getHeight() - getHeight()) * this.deltaY, 0.25f, Interpolation.exp5Out), Actions.touchable(Touchable.enabled), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.windows.WindowBase.3
            @Override // java.lang.Runnable
            public void run() {
                WindowBase.this.onShowFinish();
                if (handler != null) {
                    handler.onComplete();
                }
            }
        })));
    }

    public void hide() {
        hide(null);
    }

    public void hide(final CompleteHandler handler) {
        if (this.soundHide != null) {
            this.soundHide.play();
        }
        setTouchable(Touchable.disabled);
        final StageBase stage = (StageBase) getStage();
        if (stage == null) {
            if (this.isAutoRemove) {
                remove();
            }
            if (handler != null) {
                handler.onComplete();
                return;
            }
            return;
        }
        stage.setActorFocus(this.lastFocus);
        stage.setKeyboardFocus(this.lastKeyboardFocus);
        this.lastFocus = null;
        this.lastKeyboardFocus = null;
        if (stage.getActorFocus() != null && (stage.getActorFocus() instanceof WindowBase)) {
            stage.getShading().toFront();
            stage.getActorFocus().toFront();
            toFront();
        }
        onHideStart();
        addAction(Actions.sequence(Actions.moveTo((getStage().getWidth() - getWidth()) * 0.5f, getStage().getHeight(), 0.25f, Interpolation.exp5In), Actions.visible(false), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.windows.WindowBase.4
            @Override // java.lang.Runnable
            public void run() {
                WindowBase.this.onHideFinish();
                stage.getShading().setVisible(false);
                WindowBase.this.shown = false;
                if (WindowBase.this.isAutoRemove) {
                    WindowBase.this.remove();
                }
                if (handler != null) {
                    handler.onComplete();
                }
            }
        })));
    }

    protected void onShowStart() {
    }

    protected void onShowFinish() {
    }

    protected void onHideStart() {
    }

    protected void onHideFinish() {
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    protected void setParent(Group parent) {
        if (parent != null && parent.getStage().getRoot() != parent) {
            throw new IllegalArgumentException("window must be contains in root group of stage");
        }
        super.setParent(parent);
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    protected void setStage(Stage stage) {
        if (stage != null && !(stage instanceof StageBase)) {
            throw new IllegalArgumentException("stage must be a mobi.square.lifecycle.StageBase");
        }
        super.setStage(stage);
    }

    protected void setListener(WindowBaseListener listener) {
        this.listener = listener;
    }

    public Actor getLastFocus() {
        return this.lastFocus;
    }

    public void setLastFocus(Actor lastFocus) {
        this.lastFocus = lastFocus;
    }

    public boolean isBackgroundClose() {
        return this.isBackgroundClose;
    }

    public void setBackgroundClose(boolean isBackgroundClose) {
        this.isBackgroundClose = isBackgroundClose;
    }

    public boolean isAutoHide() {
        return this.isAutoHide;
    }

    public void setAutoHide(boolean isAutoHide) {
        this.isAutoHide = isAutoHide;
    }

    public Sound getSoundShow() {
        return this.soundShow;
    }

    public void setSoundShow(Sound soundShow) {
        this.soundShow = soundShow;
    }

    public Sound getSoundHide() {
        return this.soundHide;
    }

    public void setSoundHide(Sound soundHide) {
        this.soundHide = soundHide;
    }

    public boolean isAutoRemove() {
        return this.isAutoRemove;
    }

    public void setAutoRemove(boolean autoRemove) {
        this.isAutoRemove = autoRemove;
    }
}
