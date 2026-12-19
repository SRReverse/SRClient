package mobi.sr.game.car.light;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ReflectionPool;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.render.CarRender;
import mobi.sr.game.ground.physics.PointFloatArray;
import mobi.sr.game.ui.viewer.base.CarEntity;
import mobi.sr.game.ui.viewer.base.Ground;
import mobi.sr.game.ui.viewer.base.WorldViewer;
import mobi.sr.game.utils.SRUtils;

/* JADX INFO: loaded from: classes3.dex */
public class Light implements ILight {
    private static final float EPSILON = 1.0E-4f;
    private static final float SHADING_HEIGHT = 0.1f;
    private CarEntity entity;
    private TextureRegion region;
    private WorldViewer viewer;
    private static final Color COLOR_A = new Color();
    private static final Color COLOR_B = new Color();
    private static final Vector2 tmp1 = new Vector2();
    private static final Vector2 tmp2 = new Vector2();
    private static final Vector2 tmp3 = new Vector2();
    private Vector2 position = new Vector2();
    private Vector2 positionTop = new Vector2();
    private Vector2 positionFront = new Vector2();
    private Vector2 positionBottom = new Vector2();
    private Vector2[] positions = {this.position, this.positionTop, this.positionFront, this.positionBottom};
    private float rotation = 0.0f;
    private float angleTop = 60.0f;
    private float angleBottom = 30.0f;
    private float length = 9.0f;
    private boolean intersected = false;
    private Vector2 point1 = new Vector2();
    private Vector2 point2 = new Vector2();
    private int indexLeft = -1;
    private int indexRight = -1;
    private Array<LightPoint> points = new Array<>();
    private Array<LightPoint> touches = new Array<>();
    private ReflectionPool<LightPoint> pool = new ReflectionPool<>(LightPoint.class);
    private final Vector2 p1 = new Vector2();
    private final Vector2 p2 = new Vector2();
    private final Vector2 intersect = new Vector2();

    Light(WorldViewer viewer, CarEntity entity, TextureRegion region) {
        this.viewer = viewer;
        this.entity = entity;
        this.region = new TextureRegion(region);
    }

    public Vector2 getPosition() {
        return this.position;
    }

    public void setPosition(float x, float y) {
        this.position.set(x, y);
    }

    public float getRotation() {
        return this.rotation;
    }

    public void setRotation(float rotation) {
        this.rotation = rotation;
    }

    private void updatePositions() {
        this.positionTop.set(this.length, 0.0f);
        this.positionTop.rotate(this.rotation + this.angleTop);
        this.positionTop.add(this.position);
        this.positionFront.set(this.length, 0.0f);
        this.positionFront.rotate(this.rotation);
        this.positionFront.add(this.position);
        this.positionBottom.set(this.length, 0.0f);
        this.positionBottom.rotate(this.rotation - this.angleBottom);
        this.positionBottom.add(this.position);
    }

    private static boolean intersectLightRay(PointFloatArray polyline, int il, int ir, Vector2 light1, Vector2 light2, Vector2 out) {
        boolean intersected = false;
        int i = il;
        while (i <= ir) {
            if (i < 0) {
                i = 0;
            }
            int i1 = i;
            int i2 = i + 1;
            tmp1.set(polyline.getX(i1), polyline.getY(i1));
            tmp2.set(polyline.getX(i2), polyline.getY(i2));
            if (Intersector.intersectSegments(tmp1, tmp2, light1, light2, tmp3)) {
                if (!intersected) {
                    intersected = true;
                    out.set(tmp3);
                } else if (Vector2.len2(tmp3.x - light1.x, tmp3.y - light1.y) < Vector2.len2(out.x - light1.x, out.y - light1.y)) {
                    out.set(tmp3);
                }
            }
            i++;
        }
        return intersected;
    }

    private void findLightBounds() {
        Ground ground = this.viewer.getGround();
        PointFloatArray polyline = ground.getPolyline();
        if (polyline.getPointCount() == 0) {
            this.intersected = false;
            return;
        }
        float minX = this.positions[0].x;
        float maxX = this.positions[0].x;
        for (int i = 1; i < this.positions.length; i++) {
            float x = this.positions[i].x;
            if (x < minX) {
                minX = x;
            }
            if (x > maxX) {
                maxX = x;
            }
        }
        int indexLeft = polyline.findLeftNumber(minX);
        int indexRight = polyline.findLeftNumber(maxX);
        boolean intersected = intersectLightRay(polyline, indexLeft, indexRight, this.position, this.positionTop, this.point1);
        if (!intersected && !(intersected = intersectLightRay(polyline, indexLeft, indexRight, this.positionTop, this.positionFront, this.point1)) && !(intersected = intersectLightRay(polyline, indexLeft, indexRight, this.positionFront, this.positionBottom, this.point1))) {
            intersected = intersectLightRay(polyline, indexLeft, indexRight, this.positionBottom, this.position, this.point1);
        }
        if (!intersected || intersectLightRay(polyline, indexLeft, indexRight, this.position, this.positionBottom, this.point2) || intersectLightRay(polyline, indexLeft, indexRight, this.positionBottom, this.positionFront, this.point2) || !intersectLightRay(polyline, indexLeft, indexRight, this.positionFront, this.positionTop, this.point2)) {
        }
        if (this.point1.x > this.point2.x) {
            tmp1.set(this.point2);
            this.point2.set(this.point1);
            this.point1.set(tmp1);
        }
        this.indexLeft = polyline.findLeftNumber(this.point1.x);
        this.indexRight = polyline.findLeftNumber(this.point2.x);
        this.intersected = intersected;
    }

    private void findLightPoints() {
        if (this.intersected) {
            Ground ground = this.viewer.getGround();
            PointFloatArray polyline = ground.getPolyline();
            this.pool.freeAll(this.points);
            this.points.size = 0;
            LightPoint point = this.pool.obtain();
            point.set(this.point1);
            point.index = -1;
            this.points.add(point);
            for (int i = this.indexLeft + 1; i <= this.indexRight; i++) {
                LightPoint point2 = this.pool.obtain();
                point2.set(polyline.getX(i), polyline.getY(i));
                point2.index = i;
                this.points.add(point2);
            }
            LightPoint point3 = this.pool.obtain();
            point3.set(this.point2);
            point3.index = -1;
            this.points.add(point3);
        }
    }

    private void computeLightPoints() {
        boolean needNext;
        int add;
        int start;
        int end;
        Vector2 pl;
        Vector2 pr;
        Vector2 pl2;
        Vector2 pr2;
        if (this.intersected) {
            Ground ground = this.viewer.getGround();
            PointFloatArray polyline = ground.getPolyline();
            Vector2 p1 = this.p1;
            Vector2 p2 = this.p2;
            Vector2 intersect = this.intersect;
            int iLeft = this.indexLeft;
            int iRight = this.indexRight;
            this.touches.size = 0;
            for (int i = 0; i < this.points.size; i++) {
                LightPoint point = this.points.get(i);
                int j = iLeft;
                while (true) {
                    if (j <= iRight) {
                        int j1 = j;
                        int j2 = j + 1;
                        p1.set(polyline.getX(j1), polyline.getY(j1));
                        p2.set(polyline.getX(j2), polyline.getY(j2));
                        if (!Intersector.intersectSegments(this.position, point, p1, p2, intersect) || point.epsilonEquals(intersect, EPSILON)) {
                            j++;
                        } else {
                            point.type = LightPoint.LightPointType.SHADING;
                            break;
                        }
                    } else {
                        point.type = LightPoint.LightPointType.LIGHT;
                        Vector2 lightRayStart = this.position;
                        LightPoint lightRayEnd = point;
                        do {
                            needNext = false;
                            int pointIndex = lightRayEnd.index;
                            if (pointIndex != -1 && pointIndex > iLeft && pointIndex < iRight) {
                                p1.set(polyline.getX(pointIndex - 1), polyline.getY(pointIndex - 1));
                                p2.set(polyline.getX(pointIndex + 1), polyline.getY(pointIndex + 1));
                                if (Intersector.intersectLines(this.position, lightRayEnd, p1, p2, intersect) && (intersect.x < p1.x + EPSILON || intersect.x > p2.x - EPSILON)) {
                                    lightRayEnd.type = LightPoint.LightPointType.TOUCH;
                                    float direction = lightRayEnd.x - lightRayStart.x;
                                    if (direction == 0.0f) {
                                        break;
                                    }
                                    if (direction > 0.0f) {
                                        add = 1;
                                        start = pointIndex + 1;
                                        end = iRight;
                                    } else {
                                        add = -1;
                                        start = pointIndex - 2;
                                        end = iLeft;
                                    }
                                    boolean intersected = false;
                                    for (int j3 = start; (end - j3) * add > 0; j3 += add) {
                                        int j4 = j3;
                                        int j5 = j3 + 1;
                                        p1.set(polyline.getX(j4), polyline.getY(j4));
                                        p2.set(polyline.getX(j5), polyline.getY(j5));
                                        if (Intersector.intersectLines(lightRayStart, lightRayEnd, p1, p2, intersect) && intersect.x >= p1.x && intersect.x <= p2.x) {
                                            LightPoint touch = this.pool.obtain();
                                            touch.x = intersect.x;
                                            touch.y = intersect.y;
                                            touch.type = LightPoint.LightPointType.TOUCH;
                                            if (touch.epsilonEquals(p1, EPSILON)) {
                                                touch.index = j4;
                                                needNext = true;
                                                lightRayStart = lightRayEnd;
                                                lightRayEnd = touch;
                                            } else if (touch.epsilonEquals(p2, EPSILON)) {
                                                touch.index = j5;
                                                needNext = true;
                                                lightRayStart = lightRayEnd;
                                                lightRayEnd = touch;
                                            } else {
                                                touch.index = -1;
                                            }
                                            this.touches.add(touch);
                                            intersected = true;
                                            break;
                                        }
                                    }
                                    if (!intersected && !needNext) {
                                        if (this.positionTop.x <= this.positionFront.x) {
                                            pl = this.positionTop;
                                            pr = this.positionFront;
                                        } else {
                                            pl = this.positionFront;
                                            pr = this.positionTop;
                                        }
                                        boolean up = Intersector.intersectLines(lightRayStart, lightRayEnd, pl, pr, intersect);
                                        if (up && intersect.x >= pl.x && intersect.x <= pr.x) {
                                            LightPoint touch2 = this.pool.obtain();
                                            touch2.x = intersect.x;
                                            touch2.y = intersect.y;
                                            touch2.type = LightPoint.LightPointType.EDGE;
                                            touch2.index = -1;
                                            this.touches.add(touch2);
                                        } else {
                                            if (this.positionFront.x <= this.positionBottom.x) {
                                                pl2 = this.positionFront;
                                                pr2 = this.positionBottom;
                                            } else {
                                                pl2 = this.positionBottom;
                                                pr2 = this.positionFront;
                                            }
                                            if (Intersector.intersectLines(lightRayStart, lightRayEnd, pl2, pr2, intersect) && intersect.x >= pl2.x && intersect.x <= pr2.x) {
                                                LightPoint touch3 = this.pool.obtain();
                                                touch3.x = intersect.x;
                                                touch3.y = intersect.y;
                                                touch3.type = LightPoint.LightPointType.EDGE;
                                                touch3.index = -1;
                                                this.touches.add(touch3);
                                            }
                                        }
                                    }
                                }
                            }
                        } while (needNext);
                    }
                }
            }
        }
    }

    private void addTouchLightPoints() {
        for (int i = 0; i < this.touches.size; i++) {
            LightPoint point = this.touches.get(i);
            if (point.type != LightPoint.LightPointType.EDGE) {
                int insert = -1;
                for (int j = 0; j < this.points.size; j++) {
                    LightPoint p = this.points.get(j);
                    if (point.x <= p.x) {
                        insert = j;
                        break;
                    }
                }
                if (insert != -1) {
                    this.points.insert(insert, point);
                } else {
                    this.points.add(point);
                }
            }
        }
    }

    private void computeShadowLightPoints() {
        Vector2 left;
        Vector2 right;
        Vector2 position = this.position;
        int psize = this.points.size;
        int tsize = this.touches.size;
        for (int i = 0; i < psize; i++) {
            LightPoint point = this.points.get(i);
            if (point.type == LightPoint.LightPointType.SHADING) {
                float minY = 0.0f;
                boolean isSetMinY = false;
                int j = 0;
                while (true) {
                    if (j < psize + tsize) {
                        if (i != j) {
                            LightPoint p = j < psize ? this.points.get(j) : this.touches.get(j - psize);
                            if (p.type == LightPoint.LightPointType.SHADING) {
                                continue;
                            } else {
                                if (p.x < position.x) {
                                    left = p;
                                    right = position;
                                } else {
                                    left = position;
                                    right = p;
                                }
                                if (point.x >= left.x && point.x <= right.x) {
                                    float y = MathUtils.lerp(left.y, right.y, (point.x - left.x) / (right.x - left.x));
                                    if (y <= point.y) {
                                        point.shading = 0.0f;
                                        break;
                                    } else if (!isSetMinY) {
                                        isSetMinY = true;
                                        minY = y;
                                    } else {
                                        minY = Math.min(minY, y);
                                    }
                                }
                            }
                        }
                        j++;
                    } else if (isSetMinY) {
                        float h = minY - point.y;
                        point.shading = MathUtils.clamp(h / 0.1f, 0.0f, 1.0f);
                        break;
                    } else {
                        point.shading = 1.0f;
                        break;
                    }
                }
            }
        }
    }

    @Override // mobi.sr.game.car.base.IUpdatable
    public void update(float delta) {
        CarRender render = this.entity.getCarRender();
        Vector2 carPosition = render.getPosition();
        float carRotation = render.getRotation();
        Vector2 carHeadlight = render.getHeadlight();
        Vector2 vec = tmp1;
        vec.x = carHeadlight.x;
        vec.y = carHeadlight.y;
        SRUtils.rotate(vec, carRotation, 0.0f, 0.0f);
        this.position.set(carPosition.x + vec.x, carPosition.y + vec.y);
        this.rotation = carRotation - 7.0f;
        updatePositions();
        findLightBounds();
        findLightPoints();
        computeLightPoints();
        computeShadowLightPoints();
        addTouchLightPoints();
    }

    @Override // mobi.sr.game.car.light.ILight, mobi.sr.game.car.base.IRender
    public void draw(PolygonBatch batch) {
        if (this.intersected && this.region != null) {
            int lastBlendSrcFunc = batch.getBlendSrcFunc();
            int lastBlendDstFunc = batch.getBlendDstFunc();
            ShaderProgram lastShader = batch.getShader();
            batch.setBlendFunction(GL20.GL_ONE_MINUS_DST_COLOR, 1);
            batch.setShader(SRGame.getInstance().getShaderScreen());
            float x = this.points.get(0).x - 0.5f;
            float width = this.points.get(this.points.size - 1).x - x;
            float len = tmp1.set((Vector2) this.points.get(0)).sub(this.position).len();
            float factor = 1.0f - MathUtils.clamp((len - 0.4f) / 2.5f, 0.0f, 1.0f);
            float hf = 1.0f + (MathUtils.clamp((len - 0.4f) / 2.5f, 0.0f, 1.0f) * 2.0f);
            drawOnLine(batch, this.points, this.region, x, 0.15f - ((2.0f * hf) * 0.5f), width, 2.0f * hf, factor);
            batch.setBlendFunction(lastBlendSrcFunc, lastBlendDstFunc);
            batch.setShader(lastShader);
        }
    }

    @Override // mobi.sr.game.car.light.ILight, mobi.sr.game.car.base.IRender
    public void drawDebug(ShapeRenderer renderer) {
        float x = this.position.x;
        float y = this.position.y;
        renderer.setColor(Color.YELLOW);
        renderer.circle(x, y, 0.1f, 8);
        renderer.line(this.position, this.positionTop);
        renderer.line(this.position, this.positionFront);
        renderer.line(this.position, this.positionBottom);
        renderer.line(this.positionTop, this.positionFront);
        renderer.line(this.positionFront, this.positionBottom);
        if (this.intersected) {
            for (LightPoint point : this.points) {
                if (point.type == LightPoint.LightPointType.LIGHT) {
                    renderer.setColor(Color.RED);
                } else if (point.type == LightPoint.LightPointType.TOUCH) {
                    renderer.setColor(Color.BLUE);
                } else if (point.type == LightPoint.LightPointType.EDGE) {
                    renderer.setColor(Color.VIOLET);
                } else if (point.type == LightPoint.LightPointType.SHADING) {
                    float color = 1.0f - point.shading;
                    renderer.setColor(color, color, color, 1.0f);
                }
                renderer.circle(point.x, point.y, 0.1f, 8);
                renderer.line(this.position, point);
            }
        }
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
    }

    private static void drawOnLine(PolygonBatch batch, Array<LightPoint> points, Texture texture, float x, float y, float width, float height, float factor) {
        drawOnLine(batch, points, texture, x, y, width, height, 0.0f, 1.0f, 1.0f, 0.0f, factor);
    }

    private static void drawOnLine(PolygonBatch batch, Array<LightPoint> points, TextureRegion region, float x, float y, float width, float height, float factor) {
        drawOnLine(batch, points, region.getTexture(), x, y, width, height, region.getU(), region.getU2(), region.getV2(), region.getV(), factor);
    }

    private static void drawOnLine(PolygonBatch batch, Array<LightPoint> points, Texture texture, float x, float y, float width, float height, float u1, float u2, float v1, float v2, float factor) {
        float cy;
        float cshading;
        float nx;
        float ny;
        float nshading;
        if (points != null) {
            int count = points.size;
            if (count >= 2) {
                int index = -1;
                LightPoint point0 = points.get(0);
                LightPoint pointl = points.get(count - 1);
                float x0 = point0.x;
                float y0 = point0.y;
                float shading0 = point0.shading;
                float xl = pointl.x;
                float yl = pointl.y;
                float shadingl = pointl.shading;
                if (x <= x0) {
                    index = -1;
                } else if (x >= xl) {
                    index = count - 2;
                } else {
                    for (int i = 0; i < count - 1; i++) {
                        Vector2 point1 = points.get(i);
                        Vector2 point2 = points.get(i + 1);
                        if (x >= point1.x && x <= point2.x) {
                            index = i;
                            break;
                        }
                    }
                }
                float cx = x;
                if (index == -1) {
                    cy = y0;
                    cshading = shading0;
                } else {
                    if (index == count - 1) {
                        cy = yl;
                        cshading = shadingl;
                    } else {
                        LightPoint ps1 = points.get(index);
                        LightPoint ps2 = points.get(index + 1);
                        float progress = (cx - ps1.x) / (ps2.x - ps1.x);
                        if (progress < 0.0f) {
                            progress = 0.0f;
                        } else if (progress > 1.0f) {
                            progress = 1.0f;
                        }
                        cy = ps1.y + ((ps2.y - ps1.y) * progress);
                        cshading = ps1.shading + ((ps2.shading - ps1.shading) * progress);
                    }
                }
                do {
                    if (index == count - 1) {
                        nx = x + width;
                        ny = yl;
                        nshading = shadingl;
                    } else {
                        LightPoint pi1 = points.get(index + 1);
                        if (x + width <= pi1.x) {
                            nx = x + width;
                            float progress2 = (nx - cx) / (pi1.x - cx);
                            ny = cy + ((pi1.y - cy) * progress2);
                            nshading = cshading + ((pi1.shading - cshading) * progress2);
                        } else {
                            nx = pi1.x;
                            ny = pi1.y;
                            nshading = pi1.shading;
                        }
                        index++;
                    }
                    float ics = (1.0f - cshading) * factor;
                    float ins = (1.0f - nshading) * factor;
                    COLOR_A.set(ics, ics, ics, 1.0f);
                    COLOR_B.set(ins, ins, ins, 1.0f);
                    float pu1 = u1 + ((u2 - u1) * ((cx - x) / width));
                    float pu2 = u1 + ((u2 - u1) * ((nx - x) / width));
                    batch.draw(texture, cx, cy + y, cx, cy + y + height, nx, ny + y + height, nx, ny + y, pu1, v1, pu2, v2, COLOR_A, COLOR_B, true);
                    cx = nx;
                    cy = ny;
                    cshading = nshading;
                } while (cx < x + width);
            }
        }
    }
}
