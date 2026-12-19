package mobi.sr.logic.shop;

/* JADX INFO: loaded from: classes3.dex */
public class ShopItem<E> {
    private E item;
    private boolean locked = false;
    private boolean canBuy = true;

    public ShopItem(E item) {
        this.item = null;
        this.item = item;
    }

    public E getItem() {
        return this.item;
    }

    public boolean isLocked() {
        return this.locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public boolean isCanBuy() {
        return this.canBuy;
    }

    public void setCanBuy(boolean canBuy) {
        this.canBuy = canBuy;
    }
}
