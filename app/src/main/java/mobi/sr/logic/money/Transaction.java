package mobi.sr.logic.money;

import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.logic.user.User;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTimeUtils;

/* JADX INFO: loaded from: classes3.dex */
public class Transaction implements ProtoConvertor<mobi.sr.common.proto.compiled.Money.TransactionProto> {
    private String description;
    private long id;
    private Methods method;
    private Money moneyAfter;
    private Money moneyBefore;
    private long time;
    private TransactionType type;

    public static Transaction valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            mobi.sr.common.proto.compiled.Money.TransactionProto proto = mobi.sr.common.proto.compiled.Money.TransactionProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Transaction newInstance(mobi.sr.common.proto.compiled.Money.TransactionProto proto) {
        Transaction instance = new Transaction();
        instance.fromProto(proto);
        return instance;
    }

    private Transaction() {
        this.id = -1L;
        this.type = TransactionType.NONE;
        this.moneyBefore = null;
        this.moneyAfter = null;
        this.method = Methods.NONE;
        this.description = null;
        this.time = 0L;
    }

    public long getId() {
        return this.id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public TransactionType getType() {
        return this.type;
    }

    public Money getMoneyBefore() {
        return this.moneyBefore;
    }

    public Money getMoneyAfter() {
        return this.moneyAfter;
    }

    public MoneyDelta getMoneyDelta() throws GameException {
        MoneyDelta delta = new MoneyDelta(this.moneyAfter.getCopy());
        delta.withdraw(this.moneyBefore);
        switch (this.type) {
            case LEVEL:
                return new MoneyDelta(Money.newInstance());
            default:
                return delta;
        }
    }

    public Methods getMethod() {
        return this.method;
    }

    public String getDescription() {
        return this.description;
    }

    public long getTime() {
        return this.time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public static Builder builder(TransactionType type, Methods method) {
        return new Builder(type, method);
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Money.TransactionProto proto) {
        reset();
        this.id = proto.getId();
        this.type = TransactionType.valueOf(proto.getType().toString());
        this.moneyBefore.fromProto(proto.getMoneyBefore());
        this.moneyAfter.fromProto(proto.getMoneyAfter());
        this.method = Methods.getMethodById(proto.getMethod());
        if (proto.hasDescription()) {
            this.description = proto.getDescription();
        }
        this.time = proto.getTime();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Money.TransactionProto toProto() {
        mobi.sr.common.proto.compiled.Money.TransactionProto.Builder builder = mobi.sr.common.proto.compiled.Money.TransactionProto.newBuilder();
        builder.setId(this.id);
        builder.setType(mobi.sr.common.proto.compiled.Money.TransactionType.valueOf(this.type.toString()));
        builder.setMoneyBefore(this.moneyBefore.toProto());
        builder.setMoneyAfter(this.moneyAfter.toProto());
        builder.setMethod(this.method.getId());
        if (this.description != null && !this.description.isEmpty()) {
            builder.setDescription(this.description);
        }
        builder.setTime(this.time);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.moneyBefore = Money.newInstance();
        this.moneyAfter = Money.newInstance();
    }

    public static class Builder {
        private Transaction instance;

        Builder(TransactionType type, Methods method) {
            this.instance = null;
            this.instance = new Transaction();
            this.instance.type = type;
            this.instance.method = method;
            this.instance.time = DateTimeUtils.currentTimeMillis();
        }

        public void setup(User user) {
            this.instance.moneyBefore = user.getMoney().getCopy();
        }

        public void setDescription(String desc) {
            this.instance.description = desc;
        }

        public void updateDescription(String desc) {
            if (this.instance.description == null) {
                this.instance.description = desc;
            } else {
                this.instance.description += StringUtils.SPACE + desc;
            }
        }

        public Transaction build(User user) {
            this.instance.moneyAfter = user.getMoney().getCopy();
            if (this.instance.moneyBefore == null || this.instance.moneyAfter == null) {
                throw new IllegalArgumentException("Не заполнены параметры транзакции");
            }
            return this.instance;
        }
    }
}
