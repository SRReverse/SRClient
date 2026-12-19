package mobi.sr.game.ui.frame;

import com.badlogic.gdx.Gdx;
import mobi.sr.game.utils.ObjectStore;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.Upgrade;

/* JADX INFO: loaded from: classes3.dex */
public class ShopUpgradeFrame<T extends Upgrade> extends UpgradeFrame<T> {
    private static final String TAG = ShopUpgradeFrame.class.getSimpleName();
    private ObjectStore<CarUpgrade> store = new ObjectStore<>();

    protected ShopUpgradeFrame() {
    }

    public static <T extends Upgrade> ShopUpgradeFrame<T> newInstance() {
        ShopUpgradeFrame<T> instance = new ShopUpgradeFrame<>();
        instance.setSize(300.0f, 300.0f);
        return instance;
    }

    public void push(CarUpgrade object) {
        Gdx.app.debug(TAG, String.format("stored object: %s", object));
        this.store.push(object);
    }

    public boolean isStored() {
        return this.store.isStored();
    }

    public CarUpgrade getStoredObject() {
        return this.store.getStoredObject();
    }

    public CarUpgrade pop() {
        return this.store.pop();
    }

    public boolean isActive() {
        return getSlotType() != null;
    }

    public boolean isInactive() {
        return !isActive();
    }
}
