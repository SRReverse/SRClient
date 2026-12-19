package mobi.sr.game.car.physics.part;

import com.badlogic.gdx.math.Vector2;
import mobi.sr.common.enums.BrakeType;
import mobi.sr.common.enums.SupportAlign;
import mobi.sr.logic.car.CarConfig;

/* JADX INFO: loaded from: classes3.dex */
public interface IBrake extends ICarPart {
    float brake(float f);

    void calculate(CarConfig carConfig, boolean z);

    void createJoint(IWheel iWheel);

    float getBrakeCoefficient();

    float getBrakeRadius();

    BrakeType getBrakeType();

    float getCoolingRatio();

    float getHeatingRatio();

    float getRotation();

    SupportAlign getSupportAlign();

    Vector2 getSupportPosition();

    float getSupportRotation();

    float getSupportWidth();

    float getTemperature();

    float getTemperaturePorog();

    boolean isBraking();

    boolean isHandBrake();

    void setHandBrake(boolean z);
}
