package mobi.sr.bank;

import com.google.protobuf.InvalidProtocolBufferException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import mobi.square.common.proto.ProtoConvertor;
import org.joda.time.DateTimeUtils;

/* JADX INFO: loaded from: classes2.dex */
public class BankItem implements ProtoConvertor<mobi.sr.common.proto.compiled.Bank.BankItemProto> {
    private int bonus;
    private int carId;
    private String date;
    private int duration;
    private int fuel;
    private int gold;
    private String itemId;
    private int lootId;
    private int money;
    private String price;
    private float revenue;
    private boolean special;

    public BankItem(String itemId) {
        this.itemId = null;
        this.money = 0;
        this.gold = 0;
        this.bonus = 0;
        this.fuel = 0;
        this.lootId = 0;
        this.carId = 0;
        this.price = "";
        this.special = false;
        this.date = null;
        this.duration = 0;
        this.revenue = 0.0f;
        this.itemId = itemId;
    }

    private BankItem() {
        this.itemId = null;
        this.money = 0;
        this.gold = 0;
        this.bonus = 0;
        this.fuel = 0;
        this.lootId = 0;
        this.carId = 0;
        this.price = "";
        this.special = false;
        this.date = null;
        this.duration = 0;
        this.revenue = 0.0f;
    }

    public static BankItem valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            mobi.sr.common.proto.compiled.Bank.BankItemProto proto = mobi.sr.common.proto.compiled.Bank.BankItemProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static BankItem newInstance(mobi.sr.common.proto.compiled.Bank.BankItemProto proto) {
        BankItem instance = new BankItem();
        instance.fromProto(proto);
        return instance;
    }

    public static BankItem getCopy(BankItem item) {
        if (item == null) {
            return null;
        }
        return newInstance(item.toProto());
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

    public int getBonus() {
        return this.bonus;
    }

    public void setBonus(int bonus) {
        this.bonus = bonus;
    }

    public int getFuel() {
        return this.fuel;
    }

    public void setFuel(int fuel) {
        this.fuel = fuel;
    }

    public int getLootId() {
        return this.lootId;
    }

    public void setLootId(int lootId) {
        this.lootId = lootId;
    }

    public int getCarId() {
        return this.carId;
    }

    public void setCarId(int carId) {
        this.carId = carId;
    }

    public String getPrice() {
        return this.price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public float getRevenue() {
        return this.revenue;
    }

    public void setRevenue(float revenue) {
        this.revenue = revenue;
    }

    public int getTotalGold() {
        if (!isHasBonus()) {
            return getGold();
        }
        float bonus = (getBonus() * 0.01f) + 1.0f;
        float total = getGold() * bonus;
        return (int) Math.ceil(total);
    }

    public int getTotalMoney() {
        if (!isHasBonus()) {
            return getMoney();
        }
        float bonus = (getBonus() * 0.01f) + 1.0f;
        float total = getMoney() * bonus;
        return (int) Math.ceil(total);
    }

    public boolean isSpecial() {
        return this.special;
    }

    public void setSpecial(boolean special) {
        this.special = special;
    }

    public String getDate() {
        return this.date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getDuration() {
        return this.duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public boolean isHasMoney() {
        return this.money != 0;
    }

    public boolean isHasGold() {
        return this.gold != 0;
    }

    public boolean isHasBonus() {
        return this.bonus != 0;
    }

    public boolean isHasFuel() {
        return this.fuel != 0;
    }

    public boolean isHasItems() {
        return this.lootId != 0;
    }

    public boolean isHasCar() {
        return this.carId != 0;
    }

    public boolean isHasDuration() {
        return this.duration != 0;
    }

    public boolean isActive() {
        if (isOver()) {
            return false;
        }
        SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy");
        try {
            Date startDate = format.parse(getDate());
            long startTime = startDate.getTime();
            long currentTime = DateTimeUtils.currentTimeMillis();
            return startTime < currentTime;
        } catch (ParseException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isOver() {
        if (isSpecial()) {
            if (this.date == null || this.date.isEmpty() || !isHasDuration()) {
                return true;
            }
            SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy");
            try {
                Date startDate = format.parse(getDate());
                long startTime = startDate.getTime();
                long endTime = startTime + (((long) getDuration()) * 86400000);
                long currentTime = DateTimeUtils.currentTimeMillis();
                return endTime < currentTime;
            } catch (ParseException e) {
                e.printStackTrace();
                return false;
            }
        }
        return false;
    }

    public long getStartTime() {
        if (this.date == null) {
            return 0L;
        }
        SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy");
        try {
            Date startDate = format.parse(getDate());
            return startDate.getTime();
        } catch (ParseException e) {
            e.printStackTrace();
            return 0L;
        }
    }

    public long getEndTime() {
        if (this.date == null) {
            return 0L;
        }
        SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy");
        try {
            Date startDate = format.parse(getDate());
            return startDate.getTime() + (((long) getDuration()) * 86400000);
        } catch (ParseException e) {
            e.printStackTrace();
            return 0L;
        }
    }

    public long getRemainTime() {
        if (!isSpecial() || this.date == null || isOver()) {
            return 0L;
        }
        long currentTime = DateTimeUtils.currentTimeMillis();
        return getEndTime() - currentTime;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Bank.BankItemProto proto) {
        reset();
        this.itemId = proto.getItemId();
        if (proto.hasMoney()) {
            this.money = proto.getMoney();
        }
        if (proto.hasGold()) {
            this.gold = proto.getGold();
        }
        if (proto.hasGold()) {
            this.gold = proto.getGold();
        }
        if (proto.hasBonus()) {
            this.bonus = proto.getBonus();
        }
        if (proto.hasFuel()) {
            this.fuel = proto.getFuel();
        }
        if (proto.hasLootId()) {
            this.lootId = proto.getLootId();
        }
        if (proto.hasCarId()) {
            this.carId = proto.getCarId();
        }
        this.price = proto.getPrice();
        this.special = proto.getSpecial();
        if (proto.hasDate()) {
            this.date = proto.getDate();
        }
        if (proto.hasDuration()) {
            this.duration = proto.getDuration();
        }
        this.revenue = proto.getRevenue();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Bank.BankItemProto toProto() {
        mobi.sr.common.proto.compiled.Bank.BankItemProto.Builder builder = mobi.sr.common.proto.compiled.Bank.BankItemProto.newBuilder();
        builder.setItemId(this.itemId);
        if (isHasMoney()) {
            builder.setMoney(this.money);
        }
        if (isHasGold()) {
            builder.setGold(this.gold);
        }
        if (isHasBonus()) {
            builder.setBonus(this.bonus);
        }
        if (isHasFuel()) {
            builder.setFuel(this.fuel);
        }
        if (isHasItems()) {
            builder.setLootId(this.lootId);
        }
        if (isHasCar()) {
            builder.setCarId(this.carId);
        }
        builder.setPrice(this.price);
        builder.setSpecial(this.special);
        if (this.date != null) {
            builder.setDate(this.date);
        }
        if (isHasDuration()) {
            builder.setDuration(this.duration);
        }
        builder.setRevenue(this.revenue);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.itemId = null;
        this.money = 0;
        this.gold = 0;
        this.bonus = 0;
        this.fuel = 0;
        this.lootId = 0;
        this.carId = 0;
        this.price = null;
        this.special = false;
        this.date = null;
        this.duration = 0;
        this.revenue = 0.0f;
    }
}
