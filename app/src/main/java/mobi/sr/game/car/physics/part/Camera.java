package mobi.sr.game.car.physics.part;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.Joint;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.physics.box2d.joints.WheelJointDef;
import mobi.sr.game.car.physics.ICar;
import mobi.sr.game.world.WorldEvent;
import mobi.sr.logic.car.CarConfig;
import net.engio.mbassy.bus.MBassador;

/* JADX INFO: loaded from: classes3.dex */
public class Camera extends ACarPart implements ICamera {
    private Joint cameraJointX;
    private Joint cameraJointY;
    private Body cameraX;
    private Body cameraY;
    private Vector2 position;
    private Vector2 saveBodyPosition;

    public Camera(World world, ICar parent, MBassador<WorldEvent> bus) {
        super(world, parent, bus);
        this.saveBodyPosition = new Vector2();
        this.cameraX = null;
        this.cameraY = null;
        this.cameraJointX = null;
        this.cameraJointY = null;
        this.position = new Vector2();
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void update(float delta) {
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void updatePhysics(CarConfig config) {
        setReady(true);
        CircleShape shape = new CircleShape();
        shape.setRadius(0.1f);
        FixtureDef fixture = new FixtureDef();
        fixture.shape = shape;
        fixture.isSensor = true;
        fixture.density = config.CAR_MASS * 1.0E-4f;
        fixture.filter.groupIndex = (short) -3;
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.bullet = false;
        bodyDef.fixedRotation = true;
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        this.cameraX = getWorld().createBody(bodyDef);
        this.cameraX.createFixture(fixture);
        this.cameraY = getWorld().createBody(bodyDef);
        this.cameraY.createFixture(fixture);
        WheelJointDef joint = new WheelJointDef();
        joint.bodyA = ((Chassis) getParent().getChassis()).getBody();
        joint.bodyB = this.cameraX;
        joint.collideConnected = false;
        joint.localAxisA.set(Vector2.X);
        joint.localAnchorA.set(new Vector2(0.0f, 0.5f));
        joint.frequencyHz = 0.4f;
        this.cameraJointX = getWorld().createJoint(joint);
        joint.bodyB = this.cameraY;
        joint.localAxisA.set(Vector2.Y);
        joint.frequencyHz = 0.7f;
        this.cameraJointY = getWorld().createJoint(joint);
        shape.dispose();
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void translate(Vector2 position) {
        if (this.cameraX != null) {
            Vector2 pos = new Vector2(this.cameraX.getPosition());
            pos.add(position);
            this.cameraX.setTransform(pos, this.cameraX.getAngle());
        }
        if (this.cameraY != null) {
            Vector2 pos2 = new Vector2(this.cameraY.getPosition());
            pos2.add(position);
            this.cameraY.setTransform(pos2, this.cameraY.getAngle());
        }
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public Vector2 getPosition() {
        if (this.cameraX != null) {
            this.position.x = this.cameraX.getPosition().x;
        }
        if (this.cameraY != null) {
            this.position.y = this.cameraY.getPosition().y;
        }
        return this.position;
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void savePosition() {
        if (this.cameraX != null) {
            this.saveBodyPosition = new Vector2(this.cameraX.getPosition());
        }
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void restorePosition() {
        if (this.cameraX != null) {
            this.cameraX.setTransform(this.saveBodyPosition, 0.0f);
        }
        if (this.cameraY != null) {
            this.cameraY.setTransform(this.saveBodyPosition, 0.0f);
        }
    }

    public void destroy(World world) {
        if (this.cameraJointY != null) {
            world.destroyJoint(this.cameraJointY);
            this.cameraJointY = null;
        }
        if (this.cameraJointX != null) {
            world.destroyJoint(this.cameraJointX);
            this.cameraJointX = null;
        }
        if (this.cameraX != null) {
            world.destroyBody(this.cameraX);
            this.cameraX = null;
        }
        if (this.cameraY != null) {
            world.destroyBody(this.cameraY);
            this.cameraY = null;
        }
        setReady(false);
    }
}
