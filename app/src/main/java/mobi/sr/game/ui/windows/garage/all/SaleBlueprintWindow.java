package mobi.sr.game.ui.windows.garage.all;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.BlueprintWidget;
import mobi.sr.game.ui.MoneyWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.windows.MessageLabel;
import mobi.sr.game.ui.windows.TitleWindowBase;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.items.base.BaseBlueprint;
import mobi.sr.logic.items.wrappers.Blueprint;

/* JADX INFO: loaded from: classes3.dex */
public class SaleBlueprintWindow extends TitleWindowBase {
    private Blueprint blueprint;
    private BlueprintWidget blueprintWidget;
    private SRTextButton buttonSale;
    private int count;
    private AdaptiveLabel labelCount;
    private AdaptiveLabel labelName;
    private MessageLabel labelQuestion;
    private SaleBlueprintWindowListener listener;
    private MoneyWidget moneyWidgetPrice;
    private Table tableBody;
    private Table tableBodyDescription;
    private Table tableBodyDescriptionPrice;
    private Table tableButtons;

    public interface SaleBlueprintWindowListener extends TitleWindowBase.TitleWindowBaseListener {
        void saleClicked();
    }

    protected SaleBlueprintWindow() {
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        setTitle(SRGame.getInstance().getString("L_SALE_BLUEPRINT_WINDOW_TITLE", new Object[0]));
        this.labelQuestion = MessageLabel.newInstance(MessageLabel.MessageLabelColor.ORANGE, SRGame.getInstance().getString("L_SALE_BLUEPRINT_WINDOW_QUESTION", new Object[0]));
        this.tableBody = new Table();
        this.blueprintWidget = BlueprintWidget.newInstance();
        this.tableBodyDescription = new Table();
        AdaptiveLabel.AdaptiveLabelStyle styleDescription = new AdaptiveLabel.AdaptiveLabelStyle();
        styleDescription.font = fontTahoma;
        styleDescription.fontColor = Color.WHITE;
        styleDescription.fontSize = 42.0f;
        this.labelName = AdaptiveLabel.newInstance(styleDescription);
        this.tableBodyDescriptionPrice = new Table();
        this.labelCount = AdaptiveLabel.newInstance(styleDescription);
        MoneyWidget.MoneyWidgetStyle stylePrice = MoneyWidget.MoneyWidgetStyle.newColoredFlatDefault();
        stylePrice.fontSize = 42.0f;
        this.moneyWidgetPrice = MoneyWidget.newInstance(stylePrice, true);
        this.tableBodyDescriptionPrice.add(this.labelCount);
        this.tableBodyDescriptionPrice.add(this.moneyWidgetPrice);
        this.tableBodyDescription.add(this.labelName).left().padBottom(24.0f).row();
        this.tableBodyDescription.add(this.tableBodyDescriptionPrice).left().row();
        this.tableBody.add(this.blueprintWidget);
        this.tableBody.add(this.tableBodyDescription).padLeft(12.0f);
        this.tableButtons = new Table();
        this.buttonSale = SRTextButton.newButton(SRTextButton.ButtonColor.GREEN, SRGame.getInstance().getString("L_SALE_BLUEPRINT_WINDOW_SALE", new Object[0]));
        this.tableButtons.add(this.buttonSale);
        Table root = getRoot();
        root.add(this.labelQuestion).expandX().fillX().width(800.0f).row();
        root.add(this.tableBody).padTop(8.0f).padBottom(8.0f).row();
        root.add(this.tableButtons).width(800.0f).row();
        setPrefWidth(1000.0f);
        pack();
        addListeners();
    }

    private void addListeners() {
        this.buttonSale.addObserver(new IObserver() { // from class: mobi.sr.game.ui.windows.garage.all.SaleBlueprintWindow.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && SaleBlueprintWindow.this.listener != null) {
                    SaleBlueprintWindow.this.listener.saleClicked();
                }
            }
        });
    }

    public static SaleBlueprintWindow newInstance() {
        SaleBlueprintWindow instance = new SaleBlueprintWindow();
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        super.updateWidget();
        Blueprint blueprint = this.blueprint;
        BaseBlueprint base = blueprint != null ? blueprint.getBaseItem() : null;
        int count = this.count;
        this.blueprintWidget.setBlueprint(blueprint);
        if (blueprint != null) {
            if (base != null) {
                this.labelName.setFormatText(SRGame.getInstance().getString("L_SALE_BLUEPRINT_WINDOW_NAME", new Object[0]), SRUtils.getUpgradeTypeName(base.getUpgradeType()));
            } else {
                this.labelName.setEmptyText();
            }
            this.labelCount.setFormatText("%d%s", Integer.valueOf(count), SRGame.getInstance().getString("L_SALE_BLUEPRINT_WINDOW_PRICE", new Object[0]));
            this.moneyWidgetPrice.setPrice(blueprint.getSellPrice(count));
            return;
        }
        this.labelName.setEmptyText();
        this.labelCount.setEmptyText();
        this.moneyWidgetPrice.setEmpty();
    }

    public int getCount() {
        return this.count;
    }

    public Blueprint getBlueprint() {
        return this.blueprint;
    }

    public void setBlueprint(Blueprint blueprint, int count) {
        this.blueprint = blueprint;
        this.count = count;
        updateWidget();
    }

    @Override // mobi.sr.game.ui.base.BackgroundTable
    public void setEmpty() {
        this.blueprint = null;
        this.count = 0;
        updateWidget();
    }

    public void setListener(SaleBlueprintWindowListener listener) {
        super.setListener((TitleWindowBase.TitleWindowBaseListener) listener);
        this.listener = listener;
    }
}
