package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class SaleCarInfo extends ExtendCarInfo {
    private SRTextButton buttonSale;
    private SaleCarInfoListener listener;

    public interface SaleCarInfoListener {
        void saleClicked();
    }

    public SaleCarInfo(TextureAtlas atlas, DistanceFieldFont font) {
        setCheckMoney(false);
        this.buttonSale = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_SALE_CAR_INFO_SALE", new Object[0]));
        add(this.buttonSale).padBottom(32.0f);
        addListeners();
    }

    private void addListeners() {
        this.buttonSale.addObserver(new IObserver() { // from class: mobi.sr.game.ui.SaleCarInfo.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && SaleCarInfo.this.listener != null) {
                    SaleCarInfo.this.listener.saleClicked();
                }
            }
        });
    }

    public static SaleCarInfo newInstance(TextureAtlas atlas, DistanceFieldFont font) {
        SaleCarInfo instance = new SaleCarInfo(atlas, font);
        return instance;
    }

    @Override // mobi.sr.game.ui.CarInfo
    public void setInfo(UserCar userCar) {
        super.setInfo(userCar);
        if (userCar != null) {
            userCar.getBaseCar();
        }
        setPrice(userCar.getSellPrice());
        User user = SRGame.getInstance().getUser();
        if (userCar == null || (userCar != null && user.getGarage().getCurrentCar().getId() == userCar.getId())) {
            this.buttonSale.setVisible(false);
        } else {
            this.buttonSale.setVisible(true);
        }
    }

    public void setListener(SaleCarInfoListener listener) {
        this.listener = listener;
    }
}
