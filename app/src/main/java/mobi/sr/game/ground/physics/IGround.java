package mobi.sr.game.ground.physics;

import mobi.sr.game.objects.IDestroyable;
import mobi.sr.game.objects.IObject;

/* JADX INFO: loaded from: classes3.dex */
public interface IGround extends IObject, IDestroyable {

    public enum GroundType {
        ENEMY,
        TRACK,
        DYNO,
        GARAGE
    }

    GroundType getGroundType();

    PointFloatArray getPolyline();
}
