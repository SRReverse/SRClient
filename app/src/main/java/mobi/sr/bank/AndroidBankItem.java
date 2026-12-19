package mobi.sr.bank;

import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;

/* JADX INFO: loaded from: classes2.dex */
public class AndroidBankItem implements ProtoConvertor<mobi.sr.common.proto.compiled.Bank.AndroidBankItemProto> {
    private String itemId;
    private String price;

    public AndroidBankItem(String itemId, String price) {
        this.itemId = null;
        this.price = null;
        this.itemId = itemId;
        this.price = price;
    }

    public AndroidBankItem() {
        this.itemId = null;
        this.price = null;
    }

    public static AndroidBankItem valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            mobi.sr.common.proto.compiled.Bank.AndroidBankItemProto proto = mobi.sr.common.proto.compiled.Bank.AndroidBankItemProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        } catch (GameException e2) {
            e2.printStackTrace();
            return null;
        }
    }

    public static AndroidBankItem newInstance(mobi.sr.common.proto.compiled.Bank.AndroidBankItemProto proto) throws GameException {
        AndroidBankItem instance = new AndroidBankItem();
        instance.fromProto(proto);
        return instance;
    }

    public String getItemId() {
        return this.itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getPrice() {
        return this.price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Bank.AndroidBankItemProto proto) {
        reset();
        this.itemId = proto.getItemId();
        this.price = proto.getPrice();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Bank.AndroidBankItemProto toProto() {
        mobi.sr.common.proto.compiled.Bank.AndroidBankItemProto.Builder builder = mobi.sr.common.proto.compiled.Bank.AndroidBankItemProto.newBuilder();
        builder.setItemId(this.itemId);
        builder.setPrice(this.price);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.itemId = null;
        this.price = null;
    }
}
