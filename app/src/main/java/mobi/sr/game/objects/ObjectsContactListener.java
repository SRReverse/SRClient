package mobi.sr.game.objects;

import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.Manifold;

/* JADX INFO: loaded from: classes3.dex */
public class ObjectsContactListener implements ContactListener {
    @Override // com.badlogic.gdx.physics.box2d.ContactListener
    public void beginContact(Contact contact) {
        Object userDataA = contact.getFixtureA().getBody().getUserData();
        Object userDataB = contact.getFixtureB().getBody().getUserData();
        if (userDataA != null) {
            IObject objectA = (IObject) userDataA;
            objectA.startContact(contact.getFixtureB(), contact.getWorldManifold());
        }
        if (userDataB != null) {
            IObject objectB = (IObject) userDataB;
            objectB.startContact(contact.getFixtureA(), contact.getWorldManifold());
        }
    }

    @Override // com.badlogic.gdx.physics.box2d.ContactListener
    public void endContact(Contact contact) {
        if (contact != null && contact.getFixtureA() != null && contact.getFixtureA().getBody() != null && contact.getFixtureB() != null && contact.getFixtureB().getBody() != null) {
            Object userDataA = contact.getFixtureA().getBody().getUserData();
            Object userDataB = contact.getFixtureB().getBody().getUserData();
            if (userDataA != null) {
                IObject objectA = (IObject) userDataA;
                objectA.endContact(contact.getFixtureB(), contact.getWorldManifold());
            }
            if (userDataB != null) {
                IObject objectB = (IObject) userDataB;
                objectB.endContact(contact.getFixtureA(), contact.getWorldManifold());
            }
        }
    }

    @Override // com.badlogic.gdx.physics.box2d.ContactListener
    public void preSolve(Contact contact, Manifold oldManifold) {
        Object userDataA = contact.getFixtureA().getBody().getUserData();
        Object userDataB = contact.getFixtureB().getBody().getUserData();
        if (userDataA != null) {
            IObject objectA = (IObject) userDataA;
            objectA.preSlove(contact.getFixtureB(), contact.getWorldManifold(), oldManifold);
        }
        if (userDataB != null) {
            IObject objectB = (IObject) userDataB;
            objectB.preSlove(contact.getFixtureA(), contact.getWorldManifold(), oldManifold);
        }
    }

    @Override // com.badlogic.gdx.physics.box2d.ContactListener
    public void postSolve(Contact contact, ContactImpulse impulse) {
    }
}
