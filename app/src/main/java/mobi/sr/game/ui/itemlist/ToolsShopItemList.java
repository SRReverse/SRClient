package mobi.sr.game.ui.itemlist;

/* JADX INFO: loaded from: classes3.dex */
public class ToolsShopItemList extends ShopItemListBase {
    private ToolsShopItemListListener listener;

    public interface ToolsShopItemListListener extends ShopItemListBase.ShopItemListBaseListener {
    }

    public static ToolsShopItemList newInstance() {
        ToolsShopItemList instance = new ToolsShopItemList();
        return instance;
    }

    public void setListener(ToolsShopItemListListener listener) {
        super.setListener((ShopItemListBase.ShopItemListBaseListener) listener);
        this.listener = listener;
    }
}
