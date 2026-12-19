package mobi.sr.game.ui;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Array;
import mobi.sr.game.SRGame;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.Upgrade;

/* JADX INFO: loaded from: classes3.dex */
public class UpgradeDescriptionWidget extends DescriptionWidget {
    private CarUpgrade carUpgrade;
    private Upgrade difference;
    private boolean isAddPrice;
    private boolean isSellPrice;
    private Array<UpgradeProperty> properties;
    private Upgrade upgrade;

    protected UpgradeDescriptionWidget() {
        getTable().defaults().padTop(4.0f).padBottom(4.0f).growX();
        this.properties = new Array<>();
        this.carUpgrade = null;
        this.upgrade = null;
        this.difference = null;
        this.isAddPrice = false;
        this.isSellPrice = false;
    }

    public static UpgradeDescriptionWidget newInstance() {
        UpgradeDescriptionWidget instance = new UpgradeDescriptionWidget();
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        super.updateWidget();
        Table table = getTable();
        table.clear();
        this.properties.clear();
        setDesc("");
        setVisibleDesc(false);
        if (this.upgrade == null) {
            setTitle("");
            return;
        }
        setTitle(SRGame.getInstance().getUpgradeName(this.upgrade));
        if (this.carUpgrade != null) {
            this.properties.addAll(UpgradeProperty.getProperties(this.carUpgrade, this.difference, this.isAddPrice, this.isSellPrice));
        } else {
            this.properties.addAll(UpgradeProperty.getProperties(this.upgrade, this.difference, this.isAddPrice, this.isSellPrice));
        }
        for (UpgradeProperty property : this.properties) {
            table.add(property).row();
        }
    }

    public boolean isAddPrice() {
        return this.isAddPrice;
    }

    public void setAddPrice(boolean isAddPrice) {
        this.isAddPrice = isAddPrice;
        needsUpdate();
    }

    public boolean isSellPrice() {
        return this.isSellPrice;
    }

    public void setSellPrice(boolean isSellPrice) {
        this.isSellPrice = isSellPrice;
        needsUpdate();
    }

    public CarUpgrade getCarUpgrade() {
        return this.carUpgrade;
    }

    public void setCarUpgrade(CarUpgrade carUpgrade) {
        this.carUpgrade = carUpgrade;
        if (carUpgrade != null) {
            this.upgrade = carUpgrade.getBaseUpgrade();
        }
        needsUpdate();
    }

    public Upgrade getUpgrade() {
        return this.upgrade;
    }

    public void setUpgrade(Upgrade upgrade) {
        this.carUpgrade = null;
        this.upgrade = upgrade;
        needsUpdate();
    }

    public Upgrade getDifference() {
        return this.difference;
    }

    public void setDifference(Upgrade difference) {
        this.difference = difference;
        needsUpdate();
    }

    public Array<UpgradeProperty> getProperties() {
        return this.properties;
    }
}
