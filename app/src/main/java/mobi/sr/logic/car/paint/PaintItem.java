package mobi.sr.logic.car.paint;

import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.proto.ProtoConvertor;

/* JADX INFO: loaded from: classes3.dex */
public class PaintItem implements ProtoConvertor<mobi.sr.common.proto.compiled.Paint.PaintItemProto> {
    private int baseCarId;
    private long id;
    private String name;
    private Paint paint;
    private boolean shared;

    public static PaintItem valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            mobi.sr.common.proto.compiled.Paint.PaintItemProto proto = mobi.sr.common.proto.compiled.Paint.PaintItemProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static PaintItem newInstance(mobi.sr.common.proto.compiled.Paint.PaintItemProto proto) {
        PaintItem instance = new PaintItem();
        instance.fromProto(proto);
        return instance;
    }

    public PaintItem(long id, int baseCarId, Paint paint) {
        this.id = 0L;
        this.name = null;
        this.baseCarId = 0;
        this.shared = false;
        this.id = id;
        this.baseCarId = baseCarId;
        this.paint = paint;
    }

    private PaintItem() {
        this.id = 0L;
        this.name = null;
        this.baseCarId = 0;
        this.shared = false;
    }

    public long getId() {
        return this.id;
    }

    public int getBaseCarId() {
        return this.baseCarId;
    }

    public Paint getPaint() {
        return this.paint;
    }

    public void setPaint(Paint paint) {
        this.paint = paint;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isShared() {
        return this.shared;
    }

    public void setShared(boolean shared) {
        this.shared = shared;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Paint.PaintItemProto proto) {
        reset();
        this.id = proto.getId();
        if (proto.hasName()) {
            this.name = proto.getName();
        }
        this.baseCarId = proto.getBaseCarId();
        this.paint = Paint.newInstance(proto.getPaint());
        this.shared = proto.getShared();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Paint.PaintItemProto toProto() {
        mobi.sr.common.proto.compiled.Paint.PaintItemProto.Builder builder = mobi.sr.common.proto.compiled.Paint.PaintItemProto.newBuilder();
        builder.setId(this.id);
        builder.setBaseCarId(this.baseCarId);
        builder.setPaint(this.paint.toProto());
        if (this.name != null) {
            builder.setName(this.name);
        }
        builder.setShared(this.shared);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.shared = false;
    }
}
