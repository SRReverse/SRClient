package mobi.sr.game.car.physics.part;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.Joint;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.physics.box2d.joints.PrismaticJoint;
import com.badlogic.gdx.physics.box2d.joints.PrismaticJointDef;
import com.badlogic.gdx.physics.box2d.joints.RevoluteJointDef;
import mobi.sr.game.car.physics.ICar;
import mobi.sr.game.world.WorldEvent;
import mobi.sr.logic.car.CarConfig;
import net.engio.mbassy.bus.MBassador;

/* JADX INFO: loaded from: classes3.dex */
public abstract class Suspension extends ACarPart implements ISuspension {
    private Joint chassisJoint;
    private Body cylinder;
    private float cylinderHeight;
    private float cylinderWidth;
    private Body hub;
    private Joint hubJoint;
    private float hubRadius;
    private Body piston;
    private float pistonHeight;
    private float pistonWidth;
    private float savedCylinderAngle;
    private Vector2 savedCylinderPosition;
    private float savedHubAngle;
    private Vector2 savedHubPosition;
    private float savedPistonAngle;
    private Vector2 savedPistonPosition;
    private PrismaticJoint suspensionJoint;
    private boolean wheelBroken;
    private Joint wheelJoint;

    public Suspension(World world, ICar parent, MBassador<WorldEvent> bus) {
        super(world, parent, bus);
        this.savedCylinderPosition = new Vector2();
        this.savedPistonPosition = new Vector2();
        this.savedHubPosition = new Vector2();
        this.savedCylinderAngle = 0.0f;
        this.savedPistonAngle = 0.0f;
        this.savedHubAngle = 0.0f;
        this.cylinder = null;
        this.piston = null;
        this.hub = null;
        this.suspensionJoint = null;
        this.chassisJoint = null;
        this.wheelJoint = null;
        this.hubJoint = null;
        this.cylinderWidth = 0.0f;
        this.cylinderHeight = 0.0f;
        this.pistonWidth = 0.0f;
        this.pistonHeight = 0.0f;
        this.hubRadius = 0.0f;
        this.wheelBroken = false;
    }

    public void updatePhysics(CarConfig config) {
        destroy(getWorld());
        calculate(config);
        this.wheelBroken = false;
        PolygonShape shape = new PolygonShape();
        shape.setAsBox(getCylinderWidth(), getCylinderHeight());
        FixtureDef fixture = new FixtureDef();
        fixture.density = 1.0E-4f;
        fixture.shape = shape;
        fixture.isSensor = true;
        fixture.filter.groupIndex = (short) -3;
        BodyDef body = new BodyDef();
        body.type = BodyDef.BodyType.DynamicBody;
        this.cylinder = getWorld().createBody(body);
        this.cylinder.createFixture(fixture);
        shape.setAsBox(getPistonWidth(), getPistonHeight());
        this.piston = getWorld().createBody(body);
        this.piston.createFixture(fixture);
        PrismaticJointDef suspensionJointDef = new PrismaticJointDef();
        suspensionJointDef.bodyA = this.cylinder;
        suspensionJointDef.bodyB = this.piston;
        suspensionJointDef.localAnchorA.set(0.0f, 0.0f);
        suspensionJointDef.localAnchorB.set(0.0f, 0.0f);
        suspensionJointDef.localAxisA.set(new Vector2(0.0f, -1.0f));
        suspensionJointDef.enableLimit = true;
        suspensionJointDef.lowerTranslation = (-getPistonHeight()) * 2.0f;
        suspensionJointDef.upperTranslation = 0.0f;
        this.suspensionJoint = (PrismaticJoint) getWorld().createJoint(suspensionJointDef);
        CircleShape hubShape = new CircleShape();
        hubShape.setRadius(getHubRadius());
        fixture.shape = hubShape;
        fixture.isSensor = false;
        this.hub = getWorld().createBody(body);
        this.hub.createFixture(fixture);
        this.hub.setAngularDamping(1.0f);
        this.hub.setLinearDamping(1.0f);
        RevoluteJointDef joint = new RevoluteJointDef();
        joint.bodyA = this.hub;
        joint.bodyB = this.cylinder;
        joint.localAnchorB.set(0.0f, -getCylinderHeight());
        this.hubJoint = getWorld().createJoint(joint);
        shape.dispose();
    }

    private void calculate(CarConfig config) {
        this.cylinderWidth = 0.08f;
        this.cylinderHeight = getParent().getChassis().getArcRadius() * 0.45f;
        this.pistonWidth = this.cylinderWidth / 2.0f;
        this.pistonHeight = getParent().getChassis().getArcRadius() * 0.45f;
        this.hubRadius = this.cylinderWidth * 1.2f;
    }

    @Override // mobi.sr.game.car.physics.part.ISuspension
    public void createJoint(Vector2 chassisPoint, IWheel wheel) {
        float height = getParent().getChassis().getArcRadius() * 0.45f;
        RevoluteJointDef chassisJointDef = new RevoluteJointDef();
        chassisJointDef.bodyA = ((Chassis) getParent().getChassis()).getBody();
        chassisJointDef.bodyB = this.piston;
        chassisJointDef.localAnchorA.set(chassisPoint);
        chassisJointDef.localAnchorB.set(0.0f, height);
        this.chassisJoint = getWorld().createJoint(chassisJointDef);
        RevoluteJointDef wheelJointDef = new RevoluteJointDef();
        wheelJointDef.bodyA = this.cylinder;
        wheelJointDef.bodyB = ((Wheel) wheel).getBody();
        wheelJointDef.localAnchorA.set(0.0f, -height);
        wheelJointDef.localAnchorB.set(0.0f, 0.0f);
        this.wheelJoint = getWorld().createJoint(wheelJointDef);
        wheel.setSuspension(this);
        setReady(true);
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void savePosition() {
        if (this.cylinder != null) {
            this.savedCylinderPosition = new Vector2(this.cylinder.getPosition());
            this.savedCylinderAngle = this.cylinder.getAngle();
        }
        if (this.piston != null) {
            this.savedPistonPosition = new Vector2(this.piston.getPosition());
            this.savedPistonAngle = this.piston.getAngle();
        }
        if (this.hub != null) {
            this.savedHubPosition = new Vector2(this.hub.getPosition());
            this.savedHubAngle = this.hub.getAngle();
        }
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void restorePosition() {
        if (this.cylinder != null) {
            this.cylinder.setTransform(this.savedCylinderPosition, this.savedCylinderAngle);
        }
        if (this.piston != null) {
            this.piston.setTransform(this.savedPistonPosition, this.savedPistonAngle);
        }
        if (this.hub != null) {
            this.hub.setTransform(this.savedHubPosition, this.savedHubAngle);
        }
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void update(float delta) {
    }

    public void destroy(World world) {
        if (this.suspensionJoint != null) {
            world.destroyJoint(this.suspensionJoint);
            this.suspensionJoint = null;
        }
        if (this.chassisJoint != null) {
            world.destroyJoint(this.chassisJoint);
            this.chassisJoint = null;
        }
        if (this.wheelJoint != null) {
            world.destroyJoint(this.wheelJoint);
            this.wheelJoint = null;
        }
        if (this.hubJoint != null) {
            world.destroyJoint(this.hubJoint);
            this.hubJoint = null;
        }
        if (this.cylinder != null) {
            world.destroyBody(this.cylinder);
            this.cylinder = null;
        }
        if (this.piston != null) {
            world.destroyBody(this.piston);
            this.piston = null;
        }
        if (this.hub != null) {
            world.destroyBody(this.hub);
            this.hub = null;
        }
        setReady(false);
    }

    @Override // mobi.sr.game.car.physics.part.ISuspension
    public void destroyWheelJoint() {
        if (this.wheelJoint != null) {
            getWorld().destroyJoint(this.wheelJoint);
            this.wheelJoint = null;
            this.wheelBroken = true;
        }
    }

    @Override // mobi.sr.game.car.physics.part.ISuspension
    public float getCylinderWidth() {
        return this.cylinderWidth;
    }

    @Override // mobi.sr.game.car.physics.part.ISuspension
    public float getCylinderHeight() {
        return this.cylinderHeight;
    }

    @Override // mobi.sr.game.car.physics.part.ISuspension
    public float getPistonWidth() {
        return this.pistonWidth;
    }

    @Override // mobi.sr.game.car.physics.part.ISuspension
    public float getPistonHeight() {
        return this.pistonHeight;
    }

    @Override // mobi.sr.game.car.physics.part.ISuspension
    public Vector2 getCylinderPosition() {
        return this.cylinder.getPosition();
    }

    @Override // mobi.sr.game.car.physics.part.ISuspension
    public float getCylinderRotation() {
        return this.cylinder.getTransform().getRotation();
    }

    @Override // mobi.sr.game.car.physics.part.ISuspension
    public Vector2 getPistonPosition() {
        return this.piston.getPosition();
    }

    @Override // mobi.sr.game.car.physics.part.ISuspension
    public float getPistonRotation() {
        return this.piston.getTransform().getRotation();
    }

    @Override // mobi.sr.game.car.physics.part.ISuspension
    public Vector2 getHubPosition() {
        return this.hub.getPosition();
    }

    @Override // mobi.sr.game.car.physics.part.ISuspension
    public float getHubRotation() {
        return this.hub.getTransform().getRotation();
    }

    @Override // mobi.sr.game.car.physics.part.ISuspension
    public float getHubRadius() {
        return this.hubRadius;
    }

    @Override // mobi.sr.game.car.physics.part.ISuspension
    public float getJointTranslation() {
        if (this.suspensionJoint != null) {
            return this.suspensionJoint.getJointTranslation();
        }
        return 0.0f;
    }

    @Override // mobi.sr.game.car.physics.part.ISuspension
    public boolean isWheelBroken() {
        return this.wheelBroken;
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void translate(Vector2 position) {
        Vector2 pos = new Vector2(this.cylinder.getPosition());
        pos.add(position);
        this.cylinder.setTransform(pos, this.cylinder.getAngle());
        Vector2 pos2 = new Vector2(this.piston.getPosition());
        pos2.add(position);
        this.piston.setTransform(pos2, this.piston.getAngle());
        Vector2 pos3 = new Vector2(this.hub.getPosition());
        pos3.add(position);
        this.hub.setTransform(pos3, this.hub.getAngle());
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public Vector2 getPosition() {
        return this.cylinder.getPosition();
    }
}
