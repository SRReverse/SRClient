package mobi.sr.game.ui.menu;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.ColorAction;
import com.badlogic.gdx.scenes.scene2d.actions.MoveToAction;
import mobi.sr.game.SRGame;
import mobi.sr.game.logic.events.HeaderEvents;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.observer.IObserver;
import net.engio.mbassy.listener.Handler;

/* JADX INFO: loaded from: classes.dex */
public class MenuBase extends Container {
    public static final float BUTTON_BACK_TOP_OFFSET = 150.0f;
    public static final float BUTTON_BACK_X = 4.0f;
    public static final float MENU_PADDING = 4.0f;
    public static final float VISIBLE_DURATION = 0.2f;
    private SRTextButton buttonBack;
    private boolean isButtonBack;
    private boolean isShown;
    private MenuBaseListener listener;
    protected final GameStage stage;
    private IMenuSwitcher switcher;
    public static final Interpolation VISIBLE_INTERPOLATION = Interpolation.exp10;

    /* JADX INFO: loaded from: classes3.dex */
    public interface MenuBaseListener {
        void backClicked();

        void onHide();

        void onPreShow();

        void onShow();
    }

    /* JADX INFO: loaded from: classes3.dex */
    public static abstract class AbstractMenuBaseListener implements MenuBaseListener {
        @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
        public void backClicked() {
        }

        @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
        public void onShow() {
        }

        @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
        public void onHide() {
        }

        @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
        public void onPreShow() {
        }
    }

    public MenuBase(GameStage stage) {
        this(stage, true);
    }

    public MenuBase(GameStage stage, boolean isButtonBack) {
        this.stage = stage;
        setTouchable(Touchable.childrenOnly);
        this.isButtonBack = isButtonBack;
        if (isButtonBack) {
            this.buttonBack = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_BACK", new Object[0]));
            this.buttonBack.setWidth(this.buttonBack.getPrefWidth());
            this.buttonBack.setHeight(this.buttonBack.getPrefHeight());
            addActor(this.buttonBack);
            this.buttonBack.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.MenuBase.1
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object object, int event, Object... params) {
                    if (event == 1 && MenuBase.this.listener != null) {
                        MenuBase.this.listener.backClicked();
                    }
                }
            });
        }
        subscribe(this);
    }

    public static MoveToAction moveToAction(float x, float y) {
        return Actions.moveTo(x, y, 0.2f, VISIBLE_INTERPOLATION);
    }

    public static ColorAction transparent100Action() {
        return Actions.color(UIUtils.COLOR_TRANSPARENT_100, 0.2f, VISIBLE_INTERPOLATION);
    }

    public static ColorAction transparent000Action() {
        return Actions.color(UIUtils.COLOR_TRANSPARENT_000, 0.2f, VISIBLE_INTERPOLATION);
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        if (isVisible() || getActions().size > 0) {
            super.act(delta);
        }
    }

    public void preShow() {
        if (this.listener != null) {
            this.listener.onPreShow();
        }
    }

    public final void show() {
        show(null);
    }

    public void show(final CompleteHandler handler) {
        this.isShown = true;
        validate();
        float height = getHeight();
        setVisible(true);
        setTouchable(Touchable.disabled);
        if (this.buttonBack != null) {
            this.buttonBack.setPosition(-this.buttonBack.getWidth(), height - 150.0f);
            this.buttonBack.addAction(Actions.moveTo(4.0f, height - 150.0f, 0.2f, VISIBLE_INTERPOLATION));
        }
        addAction(Actions.sequence(Actions.delay(0.25f), Actions.touchable(Touchable.childrenOnly), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.menu.MenuBase.2
            @Override // java.lang.Runnable
            public void run() {
                if (handler != null) {
                    handler.onComplete();
                }
            }
        })));
        if (this.listener != null) {
            this.listener.onShow();
        }
    }

    public final void hide() {
        hide(null);
    }

    public void hide(final CompleteHandler handler) {
        this.isShown = false;
        float height = getHeight();
        setTouchable(Touchable.disabled);
        addAction(Actions.sequence(Actions.delay(0.2f), Actions.visible(false), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.menu.MenuBase.3
            @Override // java.lang.Runnable
            public void run() {
                if (handler != null) {
                    handler.onComplete();
                }
            }
        })));
        if (this.buttonBack != null) {
            this.buttonBack.addAction(Actions.moveTo(-this.buttonBack.getWidth(), height - 150.0f, 0.2f, VISIBLE_INTERPOLATION));
        }
        if (this.listener != null) {
            this.listener.onHide();
        }
    }

    public void showBackButton() {
        if (this.buttonBack != null) {
            this.buttonBack.clearActions();
            float height = getHeight();
            this.buttonBack.addAction(Actions.moveTo(4.0f, height - 150.0f, 0.2f, VISIBLE_INTERPOLATION));
        }
    }

    public void hideBackButton() {
        if (this.buttonBack != null) {
            this.buttonBack.clearActions();
            float height = getHeight();
            this.buttonBack.addAction(Actions.moveTo(-this.buttonBack.getWidth(), height - 150.0f, 0.2f, VISIBLE_INTERPOLATION));
        }
    }

    public final boolean isShown() {
        return this.isShown;
    }

    public void lock() {
        setTouchable(Touchable.disabled);
    }

    public boolean isLocked() {
        return isTouchable();
    }

    public void unlock() {
        setTouchable(Touchable.childrenOnly);
    }

    public float getBorderLeft() {
        return 0.0f;
    }

    public float getBorderRight() {
        return getWidth();
    }

    public float getBorderBottom() {
        return 0.0f;
    }

    public float getBorderTop() {
        return getHeight();
    }

    public final float getBorderCenterX() {
        return (getBorderLeft() + getBorderRight()) * 0.5f;
    }

    public final float getBorderCenterY() {
        return (getBorderBottom() + getBorderTop()) * 0.5f;
    }

    public void setSwitcher(IMenuSwitcher switcher) {
        this.switcher = switcher;
    }

    public IMenuSwitcher getSwitcher() {
        return this.switcher;
    }

    public SRTextButton getButtonBack() {
        return this.buttonBack;
    }

    public void hardwareBackPressed() {
        if (this.isShown && this.isButtonBack && !this.buttonBack.isDisabled() && this.buttonBack.isVisible() && this.listener != null) {
            this.listener.backClicked();
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public GameStage getStage() {
        return this.stage;
    }

    protected void setListener(MenuBaseListener listener) {
        this.listener = listener;
    }

    @Handler
    public void onBackEvent(HeaderEvents.BackEvent event) {
        if (this.isShown && this.listener != null) {
            this.listener.backClicked();
        }
    }
}
