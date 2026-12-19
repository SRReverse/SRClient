package mobi.sr.game.car.physics.part;

import com.badlogic.gdx.math.Vector2;
import mobi.sr.common.enums.TrackType;
import mobi.sr.game.car.effects.WheelEffects;

/* JADX INFO: loaded from: classes3.dex */
public interface IWheel extends ICarPart {

    public enum WheelSide {
        REAR,
        FRONT
    }

    void applyAngularVelocity(float f);

    void applyBreakingForce(float f);

    void applyTorque(float f);

    void burnOutMode(boolean z);

    float getAngularVelocity();

    float getBlurAlpha();

    float getBrakeForce();

    float getDiskAlpha();

    int getDiskRadius();

    float getDiskSize();

    WheelEffects getEffects();

    float getFriction();

    Vector2 getLinearVelocity();

    float getMass();

    float getRazval();

    float getRimSize();

    float getRotation();

    float getSmokeAlpha();

    int getSmokeColor();

    ISuspension getSuspension();

    float getTemperature();

    float getTiresHeight();

    float getTotalWheelRadius();

    TrackType getTrackType();

    WheelSide getWheelSide();

    void handBrake(boolean z);

    boolean hasBody();

    boolean isBroken();

    boolean isBurnOut();

    boolean isEsp();

    boolean isOnGround();

    boolean isOnRollers();

    boolean isRotating();

    boolean isSliping();

    boolean isTires();

    boolean isTiresDestroyed();

    boolean isTorque();

    void setBurnOutTorqueLock(boolean z);

    void setDestroyLocked(boolean z);

    void setSuspension(ISuspension iSuspension);

    void setTemperature(float f);

    void setTemperatureLocked(boolean z);

    void updateBrakeForces();
}
