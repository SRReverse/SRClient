package mobi.sr.game.ui.menu.garage;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.buttons.RoundButtonStyle;
import mobi.sr.game.ui.base.buttons.SRRoundButton;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class MufflerConfigMenu extends MenuBase implements IObserver {
    private MufflerPositionButton buttonDown;
    private MufflerPositionButton buttonLeft;
    private MufflerPositionButton buttonRight;
    private MufflerPositionButton buttonUp;
    private MufflerConfigMenuListener listener;

    /* JADX INFO: loaded from: classes3.dex */
    public static abstract class MufflerConfigMenuListener extends MenuBase.AbstractMenuBaseListener {
        public abstract void down();

        public abstract void left();

        public abstract void right();

        public abstract void up();
    }

    public MufflerConfigMenu(GameStage stage) {
        super(stage);
        this.buttonUp = MufflerPositionButton.newInstance("icon_muffler_top", SRGame.getInstance().getString("L_MUFFLER_POSITION", new Object[0]), true);
        this.buttonDown = MufflerPositionButton.newInstance("icon_muffler_down", "", false);
        this.buttonLeft = MufflerPositionButton.newInstance("icon_muffler_left", "", false);
        this.buttonRight = MufflerPositionButton.newInstance("icon_muffler_right", "", false);
        this.buttonUp.setVisible(false);
        this.buttonDown.setVisible(false);
        this.buttonLeft.setVisible(false);
        this.buttonRight.setVisible(false);
        addActor(this.buttonUp);
        addActor(this.buttonDown);
        addActor(this.buttonLeft);
        addActor(this.buttonRight);
        addListeners();
    }

    private void addListeners() {
        this.buttonUp.setListener(new MufflerPositionButton.MufflerPositionButtonListener() { // from class: mobi.sr.game.ui.menu.garage.MufflerConfigMenu.1
            @Override // mobi.sr.game.ui.base.buttons.SRRoundButton.RoundButtonListener
            public void clicked() {
                if (MufflerConfigMenu.this.listener != null) {
                    MufflerConfigMenu.this.listener.up();
                }
            }
        });
        this.buttonDown.setListener(new MufflerPositionButton.MufflerPositionButtonListener() { // from class: mobi.sr.game.ui.menu.garage.MufflerConfigMenu.2
            @Override // mobi.sr.game.ui.base.buttons.SRRoundButton.RoundButtonListener
            public void clicked() {
                if (MufflerConfigMenu.this.listener != null) {
                    MufflerConfigMenu.this.listener.down();
                }
            }
        });
        this.buttonLeft.setListener(new MufflerPositionButton.MufflerPositionButtonListener() { // from class: mobi.sr.game.ui.menu.garage.MufflerConfigMenu.3
            @Override // mobi.sr.game.ui.base.buttons.SRRoundButton.RoundButtonListener
            public void clicked() {
                if (MufflerConfigMenu.this.listener != null) {
                    MufflerConfigMenu.this.listener.left();
                }
            }
        });
        this.buttonRight.setListener(new MufflerPositionButton.MufflerPositionButtonListener() { // from class: mobi.sr.game.ui.menu.garage.MufflerConfigMenu.4
            @Override // mobi.sr.game.ui.base.buttons.SRRoundButton.RoundButtonListener
            public void clicked() {
                if (MufflerConfigMenu.this.listener != null) {
                    MufflerConfigMenu.this.listener.right();
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float y = getHeight() * 0.4f;
        this.buttonUp.setPosition(width * 0.5f, y + 200.0f);
        this.buttonDown.setPosition(width * 0.5f, y - 200.0f);
        this.buttonLeft.setPosition((width * 0.5f) - 200.0f, y);
        this.buttonRight.setPosition((width * 0.5f) + 200.0f, y);
        this.buttonUp.show();
        this.buttonDown.show();
        this.buttonLeft.show();
        this.buttonRight.show();
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        this.buttonUp.hide();
        this.buttonDown.hide();
        this.buttonLeft.hide();
        this.buttonRight.hide();
    }

    public void setListener(MufflerConfigMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    @Override // mobi.sr.game.utils.observer.IObserver
    public void onEvent(Object sender, int event, Object... objects) {
    }

    /* JADX INFO: loaded from: classes3.dex */
    public static class MufflerPositionButton extends SRRoundButton {
        private MufflerPositionButtonListener listener;

        public interface MufflerPositionButtonListener extends SRRoundButton.RoundButtonListener {
        }

        private MufflerPositionButton(String text, RoundButtonStyle style) {
            super(text, style);
            setState(SRRoundButton.RoundButtonState.NORMAL);
        }

        public static MufflerPositionButton newInstance(String icon, String text, boolean showText) {
            TextureAtlas atlas = SRGame.getInstance().getAtlas("atlas/Garage.pack");
            RoundButtonStyle style = new RoundButtonStyle();
            style.icon = new TextureRegionDrawable(atlas.findRegion(icon));
            style.iconActive = new TextureRegionDrawable(atlas.findRegion(icon));
            style.isLine = showText;
            MufflerPositionButton instance = new MufflerPositionButton(text, style);
            return instance;
        }

        public void setListener(MufflerPositionButtonListener listener) {
            super.setListener((SRRoundButton.RoundButtonListener) listener);
            this.listener = listener;
        }
    }
}
