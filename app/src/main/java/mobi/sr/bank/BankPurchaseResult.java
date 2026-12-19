package mobi.sr.bank;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.LinkedList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Item;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.items.IItem;
import mobi.sr.logic.items.InventoryItem;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes2.dex */
public class BankPurchaseResult implements ProtoConvertor<mobi.sr.common.proto.compiled.Bank.BankPurchaseResultProto> {
    private String purchaseId;
    private String purchaseType;
    private float revenue;
    private Money money = Money.newInstance();
    private int fuel = 0;
    private List<CarUpgrade> upgrades = new LinkedList();
    private List<IItem> items = new LinkedList();
    private UserCar car = null;

    public static BankPurchaseResult newInstance(mobi.sr.common.proto.compiled.Bank.BankPurchaseResultProto proto) {
        BankPurchaseResult instance = new BankPurchaseResult();
        instance.fromProto(proto);
        return instance;
    }

    public static BankPurchaseResult valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            mobi.sr.common.proto.compiled.Bank.BankPurchaseResultProto proto = mobi.sr.common.proto.compiled.Bank.BankPurchaseResultProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Money getMoney() {
        return this.money;
    }

    public void setMoney(Money money) {
        this.money = money;
    }

    public int getFuel() {
        return this.fuel;
    }

    public void setFuel(int fuel) {
        this.fuel = fuel;
    }

    public List<CarUpgrade> getUpgrades() {
        return this.upgrades;
    }

    public void setUpgrades(List<CarUpgrade> upgrades) {
        this.upgrades = upgrades;
    }

    public List<IItem> getItems() {
        return this.items;
    }

    public void setItems(List<IItem> items) {
        this.items = items;
    }

    public UserCar getCar() {
        return this.car;
    }

    public void setCar(UserCar car) {
        this.car = car;
    }

    public String getPurchaseId() {
        return this.purchaseId;
    }

    public void setPurchaseId(String purchaseId) {
        this.purchaseId = purchaseId;
    }

    public String getPurchaseType() {
        return this.purchaseType;
    }

    public void setPurchaseType(boolean isSpecial) {
        if (isSpecial) {
            this.purchaseType = "special";
        } else {
            this.purchaseType = "regular";
        }
    }

    public float getRevenue() {
        return this.revenue;
    }

    public void setRevenue(float revenue) {
        this.revenue = revenue;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Bank.BankPurchaseResultProto proto) {
        reset();
        this.money.fromProto(proto.getMoney());
        this.fuel = proto.getFuel();
        List<mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto> upgradeList = proto.getUpgradesList();
        for (mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto carUpgradeProto : upgradeList) {
            this.upgrades.add(CarUpgrade.newInstance(carUpgradeProto));
        }
        List<Item.ItemProto> itemList = proto.getItemsList();
        for (Item.ItemProto itemProto : itemList) {
            this.items.add(InventoryItem.newInstance(itemProto));
        }
        if (proto.hasCar()) {
            this.car = UserCar.newInstance(proto.getCar());
        }
        this.purchaseId = proto.getPurchaseId();
        this.purchaseType = proto.getPurchaseType();
        this.revenue = proto.getRevenue();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Bank.BankPurchaseResultProto toProto() {
        mobi.sr.common.proto.compiled.Bank.BankPurchaseResultProto.Builder builder = mobi.sr.common.proto.compiled.Bank.BankPurchaseResultProto.newBuilder();
        builder.setMoney(this.money.toProto());
        builder.setFuel(this.fuel);
        for (CarUpgrade upgrade : this.upgrades) {
            builder.addUpgrades(upgrade.toProto());
        }
        for (IItem item : this.items) {
            builder.addItems(item.toProto());
        }
        if (this.car != null) {
            builder.setCar(this.car.toProto());
        }
        builder.setPurchaseId(this.purchaseId);
        builder.setPurchaseType(this.purchaseType);
        builder.setRevenue(this.revenue);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.money = Money.newInstance();
        this.fuel = 0;
        this.upgrades.clear();
        this.items.clear();
        this.car = null;
        this.revenue = 0.0f;
    }
}
