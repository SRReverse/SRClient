package mobi.sr.game.ui.viewer.base;

import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import mobi.sr.game.car.render.CarRender;

/* JADX INFO: loaded from: classes3.dex */
public class CarBounds {
    private static final Matrix4 mat4 = new Matrix4();
    private static final Vector2 vec2 = new Vector2();
    private static final Vector3 vec3 = new Vector3();
    public final Vector2 position = new Vector2();
    public final Vector2 center = new Vector2();
    public final Vector2 p0 = new Vector2();
    public final Vector2 p1 = new Vector2();
    public final Vector2 p2 = new Vector2();
    public final Vector2 p3 = new Vector2();
    public float width = 0.0f;
    public float height = 0.0f;
    public float rotation = 0.0f;
    public float left = 0.0f;
    public float right = 0.0f;
    public float top = 0.0f;
    public float bottom = 0.0f;
    public float originX = 0.0f;
    public float originY = 0.0f;

    public static void compute(CarBounds bounds, CarEntity entity, boolean isWithUpgrades) {
        if (entity == null) {
            throw new IllegalArgumentException("entity cannot be null");
        }
        CarRender render = entity.getCarRender();
        Vector2 position = entity.getPosition();
        float scale = 1.0f / entity.getViewer().getWorldCamera().computeScaleFactor(entity.getZ());
        mat4.set(entity.getViewer().getWorldCamera().computeMatrix(entity.getViewer()));
        vec2.set(entity.getScaleOrigin());
        mat4.translate(vec2.x, vec2.y, 0.0f);
        mat4.scale(scale, scale, 0.0f);
        mat4.translate(-vec2.x, (-vec2.y) + ((1.0f / scale) * entity.getZ()), 0.0f);
        float rotation = entity.getRotation() * 57.295776f;
        vec3.set(position, 0.0f);
        vec3.prj(mat4);
        bounds.position.x = vec3.x;
        bounds.position.y = vec3.y;
        vec2.x = -render.getOriginX();
        vec2.y = -render.getOriginY();
        vec2.rotate(rotation);
        vec2.add(position);
        vec3.set(vec2, 0.0f);
        vec3.prj(mat4);
        bounds.p0.x = vec3.x;
        bounds.p0.y = vec3.y;
        vec2.x = -render.getOriginX();
        vec2.y = (-render.getOriginY()) + render.getHeight();
        vec2.rotate(rotation);
        vec2.add(position);
        vec3.set(vec2, 0.0f);
        vec3.prj(mat4);
        bounds.p1.x = vec3.x;
        bounds.p1.y = vec3.y;
        vec2.x = (-render.getOriginX()) + render.getWidth();
        vec2.y = (-render.getOriginY()) + render.getHeight();
        vec2.rotate(rotation);
        vec2.add(position);
        vec3.set(vec2, 0.0f);
        vec3.prj(mat4);
        bounds.p2.x = vec3.x;
        bounds.p2.y = vec3.y;
        vec2.x = (-render.getOriginX()) + render.getWidth();
        vec2.y = -render.getOriginY();
        vec2.rotate(rotation);
        vec2.add(position);
        vec3.set(vec2, 0.0f);
        vec3.prj(mat4);
        bounds.p3.x = vec3.x;
        bounds.p3.y = vec3.y;
        bounds.center.set(bounds.p0);
        bounds.center.add(bounds.p2);
        bounds.center.scl(0.5f);
        vec2.set(bounds.p3);
        vec2.sub(bounds.p0);
        bounds.width = vec2.len();
        bounds.rotation = vec2.isZero() ? 0.0f : vec2.angle();
        vec2.set(bounds.p1);
        vec2.sub(bounds.p0);
        bounds.height = vec2.len();
        bounds.left = min(bounds.p0.x, bounds.p1.x, bounds.p2.x, bounds.p3.x);
        bounds.right = max(bounds.p0.x, bounds.p1.x, bounds.p2.x, bounds.p3.x);
        bounds.bottom = min(bounds.p0.y, bounds.p1.y, bounds.p2.y, bounds.p3.y);
        bounds.top = max(bounds.p0.y, bounds.p1.y, bounds.p2.y, bounds.p3.y);
        if (render.getWidth() > 0.0f) {
            bounds.originX = render.getOriginX() / render.getWidth();
            bounds.originX *= bounds.width;
        } else {
            bounds.originX = 0.0f;
        }
        if (render.getHeight() > 0.0f) {
            bounds.originY = render.getOriginY() / render.getHeight();
            bounds.originY *= bounds.height;
        } else {
            bounds.originY = 0.0f;
        }
    }

    private static float min(float a, float b, float c, float d) {
        float e = a < b ? a : b;
        float f = c < d ? c : d;
        if (e < f) {
            return e;
        }
        return f;
    }

    private static float max(float a, float b, float c, float d) {
        float e = a > b ? a : b;
        float f = c > d ? c : d;
        if (e > f) {
            return e;
        }
        return f;
    }

    public String toString() {
        return String.format("(x: %f; y: %f; width: %f; height: %f; rotation: %f)", Float.valueOf(this.center.x), Float.valueOf(this.center.y), Float.valueOf(this.width), Float.valueOf(this.height), Float.valueOf(this.rotation));
    }
}
