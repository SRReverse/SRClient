package mobi.sr.logic.car.base;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class BaseDecal implements ProtoConvertor<Base.BaseDecalProto> {
    private int baseId;
    private Money price;
    private boolean isPainted = false;
    private boolean isScaling = false;
    private boolean isMirror = false;
    private String image = null;
    private String icon = null;
    private float maxScale = 0.0f;
    private float minScale = 0.0f;
    private int type = 0;
    private int shopIndex = 0;

    public BaseDecal(int baseId) {
        this.baseId = 0;
        this.price = null;
        this.baseId = baseId;
        this.price = Money.newInstance();
    }

    public int getBaseId() {
        return this.baseId;
    }

    public void setBaseId(int baseId) {
        this.baseId = baseId;
    }

    public boolean isPainted() {
        return this.isPainted;
    }

    public void setPainted(boolean isPainted) {
        this.isPainted = isPainted;
    }

    public boolean isScaling() {
        return this.isScaling;
    }

    public void setScaling(boolean isScaling) {
        this.isScaling = isScaling;
    }

    public boolean isMirror() {
        return this.isMirror;
    }

    public void setMirror(boolean isMirror) {
        this.isMirror = isMirror;
    }

    public Money getPrice() {
        return this.price;
    }

    public void setPrice(Money price) {
        this.price = price;
    }

    public String getImage() {
        return this.image;
    }

    public void setImage(String image) {
        this.image = image.intern();
    }

    public String getIcon() {
        return this.icon;
    }

    public void setIcon(String icon) {
        this.icon = icon.intern();
    }

    public float getMaxScale() {
        return this.maxScale;
    }

    public void setMaxScale(float maxScale) {
        this.maxScale = maxScale;
    }

    public float getMinScale() {
        return this.minScale;
    }

    public void setMinScale(float minScale) {
        this.minScale = minScale;
    }

    public String getName() {
        return "DECAL_" + getBaseId();
    }

    public int getType() {
        return this.type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getShopIndex() {
        return this.shopIndex;
    }

    public void setShopIndex(int shopIndex) {
        this.shopIndex = shopIndex;
    }

    public boolean isSels() {
        return getShopIndex() > 0;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseDecalProto proto) {
        reset();
        this.baseId = proto.getBaseId();
        this.isPainted = proto.getIsPainted();
        this.isScaling = proto.getIsScaling();
        this.price.fromProto(proto.getPrice());
        this.image = proto.getImage().intern();
        this.icon = proto.getIcon().intern();
        this.minScale = proto.getMinScale();
        this.maxScale = proto.getMaxScale();
        this.shopIndex = proto.getShopIndex();
        this.isMirror = proto.getIsMirror();
        this.type = proto.getType();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseDecalProto toProto() {
        Base.BaseDecalProto.Builder builder = Base.BaseDecalProto.newBuilder();
        builder.setBaseId(this.baseId);
        builder.setIsPainted(this.isPainted);
        builder.setIsScaling(this.isScaling);
        builder.setPrice(this.price.toProto());
        builder.setImage(this.image);
        builder.setIcon(this.icon);
        builder.setMinScale(this.minScale);
        builder.setMaxScale(this.maxScale);
        builder.setShopIndex(this.shopIndex);
        builder.setIsMirror(this.isMirror);
        builder.setType(this.type);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.price = Money.newInstance();
    }
}
