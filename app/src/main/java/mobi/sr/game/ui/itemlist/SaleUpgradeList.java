package mobi.sr.game.ui.itemlist;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop;
import java.util.ArrayList;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.ui.SaleFrame;
import mobi.sr.game.ui.UpgradePrice;
import mobi.sr.game.ui.base.EventDropTarget;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class SaleUpgradeList extends ItemListBase {
    private SRTextButton buttonSale;
    private UpgradeListSaleListener listener;
    private DragUpScrollPane paneUpgradeList;
    private Table parent;
    private ShopItemListBase.PriceTag priceTag;
    private Table tableSaleSection;
    private List<WidgetContainer<UpgradePrice>> upgrades;
    private Table tableUpgradeList = new Table();

    public interface UpgradeListSaleListener {
        void saleClicked();
    }

    private SaleUpgradeList() {
        this.tableUpgradeList.defaults().top();
        Table t = new Table() { // from class: mobi.sr.game.ui.itemlist.SaleUpgradeList.1
            @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.utils.Cullable
            public void setCullingArea(Rectangle cullingArea) {
                super.setCullingArea(cullingArea);
                SaleUpgradeList.this.tableUpgradeList.setCullingArea(cullingArea);
            }
        };
        t.add(this.tableUpgradeList).expand().left();
        this.paneUpgradeList = new DragUpScrollPane(t);
        this.priceTag = ShopItemListBase.PriceTag.newInstance(false);
        this.priceTag.getPrice().setPrice(new Money(0, 0));
        this.buttonSale = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_UPGRADE_LIST_SHOP_SALE", new Object[0]));
        this.buttonSale.setSoundClick(SRGame.getInstance().getSound(SRSounds.SALE));
        this.tableSaleSection = new Table();
        this.tableSaleSection.add(this.priceTag).padBottom(16.0f).right().row();
        this.tableSaleSection.add(this.buttonSale).right();
        this.tableSaleSection.right();
        this.parent = new Table();
        this.parent.setFillParent(true);
        this.parent.add(this.paneUpgradeList).expand().fill();
        this.parent.add(this.tableSaleSection).width(360.0f);
        getListContainer().addActor(this.parent);
        this.upgrades = new ArrayList();
        addListeners();
    }

    private void addListeners() {
        this.buttonSale.addListener(new ClickListener() { // from class: mobi.sr.game.ui.itemlist.SaleUpgradeList.2
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (!SaleUpgradeList.this.buttonSale.isDisabled() && SaleUpgradeList.this.listener != null) {
                    SaleUpgradeList.this.listener.saleClicked();
                }
            }
        });
    }

    public static SaleUpgradeList newInstance() {
        SaleUpgradeList instance = new SaleUpgradeList();
        return instance;
    }

    public void setPrice(Money money) {
        this.priceTag.setPrice(money);
    }

    public void setUpgrades(List<CarUpgrade> list) {
        this.tableUpgradeList.clear();
        this.upgrades.clear();
        for (CarUpgrade upgrade : list) {
            UpgradePrice slotPrice = UpgradePrice.newInstance(upgrade, true);
            slotPrice.setUpOnly(true);
            WidgetContainer<UpgradePrice> container = new WidgetContainer<>(slotPrice);
            this.upgrades.add(container);
            this.tableUpgradeList.add(container);
        }
    }

    public SRTextButton getButtonSale() {
        return this.buttonSale;
    }

    public List<WidgetContainer<UpgradePrice>> getUpgrades() {
        return this.upgrades;
    }

    public void setListener(UpgradeListSaleListener listener) {
        this.listener = listener;
    }

    public static class UpgradePriceDADSource extends DragAndDrop.Source {
        private final DragAndDrop parent;
        private final UpgradePrice widget;

        public UpgradePriceDADSource(DragAndDrop parent, UpgradePrice widget) {
            super(widget);
            if (parent == null) {
                throw new IllegalArgumentException("parent cannot be null");
            }
            this.parent = parent;
            this.widget = widget;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Source
        public DragAndDrop.Payload dragStart(InputEvent event, float x, float y, int pointer) {
            if (isUpOnly() && !DragUpScrollPane.testUpOnly(this.widget, event, x, y)) {
                return null;
            }
            DragAndDrop.Payload payload = new DragAndDrop.Payload();
            payload.setDragActor(this.widget);
            this.parent.setDragActorPosition(getActor().getWidth() * 0.5f, (-getActor().getHeight()) * 0.5f);
            return payload;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Source
        public void dragStop(InputEvent event, float x, float y, int pointer, DragAndDrop.Payload payload, DragAndDrop.Target target) {
            super.dragStop(event, x, y, pointer, payload, target);
            if (target != null && (target.getActor() instanceof SaleFrame)) {
                this.widget.setUpOnly(false);
                return;
            }
            this.widget.setUpOnly(true);
            if (this.widget.getContainer() != null && this.widget.getContainer().getParent() != null) {
                this.widget.getContainer().moveToContainer();
            }
            payload.setDragActor(null);
        }

        public boolean isUpOnly() {
            return this.widget.isUpOnly();
        }
    }

    public static class UpgradeListSaleDADTarget extends EventDropTarget {
        private boolean drop;
        private boolean enter;

        public UpgradeListSaleDADTarget(Actor actor) {
            super(actor);
            this.enter = false;
            this.drop = false;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public boolean drag(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
            if (!this.enter) {
                this.enter = true;
                UpgradePrice widget = (UpgradePrice) payload.getDragActor();
                WidgetContainer<?> container = widget.getContainer();
                container.clearActions();
                container.addAction(WidgetContainer.PrefWidthToAction.newActionDefault(widget.getPrefWidth()));
            }
            this.drop = false;
            return true;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public void reset(DragAndDrop.Source source, DragAndDrop.Payload payload) {
            super.reset(source, payload);
            if (!this.drop && payload.getDragActor() != null) {
                this.enter = false;
                UpgradePrice widget = (UpgradePrice) payload.getDragActor();
                WidgetContainer<?> container = widget.getContainer();
                container.clearActions();
                container.addAction(WidgetContainer.PrefWidthToAction.newActionDefault(0.0f));
            }
        }

        @Override // mobi.sr.game.ui.base.EventDropTarget, com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public void drop(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
            super.drop(source, payload, x, y, pointer);
            this.drop = true;
            this.enter = true;
        }
    }
}
