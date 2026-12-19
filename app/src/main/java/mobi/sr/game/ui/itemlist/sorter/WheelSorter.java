package mobi.sr.game.ui.itemlist.sorter;

import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.FloatArray;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.game.ui.itemlist.WidgetContainer;
import mobi.sr.logic.car.base.BaseDisk;
import mobi.sr.logic.car.base.BaseTires;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class WheelSorter extends SorterBase {
    private ButtonGroup<RadiusSortButton> groupDisks;
    private ButtonGroup<RadiusSortButton> groupTires;
    private ButtonGroup<SortButton> groupType;
    private WheelSorterListener listener;
    private SRScrollPane paneRadius;
    private float selectTiresRadius;
    private SortButton sortButtonDisk;
    private SortButton sortButtonTires;
    private Array<RadiusSortButton> sortersDisks;
    private Array<RadiusSortButton> sortersTires;
    private final SortButton.SortButtonListener listenerDiskSize = new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.WheelSorter.1
        @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
        public void checked(SortButton sender) {
            if (WheelSorter.this.sortButtonDisk.isChecked()) {
                RadiusSortButton button = (RadiusSortButton) sender;
                if (WheelSorter.this.listener != null) {
                    WheelSorter.this.listener.showDisks(button.getRadius());
                }
            }
        }
    };
    private final SortButton.SortButtonListener listenerTiresSize = new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.WheelSorter.2
        @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
        public void checked(SortButton sender) {
            if (WheelSorter.this.sortButtonTires.isChecked()) {
                RadiusSortButton button = (RadiusSortButton) sender;
                if (WheelSorter.this.listener != null) {
                    WheelSorter.this.listener.showTires(button.getRadius());
                }
            }
        }
    };
    private Table tableType = new Table();
    private Table tableRadius = new Table();

    /* JADX INFO: loaded from: classes3.dex */
    public interface WheelSorterListener {
        void showDisks(float f);

        void showTires(float f);
    }

    public WheelSorter() {
        Table t = new Table();
        t.add(this.tableRadius).expand().left();
        this.paneRadius = new SRScrollPane(t);
        this.groupType = new ButtonGroup<>();
        this.groupType.setMaxCheckCount(1);
        this.groupType.setMinCheckCount(1);
        this.groupDisks = new ButtonGroup<>();
        this.groupDisks.setMaxCheckCount(1);
        this.groupDisks.setMinCheckCount(1);
        this.groupTires = new ButtonGroup<>();
        this.groupTires.setMaxCheckCount(1);
        this.groupTires.setMinCheckCount(1);
        this.sortersDisks = new Array<>();
        this.sortersTires = new Array<>();
        this.sortButtonDisk = SortButton.newInstance(SRGame.getInstance().getString("L_WHEEL_SORTER_DISK", new Object[0]), new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.WheelSorter.3
            @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
            public void checked(SortButton sender) {
                WheelSorter.this.showDisks();
            }
        });
        this.sortButtonTires = SortButton.newInstance(SRGame.getInstance().getString("L_WHEEL_SORTER_TIRES", new Object[0]), new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.WheelSorter.4
            @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
            public void checked(SortButton sender) {
                WheelSorter.this.showTires();
            }
        });
        this.groupType.add(this.sortButtonDisk);
        this.groupType.add(this.sortButtonTires);
        this.tableType.defaults().pad(4.0f);
        this.tableType.add(this.sortButtonDisk);
        this.tableType.add(this.sortButtonTires);
        add(this.tableType).growY();
        this.tableRadius.defaults().pad(4.0f);
        add(this.paneRadius).grow();
        this.selectTiresRadius = 0.0f;
    }

    public static WheelSorter newInstance() {
        WheelSorter instance = new WheelSorter();
        return instance;
    }

    private void init(FloatArray diskRadiuses, FloatArray tiresRadiuses) {
        this.sortersDisks.clear();
        this.sortersTires.clear();
        this.groupDisks.clear();
        this.groupTires.clear();
        this.groupDisks.setMinCheckCount(0);
        this.groupTires.setMinCheckCount(0);
        int size = diskRadiuses.size;
        for (int i = 0; i < size; i++) {
            RadiusSortButton button = RadiusSortButton.newInstance(diskRadiuses.get(i), this.listenerDiskSize);
            this.groupDisks.add(button);
            this.sortersDisks.add(button);
        }
        int size2 = tiresRadiuses.size;
        for (int i2 = 0; i2 < size2; i2++) {
            RadiusSortButton button2 = RadiusSortButton.newInstance(tiresRadiuses.get(i2), this.listenerTiresSize);
            this.groupTires.add(button2);
            this.sortersTires.add(button2);
        }
        this.groupDisks.setMinCheckCount(1);
        this.groupTires.setMinCheckCount(1);
        if (this.sortButtonDisk.isChecked()) {
            showDisks();
        } else if (this.sortButtonTires.isChecked()) {
            showTires();
        }
    }

    public void init(ArrayList<Upgrade> upgrades) {
        FloatArray diskRadiuses = new FloatArray();
        FloatArray tiresRadiuses = new FloatArray();
        for (Upgrade upgrade : upgrades) {
            if (upgrade.getType() == UpgradeType.DISK) {
                BaseDisk disk = (BaseDisk) upgrade;
                if (!diskRadiuses.contains(disk.getRadius())) {
                    diskRadiuses.add(disk.getRadius());
                }
            } else if (upgrade.getType() == UpgradeType.TIRES) {
                BaseTires tires = (BaseTires) upgrade;
                if (!tiresRadiuses.contains(tires.getRadius())) {
                    tiresRadiuses.add(tires.getRadius());
                }
            }
        }
        diskRadiuses.sort();
        tiresRadiuses.sort();
        init(diskRadiuses, tiresRadiuses);
    }

    public void init(List<WidgetContainer<UpgradeWidget<?>>> widgets) {
        BaseTires tires;
        FloatArray diskRadiuses = new FloatArray();
        FloatArray tiresRadiuses = new FloatArray();
        for (WidgetContainer<UpgradeWidget<?>> widget : widgets) {
            CarUpgrade carUpgrade = ((UpgradeWidget) widget.getWidget()).getCarUpgrade();
            if (carUpgrade.getType() == UpgradeType.DISK) {
                BaseDisk disk = (BaseDisk) carUpgrade.getBaseUpgrade();
                if (disk != null && !diskRadiuses.contains(disk.getRadius())) {
                    diskRadiuses.add(disk.getRadius());
                }
            } else if (carUpgrade.getType() == UpgradeType.TIRES && (tires = (BaseTires) carUpgrade.getBaseUpgrade()) != null && !tiresRadiuses.contains(tires.getRadius())) {
                tiresRadiuses.add(tires.getRadius());
            }
        }
        diskRadiuses.sort();
        tiresRadiuses.sort();
        init(diskRadiuses, tiresRadiuses);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDisks() {
        this.tableRadius.clear();
        Iterator<RadiusSortButton> it = this.sortersDisks.iterator();
        while (it.hasNext()) {
            this.tableRadius.add(it.next());
        }
        RadiusSortButton button = (RadiusSortButton) this.groupDisks.getChecked();
        if (button == null) {
            if (this.groupDisks.getButtons().size > 0) {
                ((RadiusSortButton) this.groupDisks.getButtons().first()).setChecked(true);
                return;
            } else {
                if (this.listener != null) {
                    this.listener.showDisks(0.0f);
                    return;
                }
                return;
            }
        }
        if (this.listener != null) {
            this.listener.showDisks(button.getRadius());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showTires() {
        this.tableRadius.clear();
        for (RadiusSortButton button : this.sortersTires) {
            if (this.selectTiresRadius == button.getRadius()) {
                this.tableRadius.add(button);
                if (button.isChecked()) {
                    if (this.listener != null) {
                        this.listener.showTires(button.getRadius());
                        return;
                    }
                    return;
                }
                button.setChecked(true);
                return;
            }
        }
        if (this.listener != null) {
            this.listener.showTires(this.selectTiresRadius);
        }
    }

    public void selectTires(float radius) {
        this.selectTiresRadius = radius;
        if (this.sortButtonTires.isChecked()) {
            showTires();
        }
    }

    public boolean isCheckedDisk() {
        return this.sortButtonDisk.isChecked();
    }

    public void setCheckedDisk() {
        if (this.sortButtonDisk.isChecked()) {
            showDisks();
        } else {
            this.sortButtonDisk.setChecked(true);
        }
    }

    public boolean isCheckedTires() {
        return this.sortButtonTires.isChecked();
    }

    public void setCheckedTires() {
        if (this.sortButtonTires.isChecked()) {
            showTires();
        } else {
            this.sortButtonTires.setChecked(true);
        }
    }

    public void setListener(WheelSorterListener listener) {
        this.listener = listener;
    }

    /* JADX INFO: loaded from: classes3.dex */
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
