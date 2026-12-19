package mobi.sr.game.car.physics;

import com.badlogic.gdx.math.Vector2;
import mobi.sr.lobby.Endpoint;
import mobi.sr.logic.car.CarConfig;

/* JADX INFO: loaded from: classes3.dex */
public class CarParams {
    private int baseId;
    private long carId;
    private CarConfig config;
    private Endpoint endpoint;
    private Vector2 position;
    private long raceId;
    private byte[] sig;
    private boolean useCamera;

    public long getCarId() {
        return this.carId;
    }

    public CarParams setCarId(long carId) {
        this.carId = carId;
        return this;
    }

    public int getBaseId() {
        return this.baseId;
    }

    public CarParams setBaseId(int baseId) {
        this.baseId = baseId;
        return this;
    }

    public byte[] getSig() {
        return this.sig;
    }

    public CarParams setSig(byte[] sig) {
        this.sig = sig;
        return this;
    }

    public CarConfig getConfig() {
        return this.config;
    }

    public CarParams setConfig(CarConfig config) {
        this.config = config;
        return this;
    }

    public Vector2 getPosition() {
        return this.position;
    }

    public CarParams setPosition(Vector2 position) {
        this.position = position;
        return this;
    }

    public boolean isUseCamera() {
        return this.useCamera;
    }

    public CarParams setUseCamera(boolean useCamera) {
        this.useCamera = useCamera;
        return this;
    }

    public Endpoint getEndpoint() {
        return this.endpoint;
    }

    public CarParams setRaceId(long raceId) {
        this.raceId = raceId;
        return this;
    }

    public long getRaceId() {
        return this.raceId;
    }

    public CarParams setEndpoint(Endpoint endpoint) {
        this.endpoint = endpoint;
        return this;
    }

    public String toString() {
        return "CarParams{carId=" + this.carId + ", baseId=" + this.baseId + ", position=" + this.position + ", useCamera=" + this.useCamera + ", endpoint=" + this.endpoint + ", raceId=" + this.raceId + '}';
    }
}
