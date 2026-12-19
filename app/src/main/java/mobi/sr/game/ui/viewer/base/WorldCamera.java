package mobi.sr.game.ui.viewer.base;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;

/* JADX INFO: loaded from: classes3.dex */
public class WorldCamera {
    public static final float ACCELEROMETER_DATA_MAX_CHANGE = 0.01f;
    public static final float ACCELEROMETER_DATA_THRESHOLD = 0.01f;
    public static final float GRAVITY_FILTER_FACTOR = 0.1f;
    public static final float SCALE_COEFFICIENT_ACCELEROMETER_X = 0.02f;
    public static final float SCALE_COEFFICIENT_ACCELEROMETER_Y = -0.02f;
    private float accelerometerRange;
    private float accelerometerX;
    private float accelerometerY;
    private float gravityX;
    private float gravityY;
    private float worldX;
    private float worldY;
    public static final float Z_SCALE_COEFFICIENT = (float) (4.0d / Math.tan(Math.toRadians(65.0d)));
    private Matrix4 transform = new Matrix4();
    private Matrix4 origin = new Matrix4();
    private boolean useAccelerometer = false;
    private float worldHeight = 1.0f;
    private float worldWidth = 1.0f;

    public Matrix4 getTransformMatrix() {
        return this.transform;
    }

    public Matrix4 computeMatrix(WorldViewer viewer) {
        return computeMatrix(viewer, null, false);
    }

    public Matrix4 computeBaseMatrix(WorldViewer worldViewer) {
        return computeMatrix(worldViewer, null, true);
    }

    public Matrix4 computeMatrixForCar(WorldViewer viewer, CarEntity entity) {
        computeBaseMatrix(viewer);
        Vector2 origin = entity.getScaleOrigin();
        if (entity.isFlip()) {
            Vector2 position = entity.getPosition();
            this.transform.translate(position.x, position.y, 0.0f).scale(-1.0f, 1.0f, 1.0f).translate(-position.x, -position.y, 0.0f);
        }
        float scale = 1.0f / computeScaleFactor(entity.getZ());
        return this.transform.translate(origin.x, origin.y, 0.0f).scale(scale, scale, 0.0f).translate(-origin.x, (-origin.y) + (entity.getZ() * (1.0f / scale)), 0.0f);
    }

    protected Matrix4 computeMatrix(WorldViewer viewer, Matrix4 actorTransform, boolean base) {
        if (actorTransform == null) {
            actorTransform = base ? this.origin : viewer.computeTransform();
        }
        Matrix4 target = (actorTransform != null || base) ? this.transform : new Matrix4();
        target.set(actorTransform);
        target.translate(viewer.getX(), viewer.getY(), 0.0f);
        float farScaleX = viewer.getWidth() / this.worldWidth;
        float farScaleY = viewer.getHeight() / this.worldHeight;
        target.scale(farScaleX, farScaleY, 1.0f);
        target.translate(-this.worldX, -this.worldY, 0.0f);
        return target;
    }

    public float computeScaleFactor(float z) {
        return (Z_SCALE_COEFFICIENT * (z / this.worldWidth)) + 1.0f;
    }

    public void updateWorldSize(float width, float height) {
        if (width > 0.0f && height > 0.0f) {
            float prefHeight = this.worldHeight > 0.0f ? this.worldHeight : 4.5f;
            Vector2 scaleVector = Scaling.fillY.apply(0.0f, prefHeight, width, height);
            float scale = prefHeight / scaleVector.y;
            this.worldWidth = width * scale;
            this.worldHeight = height * scale;
            return;
        }
        this.worldWidth = 0.0f;
    }

    public float getWorldWidth() {
        return this.worldWidth;
    }

    public WorldCamera setWorldWidth(float worldWidth) {
        this.worldWidth = worldWidth;
        return this;
    }

    public float getWorldHeight() {
        return this.worldHeight;
    }

    public WorldCamera setWorldHeight(float worldHeight) {
        this.worldHeight = worldHeight;
        return this;
    }

    public float getWorldX() {
        return this.worldX;
    }

    public WorldCamera setWorldX(float worldX) {
        this.worldX = worldX + (this.useAccelerometer ? this.accelerometerY : 0.0f);
        return this;
    }

    public float getWorldY() {
        return this.worldY;
    }

    public WorldCamera setWorldY(float worldY) {
        this.worldY = worldY + (this.useAccelerometer ? this.accelerometerX : 0.0f);
        return this;
    }

    public float getWorldTop() {
        return this.worldY + this.worldHeight;
    }

    public float getWorldRight() {
        return this.worldX + this.worldWidth;
    }

    public void setWorldCenterX(float x) {
        setWorldX(x - (this.worldWidth * 0.5f));
    }

    public void setWorldCenterY(float y) {
        setWorldY(y - (this.worldHeight * 0.5f));
    }

    public Matrix4 getOrigin() {
        return this.origin;
    }

    public WorldCamera setOrigin(Matrix4 origin) {
        this.origin = origin;
        return this;
    }

    public boolean isUseAccelerometer() {
        return this.useAccelerometer;
    }

    public WorldCamera setUseAccelerometer(boolean useAccelerometer) {
        this.useAccelerometer = useAccelerometer;
        return this;
    }

    public void validatePosition(float minX, float maxX, float minY, float maxY) {
        if (Math.abs(minY) + Math.abs(maxY) != 0.0f) {
            if (this.worldY < minY) {
                this.worldY = minY;
            } else if (this.worldY + this.worldHeight > maxY) {
                this.worldY = maxY - this.worldHeight;
            }
        }
        if (Math.abs(minX) + Math.abs(maxX) != 0.0f) {
            if (this.worldX < minX) {
                this.worldX = minX;
            } else if (this.worldX + this.worldWidth > maxX) {
                this.worldX = maxX - this.worldWidth;
            }
        }
    }

    public void act(float delta) {
        if (this.useAccelerometer) {
            this.accelerometerRange = SRGame.getInstance().getPlatformApi().getPlatformSystemApi().getAccelerometerMaximumRange();
            float x = Gdx.input.getAccelerometerX();
            float y = Gdx.input.getAccelerometerY();
            handleAccelerometer(x, y);
        }
    }

    private void handleAccelerometer(float x, float y) {
        this.gravityX = (this.gravityX * 0.9f) + (0.1f * x);
        this.gravityY = (this.gravityY * 0.9f) + (0.1f * y);
        this.gravityX = MathUtils.clamp(this.gravityX, -10.0f, 10.0f);
        this.gravityY = MathUtils.clamp(this.gravityY, -10.0f, 10.0f);
        float x2 = this.gravityX;
        float y2 = this.gravityY;
        float deltaX = (x2 * 0.02f) - this.accelerometerX;
        float deltaY = (y2 * (-0.02f)) - this.accelerometerY;
        if (Math.abs(deltaX) > 0.01f) {
            this.accelerometerX += MathUtils.clamp(deltaX, -0.01f, 0.01f);
        }
        if (Math.abs(deltaY) > 0.01f) {
            this.accelerometerY += MathUtils.clamp(deltaY, -0.01f, 0.01f);
        }
    }
}
