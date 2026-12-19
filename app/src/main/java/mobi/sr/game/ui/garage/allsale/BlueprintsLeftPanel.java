package mobi.sr.game.ui.garage.allsale;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.SRKeymap;
import mobi.sr.game.ui.BlueprintWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.BackgroundTable;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.utils.ChangeValueListener;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.items.wrappers.Blueprint;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class BlueprintsLeftPanel extends LeftPanelBase {
    private Blueprint blueprint;
    private BlueprintWidgetCount blueprintWidgetCount;
    private SRTextButton buttonSale;
    private BlueprintsLeftPanelListener listener;
    private TotalPriceWidget totalPriceWidget;

    public interface BlueprintsLeftPanelListener extends LeftPanelBase.LeftPanelBaseListener {
        void saleClicked();
    }

    public BlueprintsLeftPanel() {
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        setPatch(atlasGarage.createPatch("all_left_panel_bg_yellow"));
        this.blueprintWidgetCount = BlueprintWidgetCount.newInstance();
        this.totalPriceWidget = TotalPriceWidget.newInstance(TotalPriceWidget.TotalPriceWidgetColor.YELLOW);
        this.buttonSale = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_BLUEPRINTS_LEFT_PANEL_SALE", new Object[0]));
        Table table = getTable();
        table.add(this.blueprintWidgetCount).expand().top().padTop(30.0f).row();
        table.add(this.totalPriceWidget).width(300.0f).padBottom(24.0f).row();
        table.add(this.buttonSale).row();
        addListeners();
    }

    private void addListeners() {
        this.buttonSale.addObserver(new IObserver() { // from class: mobi.sr.game.ui.garage.allsale.BlueprintsLeftPanel.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && BlueprintsLeftPanel.this.listener != null) {
                    BlueprintsLeftPanel.this.listener.saleClicked();
                }
            }
        });
        this.blueprintWidgetCount.setListener(new BlueprintWidgetCount.BlueprintWidgetCountListener() { // from class: mobi.sr.game.ui.garage.allsale.BlueprintsLeftPanel.2
            @Override // mobi.sr.game.ui.garage.allsale.BlueprintsLeftPanel.BlueprintWidgetCount.BlueprintWidgetCountListener
            public void countChanged(int count) {
                Blueprint b = BlueprintsLeftPanel.this.blueprint;
                if (b == null || count <= 0) {
                    BlueprintsLeftPanel.this.buttonSale.setDisabled(true);
                    BlueprintsLeftPanel.this.totalPriceWidget.setPrice(Money.EMPTY);
                } else {
                    BlueprintsLeftPanel.this.buttonSale.setDisabled(false);
                    BlueprintsLeftPanel.this.totalPriceWidget.setPrice(b.getSellPrice(count));
                }
            }
        });
    }

    public static BlueprintsLeftPanel newInstance() {
        BlueprintsLeftPanel instance = new BlueprintsLeftPanel();
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        super.updateWidget();
        setBlueprint(this.blueprint);
    }

    public int getSellCount() {
        return this.blueprintWidgetCount.getCount();
    }

    public Blueprint getBlueprint() {
        return this.blueprint;
    }

    public void setBlueprint(Blueprint blueprint) {
        this.blueprint = blueprint;
        this.blueprintWidgetCount.setBlueprint(blueprint);
        this.buttonSale.setDisabled(blueprint == null || blueprint.getCount() == 0);
    }

    public void setListener(BlueprintsLeftPanelListener listener) {
        super.setListener((LeftPanelBase.LeftPanelBaseListener) listener);
        this.listener = listener;
    }

    public static class BlueprintWidgetCount extends BackgroundTable {
        private Blueprint blueprint;
        private BlueprintWidgetFrame blueprintWidgetFrame;
        private SRTextButton buttonAdd;
        private SRTextButton buttonSub;
        private int count;
        private AdaptiveLabel labelCount;
        private BlueprintWidgetCountListener listener;
        private Table tableButtons;

        public interface BlueprintWidgetCountListener {
            void countChanged(int i);
        }

        private BlueprintWidgetCount() {
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            this.blueprintWidgetFrame = BlueprintWidgetFrame.newInstance();
            AdaptiveLabel.AdaptiveLabelStyle styleCount = new AdaptiveLabel.AdaptiveLabelStyle();
            styleCount.font = fontTahoma;
            styleCount.fontColor = new Color(-19499009);
            styleCount.fontSize = 64.0f;
            this.labelCount = AdaptiveLabel.newInstance(styleCount);
            this.tableButtons = new Table();
            this.buttonSub = SRTextButton.newCountButton(SRTextButton.ButtonColor.YELLOW, "-");
            this.buttonSub.setDisabled(true);
            this.buttonSub.setVisible(false);
            this.buttonAdd = SRTextButton.newCountButton(SRTextButton.ButtonColor.YELLOW, SRKeymap.Keystroke.DIVIDER);
            this.buttonAdd.setDisabled(true);
            this.buttonAdd.setVisible(false);
            this.tableButtons.add(this.buttonSub);
            this.tableButtons.add().expand();
            this.tableButtons.add(this.buttonAdd);
            Table root = getRoot();
            root.add(this.blueprintWidgetFrame).size(300.0f).row();
            root.add(this.labelCount).row();
            root.add(this.tableButtons).row();
            addListeners();
        }

        private void addListeners() {
            this.buttonAdd.addListener(new ChangeValueListener(this.buttonAdd) { // from class: mobi.sr.game.ui.garage.allsale.BlueprintsLeftPanel.BlueprintWidgetCount.1
                @Override // mobi.sr.game.ui.utils.ChangeValueListener
                public void changeValue(float dv) {
                    BlueprintWidgetCount.this.updateCount(BlueprintWidgetCount.this.count + 1);
                }
            });
            this.buttonSub.addListener(new ChangeValueListener(this.buttonSub) { // from class: mobi.sr.game.ui.garage.allsale.BlueprintsLeftPanel.BlueprintWidgetCount.2
                @Override // mobi.sr.game.ui.utils.ChangeValueListener
                public void changeValue(float dv) {
                    BlueprintWidgetCount.this.updateCount(BlueprintWidgetCount.this.count - 1);
                }
            });
        }

        public static BlueprintWidgetCount newInstance() {
            BlueprintWidgetCount instance = new BlueprintWidgetCount();
            return instance;
        }

        public int getCount() {
            return this.count;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void updateCount(int count) {
            Blueprint blueprint = this.blueprint;
            if (blueprint == null) {
                this.count = 0;
                this.labelCount.setEmptyText();
                this.buttonAdd.setDisabled(true);
                this.buttonSub.setDisabled(true);
                this.buttonAdd.setVisible(false);
                this.buttonSub.setVisible(false);
                if (this.listener != null) {
                    this.listener.countChanged(0);
                    return;
                }
                return;
            }
            if (blueprint.getCount() > 0) {
                int count2 = MathUtils.clamp(count, 1, blueprint.getCount());
                this.count = count2;
                this.labelCount.setFormatText("%d/%d", Integer.valueOf(count2), Integer.valueOf(blueprint.getCount()));
                this.buttonSub.setDisabled(count2 == 1);
                this.buttonAdd.setDisabled(count2 == blueprint.getCount());
                this.buttonAdd.setVisible(true);
                this.buttonSub.setVisible(true);
                if (this.listener != null) {
                    this.listener.countChanged(count2);
                    return;
                }
                return;
            }
            this.count = 0;
            this.labelCount.setValue(0);
            this.buttonAdd.setDisabled(true);
            this.buttonSub.setDisabled(true);
            this.buttonAdd.setVisible(false);
            this.buttonSub.setVisible(false);
            if (this.listener != null) {
                this.listener.countChanged(0);
            }
        }

        public Blueprint getBlueprint() {
            return this.blueprint;
        }

        public void setBlueprint(Blueprint blueprint) {
            this.blueprint = blueprint;
            this.blueprintWidgetFrame.setBlueprint(blueprint);
            if (blueprint != null) {
                updateCount(blueprint.getCount());
            } else {
                updateCount(0);
            }
        }

        public void setListener(BlueprintWidgetCountListener listener) {
            this.listener = listener;
        }
    }

    public static class BlueprintWidgetFrame extends BackgroundTable {
        private BlueprintWidget blueprintWidget;

        private BlueprintWidgetFrame() {
            TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
            setPatch(atlasGarage.createPatch("all_frame_bg_yellow"));
            this.blueprintWidget = BlueprintWidget.newInstance();
            this.blueprintWidget.setVisible(false);
            Table root = getRoot();
            root.add(this.blueprintWidget);
        }

        public static BlueprintWidgetFrame newInstance() {
            BlueprintWidgetFrame instance = new BlueprintWidgetFrame();
            return instance;
        }

        public Blueprint getBlueprint() {
            return this.blueprintWidget.getBlueprint();
        }

        public void setBlueprint(Blueprint blueprint) {
            this.blueprintWidget.setBlueprint(blueprint);
            this.blueprintWidget.setVisible(blueprint != null);
        }
    }
}
