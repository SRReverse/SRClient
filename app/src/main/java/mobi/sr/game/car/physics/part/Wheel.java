package mobi.sr.game.car.physics.part;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.physics.box2d.WorldManifold;
import com.badlogic.gdx.physics.box2d.joints.WheelJoint;
import com.badlogic.gdx.physics.box2d.joints.WheelJointDef;
import mobi.sr.common.enums.TrackType;
import mobi.sr.game.car.effects.WheelEffects;
import mobi.sr.game.car.physics.ICar;
import mobi.sr.game.ground.physics.TrackWorldGround;
import mobi.sr.game.objects.IObject;
import mobi.sr.game.objects.ObjectType;
import mobi.sr.game.world.WorldEvent;
import mobi.sr.logic.car.CarConfig;
import net.engio.mbassy.bus.MBassador;

/* JADX INFO: loaded from: classes3.dex */
public abstract class Wheel extends ACarPart implements IWheel, IObject {
    private static final float UPDATE_DELAY = 0.1f;
    private float blurAlpha;
    private Body body;
    private float brakeForce;
    private boolean burnOut;
    private boolean burnOutTorqueLock;
    private float diskAlpha;
    private int diskRadius;
    private float diskSize;
    private WheelEffects effects;
    private float friction;
    private float frictionCoefficient;
    private int groundContacts;
    protected boolean isDestroyLocked;
    private boolean isEsp;
    private boolean isOnGround;
    private boolean isOnRollers;
    private boolean isSliping;
    private boolean isTemperatureLocked;
    private boolean isTires;
    private boolean isTiresDestroyed;
    private boolean isTorque;
    private float mass;
    private float razval;
    private float rimSize;
    private int rollerContacts;
    private float savedBodyAngle;
    private Vector2 savedBodyPosition;
    private float smokeAlpha;
    private int smokeColor;
    private ISuspension suspension;
    private float temperature;
    private float temperatureCoefficient;
    private float timer;
    private float tiresHeight;
    private float totalWheelRadius;
    private TrackType trackType;
    private Fixture wheelFixture;
    protected WheelJoint wheelJoint;
    private IWheel.WheelSide wheelSide;

    protected abstract boolean isHandBrake();

    protected abstract void updateForces();

    public Wheel(World world, ICar parent, MBassador<WorldEvent> bus, IWheel.WheelSide wheelSide) {
        super(world, parent, bus);
        this.wheelJoint = null;
        this.savedBodyPosition = new Vector2();
        this.savedBodyAngle = 0.0f;
        this.diskSize = 0.0f;
        this.mass = 0.0f;
        this.friction = 0.0f;
        this.frictionCoefficient = 0.0f;
        this.temperatureCoefficient = 0.0f;
        this.tiresHeight = 0.0f;
        this.rimSize = 0.0f;
        this.razval = 0.0f;
        this.totalWheelRadius = 0.0f;
        this.isTires = true;
        this.isSliping = false;
        this.isOnGround = false;
        this.isOnRollers = false;
        this.isEsp = false;
        this.temperature = 0.0f;
        this.body = null;
        this.wheelFixture = null;
        this.suspension = null;
        this.groundContacts = 0;
        this.rollerContacts = 0;
        this.effects = null;
        this.brakeForce = 0.0f;
        this.timer = 0.0f;
        this.diskAlpha = 1.0f;
        this.blurAlpha = 0.0f;
        this.isTorque = false;
        this.smokeAlpha = 0.0f;
        this.burnOut = false;
        this.burnOutTorqueLock = false;
        this.isTiresDestroyed = false;
        this.isTemperatureLocked = false;
        this.isDestroyLocked = false;
        this.smokeColor = 0;
        this.diskRadius = 0;
        this.trackType = TrackType.NONE;
        this.effects = new WheelEffects(this, parent.getEffects());
        this.wheelSide = wheelSide;
    }

    public void update(float delta) {
        if (isReady() && !isBroken()) {
            updateEsp(delta);
            this.timer += delta;
            if (this.timer >= 0.1f) {
                updateIsOnGround();
                updateSliping();
                updateTemperature(this.timer);
                updateFriction();
                updateBlur();
                updateForces();
                this.timer = 0.0f;
            }
            this.isTorque = false;
        }
    }

    public void updatePhysics(CarConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("config не должен быть null");
        }
        destroy(getWorld());
        calculate(config);
        float wheelRadius = getTotalWheelRadius();
        float massArea = (float) (3.141592653589793d * Math.pow(wheelRadius, 2.0d));
        float density = getMass() / massArea;
        CircleShape shape = new CircleShape();
        shape.setRadius(wheelRadius);
        FixtureDef fixture = new FixtureDef();
        fixture.density = density;
        fixture.friction = getFriction();
        fixture.restitution = 0.1f;
        fixture.shape = shape;
        fixture.filter.groupIndex = (short) -3;
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.bullet = true;
        this.body = getWorld().createBody(bodyDef);
        this.body.setUserData(this);
        this.wheelFixture = this.body.createFixture(fixture);
        shape.dispose();
    }

    protected void destroyTires() {
        this.body.destroyFixture(this.wheelFixture);
        float wheelRadius = getTotalWheelRadius();
        float massArea = (float) (3.141592653589793d * Math.pow(wheelRadius, 2.0d));
        float density = getMass() / massArea;
        CircleShape shape = new CircleShape();
        shape.setRadius(this.diskSize);
        FixtureDef fixture = new FixtureDef();
        fixture.density = 0.9f * density;
        fixture.friction = 0.1f;
        fixture.restitution = 0.1f;
        fixture.shape = shape;
        fixture.filter.groupIndex = (short) -3;
        this.wheelFixture = this.body.createFixture(fixture);
        shape.dispose();
        this.isTiresDestroyed = true;
    }

    private void calculate(CarConfig config) {
        this.diskSize = (((this.wheelSide == IWheel.WheelSide.REAR ? config.DISK_SIZE : config.FRONT_DISK_SIZE) * 0.0254f) + 0.01f) * 0.5f;
        this.mass = getParent().getChassis().getMass() * 0.0414f;
        this.friction = (config.TIRES_FRICTION + config.FRONT_TIRES_FRICTION) * 0.1f;
        this.frictionCoefficient = this.wheelSide == IWheel.WheelSide.REAR ? config.TIRES_FRICTION_COEFFICIENT : config.FRONT_TIRES_FRICTION_COEFFICIENT;
        this.temperatureCoefficient = 1.0f / (this.wheelSide == IWheel.WheelSide.REAR ? config.TIRES_TEMPERATIRE_COEFFICIENT : config.FRONT_TIRES_TEMPERATIRE_COEFFICIENT);
        this.tiresHeight = (((this.wheelSide == IWheel.WheelSide.REAR ? config.TIRES_SIDE : config.FRONT_TIRES_SIDE) * 0.01f) * (0.001f * (this.wheelSide == IWheel.WheelSide.REAR ? config.TIRES_WIDTH : config.FRONT_TIRES_WIDTH))) - 0.01f;
        this.isTires = true;
        if (this.wheelSide != IWheel.WheelSide.REAR ? !config.FRONT_TIRES_INSTALLED : !config.TIRES_INSTALLED) {
            this.tiresHeight = 0.0f;
            this.friction = 0.1f;
            this.isTires = false;
        }
        this.rimSize = 0.0f;
        this.razval = 0.0f;
        if ((this.wheelSide == IWheel.WheelSide.REAR ? config.RIM_INSTALLED : config.FRONT_RIM_INSTALLED).booleanValue()) {
            this.rimSize = this.wheelSide == IWheel.WheelSide.REAR ? config.RIM_SIZE : config.FRONT_RIM_SIZE;
            this.razval = this.wheelSide == IWheel.WheelSide.REAR ? config.RIM_RAZVAL : config.FRONT_RIM_RAZVAL;
        }
        this.totalWheelRadius = this.diskSize + Math.max(this.tiresHeight, this.rimSize);
        this.smokeColor = this.wheelSide == IWheel.WheelSide.REAR ? config.REAR_TIRES_SMOKE : config.FRONT_TIRES_SMOKE;
        this.diskRadius = this.wheelSide == IWheel.WheelSide.REAR ? (int) config.DISK_SIZE : (int) config.FRONT_DISK_SIZE;
    }

    private void updateTemperature(float delta) {
        if (!(getParent().getSpeed() > 200.0f) && this.isTires && !this.isTemperatureLocked) {
            if (this.isSliping && this.isOnGround && (this.isTorque || this.burnOut)) {
                this.temperature += this.temperatureCoefficient * delta;
            } else {
                this.temperature -= 0.01f * delta;
            }
            this.temperature = MathUtils.clamp(this.temperature, 0.0f, 1.0f);
        }
    }

    private void updateFriction() {
        float frictionMultipler;
        if (this.temperature < 0.6f) {
            frictionMultipler = 1.0f + (this.frictionCoefficient * Interpolation.exp5In.apply(0.0f, 1.0f, this.temperature / 0.6f));
        } else {
            frictionMultipler = 1.0f + (this.frictionCoefficient * Interpolation.exp10.apply(1.0f, 0.75f, (this.temperature - 0.6f) / 0.4f));
        }
        this.wheelFixture.setFriction(getFriction() * frictionMultipler);
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public void burnOutMode(boolean burnOut) {
        if (!isBroken()) {
            this.burnOut = burnOut;
            if (burnOut) {
                this.wheelJoint.enableMotor(false);
            } else {
                applyBreakingForce(this.brakeForce);
            }
        }
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public void setBurnOutTorqueLock(boolean torqueLock) {
        this.burnOutTorqueLock = torqueLock;
    }

    protected void createJoint(Vector2 ancorA, float frequency, float damping) {
        setReady(true);
        WheelJointDef jointDef = new WheelJointDef();
        jointDef.localAxisA.set(Vector2.Y);
        jointDef.collideConnected = false;
        jointDef.bodyA = ((Chassis) getParent().getChassis()).getBody();
        jointDef.bodyB = this.body;
        jointDef.localAnchorA.set(ancorA);
        jointDef.frequencyHz = frequency;
        jointDef.dampingRatio = damping;
        this.wheelJoint = (WheelJoint) getWorld().createJoint(jointDef);
        setReady(true);
    }

    protected WheelJoint getWheelJoint() {
        return this.wheelJoint;
    }

    protected void destroyWheelJoint() {
        if (this.wheelJoint != null) {
            getWorld().destroyJoint(this.wheelJoint);
            this.wheelJoint = null;
        }
        if (getSuspension() != null) {
            getSuspension().destroyWheelJoint();
            setSuspension(null);
        }
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void savePosition() {
        if (this.body != null) {
            this.savedBodyPosition = new Vector2(this.body.getPosition());
            this.savedBodyAngle = this.body.getAngle();
        }
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void restorePosition() {
        if (this.body != null) {
            this.body.setTransform(this.savedBodyPosition, this.savedBodyAngle);
        }
    }

    public void destroy(World world) {
        if (this.wheelJoint != null) {
            world.destroyJoint(this.wheelJoint);
            this.wheelJoint = null;
        }
        if (this.body != null) {
            world.destroyBody(this.body);
            this.body = null;
        }
        setSuspension(null);
        setReady(false);
    }

    @Override // mobi.sr.game.objects.IObject
    public void startContact(Fixture fixtureContact, WorldManifold manifold) {
        Object userData = fixtureContact.getBody().getUserData();
        if (userData != null) {
            IObject object = (IObject) userData;
            if (object.getType() == ObjectType.GROUND) {
                if (this.trackType.equals(TrackType.NONE) && (userData instanceof TrackWorldGround)) {
                    this.trackType = ((TrackWorldGround) TrackWorldGround.class.cast(userData)).getTrackType();
                }
                this.groundContacts++;
            }
            if (object.getType() == ObjectType.DYNO_ROLLER) {
                this.rollerContacts++;
            }
        }
    }

    @Override // mobi.sr.game.objects.IObject
    public void endContact(Fixture fixtureContact, WorldManifold manifold) {
        Object userData = fixtureContact.getBody().getUserData();
        if (userData != null) {
            IObject object = (IObject) userData;
            if (object.getType() == ObjectType.GROUND) {
                this.groundContacts--;
            }
            if (object.getType() == ObjectType.DYNO_ROLLER) {
                this.rollerContacts--;
            }
        }
    }

    @Override // mobi.sr.game.objects.IObject
    public ObjectType getType() {
        return ObjectType.WHEEL;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public boolean isOnGround() {
        return this.isOnGround;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public boolean isOnRollers() {
        return this.isOnRollers;
    }

    public Body getBody() {
        return this.body;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public float getAngularVelocity() {
        return this.body.getAngularVelocity();
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public void applyTorque(float torque) {
        if (!isReady() || isBroken() || isHandBrake() || this.burnOutTorqueLock) {
            this.isTorque = false;
        } else {
            this.body.applyTorque(torque, true);
            this.isTorque = Math.abs(torque) >= 5.0f;
        }
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public void applyAngularVelocity(float omega) {
        if (isReady() && !isBroken() && !isHandBrake() && !this.burnOutTorqueLock) {
            this.body.setAngularVelocity(omega);
        }
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public void applyBreakingForce(float brakeForce) {
        if (isReady() && !isHandBrake()) {
            this.brakeForce = brakeForce;
            if (this.wheelJoint != null) {
                if (brakeForce <= 0.0f) {
                    if (this.wheelJoint.isMotorEnabled()) {
                        this.wheelJoint.enableMotor(false);
                        return;
                    }
                    return;
                }
                this.wheelJoint.enableMotor(true);
            }
        }
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public void handBrake(boolean handBrake) {
        if (isReady() && !isBroken()) {
            if (handBrake) {
                this.body.setFixedRotation(true);
            } else {
                this.body.setFixedRotation(false);
            }
        }
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public boolean isRotating() {
        return isReady() && !isBroken() && Math.abs(this.body.getAngularVelocity()) > 1.0f;
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public Vector2 getPosition() {
        return this.body.getPosition();
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public float getRotation() {
        return this.body.getTransform().getRotation();
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public boolean isBroken() {
        return this.isTiresDestroyed || this.wheelJoint == null;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public boolean isTiresDestroyed() {
        return this.isTiresDestroyed;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public float getTemperature() {
        if (isBroken()) {
            return 0.0f;
        }
        return this.temperature;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public void setTemperature(float temperature) {
        this.temperature = temperature;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public void setTemperatureLocked(boolean temperatureLocked) {
        this.isTemperatureLocked = temperatureLocked;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public void setDestroyLocked(boolean destroyLocked) {
        this.isDestroyLocked = destroyLocked;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public TrackType getTrackType() {
        return this.trackType;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public float getDiskSize() {
        return this.diskSize;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public float getMass() {
        return this.mass;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public float getFriction() {
        return this.friction;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public float getTiresHeight() {
        return this.tiresHeight;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public float getTotalWheelRadius() {
        return this.totalWheelRadius;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public boolean isTires() {
        return this.isTires;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public boolean isSliping() {
        return this.isSliping && !isBroken();
    }

    private void updateSliping() {
        float bodyVelocity = this.body.getLinearVelocity().x;
        float bodyAngularVelocity = this.body.getAngularVelocity();
        float wheelVelocity = getTotalWheelRadius() * bodyAngularVelocity;
        float delta = bodyVelocity + wheelVelocity;
        this.isSliping = delta < -1.0f || delta > 1.0f;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public boolean isEsp() {
        return this.isEsp;
    }

    private void updateEsp(float delta) {
        if ((this.isTorque || this.burnOut) && this.isOnGround && this.isSliping) {
            this.isEsp = true;
            this.smokeAlpha += delta;
        } else {
            this.isEsp = false;
            this.smokeAlpha -= delta;
        }
        this.smokeAlpha = MathUtils.clamp(this.smokeAlpha, 0.0f, 0.4f);
    }

    private void updateIsOnGround() {
        this.isOnGround = this.groundContacts > 0;
        this.isOnRollers = this.rollerContacts > 0;
    }

    private void updateBlur() {
        float bodyAngularVelocity = Math.abs(this.body.getAngularVelocity());
        this.blurAlpha = Interpolation.linear.apply(0.0f, 1.0f, 0.04f * bodyAngularVelocity);
        this.blurAlpha = MathUtils.clamp(this.blurAlpha, 0.0f, 1.0f);
        this.diskAlpha = Interpolation.linear.apply(3.0f, 0.0f, 0.02f * bodyAngularVelocity);
        this.diskAlpha = MathUtils.clamp(this.diskAlpha, 0.0f, 1.0f);
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public IWheel.WheelSide getWheelSide() {
        return this.wheelSide;
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void translate(Vector2 position) {
        Vector2 pos = new Vector2(this.body.getPosition());
        pos.add(position);
        this.body.setTransform(pos, this.body.getAngle());
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public float getBlurAlpha() {
        if (isBroken()) {
            return 0.0f;
        }
        return this.blurAlpha;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public float getDiskAlpha() {
        if (isBroken()) {
            return 1.0f;
        }
        return this.diskAlpha;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public float getSmokeAlpha() {
        return this.smokeAlpha;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public float getBrakeForce() {
        return this.brakeForce;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public boolean isTorque() {
        return this.isTorque;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public boolean isBurnOut() {
        return this.burnOut;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public WheelEffects getEffects() {
        return this.effects;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public int getSmokeColor() {
        return this.smokeColor;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public int getDiskRadius() {
        return this.diskRadius;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public float getRimSize() {
        return this.rimSize;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public float getRazval() {
        return this.razval;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public ISuspension getSuspension() {
        return this.suspension;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public void setSuspension(ISuspension suspension) {
        this.suspension = suspension;
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public Vector2 getLinearVelocity() {
        return this.body.getLinearVelocity();
    }

    @Override // mobi.sr.game.car.physics.part.IWheel
    public boolean hasBody() {
        return this.body != null;
    }
}
