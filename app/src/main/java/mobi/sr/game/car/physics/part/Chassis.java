package mobi.sr.game.car.physics.part;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.Joint;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.badlogic.gdx.physics.box2d.MassData;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.physics.box2d.WorldManifold;
import com.badlogic.gdx.physics.box2d.joints.WeldJointDef;
import com.badlogic.gdx.utils.Array;
import java.util.Iterator;
import mobi.sr.game.car.physics.ICar;
import mobi.sr.game.objects.IObject;
import mobi.sr.game.objects.ObjectType;
import mobi.sr.game.world.WorldEvent;
import mobi.sr.logic.car.CarConfig;
import net.engio.mbassy.bus.MBassador;

/* JADX INFO: loaded from: classes3.dex */
public class Chassis extends ACarPart implements IChassis {
    private int aeroContacts;
    private Body aeroFront;
    private Joint aeroFrontJoint;
    private Body aeroRear;
    private Joint aeroRearJoint;
    private float arcRadius;
    private Body body;
    private Array<Fixture> borderFixtures;
    private boolean borderInited;
    private float chassisWidth;
    private float clirence;
    private int frontAeroContacts;
    private float frontClirence;
    private Vector2 frontPointSuspension;
    private Vector2 frontWheelPoint;
    private float mass;
    private float massBalance;
    private Vector2 massCenter;
    private boolean massChanged;
    private float massClirence;
    private MassData massData;
    private float maxClirence;
    private float minClirence;
    private int rearAeroContacts;
    private float rearClirence;
    private Vector2 rearPointSuspension;
    private Vector2 rearWheelPoint;
    private float saveBodyAngle;
    private Vector2 saveBodyPosition;

    static /* synthetic */ int access$008(Chassis x0) {
        int i = x0.aeroContacts;
        x0.aeroContacts = i + 1;
        return i;
    }

    static /* synthetic */ int access$010(Chassis x0) {
        int i = x0.aeroContacts;
        x0.aeroContacts = i - 1;
        return i;
    }

    static /* synthetic */ int access$108(Chassis x0) {
        int i = x0.rearAeroContacts;
        x0.rearAeroContacts = i + 1;
        return i;
    }

    static /* synthetic */ int access$110(Chassis x0) {
        int i = x0.rearAeroContacts;
        x0.rearAeroContacts = i - 1;
        return i;
    }

    static /* synthetic */ int access$208(Chassis x0) {
        int i = x0.frontAeroContacts;
        x0.frontAeroContacts = i + 1;
        return i;
    }

    static /* synthetic */ int access$210(Chassis x0) {
        int i = x0.frontAeroContacts;
        x0.frontAeroContacts = i - 1;
        return i;
    }

    public Chassis(World world, ICar parent, MBassador<WorldEvent> bus) {
        super(world, parent, bus);
        this.saveBodyPosition = new Vector2();
        this.saveBodyAngle = 0.0f;
        this.frontWheelPoint = null;
        this.rearWheelPoint = null;
        this.frontPointSuspension = null;
        this.rearPointSuspension = null;
        this.chassisWidth = 0.0f;
        this.arcRadius = 0.0f;
        this.mass = 0.0f;
        this.massClirence = 0.0f;
        this.massBalance = 0.0f;
        this.clirence = 0.0f;
        this.minClirence = 0.0f;
        this.maxClirence = 0.0f;
        this.frontClirence = 0.0f;
        this.rearClirence = 0.0f;
        this.body = null;
        this.massCenter = new Vector2();
        this.massChanged = false;
        this.massData = null;
        this.borderInited = false;
        this.borderFixtures = new Array<>();
        this.aeroFront = null;
        this.aeroRear = null;
        this.aeroFrontJoint = null;
        this.aeroRearJoint = null;
        this.aeroContacts = 0;
        this.rearAeroContacts = 0;
        this.frontAeroContacts = 0;
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void updatePhysics(CarConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("config не должен быть null");
        }
        destroy(getWorld());
        calculate(config);
        float physicsChassisWidth = getChassisWidth() - (getArcRadius() * 2.5f);
        float massArea = 0.03f * 0.03f * 4.0f;
        float rearMass = getMass() * getMassBalance();
        float frontMass = getMass() - rearMass;
        this.rearWheelPoint = new Vector2((-getChassisWidth()) / 2.0f, getClirence());
        this.frontWheelPoint = new Vector2(getChassisWidth() / 2.0f, getClirence());
        this.rearPointSuspension = new Vector2(-(getChassisWidth() / 2.0f), getArcRadius() * 1.6f);
        this.frontPointSuspension = new Vector2(getChassisWidth() / 2.0f, getArcRadius() * 1.6f);
        PolygonShape shape = new PolygonShape();
        shape.setAsBox(physicsChassisWidth / 2.0f, 0.015f);
        FixtureDef fixture = new FixtureDef();
        fixture.density = 0.01f;
        fixture.friction = 1.0f;
        fixture.restitution = 0.0f;
        fixture.shape = shape;
        fixture.filter.groupIndex = (short) -3;
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.bullet = true;
        this.body = getWorld().createBody(bodyDef);
        this.body.setUserData(new ChassisContact(this));
        this.body.createFixture(fixture);
        float rearMassDensity = (rearMass / massArea) / 2.0f;
        float frontMassDensity = (frontMass / massArea) / 2.0f;
        fixture.density = rearMassDensity;
        shape.setAsBox(0.03f, 0.03f, new Vector2(((-physicsChassisWidth) + 0.1f) / 2.0f, getMassClirence()), 0.0f);
        this.body.createFixture(fixture);
        shape.setAsBox(0.03f, 0.03f, new Vector2((((-physicsChassisWidth) - (2.0f * 0.03f)) / 2.0f) - (getArcRadius() * 2.5f), getMassClirence() + 0.1f), 0.0f);
        this.body.createFixture(fixture);
        fixture.density = frontMassDensity;
        shape.setAsBox(0.03f, 0.03f, new Vector2((physicsChassisWidth - 0.1f) / 2.0f, getMassClirence()), 0.0f);
        this.body.createFixture(fixture);
        shape.setAsBox(0.03f, 0.03f, new Vector2((((2.0f * 0.03f) + physicsChassisWidth) / 2.0f) + (getArcRadius() * 2.5f), getMassClirence() + 0.1f), 0.0f);
        this.body.createFixture(fixture);
        Vector2 frontVector = new Vector2((getChassisWidth() / 2.0f) + (getArcRadius() * 1.5f), (-this.frontClirence) + 0.1f);
        Vector2 rearVector = new Vector2(((-getChassisWidth()) / 2.0f) - (getArcRadius() * 1.5f), (-this.rearClirence) + 0.1f);
        fixture.density = 0.001f;
        fixture.friction = 0.9f;
        shape.setAsBox(0.02f, 0.1f, frontVector, 0.0f);
        this.body.createFixture(fixture);
        shape.setAsBox(0.02f, 0.1f, rearVector, 0.0f);
        this.body.createFixture(fixture);
        createAeroSensor(frontVector, rearVector);
        setReady(true);
        shape.dispose();
        this.massCenter.set(this.body.getMassData().center);
        this.borderInited = false;
    }

    private void createAeroSensor(Vector2 frontPoint, Vector2 rearPoint) {
        frontPoint.y -= 0.1f;
        rearPoint.y -= 0.1f;
        if (frontPoint.y > 0.0f) {
            frontPoint.y = 0.0f;
        }
        if (rearPoint.y > 0.0f) {
            rearPoint.y = 0.0f;
        }
        BodyDef aeroDef = new BodyDef();
        aeroDef.type = BodyDef.BodyType.DynamicBody;
        aeroDef.bullet = true;
        aeroDef.fixedRotation = false;
        CircleShape aeroShape = new CircleShape();
        aeroShape.setRadius(0.12f);
        FixtureDef aeroFixture = new FixtureDef();
        aeroFixture.shape = aeroShape;
        aeroFixture.isSensor = true;
        aeroFixture.density = 1.0E-4f;
        aeroFixture.filter.groupIndex = (short) -3;
        this.aeroFront = getWorld().createBody(aeroDef);
        this.aeroFront.setUserData(new AeroSensorContact(this, 1));
        this.aeroFront.createFixture(aeroFixture);
        aeroShape.setRadius(0.14f);
        this.aeroRear = getWorld().createBody(aeroDef);
        this.aeroRear.setUserData(new AeroSensorContact(this, 0));
        this.aeroRear.createFixture(aeroFixture);
        WeldJointDef joint = new WeldJointDef();
        joint.bodyA = this.body;
        joint.bodyB = this.aeroFront;
        joint.collideConnected = false;
        joint.localAnchorA.set(frontPoint);
        this.aeroFrontJoint = getWorld().createJoint(joint);
        joint.bodyB = this.aeroRear;
        joint.localAnchorA.set(rearPoint);
        this.aeroRearJoint = getWorld().createJoint(joint);
        aeroShape.dispose();
    }

    private void calculate(CarConfig config) {
        this.chassisWidth = config.CHASSIS_WIDTH * 0.001f;
        this.arcRadius = config.ARC_RADIUS * 0.0254f * 0.5f;
        this.mass = config.CAR_MASS;
        this.massClirence = config.MASS_CLIRENCE * 0.001f;
        this.massBalance = config.MASS_BALANCE * 0.01f;
        this.maxClirence = this.arcRadius * 0.5f;
        this.minClirence = (-this.arcRadius) * 0.8f;
        this.clirence = config.CLIRENCE * 0.001f;
        this.frontClirence = config.FRONT_CLIRENCE * 0.001f;
        this.rearClirence = config.REAR_CLIRENCE * 0.001f;
        if (this.clirence <= this.minClirence) {
            this.clirence = this.minClirence;
        } else if (this.clirence >= this.maxClirence) {
            this.clirence = this.maxClirence;
        }
        this.clirence *= -1.0f;
    }

    public Body getBody() {
        return this.body;
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void update(float delta) {
        updateMass(getParent().getAcceleration());
    }

    public void destroy(World world) {
        if (this.aeroFrontJoint != null) {
            world.destroyJoint(this.aeroFrontJoint);
            this.aeroFrontJoint = null;
        }
        if (this.aeroRearJoint != null) {
            world.destroyJoint(this.aeroRearJoint);
            this.aeroRearJoint = null;
        }
        if (this.aeroRear != null) {
            world.destroyBody(this.aeroRear);
            this.aeroRear = null;
        }
        if (this.aeroFront != null) {
            world.destroyBody(this.aeroFront);
            this.aeroFront = null;
        }
        if (this.body != null) {
            world.destroyBody(this.body);
            this.body = null;
        }
        setReady(false);
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void savePosition() {
        if (this.body != null) {
            this.saveBodyPosition = new Vector2(this.body.getPosition());
            this.saveBodyAngle = this.body.getAngle();
        }
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void restorePosition() {
        if (this.body != null) {
            setPosition(this.saveBodyPosition, this.saveBodyAngle);
        }
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public void updateMass(float a) {
        if (a > 0.2f && this.body != null) {
            this.massData = this.body.getMassData();
            float x = this.massCenter.x - (0.05f * a);
            this.massData.center.x = MathUtils.clamp(x, this.rearWheelPoint.x * 0.5f, this.massCenter.x);
            this.body.setMassData(this.massData);
            this.massChanged = true;
            return;
        }
        resetMass();
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public void resetMass() {
        if (this.massChanged && this.body != null) {
            this.body.resetMassData();
            this.massChanged = false;
        }
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public void updateBorder(Array<Vector2> carBorder) {
        updateBorder(carBorder, false);
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public void updateBorder(Array<Vector2> carBorder, boolean force) {
        if (!this.borderInited || force) {
            if (this.borderInited) {
                Iterator<Fixture> it = this.borderFixtures.iterator();
                while (it.hasNext()) {
                    this.body.destroyFixture(it.next());
                }
                this.borderFixtures.clear();
            }
            this.borderInited = true;
            CircleShape shape = new CircleShape();
            shape.setRadius(0.02f);
            Vector2[] vertices = (Vector2[]) carBorder.toArray(Vector2.class);
            float[] verts = new float[vertices.length * 2];
            int i = 0;
            int j = 0;
            while (i < vertices.length * 2) {
                verts[i] = vertices[j].x;
                verts[i + 1] = vertices[j].y;
                i += 2;
                j++;
            }
            for (Vector2 pos : vertices) {
                shape.setPosition(pos);
                FixtureDef fixture = new FixtureDef();
                fixture.density = 1.0E-5f;
                fixture.friction = 1.0f;
                fixture.restitution = 0.0f;
                fixture.shape = shape;
                fixture.filter.groupIndex = (short) -3;
                this.borderFixtures.add(this.body.createFixture(fixture));
            }
            shape.dispose();
        }
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public void applyAngularImpulse(float impulse) {
        this.body.applyAngularImpulse(impulse, true);
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void translate(Vector2 position) {
        if (this.body != null) {
            Vector2 pos = new Vector2(this.body.getPosition());
            pos.add(position);
            this.body.setTransform(pos, this.body.getAngle());
            this.body.setAwake(true);
        }
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public void setPosition(Vector2 position, float angle) {
        this.body.setTransform(position, angle);
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public Vector2 getPosition() {
        return this.body.getPosition();
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public Vector2 getLinearVelocity() {
        return this.body.getLinearVelocity();
    }

    public void setLinearVelocity(Vector2 v) {
        this.body.setLinearVelocity(v);
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public float getAngularVelocity() {
        return this.body.getAngularVelocity();
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public float getRotation() {
        return this.body.getTransform().getRotation();
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public Vector2 getOrientation() {
        return this.body.getTransform().getOrientation();
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public float getChassisSpeed() {
        return Math.abs(this.body.getLinearVelocity().x * 3.6f);
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public void stop() {
        this.body.setLinearVelocity(Vector2.Zero);
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public void dampSpeed() {
        this.body.setLinearVelocity(this.body.getLinearVelocity().x * 0.5f, this.body.getLinearVelocity().y);
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public Vector2 getFrontWheelPoint() {
        return this.frontWheelPoint;
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public Vector2 getRearWheelPoint() {
        return this.rearWheelPoint;
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public Vector2 getFrontPointSuspension() {
        return this.frontPointSuspension;
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public Vector2 getRearPointSuspension() {
        return this.rearPointSuspension;
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public float getChassisWidth() {
        return this.chassisWidth;
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public float getArcRadius() {
        return this.arcRadius;
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public float getMass() {
        return this.mass;
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public float getMassClirence() {
        return this.massClirence;
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public float getMassBalance() {
        return this.massBalance;
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public float getClirence() {
        return this.clirence;
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public int getAeroContacts() {
        return this.aeroContacts;
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public int getRearAeroContacts() {
        return this.rearAeroContacts;
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public int getFrontAeroContacts() {
        return this.frontAeroContacts;
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public Vector2 getWorldPoint(Vector2 point) {
        return this.body.getWorldPoint(point);
    }

    @Override // mobi.sr.game.car.physics.part.IChassis
    public void applyForceToCenter(Vector2 resistanceForce, boolean wake) {
        this.body.applyForceToCenter(resistanceForce, wake);
    }

    public static class ChassisContact implements IObject {
        private static final int SPARK_SPEED = 15;
        private Chassis parent;

        public ChassisContact(Chassis parent) {
            this.parent = null;
            this.parent = parent;
        }

        @Override // mobi.sr.game.objects.IObject
        public void startContact(Fixture fixtureContact, WorldManifold mainfold) {
        }

        @Override // mobi.sr.game.objects.IObject
        public void endContact(Fixture fixtureContact, WorldManifold mainfold) {
        }

        @Override // mobi.sr.game.objects.IObject
        public ObjectType getType() {
            return ObjectType.CHASSIS;
        }

        @Override // mobi.sr.game.objects.IObject
        public void preSlove(Fixture fixtureContact, WorldManifold worldManifold, Manifold oldManifold) {
            Object userData = fixtureContact.getBody().getUserData();
            if (this.parent.getChassisSpeed() >= 15.0f && userData != null) {
                IObject object = (IObject) userData;
                if (object.getType() == ObjectType.GROUND && oldManifold.getPointCount() > 0) {
                    Manifold.ManifoldPoint point = oldManifold.getPoints()[0];
                    this.parent.getParent().getEffects().createSpark(this.parent, point.localPoint.cpy());
                }
            }
        }
    }

    public static class AeroSensorContact implements IObject {
        private Chassis parent;
        private int side;

        public AeroSensorContact(Chassis parent, int side) {
            this.parent = null;
            this.side = -1;
            this.parent = parent;
            this.side = side;
        }

        @Override // mobi.sr.game.objects.IObject
        public void startContact(Fixture fixtureContact, WorldManifold mainfold) {
            Object userData = fixtureContact.getBody().getUserData();
            if (userData != null) {
                IObject object = (IObject) userData;
                if (object.getType() == ObjectType.GROUND) {
                    Chassis.access$008(this.parent);
                    if (this.side == 0) {
                        Chassis.access$108(this.parent);
                    } else if (this.side == 1) {
                        Chassis.access$208(this.parent);
                    }
                }
            }
        }

        @Override // mobi.sr.game.objects.IObject
        public void endContact(Fixture fixtureContact, WorldManifold mainfold) {
            Object userData = fixtureContact.getBody().getUserData();
            if (userData != null) {
                IObject object = (IObject) userData;
                if (object.getType() == ObjectType.GROUND) {
                    Chassis.access$010(this.parent);
                    if (this.side == 0) {
                        Chassis.access$110(this.parent);
                    } else if (this.side == 1) {
                        Chassis.access$210(this.parent);
                    }
                }
            }
        }

        @Override // mobi.sr.game.objects.IObject
        public void preSlove(Fixture fixtureContact, WorldManifold manifold, Manifold oldManifold) {
        }

        @Override // mobi.sr.game.objects.IObject
        public ObjectType getType() {
            return ObjectType.AERO_SENSOR;
        }
    }
}
