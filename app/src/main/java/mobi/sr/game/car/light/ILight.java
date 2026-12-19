package mobi.sr.game.car.light;

import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.car.base.IRender;
import mobi.sr.game.car.base.IUpdatable;

/* JADX INFO: loaded from: classes3.dex */
public interface ILight extends IUpdatable, IRender, Disposable {
    @Override // mobi.sr.game.car.base.IRender
    void draw(PolygonBatch polygonBatch);

    @Override // mobi.sr.game.car.base.IRender
    void drawDebug(ShapeRenderer shapeRenderer);
}
