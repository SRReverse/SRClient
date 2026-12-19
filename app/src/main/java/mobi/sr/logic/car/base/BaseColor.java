package mobi.sr.logic.car.base;

import java.util.LinkedList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class BaseColor implements ProtoConvertor<Base.BaseColorProto> {
    private int baseId;
    private Money price;
    private ColorType type = ColorType.COLOR;
    private int shopIndex = 0;
    private List<ColorItem> colors = new LinkedList();

    public enum ColorType {
        COLOR,
        TINT
    }

    public BaseColor(int baseId) {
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

    public Money getPrice() {
        return this.price;
    }

    public void setPrice(Money price) {
        this.price = price;
    }

    public List<ColorItem> getColors() {
        return this.colors;
    }

    public void setColors(List<ColorItem> colors) {
        this.colors = colors;
    }

    public ColorType getType() {
        return this.type;
    }

    public void setType(ColorType type) {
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
    public void fromProto(Base.BaseColorProto proto) {
        reset();
        this.baseId = proto.getBaseId();
        this.price.fromProto(proto.getPrice());
        List<Base.BaseColorProto.ColorItemProto> list = proto.getColorsList();
        for (Base.BaseColorProto.ColorItemProto itemProto : list) {
            this.colors.add(ColorItem.newInstance(itemProto));
        }
        this.type = ColorType.valueOf(proto.getType().toString());
        this.shopIndex = proto.getShopIndex();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseColorProto toProto() {
        Base.BaseColorProto.Builder builder = Base.BaseColorProto.newBuilder();
        builder.setBaseId(this.baseId);
        builder.setPrice(this.price.toProto());
        for (ColorItem color : this.colors) {
            builder.addColors(color.toProto());
        }
        builder.setType(Base.BaseColorProto.ColorType.valueOf(this.type.toString()));
        builder.setShopIndex(this.shopIndex);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.colors.clear();
    }

    public static class ColorItem implements ProtoConvertor<Base.BaseColorProto.ColorItemProto> {
        private int color;
        private float delta;

        private ColorItem() {
        }

        public static ColorItem newInstance(int color, float delta) {
            ColorItem instance = new ColorItem();
            instance.color = color;
            instance.delta = delta;
            return instance;
        }

        public static ColorItem newInstance(Base.BaseColorProto.ColorItemProto proto) {
            ColorItem instance = new ColorItem();
            instance.fromProto(proto);
            return instance;
        }

        public int getColor() {
            return this.color;
        }

        public void setColor(int color) {
            this.color = color;
        }

        public float getDelta() {
            return this.delta;
        }

        public void setDelta(float delta) {
            this.delta = delta;
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public void fromProto(Base.BaseColorProto.ColorItemProto proto) {
            reset();
            this.color = proto.getColor();
            this.delta = proto.getDelta();
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public Base.BaseColorProto.ColorItemProto toProto() {
            Base.BaseColorProto.ColorItemProto.Builder builder = Base.BaseColorProto.ColorItemProto.newBuilder();
            builder.setColor(this.color);
            builder.setDelta(this.delta);
            return builder.build();
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public void reset() {
        }
    }
}
