package mobi.sr.logic.money;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.LinkedList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;

/* JADX INFO: loaded from: classes3.dex */
public class Wallet implements ProtoConvertor<mobi.sr.common.proto.compiled.Money.WalletProto> {
    private List<Transaction> bankLog;
    private List<Transaction> commonLog;
    private long id;

    public static Wallet valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            mobi.sr.common.proto.compiled.Money.WalletProto proto = mobi.sr.common.proto.compiled.Money.WalletProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Wallet newInstance(mobi.sr.common.proto.compiled.Money.WalletProto proto) {
        Wallet instance = new Wallet();
        instance.fromProto(proto);
        return instance;
    }

    private Wallet() {
        this.id = 0L;
        this.commonLog = new LinkedList();
        this.bankLog = new LinkedList();
    }

    public Wallet(long id) {
        this();
        this.id = id;
    }

    public long getId() {
        return this.id;
    }

    public List<Transaction> getCommonLog() {
        return this.commonLog;
    }

    public List<Transaction> getBankLog() {
        return this.bankLog;
    }

    public void addTransaction(Transaction transaction) {
        this.commonLog.add(transaction);
        if (transaction.getType() == TransactionType.BANK) {
            this.bankLog.add(transaction);
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Money.WalletProto proto) {
        reset();
        this.id = proto.getId();
        List<mobi.sr.common.proto.compiled.Money.TransactionProto> clist = proto.getCommonLogList();
        for (mobi.sr.common.proto.compiled.Money.TransactionProto transactionProto : clist) {
            this.commonLog.add(Transaction.newInstance(transactionProto));
        }
        List<mobi.sr.common.proto.compiled.Money.TransactionProto> blist = proto.getBankLogList();
        for (mobi.sr.common.proto.compiled.Money.TransactionProto transactionProto2 : blist) {
            this.bankLog.add(Transaction.newInstance(transactionProto2));
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Money.WalletProto toProto() {
        mobi.sr.common.proto.compiled.Money.WalletProto.Builder builder = mobi.sr.common.proto.compiled.Money.WalletProto.newBuilder();
        builder.setId(this.id);
        for (Transaction transaction : this.commonLog) {
            builder.addCommonLog(transaction.toProto());
        }
        for (Transaction transaction2 : this.bankLog) {
            builder.addBankLog(transaction2.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.commonLog.clear();
        this.bankLog.clear();
    }
}
