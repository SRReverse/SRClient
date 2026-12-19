package mobi.sr.game.ui.itemlist.sorter;

import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import mobi.sr.game.SRGame;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;

/* JADX INFO: loaded from: classes3.dex */
public class BodySorter extends SorterBase {
    private BodySortButton buttonCenterBumper;
    private BodySortButton buttonFrame;
    private BodySortButton buttonFrontBumper;
    private BodySortButton buttonHood;
    private BodySortButton buttonRearBumper;
    private BodySortButton buttonRoof;
    private BodySortButton buttonSpoiler;
    private BodySortButton buttonTrunk;
    private BodySorterListener listener;
    private ButtonGroup<BodySortButton> buttonGroup = new ButtonGroup<>();

    public interface BodySorterListener {
        void showCenterBumper();

        void showFrame();

        void showFrontBumper();

        void showHood();

        void showRearBumper();

        void showRoof();

        void showSpoiler();

        void showTrunk();
    }

    private BodySorter() {
        this.buttonGroup.setMaxCheckCount(1);
        this.buttonGroup.setMinCheckCount(1);
        this.buttonRearBumper = BodySortButton.newInstance(SRGame.getInstance().getString("L_BODY_SORTER_REAR_BUMPER", new Object[0]), new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.BodySorter.1
            @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
            public void checked(SortButton sender) {
                if (BodySorter.this.listener != null) {
                    BodySorter.this.listener.showRearBumper();
                }
            }
        });
        this.buttonTrunk = BodySortButton.newInstance(SRGame.getInstance().getString("L_BODY_SORTER_TRUNK", new Object[0]), new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.BodySorter.2
            @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
            public void checked(SortButton sender) {
                if (BodySorter.this.listener != null) {
                    BodySorter.this.listener.showTrunk();
                }
            }
        });
        this.buttonSpoiler = BodySortButton.newInstance(SRGame.getInstance().getString("L_BODY_SORTER_SPOILER", new Object[0]), new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.BodySorter.3
            @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
            public void checked(SortButton sender) {
                if (BodySorter.this.listener != null) {
                    BodySorter.this.listener.showSpoiler();
                }
            }
        });
        this.buttonFrame = BodySortButton.newInstance(SRGame.getInstance().getString("L_BODY_SORTER_FRAME", new Object[0]), new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.BodySorter.4
            @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
            public void checked(SortButton sender) {
                if (BodySorter.this.listener != null) {
                    BodySorter.this.listener.showFrame();
                }
            }
        });
        this.buttonRoof = BodySortButton.newInstance(SRGame.getInstance().getString("L_BODY_SORTER_ROOF", new Object[0]), new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.BodySorter.5
            @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
            public void checked(SortButton sender) {
                if (BodySorter.this.listener != null) {
                    BodySorter.this.listener.showRoof();
                }
            }
        });
        this.buttonHood = BodySortButton.newInstance(SRGame.getInstance().getString("L_BODY_SORTER_HOOD", new Object[0]), new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.BodySorter.6
            @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
            public void checked(SortButton sender) {
                if (BodySorter.this.listener != null) {
                    BodySorter.this.listener.showHood();
                }
            }
        });
        this.buttonFrontBumper = BodySortButton.newInstance(SRGame.getInstance().getString("L_BODY_SORTER_FRONT_BUMPER", new Object[0]), new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.BodySorter.7
            @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
            public void checked(SortButton sender) {
                if (BodySorter.this.listener != null) {
                    BodySorter.this.listener.showFrontBumper();
                }
            }
        });
        this.buttonCenterBumper = BodySortButton.newInstance(SRGame.getInstance().getString("L_BODY_SORTER_CENTER_BUMPER", new Object[0]), new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.BodySorter.8
            @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
            public void checked(SortButton sender) {
                if (BodySorter.this.listener != null) {
                    BodySorter.this.listener.showCenterBumper();
                }
            }
        });
        this.buttonRearBumper.setSlotType(UpgradeSlotType.REAR_BUMPER_SLOT);
        this.buttonTrunk.setSlotType(UpgradeSlotType.TRUNK_SLOT);
        this.buttonSpoiler.setSlotType(UpgradeSlotType.SPOILER_SLOT);
        this.buttonFrame.setSlotType(UpgradeSlotType.FRAME_SLOT);
        this.buttonRoof.setSlotType(UpgradeSlotType.ROOF_SLOT);
        this.buttonHood.setSlotType(UpgradeSlotType.HOOD_SLOT);
        this.buttonFrontBumper.setSlotType(UpgradeSlotType.FRONT_BUMPER_SLOT);
        this.buttonCenterBumper.setSlotType(UpgradeSlotType.CENTER_BUMPER_SLOT);
        defaults().expandX().growY().pad(4.0f);
        add(this.buttonRearBumper);
        add(this.buttonTrunk);
        add(this.buttonSpoiler);
        add(this.buttonFrame);
        add(this.buttonRoof);
        add(this.buttonHood);
        add(this.buttonFrontBumper);
        add(this.buttonCenterBumper);
        this.buttonGroup.add(this.buttonRearBumper);
        this.buttonGroup.add(this.buttonTrunk);
        this.buttonGroup.add(this.buttonSpoiler);
        this.buttonGroup.add(this.buttonFrame);
        this.buttonGroup.add(this.buttonRoof);
        this.buttonGroup.add(this.buttonHood);
        this.buttonGroup.add(this.buttonFrontBumper);
        this.buttonGroup.add(this.buttonCenterBumper);
    }

    public UpgradeSlotType getCheckedSlotType() {
        BodySortButton button = (BodySortButton) this.buttonGroup.getChecked();
        if (button != null) {
            return button.getSlotType();
        }
        return null;
    }

    public void setCheckedSlotType(UpgradeSlotType slotType) {
        for (BodySortButton button : this.buttonGroup.getButtons()) {
            if (button.getSlotType() == slotType) {
                button.setChecked(true);
                return;
            }
        }
    }

    public static BodySorter newInstance() {
        BodySorter instance = new BodySorter();
        return instance;
    }

    public void setListener(BodySorterListener listener) {
        this.listener = listener;
    }

    public static class BodySortButton extends SortButton {
        private UpgradeSlotType slotType;

        protected BodySortButton(String text, SortButton.SortButtonListener listener) {
            super(text, listener);
        }

        public static BodySortButton newInstance(String text, SortButton.SortButtonListener listener) {
            BodySortButton instance = new BodySortButton(text, listener);
            return instance;
        }

        public UpgradeSlotType getSlotType() {
            return this.slotType;
        }

        public void setSlotType(UpgradeSlotType slotType) {
            this.slotType = slotType;
        }
    }
}
