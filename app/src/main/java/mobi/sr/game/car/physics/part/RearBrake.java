package mobi.sr.game.car.physics.part;

import com.badlogic.gdx.physics.box2d.World;
import mobi.sr.game.car.physics.ICar;
import mobi.sr.game.world.WorldEvent;
import mobi.sr.logic.car.CarConfig;
import net.engio.mbassy.bus.MBassador;

/* JADX INFO: loaded from: classes3.dex */
public class RearBrake extends Brake {
    public RearBrake(World world, ICar parent, MBassador<WorldEvent> bus) {
        super(world, parent, bus);
    }

    @Override // mobi.sr.game.car.physics.part.Brake, mobi.sr.game.car.physics.part.ICarPart
    public void update(float delta) {
        super.update(delta);
    }

    @Override // mobi.sr.game.car.physics.part.Brake, mobi.sr.game.car.physics.part.ICarPart
    public void updatePhysics(CarConfig config) {
        super.calculate(config, false);
        super.updatePhysics(config);
        super.createJoint(getParent().getRearWheel());
    }

    @Override // mobi.sr.game.car.physics.part.Brake, mobi.sr.game.car.physics.part.IBrake
    public float brake(float force) {
        super.brake(force);
        getParent().getRearWheel().applyBreakingForce(force);
        return force;
    }

    @Override // mobi.sr.game.car.physics.part.Brake, mobi.sr.game.car.physics.part.IBrake
    public void setHandBrake(boolean isHandBrake) {
        super.setHandBrake(isHandBrake);
        getParent().getRearWheel().handBrake(isHandBrake);
    }
}
