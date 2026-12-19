package mobi.sr.game.ui.menu.dyno;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.Disposable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import mobi.square.graphics.GLUtils;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.dyno.DynoSpeed;
import mobi.sr.logic.dyno.DynoSpeedPoint;
import mobi.sr.logic.dyno.DynoTest;
import mobi.sr.logic.dyno.DynoTestPoint;

/* JADX INFO: loaded from: classes3.dex */
public class GraphRenderer extends Actor implements Disposable {
    public static final int SPEED_COORDINATES = 2;
    public static final int TORQUE_COORDINATES = 1;
    private Image background;
    private FrameBuffer buffer;
    private OrthographicCamera camera;
    private float height;
    private boolean isReady;
    private float maxHp;
    private int maxRpm;
    private float maxSpeed;
    private float maxTq;
    private float pixHp;
    private float pixRpm;
    private float pixSpeed;
    private float pixTq;
    private ShapeRenderer renderer;
    private float width;
    private static final String TAG = GraphRenderer.class.getSimpleName();
    private Vector2 lastPointHp = new Vector2();
    private Vector2 lastPointTq = new Vector2();
    private Vector2 lastPointSpeed = new Vector2();
    private Vector2 newPointHp = new Vector2();
    private Vector2 newPointTq = new Vector2();
    private Vector2 newPointSpeed = new Vector2();
    private int recordedRpm = 0;
    private static final Color HP_COLOR = Color.valueOf("00fe96");
    private static final Color TORQUE_COLOR = Color.valueOf("ee7af9");
    private static final Color LINE_COLOR = Color.valueOf("65e3fa");
    private static final Color[] GEAR_COLOR = {Color.RED, Color.GREEN, Color.CORAL, Color.CYAN, Color.FOREST, Color.GOLD, Color.MAGENTA};
    private Color HP_COLOR_A = Color.valueOf("00fe96");
    private Color TORQUE_COLOR_A = Color.valueOf("ee7af9");
    private Color LINE_COLOR_A = Color.valueOf("65e3fa");

    GraphRenderer(float width, float height) {
        this.isReady = false;
        this.width = width;
        this.height = height;
        this.isReady = false;
        this.HP_COLOR_A.a = 0.5f;
        this.TORQUE_COLOR_A.a = 0.5f;
        this.LINE_COLOR_A.a = 0.2f;
        this.camera = new OrthographicCamera(width, height);
        this.camera.setToOrtho(true, width, height);
        this.camera.update();
    }

    public static GraphRenderer newInstance(float width, float height) {
        GraphRenderer instance = new GraphRenderer(width, height);
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (this.background != null) {
            this.background.setBounds(getX(), getY(), getWidth(), getHeight());
            this.background.draw(batch, parentAlpha);
        }
        if (isReady()) {
            Texture texture = getTexure();
            batch.draw(texture, getX(), getY(), getWidth(), getHeight());
        }
    }

    public void setup(int maxRpm, float maxHp, float maxTq, float maxSpeed) {
        this.maxRpm = maxRpm;
        this.maxHp = maxHp;
        this.maxTq = maxTq;
        this.maxSpeed = maxSpeed;
        if (maxRpm <= 0 || maxHp <= 0.0f || maxTq <= 0.0f || maxSpeed <= 0.0f) {
            throw new IllegalArgumentException("Invalid parameters: (rpm, hp, tq, speed)" + maxRpm + ", " + maxHp + ", " + maxTq + ", " + maxSpeed);
        }
        this.pixRpm = this.width / maxRpm;
        this.pixHp = (this.height / maxHp) * 0.9f;
        this.pixTq = (this.height / maxTq) * 0.75f;
        this.pixSpeed = (this.height / maxSpeed) * 0.9f;
        setupRenderer();
        this.lastPointHp.setZero();
        this.lastPointTq.setZero();
        this.lastPointSpeed.setZero();
        this.newPointHp.setZero();
        this.newPointTq.setZero();
        this.newPointSpeed.setZero();
        this.recordedRpm = 0;
    }

    public void drawCoordinates(int coordinatesType) {
        switch (coordinatesType) {
            case 1:
                drawCoordinates(this.pixRpm, this.pixTq, 1000, 50);
                break;
            case 2:
                drawCoordinates(this.pixRpm, this.pixSpeed, 1000, 50);
                break;
        }
    }

    public void drawTest(DynoTest test, boolean alpha) {
        if (test != null) {
            Color hpColor = alpha ? this.HP_COLOR_A : HP_COLOR;
            Color tqColor = alpha ? this.TORQUE_COLOR_A : TORQUE_COLOR;
            drawTest(test, hpColor, true, tqColor, true);
        }
    }

    public void drawTest(DynoTest test, Color hpColor, boolean hpDraw, Color tqColor, boolean tqDraw) {
        if (test != null) {
            List<DynoTestPoint> hpPoints = test.getHpPoints();
            List<DynoTestPoint> torquePoints = test.getTorquePoints();
            Collections.sort(hpPoints, new Comparator<DynoTestPoint>() { // from class: mobi.sr.game.ui.menu.dyno.GraphRenderer.1
                @Override // java.util.Comparator
                public int compare(DynoTestPoint o1, DynoTestPoint o2) {
                    if (o1.getRpm() > o2.getRpm()) {
                        return 1;
                    }
                    return o1.getRpm() < o2.getRpm() ? -1 : 0;
                }
            });
            Collections.sort(torquePoints, new Comparator<DynoTestPoint>() { // from class: mobi.sr.game.ui.menu.dyno.GraphRenderer.2
                @Override // java.util.Comparator
                public int compare(DynoTestPoint o1, DynoTestPoint o2) {
                    if (o1.getRpm() > o2.getRpm()) {
                        return 1;
                    }
                    return o1.getRpm() < o2.getRpm() ? -1 : 0;
                }
            });
            this.buffer.begin();
            this.renderer.begin(ShapeRenderer.ShapeType.Line);
            Vector2 firstPoint = null;
            Vector2 secondPoint = new Vector2();
            if (hpDraw) {
                this.renderer.setColor(hpColor);
                for (DynoTestPoint point : hpPoints) {
                    if (firstPoint == null) {
                        firstPoint = new Vector2();
                        firstPoint.set(point.getRpm() * this.pixRpm, point.getValue() * this.pixHp);
                    } else {
                        secondPoint.set(point.getRpm() * this.pixRpm, point.getValue() * this.pixHp);
                        this.renderer.line(firstPoint, secondPoint);
                        firstPoint.set(secondPoint);
                    }
                }
            }
            Vector2 firstPoint2 = null;
            Vector2 secondPoint2 = new Vector2();
            if (tqDraw) {
                this.renderer.setColor(tqColor);
                for (DynoTestPoint point2 : torquePoints) {
                    if (firstPoint2 == null) {
                        firstPoint2 = new Vector2();
                        firstPoint2.set(point2.getRpm() * this.pixRpm, point2.getValue() * this.pixTq);
                    } else {
                        secondPoint2.set(point2.getRpm() * this.pixRpm, point2.getValue() * this.pixTq);
                        this.renderer.line(firstPoint2, secondPoint2);
                        firstPoint2.set(secondPoint2);
                    }
                }
            }
            this.renderer.end();
            this.buffer.end();
        }
    }

    public void drawTest(DynoSpeed test, boolean alpha, boolean maxLines) {
        if (test != null) {
            Color color = alpha ? this.TORQUE_COLOR_A : TORQUE_COLOR;
            List<DynoSpeedPoint> points = new ArrayList<>(test.getPoints().values());
            Collections.sort(points, new Comparator<DynoSpeedPoint>() { // from class: mobi.sr.game.ui.menu.dyno.GraphRenderer.3
                @Override // java.util.Comparator
                public int compare(DynoSpeedPoint o1, DynoSpeedPoint o2) {
                    if (o1.getGear() > o2.getGear()) {
                        return 1;
                    }
                    return o1.getGear() < o2.getGear() ? -1 : 0;
                }
            });
            this.buffer.begin();
            this.renderer.begin(ShapeRenderer.ShapeType.Line);
            for (DynoSpeedPoint point : points) {
                float startRpm = point.getStartRpm() * this.pixRpm;
                float endRpm = point.getEndRpm() * this.pixRpm;
                float startSpeed = point.getStartSpeed() * this.pixSpeed;
                float endSpeed = point.getEndSpeed() * this.pixSpeed;
                this.renderer.setColor(color);
                this.renderer.line(startRpm, startSpeed, endRpm, endSpeed);
            }
            this.renderer.end();
            this.buffer.end();
        }
    }

    public void drawDynoOnline(int rpm, float hp, float tq) {
        if (isReady()) {
            float newRpm = rpm * this.pixRpm;
            float newHp = hp * this.pixHp;
            float newTq = tq * this.pixTq;
            this.newPointHp.set(newRpm, newHp);
            this.newPointTq.set(newRpm, newTq);
            this.buffer.begin();
            this.renderer.begin(ShapeRenderer.ShapeType.Line);
            if (this.lastPointHp.isZero()) {
                this.lastPointHp.set(this.newPointHp);
            } else if (this.lastPointHp.dst(this.newPointHp) > this.pixRpm * 100.0f) {
                this.renderer.setColor(HP_COLOR);
                this.renderer.line(this.lastPointHp, this.newPointHp);
                this.lastPointHp.set(this.newPointHp);
            }
            if (this.lastPointTq.isZero()) {
                this.lastPointTq.set(this.newPointTq);
            } else if (this.lastPointTq.dst(this.newPointTq) > this.pixRpm * 100.0f) {
                this.renderer.setColor(TORQUE_COLOR);
                this.renderer.line(this.lastPointTq, this.newPointTq);
                this.lastPointTq.set(this.newPointTq);
            }
            this.renderer.end();
            this.buffer.end();
            if (rpm - this.recordedRpm >= 500) {
                this.recordedRpm = rpm;
                this.buffer.begin();
                this.renderer.begin(ShapeRenderer.ShapeType.Filled);
                this.renderer.setColor(HP_COLOR);
                this.renderer.box(newRpm - 1.0f, newHp - 1.0f, 0.0f, 4.0f, 4.0f, 0.0f);
                this.renderer.setColor(TORQUE_COLOR);
                this.renderer.box(newRpm - 1.0f, newTq - 1.0f, 0.0f, 4.0f, 4.0f, 0.0f);
                this.renderer.end();
                this.buffer.end();
            }
        }
    }

    public void drawSpeedOnline(int gear, int rpm0, float speed0, int rpm1, float speed1) {
        float newRpm0 = rpm0 * this.pixRpm;
        float newSpeed0 = speed0 * this.pixSpeed;
        float newRpm1 = rpm1 * this.pixRpm;
        float newSpeed1 = speed1 * this.pixSpeed;
        this.buffer.begin();
        this.renderer.begin(ShapeRenderer.ShapeType.Line);
        this.renderer.setColor(HP_COLOR);
        this.renderer.line(newRpm0, newSpeed0, newRpm1, newSpeed1);
        this.lastPointSpeed.set(this.newPointSpeed);
        this.renderer.end();
        this.buffer.end();
    }

    public void drawSpeedOnline(int gear, int rpm, float speed) {
        float newRpm = rpm * this.pixRpm;
        float newSpeed = speed * this.pixSpeed;
        this.newPointSpeed.set(newRpm, newSpeed);
        if (this.lastPointSpeed.dst(this.newPointSpeed) > 100.0f * this.pixRpm) {
            this.buffer.begin();
            this.renderer.begin(ShapeRenderer.ShapeType.Line);
            this.renderer.setColor(Color.GREEN);
            this.renderer.line(this.lastPointSpeed, this.newPointSpeed);
            this.lastPointSpeed.set(this.newPointSpeed);
            this.renderer.end();
            this.buffer.end();
        }
    }

    public void drawTorqueOnline(int rpm, float tq) {
        float newRpm = rpm * this.pixRpm;
        float newTq = tq * this.pixTq;
        this.buffer.begin();
        this.renderer.begin(ShapeRenderer.ShapeType.Point);
        this.renderer.setColor(TORQUE_COLOR);
        this.renderer.point(newRpm, newTq, 0.0f);
        this.renderer.end();
        this.buffer.end();
    }

    private void setupRenderer() {
        if (this.buffer == null) {
            this.buffer = SRGame.getInstance().newFrameBuffer(Pixmap.Format.RGBA8888, (int) this.width, (int) this.height);
        }
        if (this.renderer == null) {
            this.renderer = new ShapeRenderer();
        }
        this.renderer.setProjectionMatrix(this.camera.projection);
        this.renderer.setTransformMatrix(this.camera.view);
        this.buffer.begin();
        this.renderer.begin(ShapeRenderer.ShapeType.Line);
        GLUtils.glClear();
        this.renderer.end();
        this.buffer.end();
        this.isReady = true;
    }

    private void drawCoordinates(float pixX, float pixY, int stepX, int stepY) {
        if (isReady()) {
            this.buffer.begin();
            this.renderer.begin(ShapeRenderer.ShapeType.Line);
            this.renderer.setColor(this.LINE_COLOR_A);
            int i = 0;
            float x = 0.0f;
            float y1 = this.height;
            while (x <= this.width) {
                x = i * pixX;
                this.renderer.line(x, 0.0f, x, y1);
                i += stepX;
            }
            int i2 = 0;
            float y = 0.0f;
            while (y <= this.height) {
                y = i2 * pixY;
                this.renderer.line(0.0f, y, this.width, y);
                i2 += stepY;
            }
            this.renderer.setColor(LINE_COLOR);
            this.renderer.line(1.0f, 0.0f, 1.0f, this.height);
            this.renderer.line(this.width, 0.0f, this.width, this.height);
            this.renderer.line(0.0f, this.height - 1.0f, this.width, this.height - 1.0f);
            this.renderer.line(0.0f, 0.0f, this.width, 0.0f);
            this.renderer.end();
            this.buffer.end();
        }
    }

    public Texture getTexure() {
        if (this.buffer == null) {
            return null;
        }
        return this.buffer.getColorBufferTexture();
    }

    public boolean isReady() {
        return this.isReady;
    }

    public float getPixRpm() {
        return this.pixRpm;
    }

    public float getPixTq() {
        return this.pixTq;
    }

    public float getPixSpeed() {
        return this.pixSpeed;
    }

    public Image getBackground() {
        return this.background;
    }

    public void setBackground(Image background) {
        this.background = background;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.isReady = false;
        if (this.buffer != null) {
            SRGame.getInstance().disposeFrameBuffer(this.buffer);
            this.buffer = null;
        }
        if (this.renderer != null) {
            this.renderer.dispose();
            this.renderer = null;
        }
    }
}
