package mobi.sr.logic.tournament;

import java.util.LinkedList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Item;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.items.IItem;
import mobi.sr.logic.items.InventoryItem;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.user.UserInfo;

/* JADX INFO: loaded from: classes3.dex */
public class TournamentTopItem implements ProtoConvertor<mobi.sr.common.proto.compiled.Tournament.TournamentTopItemProto> {
    private Money award;
    private UserCar car;
    private long id;
    private UserInfo info;
    private List<IItem> items;
    private int place;
    private int points;
    private List<CarUpgrade> upgrades;

    public TournamentTopItem(long id, int points) {
        this.id = -1L;
        this.place = -1;
        this.points = -1;
        this.info = null;
        this.car = null;
        this.award = null;
        this.upgrades = null;
        this.items = null;
        this.id = id;
        this.points = points;
        this.award = Money.newInstance();
        this.upgrades = new LinkedList();
        this.items = new LinkedList();
    }

    private TournamentTopItem() {
        this.id = -1L;
        this.place = -1;
        this.points = -1;
        this.info = null;
        this.car = null;
        this.award = null;
        this.upgrades = null;
        this.items = null;
        this.info = new UserInfo(-1L);
        this.award = Money.newInstance();
        this.upgrades = new LinkedList();
        this.items = new LinkedList();
        this.car = new UserCar(-1L, -1);
    }

    public static TournamentTopItem newInstance(mobi.sr.common.proto.compiled.Tournament.TournamentTopItemProto proto) {
        TournamentTopItem instance = new TournamentTopItem();
        instance.fromProto(proto);
        return instance;
    }

    public long getId() {
        return this.id;
    }

    public int getPlace() {
        return this.place;
    }

    public void setPlace(int place) {
        this.place = place;
    }

    public int getPoints() {
        return this.points;
    }

    public UserInfo getInfo() {
        return this.info;
    }

    public void setInfo(UserInfo info) {
        this.info = info;
    }

    public UserCar getCar() {
        return this.car;
    }

    public void setCar(UserCar car) {
        this.car = car;
    }

    public Money getAward() {
        return this.award;
    }

    public void setAward(Money award) {
        this.award = award;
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
    public void fromProto(mobi.sr.common.proto.compiled.Tournament.TournamentTopItemProto proto) {
        reset();
        this.id = proto.getId();
        this.place = proto.getPlace();
        this.points = proto.getPoints();
        this.info.fromProto(proto.getInfo());
        this.car.fromProto(proto.getCar());
        this.award.fromProto(proto.getAward());
        List<mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto> upgradeList = proto.getUpgradesList();
        for (mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto carUpgradeProto : upgradeList) {
            this.upgrades.add(CarUpgrade.newInstance(carUpgradeProto));
        }
        List<Item.ItemProto> itemsList = proto.getItemsList();
        for (Item.ItemProto itemProto : itemsList) {
            this.items.add(InventoryItem.newInstance(itemProto));
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Tournament.TournamentTopItemProto toProto() {
        mobi.sr.common.proto.compiled.Tournament.TournamentTopItemProto.Builder builder = mobi.sr.common.proto.compiled.Tournament.TournamentTopItemProto.newBuilder();
        builder.setId(this.id);
        builder.setPlace(this.place);
        builder.setPoints(this.points);
        builder.setInfo(this.info.toProto());
        builder.setCar(this.car.toProto());
        builder.setAward(this.award.toProto());
        for (CarUpgrade carUpgrade : this.upgrades) {
            builder.addUpgrades(carUpgrade.toProto());
        }
        for (IItem inventoryItem : this.items) {
            builder.addItems(inventoryItem.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.upgrades.clear();
        this.items.clear();
    }
}
