package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.base.BaseCar;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class ShopCarInfo extends ExtendCarInfo {
    private BaseCar baseCar;
    private SRTextButton buttonBuy;
    private ShopCarInfoListener listener;

    public interface ShopCarInfoListener {
        void buyClicked();
    }

    public ShopCarInfo(TextureAtlas atlas, DistanceFieldFont font) {
        setCheckMoney(true);
        this.buttonBuy = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_SHOP_CAR_INFO_BUY", new Object[0]));
        add(this.buttonBuy).padBottom(32.0f).row();
        this.baseCar = null;
        addListeners();
    }

    private void addListeners() {
        this.buttonBuy.addObserver(new IObserver() { // from class: mobi.sr.game.ui.ShopCarInfo.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && ShopCarInfo.this.listener != null) {
                    ShopCarInfo.this.listener.buyClicked();
                }
            }
        });
    }

    public static ShopCarInfo newInstance(TextureAtlas atlas, DistanceFieldFont font) {
        ShopCarInfo instance = new ShopCarInfo(atlas, font);
        return instance;
    }

    public void updateWidget() {
        setInfo(this.baseCar);
    }

    @Override // mobi.sr.game.ui.CarInfo
    public void setInfo(BaseCar baseCar) {
        this.baseCar = baseCar;
        super.setInfo(baseCar);
        setTransmission(baseCar.getGearsCount());
        setWheelDrive(baseCar.getDriveTraction());
        User user = SRGame.getInstance().getUser();
        if (baseCar.getLevel() > user.getLevel()) {
            setReqLevel(baseCar.getLevel());
            this.buttonBuy.setDisabled(true);
            return;
        }
        setPrice(baseCar.getPrice());
        if (user.getMoney().checkMoney(baseCar.getPrice())) {
            this.buttonBuy.setDisabled(false);
        } else {
            this.buttonBuy.setDisabled(SRUtils.moneyIsNotEnoughDollar(baseCar.getPrice()) ? false : true);
        }
    }

    public void setListener(ShopCarInfoListener listener) {
        this.listener = listener;
    }
}
