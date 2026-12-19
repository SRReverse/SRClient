package mobi.sr.game.ui.itemlist;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.ui.MoneyWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class ShopItemListBase extends ItemListBase {
    private SRTextButton buttonBuy;
    private ShopItemListBaseListener listener;
    private DragUpScrollPane paneUpgradeList;
    private Table parent;
    private Money price;
    private PriceTag priceTag;
    private Table tableBuySection;
    private static final String TAG = ShopItemListBase.class.getSimpleName();
    private Sound soundBuy = SRGame.getInstance().getSound(SRSounds.BUY);
    private Sound soundClick = SRGame.getInstance().getSound(SRSounds.BUTTON_CLICK);
    private Table tableUpgradeList = new Table();

    public interface ShopItemListBaseListener {
        void buyClicked();
    }

    protected ShopItemListBase() {
        this.tableUpgradeList.defaults().pad(4.0f).top();
        Table t = new Table() { // from class: mobi.sr.game.ui.itemlist.ShopItemListBase.1
            @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.utils.Cullable
            public void setCullingArea(Rectangle cullingArea) {
                super.setCullingArea(cullingArea);
                ShopItemListBase.this.tableUpgradeList.setCullingArea(cullingArea);
            }
        };
        t.add(this.tableUpgradeList).expand().left();
        this.paneUpgradeList = new DragUpScrollPane(t);
        this.priceTag = PriceTag.newInstance(true);
        this.buttonBuy = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_UPGRADE_LIST_SHOP_BUY", new Object[0]));
        this.buttonBuy.setSoundClick(null);
        this.tableBuySection = new Table();
        this.tableBuySection.add(this.priceTag).padBottom(16.0f).right().row();
        this.tableBuySection.add(this.buttonBuy).right();
        this.parent = new Table();
        this.parent.setFillParent(true);
        this.parent.add(this.paneUpgradeList).expand().fill();
        this.parent.add(this.tableBuySection).width(360.0f).padLeft(8.0f);
        getListContainer().addActor(this.parent);
        setPrice(Money.EMPTY);
        this.price = null;
        addListeners();
    }

    private void addListeners() {
        this.buttonBuy.addObserver(new IObserver() { // from class: mobi.sr.game.ui.itemlist.ShopItemListBase.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    User user = SRGame.getInstance().getUser();
                    if (ShopItemListBase.this.price == null || ShopItemListBase.this.price.isZero() || !user.getMoney().checkMoney(ShopItemListBase.this.price)) {
                        if (ShopItemListBase.this.soundClick != null) {
                            ShopItemListBase.this.soundClick.play();
                        }
                    } else if (ShopItemListBase.this.soundBuy != null) {
                        ShopItemListBase.this.soundBuy.play();
                    }
                    if (ShopItemListBase.this.listener != null) {
                        ShopItemListBase.this.listener.buyClicked();
                    }
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        Gdx.app.debug(TAG, "updateWidget");
        super.updateWidget();
        User user = SRGame.getInstance().getUser();
        if (SRUtils.moneyIsZero(this.price)) {
            this.buttonBuy.setDisabled(true);
            return;
        }
        if (user.getMoney().checkMoney(this.price)) {
            this.buttonBuy.setDisabled(false);
        } else if (SRUtils.moneyIsNotEnoughDollar(this.price)) {
            this.buttonBuy.setDisabled(false);
        } else {
            this.buttonBuy.setDisabled(true);
        }
    }

    public Table getTableList() {
        return this.tableUpgradeList;
    }

    public Money getPrice() {
        return this.price;
    }

    public void setPrice(Money price) {
        this.price = price;
        this.priceTag.setPrice(price);
        updateWidget();
    }

    protected void setListener(ShopItemListBaseListener listener) {
        this.listener = listener;
    }

    public static class PriceTag extends Table {
        private AdaptiveLabel label;
        private MoneyWidget price;

        private PriceTag(boolean isCheckMoney) {
            TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            setBackground(new TextureRegionDrawable(atlasGarage.findRegion("upgrade_list_price_tag_bg")));
            AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle();
            style.font = fontTahoma;
            style.fontColor = Color.WHITE;
            style.fontSize = 28.0f;
            this.label = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_PRICE_TAG_SUM", new Object[0]), style);
            this.price = MoneyWidget.newInstance();
            this.price.setCheckMoney(isCheckMoney);
            defaults().padTop(16.0f).padBottom(16.0f);
            add(this.label).padLeft(42.0f).padRight(4.0f).top().left();
            add(this.price).expand().padRight(16.0f).right().top();
        }

        public static PriceTag newInstance(boolean isCheckMoney) {
            PriceTag instance = new PriceTag(isCheckMoney);
            return instance;
        }

        public MoneyWidget getPrice() {
            return this.price;
        }

        public void setPrice(Money money) {
            this.price.setPrice(money);
        }
    }
}
