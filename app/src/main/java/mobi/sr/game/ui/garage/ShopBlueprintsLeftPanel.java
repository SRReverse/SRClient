package mobi.sr.game.ui.garage;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.SRKeymap;
import mobi.sr.game.ui.BlueprintWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.BackgroundTable;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.garage.allsale.LeftPanelBase;
import mobi.sr.game.ui.garage.allsale.TotalPriceWidget;
import mobi.sr.game.ui.utils.ChangeValueListener;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.items.base.BaseBlueprint;
import mobi.sr.logic.items.wrappers.Blueprint;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class ShopBlueprintsLeftPanel extends LeftPanelBase {
    private BaseBlueprint baseBlueprint;
    private Blueprint blueprint;
    private BlueprintWidgetCount blueprintWidgetCount;
    private SRTextButton buttonBuy;
    private ShopBlueprintsLeftPanelListener listener;
    private TotalPriceWidget totalPriceWidget;

    public interface ShopBlueprintsLeftPanelListener extends LeftPanelBase.LeftPanelBaseListener {
        void buyClicked();
    }

    public ShopBlueprintsLeftPanel() {
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        setPatch(atlasGarage.createPatch("all_left_panel_bg_green"));
        this.blueprintWidgetCount = BlueprintWidgetCount.newInstance();
        this.totalPriceWidget = TotalPriceWidget.newInstance(TotalPriceWidget.TotalPriceWidgetColor.GREEN);
        this.totalPriceWidget.setCheckMoney(true);
        this.buttonBuy = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_SHOP_BLUEPRINTS_LEFT_PANEL_BUY", new Object[0]));
        Table table = getTable();
        table.add(this.blueprintWidgetCount).expand().top().padTop(30.0f).row();
        table.add(this.totalPriceWidget).width(316.0f).padBottom(24.0f).row();
        table.add(this.buttonBuy).row();
        addListeners();
    }

    private void addListeners() {
        this.buttonBuy.addObserver(new IObserver() { // from class: mobi.sr.game.ui.garage.ShopBlueprintsLeftPanel.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && ShopBlueprintsLeftPanel.this.listener != null) {
                    ShopBlueprintsLeftPanel.this.listener.buyClicked();
                }
            }
        });
        this.blueprintWidgetCount.setListener(new BlueprintWidgetCount.BlueprintWidgetCountListener() { // from class: mobi.sr.game.ui.garage.ShopBlueprintsLeftPanel.2
            @Override // mobi.sr.game.ui.garage.ShopBlueprintsLeftPanel.BlueprintWidgetCount.BlueprintWidgetCountListener
            public void countChanged(int count) {
                ShopBlueprintsLeftPanel.this.updatePrice();
                ShopBlueprintsLeftPanel.this.updateButtonBuy();
            }
        });
    }

    public static ShopBlueprintsLeftPanel newInstance() {
        ShopBlueprintsLeftPanel instance = new ShopBlueprintsLeftPanel();
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        super.updateWidget();
        if (this.blueprint != null) {
            this.blueprintWidgetCount.setBlueprint(this.blueprint);
        } else if (this.baseBlueprint != null) {
            this.blueprintWidgetCount.setBaseBlueprint(this.baseBlueprint);
        } else {
            this.blueprintWidgetCount.setEmpty();
        }
        updatePrice();
        updateButtonBuy();
    }

    public void updateButtonBuy() {
        if (this.blueprint != null || this.baseBlueprint != null) {
            int count = getBuyCount();
            Money price = this.totalPriceWidget.getPrice();
            if (count > 0 && !SRUtils.moneyIsZero(price)) {
                User user = SRGame.getInstance().getUser();
                if (user.getMoney().checkMoney(price)) {
                    this.buttonBuy.setDisabled(false);
                    return;
                } else if (SRUtils.moneyIsNotEnoughDollar(user, price)) {
                    this.buttonBuy.setDisabled(false);
                    return;
                } else {
                    this.buttonBuy.setDisabled(true);
                    return;
                }
            }
            this.buttonBuy.setDisabled(true);
            return;
        }
        this.buttonBuy.setDisabled(true);
    }

    public void updatePrice() {
        if (this.baseBlueprint != null && getBuyCount() > 0) {
            this.totalPriceWidget.setPrice(this.baseBlueprint.getPrice().multiple(getBuyCount()));
        } else {
            this.totalPriceWidget.setPrice(Money.EMPTY);
        }
    }

    public int getBuyCount() {
        return this.blueprintWidgetCount.getCount();
    }

    public Blueprint getBlueprint() {
        return this.blueprint;
    }

    public void setBlueprint(Blueprint blueprint) {
        this.blueprint = blueprint;
        this.baseBlueprint = blueprint != null ? blueprint.getBaseItem() : null;
        updateWidget();
    }

    public BaseBlueprint getBaseBlueprint() {
        return this.baseBlueprint;
    }

    public void setBaseBlueprint(BaseBlueprint baseBlueprint) {
        this.blueprint = null;
        this.baseBlueprint = baseBlueprint;
        updateWidget();
    }

    @Override // mobi.sr.game.ui.base.BackgroundTable
    public void setEmpty() {
        this.blueprint = null;
        this.baseBlueprint = null;
        updateWidget();
    }

    public void setListener(ShopBlueprintsLeftPanelListener listener) {
        super.setListener((LeftPanelBase.LeftPanelBaseListener) listener);
        this.listener = listener;
    }

    public static class BlueprintWidgetCount extends BackgroundTable {
        private BaseBlueprint baseBlueprint;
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
            this.buttonAdd = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRKeymap.Keystroke.DIVIDER);
            this.buttonAdd.setDisabled(true);
            this.tableButtons.add(this.buttonAdd);
            Table root = getRoot();
            root.add(this.blueprintWidgetFrame).size(300.0f).row();
            root.add(this.labelCount).row();
            root.add(this.tableButtons).row();
            addListeners();
        }

        private void addListeners() {
            this.buttonAdd.addListener(new ClickListener() { // from class: mobi.sr.game.ui.garage.ShopBlueprintsLeftPanel.BlueprintWidgetCount.1
                @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
                public void clicked(InputEvent event, float x, float y) {
                    super.clicked(event, x, y);
                    BlueprintWidgetCount.this.updateCountToFullGrade();
                }
            });
            this.buttonSub.addListener(new ChangeValueListener(this.buttonSub) { // from class: mobi.sr.game.ui.garage.ShopBlueprintsLeftPanel.BlueprintWidgetCount.2
                @Override // mobi.sr.game.ui.utils.ChangeValueListener
                public void changeValue(float dv) {
                    BlueprintWidgetCount.this.updateCount(BlueprintWidgetCount.this.count - 1);
                }
            });
            this.blueprintWidgetFrame.addListener(new ClickListener() { // from class: mobi.sr.game.ui.garage.ShopBlueprintsLeftPanel.BlueprintWidgetCount.3
                @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
                public void clicked(InputEvent event, float x, float y) {
                    super.clicked(event, x, y);
                    BlueprintWidgetCount.this.updateCountToFullGrade();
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
            BaseBlueprint base = this.baseBlueprint;
            Blueprint blueprint = this.blueprint;
            if (blueprint != null || base != null) {
                int max = blueprint != null ? 999 - blueprint.getCount() : 999;
                if (max <= 0) {
                    this.count = 0;
                    this.labelCount.setEmptyText();
                    this.buttonAdd.setDisabled(true);
                    this.buttonSub.setDisabled(true);
                    if (this.listener != null) {
                        this.listener.countChanged(0);
                        return;
                    }
                    return;
                }
                int count2 = MathUtils.clamp(count, 1, max);
                this.count = count2;
                this.labelCount.setValue(count2);
                this.buttonSub.setDisabled(count2 == 1);
                this.buttonAdd.setDisabled(count2 == max);
                if (this.listener != null) {
                    this.listener.countChanged(count2);
                    return;
                }
                return;
            }
            this.count = 0;
            this.labelCount.setEmptyText();
            this.buttonAdd.setDisabled(true);
            this.buttonSub.setDisabled(true);
            if (this.listener != null) {
                this.listener.countChanged(0);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void updateCountToFullGrade() {
            BaseBlueprint base = this.baseBlueprint;
            Blueprint blueprint = this.blueprint;
            if (blueprint != null) {
                if (blueprint.getCount() < blueprint.getTotalCount()) {
                    this.count = blueprint.getTotalCount() - blueprint.getCount();
                }
            } else if (base != null) {
                this.count = base.getGrade().getBlueprintsNeed();
            }
            if (blueprint != null || base != null) {
                if (blueprint != null) {
                    if (blueprint.getCount() < blueprint.getTotalCount()) {
                        this.count = blueprint.getTotalCount() - blueprint.getCount();
                    }
                } else if (base != null) {
                    this.count = base.getGrade().getBlueprintsNeed();
                }
                this.labelCount.setValue(this.count);
                if (this.listener != null) {
                    this.listener.countChanged(this.count);
                    return;
                }
                return;
            }
            this.count = 0;
            this.labelCount.setEmptyText();
            this.buttonAdd.setDisabled(true);
            this.buttonSub.setDisabled(true);
            if (this.listener != null) {
                this.listener.countChanged(0);
            }
        }

        @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
        public void updateWidget() {
            super.updateWidget();
            BaseBlueprint base = this.baseBlueprint;
            Blueprint blueprint = this.blueprint;
            if (blueprint != null) {
                this.blueprintWidgetFrame.setBlueprint(blueprint);
                updateCount(1);
            } else if (base != null) {
                this.blueprintWidgetFrame.setBaseBlueprint(base);
                updateCount(1);
            } else {
                this.blueprintWidgetFrame.setEmpty();
                updateCount(0);
            }
        }

        public BaseBlueprint getBaseBlueprint() {
            return this.baseBlueprint;
        }

        public void setBaseBlueprint(BaseBlueprint baseBlueprint) {
            this.blueprint = null;
            this.baseBlueprint = baseBlueprint;
            updateWidget();
        }

        public Blueprint getBlueprint() {
            return this.blueprint;
        }

        public void setBlueprint(Blueprint blueprint) {
            this.blueprint = blueprint;
            this.baseBlueprint = blueprint != null ? blueprint.getBaseItem() : null;
            updateWidget();
        }

        @Override // mobi.sr.game.ui.base.BackgroundTable
        public void setEmpty() {
            this.blueprint = null;
            this.baseBlueprint = null;
            updateWidget();
        }

        public void setListener(BlueprintWidgetCountListener listener) {
            this.listener = listener;
        }
    }

    public static class BlueprintWidgetFrame extends BackgroundTable {
        private BlueprintWidget blueprintWidget;

        private BlueprintWidgetFrame() {
            TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
            setPatch(atlasGarage.createPatch("all_frame_bg_green"));
            this.blueprintWidget = BlueprintWidget.newInstance();
            this.blueprintWidget.setVisibleCount(true);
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

        public BaseBlueprint getBaseBlueprint() {
            return this.blueprintWidget.getBaseBlueprint();
        }

        public void setBaseBlueprint(BaseBlueprint baseBlueprint) {
            this.blueprintWidget.setBaseBlueprint(baseBlueprint);
            this.blueprintWidget.setVisible(baseBlueprint != null);
        }

        @Override // mobi.sr.game.ui.base.BackgroundTable
        public void setEmpty() {
            this.blueprintWidget.setEmpty();
            this.blueprintWidget.setVisible(false);
        }
    }
}
