package mobi.sr.game.car.physics.data;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.race.behavior.Behavior;

/* JADX INFO: loaded from: classes3.dex */
public class WorldCarControl implements ProtoConvertor<CarDataContainer.CarControlProto> {
    private Behavior behavior;
    private long carId;
    private CarConfig config;
    private boolean force;
    private Array<Vector2> points;
    private Vector2 position;
    private float value;
    private CarDataContainer.CarControlProto.CarControlType type = CarDataContainer.CarControlProto.CarControlType.START_ENGINE;

    public static WorldCarControl newInstance(CarDataContainer.CarControlProto proto) {
        WorldCarControl instance = new WorldCarControl();
        instance.fromProto(proto);
        return instance;
    }

    public static WorldCarControl of(CarDataContainer.CarControlProto.CarControlType type) {
        return new WorldCarControl().setType(type);
    }

    public long getCarId() {
        return this.carId;
    }

    public WorldCarControl setCarId(long carId) {
        this.carId = carId;
        return this;
    }

    public CarDataContainer.CarControlProto.CarControlType getType() {
        return this.type;
    }

    public WorldCarControl setType(CarDataContainer.CarControlProto.CarControlType type) {
        this.type = type;
        return this;
    }

    public float getValue() {
        return this.value;
    }

    public boolean isValue() {
        return this.value > 0.0f;
    }

    public WorldCarControl setValue(float value) {
        this.value = value;
        return this;
    }

    public WorldCarControl setValue(boolean value) {
        this.value = value ? 1.0f : 0.0f;
        return this;
    }

    public WorldCarControl setValue(Enum<?> value) {
        this.value = value.ordinal();
        return this;
    }

    public Vector2 getPosition() {
        return this.position;
    }

    public WorldCarControl setPosition(Vector2 position) {
        this.position = position;
        return this;
    }

    public Array<Vector2> getPoints() {
        return this.points;
    }

    public WorldCarControl setPoints(Array<Vector2> points) {
        this.points = points;
        return this;
    }

    public boolean isForce() {
        return this.force;
    }

    public WorldCarControl setForce(boolean force) {
        this.force = force;
        return this;
    }

    public CarConfig getConfig() {
        return this.config;
    }

    public WorldCarControl setConfig(CarConfig config) {
        this.config = config;
        return this;
    }

    public Behavior getBehavior() {
        return this.behavior;
    }

    public WorldCarControl setBehavior(Behavior behavior) {
        this.behavior = behavior;
        return this;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(CarDataContainer.CarControlProto proto) {
        this.carId = proto.getCarId();
        this.type = proto.getType();
        this.value = proto.getValue();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public CarDataContainer.CarControlProto toProto() {
        return CarDataContainer.CarControlProto.newBuilder().setCarId(this.carId).setType(this.type).setValue(this.value).build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }
}
