package mobi.sr.logic.mail;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.LinkedList;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Item;
import mobi.sr.common.proto.compiled.Mail;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.items.IItem;
import mobi.sr.logic.items.InventoryItem;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class MailMessage implements ProtoConvertor<Mail.MailMessageProto> {
    private List<IItem> items;
    private Money money;
    private List<CarUpgrade> upgrades;
    private long id = -1;
    private String fromName = null;
    private long fromUid = -1;
    private long toUid = -1;
    private long time = 0;
    private String title = null;
    private String message = null;
    private boolean isReaded = false;
    private boolean isSystem = false;
    private int exp = 0;
    private int fuel = 0;

    private MailMessage() {
        this.money = null;
        this.upgrades = null;
        this.items = null;
        this.money = Money.newInstance();
        this.upgrades = new LinkedList();
        this.items = new LinkedList();
    }

    public static MailMessage create(long toUid, String title, String message) {
        MailMessage instance = new MailMessage();
        instance.setToUid(toUid);
        instance.setTitle(title);
        instance.setMessage(message);
        return instance;
    }

    public static MailMessage createSystem(long toUid, String title, String message) {
        MailMessage instance = new MailMessage();
        instance.setToUid(toUid);
        instance.setTitle(title);
        instance.setMessage(message);
        instance.setSystem(true);
        return instance;
    }

    public static MailMessage valueOf(byte[] data) throws GameException {
        if (data == null) {
            return null;
        }
        try {
            Mail.MailMessageProto messageProto = Mail.MailMessageProto.parseFrom(data);
            MailMessage instance = new MailMessage();
            instance.fromProto(messageProto);
            return instance;
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static MailMessage newInastance(Mail.MailMessageProto proto) {
        MailMessage instance = new MailMessage();
        instance.fromProto(proto);
        return instance;
    }

    public long getId() {
        return this.id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getFromName() {
        return this.fromName;
    }

    public void setFromName(String fromName) {
        this.fromName = fromName;
    }

    public long getFromUid() {
        return this.fromUid;
    }

    public void setFromUid(long fromUid) {
        this.fromUid = fromUid;
    }

    public long getToUid() {
        return this.toUid;
    }

    public void setToUid(long toUid) {
        this.toUid = toUid;
    }

    public long getTime() {
        return this.time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return this.message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isReaded() {
        return this.isReaded;
    }

    public void setReaded(boolean isReaded) {
        this.isReaded = isReaded;
    }

    public boolean isSystem() {
        return this.isSystem;
    }

    private void setSystem(boolean isSystem) {
        this.isSystem = isSystem;
    }

    public Money getMoney() {
        return this.money;
    }

    public void setMoney(Money money) {
        this.money = money;
    }

    public boolean isHasMoney() {
        return !this.money.isFree();
    }

    public int getExp() {
        return this.exp;
    }

    public void setExp(int exp) {
        this.exp = exp;
    }

    public boolean isHasExp() {
        return this.exp > 0;
    }

    public int getFuel() {
        return this.fuel;
    }

    public void setFuel(int fuel) {
        this.fuel = fuel;
    }

    public boolean isHasFuel() {
        return this.fuel > 0;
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

    public boolean isHasItems() {
        return this.upgrades.size() > 0 || this.items.size() > 0;
    }

    public boolean isHasAttach() {
        return isHasMoney() || isHasExp() || isHasFuel() || isHasItems();
    }

    void obtainAttachements(User user) {
        if (isHasMoney()) {
            user.getMoney().deposit(getMoney());
        }
        if (isHasExp()) {
            user.addExp(getExp());
        }
        if (isHasFuel()) {
            user.getFuel().addFuel(getFuel());
        }
        if (isHasItems()) {
            for (CarUpgrade item : getUpgrades()) {
                try {
                    user.getInventory().putUpgrade(item);
                } catch (GameException e) {
                    e.printStackTrace();
                }
            }
            for (IItem inventoryItem : getItems()) {
                try {
                    user.getInventory().putItem(inventoryItem);
                } catch (GameException e2) {
                    e2.printStackTrace();
                }
            }
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Mail.MailMessageProto proto) {
        reset();
        this.id = proto.getId();
        if (proto.hasFromName()) {
            this.fromName = proto.getFromName();
        }
        this.fromUid = proto.getFromUid();
        this.toUid = proto.getToUid();
        this.time = proto.getTime();
        if (proto.hasTitle()) {
            this.title = proto.getTitle();
        }
        if (proto.hasMessage()) {
            this.message = proto.getMessage();
        }
        this.isReaded = proto.getIsReaded();
        this.isSystem = proto.getIsSystem();
        this.money.fromProto(proto.getMoney());
        this.exp = proto.getExp();
        this.fuel = proto.getFuel();
        List<mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto> upgradeList = proto.getUpgradesList();
        for (mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto carUpgradeProto : upgradeList) {
            this.upgrades.add(CarUpgrade.newInstance(carUpgradeProto));
        }
        List<Item.ItemProto> itemList = proto.getItemsList();
        for (Item.ItemProto itemProto : itemList) {
            this.items.add(InventoryItem.newInstance(itemProto));
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Mail.MailMessageProto toProto() {
        Mail.MailMessageProto.Builder builder = Mail.MailMessageProto.newBuilder();
        builder.setId(this.id);
        if (this.fromName != null) {
            builder.setFromName(this.fromName);
        }
        builder.setFromUid(this.fromUid);
        builder.setToUid(this.toUid);
        builder.setTime(this.time);
        if (this.title != null) {
            builder.setTitle(this.title);
        }
        if (this.message != null) {
            builder.setMessage(this.message);
        }
        builder.setIsReaded(this.isReaded);
        builder.setIsSystem(this.isSystem);
        builder.setMoney(this.money.toProto());
        builder.setExp(this.exp);
        builder.setFuel(this.fuel);
        for (CarUpgrade upgrade : this.upgrades) {
            builder.addUpgrades(upgrade.toProto());
        }
        for (IItem inventoryItem : this.items) {
            builder.addItems(inventoryItem.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.fromName = null;
        this.title = null;
        this.message = null;
        this.exp = 0;
        this.fuel = 0;
        this.money = Money.newInstance();
        this.upgrades.clear();
    }
}
