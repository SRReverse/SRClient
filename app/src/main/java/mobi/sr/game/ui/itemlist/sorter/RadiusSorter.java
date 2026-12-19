package mobi.sr.game.ui.itemlist.sorter;

import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.FloatArray;
import java.util.List;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.game.ui.itemlist.WidgetContainer;
import mobi.sr.logic.car.base.BaseDisk;
import mobi.sr.logic.car.base.BaseTires;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class RadiusSorter extends SorterBase {
    private ButtonGroup<RadiusSortButton> groupRadius;
    private RadiusSorterListener listener;
    private SRScrollPane paneRadius;
    private Array<RadiusSortButton> sortersRadius;
    private final SortButton.SortButtonListener listenerDiskSize = new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.RadiusSorter.1
        @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
        public void checked(SortButton sender) {
            RadiusSortButton button = (RadiusSortButton) sender;
            if (RadiusSorter.this.listener != null) {
                RadiusSorter.this.listener.showItemByRadius(button.getRadius());
            }
        }
    };
    private Table tableType = new Table();
    private Table tableRadius = new Table();

    public interface RadiusSorterListener {
        void showItemByRadius(float f);
    }

    public RadiusSorter() {
        Table t = new Table();
        t.add(this.tableRadius).expand().left();
        this.paneRadius = new SRScrollPane(t);
        this.groupRadius = new ButtonGroup<>();
        this.groupRadius.setMaxCheckCount(1);
        this.groupRadius.setMinCheckCount(1);
        this.sortersRadius = new Array<>();
        this.tableType.defaults().pad(4.0f);
        add(this.tableType).growY();
        this.tableRadius.defaults().pad(4.0f);
        add(this.paneRadius).grow();
    }

    public static RadiusSorter newInstance() {
        RadiusSorter instance = new RadiusSorter();
        return instance;
    }

    public void init(FloatArray diskRadiuses) {
        this.sortersRadius.clear();
        this.groupRadius.clear();
        this.groupRadius.setMinCheckCount(0);
        int size = diskRadiuses.size;
        for (int i = 0; i < size; i++) {
            RadiusSortButton button = RadiusSortButton.newInstance(diskRadiuses.get(i), this.listenerDiskSize);
            this.groupRadius.add(button);
            this.sortersRadius.add(button);
        }
        this.groupRadius.setMinCheckCount(1);
        showFirstRadius();
    }

    public void init(List<WidgetContainer<UpgradeWidget<?>>> widgets, UpgradeType upgradeType) {
        BaseTires upgrade;
        FloatArray diskRadiuses = new FloatArray();
        for (WidgetContainer<UpgradeWidget<?>> widget : widgets) {
            CarUpgrade carUpgrade = ((UpgradeWidget) widget.getWidget()).getCarUpgrade();
            if (carUpgrade.getType() == upgradeType) {
                if (carUpgrade.getType() == UpgradeType.DISK) {
                    BaseDisk upgrade2 = (BaseDisk) carUpgrade.getBaseUpgrade();
                    if (upgrade2 != null && !diskRadiuses.contains(upgrade2.getRadius())) {
                        diskRadiuses.add(upgrade2.getRadius());
                    }
                } else if (carUpgrade.getType() == UpgradeType.TIRES && (upgrade = (BaseTires) carUpgrade.getBaseUpgrade()) != null && !diskRadiuses.contains(upgrade.getRadius())) {
                    diskRadiuses.add(upgrade.getRadius());
                }
            }
        }
        diskRadiuses.sort();
        init(diskRadiuses);
    }

    public void showFirstRadius() {
        this.tableRadius.clear();
        for (RadiusSortButton button : this.sortersRadius) {
            this.tableRadius.add(button);
        }
        RadiusSortButton button2 = (RadiusSortButton) this.groupRadius.getChecked();
        if (button2 == null && this.groupRadius.getButtons().size > 0) {
            ((RadiusSortButton) this.groupRadius.getButtons().first()).setChecked(true);
        }
    }

    public void showRadius(float radius) {
        for (RadiusSortButton button : this.sortersRadius) {
            if (radius == button.getRadius()) {
                if (button.isChecked()) {
                    if (this.listener != null) {
                        this.listener.showItemByRadius(button.getRadius());
                        return;
                    }
                    return;
                }
                button.setChecked(true);
                return;
            }
        }
        showFirstRadius();
    }

    public void setListener(RadiusSorterListener listener) {
        this.listener = listener;
    }

    private static class RadiusSortButton extends SortButton {
        private float radius;

        protected RadiusSortButton(float radius, SortButton.SortButtonListener listener) {
            super(String.format("R%.0f", Float.valueOf(radius)), listener);
            getLabelCell().width(180.0f);
            this.radius = radius;
        }

        public static RadiusSortButton newInstance(float radius, SortButton.SortButtonListener listener) {
            RadiusSortButton instance = new RadiusSortButton(radius, listener);
            return instance;
        }

        public float getRadius() {
            return this.radius;
        }
    }
}
