package mobi.sr.game.car.physics.part;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import mobi.sr.game.car.physics.ICar;
import mobi.sr.game.world.WorldEvent;
import mobi.sr.logic.car.CarConfig;
import net.engio.mbassy.bus.MBassador;

/* JADX INFO: loaded from: classes3.dex */
public class FrontSuspension extends Suspension {
    public FrontSuspension(World world, ICar parent, MBassador<WorldEvent> bus) {
        super(world, parent, bus);
    }

    @Override // mobi.sr.game.car.physics.part.Suspension, mobi.sr.game.car.physics.part.ICarPart
    public void updatePhysics(CarConfig config) {
        super.updatePhysics(config);
        Vector2 chassisPoint = getParent().getChassis().getFrontPointSuspension();
        super.createJoint(chassisPoint, getParent().getFrontWheel());
    }
}
