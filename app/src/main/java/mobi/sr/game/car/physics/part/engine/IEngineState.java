package mobi.sr.game.car.physics.part.engine;

/* JADX INFO: loaded from: classes3.dex */
public interface IEngineState {
    boolean isStarted();

    void setAccelerationForce(float f);

    void update(float f);
}
