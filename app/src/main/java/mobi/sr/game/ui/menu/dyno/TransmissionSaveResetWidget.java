package mobi.sr.game.ui.menu.dyno;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.facebook.appevents.AppEventsConstants;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.UserCar;

/* JADX INFO: loaded from: classes3.dex */
class TransmissionSaveResetWidget extends Table {
    private Listener listener;
    private SRTextButton resetButton = SRTextButton.newButton(SRTextButton.ButtonColor.RED, SRGame.getInstance().getString("L_RESET_TRANSMISSION_CONFIG", new Object[0]));
    private SRTextButton saveButton = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_SAVE_TRANSMISSION_CONFIG", new Object[0]));
    private SRTextButton transmissionSet1 = SRTextButton.newSmallButton(SRTextButton.ButtonColor.YELLOW, AppEventsConstants.EVENT_PARAM_VALUE_YES);
    private SRTextButton transmissionSet2 = SRTextButton.newSmallButton(SRTextButton.ButtonColor.YELLOW, "2");
    private SRTextButton transmissionSet3 = SRTextButton.newSmallButton(SRTextButton.ButtonColor.YELLOW, "3");

    interface Listener {
        void onReset();

        void onSave();

        void onSet(int i);
    }

    TransmissionSaveResetWidget() {
        padTop(5.0f);
        add().growX();
        add(this.transmissionSet1).fill().width(206.0f);
        add(this.transmissionSet2).fill().width(206.0f);
        add(this.transmissionSet3).fill().width(206.0f);
        add(this.resetButton);
        add(this.saveButton).padRight(5.0f);
        this.saveButton.setDisabled(true);
        setListeners();
        UserCar userCar = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        updateButtons(userCar);
        setGearButtonChecked(userCar.getSetting().getGearsSetManager().getCurrentSetNumber());
    }

    public void updateButtons(UserCar userCar) {
        this.resetButton.setVisible(userCar.isCanConfigTransmission());
        this.saveButton.setVisible(userCar.isCanConfigTransmission());
        this.transmissionSet1.setVisible(userCar.isCanConfigTransmission());
        this.transmissionSet2.setVisible(userCar.isCanConfigTransmission());
        this.transmissionSet3.setVisible(userCar.isCanConfigTransmission());
    }

    public void setCanSave(boolean value) {
        this.saveButton.setDisabled(!value);
    }

    private void setListeners() {
        this.resetButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.dyno.TransmissionSaveResetWidget.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (TransmissionSaveResetWidget.this.listener != null && event == 1) {
                    TransmissionSaveResetWidget.this.listener.onReset();
                }
            }
        });
        this.saveButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.dyno.TransmissionSaveResetWidget.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (TransmissionSaveResetWidget.this.listener != null && event == 1) {
                    TransmissionSaveResetWidget.this.listener.onSave();
                }
            }
        });
        this.transmissionSet1.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.dyno.TransmissionSaveResetWidget.3
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (TransmissionSaveResetWidget.this.listener != null && event == 1) {
                    TransmissionSaveResetWidget.this.listener.onSet(0);
                    TransmissionSaveResetWidget.this.setButtonChecked(TransmissionSaveResetWidget.this.transmissionSet1);
                }
            }
        });
        this.transmissionSet2.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.dyno.TransmissionSaveResetWidget.4
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (TransmissionSaveResetWidget.this.listener != null && event == 1) {
                    TransmissionSaveResetWidget.this.listener.onSet(1);
                    TransmissionSaveResetWidget.this.setButtonChecked(TransmissionSaveResetWidget.this.transmissionSet2);
                }
            }
        });
        this.transmissionSet3.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.dyno.TransmissionSaveResetWidget.5
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (TransmissionSaveResetWidget.this.listener != null && event == 1) {
                    TransmissionSaveResetWidget.this.listener.onSet(2);
                    TransmissionSaveResetWidget.this.setButtonChecked(TransmissionSaveResetWidget.this.transmissionSet3);
                }
            }
        });
    }

    public void setGearButtonChecked(int setButton) {
        switch (setButton) {
            case 0:
                setButtonChecked(this.transmissionSet1);
                break;
            case 1:
                setButtonChecked(this.transmissionSet2);
                break;
            case 2:
                setButtonChecked(this.transmissionSet3);
                break;
            default:
                setButtonChecked(this.transmissionSet1);
                break;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setButtonChecked(SRTextButton button) {
        TextureAtlas baseAtlas = SRGame.getInstance().getAtlasBase();
        TextureRegionDrawable checked_up = new TextureRegionDrawable(baseAtlas.findRegion("button_small_green_up"));
        TextureRegionDrawable checked_down = new TextureRegionDrawable(baseAtlas.findRegion("button_small_green_down"));
        TextureRegionDrawable unchecked_up = new TextureRegionDrawable(baseAtlas.findRegion("button_small_yellow_up"));
        TextureRegionDrawable unchecked_down = new TextureRegionDrawable(baseAtlas.findRegion("button_small_yellow_down"));
        this.transmissionSet1.getStyle().up = unchecked_up;
        this.transmissionSet1.getStyle().down = unchecked_down;
        this.transmissionSet2.getStyle().up = unchecked_up;
        this.transmissionSet2.getStyle().down = unchecked_down;
        this.transmissionSet3.getStyle().up = unchecked_up;
        this.transmissionSet3.getStyle().down = unchecked_down;
        button.getStyle().up = checked_up;
        button.getStyle().down = checked_down;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }
}
