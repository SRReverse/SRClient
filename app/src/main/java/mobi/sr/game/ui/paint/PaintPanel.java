package mobi.sr.game.ui.paint;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Disableable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.AbstractButton;
import mobi.sr.game.ui.AbstractGroupButton;
import mobi.sr.game.ui.IAbstractButton;
import mobi.sr.game.ui.IAbstractGroupButton;
import mobi.sr.game.ui.SRButton;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.base.BaseColor;
import mobi.sr.logic.car.paint.PaintCmdType;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class PaintPanel extends Container {
    private List<BaseColor> carColors;
    private PaintColorSection colorSection;
    private List<BaseColor> diskColors;
    private PaintPanelListener listener;
    private PaintsListSection paintsSection;
    private TabGroup tabGroup;
    private List<BaseColor> tintColors;

    public interface PaintPanelListener {
        void colorClicked(Tab.TabType tabType, BaseColor baseColor);

        void decalsClicked();

        void deleteClicked(long j);

        void loadClicked();

        void paintClicked(long j);

        void renameClicked(long j, String str);

        void saveClicked();

        void shareClicked(long j);

        void tabClicked(Tab.TabType tabType);

        void unshareClicked(long j);
    }

    protected PaintPanel(TextureAtlas atlas) {
        this.tabGroup = TabGroup.newInstance(atlas);
        this.colorSection = PaintColorSection.newInstance(atlas);
        this.paintsSection = PaintsListSection.newInstance(atlas);
        addActor(this.colorSection);
        addActor(this.paintsSection);
        addActor(this.tabGroup);
        addListeners();
    }

    private void addListeners() {
        this.tabGroup.setListener(new TabGroup.TabGroupListener() { // from class: mobi.sr.game.ui.paint.PaintPanel.1
            @Override // mobi.sr.game.ui.paint.PaintPanel.TabGroup.TabGroupListener
            public void tabSelected(Tab.TabType type) {
                if (PaintPanel.this.listener != null) {
                    PaintPanel.this.listener.tabClicked(type);
                }
            }

            @Override // mobi.sr.game.ui.paint.PaintPanel.TabGroup.TabGroupListener
            public void decalsClicked() {
                if (PaintPanel.this.listener != null) {
                    PaintPanel.this.listener.decalsClicked();
                }
            }
        });
        this.colorSection.setListener(new PaintColorSection.ColorSectionListener() { // from class: mobi.sr.game.ui.paint.PaintPanel.2
            @Override // mobi.sr.game.ui.paint.PaintColorSection.ColorSectionListener
            public void colorClicked(BaseColor baseColor) {
                if (PaintPanel.this.listener != null) {
                    PaintPanel.this.listener.colorClicked(PaintPanel.this.tabGroup.getChecked().getType(), baseColor);
                }
            }
        });
        this.paintsSection.setListener(new PaintsListSection.PaintsListSectionListener() { // from class: mobi.sr.game.ui.paint.PaintPanel.3
            @Override // mobi.sr.game.ui.paint.PaintsListSection.PaintsListSectionListener
            public void paintClicked(long paintId) {
                if (PaintPanel.this.listener != null) {
                    PaintPanel.this.listener.paintClicked(paintId);
                }
            }

            @Override // mobi.sr.game.ui.paint.PaintsListSection.PaintsListSectionListener
            public void deletePaint(long paintId) {
                if (PaintPanel.this.listener != null) {
                    PaintPanel.this.listener.deleteClicked(paintId);
                }
            }

            @Override // mobi.sr.game.ui.paint.PaintsListSection.PaintsListSectionListener
            public void renamePaint(long paintId, String name) {
                if (PaintPanel.this.listener != null) {
                    PaintPanel.this.listener.renameClicked(paintId, name);
                }
            }

            @Override // mobi.sr.game.ui.paint.PaintsListSection.PaintsListSectionListener
            public void saveClicked() {
                if (PaintPanel.this.listener != null) {
                    PaintPanel.this.listener.saveClicked();
                }
            }

            @Override // mobi.sr.game.ui.paint.PaintsListSection.PaintsListSectionListener
            public void sharePaint(long paintId) {
                if (PaintPanel.this.listener != null) {
                    PaintPanel.this.listener.shareClicked(paintId);
                }
            }

            @Override // mobi.sr.game.ui.paint.PaintsListSection.PaintsListSectionListener
            public void unSharePaint(long paintId) {
                if (PaintPanel.this.listener != null) {
                    PaintPanel.this.listener.unshareClicked(paintId);
                }
            }

            @Override // mobi.sr.game.ui.paint.PaintsListSection.PaintsListSectionListener
            public void loadClicked() {
                if (PaintPanel.this.listener != null) {
                    PaintPanel.this.listener.loadClicked();
                }
            }
        });
    }

    public static PaintPanel newInstance(TextureAtlas atlas) {
        PaintPanel panel = new PaintPanel(atlas);
        return panel;
    }

    public void setListener(PaintPanelListener listener) {
        this.listener = listener;
    }

    public void setCarColors(List<BaseColor> colors) {
        this.carColors = colors;
    }

    public void setDiskColors(List<BaseColor> colors) {
        this.diskColors = colors;
    }

    public void setTintColors(List<BaseColor> tintColors) {
        this.tintColors = tintColors;
    }

    public void showCarColors() {
        this.colorSection.setVisible(true);
        this.colorSection.setColors(this.carColors);
        this.paintsSection.setVisible(false);
    }

    public void showDiskColors() {
        this.colorSection.setVisible(true);
        this.colorSection.setColorsWithEmpty(this.diskColors);
        this.paintsSection.setVisible(false);
    }

    public void showTintColors() {
        this.colorSection.setVisible(true);
        this.colorSection.setColors(this.tintColors);
        this.paintsSection.setVisible(false);
    }

    public void setColorSelected(BaseColor baseColor) {
        this.colorSection.setColorSelected(baseColor);
    }

    public void setColorPrice(Money price) {
        this.colorSection.setColorPrice(price);
    }

    public void hideColors() {
        this.colorSection.setColors(null);
    }

    public void showPaintsList() {
        this.colorSection.setVisible(false);
        int baseCarId = SRGame.getInstance().getUser().getGarage().getCurrentCar().getBaseId();
        this.paintsSection.setPaintsList(SRGame.getInstance().getUser().getUserPaints().getItems(baseCarId));
        this.paintsSection.setVisible(true);
    }

    public void updatePaintsList() {
        int baseCarId = SRGame.getInstance().getUser().getGarage().getCurrentCar().getBaseId();
        this.paintsSection.setPaintsList(SRGame.getInstance().getUser().getUserPaints().getItems(baseCarId));
    }

    public void setSavePaintButtonDisabled(boolean disabled) {
        this.paintsSection.getButtonSave().setDisabled(disabled);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float height = getHeight();
        this.tabGroup.setPosition(0.0f, 0.0f);
        this.tabGroup.setSize(this.tabGroup.getPrefWidth(), height);
        this.colorSection.setPosition(this.tabGroup.getWidth() - 4.0f, 0.0f);
        this.colorSection.setSize(this.colorSection.getPrefWidth(), height);
        this.paintsSection.setPosition(this.tabGroup.getWidth() - 4.0f, 0.0f);
        this.paintsSection.setSize(this.paintsSection.getPrefWidth(), height);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return (this.tabGroup.getPrefWidth() + this.colorSection.getPrefWidth()) - 4.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.colorSection.getPrefHeight();
    }

    public void setVisibleRearBumper(boolean visible) {
        this.tabGroup.setVisibleRearBumper(visible);
    }

    public boolean isVisibleRearBumper() {
        return this.tabGroup.isVisibleRearBumper();
    }

    public void setVisibleCenterBumper(boolean visible) {
        this.tabGroup.setVisibleCenterBumper(visible);
    }

    public boolean isVisibleCenterBumper() {
        return this.tabGroup.isVisibleCenterBumper();
    }

    public void setVisibleFrontBumper(boolean visible) {
        this.tabGroup.setVisibleFrontBumper(visible);
    }

    public void setVisibleRims(boolean visible) {
        this.tabGroup.setVisibleRims(visible);
    }

    public void setVisibleRimsFront(boolean visible) {
        this.tabGroup.setVisibleRimsFront(visible);
    }

    public boolean isVisibleFrontBumper() {
        return this.tabGroup.isVisibleFrontBumper();
    }

    public void reset() {
        this.tabGroup.setFullChecked();
        showCarColors();
    }

    public static class TabGroup extends Container implements IAbstractGroupButton<Tab> {
        private Cell<Tab> cellCenterBumper;
        private Cell<Tab> cellFrontBumper;
        private Cell<Tab> cellRearBumper;
        private Cell<Tab> cellRim;
        private Cell<Tab> cellRimFront;
        private TabGroupListener listener;
        private Tab tabBody;
        private Tab tabCenterBumper;
        private TabUnchecked tabDecals;
        private Tab tabDisk;
        private Tab tabDiskFront;
        private Tab tabFrontBumper;
        private Tab tabFull;
        private Tab tabPaintsList;
        private Tab tabRearBumber;
        private Tab tabRim;
        private Tab tabRimFront;
        private Tab tabTinting;
        private AbstractGroupButton<Tab> group = new AbstractGroupButton<>(false);
        private Table root = new Table();

        public interface TabGroupListener {
            void decalsClicked();

            void tabSelected(Tab.TabType tabType);
        }

        private TabGroup(TextureAtlas atlas) {
            this.root.padTop(4.0f);
            this.root.top();
            this.root.setFillParent(true);
            this.tabDisk = Tab.newInstance(atlas, Tab.TabType.DISK);
            this.tabRim = Tab.newInstance(atlas, Tab.TabType.RIM);
            this.tabDiskFront = Tab.newInstance(atlas, Tab.TabType.DISK_FRONT);
            this.tabRimFront = Tab.newInstance(atlas, Tab.TabType.RIM_FRONT);
            this.tabFrontBumper = Tab.newInstance(atlas, Tab.TabType.FRONT_BUMPER);
            this.tabRearBumber = Tab.newInstance(atlas, Tab.TabType.REAR_BUMPER);
            this.tabBody = Tab.newInstance(atlas, Tab.TabType.BODY);
            this.tabCenterBumper = Tab.newInstance(atlas, Tab.TabType.CENTER_BUMPER);
            this.tabTinting = Tab.newInstance(atlas, Tab.TabType.TINTING);
            this.tabDecals = TabUnchecked.newInstance(atlas, SRGame.getInstance().getString("L_PAINT_PANEL_SMALL_DECALS", new Object[0]));
            this.tabFull = Tab.newInstance(atlas, Tab.TabType.FULL);
            this.tabPaintsList = Tab.newInstance(atlas, Tab.TabType.PAINTS_SELECT);
            this.group.addButton(this.tabFull);
            this.group.addButton(this.tabBody);
            this.group.addButton(this.tabFrontBumper);
            this.group.addButton(this.tabRearBumber);
            this.group.addButton(this.tabCenterBumper);
            this.group.addButton(this.tabDisk);
            this.group.addButton(this.tabRim);
            this.group.addButton(this.tabDiskFront);
            this.group.addButton(this.tabRimFront);
            this.group.addButton(this.tabTinting);
            this.group.addButton(this.tabPaintsList);
            this.root.defaults().padTop(2.0f).padBottom(2.0f).right();
            this.root.add(this.tabFull).row();
            this.root.add(this.tabBody).row();
            this.cellFrontBumper = this.root.add(this.tabFrontBumper);
            this.cellFrontBumper.row();
            this.cellRearBumper = this.root.add(this.tabRearBumber);
            this.cellRearBumper.row();
            this.cellCenterBumper = this.root.add(this.tabCenterBumper);
            this.cellCenterBumper.row();
            this.root.add(this.tabDisk).row();
            this.root.add(this.tabDiskFront).row();
            this.cellRim = this.root.add(this.tabRim);
            this.cellRim.row();
            this.cellRimFront = this.root.add(this.tabRimFront);
            this.cellRimFront.row();
            this.root.add(this.tabTinting).row();
            this.root.add(this.tabDecals).row();
            this.root.add(this.tabPaintsList).row();
            setTouchable(Touchable.childrenOnly);
            addActor(this.root);
            addListeners();
        }

        private void addListeners() {
            this.group.setListener(new UIUtils.ChangeListener<Tab>() { // from class: mobi.sr.game.ui.paint.PaintPanel.TabGroup.1
                @Override // mobi.sr.game.ui.UIUtils.ChangeListener
                public void onChanged(Tab sender) {
                    if (TabGroup.this.listener != null) {
                        TabGroup.this.listener.tabSelected(sender.getType());
                    }
                }
            });
            this.tabDecals.getButton().addObserver(new IObserver() { // from class: mobi.sr.game.ui.paint.PaintPanel.TabGroup.2
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1 && TabGroup.this.listener != null) {
                        TabGroup.this.listener.decalsClicked();
                    }
                }
            });
        }

        public static TabGroup newInstance(TextureAtlas atlas) {
            TabGroup instance = new TabGroup(atlas);
            return instance;
        }

        public Tab getCheckedTab() {
            return (Tab) this.group.getChecked();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return 280.0f;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.root.getPrefHeight();
        }

        public void setListener(TabGroupListener listener) {
            this.listener = listener;
        }

        @Override // mobi.sr.game.ui.IAbstractGroupButton
        public void addButton(Tab button) {
            this.group.addButton(button);
        }

        @Override // mobi.sr.game.ui.IAbstractGroupButton
        public void removeButton(Tab button) {
            this.group.removeButton(button);
        }

        @Override // mobi.sr.game.ui.IAbstractGroupButton
        public Tab getChecked() {
            return (Tab) this.group.getChecked();
        }

        @Override // mobi.sr.game.ui.IAbstractGroupButton
        public void setChecked(Tab button) {
            this.group.setChecked(button);
        }

        @Override // mobi.sr.game.ui.IAbstractGroupButton
        public void setChecked(Tab button, boolean notify) {
            this.group.setChecked(button, notify);
        }

        @Override // mobi.sr.game.ui.IAbstractGroupButton
        public void setListener(UIUtils.ChangeListener<Tab> listener) {
            this.group.setListener(listener);
        }

        public void setFullChecked() {
            this.group.setChecked(this.tabFull);
        }

        public void setVisibleRearBumper(boolean visible) {
            this.tabRearBumber.setVisible(visible);
            float padding = visible ? 2.0f : 0.0f;
            this.cellRearBumper.padTop(padding).padBottom(padding);
            this.root.invalidate();
        }

        public boolean isVisibleRearBumper() {
            return this.tabRearBumber.isVisible();
        }

        public void setVisibleCenterBumper(boolean visible) {
            this.tabCenterBumper.setVisible(visible);
            float padding = visible ? 2.0f : 0.0f;
            this.cellCenterBumper.padTop(padding).padBottom(padding);
            this.root.invalidate();
        }

        public boolean isVisibleCenterBumper() {
            return this.tabCenterBumper.isVisible();
        }

        public void setVisibleFrontBumper(boolean visible) {
            this.tabFrontBumper.setVisible(visible);
            float padding = visible ? 2.0f : 0.0f;
            this.cellFrontBumper.padTop(padding).padBottom(padding);
            this.root.invalidate();
        }

        public boolean isVisibleFrontBumper() {
            return this.tabFrontBumper.isVisible();
        }

        public void setVisibleRims(boolean visible) {
            this.tabRim.setVisible(visible);
            float padding = visible ? 2.0f : 0.0f;
            this.cellRim.padTop(padding).padBottom(padding);
            this.root.invalidate();
        }

        public void setVisibleRimsFront(boolean visible) {
            this.tabRimFront.setVisible(visible);
            float padding = visible ? 2.0f : 0.0f;
            this.cellRimFront.padTop(padding).padBottom(padding);
            this.root.invalidate();
        }

        @Override // mobi.sr.game.ui.IAbstractGroupButton
        public UIUtils.ChangeListener<?> getListener() {
            return this.group.getListener();
        }
    }

    public static class Tab extends Container implements Disableable, IAbstractButton {
        private AbstractButton checkable;
        private TabChecked tabChecked;
        private TabUnchecked tabUnchecked;
        private TabType type;

        public enum TabType {
            DISK("L_PAINT_PANEL_DISK", "L_PAINT_PANEL_SMALL_DISK", PaintCmdType.PAINT_DISK),
            RIM("L_PAINT_PANEL_RIM", "L_PAINT_PANEL_SMALL_RIM", PaintCmdType.PAINT_RIM),
            DISK_FRONT("L_PAINT_PANEL_DISK_FRONT", "L_PAINT_PANEL_SMALL_DISK_FRONT", PaintCmdType.PAINT_DISK_FRONT),
            RIM_FRONT("L_PAINT_PANEL_RIM_FRONT", "L_PAINT_PANEL_SMALL_RIM_FRONT", PaintCmdType.PAINT_RIM_FRONT),
            FRONT_BUMPER("L_PAINT_PANEL_FRONT_BUMPER", "L_PAINT_PANEL_SMALL_FRONT_BUMPER", PaintCmdType.PAINT_FRONT_BUMPER),
            REAR_BUMPER("L_PAINT_PANEL_REAR_BUMBER", "L_PAINT_PANEL_SMALL_REAR_BUMBER", PaintCmdType.PAINT_REAR_BUMPER),
            BODY("L_PAINT_PANEL_BODY", "L_PAINT_PANEL_SMALL_BODY", PaintCmdType.PAINT_CHASSIS),
            CENTER_BUMPER("L_PAINT_PANEL_CENTER_BUMPER", "L_PAINT_PANEL_SMALL_CENTER_BUMPER", PaintCmdType.PAINT_CENTER_BUMPER),
            TINTING("L_PAINT_PANEL_TINTING", "L_PAINT_PANEL_SMALL_TINTING", PaintCmdType.INSTALL_TINT),
            FULL("L_PAINT_PANEL_FULL", "L_PAINT_PANEL_SMALL_FULL", PaintCmdType.FULL),
            PAINTS_SELECT("L_PAINT_PANEL_PAINTS_SELECT", "L_PAINT_PANEL_SMALL_PAINTS_SELECT", PaintCmdType.PAINTS_SELECT);

            public final String keyTextChecked;
            public final String keyTextUnchecked;
            public final PaintCmdType paintCmdType;

            TabType(String keyTextChecked, String keyTextUnchecked, PaintCmdType paintCmdType) {
                this.keyTextChecked = keyTextChecked;
                this.keyTextUnchecked = keyTextUnchecked;
                this.paintCmdType = paintCmdType;
            }
        }

        private Tab(TextureAtlas atlas, TabType type) {
            this.type = type;
            this.tabChecked = new TabChecked(atlas, SRGame.getInstance().getString(type.keyTextChecked, new Object[0]));
            this.tabUnchecked = new TabUnchecked(atlas, SRGame.getInstance().getString(type.keyTextUnchecked, new Object[0]));
            this.tabChecked.setVisible(false);
            this.tabUnchecked.setVisible(true);
            this.tabUnchecked.setX(this.tabChecked.getWidth() - this.tabUnchecked.getWidth());
            this.checkable = new AbstractButton();
            addActor(this.tabChecked);
            addActor(this.tabUnchecked);
            pack();
            addListeners();
        }

        public static Tab newInstance(TextureAtlas atlas, TabType type) {
            Tab instance = new Tab(atlas, type);
            return instance;
        }

        private void addListeners() {
            this.tabUnchecked.getButton().addObserver(new IObserver() { // from class: mobi.sr.game.ui.paint.PaintPanel.Tab.1
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1) {
                        Tab.this.setChecked(true);
                    }
                }
            });
            this.checkable.setListener(new UIUtils.ChangeListener<IAbstractButton>() { // from class: mobi.sr.game.ui.paint.PaintPanel.Tab.2
                @Override // mobi.sr.game.ui.UIUtils.ChangeListener
                public void onChanged(IAbstractButton sender) {
                    Tab.this.invalidateHierarchy();
                    if (sender.isChecked()) {
                        Tab.this.tabChecked.setVisible(true);
                        Tab.this.tabUnchecked.setVisible(false);
                    } else {
                        Tab.this.tabChecked.setVisible(false);
                        Tab.this.tabUnchecked.setVisible(true);
                    }
                }
            });
        }

        public TabType getType() {
            return this.type;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.tabChecked.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            if (isVisible()) {
                if (isChecked()) {
                    return this.tabChecked.getPrefHeight();
                }
                return this.tabUnchecked.getPrefHeight();
            }
            return 0.0f;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.Disableable
        public void setDisabled(boolean isDisabled) {
            this.tabUnchecked.setDisabled(isDisabled);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.Disableable
        public boolean isDisabled() {
            return this.tabUnchecked.isDisabled();
        }

        @Override // mobi.sr.game.ui.IAbstractButton
        public boolean isChecked() {
            return this.checkable.isChecked();
        }

        @Override // mobi.sr.game.ui.IAbstractButton
        public void setChecked(boolean checked) {
            this.checkable.setChecked(checked);
        }

        @Override // mobi.sr.game.ui.IAbstractButton
        public void setChecked(boolean checked, boolean notify) {
            this.checkable.setChecked(checked, notify);
        }

        @Override // mobi.sr.game.ui.IAbstractButton
        public IAbstractGroupButton getGroup() {
            return this.checkable.getGroup();
        }

        @Override // mobi.sr.game.ui.IAbstractButton
        public void setGroup(IAbstractGroupButton group) {
            this.checkable.setGroup(group);
        }

        @Override // mobi.sr.game.ui.IAbstractButton
        public void setListener(UIUtils.ChangeListener<IAbstractButton> listener) {
            this.checkable.setListener(listener);
        }

        @Override // mobi.sr.game.ui.IAbstractButton
        public UIUtils.ChangeListener<IAbstractButton> getListener() {
            return this.checkable.getListener();
        }

        @Override // mobi.sr.game.ui.IAbstractButton
        public int getBId() {
            return this.checkable.getBId();
        }

        @Override // mobi.sr.game.ui.IAbstractButton
        public void setBId(int bId) {
            this.checkable.setBId(bId);
        }

        @Override // mobi.sr.game.ui.IAbstractButton
        public boolean buttonEquals(IAbstractButton obj) {
            return this.checkable.buttonEquals(obj);
        }
    }

    public static class TabChecked extends Table {
        private AdaptiveLabel label;

        public TabChecked(TextureAtlas atlas, String text) {
            DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
            setBackground(new TextureRegionDrawable(atlas.findRegion("tab_large_yellow_up")));
            AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle();
            style.font = font;
            style.fontColor = Color.BLACK;
            style.fontSize = 36.0f;
            this.label = AdaptiveLabel.newInstance(text, style);
            this.label.setAlignment(1);
            this.label.setWrap(true);
            add(this.label).grow().pad(6.0f);
            pack();
        }
    }

    public static class TabUnchecked extends Table implements Disableable {
        private SRTextButton button;

        private TabUnchecked(TextureAtlas atlas, String text) {
            DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
            SRTextButton.TextButtonStyle style = new SRTextButton.TextButtonStyle();
            style.up = new TextureRegionDrawable(atlas.findRegion("tab_small_black_up"));
            style.down = new TextureRegionDrawable(atlas.findRegion("tab_small_black_down"));
            style.disabled = new TextureRegionDrawable(atlas.findRegion("tab_small_black_disabled"));
            style.font = font;
            style.fontColor = Color.WHITE;
            style.fontSize = 30.0f;
            this.button = SRTextButton.newInstance(text, style);
            this.button.getLabel().setAlignment(1);
            add(this.button).padRight(4.0f).width(160.0f);
            pack();
        }

        public static TabUnchecked newInstance(TextureAtlas atlas, String text) {
            TabUnchecked instance = new TabUnchecked(atlas, text);
            return instance;
        }

        public SRButton getButton() {
            return this.button;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.Disableable
        public void setDisabled(boolean isDisabled) {
            this.button.setDisabled(isDisabled);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.Disableable
        public boolean isDisabled() {
            return this.button.isDisabled();
        }
    }
}
