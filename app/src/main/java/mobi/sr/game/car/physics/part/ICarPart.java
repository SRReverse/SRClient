package mobi.sr.game.car.physics.part;

import com.badlogic.gdx.math.Vector2;
import mobi.sr.game.car.physics.ICar;
import mobi.sr.game.utils.observer.IObservable;
import mobi.sr.game.world.WorldEvent;
import mobi.sr.logic.car.CarConfig;
import net.engio.mbassy.bus.MBassador;

/* JADX INFO: loaded from: classes3.dex */
public interface ICarPart extends IObservable {
    MBassador<WorldEvent> getBus();

    ICar getParent();

    Vector2 getPosition();

    boolean isReady();

    void restorePosition();

    void savePosition();

    void setReady(boolean z);

    void translate(Vector2 vector2);

    void update(float f);

    void updatePhysics(CarConfig carConfig);
}
