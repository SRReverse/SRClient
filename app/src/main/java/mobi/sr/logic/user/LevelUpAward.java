package mobi.sr.logic.user;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.LinkedList;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.utils.Utils;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class LevelUpAward implements ProtoConvertor<mobi.sr.common.proto.compiled.User.LevelUpAwardProto> {
    private int fuel;
    private int level;
    private Money money;
    private List<CarUpgrade> upgrades;

    public static LevelUpAward valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            mobi.sr.common.proto.compiled.User.LevelUpAwardProto proto = mobi.sr.common.proto.compiled.User.LevelUpAwardProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        } catch (GameException e2) {
            e2.printStackTrace();
            return null;
        }
    }

    public static LevelUpAward newInstance(mobi.sr.common.proto.compiled.User.LevelUpAwardProto proto) throws GameException {
        LevelUpAward instance = new LevelUpAward();
        instance.fromProto(proto);
        return instance;
    }

    public static LevelUpAward newFakeInstance() {
        LevelUpAward instance = new LevelUpAward();
        instance.money.setMoney(Utils.random(1, 2000), Utils.random(1, 2000));
        instance.setLevel(999);
        instance.setFuel(Utils.random(1, 2000));
        return instance;
    }

    private LevelUpAward() {
        this.level = 0;
        this.money = Money.newInstance();
        this.fuel = 0;
        this.upgrades = null;
        this.upgrades = new LinkedList();
    }

    public LevelUpAward(int level) {
        this.level = 0;
        this.money = Money.newInstance();
        this.fuel = 0;
        this.upgrades = null;
        this.level = level;
        this.upgrades = new LinkedList();
    }

    public boolean isEmpty() {
        if (this.money.isZero() && this.fuel <= 0) {
            return this.upgrades == null || this.upgrades.size() <= 0;
        }
        return false;
    }

    public int getLevel() {
        return this.level;
    }

    public void setLevel(int level) {
        this.level = level;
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

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.User.LevelUpAwardProto proto) {
        reset();
        this.level = proto.getLevel();
        this.money.fromProto(proto.getMoney());
        this.fuel = proto.getFuel();
        List<mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto> list = proto.getUpgradesList();
        for (mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto carUpgradeProto : list) {
            this.upgrades.add(CarUpgrade.newInstance(carUpgradeProto));
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.User.LevelUpAwardProto toProto() {
        mobi.sr.common.proto.compiled.User.LevelUpAwardProto.Builder builder = mobi.sr.common.proto.compiled.User.LevelUpAwardProto.newBuilder();
        builder.setLevel(this.level);
        builder.setMoney(this.money.toProto());
        builder.setFuel(this.fuel);
        for (CarUpgrade upgrade : this.upgrades) {
            builder.addUpgrades(upgrade.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.upgrades.clear();
        this.money = Money.newInstance();
        this.fuel = 0;
    }
}
