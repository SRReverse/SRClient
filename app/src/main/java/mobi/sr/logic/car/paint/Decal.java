package mobi.sr.logic.car.paint;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.logic.car.base.BaseColor;
import mobi.sr.logic.car.base.BaseDecal;
import mobi.sr.logic.database.ColorDatabase;
import mobi.sr.logic.database.DecalDatabase;

/* JADX INFO: loaded from: classes3.dex */
public class Decal implements ProtoConvertor<mobi.sr.common.proto.compiled.Paint.DecalProto> {
    private int baseId;
    private int id;
    private int colorId = -1;
    private float scale = 1.0f;
    private float x = 0.0f;
    private float y = 0.0f;
    private float rotation = 0.0f;
    private boolean isUserDecal = false;
    private String fileName = null;
    private BaseDecal baseDecal = null;

    public static Decal newInstance(mobi.sr.common.proto.compiled.Paint.DecalProto proto) {
        Decal decal = new Decal(-1, -1);
        decal.fromProto(proto);
        return decal;
    }

    public Decal(int id, int baseId) {
        this.id = 0;
        this.baseId = -1;
        this.id = id;
        this.baseId = baseId;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBaseId() {
        return this.baseId;
    }

    public int getColorId() {
        return this.colorId;
    }

    public void setColorId(int colorId) {
        this.colorId = colorId;
    }

    public BaseColor getColor() {
        BaseColor result = ColorDatabase.get(getColorId());
        if (result == null) {
            return ColorDatabase.get(-1);
        }
        return result;
    }

    public float getX() {
        return this.x;
    }

    public void setX(float x) {
        this.x = x;
    }

    public float getY() {
        return this.y;
    }

    public void setY(float y) {
        this.y = y;
    }

    public float getScale() {
        return this.scale;
    }

    public void setScale(float scale) {
        this.scale = scale;
    }

    public float getRotation() {
        return this.rotation;
    }

    public void setRotation(float rotation) {
        this.rotation = rotation;
    }

    public boolean isUserDecal() {
        return this.isUserDecal;
    }

    public void setUserDecal(boolean userDecal) {
        this.isUserDecal = userDecal;
    }

    public String getFileName() {
        return this.fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public BaseDecal getBase() {
        if (this.baseDecal == null) {
            this.baseDecal = DecalDatabase.get(getBaseId());
        }
        return this.baseDecal;
    }

    public void setBase(BaseDecal baseDecal) {
        this.baseDecal = baseDecal;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Paint.DecalProto proto) {
        reset();
        this.id = proto.getId();
        this.baseId = proto.getBaseId();
        this.colorId = proto.getColor();
        this.scale = proto.getScale();
        this.x = proto.getX();
        this.y = proto.getY();
        this.rotation = proto.getRotation();
        if (proto.hasUserDecal()) {
            this.isUserDecal = proto.getUserDecal();
        }
        if (proto.hasFileName()) {
            this.fileName = proto.getFileName();
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Paint.DecalProto toProto() {
        mobi.sr.common.proto.compiled.Paint.DecalProto.Builder builder = mobi.sr.common.proto.compiled.Paint.DecalProto.newBuilder();
        builder.setId(this.id);
        builder.setBaseId(this.baseId);
        builder.setColor(this.colorId);
        builder.setScale(this.scale);
        builder.setX(this.x);
        builder.setY(this.y);
        builder.setRotation(this.rotation);
        builder.setUserDecal(this.isUserDecal);
        if (this.fileName != null) {
            builder.setFileName(this.fileName);
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.isUserDecal = false;
        this.fileName = null;
        this.baseId = -1;
    }
}
