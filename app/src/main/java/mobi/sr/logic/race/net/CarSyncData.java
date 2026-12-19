package mobi.sr.logic.race.net;

import com.google.protobuf.InvalidProtocolBufferException;

/* JADX INFO: loaded from: classes3.dex */
public class CarSyncData {
    private boolean accelerate;
    private float acceleration;
    private boolean brake;
    private boolean broken;
    private boolean clutch;
    private float engineTemperature;
    private float frontWheelTemperature;
    private int gear;
    private float position;
    private float rearWheelTemperature;
    private float speed;
    private long time;

    public static CarSyncData valueOf(byte[] data) throws InvalidProtocolBufferException {
        CarSyncData syncData = new CarSyncData();
        return syncData;
    }

    public boolean isAccelerate() {
        return this.accelerate;
    }

    public CarSyncData setAccelerate(boolean accelerate) {
        this.accelerate = accelerate;
        return this;
    }

    public boolean isBrake() {
        return this.brake;
    }

    public CarSyncData setBrake(boolean brake) {
        this.brake = brake;
        return this;
    }

    public boolean isClutch() {
        return this.clutch;
    }

    public CarSyncData setClutch(boolean clutch) {
        this.clutch = clutch;
        return this;
    }

    public boolean isBroken() {
        return this.broken;
    }

    public CarSyncData setBroken(boolean broken) {
        this.broken = broken;
        return this;
    }

    public int getGear() {
        return this.gear;
    }

    public CarSyncData setGear(int gear) {
        this.gear = gear;
        return this;
    }

    public float getPosition() {
        return this.position;
    }

    public CarSyncData setPosition(float position) {
        this.position = position;
        return this;
    }

    public float getSpeed() {
        return this.speed;
    }

    public CarSyncData setSpeed(float speed) {
        this.speed = speed;
        return this;
    }

    public float getAcceleration() {
        return this.acceleration;
    }

    public CarSyncData setAcceleration(float acceleration) {
        this.acceleration = acceleration;
        return this;
    }

    public long getTime() {
        return this.time;
    }

    public CarSyncData setTime(long time) {
        this.time = time;
        return this;
    }

    public float getFrontWheelTemperature() {
        return this.frontWheelTemperature;
    }

    public CarSyncData setFrontWheelTemperature(float frontWheelTemperature) {
        this.frontWheelTemperature = frontWheelTemperature;
        return this;
    }

    public float getRearWheelTemperature() {
        return this.rearWheelTemperature;
    }

    public CarSyncData setRearWheelTemperature(float rearWheelTemperature) {
        this.rearWheelTemperature = rearWheelTemperature;
        return this;
    }

    public float getEngineTemperature() {
        return this.engineTemperature;
    }

    public CarSyncData setEngineTemperature(float engineTemperature) {
        this.engineTemperature = engineTemperature;
        return this;
    }

    public String toString() {
        return "CarSyncData{accelerate=" + this.accelerate + ", brake=" + this.brake + ", clutch=" + this.clutch + ", broken=" + this.broken + ", gear=" + this.gear + ", position=" + this.position + ", speed=" + this.speed + ", acceleration=" + this.acceleration + ", time=" + this.time + ", frontWheelTemperature=" + this.frontWheelTemperature + ", rearWheelTemperature=" + this.rearWheelTemperature + ", engineTemperature=" + this.engineTemperature + '}';
    }
}
