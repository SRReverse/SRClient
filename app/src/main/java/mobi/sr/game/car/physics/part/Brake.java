package mobi.sr.game.car.physics.part;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.Joint;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.physics.box2d.joints.RevoluteJointDef;
import com.badlogic.gdx.physics.box2d.joints.WeldJointDef;
import mobi.sr.common.enums.BrakeType;
import mobi.sr.common.enums.SupportAlign;
import mobi.sr.game.car.physics.ICar;
import mobi.sr.game.world.WorldEvent;
import mobi.sr.logic.car.CarConfig;
import net.engio.mbassy.bus.MBassador;

/* JADX INFO: loaded from: classes3.dex */
public abstract class Brake extends ACarPart implements IBrake {
    private static final float heatingAngularVelocity = 20.0f;
    private Body body;
    private float brakeCoefficient;
    private float brakeRadius;
    private float brakeTraction;
    private BrakeType brakeType;
    private float coolingRatio;
    private float heatingRatio;
    private boolean isBraking;
    private boolean isHandBrake;
    private float saveBodyAngle;
    private Vector2 saveBodyPosition;
    private float saveSupportAngle;
    private Vector2 saveSupportPosition;
    private SupportAlign supportAlign;
    private Body supportBody;
    private Joint supportJoint;
    private float supportWidth;
    private float temperature;
    private float temperaturePorog;
    private IWheel wheel;
    private Joint wheelJoint;

    public Brake(World world, ICar parent, MBassador<WorldEvent> bus) {
        super(world, parent, bus);
        this.saveBodyPosition = new Vector2();
        this.saveSupportPosition = new Vector2();
        this.saveBodyAngle = 0.0f;
        this.saveSupportAngle = 0.0f;
        this.brakeRadius = 0.0f;
        this.temperaturePorog = 0.0f;
        this.heatingRatio = 0.0f;
        this.coolingRatio = 0.0f;
        this.supportWidth = 0.0f;
        this.brakeCoefficient = 1.0f;
        this.brakeTraction = 0.0f;
        this.supportAlign = SupportAlign.LEFT;
        this.brakeType = BrakeType.BARREL;
        this.body = null;
        this.supportBody = null;
        this.supportJoint = null;
        this.wheelJoint = null;
        this.isBraking = false;
        this.isHandBrake = false;
        this.temperature = 0.0f;
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void updatePhysics(CarConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("config не должен быть null");
        }
        destroy(getWorld());
        CircleShape shape = new CircleShape();
        shape.setRadius(getBrakeRadius());
        FixtureDef fixture = new FixtureDef();
        fixture.density = 0.001f;
        fixture.shape = shape;
        fixture.isSensor = true;
        fixture.filter.groupIndex = (short) -3;
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.bullet = false;
        this.body = getWorld().createBody(bodyDef);
        this.body.createFixture(fixture);
        shape.setRadius(getSupportWidth());
        bodyDef.fixedRotation = true;
        this.supportBody = getWorld().createBody(bodyDef);
        this.supportBody.createFixture(fixture);
        RevoluteJointDef joint = new RevoluteJointDef();
        joint.bodyA = this.supportBody;
        joint.bodyB = this.body;
        switch (getSupportAlign()) {
            case LEFT:
                joint.localAnchorA.set(getBrakeRadius() - (getSupportWidth() * 0.6f), 0.0f);
                break;
            case RIGHT:
                joint.localAnchorA.set((-getBrakeRadius()) + (getSupportWidth() * 0.6f), 0.0f);
                break;
        }
        this.supportJoint = getWorld().createJoint(joint);
        shape.dispose();
    }

    @Override // mobi.sr.game.car.physics.part.IBrake
    public void calculate(CarConfig config, boolean front) {
        this.brakeRadius = (front ? config.FRONT_BREAKE_SIZE : config.REAR_BREAKE_SIZE) * 0.001f * 0.5f;
        this.temperaturePorog = front ? config.FRONT_TEMPERATURE_POROG : config.REAR_TEMPERATURE_POROG;
        this.heatingRatio = front ? 1.0f / config.FRONT_HEATING : 1.0f / config.REAR_HEATING;
        this.coolingRatio = front ? 1.0f / config.FRONT_COOLING : 1.0f / config.REAR_COOLING;
        this.supportWidth = (front ? config.FRONT_SUPPORT_WIDTH : config.REAR_SUPPORT_WIDTH) * 0.001f * 1.3f;
        this.supportAlign = front ? config.FRONT_SUPPORT_ALIGN : config.REAR_SUPPORT_ALIGN;
        this.brakeTraction = (front ? config.BRAKE_TRACTION : 100.0f - config.BRAKE_TRACTION) * 0.01f;
        this.brakeCoefficient = (front ? config.FRONT_BRAKE_COEFFICIENT : config.REAR_BRAKE_COEFFICIENT) * this.brakeTraction;
        this.brakeType = front ? config.FRONT_BRAKE_TYPE : config.REAR_BRAKE_TYPE;
    }

    @Override // mobi.sr.game.car.physics.part.IBrake
    public void createJoint(IWheel wheel) {
        WeldJointDef wheelJointDef = new WeldJointDef();
        wheelJointDef.bodyA = ((Wheel) wheel).getBody();
        wheelJointDef.bodyB = this.body;
        this.wheelJoint = getWorld().createJoint(wheelJointDef);
        this.wheel = wheel;
        setReady(true);
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void savePosition() {
        if (this.body != null) {
            this.saveBodyPosition = new Vector2(this.body.getPosition());
            this.saveBodyAngle = this.body.getAngle();
        }
        if (this.supportBody != null) {
            this.saveSupportPosition = new Vector2(this.supportBody.getPosition());
            this.saveSupportAngle = this.supportBody.getAngle();
        }
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void restorePosition() {
        if (this.body != null) {
            this.body.setTransform(this.saveBodyPosition, this.saveBodyAngle);
        }
        if (this.supportBody != null) {
            this.supportBody.setTransform(this.saveSupportPosition, this.saveSupportAngle);
        }
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void update(float delta) {
        if (isReady() && getBrakeType() != BrakeType.BARREL) {
            if (isBraking() && Math.abs(this.body.getAngularVelocity()) >= 20.0f) {
                if (this.wheel != null && !this.wheel.isBurnOut()) {
                    this.temperature += getHeatingRatio() * delta * 0.5f;
                }
            } else {
                this.temperature -= getCoolingRatio() * delta;
            }
            this.temperature = MathUtils.clamp(this.temperature, 0.0f, getTemperaturePorog());
        }
    }

    public void destroy(World world) {
        if (this.wheelJoint != null) {
            world.destroyJoint(this.wheelJoint);
            this.wheelJoint = null;
        }
        if (this.supportJoint != null) {
            world.destroyJoint(this.supportJoint);
            this.supportJoint = null;
        }
        if (this.supportBody != null) {
            world.destroyBody(this.supportBody);
            this.supportBody = null;
        }
        if (this.body != null) {
            world.destroyBody(this.body);
            this.body = null;
        }
        setReady(false);
    }

    @Override // mobi.sr.game.car.physics.part.IBrake
    public float brake(float force) {
        if (force <= 0.0f) {
            this.isBraking = false;
            return 0.0f;
        }
        this.isBraking = true;
        return force;
    }

    @Override // mobi.sr.game.car.physics.part.IBrake
    public boolean isHandBrake() {
        return this.isHandBrake;
    }

    @Override // mobi.sr.game.car.physics.part.IBrake
    public void setHandBrake(boolean isHandBrake) {
        this.isHandBrake = isHandBrake;
    }

    @Override // mobi.sr.game.car.physics.part.IBrake
    public boolean isBraking() {
        return this.isBraking;
    }

    @Override // mobi.sr.game.car.physics.part.IBrake
    public float getTemperature() {
        if (this.temperature <= 1.0f) {
            return this.temperature;
        }
        return 1.0f;
    }

    @Override // mobi.sr.game.car.physics.part.IBrake
    public BrakeType getBrakeType() {
        return this.brakeType;
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public Vector2 getPosition() {
        return this.body.getPosition();
    }

    @Override // mobi.sr.game.car.physics.part.IBrake
    public float getRotation() {
        return this.body.getAngle();
    }

    @Override // mobi.sr.game.car.physics.part.IBrake
    public float getBrakeRadius() {
        return this.brakeRadius;
    }

    @Override // mobi.sr.game.car.physics.part.IBrake
    public float getTemperaturePorog() {
        return this.temperaturePorog;
    }

    @Override // mobi.sr.game.car.physics.part.IBrake
    public float getHeatingRatio() {
        return this.heatingRatio;
    }

    @Override // mobi.sr.game.car.physics.part.IBrake
    public float getCoolingRatio() {
        return this.coolingRatio;
    }

    @Override // mobi.sr.game.car.physics.part.IBrake
    public float getSupportWidth() {
        return this.supportWidth;
    }

    @Override // mobi.sr.game.car.physics.part.IBrake
    public SupportAlign getSupportAlign() {
        return this.supportAlign;
    }

    @Override // mobi.sr.game.car.physics.part.IBrake
    public Vector2 getSupportPosition() {
        return this.supportBody.getPosition();
    }

    @Override // mobi.sr.game.car.physics.part.IBrake
    public float getSupportRotation() {
        return this.supportBody.getAngle();
    }

    @Override // mobi.sr.game.car.physics.part.IBrake
    public float getBrakeCoefficient() {
        return this.brakeCoefficient;
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void translate(Vector2 position) {
        Vector2 pos = new Vector2(this.body.getPosition());
        pos.add(position);
        this.body.setTransform(pos, this.body.getAngle());
        new Vector2(this.supportBody.getPosition()).add(position);
        this.supportBody.setTransform(position, this.supportBody.getAngle());
    }
}
