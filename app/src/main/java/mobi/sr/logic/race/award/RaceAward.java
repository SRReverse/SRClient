package mobi.sr.logic.race.award;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.LinkedList;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Item;
import mobi.sr.common.proto.compiled.Race;
import mobi.sr.common.proto.compiled.RaceEnums;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.items.IItem;
import mobi.sr.logic.items.InventoryItem;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.race.RaceResult;
import mobi.sr.logic.race.RaceType;
import mobi.sr.logic.race.enemies.Enemy;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class RaceAward implements ProtoConvertor<Race.RaceAwardProto> {
    private Money brakeBonus;
    private List<IItem> items;
    private Money money;
    private RaceType type;
    private List<CarUpgrade> upgrades;
    private int exp = 0;
    private RaceResult result = RaceResult.NONE;
    private Enemy enemy = null;
    private boolean isCanRepeat = false;
    private int[] lootIds = {-1};
    private float userTime = -1.0f;
    private float trackTime = -1.0f;
    private float bestTime = -1.0f;
    private int lastPlace = 0;
    private int currentPlace = 0;

    public RaceAward(RaceType type) {
        this.money = null;
        this.type = RaceType.RACE;
        this.upgrades = null;
        this.items = null;
        this.brakeBonus = null;
        this.money = Money.newInstance();
        this.upgrades = new LinkedList();
        this.items = new LinkedList();
        this.type = type;
        this.brakeBonus = Money.newInstance();
    }

    public static RaceAward valueOf(byte[] data) {
        try {
            return valueOf(Race.RaceAwardProto.parseFrom(data));
        } catch (InvalidProtocolBufferException e) {
            return null;
        }
    }

    public static RaceAward valueOf(Race.RaceAwardProto proto) {
        RaceAward instance = new RaceAward(RaceType.NONE);
        instance.fromProto(proto);
        return instance;
    }

    public User apply(User user) throws GameException {
        user.getMoney().deposit(getMoney());
        user.getMoney().deposit(getBrakeBonus());
        user.addExp(getExp());
        for (CarUpgrade carUpgrade : this.upgrades) {
            user.getInventory().putUpgrade(carUpgrade);
        }
        for (IItem inventoryItem : this.items) {
            user.getInventory().putItem(inventoryItem);
        }
        return user;
    }

    public Money getMoney() {
        return this.money;
    }

    public void setMoney(Money money) {
        this.money = money;
    }

    public int getExp() {
        return this.exp;
    }

    public void setExp(int exp) {
        this.exp = exp;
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

    public RaceResult getResult() {
        return this.result;
    }

    public void setResult(RaceResult result) {
        this.result = result;
    }

    public RaceType getType() {
        return this.type;
    }

    public void setType(RaceType type) {
        this.type = type;
    }

    public Enemy getEnemy() {
        return this.enemy;
    }

    public void setEnemy(Enemy enemy) {
        this.enemy = enemy;
    }

    public boolean isCanRepeat() {
        return this.isCanRepeat;
    }

    public void setCanRepeat(boolean isCanRepeat) {
        this.isCanRepeat = isCanRepeat;
    }

    public Money getBrakeBonus() {
        return this.brakeBonus;
    }

    public void setBrakeBonus(Money brakeBonus) {
        this.brakeBonus = brakeBonus;
    }

    public int[] getLootIds() {
        return this.lootIds;
    }

    public void setLootIds(int[] lootIds) {
        this.lootIds = lootIds;
    }

    public void setLootId(int... lootIds) {
        this.lootIds = lootIds;
    }

    public float getUserTime() {
        return this.userTime;
    }

    public void setUserTime(float userTime) {
        this.userTime = userTime;
    }

    public float getTrackTime() {
        return this.trackTime;
    }

    public void setTrackTime(float trackTime) {
        this.trackTime = trackTime;
    }

    public float getBestTime() {
        return this.bestTime;
    }

    public void setBestTime(float bestTime) {
        this.bestTime = bestTime;
    }

    public int getLastPlace() {
        return this.lastPlace;
    }

    public void setLastPlace(int lastPlace) {
        this.lastPlace = lastPlace;
    }

    public int getCurrentPlace() {
        return this.currentPlace;
    }

    public void setCurrentPlace(int currentPlace) {
        this.currentPlace = currentPlace;
    }

    public boolean isPlaceChanged() {
        return getLastPlace() != getCurrentPlace();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Race.RaceAwardProto proto) {
        reset();
        this.money.fromProto(proto.getMoney());
        this.exp = proto.getExp();
        List<mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto> upgradeLst = proto.getUpgrdesList();
        for (mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto carUpgradeProto : upgradeLst) {
            this.upgrades.add(CarUpgrade.newInstance(carUpgradeProto));
        }
        List<Item.ItemProto> itemList = proto.getItemsList();
        for (Item.ItemProto itemProto : itemList) {
            this.items.add(InventoryItem.newInstance(itemProto));
        }
        this.result = RaceResult.valueOf(proto.getResult().toString());
        this.type = RaceType.valueOf(proto.getType().toString());
        this.isCanRepeat = proto.getIsCanRepeat();
        this.brakeBonus.fromProto(proto.getBrakeBonus());
        this.userTime = proto.getUserTime();
        this.trackTime = proto.getTrackTime();
        this.bestTime = proto.getBestTime();
        this.lastPlace = proto.getLastPlace();
        this.currentPlace = proto.getCurrentPlace();
        if (proto.hasEnemy()) {
            this.enemy = Enemy.newInstance(proto.getEnemy());
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Race.RaceAwardProto toProto() {
        Race.RaceAwardProto.Builder builder = Race.RaceAwardProto.newBuilder();
        builder.setMoney(this.money.toProto());
        builder.setExp(this.exp);
        for (CarUpgrade carUpgrade : this.upgrades) {
            builder.addUpgrdes(carUpgrade.toProto());
        }
        for (IItem inventoryItem : this.items) {
            builder.addItems(inventoryItem.toProto());
        }
        builder.setResult(RaceEnums.RaceResult.valueOf(this.result.toString()));
        builder.setType(RaceEnums.RaceType.valueOf(this.type.toString()));
        builder.setIsCanRepeat(this.isCanRepeat);
        builder.setBrakeBonus(this.brakeBonus.toProto());
        builder.setUserTime(this.userTime);
        builder.setTrackTime(this.trackTime);
        builder.setBestTime(this.bestTime);
        builder.setLastPlace(this.lastPlace);
        builder.setCurrentPlace(this.currentPlace);
        if (this.enemy != null) {
            builder.setEnemy(this.enemy.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.money = Money.newInstance();
        this.upgrades = new LinkedList();
        this.items = new LinkedList();
        this.isCanRepeat = false;
        this.lastPlace = 0;
        this.currentPlace = 0;
    }
}
