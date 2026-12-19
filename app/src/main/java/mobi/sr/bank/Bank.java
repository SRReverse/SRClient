package mobi.sr.bank;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;

/* JADX INFO: loaded from: classes2.dex */
public class Bank implements ProtoConvertor<mobi.sr.common.proto.compiled.Bank.BankProto> {
    private List<ExchangeItem> exchaneItems;
    private List<BankItem> items;

    public Bank() {
        this.items = null;
        this.exchaneItems = null;
        this.items = new LinkedList();
        this.exchaneItems = new LinkedList();
    }

    public static Bank valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            mobi.sr.common.proto.compiled.Bank.BankProto proto = mobi.sr.common.proto.compiled.Bank.BankProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        } catch (GameException e2) {
            e2.printStackTrace();
            return null;
        }
    }

    public static Bank newInstance(mobi.sr.common.proto.compiled.Bank.BankProto proto) throws GameException {
        Bank instance = new Bank();
        instance.fromProto(proto);
        return instance;
    }

    public List<BankItem> getItems() {
        return this.items;
    }

    public List<ExchangeItem> getExchaneItems() {
        return this.exchaneItems;
    }

    public void setItems(List<BankItem> items) {
        this.items = items;
    }

    public void setExchaneItems(List<ExchangeItem> exchaneItems) {
        this.exchaneItems = exchaneItems;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Bank.BankProto proto) {
        reset();
        List<mobi.sr.common.proto.compiled.Bank.BankItemProto> list = proto.getItemsList();
        for (mobi.sr.common.proto.compiled.Bank.BankItemProto item : list) {
            this.items.add(BankItem.newInstance(item));
        }
        Collections.sort(this.items, new Comparator<BankItem>() { // from class: mobi.sr.bank.Bank.1
            @Override // java.util.Comparator
            public int compare(BankItem o1, BankItem o2) {
                if (o1.getGold() > o2.getGold()) {
                    return -1;
                }
                return o1.getGold() < o2.getGold() ? 1 : 0;
            }
        });
        List<mobi.sr.common.proto.compiled.Bank.ExchangeItemProto> exchangeList = proto.getExchangeItemsList();
        for (mobi.sr.common.proto.compiled.Bank.ExchangeItemProto exchangeItemProto : exchangeList) {
            this.exchaneItems.add(ExchangeItem.newInstance(exchangeItemProto));
        }
        Collections.sort(this.exchaneItems, new Comparator<ExchangeItem>() { // from class: mobi.sr.bank.Bank.2
            @Override // java.util.Comparator
            public int compare(ExchangeItem o1, ExchangeItem o2) {
                if (o1.getOrder() > o2.getOrder()) {
                    return 1;
                }
                return o1.getOrder() < o2.getOrder() ? -1 : 0;
            }
        });
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Bank.BankProto toProto() {
        mobi.sr.common.proto.compiled.Bank.BankProto.Builder builder = mobi.sr.common.proto.compiled.Bank.BankProto.newBuilder();
        for (BankItem item : this.items) {
            builder.addItems(item.toProto());
        }
        for (ExchangeItem item2 : this.exchaneItems) {
            builder.addExchangeItems(item2.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.items.clear();
        this.exchaneItems.clear();
    }
}
