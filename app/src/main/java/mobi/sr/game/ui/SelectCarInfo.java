package mobi.sr.game.ui;

import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseCar;

/* JADX INFO: loaded from: classes3.dex */
public class SelectCarInfo extends ExtendCarInfo {
    private SRTextButton buttonSelect;
    private SelectCarInfoListener listener;

    public interface SelectCarInfoListener {
        void selectClicked();
    }

    private SelectCarInfo() {
        setCheckMoney(false);
        setVisibleExtraInfo(false);
        this.buttonSelect = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_SELECT_CAR_INFO_SELECT", new Object[0]));
        add(this.buttonSelect).padBottom(32.0f);
        addListeners();
    }

    private void addListeners() {
        this.buttonSelect.addObserver(new IObserver() { // from class: mobi.sr.game.ui.SelectCarInfo.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && SelectCarInfo.this.listener != null) {
                    SelectCarInfo.this.listener.selectClicked();
                }
            }
        });
    }

    public static SelectCarInfo newInstance() {
        SelectCarInfo instance = new SelectCarInfo();
        return instance;
    }

    @Override // mobi.sr.game.ui.CarInfo
    public void setInfo(UserCar userCar) {
        super.setInfo(userCar);
        if (userCar == null) {
            this.buttonSelect.setDisabled(true);
        } else {
            this.buttonSelect.setDisabled(false);
        }
    }

    @Override // mobi.sr.game.ui.CarInfo
    public void setInfo(BaseCar baseCar) {
        super.setInfo(baseCar);
        if (baseCar == null) {
            this.buttonSelect.setDisabled(true);
        } else {
            this.buttonSelect.setDisabled(false);
        }
    }

    public void setListener(SelectCarInfoListener listener) {
        this.listener = listener;
    }
}
