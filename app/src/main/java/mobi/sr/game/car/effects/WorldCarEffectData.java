package mobi.sr.game.car.effects;

import com.badlogic.gdx.math.Vector2;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.CarDataContainer;

/* JADX INFO: loaded from: classes3.dex */
public class WorldCarEffectData implements ProtoConvertor<CarDataContainer.CarEffectDataProto>, CarEffectData {
    public float density;
    public boolean isTop;
    public float rotation;
    public float size;
    public int smokeColor;
    public float temperature;
    public float time;
    public float timeLife;
    public CarDataContainer.CarEffectDataProto.CarEffectType type = CarDataContainer.CarEffectDataProto.CarEffectType.NONE;
    public Vector2 position = Vector2.Zero.cpy();

    public static WorldCarEffectData newInstance(CarDataContainer.CarEffectDataProto proto) {
        WorldCarEffectData instance = new WorldCarEffectData();
        instance.fromProto(proto);
        return instance;
    }

    @Override // mobi.sr.game.car.effects.CarEffectData
    public float getRotation() {
        return this.rotation;
    }

    @Override // mobi.sr.game.car.effects.CarEffectData
    public float getDensity() {
        return this.density;
    }

    @Override // mobi.sr.game.car.effects.CarEffectData
    public float getSize() {
        return this.size;
    }

    @Override // mobi.sr.game.car.effects.CarEffectData
    public Vector2 getPosition() {
        return this.position;
    }

    @Override // mobi.sr.game.car.effects.CarEffectData
    public float getTime() {
        return this.time;
    }

    @Override // mobi.sr.game.car.effects.CarEffectData
    public float getTimeLife() {
        return this.timeLife;
    }

    @Override // mobi.sr.game.car.effects.CarEffectData
    public float getTemperature() {
        return this.temperature;
    }

    @Override // mobi.sr.game.car.effects.CarEffectData
    public boolean isTop() {
        return this.isTop;
    }

    @Override // mobi.sr.game.car.effects.CarEffectData
    public int getSmokeColor() {
        return this.smokeColor;
    }

    @Override // mobi.sr.game.car.effects.CarEffectData
    public CarDataContainer.CarEffectDataProto.CarEffectType getType() {
        return this.type;
    }

    public WorldCarEffectData copy(WorldCarEffectData src) {
        this.type = src.type;
        this.rotation = src.rotation;
        this.density = src.density;
        this.size = src.size;
        this.position.set(src.position);
        this.time = src.time;
        this.timeLife = src.timeLife;
        this.temperature = src.temperature;
        this.isTop = src.isTop;
        this.smokeColor = src.smokeColor;
        return this;
    }

    public WorldCarEffectData copy() {
        return new WorldCarEffectData().copy(this);
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(CarDataContainer.CarEffectDataProto proto) {
        this.type = proto.getType();
        this.rotation = proto.getRotation();
        this.density = proto.getDenstity();
        this.size = proto.getSize();
        this.position.set(proto.getPositionX(), proto.getPositionY());
        this.time = proto.getTime();
        this.timeLife = proto.getTimeLife();
        this.temperature = proto.getTemerature();
        this.isTop = proto.getTop();
        this.smokeColor = proto.getSmokeColor();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public CarDataContainer.CarEffectDataProto toProto() {
        CarDataContainer.CarEffectDataProto.Builder builder = CarDataContainer.CarEffectDataProto.newBuilder();
        builder.setType(this.type).setRotation(this.rotation).setDenstity(this.density).setSize(this.size).setPositionX(this.position.x).setPositionY(this.position.y).setTime(this.time).setTimeLife(this.timeLife).setTemerature(this.temperature).setTop(this.isTop).setSmokeColor(this.smokeColor);
        if (this.rotation > 0.0f) {
            builder.setRotation(this.rotation);
        }
        if (this.density > 0.0f) {
            builder.setDenstity(this.density);
        }
        if (this.size > 0.0f) {
            builder.setSize(this.size);
        }
        if (this.position.x > 0.0f) {
            builder.setPositionX(this.position.x);
        }
        if (this.position.y > 0.0f) {
            builder.setPositionY(this.position.y);
        }
        if (this.time > 0.0f) {
            builder.setTime(this.time);
        }
        if (this.timeLife > 0.0f) {
            builder.setTimeLife(this.timeLife);
        }
        if (this.temperature > 0.0f) {
            builder.setTemerature(this.temperature);
        }
        if (this.isTop) {
            builder.setTop(true);
        }
        if (this.smokeColor > 0) {
            builder.setSmokeColor(this.smokeColor);
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }

    public String toString() {
        return "WorldCarEffectData{type=" + this.type + '}';
    }
}
