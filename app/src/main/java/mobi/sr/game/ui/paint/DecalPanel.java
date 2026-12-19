package mobi.sr.game.ui.paint;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Disableable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.AbstractButton;
import mobi.sr.game.ui.AbstractGroupButton;
import mobi.sr.game.ui.IAbstractButton;
import mobi.sr.game.ui.IAbstractGroupButton;
import mobi.sr.game.ui.SRButton;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.base.BaseColor;
import mobi.sr.logic.car.paint.Paint;

/* JADX INFO: loaded from: classes3.dex */
public class DecalPanel extends Container {
    private final TextureAtlas atlas;
    private DecalColorSection colorSection;
    private List<BaseColor> colors;
    private DecalPanelListener listener;
    private TabGroup tabGroup;

    public interface DecalPanelListener {
        void decalSelected(int i);

        void paintDecal(int i, BaseColor baseColor);

        void removeDecal(int i);
    }

    protected DecalPanel(TextureAtlas atlas) {
        this.atlas = atlas;
        this.colorSection = DecalColorSection.newInstance(atlas);
        this.colorSection.pack();
        addActor(this.colorSection);
        this.tabGroup = TabGroup.newInstance(atlas);
        addActor(this.tabGroup);
        addListeners();
    }

    private void addListeners() {
        this.tabGroup.setListener(new TabGroup.TabGroupListener() { // from class: mobi.sr.game.ui.paint.DecalPanel.1
            @Override // mobi.sr.game.ui.paint.DecalPanel.TabGroup.TabGroupListener
            public void tabSelected(Tab sender) {
                if (DecalPanel.this.listener != null) {
                    DecalPanel.this.listener.decalSelected(sender != null ? sender.getDecalId() : -1);
                }
            }

            @Override // mobi.sr.game.ui.paint.DecalPanel.TabGroup.TabGroupListener
            public void removeClicked(Tab sender) {
                if (DecalPanel.this.listener != null) {
                    DecalPanel.this.listener.removeDecal(sender.getDecalId());
                }
            }
        });
        this.colorSection.setListener(new DecalColorSection.ColorSectionListener() { // from class: mobi.sr.game.ui.paint.DecalPanel.2
            @Override // mobi.sr.game.ui.paint.DecalColorSection.ColorSectionListener
            public void colorClicked(BaseColor baseColor) {
                if (DecalPanel.this.listener != null) {
                    DecalPanel.this.listener.paintDecal(DecalPanel.this.tabGroup.getChecked().getDecalId(), baseColor);
                }
            }
        });
    }

    public static DecalPanel newInstance(TextureAtlas atlas) {
        DecalPanel instance = new DecalPanel(atlas);
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return (this.tabGroup.getPrefWidth() + this.colorSection.getPrefWidth()) - 4.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return 0.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float height = getHeight();
        this.tabGroup.setPosition(0.0f, 0.0f);
        this.tabGroup.setSize(this.tabGroup.getPrefWidth(), height);
        this.colorSection.setPosition(this.tabGroup.getWidth() - 4.0f, 0.0f);
        this.colorSection.setSize(this.colorSection.getPrefWidth(), height);
    }

    public float getTabWidth() {
        return this.tabGroup.getWidth();
    }

    public void addDecal(Paint paint, int decalId) {
        Tab tab = Tab.newInstance(this.atlas, decalId);
        this.tabGroup.addButton(tab);
        this.tabGroup.updateTabs(paint);
        this.tabGroup.setChecked(tab);
    }

    public void removeDecal(Paint paint, int decalId) {
        Tab tab = this.tabGroup.getTabByDecalId(decalId);
        this.tabGroup.removeButton(tab);
        this.tabGroup.updateTabs(paint);
    }

    public void clearDecals() {
        this.tabGroup.clearTabs();
    }

    public boolean isTabGroupEmpty() {
        return this.tabGroup.isEmpty();
    }

    public void setColors(List<BaseColor> colors) {
        this.colors = colors;
    }

    public void setListener(DecalPanelListener listener) {
        this.listener = listener;
    }

    public void showColors() {
        this.colorSection.showColors(this.colors);
    }

    public void showMessageNotPaintable() {
        this.colorSection.showMessage(SRGame.getInstance().getString("L_DECAL_PANEL_NOT_PAINTABLE", new Object[0]));
    }

    public void showMessageEmpty() {
        this.colorSection.showMessage("");
    }

    public void selectDecal(int decalId) {
        this.tabGroup.selectDecal(decalId);
    }

    public int getSelectedDecalId() {
        Tab tab = this.tabGroup.getChecked();
        if (tab != null) {
            return tab.getDecalId();
        }
        return -1;
    }

    public static class TabGroup extends Container implements IAbstractGroupButton<Tab> {
        private TabGroupListener listener;
        private SRScrollPane pane;
        private AbstractGroupButton<Tab> group = new AbstractGroupButton<>(false);
        private VerticalGroup root = new VerticalGroup();

        public interface TabGroupListener {
            void removeClicked(Tab tab);

            void tabSelected(Tab tab);
        }

        private TabGroup(TextureAtlas atlas) {
            this.root.align(2);
            this.root.space(4.0f);
            this.pane = new SRScrollPane(this.root);
            setTouchable(Touchable.childrenOnly);
            addActor(this.pane);
            addListeners();
        }

        public void selectDecal(int decalId) {
            Tab tab = getTabByDecalId(decalId);
            if (tab != this.group.getChecked()) {
                this.group.setChecked(tab);
            }
        }

        private void addListeners() {
            this.group.setListener(new UIUtils.ChangeListener<Tab>() { // from class: mobi.sr.game.ui.paint.DecalPanel.TabGroup.1
                @Override // mobi.sr.game.ui.UIUtils.ChangeListener
                public void onChanged(Tab sender) {
                    if (TabGroup.this.listener != null) {
                        TabGroup.this.listener.tabSelected(sender);
                    }
                }
            });
        }

        public static TabGroup newInstance(TextureAtlas atlas) {
            TabGroup instance = new TabGroup(atlas);
            return instance;
        }

        public void updateTabs(Paint paint) {
            Array<T> buttons = this.group.getButtons();
            int size = buttons.size;
            for (int i = 0; i < size; i++) {
                Tab tab = (Tab) buttons.get(i);
                tab.setLayer(paint.getDecalLayer(tab.getDecalId()));
            }
        }

        public void clearTabs() {
            Array<T> buttons = this.group.getButtons();
            int size = buttons.size;
            for (int i = 0; i < size; i++) {
                Tab tab = (Tab) buttons.get(i);
                tab.clear();
                tab.setListener(null);
            }
            this.group.clear();
            this.root.clear();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public void layout() {
            super.layout();
            float width = getWidth();
            float height = getHeight();
            this.pane.setPosition(0.0f, 16.0f);
            this.pane.setSize(width, height - 24.0f);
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
            this.root.addActor(button);
            button.setTabListener(new Tab.TabListener() { // from class: mobi.sr.game.ui.paint.DecalPanel.TabGroup.2
                @Override // mobi.sr.game.ui.paint.DecalPanel.Tab.TabListener
                public void removeClicked(Tab sender) {
                    if (TabGroup.this.listener != null) {
                        TabGroup.this.listener.removeClicked(sender);
                    }
                }
            });
        }

        @Override // mobi.sr.game.ui.IAbstractGroupButton
        public void removeButton(Tab button) {
            this.group.removeButton(button);
            this.root.removeActor(button);
        }

        public Tab getTabByDecalId(int decalId) {
            Array<T> buttons = this.group.getButtons();
            int size = buttons.size;
            for (int i = 0; i < size; i++) {
                Tab tab = (Tab) buttons.get(i);
                if (tab.getDecalId() == decalId) {
                    return tab;
                }
            }
            return null;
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

        @Override // mobi.sr.game.ui.IAbstractGroupButton
        public UIUtils.ChangeListener<?> getListener() {
            return this.group.getListener();
        }

        public boolean isEmpty() {
            return this.group.isEmpty();
        }
    }

    public static class Tab extends Container implements Disableable, IAbstractButton {
        private AbstractButton checkable;
        private int decalId;
        private TabListener listener;
        private TabChecked tabChecked;
        private TabUnchecked tabUnchecked;
        private int layer = 0;

        public interface TabListener {
            void removeClicked(Tab tab);
        }

        private Tab(TextureAtlas atlas, int decalId) {
            this.decalId = decalId;
            this.tabChecked = new TabChecked(atlas, this.layer);
            this.tabUnchecked = new TabUnchecked(atlas, this.layer);
            this.tabChecked.setVisible(false);
            this.tabUnchecked.setVisible(true);
            this.tabUnchecked.setX(this.tabChecked.getWidth() - this.tabUnchecked.getWidth());
            this.checkable = new AbstractButton();
            addActor(this.tabChecked);
            addActor(this.tabUnchecked);
            pack();
            addListeners();
        }

        public static Tab newInstance(TextureAtlas atlas, int decalId) {
            Tab instance = new Tab(atlas, decalId);
            return instance;
        }

        private void addListeners() {
            this.tabChecked.setListener(new TabChecked.TabCheckedListener() { // from class: mobi.sr.game.ui.paint.DecalPanel.Tab.1
                @Override // mobi.sr.game.ui.paint.DecalPanel.TabChecked.TabCheckedListener
                public void crossClicked() {
                    if (Tab.this.listener != null) {
                        Tab.this.listener.removeClicked(Tab.this);
                    }
                }
            });
            this.tabUnchecked.setListener(new TabUnchecked.TabUncheckedListener() { // from class: mobi.sr.game.ui.paint.DecalPanel.Tab.2
                @Override // mobi.sr.game.ui.paint.DecalPanel.TabUnchecked.TabUncheckedListener
                public void crossClicked() {
                    if (Tab.this.listener != null) {
                        Tab.this.listener.removeClicked(Tab.this);
                    }
                }

                @Override // mobi.sr.game.ui.paint.DecalPanel.TabUnchecked.TabUncheckedListener
                public void clicked() {
                    Tab.this.setChecked(true);
                }
            });
            this.checkable.setListener(new UIUtils.ChangeListener<IAbstractButton>() { // from class: mobi.sr.game.ui.paint.DecalPanel.Tab.3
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

        public int getDecalId() {
            return this.decalId;
        }

        public int getLayer() {
            return this.layer;
        }

        public void setLayer(int layer) {
            this.layer = layer;
            this.tabChecked.setLayer(layer);
            this.tabUnchecked.setLayer(layer);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.tabChecked.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return isChecked() ? this.tabChecked.getPrefHeight() : this.tabUnchecked.getPrefHeight();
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

        public void setTabListener(TabListener listener) {
            this.listener = listener;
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
        private SRButton buttonCross;
        private AdaptiveLabel label;
        private TabCheckedListener listener;

        public interface TabCheckedListener {
            void crossClicked();
        }

        public TabChecked(TextureAtlas atlas, int layer) {
            DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
            setBackground(new TextureRegionDrawable(atlas.findRegion("tab_large_yellow_up")));
            AdaptiveLabel.AdaptiveLabelStyle styleLabel = new AdaptiveLabel.AdaptiveLabelStyle();
            styleLabel.font = font;
            styleLabel.fontColor = Color.BLACK;
            styleLabel.fontSize = 36.0f;
            Button.ButtonStyle styleCross = new Button.ButtonStyle();
            styleCross.up = new TextureRegionDrawable(atlas.findRegion("tab_large_yellow_cross_up"));
            styleCross.down = new TextureRegionDrawable(atlas.findRegion("tab_large_yellow_cross_down"));
            styleCross.disabled = new TextureRegionDrawable(atlas.findRegion("tab_large_yellow_cross_disabled"));
            this.buttonCross = SRButton.newInstance(styleCross);
            this.label = AdaptiveLabel.newInstance(styleLabel);
            this.label.setAlignment(1);
            this.label.setWrap(true);
            add(this.buttonCross).padLeft(4.0f).padBottom(5.0f).padRight(4.0f);
            add(this.label).grow().pad(6.0f);
            pack();
            this.buttonCross.addObserver(new IObserver() { // from class: mobi.sr.game.ui.paint.DecalPanel.TabChecked.1
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1 && TabChecked.this.listener != null) {
                        TabChecked.this.listener.crossClicked();
                    }
                }
            });
        }

        public void setLayer(int layer) {
            String text = String.format("%s %d", SRGame.getInstance().getString("L_DECAL_PANEL_LAYER", new Object[0]), Integer.valueOf(layer + 1));
            this.label.setText(text);
        }

        public void setListener(TabCheckedListener listener) {
            this.listener = listener;
        }
    }

    public static class TabUnchecked extends Table implements Disableable {
        private SRButton button;
        private SRButton buttonCross;
        private AdaptiveLabel labelLayer;
        private TabUncheckedListener listener;

        public interface TabUncheckedListener {
            void clicked();

            void crossClicked();
        }

        private TabUnchecked(TextureAtlas atlas, int layer) {
            DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
            Button.ButtonStyle styleBg = new Button.ButtonStyle();
            styleBg.up = new TextureRegionDrawable(atlas.findRegion("tab_middle_black_up"));
            styleBg.down = new TextureRegionDrawable(atlas.findRegion("tab_middle_black_down"));
            styleBg.disabled = new TextureRegionDrawable(atlas.findRegion("tab_middle_black_disabled"));
            this.button = SRButton.newInstance(styleBg);
            AdaptiveLabel.AdaptiveLabelStyle styleLayer = new AdaptiveLabel.AdaptiveLabelStyle();
            styleLayer.font = font;
            styleLayer.fontColor = new Color(1920103167);
            styleLayer.fontSize = 36.0f;
            this.labelLayer = AdaptiveLabel.newInstance(styleLayer);
            this.labelLayer.setAlignment(1);
            Button.ButtonStyle styleCross = new Button.ButtonStyle();
            styleCross.up = new TextureRegionDrawable(atlas.findRegion("tab_middle_black_cross_up"));
            styleCross.down = new TextureRegionDrawable(atlas.findRegion("tab_middle_black_cross_down"));
            styleCross.disabled = new TextureRegionDrawable(atlas.findRegion("tab_middle_black_cross_disabled"));
            this.buttonCross = SRButton.newInstance(styleCross);
            this.button.add(this.buttonCross).padLeft(4.0f).padBottom(0.0f).padRight(4.0f);
            this.button.add(this.labelLayer).grow();
            this.button.addListener(new ClickListener() { // from class: mobi.sr.game.ui.paint.DecalPanel.TabUnchecked.1
                private int pointer = -1;

                @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener, com.badlogic.gdx.scenes.scene2d.InputListener
                public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                    boolean r = super.touchDown(event, x, y, pointer, button);
                    if (this.pointer == -1) {
                        this.pointer = pointer;
                        TabUnchecked.this.buttonCross.setVisible(!isVisualPressed());
                        TabUnchecked.this.labelLayer.setFontSizeScale(isVisualPressed() ? 0.95f : 1.0f);
                    }
                    return r;
                }

                @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener, com.badlogic.gdx.scenes.scene2d.InputListener
                public void touchDragged(InputEvent event, float x, float y, int pointer) {
                    super.touchDragged(event, x, y, pointer);
                    if (this.pointer == pointer) {
                        TabUnchecked.this.buttonCross.setVisible(!isVisualPressed());
                        TabUnchecked.this.labelLayer.setFontSizeScale(isVisualPressed() ? 0.95f : 1.0f);
                    }
                }

                @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener, com.badlogic.gdx.scenes.scene2d.InputListener
                public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                    super.touchUp(event, x, y, pointer, button);
                    if (this.pointer == pointer) {
                        this.pointer = -1;
                        TabUnchecked.this.buttonCross.setVisible(true);
                        TabUnchecked.this.labelLayer.setFontSizeScale(1.0f);
                    }
                }
            });
            this.buttonCross.addCaptureListener(new InputListener() { // from class: mobi.sr.game.ui.paint.DecalPanel.TabUnchecked.2
                @Override // com.badlogic.gdx.scenes.scene2d.InputListener
                public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                    event.setBubbles(false);
                    return true;
                }
            });
            this.button.addObserver(new IObserver() { // from class: mobi.sr.game.ui.paint.DecalPanel.TabUnchecked.3
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1 && TabUnchecked.this.listener != null) {
                        TabUnchecked.this.listener.clicked();
                    }
                }
            });
            this.buttonCross.addObserver(new IObserver() { // from class: mobi.sr.game.ui.paint.DecalPanel.TabUnchecked.4
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1 && TabUnchecked.this.listener != null) {
                        TabUnchecked.this.listener.crossClicked();
                    }
                }
            });
            add(this.button).padRight(4.0f);
            pack();
            setLayer(layer);
        }

        public void setLayer(int layer) {
            this.labelLayer.setText(String.valueOf(layer + 1));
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

        public void setListener(TabUncheckedListener listener) {
            this.listener = listener;
        }
    }
}
