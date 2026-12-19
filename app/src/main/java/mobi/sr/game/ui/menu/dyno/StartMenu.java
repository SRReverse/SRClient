package mobi.sr.game.ui.menu.dyno;

import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.ui.viewer.base.CarEntity;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes3.dex */
public class StartMenu extends MenuBase {
    private CarEntity carEntity;
    private StartMenuListener listener;
    private SRTextButton startTestButton;
    private TransmissionConfigButton transmissionConfigButton;

    public interface StartMenuListener extends MenuBase.MenuBaseListener {
        void onStart();

        void showTransmissionMenu();
    }

    public StartMenu(GameStage stage) {
        super(stage);
        this.startTestButton = SRTextButton.newButton(SRTextButton.ButtonColor.GREEN, SRGame.getInstance().getString("L_CONNECT_DYNO", new Object[0]));
        addActor(this.startTestButton);
        this.startTestButton.setDisabled(true);
        this.transmissionConfigButton = TransmissionConfigButton.newInstance();
        addActor(this.transmissionConfigButton);
        setListeners();
    }

    private void setListeners() {
        this.startTestButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.dyno.StartMenu.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (StartMenu.this.listener != null && event == 1) {
                    StartMenu.this.listener.onStart();
                }
            }
        });
        this.transmissionConfigButton.setListener(new TransmissionConfigButton.ConfigTransmissionButtonListener() { // from class: mobi.sr.game.ui.menu.dyno.StartMenu.2
            @Override // mobi.sr.game.ui.base.buttons.SRRoundButton.RoundButtonListener
            public void clicked() {
                if (StartMenu.this.listener != null) {
                    StartMenu.this.listener.showTransmissionMenu();
                }
            }
        });
    }

    public void setCar(CarEntity entity) {
        this.carEntity = entity;
    }

    @Override // mobi.sr.game.ui.menu.MenuBase, mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (this.carEntity != null && this.carEntity.isCreated() && this.carEntity.getObd2().isOnDynoRollers()) {
            this.startTestButton.setDisabled(false);
        } else {
            this.startTestButton.setDisabled(true);
        }
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float buttonX = (getWidth() - this.startTestButton.getWidth()) - 10.0f;
        float buttonY = (getHeight() - this.startTestButton.getHeight()) - 28.0f;
        this.startTestButton.setPosition(getWidth(), buttonY);
        this.startTestButton.addAction(moveToAction(buttonX, buttonY));
        this.transmissionConfigButton.show();
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float buttonY = (getHeight() - this.startTestButton.getHeight()) - 25.0f;
        this.startTestButton.addAction(moveToAction(getWidth(), buttonY));
        this.transmissionConfigButton.hide();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        this.transmissionConfigButton.setPosition((getWidth() * 0.5f) - (this.transmissionConfigButton.getWidth() * 0.5f), (getHeight() - 150.0f) - (this.transmissionConfigButton.getHeight() * 0.55f));
    }

    public void setListener(StartMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }
}
