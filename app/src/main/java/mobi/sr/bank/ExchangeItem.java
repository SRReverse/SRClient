package mobi.sr.bank;

import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes2.dex */
public class ExchangeItem implements ProtoConvertor<mobi.sr.common.proto.compiled.Bank.ExchangeItemProto> {
    private Money fromMoney;
    private String itemId;
    private int order;
    private Money toMoney;

    public ExchangeItem(String itemId) {
        this.itemId = null;
        this.fromMoney = null;
        this.toMoney = null;
        this.order = 0;
        this.itemId = itemId;
    }

    private ExchangeItem() {
        this.itemId = null;
        this.fromMoney = null;
        this.toMoney = null;
        this.order = 0;
    }

    public static ExchangeItem valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            mobi.sr.common.proto.compiled.Bank.ExchangeItemProto proto = mobi.sr.common.proto.compiled.Bank.ExchangeItemProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static ExchangeItem newInstance(mobi.sr.common.proto.compiled.Bank.ExchangeItemProto proto) {
        ExchangeItem instance = new ExchangeItem();
        instance.fromProto(proto);
        return instance;
    }

    public static ExchangeItem getCopy(ExchangeItem item) {
        if (item == null) {
            return null;
        }
        return newInstance(item.toProto());
    }

    public String getItemId() {
        return this.itemId;
    }

    public Money getFromMoney() {
        return this.fromMoney;
    }

    public void setFromMoney(Money fromMoney) {
        this.fromMoney = fromMoney;
    }

    public Money getToMoney() {
        return this.toMoney;
    }

    public void setToMoney(Money toMoney) {
        this.toMoney = toMoney;
    }

    public int getOrder() {
        return this.order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Bank.ExchangeItemProto proto) {
        reset();
        this.itemId = proto.getItemId();
        this.fromMoney.fromProto(proto.getFromMoney());
        this.toMoney.fromProto(proto.getToMoney());
        this.order = proto.getOrder();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Bank.ExchangeItemProto toProto() {
        mobi.sr.common.proto.compiled.Bank.ExchangeItemProto.Builder builder = mobi.sr.common.proto.compiled.Bank.ExchangeItemProto.newBuilder();
        builder.setItemId(this.itemId);
        builder.setFromMoney(this.fromMoney.toProto());
        builder.setToMoney(this.toMoney.toProto());
        builder.setOrder(this.order);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.itemId = null;
        this.fromMoney = Money.newInstance();
        this.toMoney = Money.newInstance();
        this.order = 0;
    }
}
