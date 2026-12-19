package mobi.sr.game.objects;

import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.utils.DelayedRemovalArray;
import mobi.sr.game.ui.viewer.base.GroundObjectEntity;

/* JADX INFO: loaded from: classes3.dex */
public class GroundObjectsList {
    private final DelayedRemovalArray<GroundObjectEntity> objects = new DelayedRemovalArray<>();

    public void add(GroundObjectEntity object) {
        if (object == null) {
            throw new IllegalArgumentException("object cannot be null");
        }
        this.objects.add(object);
    }

    public void remove(GroundObjectEntity object) {
        if (object == null) {
            throw new IllegalArgumentException("effect cannot be null");
        }
        this.objects.removeValue(object, true);
    }

    public void clear() {
        this.objects.clear();
    }

    public void update(float delta) {
        this.objects.begin();
        int size = this.objects.size;
        for (int i = 0; i < size; i++) {
            GroundObjectEntity object = this.objects.get(i);
            object.update(delta);
        }
        this.objects.end();
    }

    public void drawBack(PolygonBatch batch) {
        int size = this.objects.size;
        for (int i = 0; i < size; i++) {
            this.objects.get(i).drawBack(batch);
        }
    }

    public void drawFront(PolygonBatch batch) {
        int size = this.objects.size;
        for (int i = 0; i < size; i++) {
            this.objects.get(i).drawFront(batch);
        }
    }

    public int getSize() {
        return this.objects.size;
    }
}
