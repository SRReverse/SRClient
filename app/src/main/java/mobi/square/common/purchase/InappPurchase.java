package mobi.square.common.purchase;

import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Purchase;

/* JADX INFO: loaded from: classes2.dex */
public class InappPurchase implements ProtoConvertor<Purchase.PurchaseProto> {
    private String orderId;
    private String packageName;
    private String productId;
    private int purchaseState;
    private long purchaseTime;
    private String purchaseToken;

    private InappPurchase() {
        this.orderId = null;
        this.packageName = null;
        this.productId = null;
        this.purchaseTime = -1L;
        this.purchaseState = -1;
        this.purchaseToken = null;
    }

    public static InappPurchase valueOf(byte[] data) throws GameException {
        if (data == null) {
            return null;
        }
        try {
            Purchase.PurchaseProto proto = Purchase.PurchaseProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static InappPurchase newInstance(Purchase.PurchaseProto proto) throws GameException {
        InappPurchase instance = new InappPurchase();
        instance.fromProto(proto);
        return instance;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Purchase.PurchaseProto proto) {
        this.orderId = proto.getOrderId();
        this.packageName = proto.getPackageName();
        this.productId = proto.getProductId();
        this.purchaseTime = proto.getPurchaseTime();
        this.purchaseState = proto.getPurchaseState();
        this.purchaseToken = proto.getPurchaseToken();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Purchase.PurchaseProto toProto() {
        if (this.productId == null || this.purchaseToken == null) {
            throw new IllegalStateException("productID and productToken cannot be null");
        }
        Purchase.PurchaseProto.Builder builder = Purchase.PurchaseProto.newBuilder();
        if (this.orderId != null) {
            builder.setOrderId(this.orderId);
        }
        if (this.packageName != null) {
            builder.setPackageName(this.packageName);
        }
        builder.setProductId(this.productId);
        if (this.purchaseTime != -1) {
            builder.setPurchaseTime(this.purchaseTime);
        }
        if (this.purchaseState != -1) {
            builder.setPurchaseState(this.purchaseState);
        }
        builder.setPurchaseToken(this.purchaseToken);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.orderId = null;
        this.packageName = null;
        this.productId = null;
        this.purchaseTime = 0L;
        this.purchaseState = -1;
        this.purchaseToken = null;
    }

    public String getOrderId() {
        return this.orderId;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public void updateOrderIdAsPromo() {
        this.orderId = "PROMO-" + this.purchaseTime;
    }

    public String getPackageName() {
        return this.packageName;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public String getProductId() {
        return this.productId;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setProductId(String productId) {
        this.productId = productId;
    }

    public long getPurchaseTime() {
        return this.purchaseTime;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setPurchaseTime(long purchaseTime) {
        this.purchaseTime = purchaseTime;
    }

    public int getPurchaseState() {
        return this.purchaseState;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setPurchaseState(int purchaseState) {
        this.purchaseState = purchaseState;
    }

    public String getPurchaseToken() {
        return this.purchaseToken;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setPurchaseToken(String purchaseToken) {
        this.purchaseToken = purchaseToken;
    }

    public static class Builder {
        private String orderId = null;
        private String packageName = null;
        private String productId = null;
        private long purchaseTime = -1;
        private int purchaseState = -1;
        private String purchaseToken = null;

        public Builder setOrderId(String orderId) {
            this.orderId = orderId;
            return this;
        }

        public Builder setPackageName(String packageName) {
            this.packageName = packageName;
            return this;
        }

        public Builder setProductId(String productId) {
            this.productId = productId;
            return this;
        }

        public Builder setPurchaseTime(long purchaseTime) {
            this.purchaseTime = purchaseTime;
            return this;
        }

        public Builder setPurchaseState(int purchaseState) {
            this.purchaseState = purchaseState;
            return this;
        }

        public Builder setPurchaseToken(String purchaseToken) {
            this.purchaseToken = purchaseToken;
            return this;
        }

        public InappPurchase build() {
            if (this.orderId == null) {
                throwException("orderId not set");
            }
            if (this.packageName == null) {
                throwException("packageName not set");
            }
            if (this.productId == null) {
                throwException("productId not set");
            }
            if (this.purchaseTime == -1) {
                throwException("purchaseTime not set");
            }
            if (this.purchaseState == -1) {
                throwException("purchaseState not set");
            }
            if (this.purchaseToken == null) {
                throwException("purchaseToken not set");
            }
            InappPurchase purchase = new InappPurchase();
            purchase.setOrderId(this.orderId);
            purchase.setPackageName(this.packageName);
            purchase.setProductId(this.productId);
            purchase.setPurchaseTime(this.purchaseTime);
            purchase.setPurchaseState(this.purchaseState);
            purchase.setPurchaseToken(this.purchaseToken);
            return purchase;
        }

        private void throwException(String message) {
            throw new IllegalStateException(message);
        }
    }
}
