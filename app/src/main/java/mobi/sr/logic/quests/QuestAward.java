package mobi.sr.logic.quests;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.LinkedList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Item;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.items.IItem;
import mobi.sr.logic.items.InventoryItem;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class QuestAward implements ProtoConvertor<mobi.sr.common.proto.compiled.Quest.QuestAwardProto> {
    private int exp;
    private List<IItem> items;
    private Money money;
    private List<CarUpgrade> upgrades;

    public static QuestAward newInstance(mobi.sr.common.proto.compiled.Quest.QuestAwardProto proto) {
        QuestAward instance = new QuestAward();
        instance.fromProto(proto);
        return instance;
    }

    public static QuestAward valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            mobi.sr.common.proto.compiled.Quest.QuestAwardProto proto = mobi.sr.common.proto.compiled.Quest.QuestAwardProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    private QuestAward() {
        this.money = Money.newInstance();
        this.exp = 0;
        this.upgrades = new LinkedList();
        this.items = new LinkedList();
    }

    public QuestAward(Quest quest) {
        this.money = Money.newInstance();
        this.exp = 0;
        this.upgrades = new LinkedList();
        this.items = new LinkedList();
        this.money.deposit(quest.getMoney());
        this.exp = quest.getExp();
    }

    public int getExp() {
        return this.exp;
    }

    public Money getMoney() {
        return this.money;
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

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Quest.QuestAwardProto proto) {
        this.money.fromProto(proto.getMoney());
        this.exp = proto.getExp();
        List<mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto> _upgrades = proto.getUpgradesList();
        for (mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto upgrade : _upgrades) {
            this.upgrades.add(CarUpgrade.newInstance(upgrade));
        }
        List<Item.ItemProto> _items = proto.getItemsList();
        for (Item.ItemProto item : _items) {
            this.items.add(InventoryItem.newInstance(item));
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Quest.QuestAwardProto toProto() {
        mobi.sr.common.proto.compiled.Quest.QuestAwardProto.Builder builedr = mobi.sr.common.proto.compiled.Quest.QuestAwardProto.newBuilder();
        builedr.setMoney(this.money.toProto());
        builedr.setExp(this.exp);
        for (CarUpgrade upgrade : this.upgrades) {
            builedr.addUpgrades(upgrade.toProto());
        }
        for (IItem item : this.items) {
            builedr.addItems(item.toProto());
        }
        return builedr.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.upgrades.clear();
        this.items.clear();
        this.money.reset();
    }
}
