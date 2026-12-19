package mobi.sr.game.ui.garage.allsale;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.BackgroundTable;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.upgrades.CarUpgrade;

/* JADX INFO: loaded from: classes3.dex */
public class UpgradeLeftPanel extends LeftPanelBase {
    private SRTextButton buttonSale;
    private UpgradeLeftPanelListener listener;
    private TotalPriceWidget totalPriceWidget;
    private UpgradeWidgetFrame upgradeWidgetFrame;

    public interface UpgradeLeftPanelListener extends LeftPanelBase.LeftPanelBaseListener {
        void saleClicked();
    }

    public UpgradeLeftPanel() {
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        setPatch(atlasGarage.createPatch("all_left_panel_bg_blue"));
        Table table = getTable();
        this.upgradeWidgetFrame = UpgradeWidgetFrame.newInstance();
        this.totalPriceWidget = TotalPriceWidget.newInstance(TotalPriceWidget.TotalPriceWidgetColor.BLUE);
        this.buttonSale = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_UPGRADE_LEFT_PANEL_SALE", new Object[0]));
        table.defaults().uniformX();
        table.add(this.upgradeWidgetFrame).expand().size(320.0f).padTop(30.0f).top().row();
        table.add(this.totalPriceWidget).width(320.0f).padBottom(24.0f).row();
        table.add(this.buttonSale).row();
        addListeners();
    }

    private void addListeners() {
        this.buttonSale.addObserver(new IObserver() { // from class: mobi.sr.game.ui.garage.allsale.UpgradeLeftPanel.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && UpgradeLeftPanel.this.listener != null) {
                    UpgradeLeftPanel.this.listener.saleClicked();
                }
            }
        });
    }

    public static UpgradeLeftPanel newInstance() {
        UpgradeLeftPanel instance = new UpgradeLeftPanel();
        return instance;
    }

    public CarUpgrade getCarUpgrade() {
        return this.upgradeWidgetFrame.getCarUpgrade();
    }

    public void setCarUpgrade(CarUpgrade carUpgrade) {
        this.upgradeWidgetFrame.setCarUpgrade(carUpgrade);
        this.totalPriceWidget.setPrice(carUpgrade != null ? carUpgrade.getSellPrice() : null);
        this.buttonSale.setDisabled(carUpgrade == null);
    }

    public void setListener(UpgradeLeftPanelListener listener) {
        super.setListener((LeftPanelBase.LeftPanelBaseListener) listener);
        this.listener = listener;
    }

    private static class UpgradeWidgetFrame extends BackgroundTable {
        private UpgradeWidget<?> upgradeWidget;

        private UpgradeWidgetFrame() {
            TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
            setPatch(atlasGarage.createPatch("all_frame_bg_blue"));
            this.upgradeWidget = UpgradeWidget.newInstance();
            this.upgradeWidget.setVisible(false);
            Table root = getRoot();
            root.add(this.upgradeWidget);
        }

        public static UpgradeWidgetFrame newInstance() {
            UpgradeWidgetFrame instance = new UpgradeWidgetFrame();
            return instance;
        }

        public CarUpgrade getCarUpgrade() {
            return this.upgradeWidget.getCarUpgrade();
        }

        public void setCarUpgrade(CarUpgrade carUpgrade) {
            this.upgradeWidget.setCarUpgrade(carUpgrade);
            this.upgradeWidget.setVisible(carUpgrade != null);
        }
    }
}
