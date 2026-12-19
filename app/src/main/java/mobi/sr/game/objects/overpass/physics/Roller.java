package mobi.sr.game.objects.overpass.physics;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.badlogic.gdx.physics.box2d.Shape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.physics.box2d.WorldManifold;
import com.badlogic.gdx.physics.box2d.joints.WheelJoint;
import com.badlogic.gdx.physics.box2d.joints.WheelJointDef;
import mobi.sr.game.objects.IDestroyable;
import mobi.sr.game.objects.IObject;
import mobi.sr.game.objects.ObjectType;

/* JADX INFO: loaded from: classes3.dex */
public class Roller implements IDestroyable {
    public static final float ROLLER_DISTANCE = 0.21f;
    public static final float ROLLER_RADIUS = 0.2f;
    private Body body;
    private WheelJoint joint;

    Roller(World world, Body platform, Vector2 position) {
        Shape rollerShape = new CircleShape();
        rollerShape.setRadius(0.2f);
        FixtureDef rollerFixture = new FixtureDef();
        rollerFixture.shape = rollerShape;
        rollerFixture.density = 150.0f;
        rollerFixture.friction = 0.1f;
        rollerFixture.restitution = 0.0f;
        BodyDef rollerDef = new BodyDef();
        rollerDef.type = BodyDef.BodyType.DynamicBody;
        rollerDef.angularDamping = 0.2f;
        this.body = world.createBody(rollerDef);
        this.body.setUserData(new RollerContact());
        this.body.createFixture(rollerFixture);
        rollerShape.dispose();
        WheelJointDef jointDef = new WheelJointDef();
        jointDef.localAxisA.set(Vector2.X);
        jointDef.collideConnected = false;
        jointDef.bodyA = platform;
        jointDef.bodyB = this.body;
        jointDef.localAnchorA.set(position.x, position.y);
        jointDef.frequencyHz = 25.0f;
        jointDef.dampingRatio = 50.0f;
        this.body.setTransform(position, 0.0f);
        this.joint = (WheelJoint) world.createJoint(jointDef);
    }

    public Body getBody() {
        return this.body;
    }

    public void block(float torque) {
        this.joint.setSpringFrequencyHz(10.0f);
        this.joint.enableMotor(true);
        this.joint.setMaxMotorTorque(torque);
        this.joint.setMotorSpeed(0.0f);
    }

    public void release() {
        this.joint.setSpringFrequencyHz(30.0f);
        this.joint.enableMotor(false);
        this.joint.setMaxMotorTorque(0.0f);
    }

    @Override // mobi.sr.game.objects.IDestroyable
    public void destroy(World world) {
        if (this.joint != null) {
            world.destroyJoint(this.joint);
            this.joint = null;
        }
        if (this.body != null) {
            world.destroyBody(this.body);
            this.body = null;
        }
    }

    public static class RollerContact implements IObject {
        @Override // mobi.sr.game.objects.IObject
        public void startContact(Fixture fixtureContact, WorldManifold mainfold) {
        }

        @Override // mobi.sr.game.objects.IObject
        public void endContact(Fixture fixtureContact, WorldManifold mainfold) {
        }

        @Override // mobi.sr.game.objects.IObject
        public void preSlove(Fixture fixtureContact, WorldManifold manifold, Manifold oldManifold) {
        }

        @Override // mobi.sr.game.objects.IObject
        public ObjectType getType() {
            return ObjectType.DYNO_ROLLER;
        }
    }
}
