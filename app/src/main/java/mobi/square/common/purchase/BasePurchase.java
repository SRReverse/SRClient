package mobi.square.common.purchase;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Purchase;

/* JADX INFO: loaded from: classes2.dex */
public class BasePurchase implements ProtoConvertor<Purchase.BasePurchaseProto> {
    private String itemId;
    private int money = 0;
    private int gold = 0;

    public BasePurchase(String itemId) {
        this.itemId = itemId;
    }

    public String getItemId() {
        return this.itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public int getMoney() {
        return this.money;
    }

    public void setMoney(int money) {
        this.money = money;
    }

    public int getGold() {
        return this.gold;
    }

    public void setGold(int gold) {
        this.gold = gold;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Purchase.BasePurchaseProto proto) {
        this.itemId = proto.getItemId();
        this.money = proto.getMoney();
        this.gold = proto.getGold();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Purchase.BasePurchaseProto toProto() {
        Purchase.BasePurchaseProto.Builder builder = Purchase.BasePurchaseProto.newBuilder();
        builder.setItemId(this.itemId);
        builder.setMoney(this.money);
        builder.setGold(this.gold);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.itemId = null;
        this.money = 0;
        this.gold = 0;
    }
}
