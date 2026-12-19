package mobi.sr.game.ui.itemlist.sorter;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Array;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class AllVerticalSorter extends SorterBase {
    private static final int BID_ALL = -1;
    private int buttonIds;
    private ButtonGroup<SortButton> group;
    private AllVerticalSorterListener listener;
    private SRScrollPane pane;
    private SortButton sortButtonAll;
    private Array<UpgradeSortButton> upgradeSortButtons;
    private final SortButton.SortButtonListener sortButtonListener = new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.AllVerticalSorter.1
        @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
        public void checked(SortButton sender) {
            int id = sender.getId();
            if (id == -1) {
                if (AllVerticalSorter.this.listener != null) {
                    AllVerticalSorter.this.listener.allChecked();
                }
            } else {
                UpgradeType type = ((UpgradeSortButton) AllVerticalSorter.this.upgradeSortButtons.get(id)).getUpgradeType();
                if (AllVerticalSorter.this.listener != null) {
                    AllVerticalSorter.this.listener.upgradeChecked(type);
                }
            }
        }
    };
    private Table table = new Table();

    public interface AllVerticalSorterListener {
        void allChecked();

        void upgradeChecked(UpgradeType upgradeType);
    }

    private AllVerticalSorter() {
        Table t = new Table() { // from class: mobi.sr.game.ui.itemlist.sorter.AllVerticalSorter.2
            @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.utils.Cullable
            public void setCullingArea(Rectangle cullingArea) {
                super.setCullingArea(cullingArea);
                AllVerticalSorter.this.table.setCullingArea(cullingArea);
            }
        };
        t.add(this.table).expand().fillX().top();
        t.padTop(60.0f);
        t.padBottom(60.0f);
        this.pane = new SRScrollPane(t);
        add(this.pane).grow();
        this.group = new ButtonGroup<>();
        this.group.setMinCheckCount(1);
        this.group.setMaxCheckCount(1);
        this.upgradeSortButtons = new Array<>();
        this.table.defaults().growX().padLeft(12.0f).padRight(8.0f).padTop(8.0f).padBottom(8.0f);
        this.sortButtonAll = SortButton.newInstance(SRGame.getInstance().getString("L_ALL_VERTICAL_SORTER_ALL", new Object[0]), -1, this.sortButtonListener);
        this.group.add(this.sortButtonAll);
        this.table.add(this.sortButtonAll).row();
        this.buttonIds = 0;
        addUpgradeButton(UpgradeType.TRUNK_PART);
        addUpgradeButton(UpgradeType.ROOF_PART);
        addUpgradeButton(UpgradeType.WHEEL_PART);
        addUpgradeButton(UpgradeType.FRAME_PART);
        addUpgradeButton(UpgradeType.FRONT_BUMPER);
        addUpgradeButton(UpgradeType.REAR_BUMPER);
        addUpgradeButton(UpgradeType.CENTER_BUMPER);
        addUpgradeButton(UpgradeType.SPOILER);
        addUpgradeButton(UpgradeType.HEADLIGHT);
        addUpgradeButton(UpgradeType.NEON);
        addUpgradeButton(UpgradeType.NEON_DISK);
        addUpgradeButton(UpgradeType.SPRING);
        addUpgradeButton(UpgradeType.SUSPENSION);
        addUpgradeButton(UpgradeType.DISK);
        addUpgradeButton(UpgradeType.TIRES);
        addUpgradeButton(UpgradeType.BRAKE);
        addUpgradeButton(UpgradeType.BRAKE_PAD);
        addUpgradeButton(UpgradeType.PNEUMATIC_SUSPENSION);
        addUpgradeButton(UpgradeType.TURBO_1);
        addUpgradeButton(UpgradeType.TURBO_2);
        addUpgradeButton(UpgradeType.TRANSMISSION);
        addUpgradeButton(UpgradeType.DIFFERENTIAL);
    }

    public static AllVerticalSorter newInstance() {
        AllVerticalSorter instance = new AllVerticalSorter();
        return instance;
    }

    private void addUpgradeButton(UpgradeType upgradeType) {
        int i = this.buttonIds;
        this.buttonIds = i + 1;
        UpgradeSortButton button = UpgradeSortButton.newInstance(upgradeType, i, this.sortButtonListener);
        this.upgradeSortButtons.add(button);
        this.group.add(button);
        this.table.add(button).row();
    }

    public boolean isAllChecked() {
        return this.group.getChecked() == this.sortButtonAll;
    }

    public boolean isUpgradeChecked() {
        return this.group.getChecked() != this.sortButtonAll;
    }

    public UpgradeType getUpgradeChecked() {
        SortButton button = (SortButton) this.group.getChecked();
        if (button.getId() == -1) {
            return null;
        }
        return this.upgradeSortButtons.get(button.getId()).getUpgradeType();
    }

    public void setListener(AllVerticalSorterListener listener) {
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return 300.0f;
    }
}
