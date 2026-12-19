package mobi.sr.game.ui.viewer.base;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.ground.physics.IGround;
import mobi.sr.game.ground.physics.PointFloatArray;
import mobi.sr.game.objects.IObject;
import mobi.sr.game.objects.ObjectType;
import mobi.sr.game.world.WorldManager;

/* JADX INFO: loaded from: classes3.dex */
public abstract class Ground implements IObject, Disposable {
    public static final float DISTANCE_STOP = 10.0f;
    public static final float WALL_HEIGHT = 8.0f;
    private boolean disposed;
    protected IGround ground;
    protected final WorldViewer parent;

    public abstract void draw(PolygonBatch polygonBatch);

    public abstract void drawDebug(ShapeRenderer shapeRenderer);

    public abstract float getMaxCameraX();

    public abstract float getMaxCameraY();

    public abstract float getMinCameraX();

    public abstract float getMinCameraY();

    public abstract float getPrefCameraHeight();

    public abstract void update(float f);

    protected Ground(WorldViewer parent) {
        if (parent == null) {
            throw new IllegalArgumentException("parent cannot be null");
        }
        this.parent = parent;
        this.disposed = false;
        this.ground = attach();
    }

    public IGround attach() {
        return null;
    }

    public Ground setGround(IGround ground) {
        this.ground = ground;
        return this;
    }

    public boolean isDisposed() {
        return this.disposed;
    }

    public static void drawHorizontalTile(Batch batch, Texture texture, float x, float y, float offsetX, float width, float height, float tileWidth) {
        int startX = (int) (x / tileWidth);
        if (x < 0.0f) {
            startX--;
        }
        int count = MathUtils.ceil(((x + width) - (startX * tileWidth)) / tileWidth);
        for (int i = 0; i < count; i++) {
            batch.draw(texture, ((startX + i) * tileWidth) + offsetX, y, tileWidth, height);
        }
    }

    public static void drawOnWindowHorizontalTile(Batch batch, Texture texture, float winX, float winWidth, float tileY, float tileWidth, float tileHeight, float xfactor) {
        float winXreal = winX * xfactor;
        float winOffset = winX - winXreal;
        int startX = (int) (winXreal / tileWidth);
        if (winX < 0.0f) {
            startX--;
        }
        int count = MathUtils.ceil(((winXreal + winWidth) - (startX * tileWidth)) / tileWidth);
        for (int i = 0; i < count; i++) {
            batch.draw(texture, ((startX + i) * tileWidth) + winOffset, tileY, tileWidth, tileHeight);
        }
    }

    public void dispose() {
        if (this.disposed) {
            throw new IllegalStateException("ground was disposed");
        }
        WorldManager.getInstance().destroyGround();
        this.ground = null;
        this.disposed = true;
        this.parent.onDisposed(this);
    }

    public PointFloatArray getPolyline() {
        return null;
    }

    public float getYOnLine(float x) {
        int size;
        PointFloatArray polyline = getPolyline();
        if (polyline == null || (size = polyline.getPointCount()) == 0) {
            return 0.0f;
        }
        if (size == 1) {
            return polyline.getY(0);
        }
        float x0 = polyline.getX(0);
        if (x <= x0) {
            return polyline.getY(0);
        }
        for (int i = 1; i < size; i++) {
            float x1 = polyline.getX(i - 1);
            float x2 = polyline.getX(i);
            if (x >= x1 && x <= x2) {
                float y1 = polyline.getY(i - 1);
                float y2 = polyline.getY(i);
                return MathUtils.lerp(y1, y2, (x2 - x) / (x2 - x1));
            }
        }
        return polyline.getLastY();
    }

    public WorldViewer getParent() {
        return this.parent;
    }

    @Override // mobi.sr.game.objects.IObject
    public final ObjectType getType() {
        return ObjectType.GROUND;
    }

    public static void drawOnLine(PolygonBatch batch, PointFloatArray polyline, Texture texture, float x, float y, float width, float height) {
        drawOnLine(batch, polyline, texture, x, y, width, height, 0.0f, 1.0f, 1.0f, 0.0f);
    }

    public static void drawOnLine(PolygonBatch batch, PointFloatArray polyline, TextureRegion region, float x, float y, float width, float height) {
        drawOnLine(batch, polyline, region.getTexture(), x, y, width, height, region.getU(), region.getU2(), region.getV2(), region.getV());
    }

    public static void drawOnLine(PolygonBatch batch, PointFloatArray polyline, Texture texture, float x, float y, float width, float height, float u1, float u2, float v1, float v2) {
        int count;
        float cy;
        float nx;
        float ny;
        if (polyline != null && (count = polyline.getPointCount()) >= 2) {
            float[] line = polyline.items;
            int index = -1;
            float x0 = line[0];
            float y0 = line[1];
            float xl = line[(count * 2) - 2];
            float yl = line[(count * 2) - 1];
            if (x <= x0) {
                index = -1;
            } else if (x >= xl) {
                index = count - 2;
            } else {
                for (int i = 0; i < count - 1; i++) {
                    float x1 = line[i * 2];
                    float x2 = line[(i * 2) + 2];
                    if (x >= x1 && x <= x2) {
                        float f = line[(i * 2) + 1];
                        float f2 = line[(i * 2) + 3];
                        index = i;
                        break;
                    }
                }
            }
            float cx = x;
            if (index == -1) {
                cy = y0;
            } else if (index == count - 1) {
                cy = yl;
            } else {
                float sx1 = line[index * 2];
                float sy1 = line[(index * 2) + 1];
                float sx2 = line[(index * 2) + 2];
                float sy2 = line[(index * 2) + 3];
                float progress = (cx - sx1) / (sx2 - sx1);
                if (progress < 0.0f) {
                    progress = 0.0f;
                } else if (progress > 1.0f) {
                    progress = 1.0f;
                }
                cy = sy1 + ((sy2 - sy1) * progress);
            }
            do {
                if (index == count - 1) {
                    nx = x + width;
                    ny = yl;
                } else {
                    float xi1 = line[(index + 1) * 2];
                    float yi1 = line[((index + 1) * 2) + 1];
                    if (x + width <= xi1) {
                        nx = x + width;
                        ny = cy + (((yi1 - cy) * (nx - cx)) / (xi1 - cx));
                    } else {
                        nx = xi1;
                        ny = yi1;
                    }
                    index++;
                }
                float pu1 = u1 + ((u2 - u1) * ((cx - x) / width));
                float pu2 = u1 + ((u2 - u1) * ((nx - x) / width));
                batch.draw(texture, cx, cy + y, cx, cy + y + height, nx, ny + y + height, nx, ny + y, pu1, v1, pu2, v2);
                cx = nx;
                cy = ny;
            } while (cx < x + width);
        }
    }
}
